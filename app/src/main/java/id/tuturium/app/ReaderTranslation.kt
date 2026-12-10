package id.tuturium.app

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.util.Locale
import kotlinx.coroutines.delay
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ReaderTranslationSheet(translator: Translation, settings: TranslationSettings,
    selectSourceToEnable: Boolean, change: (TranslationSettings) -> Unit,
    onDelete: () -> Unit, dismiss: () -> Unit) {
    val model by translator.model.state.collectAsStateWithLifecycle()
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
    var confirmDelete by remember { mutableStateOf(false) }
    val names = remember(translator) { translator.languages.keys.sortedBy(translator::name) }
    val sheetShape = RoundedCornerShape(topStart = 36.dp, topEnd = 36.dp, bottomStart = 24.dp, bottomEnd = 24.dp)
    ModalBottomSheet(onDismissRequest = dismiss, containerColor = TranslationPanel,
        contentColor = TranslationInk, shape = sheetShape, dragHandle = null,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        Box(Modifier.fillMaxWidth().padding(top = 15.dp, bottom = 16.dp), contentAlignment = Alignment.Center) {
            Box(Modifier.width(36.dp).height(4.dp).background(Color(0xFFC3C4CE), RoundedCornerShape(4.dp)))
        }
        if (language != null) {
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
            val panelGlow = Brush.radialGradient(listOf(SpeechifyAccent.copy(alpha = .19f), Color.Transparent),
                center = Offset(Float.POSITIVE_INFINITY, 0f), radius = 470f)
            Column(Modifier.fillMaxWidth().heightIn(max = 620.dp)
                .background(Brush.verticalGradient(listOf(HeroEnd, TranslationPanel, HeroStart)))
                .background(panelGlow).verticalScroll(rememberScrollState())
                .padding(start = 20.dp, top = 6.dp, end = 20.dp, bottom = 64.dp)) {
                Row(Modifier.padding(start = 10.dp, bottom = 19.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(44.dp).translationGlass(14, vivid = true), contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Translate, null, tint = TranslationInk, modifier = Modifier.size(26.dp))
                    }
                    Spacer(Modifier.width(14.dp))
                    TranslationLabel("Terjemahan", 24, bold = true)
                }
                Row(Modifier.fillMaxWidth().translationGlass(16).padding(horizontal = 15.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Translate, null, tint = TranslationInk, modifier = Modifier.size(25.dp))
                    Spacer(Modifier.width(14.dp))
                    TranslationLabel("Aktifkan terjemahan", 16, Modifier.weight(1f), bold = true)
                    Switch(settings.enabled, {
                        if (it && settings.sourceOverride == null) {
                            enableAfterSource = true
                            language = "source"
                        } else change(settings.copy(enabled = it))
                    }, modifier = Modifier.semantics { contentDescription = "Aktifkan terjemahan dokumen" },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = SpeechifyAccent))
                }
                Row(Modifier.fillMaxWidth().padding(top = 23.dp, bottom = 9.dp),
                    horizontalArrangement = Arrangement.SpaceBetween) {
                    TranslationLabel("Bahasa sumber", 13, color = TranslationMuted)
                    TranslationLabel("Bahasa tujuan", 13, color = TranslationMuted)
                }
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    TranslationLanguageButton(source?.let(translator::name) ?: "Pilih bahasa", Modifier.weight(1f)) {
                        language = "source"
                    }
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, null, tint = TranslationMuted,
                        modifier = Modifier.size(22.dp))
                    TranslationLanguageButton(translator.name(target), Modifier.weight(1f)) { language = "target" }
                }
                if (settings.enabled && source == target) {
                    TranslationLabel("Bahasa sumber dan tujuan sama.", 12, Modifier.padding(top = 8.dp),
                        color = TranslationMuted)
                }

                val received = model.received
                val installed = model.digest != null && (!canDownloadMl || mlReady)
                val languagePacks = source?.let { translator.mlKit.languagePackCount(it, target) } ?: 0
                val size = remember(source, languagePacks) {
                    val estimatedBytes = TRANSLATION_MODEL_BYTES + languagePacks * 30_000_000L
                    val gigabytes = String.format(Locale.forLanguageTag("id-ID"), "%.2f GB",
                        estimatedBytes / 1_000_000_000.0)
                    when {
                        languagePacks > 0 -> "≈ $gigabytes"
                        source == null -> "$gigabytes + paket bahasa"
                        else -> gigabytes
                    }
                }
                Spacer(Modifier.height(26.dp))
                Row(Modifier.fillMaxWidth().translationGlass(16)
                    .padding(horizontal = 14.dp, vertical = 15.dp),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(Modifier.size(40.dp).translationGlass(12, vivid = true), contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Layers, null, tint = Color(0xFFDFE2FF), modifier = Modifier.size(25.dp))
                    }
                    Box(Modifier.height(33.dp).width(1.dp).background(Color(0xFF494A5A)))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        TranslationLabel("Model Offline Terjemahan", 15, bold = true)
                        TranslationLabel("Gemma + ML Kit · $size", 12, color = TranslationMuted)
                    }
                    if (installed) Row(Modifier.background(Color(0xFF184A47), RoundedCornerShape(20.dp))
                        .border(1.dp, Color(0xFF438B7C), RoundedCornerShape(20.dp))
                        .padding(horizontal = 7.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Rounded.CheckCircleOutline, null, tint = Color(0xFF95F3D3),
                            modifier = Modifier.size(14.dp))
                        TranslationLabel("Terpasang", 11, color = Color(0xFF95F3D3))
                    }
                }
                model.error?.let { TranslationLabel(it, 12, Modifier.padding(top = 8.dp), color = TranslationError) }
                if (mlError) TranslationLabel("Paket ML Kit gagal disiapkan.", 12, Modifier.padding(top = 8.dp),
                    color = TranslationError)
                when {
                    model.deleting || mlDeleting -> TranslationLabel("Menghapus model…", 13, Modifier.padding(top = 12.dp))
                    received != null || model.paused -> {
                        val bytes = received ?: 0L
                        val fraction = (bytes.toDouble() / TRANSLATION_MODEL_BYTES).toFloat().coerceIn(0f, 1f)
                        LinearProgressIndicator(progress = { fraction },
                            modifier = Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 8.dp))
                        TranslationLabel(model.status ?: "Gemma · ${(fraction * 100).toInt()}% · ${bytes / 1_000_000} MB", 12)
                        Row {
                            if (model.paused) TextButton(onClick = ::downloadOffline) { TranslationLabel("Lanjutkan", 13) }
                            else TextButton(onClick = translator.model::pause) { TranslationLabel("Jeda", 13) }
                            TextButton(onClick = translator.model::cancel) { TranslationLabel("Batalkan", 13) }
                        }
                    }
                    mlDownloading -> TranslationLabel("Mengunduh paket bahasa…", 13, Modifier.padding(top = 12.dp))
                    !installed -> Button(onClick = ::downloadOffline, modifier = Modifier.fillMaxWidth().padding(top = 10.dp)) {
                        TranslationLabel(if (model.digest == null) "Unduh model" else "Unduh paket bahasa", 14, bold = true)
                    }
                }
                if (!model.deleting && !mlDeleting && !mlDownloading &&
                    received == null && !model.paused && (model.digest != null || mlInstalled)) {
                    TextButton(onClick = { confirmDelete = true },
                        modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 9.dp),
                        colors = ButtonDefaults.textButtonColors(contentColor = TranslationError)) {
                        Icon(Icons.Rounded.DeleteOutline, null, modifier = Modifier.size(19.dp))
                        Spacer(Modifier.width(9.dp))
                        TranslationLabel("Hapus model", 14, color = TranslationError)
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

private val TranslationPanel = SpeechifyPanel
private val TranslationInk = Color.White
private val TranslationMuted = SpeechifyMuted
private val TranslationError = Color(0xFFF897AA)

private fun Modifier.translationGlass(radius: Int, vivid: Boolean = false): Modifier {
    val shape = RoundedCornerShape(radius.dp)
    val tint = lerp(HeroEnd, SpeechifyAccent, if (vivid) .55f else .12f)
    return background(Brush.linearGradient(listOf(tint, HeroEnd, HeroStart)), shape)
        .border(1.dp, Brush.linearGradient(listOf(lerp(HeroEnd, SpeechifyAccent, .32f),
            Color(0xFF3E3E3E))), shape)
}

@Composable
private fun TranslationLabel(text: String, size: Int, modifier: Modifier = Modifier,
    bold: Boolean = false, color: Color = TranslationInk, align: TextAlign? = null) {
    Text(text, modifier, color = color, fontFamily = FontFamily.SansSerif, fontSize = size.sp,
        fontWeight = if (bold) FontWeight.SemiBold else FontWeight.Normal, textAlign = align)
}

@Composable
private fun TranslationLanguageButton(text: String, modifier: Modifier, click: () -> Unit) {
    Surface(onClick = click, modifier = modifier.heightIn(min = 48.dp),
        shape = RoundedCornerShape(15.dp), color = Color(0xFF161616)) {
        Box(Modifier.padding(horizontal = 6.dp, vertical = 10.dp), contentAlignment = Alignment.Center) {
            TranslationLabel(text, 15, bold = true, align = TextAlign.Center)
        }
    }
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
