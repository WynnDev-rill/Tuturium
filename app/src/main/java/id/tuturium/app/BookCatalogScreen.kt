package id.tuturium.app

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import java.util.Locale
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
internal fun BookCatalogScreen(visible: Boolean, showStatus: (String) -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val store = remember(context) { BookSources(context) }
    var sources by remember(store) { mutableStateOf(store.all()) }
    var active by remember(store) { mutableStateOf(store.active()) }
    var extensions by rememberSaveable { mutableStateOf(false) }
    var addingLink by rememberSaveable { mutableStateOf(false) }
    var link by rememberSaveable { mutableStateOf("") }
    var linkError by remember { mutableStateOf<String?>(null) }
    var pendingDownload by remember { mutableStateOf<BookCatalogEntry?>(null) }

    fun saveSource(source: BookSource) {
        store.add(source)
        sources = store.all()
    }

    val importConnector = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) scope.launch {
            try {
                val source = withContext(Dispatchers.IO) {
                    val text = checkNotNull(context.contentResolver.openInputStream(uri))
                        .use { it.readCatalogText(65_536) }
                    readBookConnector(text)
                }
                saveSource(source)
                showStatus("Sumber ditambahkan. Pilih sumber untuk membukanya.")
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                showStatus("Konektor JSON tidak dapat dibaca.")
            }
        }
    }
    fun download(book: BookCatalogEntry) {
        val queued = runCatching { enqueueCatalogDownload(context, book) }.isSuccess
        showStatus(if (queued) "Unduhan dimulai. Lihat progres di notifikasi Android."
            else "Unduhan tidak dapat dimulai. Coba lagi.")
    }

    val storagePermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        val book = pendingDownload
        pendingDownload = null
        if (granted && book != null) download(book)
        else if (!granted) showStatus("Izinkan akses penyimpanan untuk menyimpan buku di Unduhan.")
    }
    val colors = MaterialTheme.colorScheme
    Box(Modifier.fillMaxSize().background(colors.background)) {
        Column(Modifier.fillMaxSize()) {
            if (active == null) {
                Text("Buku", style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp))
            }
            active?.let { source ->
                key(source.id) {
                    ActiveBookCatalog(source, store, visible,
                        onOpenSite = { url ->
                            if (runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }.isFailure)
                                showStatus("Tautan situs tidak dapat dibuka.")
                        }, onDownload = { book ->
                            if (Build.VERSION.SDK_INT <= 28 &&
                                context.checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                                pendingDownload = book
                                storagePermission.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
                            } else download(book)
                        })
                }
            }
        }
        ExtendedFloatingActionButton(
            text = { Text("Ekstensi") },
            icon = { Icon(Icons.Rounded.Extension, null) },
            onClick = { extensions = true },
            modifier = Modifier.align(Alignment.BottomEnd).padding(end = 16.dp, bottom = 16.dp)
        )
    }

    if (extensions) TuturiumSheet(onDismissRequest = { extensions = false }, containerColor = colors.surfaceContainer) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
            Text("Ekstensi", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(8.dp))
            LazyColumn(Modifier.fillMaxWidth().heightIn(max = 420.dp)) {
                items(sources, key = { it.id }) { source ->
                    ListItem(
                        headlineContent = { Text(source.name) },
                        supportingContent = { Text(if (source.provider != null) "Katalog online bawaan"
                            else source.url.substringAfter("https://").substringBefore('/'), maxLines = 1) },
                        leadingContent = {
                            RadioButton(selected = active?.id == source.id, onClick = null)
                        },
                        trailingContent = if (source.provider != null) null else {{
                            IconButton(onClick = {
                                store.remove(source)
                                sources = store.all()
                                active = store.active()
                            }) { Icon(Icons.Rounded.Close, "Hapus sumber ${source.name}") }
                        }},
                        modifier = Modifier.fillMaxWidth().selectable(active?.id == source.id, role = Role.RadioButton) {
                            store.select(source)
                            active = source
                            extensions = false
                        },
                        colors = ListItemDefaults.colors(containerColor = Color.Transparent))
                }
            }
            HorizontalDivider()
            TextButton(onClick = { link = ""; linkError = null; addingLink = true }) {
                Icon(Icons.Rounded.Link, null)
                Spacer(Modifier.width(10.dp))
                Text("Tambahkan tautan katalog")
            }
            TextButton(onClick = {
                importConnector.launch(arrayOf("application/json", "text/plain", "application/octet-stream", "*/*"))
            }) {
                Icon(Icons.Rounded.UploadFile, null)
                Spacer(Modifier.width(10.dp))
                Text("Impor konektor JSON")
            }
            if (active != null) TextButton(onClick = {
                store.select(null)
                active = null
                extensions = false
            }) { Text("Nonaktifkan sumber") }
            Spacer(Modifier.height(16.dp))
        }
    }
    if (addingLink) TuturiumDialog(onDismissRequest = { addingLink = false },
        title = { Text("Tambahkan katalog") },
        text = {
            OutlinedTextField(link, { link = it; linkError = null }, modifier = Modifier.fillMaxWidth(),
                label = { Text("Tautan katalog HTTPS") }, singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Done),
                isError = linkError != null,
                supportingText = { Text(linkError ?: "OPDS atau katalog buku JSON") })
        },
        confirmButton = { TextButton(onClick = {
            val source = runCatching { connectorFromUrl(link) }.getOrNull()
            if (source == null) linkError = "Masukkan tautan HTTPS yang valid."
            else { saveSource(source); addingLink = false }
        }) { Text("Simpan") } },
        dismissButton = { TextButton(onClick = { addingLink = false }) { Text("Batal") } })
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ActiveBookCatalog(source: BookSource, store: BookSources, visible: Boolean,
    onOpenSite: (String) -> Unit, onDownload: (BookCatalogEntry) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val focus = LocalFocusManager.current
    val routes = remember { mutableStateListOf<BookCatalogSection>() }
    val path = routes.lastOrNull()
    val remoteSearch = source.supportsOnlineSearch && path == null
    var query by rememberSaveable { mutableStateOf("") }
    var submittedQuery by rememberSaveable { mutableStateOf("") }
    var onlineCategory by remember { mutableStateOf<OnlineBookCategory?>(null) }
    var onlineCategories by remember { mutableStateOf(emptyList<OnlineBookCategory>()) }
    val requestUrl = path?.url ?: source.onlineSearch(submittedQuery, onlineCategory?.id) ?: source.url
    var category by remember(requestUrl) { mutableStateOf<String?>(null) }
    var filter by remember { mutableStateOf(false) }
    var page by remember(requestUrl) { mutableStateOf<BookCatalogPage?>(null) }
    var visited by remember(requestUrl) { mutableStateOf(emptySet<String>()) }
    var pending by remember(requestUrl) { mutableStateOf(true) }
    var failed by remember(requestUrl) { mutableStateOf(false) }
    var retry by remember(requestUrl) { mutableIntStateOf(0) }
    var loadUrl by remember(requestUrl) { mutableStateOf(requestUrl) }

    fun submitSearch() {
        if (remoteSearch) {
            val nextQuery = query.trim()
            if (nextQuery == submittedQuery && failed) retry++
            submittedQuery = nextQuery
        }
        focus.clearFocus()
    }

    BackHandler(visible && routes.isNotEmpty()) { routes.removeAt(routes.lastIndex) }
    LaunchedEffect(visible, source, requestUrl, loadUrl, retry) {
        if (!visible) return@LaunchedEffect
        // Returning to the tab keeps the already displayed result rather than re-fetching it.
        if (loadUrl in visited && !failed) return@LaunchedEffect
        pending = true
        failed = false
        try {
            val more = withContext(Dispatchers.IO) { store.load(source, loadUrl) }
            val previous = page
            if (more.onlineCategories.isNotEmpty()) onlineCategories = more.onlineCategories
            visited = visited + loadUrl
            page = BookCatalogPage((previous?.books.orEmpty() + more.books).distinctBy { it.key },
                (previous?.sections.orEmpty() + more.sections).distinctBy { it.url },
                more.next?.takeUnless { it in visited || it == source.url })
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            failed = true
        } finally {
            pending = false
        }
    }

    val categories = remember(page) { page?.books.orEmpty().flatMap { it.categories }.distinct().sorted() }
    val localQuery = query.takeIf { !remoteSearch && path == null }.orEmpty()
    val results = remember(page, category, localQuery) {
        page?.books.orEmpty().filter { it.matches(localQuery, category) }
    }
    val sections = page?.sections.orEmpty()
    val next = page?.next
    Column(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxWidth().background(Brush.verticalGradient(listOf(
            colors.primaryContainer.copy(alpha = .9f), colors.background)))
            .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween) {
                if (path == null) Text("Buku", style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.weight(1f))
                else {
                    IconButton(onClick = { routes.removeAt(routes.lastIndex) }) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Kembali ke bagian sebelumnya")
                    }
                    Text(path.name, style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f),
                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            if (path == null) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(query, { query = it.take(180) }, modifier = Modifier.weight(1f),
                        placeholder = { Text("Cari judul atau penulis", maxLines = 1) },
                        leadingIcon = {
                            if (remoteSearch) IconButton(onClick = ::submitSearch) { Icon(Icons.Rounded.Search, "Cari buku online") }
                            else Icon(Icons.Rounded.Search, "Cari di hasil yang dimuat")
                        },
                        trailingIcon = if (query.isEmpty()) null else {{
                            IconButton({ query = ""; submittedQuery = "" }) {
                                Icon(Icons.Rounded.Close, "Hapus pencarian")
                            }
                        }},
                        shape = CircleShape, singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = { submitSearch() }),
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedContainerColor = colors.surface.copy(alpha = .6f),
                            focusedContainerColor = colors.surface))
                    FilledTonalIconButton(onClick = { filter = true }, enabled = categories.isNotEmpty() || onlineCategories.isNotEmpty(),
                        modifier = Modifier.size(52.dp)) { Icon(Icons.Rounded.FilterList, "Filter kategori") }
                }
                Text(if (remoteSearch) "Pencarian online · tekan Cari"
                    else "Pencarian hanya pada halaman yang sudah dimuat",
                    color = colors.onSurfaceVariant, style = MaterialTheme.typography.labelMedium)
            }
            if (path == null) (onlineCategory?.title ?: category)?.let { selected ->
                InputChip(selected = true, onClick = { category = null; onlineCategory = null }, label = { Text(selected) },
                    trailingIcon = { Icon(Icons.Rounded.Close, "Hapus filter", Modifier.size(16.dp)) })
            }
        }
        LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(sections, key = { "section:${it.url}" }) { item ->
                Surface(onClick = { if (routes.none { it.url == item.url }) routes.add(item) },
                    shape = RoundedCornerShape(14.dp), color = colors.surfaceContainer) {
                    Text(item.name, Modifier.fillMaxWidth().padding(16.dp), style = MaterialTheme.typography.titleMedium)
                }
            }
            items(results, key = { "book:${it.key}" }) { book ->
                BookCatalogCard(book, onDownload, onOpenSite) { detail ->
                    if (routes.none { it.url == detail }) routes.add(BookCatalogSection(book.title, detail))
                }
            }
            item {
                if (pending) LinearProgressIndicator(Modifier.fillMaxWidth().padding(vertical = 16.dp))
                else if (failed) {
                    Text("Katalog tidak dapat dimuat.", modifier = Modifier.padding(top = 12.dp))
                    TextButton(onClick = { retry++ }) { Text("Coba lagi") }
                } else {
                    if (results.isEmpty() && sections.isEmpty()) {
                        Text(when {
                            category != null || localQuery.isNotBlank() -> "Buku tidak ditemukan di halaman yang dimuat."
                            remoteSearch && (submittedQuery.isNotBlank() || onlineCategory != null) && next == null -> "Tidak ada hasil dari sumber."
                            remoteSearch && (submittedQuery.isNotBlank() || onlineCategory != null) -> "Belum ada hasil di halaman ini."
                            else -> "Belum ada buku di bagian ini."
                        }, Modifier.padding(12.dp),
                            color = colors.onSurfaceVariant)
                    }
                    if (next != null) TextButton(onClick = { loadUrl = next }) { Text("Muat halaman berikutnya") }
                }
            }
        }
    }
    if (filter) TuturiumSheet(onDismissRequest = { filter = false }, containerColor = colors.surfaceContainer) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 32.dp)) {
            Text("Kategori", style = MaterialTheme.typography.titleLarge)
            LazyColumn(Modifier.heightIn(max = 400.dp)) {
                item {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = category == null && onlineCategory == null,
                            onClick = { category = null; onlineCategory = null; filter = false },
                            label = { Text("Semua") })
                        if (onlineCategories.isNotEmpty()) {
                            for (option in onlineCategories) FilterChip(selected = onlineCategory == option,
                                onClick = { onlineCategory = option; filter = false },
                                label = { Text(option.title) })
                        } else for (name in categories) {
                            FilterChip(selected = category == name, onClick = { category = name; filter = false },
                                label = { Text(name) })
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BookCatalogCard(book: BookCatalogEntry, onDownload: (BookCatalogEntry) -> Unit,
    onOpenSite: (String) -> Unit, onViewDetail: (String) -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), color = colors.surfaceContainer) {
        Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(13.dp)) {
            Box(Modifier.width(72.dp).aspectRatio(.67f).clip(RoundedCornerShape(6.dp))
                .background(colors.secondaryContainer), contentAlignment = Alignment.Center) {
                var imageReady by remember(book.cover) { mutableStateOf(false) }
                if (!imageReady) Icon(Icons.Rounded.MenuBook, null, tint = colors.onSecondaryContainer)
                if (book.cover != null) AsyncImage(model = book.cover, contentDescription = "Sampul ${book.title}",
                    modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Fit,
                    onSuccess = { imageReady = true }, onError = { imageReady = false })
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                if (book.authors.isNotBlank()) Text(book.authors, style = MaterialTheme.typography.labelMedium,
                    color = colors.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(book.title, style = MaterialTheme.typography.titleMedium, maxLines = 2,
                    overflow = TextOverflow.Ellipsis)
                if (book.summary.isNotBlank()) Text(book.summary, style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                val metadata = listOfNotNull(book.language?.split(",")?.joinToString(", ") { code ->
                    Locale.forLanguageTag(code.trim()).getDisplayLanguage(Locale.forLanguageTag("id"))
                        .ifBlank { code.trim() }
                }, book.pages?.let { "$it halaman" })
                if (metadata.isNotEmpty()) Text(metadata.joinToString(" · "),
                    style = MaterialTheme.typography.labelMedium, color = colors.onSurfaceVariant)
                val action: (() -> Unit)? = when {
                    book.file != null -> {{ onDownload(book) }}
                    book.detail != null -> {{ onViewDetail(book.detail) }}
                    book.site != null -> {{ onOpenSite(book.site) }}
                    else -> null
                }
                if (book.detail != null && book.site != null) TextButton(onClick = { onOpenSite(book.site) },
                    modifier = Modifier.align(Alignment.End)) { Text("Buka di situs") }
                if (action != null) TextButton(onClick = action, contentPadding = PaddingValues(horizontal = 6.dp),
                    modifier = Modifier.align(Alignment.End).heightIn(min = 48.dp)) {
                    if (book.file != null) {
                        Icon(Icons.Rounded.Download, null, Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                    }
                    Text(when {
                        book.file != null -> "Unduh"
                        book.detail != null -> "Lihat buku"
                        else -> "Buka di situs"
                    })
                }
            }
        }
    }
}
