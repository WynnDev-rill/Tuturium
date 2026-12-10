package id.tuturium.app

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.PowerManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.progressSemantics
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.util.Locale
import kotlinx.coroutines.delay
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

@Composable
internal fun ReaderTranslationSheet(translator: Translation, settings: TranslationSettings,
    selectSourceToEnable: Boolean, change: (TranslationSettings) -> Unit,
    onDelete: () -> Unit, dismiss: () -> Unit) {
    val model by translator.model.state.collectAsStateWithLifecycle()
    val engine by translator.engine.collectAsStateWithLifecycle()
    val engineStatus by translator.engineStatus.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val source = settings.sourceOverride
    val target = settings.target
    var mlReady by remember(source, target) { mutableStateOf(false) }
    var mlDownloading by remember(source, target) { mutableStateOf(false) }
    var mlError by remember(source, target) { mutableStateOf(false) }
    var mlInstalled by remember { mutableStateOf(false) }
    var mlDeleting by remember { mutableStateOf(false) }
    val canDownloadMl = source != null && source != target && translator.mlKit.supports(source, target)
    LaunchedEffect(source, target) {
        try {
            mlInstalled = translator.mlKit.hasPackages()
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            mlError = true
        }
        if (canDownloadMl && source != null) {
            try {
                mlReady = translator.mlKit.ready(source, target)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                mlError = true
            }
        }
    }
    val notifications = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        translator.model.download()
    }
    val startDownload: () -> Unit = {
        if (Build.VERSION.SDK_INT >= 33 &&
            context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) notifications.launch(Manifest.permission.POST_NOTIFICATIONS)
        else translator.model.download()
    }
    fun downloadOffline() {
        if (model.digest == null && (model.received == null || model.paused)) startDownload()
        if (canDownloadMl && source != null && !mlReady && !mlDownloading) {
            mlDownloading = true
            mlError = false
            scope.launch {
                try {
                    translator.mlKit.download(source, target)
                    mlReady = true
                    mlInstalled = true
                    translator.languagePacksReady()
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (_: Exception) {
                    mlError = true
                } finally {
                    mlDownloading = false
                }
            }
        }
    }
    var language by remember(selectSourceToEnable) { mutableStateOf<String?>(if (selectSourceToEnable) "source" else null) }
    var enableAfterSource by remember(selectSourceToEnable) { mutableStateOf(selectSourceToEnable) }
    var chooseEngine by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }
    val names = remember(translator) { translator.languages.keys.sortedBy(translator::name) }
    TuturiumSheet(onDismissRequest = dismiss, containerColor = SpeechifyPanel) {
        if (chooseEngine) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { chooseEngine = false }) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Kembali") }
                Text("Mesin inferensi", style = MaterialTheme.typography.titleLarge)
            }
            Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
                TranslationEngine.entries.forEach { option ->
                    val description = when (option) {
                        TranslationEngine.AUTO -> "Coba GPU, lalu NPU, lalu CPU"
                        TranslationEngine.GPU, TranslationEngine.NPU -> "Eksperimental · beralih ke CPU jika gagal"
                        TranslationEngine.CPU -> null
                    }
                    ListItem(headlineContent = { Text(option.title) },
                        supportingContent = if (description != null) { { Text(description) } } else null,
                        trailingContent = { RadioButton(engine == option, onClick = null) },
                        modifier = Modifier.clickable {
                            translator.selectEngine(option)
                            chooseEngine = false
                        })
                }
            }
        } else if (language != null) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = {
                    if (selectSourceToEnable) dismiss()
                    else { language = null; enableAfterSource = false }
                }) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Kembali") }
                Text(if (language == "target") "Bahasa tujuan" else "Bahasa sumber",
                    style = MaterialTheme.typography.titleLarge)
            }
            LazyColumn(Modifier.fillMaxWidth().heightIn(max = 490.dp).padding(horizontal = 20.dp)) {
                items(names, key = { it }) { code ->
                    val selected = (if (language == "target") settings.target else settings.sourceOverride) == code
                    val select = {
                        change(if (language == "target") settings.copy(target = code)
                            else settings.copy(sourceOverride = code, enabled = settings.enabled || enableAfterSource))
                        language = null
                        enableAfterSource = false
                        if (selectSourceToEnable) dismiss()
                    }
                    ListItem(headlineContent = { Text(translator.name(code)) },
                        trailingContent = { RadioButton(selected, onClick = null) },
                        modifier = Modifier.clickable(onClick = select))
                }
            }
        } else {
            Column(Modifier.fillMaxWidth().heightIn(max = 660.dp).verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp)) {
                Text("Terjemahan", style = MaterialTheme.typography.titleLarge)
                ListItem(headlineContent = { Text("Aktifkan terjemahan") },
                    supportingContent = { Text("Untuk dokumen ini") },
                    leadingContent = { Icon(Icons.Rounded.Translate, null) },
                    trailingContent = {
                        Switch(settings.enabled, {
                            if (it && settings.sourceOverride == null) {
                                enableAfterSource = true
                                language = "source"
                            } else change(settings.copy(enabled = it))
                        },
                            modifier = Modifier.semantics { contentDescription = "Aktifkan terjemahan dokumen" })
                    })
                ListItem(headlineContent = { Text("Bahasa tujuan") },
                    supportingContent = { Text(translator.name(settings.target)) },
                    modifier = Modifier.clickable { language = "target" })
                ListItem(headlineContent = { Text("Bahasa sumber") },
                    supportingContent = { Text(settings.sourceOverride?.let(translator::name) ?: "Pilih bahasa utama dokumen") },
                    trailingContent = {
                        TextButton(onClick = { language = "source" }) {
                            Text(if (settings.sourceOverride == null) "Pilih" else "Ubah")
                        }
                    })
                if (settings.enabled && settings.sourceOverride == settings.target) Text("Bahasa sumber dan tujuan sama.",
                    style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(12.dp))
                Card(Modifier.fillMaxWidth().padding(top = 10.dp)) {
                    Column(Modifier.padding(16.dp)) {
                        Text("Model Offline Terjemahan", style = MaterialTheme.typography.titleMedium)
                        Text("TranslateGemma 4B · 2,38 GB\nML Kit · paket bahasa sesuai dokumen",
                            style = MaterialTheme.typography.bodySmall)
                        if (canDownloadMl && mlReady) Text("Paket bahasa ML Kit siap.")
                        if (mlDownloading) Text("Mengunduh paket bahasa ML Kit…")
                        if (mlError) Text("Paket bahasa ML Kit gagal disiapkan. Coba lagi.", color = MaterialTheme.colorScheme.error)
                        ListItem(headlineContent = { Text("Mesin inferensi") },
                            supportingContent = { Text("TranslateGemma · ${engine.title}") },
                            modifier = Modifier.clickable { chooseEngine = true })
                        engineStatus?.let { status ->
                            val speed = status.tokensPerSecond?.let { String.format(Locale.getDefault(), "%.1f token/dtk", it) }
                            val timing = listOfNotNull("Muat ${status.loadMs} ms",
                                status.prefillMs?.let { "Prompt $it ms" }, speed).joinToString(" · ")
                            Text("Gemma terakhir · ${status.engine.title}\n$timing",
                                style = MaterialTheme.typography.bodySmall)
                            if ((status.thermalStatus ?: 0) >= PowerManager.THERMAL_STATUS_MODERATE)
                                Text("Perangkat panas · cadangan halaman dibatasi", style = MaterialTheme.typography.bodySmall)
                            status.fallback?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
                        }
                        val received = model.received
                        model.error?.let { Text(it, color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(top = 8.dp)) }
                        model.status?.let { Text(it, style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(top = 8.dp)) }
                        when {
                            model.deleting || mlDeleting -> Text("Menghapus model…", Modifier.padding(vertical = 12.dp))
                            received != null || model.paused -> {
                                val bytes = received ?: 0L
                                val fraction = (bytes.toDouble() / TRANSLATION_MODEL_BYTES).toFloat().coerceIn(0f, 1f)
                                LinearProgressIndicator(progress = { fraction },
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp))
                                Text("Gemma · ${(fraction * 100).toInt()}% · ${bytes / 1_000_000} MB")
                                Row {
                                    if (model.paused) TextButton(onClick = ::downloadOffline) { Text("Lanjutkan") }
                                    else TextButton(onClick = translator.model::pause) { Text("Jeda") }
                                    TextButton(onClick = translator.model::cancel) { Text("Batalkan unduhan") }
                                }
                            }
                            else -> {
                                if (model.digest != null) Text("TranslateGemma siap digunakan.")
                                if (model.digest == null || (canDownloadMl && !mlReady)) {
                                    Button(onClick = ::downloadOffline, enabled = !mlDownloading,
                                        modifier = Modifier.fillMaxWidth().padding(top = 12.dp)) {
                                        Text(if (model.digest == null) "Unduh model" else "Unduh paket bahasa")
                                    }
                                }
                            }
                        }
                        if (!model.deleting && !mlDeleting && !mlDownloading &&
                            received == null && !model.paused && (model.digest != null || mlInstalled)) {
                            TextButton(onClick = { confirmDelete = true },
                                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)) {
                                Text("Hapus model")
                            }
                        }
                    }
                }
            }
        }
    }
    if (confirmDelete) TuturiumDialog(onDismissRequest = { confirmDelete = false },
        title = { Text("Hapus model terjemahan?") },
        text = { Text("Unduhan TranslateGemma dan paket bahasa ML Kit Tuturium akan dihapus.") },
        confirmButton = { TextButton(onClick = {
            confirmDelete = false
            mlDeleting = true
            scope.launch {
                try {
                    translator.model.delete()
                    translator.deleteLanguagePacks()
                    mlReady = false
                    mlInstalled = false
                    onDelete()
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (_: Exception) {
                    mlError = true
                } finally {
                    mlDeleting = false
                }
            }
        }) { Text("Hapus") } },
        dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Batal") } })
}

@Composable
internal fun TranslationProgressBadge(percent: Int?, modifier: Modifier = Modifier,
    running: Boolean = false, problem: Boolean = false, tokenCount: () -> Int? = { null },
    onClick: () -> Unit = {}) {
    var tokens by remember { mutableStateOf<Int?>(null) }
    LaunchedEffect(running) {
        if (running) {
            while (true) {
                tokens = tokenCount()?.takeIf { it > 0 }
                delay(200)
            }
        } else tokens = null
    }
    var completedRecently by remember { mutableStateOf(false) }
    var observedWork by remember { mutableStateOf(false) }
    LaunchedEffect(running, percent) {
        if (running) {
            observedWork = true
            completedRecently = false
        }
        if (percent == 100 && observedWork) {
            completedRecently = true
            delay(450)
            completedRecently = false
            observedWork = false
        }
    }
    if (running || completedRecently || problem) {
        val semantics = if (running && percent == null) Modifier.progressSemantics()
            else if (percent != null) Modifier.progressSemantics(percent.toFloat(), 0f..100f)
            else Modifier
        Surface(
            onClick = onClick,
            modifier = modifier.testTag("reader-translation-progress").then(semantics),
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = .95f),
            contentColor = MaterialTheme.colorScheme.onSurface,
            shadowElevation = 1.dp
        ) {
            Row(Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically) {
                if (running && percent != 100) CircularProgressIndicator(
                    Modifier.size(14.dp), strokeWidth = 2.dp)
                Text(if (problem) "Terjemahan gagal" else percent?.let { "$it%" } ?: "Menyiapkan…",
                    style = MaterialTheme.typography.labelSmall)
                if (running && !problem && percent != 100) tokens?.let {
                    Text("· $it token", style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
internal fun TranslationPageContent(result: TranslatedPage?, page: Int, message: String?, pending: Boolean,
    current: Int, spokenRange: IntRange?, follow: Boolean, color: Color, fontSize: Float,
    modifier: Modifier = Modifier, compact: Boolean = false, onRead: (WordSelection) -> Unit,
    typeface: androidx.compose.ui.text.font.FontFamily? = null, bold: Boolean = false,
    previous: (() -> Unit)? = null, next: (() -> Unit)? = null) {
    Column(modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            if (!compact) IconButton(onClick = { previous?.invoke() }, enabled = previous != null) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Halaman terjemahan sebelumnya")
            }
            Text("Terjemahan · Halaman ${page + 1}", Modifier.weight(1f),
                style = MaterialTheme.typography.labelLarge)
            if (!compact) IconButton(onClick = { next?.invoke() }, enabled = next != null) {
                Icon(Icons.AutoMirrored.Rounded.ArrowForward, "Halaman terjemahan berikutnya")
            }
        }
        if (message != null || result == null || pending) {
            Column(Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(message ?: "Menyiapkan terjemahan…", style = MaterialTheme.typography.bodyMedium)
            }
        }
        if (result != null) {
            val readable = remember(result) { result.blocks.filter { it.text.isNotBlank() } }
            val item = readable.indexOfFirst { current in it.passes }
            val list = rememberLazyListState()
            LaunchedEffect(result.number, item, follow) {
                if (follow && item >= 0 && !list.isScrollInProgress &&
                    list.layoutInfo.visibleItemsInfo.none { it.index == item }) list.scrollToItem(item)
            }
            if (readable.isEmpty() && result.complete) Text("Halaman ini tidak memiliki teks untuk diterjemahkan.",
                Modifier.padding(16.dp), style = MaterialTheme.typography.bodyMedium)
            LazyColumn(state = list, contentPadding = PaddingValues(horizontal = 22.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)) {
                items(readable, key = { "${it.passes.first}:${it.startOffset}" }) { block ->
                    val range = spokenRange?.takeIf { current in block.passes }
                    val highlighted = remember(block, range, color) {
                        buildAnnotatedString {
                            append(block.text)
                            if (range != null && range.first in block.text.indices)
                                addStyle(SpanStyle(background = color.copy(alpha = .4f), fontWeight = FontWeight.Bold),
                                    range.first, (range.last + 1).coerceAtMost(length))
                        }
                    }
                    Text(highlighted, Modifier.fillMaxWidth().clickable { onRead(block.start) },
                        fontFamily = typeface, fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
                        fontSize = fontSize.sp, lineHeight = (fontSize * 1.46f).sp)
                }
            }
        }
    }
}
