package id.tuturium.app

import android.Manifest
import android.content.Intent
import android.net.Uri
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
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
    val files by translator.localModels.files.collectAsStateWithLifecycle()
    val selected by translator.localModels.selected.collectAsStateWithLifecycle()
    val selectedVox = files.any { it.id == selected && it.profile == GgufProfile.VOXNEXUS }
    val importing by translator.localModels.busy.collectAsStateWithLifecycle()
    val importError by translator.localModels.error.collectAsStateWithLifecycle()
    val engine by translator.engine.collectAsStateWithLifecycle()
    val engineStatus by translator.engineStatus.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let(translator.localModels::add)
    }
    val voxPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let { translator.localModels.useVoxFile(it, onDelete) }
    }
    var voxLinkError by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val source = settings.sourceOverride
    val target = settings.target
    var mlReady by remember(source, target) { mutableStateOf(false) }
    var mlDownloading by remember(source, target) { mutableStateOf(false) }
    var mlError by remember(source, target) { mutableStateOf(false) }
    LaunchedEffect(source, target, selected) {
        if (selected == LocalTranslationModels.ML_KIT && source != null) {
            try {
                mlReady = translator.mlKit.ready(source, target)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                mlError = true
            }
        }
    }
    fun selectModel(id: String?) {
        if (translator.localModels.select(id)) onDelete()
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
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("Terjemahan", Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
                    IconButton(onClick = { picker.launch(arrayOf("*/*")) }, enabled = !importing) {
                        Icon(Icons.Rounded.Add, "Tambahkan model GGUF")
                    }
                }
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
                HorizontalDivider(Modifier.padding(vertical = 10.dp))
                if (importing) {
                    LinearProgressIndicator(Modifier.fillMaxWidth())
                    Text("Memeriksa file GGUF…")
                }
                importError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                if (files.none { it.profile == GgufProfile.VOXNEXUS }) {
                    Text("VoxNexus-MT 0.6B", style = MaterialTheme.typography.titleMedium)
                    Text("Q4_0 · sekitar 363 MB · CPU ARM64", style = MaterialTheme.typography.bodySmall,
                        color = SpeechifyMuted)
                    Text("Sudah punya file? Pilih dari folder Unduhan untuk langsung memakai VoxNexus.",
                        style = MaterialTheme.typography.bodySmall)
                    Row {
                        TextButton(onClick = { voxPicker.launch(arrayOf("*/*")) }, enabled = !importing) {
                            Text("Pilih file di HP")
                        }
                        TextButton(onClick = {
                            voxLinkError = runCatching {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(
                                    "https://huggingface.co/voxnexusai/VoxNexus-MT-0.6B-GGUF/blob/e5c0ab2c6e19fe5964a72e528474d7a5d388b95d/VoxNexus-MT-0.6B-Q4_0.gguf")))
                            }.isFailure
                        }) { Text("Belum punya file?") }
                    }
                    if (voxLinkError) Text("Halaman Hugging Face tidak dapat dibuka.", color = MaterialTheme.colorScheme.error)
                }
                files.forEach { item ->
                    ListItem(headlineContent = { Text(item.name) },
                        supportingContent = {
                            Text("${item.profile.title} · ${item.bytes / 1_000_000} MB" +
                                if (selected == item.id) " · Aktif" else "")
                        },
                        trailingContent = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (selected != item.id) TextButton(onClick = { selectModel(item.id) }) {
                                    Text("Pilih")
                                }
                                IconButton(onClick = {
                                    if (translator.localModels.detach(item)) onDelete()
                                }) { Icon(Icons.Rounded.Close, "Lepas ${item.name}") }
                            }
                        })
                }
                ListItem(headlineContent = { Text("ML Kit") },
                    supportingContent = { Text(if (selected == LocalTranslationModels.ML_KIT)
                        "Aktif · paket bahasa terpisah" else "Terjemahan offline dengan paket bahasa") },
                    trailingContent = {
                        if (selected != LocalTranslationModels.ML_KIT)
                            TextButton(onClick = { selectModel(LocalTranslationModels.ML_KIT) }) { Text("Pilih") }
                    })
                if (selected == LocalTranslationModels.ML_KIT) {
                    when {
                        source == null -> Text("Pilih bahasa sumber untuk menyiapkan ML Kit.")
                        source == target -> Text("Bahasa sumber dan tujuan sama.")
                        !translator.mlKit.supports(source, target) -> Text("Pasangan bahasa ini belum didukung ML Kit.")
                        mlReady -> Text("Paket bahasa ML Kit siap digunakan.")
                        else -> TextButton(enabled = !mlDownloading, onClick = {
                            mlDownloading = true
                            mlError = false
                            scope.launch {
                                try {
                                    translator.mlKit.download(source, target)
                                    mlReady = true
                                    translator.modelChanged()
                                    onDelete()
                                } catch (cancelled: CancellationException) {
                                    throw cancelled
                                } catch (_: Exception) {
                                    mlError = true
                                } finally {
                                    mlDownloading = false
                                }
                            }
                        }) { Text(if (mlDownloading) "Mengunduh paket…" else "Unduh paket bahasa") }
                    }
                    if (mlError) Text("Paket bahasa ML Kit gagal disiapkan. Coba lagi.", color = MaterialTheme.colorScheme.error)
                }
                Text("TranslateGemma 4B", style = MaterialTheme.typography.titleMedium)
                Text("2,38 GB · Q4_K_S · Inferensi offline setelah diunduh",
                    style = MaterialTheme.typography.bodySmall, color = SpeechifyMuted)
                if (selected != null) TextButton(onClick = { selectModel(null) }) { Text("Pilih TranslateGemma bawaan") }
                else Text("Model bawaan aktif", style = MaterialTheme.typography.bodySmall, color = SpeechifyMuted)
                if (selectedVox) Text("Mesin inferensi · CPU VoxNexus", style = MaterialTheme.typography.bodySmall)
                if (selected != LocalTranslationModels.ML_KIT && !selectedVox) ListItem(headlineContent = { Text("Mesin inferensi") },
                    supportingContent = { Text(engine.title) },
                    modifier = Modifier.clickable { chooseEngine = true })
                engineStatus?.takeIf { selected != LocalTranslationModels.ML_KIT && !selectedVox }?.let { status ->
                    val speed = status.tokensPerSecond?.let { String.format(Locale.getDefault(), "%.1f token/dtk", it) }
                    val timing = listOfNotNull("Muat ${status.loadMs} ms",
                        status.prefillMs?.let { "Prompt $it ms" }, speed).joinToString(" · ")
                    Text("Terakhir digunakan · ${status.engine.title}\n$timing",
                        style = MaterialTheme.typography.bodySmall, color = SpeechifyMuted)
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
                    model.deleting -> Text("Menghapus model…", Modifier.padding(vertical = 12.dp))
                    received != null || model.paused -> {
                        val bytes = received ?: 0L
                        val fraction = (bytes.toDouble() / TRANSLATION_MODEL_BYTES).toFloat().coerceIn(0f, 1f)
                        LinearProgressIndicator(progress = { fraction },
                            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp))
                        Text("${(fraction * 100).toInt()}% · ${bytes / 1_000_000} MB")
                        Row {
                            if (model.paused) TextButton(onClick = startDownload) { Text("Lanjutkan") }
                            else TextButton(onClick = translator.model::pause) { Text("Jeda") }
                            TextButton(onClick = translator.model::cancel) { Text("Batalkan unduhan") }
                        }
                    }
                    model.digest != null -> {
                        Text("Model siap digunakan", Modifier.padding(top = 12.dp))
                        TextButton(onClick = { confirmDelete = true }) { Text("Hapus model") }
                    }
                    else -> {
                        Button(onClick = startDownload, modifier = Modifier.padding(top = 12.dp)) {
                            Text(if (model.error == null) "Unduh model" else "Coba lagi")
                        }
                    }
                }
            }
        }
    }
    if (confirmDelete) TuturiumDialog(onDismissRequest = { confirmDelete = false },
        title = { Text("Hapus model terjemahan?") },
        text = { Text("Model dan cache terjemahan akan dihapus dari perangkat.") },
        confirmButton = { TextButton(onClick = {
            translator.model.delete()
            onDelete()
            confirmDelete = false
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
