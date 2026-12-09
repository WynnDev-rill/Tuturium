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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Settings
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
internal fun BookCatalogScreen(visible: Boolean, onSources: () -> Unit, showStatus: (String) -> Unit) {
    val context = LocalContext.current
    val store = remember(context) { BookSources(context) }
    val active = remember(store) { store.active() }
    var pendingDownload by remember { mutableStateOf<BookCatalogEntry?>(null) }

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
    Column(Modifier.fillMaxSize().background(colors.background)) {
        if (active == null) {
            Text("Buku", style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp))
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Column(Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Icon(Icons.Rounded.MenuBook, null, Modifier.size(38.dp), tint = colors.primary)
                    Text("Belum ada sumber aktif", style = MaterialTheme.typography.titleMedium)
                    Text("Tambahkan katalog dari Sumber buku untuk mulai menjelajah.")
                    TextButton(onClick = onSources) { Text("Buka pengaturan sumber buku") }
                }
            }
        } else key(active.id) {
            ActiveBookCatalog(active, store, visible,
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

@Composable
internal fun BookSourcesSettings(onBack: () -> Unit, onManage: () -> Unit, onCatalog: () -> Unit) {
    val context = LocalContext.current
    val store = remember(context) { BookSources(context) }
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        ModernDetailHeader("Sumber buku", onBack)
        BookSourcesSettingRow(Icons.Rounded.Settings, "Kelola sumber",
            store.active()?.let { "Aktif: ${it.name}" } ?: "Belum ada sumber aktif", onManage)
        BookSourcesSettingRow(Icons.Rounded.MenuBook, "Sumber katalog",
            "Pilih penyedia buku online", onCatalog)
    }
}

@Composable
private fun BookSourcesSettingRow(icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String, subtitle: String, onClick: () -> Unit) {
    TextButton(onClick = onClick,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
        shape = RoundedCornerShape(12.dp)) {
        Icon(icon, null, Modifier.size(25.dp))
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f).padding(vertical = 9.dp)) {
            Text(title, color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.titleMedium)
            Text(subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
        }
        Icon(Icons.Rounded.ChevronRight, null)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ManageBookSourcesScreen(catalog: Boolean, onBack: () -> Unit, showStatus: (String) -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val store = remember(context) { BookSources(context) }
    var sources by remember(store) { mutableStateOf(store.managed()) }
    var active by remember(store) { mutableStateOf(store.active()) }
    var addingLink by rememberSaveable { mutableStateOf(false) }
    var link by rememberSaveable { mutableStateOf("") }
    var linkError by remember { mutableStateOf<String?>(null) }
    var showAdd by remember { mutableStateOf(false) }
    var query by rememberSaveable { mutableStateOf("") }
    var language by rememberSaveable { mutableStateOf<String?>(null) }

    fun saveSource(source: BookSource) {
        store.add(source)
        sources = store.managed()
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
                showStatus("Sumber ditambahkan. Pilih tombol radio untuk mengaktifkannya.")
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                showStatus("Konektor JSON tidak dapat dibaca.")
            }
        }
    }

    val visibleSources = remember(sources, active, catalog, query, language) {
        val pool = if (catalog) builtInBookSources else sources
        pool.filter { source ->
            (language == null || source.catalogLanguage() == language) &&
                (source.name.contains(query.trim(), true) || source.url.contains(query.trim(), true))
        }.sortedWith(compareBy<BookSource> { it.id != active?.id }.thenBy { it.name.lowercase(Locale.ROOT) })
    }
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 15.dp),
            verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Kembali") }
            Text(if (catalog) "Sumber katalog" else "Kelola sumber",
                style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f).padding(start = 6.dp))
            if (!catalog) Box {
                IconButton(onClick = { showAdd = true }) { Icon(Icons.Rounded.Add, "Tambah sumber buku") }
                DropdownMenu(expanded = showAdd, onDismissRequest = { showAdd = false }) {
                    DropdownMenuItem(text = { Text("Tambah tautan katalog") },
                        leadingIcon = { Icon(Icons.Rounded.Link, null) }, onClick = {
                            showAdd = false; link = ""; linkError = null; addingLink = true
                        })
                    DropdownMenuItem(text = { Text("Impor katalog JSON") },
                        leadingIcon = { Icon(Icons.Rounded.UploadFile, null) }, onClick = {
                            showAdd = false
                            importConnector.launch(arrayOf("application/json", "text/plain", "application/octet-stream", "*/*"))
                        })
                }
            }
        }
        OutlinedTextField(query, { query = it }, label = { Text("Cari sumber") },
            leadingIcon = { Icon(Icons.Rounded.Search, null) }, singleLine = true,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp))
        if (catalog) FlowRow(Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            for (choice in listOf(null) + builtInBookSources.map { it.catalogLanguage() }.distinct().sorted()) {
                FilterChip(selected = language == choice, onClick = { language = choice },
                    label = { Text(choice ?: "Semua") })
            }
        }
        LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(vertical = 10.dp)) {
            if (visibleSources.isEmpty()) item {
                Text("Sumber tidak ditemukan.", Modifier.padding(20.dp))
            }
            items(visibleSources, key = { it.id }) { source ->
                val selected = active?.id == source.id
                ListItem(
                    headlineContent = { Text(source.name) },
                    supportingContent = {
                        Text(listOf(source.catalogLanguage(), if (selected) "Aktif" else null,
                            Uri.parse(source.url).host).filterNotNull().joinToString(" · "))
                    },
                    leadingContent = { Icon(Icons.Rounded.MenuBook, null) },
                    trailingContent = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (!catalog) IconButton(onClick = {
                                store.remove(source)
                                sources = store.managed()
                                active = store.active()
                            }) { Icon(Icons.Rounded.Close, "Hapus sumber ${source.name}") }
                            if (catalog) {
                                val added = sources.any { it.id == source.id }
                                TextButton(enabled = !added, onClick = {
                                    store.install(source)
                                    if (active == null) { store.select(source); active = source }
                                    sources = store.managed()
                                }) { Text(if (selected) "Aktif" else if (added) "Ditambahkan" else "Tambah") }
                            }
                            else RadioButton(selected = selected, onClick = {
                                store.select(source); active = source
                            })
                        }
                    },
                    colors = ListItemDefaults.colors(containerColor = Color.Transparent)
                )
            }
            if (!catalog && active != null) item {
                TextButton(onClick = { store.select(null); active = null },
                    modifier = Modifier.padding(start = 12.dp)) { Text("Nonaktifkan sumber") }
            }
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
                        placeholder = { Text(if (source.provider == BookProvider.ASIS) "Cari judul buku" else "Cari judul atau penulis", maxLines = 1) },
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
