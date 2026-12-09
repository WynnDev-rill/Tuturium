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
import androidx.compose.foundation.border
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.rememberLazyListState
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
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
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
    var activeSources by remember(store) { mutableStateOf(store.activeSources()) }
    var chosenId by rememberSaveable { mutableStateOf<String?>(null) }
    LaunchedEffect(visible) { if (visible) activeSources = store.activeSources() }
    val active = activeSources.firstOrNull { it.id == chosenId } ?: activeSources.firstOrNull()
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
        } else {
            if (activeSources.size > 1) Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                activeSources.forEach { source ->
                    FilterChip(selected = active.id == source.id, onClick = { chosenId = source.id },
                        label = { Text(source.name) })
                }
            }
            key(active.id) {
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
}

@Composable
internal fun BookSourcesSettings(onBack: () -> Unit, onManage: () -> Unit, onCatalog: () -> Unit) {
    val context = LocalContext.current
    val store = remember(context) { BookSources(context) }
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        ModernDetailHeader("Sumber buku", onBack)
        BookSourcesSettingRow(Icons.Rounded.Settings, "Kelola sumber",
            store.activeSources().let { if (it.isEmpty()) "Belum ada sumber aktif"
                else if (it.size == 1) "Aktif: ${it.first().name}" else "${it.size} sumber aktif" }, onManage)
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
    var active by remember(store) { mutableStateOf(store.activeSources()) }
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
                showStatus("Sumber ditambahkan. Centang sumber untuk mengaktifkannya.")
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
        }.sortedWith(compareBy<BookSource> { active.none { selected -> selected.id == it.id } }.thenBy { it.name.lowercase(Locale.ROOT) })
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
        if (!catalog && sources.isNotEmpty()) Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("${active.size} dari ${sources.size} aktif", Modifier.weight(1f),
                style = MaterialTheme.typography.bodySmall)
            TextButton(onClick = {
                store.setActiveSources(if (active.size == sources.size) emptyList() else sources)
                active = store.activeSources()
            }) { Text(if (active.size == sources.size) "Nonaktifkan semua" else "Aktifkan semua") }
        }
        LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(vertical = 10.dp)) {
            if (visibleSources.isEmpty()) item {
                Text("Sumber tidak ditemukan.", Modifier.padding(20.dp))
            }
            items(visibleSources, key = { it.id }) { source ->
                val selected = active.any { it.id == source.id }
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
                                active = store.activeSources()
                            }) { Icon(Icons.Rounded.Close, "Hapus sumber ${source.name}") }
                            if (catalog) {
                                val added = sources.any { it.id == source.id }
                                TextButton(enabled = !added, onClick = {
                                    store.install(source)
                                    if (active.isEmpty()) { store.toggle(source); active = store.activeSources() }
                                    sources = store.managed()
                                }) { Text(if (selected) "Aktif" else if (added) "Ditambahkan" else "Tambah") }
                            }
                            else Checkbox(checked = selected, onCheckedChange = {
                                store.toggle(source); active = store.activeSources()
                            }, modifier = Modifier.semantics { contentDescription = "Aktifkan sumber ${source.name}" })
                        }
                    },
                    colors = ListItemDefaults.colors(containerColor = Color.Transparent)
                )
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
    val listState = rememberLazyListState()
    var selectedBook by remember { mutableStateOf<BookCatalogEntry?>(null) }
    val ratingsSeen = remember { mutableStateMapOf<String, CatalogWorkRating>() }
    val routes = remember { mutableStateListOf<BookCatalogSection>() }
    val path = routes.lastOrNull()
    val remoteSearch = source.supportsOnlineSearch && path == null
    var query by rememberSaveable { mutableStateOf("") }
    var submittedQuery by rememberSaveable { mutableStateOf("") }
    var onlineCategory by remember { mutableStateOf<OnlineBookCategory?>(null) }
    var onlineCategories by remember { mutableStateOf(emptyList<OnlineBookCategory>()) }
    val requestUrl = path?.url ?: source.onlineSearch(submittedQuery, onlineCategory?.id) ?: source.url
    var category by remember { mutableStateOf<String?>(null) }
    var filter by remember { mutableStateOf(false) }
    var genreQuery by rememberSaveable { mutableStateOf("") }
    var languageFilter by rememberSaveable { mutableStateOf<String?>(null) }
    var formatFilter by rememberSaveable { mutableStateOf<String?>(null) }
    var sort by rememberSaveable { mutableStateOf("Urutan sumber") }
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

    val categories = remember(page, onlineCategories, category, onlineCategory) {
        val remote = onlineCategories.map { BookGenreOption(bookGenreLabel(it.title), it) }
        val local = page?.books.orEmpty().flatMap { it.categories }
            .map { BookGenreOption(bookGenreLabel(it)) }
        (remote + local + listOfNotNull(category?.let { BookGenreOption(it) },
            onlineCategory?.let { BookGenreOption(bookGenreLabel(it.title), it) }))
            .filter { it.label.isNotBlank() }.distinctBy { it.label.lowercase(Locale.ROOT) }
            .sortedBy { it.label.lowercase(Locale.ROOT) }
    }
    val selectedLabel = onlineCategory?.let { bookGenreLabel(it.title) } ?: category
    fun chooseGenre(option: BookGenreOption?) {
        onlineCategory = option?.online
        category = option?.takeIf { it.online == null }?.label
        filter = false
        focus.clearFocus()
    }
    val localQuery = query.takeIf { !remoteSearch && path == null }.orEmpty()
    val languageChoices = remember(page, languageFilter) {
        (page?.books.orEmpty().flatMap { it.bookLanguages() } + listOfNotNull(languageFilter))
            .distinct().sortedBy(::catalogLanguageLabel)
    }
    val formatChoices = remember(page, formatFilter) {
        (page?.books.orEmpty().flatMap { book -> book.availableFiles.map { it.format.label() } } +
            listOfNotNull(formatFilter)).distinct().sorted()
    }
    val results = remember(page, category, localQuery, languageFilter, formatFilter, sort) {
        val items = page?.books.orEmpty().filter { book ->
            book.matches(localQuery, null) && (
                (category == null || book.categories.any { bookGenreLabel(it) == category }) &&
                (languageFilter?.let { it in book.bookLanguages() } != false) &&
                (formatFilter == null || book.availableFiles.any { it.format.label() == formatFilter }))
        }
        when (sort) {
            "Judul A–Z" -> items.sortedBy { it.title.lowercase(Locale.ROOT) }
            "Judul Z–A" -> items.sortedByDescending { it.title.lowercase(Locale.ROOT) }
            "Penulis A–Z" -> items.sortedWith(compareBy<BookCatalogEntry> { it.authors.isBlank() }
                .thenBy { it.authors.lowercase(Locale.ROOT) })
            else -> items
        }
    }
    val sections = page?.sections.orEmpty()
    val next = page?.next
    selectedBook?.let { book ->
        BookCatalogDetail(source, book, store, onBack = { selectedBook = null },
            onDownload = onDownload, onOpenSite = onOpenSite,
            onRating = { isbn, rating -> ratingsSeen[isbn] = rating },
            onTopic = { topic ->
                selectedBook = null
                val option = categories.firstOrNull { it.label == topic } ?: BookGenreOption(topic)
                chooseGenre(option)
            })
        return
    }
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
                CompactCatalogSearch(
                    value = query,
                    placeholder = if (source.provider == BookProvider.ASIS) "Cari judul buku" else "Cari judul atau penulis",
                    onValueChange = { query = it.take(180) },
                    onSubmit = ::submitSearch,
                    onClear = { query = ""; submittedQuery = "" }
                )
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { genreQuery = ""; filter = true },
                        contentPadding = PaddingValues(horizontal = 12.dp)) {
                        Icon(Icons.Rounded.FilterList, null, Modifier.size(17.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Kategori")
                    }
                    FilterChip(selected = selectedLabel == null, onClick = { chooseGenre(null) },
                        label = { Text("Semua") })
                    val quick = listOfNotNull(categories.firstOrNull { it.label == selectedLabel }) +
                        categories.take(12)
                    quick.distinctBy { it.label }.forEach { option ->
                        FilterChip(selected = selectedLabel == option.label,
                            onClick = { chooseGenre(if (selectedLabel == option.label) null else option) },
                            label = { Text(option.label, maxLines = 1, overflow = TextOverflow.Ellipsis) })
                    }
                }
                if ((!remoteSearch && query.isNotBlank()) || category != null || languageFilter != null ||
                    formatFilter != null || sort != "Urutan sumber") {
                    Text("Hanya pada buku yang sudah dimuat", color = colors.onSurfaceVariant,
                        style = MaterialTheme.typography.labelSmall)
                }
            }
        }
        LazyColumn(Modifier.weight(1f), state = listState,
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(sections, key = { "section:${it.url}" }) { item ->
                Surface(onClick = { if (routes.none { it.url == item.url }) routes.add(item) },
                    shape = RoundedCornerShape(14.dp), color = colors.surfaceContainer) {
                    Text(item.name, Modifier.fillMaxWidth().padding(16.dp), style = MaterialTheme.typography.titleMedium)
                }
            }
            items(results, key = { "book:${it.key}" }) { book ->
                BookCatalogCard(book, onDownload, onOpenSite,
                    catalogRatingIsbn(book.isbn)?.let { ratingsSeen[it] }) { selectedBook = book }
            }
            item {
                if (pending) LinearProgressIndicator(Modifier.fillMaxWidth().padding(vertical = 16.dp))
                else if (failed) {
                    Text("Katalog tidak dapat dimuat.", modifier = Modifier.padding(top = 12.dp))
                    TextButton(onClick = { retry++ }) { Text("Coba lagi") }
                } else {
                    if (results.isEmpty() && sections.isEmpty()) {
                        Text(when {
                            category != null || languageFilter != null || formatFilter != null || localQuery.isNotBlank() -> "Buku tidak ditemukan di halaman yang dimuat."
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
        var draftGenre by remember { mutableStateOf(categories.firstOrNull { it.label == selectedLabel }) }
        var draftLanguage by remember { mutableStateOf(languageFilter) }
        var draftFormat by remember { mutableStateOf(formatFilter) }
        var draftSort by remember { mutableStateOf(sort) }
        var expanded by remember { mutableStateOf(false) }
        val filteredGenres = categories.filter { it.label.contains(genreQuery.trim(), ignoreCase = true) }
        val genres = if (expanded) filteredGenres else
            (listOfNotNull(draftGenre) + filteredGenres.take(8)).distinctBy { it.label }
        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Kategori buku", style = MaterialTheme.typography.titleLarge)
            Column(Modifier.fillMaxWidth().heightIn(max = 450.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)) {
                CatalogFilterChoice("Urutkan", draftSort,
                    listOf("Urutan sumber", "Judul A–Z", "Judul Z–A", "Penulis A–Z")) { draftSort = it }
                if (languageChoices.isNotEmpty()) {
                    val labels = languageChoices.associateBy(::catalogLanguageLabel)
                    CatalogFilterChoice("Bahasa", draftLanguage?.let(::catalogLanguageLabel) ?: "Semua bahasa",
                        listOf("Semua bahasa") + labels.keys) { draftLanguage = labels[it] }
                }
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("Genre dan topik", Modifier.weight(1f), style = MaterialTheme.typography.titleSmall)
                    if (categories.size > 8) TextButton(onClick = {
                        expanded = !expanded
                        if (!expanded) genreQuery = ""
                    }) { Text(if (expanded) "Ringkas" else "Lihat semua") }
                }
                if (expanded) CompactCatalogSearch(genreQuery, "Ketik nama genre", { genreQuery = it.take(80) },
                    onSubmit = { focus.clearFocus() }, onClear = { genreQuery = "" })
                if (categories.isEmpty()) Text("Belum ada genre dari sumber ini.",
                    color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                else FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = draftGenre == null, onClick = { draftGenre = null },
                        label = { Text("Semua") })
                    genres.forEach { option ->
                        FilterChip(selected = draftGenre?.label == option.label,
                            onClick = { draftGenre = if (draftGenre?.label == option.label) null else option },
                            label = { Text(option.label, maxLines = 1, overflow = TextOverflow.Ellipsis) })
                    }
                }
                if (expanded && filteredGenres.isEmpty()) Text("Genre tidak ditemukan.",
                    color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                if (formatChoices.isNotEmpty()) {
                    Text("Format unduhan", style = MaterialTheme.typography.titleSmall)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = draftFormat == null, onClick = { draftFormat = null },
                            label = { Text("Semua") })
                        formatChoices.forEach { option ->
                            FilterChip(selected = draftFormat == option, onClick = { draftFormat = option },
                                label = { Text(option) })
                        }
                    }
                }
                Text("Urutan, bahasa, dan format berlaku pada hasil yang sudah dimuat.",
                    color = colors.onSurfaceVariant, style = MaterialTheme.typography.labelSmall)
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = {
                    draftGenre = null; draftLanguage = null; draftFormat = null
                    draftSort = "Urutan sumber"; genreQuery = ""
                }, modifier = Modifier.weight(1f)) { Text("Reset") }
                Button(onClick = {
                    languageFilter = draftLanguage; formatFilter = draftFormat; sort = draftSort
                    chooseGenre(draftGenre)
                }, modifier = Modifier.weight(1f)) { Text("Terapkan") }
            }
        }
    }
}

@Composable
private fun CatalogFilterChoice(title: String, selected: String, choices: List<String>,
    onSelect: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(title, style = MaterialTheme.typography.titleSmall)
        Box {
            OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)) {
                Text(selected, Modifier.weight(1f))
                Icon(Icons.Rounded.ArrowDropDown, null)
            }
            DropdownMenu(expanded, onDismissRequest = { expanded = false }) {
                choices.forEach { choice ->
                    DropdownMenuItem(text = { Text(choice) }, onClick = {
                        onSelect(choice); expanded = false
                    })
                }
            }
        }
    }
}

private fun BookCatalogEntry.bookLanguages() = language.orEmpty().split(',')
    .map { it.trim().lowercase(Locale.ROOT) }.filter { it.isNotBlank() }

private fun catalogLanguageLabel(code: String): String =
    Locale.forLanguageTag(code).getDisplayLanguage(Locale.forLanguageTag("id"))
        .replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.ROOT) else it.toString() }
        .ifBlank { code }

private data class BookGenreOption(val label: String, val online: OnlineBookCategory? = null)

@Composable
private fun CompactCatalogSearch(value: String, placeholder: String, onValueChange: (String) -> Unit,
    onSubmit: () -> Unit, onClear: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val style = MaterialTheme.typography.bodyMedium
    BasicTextField(value, onValueChange, Modifier.fillMaxWidth().semantics { contentDescription = placeholder },
        singleLine = true, textStyle = style.copy(color = colors.onSurface),
        cursorBrush = SolidColor(colors.primary),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { onSubmit() }),
        decorationBox = { text ->
            Box(Modifier.fillMaxWidth().heightIn(min = 48.dp), contentAlignment = Alignment.Center) {
                Box(Modifier.fillMaxWidth().matchParentSize().padding(vertical = 4.dp)
                    .clip(CircleShape).background(colors.surface.copy(alpha = .7f))
                    .border(1.dp, colors.outlineVariant, CircleShape))
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onSubmit, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Rounded.Search, "Cari", Modifier.size(20.dp))
                    }
                    Box(Modifier.weight(1f).padding(end = if (value.isBlank()) 14.dp else 0.dp)) {
                        if (value.isBlank()) Text(placeholder, style = style, maxLines = 1,
                            color = colors.onSurfaceVariant, overflow = TextOverflow.Ellipsis)
                        text()
                    }
                    if (value.isNotEmpty()) IconButton(onClick = onClear, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Rounded.Close, "Hapus pencarian", Modifier.size(18.dp))
                    }
                }
            }
        })
}

private fun BookFileFormat.label() = extension.uppercase(Locale.ROOT)
private fun BookCatalogEntry.metaLabels() = listOfNotNull(
    pages?.let { "$it halaman" },
    bookLanguages().takeIf { it.isNotEmpty() }?.joinToString(", ", transform = ::catalogLanguageLabel),
    editionYear?.toString()
)

@Composable
private fun CatalogCover(book: BookCatalogEntry, width: androidx.compose.ui.unit.Dp) {
    val colors = MaterialTheme.colorScheme
    Box(Modifier.width(width).aspectRatio(.67f).clip(RoundedCornerShape(10.dp))
        .background(colors.secondaryContainer), contentAlignment = Alignment.Center) {
        var imageReady by remember(book.cover) { mutableStateOf(false) }
        if (!imageReady) Icon(Icons.Rounded.MenuBook, null, tint = colors.onSecondaryContainer)
        if (book.cover != null) AsyncImage(book.cover, "Sampul ${book.title}",
            modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Fit,
            onSuccess = { imageReady = true }, onError = { imageReady = false })
    }
}

@Composable
private fun BookCatalogCard(book: BookCatalogEntry, onDownload: (BookCatalogEntry) -> Unit,
    onOpenSite: (String) -> Unit, rating: CatalogWorkRating?, onViewDetail: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(onClick = onViewDetail, modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp), color = colors.surfaceContainer) {
        Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(13.dp)) {
            CatalogCover(book, 72.dp)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(book.title, style = MaterialTheme.typography.titleMedium,
                    maxLines = 2, overflow = TextOverflow.Ellipsis)
                val attribution = listOfNotNull(book.authors.takeIf(String::isNotBlank), book.publisher)
                if (attribution.isNotEmpty()) Text(attribution.joinToString(" · "),
                    style = MaterialTheme.typography.labelMedium, color = colors.onSurfaceVariant,
                    maxLines = 2, overflow = TextOverflow.Ellipsis)
                val metadata = book.metaLabels()
                if (metadata.isNotEmpty()) Text(metadata.joinToString(" · "),
                    style = MaterialTheme.typography.labelMedium, color = colors.onSurfaceVariant)
                if (rating != null) CatalogRatingLabel(rating)
                if (book.summary.isNotBlank()) Text(book.summary, style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Box(Modifier.align(Alignment.End)) {
                    BookDownloadAction(book, onDownload, onOpenSite = onOpenSite,
                        onViewDetail = onViewDetail, compact = true)
                }
            }
        }
    }
}

@Composable
private fun CatalogRatingLabel(rating: CatalogWorkRating) {
    val score = String.format(Locale.forLanguageTag("id-ID"), "%.1f", rating.average)
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Icon(Icons.Rounded.Star, contentDescription = null, modifier = Modifier.size(15.dp),
            tint = MaterialTheme.colorScheme.tertiary)
        Text("$score/5 · ${rating.count} penilaian · Open Library (karya)",
            style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BookCatalogDetail(source: BookSource, initial: BookCatalogEntry, store: BookSources,
    onBack: () -> Unit, onDownload: (BookCatalogEntry) -> Unit, onOpenSite: (String) -> Unit,
    onRating: (String, CatalogWorkRating) -> Unit, onTopic: (String) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val context = LocalContext.current
    var detail by remember(initial.key) { mutableStateOf<BookCatalogEntry?>(null) }
    var failed by remember(initial.key) { mutableStateOf(false) }
    var pending by remember(initial.key) { mutableStateOf(initial.detail != null) }
    var retry by remember(initial.key) { mutableIntStateOf(0) }
    var actions by remember { mutableStateOf(false) }
    var summaryExpanded by rememberSaveable(initial.key) { mutableStateOf(false) }
    val book = detail ?: initial
    val site = book.site ?: initial.site
    val isbn = catalogRatingIsbn(book.isbn ?: initial.isbn)
    var rating by remember(isbn) { mutableStateOf<CatalogWorkRating?>(null) }
    LaunchedEffect(isbn) {
        if (isbn != null) {
            rating = CatalogRatings.lookup(context.applicationContext, isbn)
            rating?.let { onRating(isbn, it) }
        }
    }
    val tags = book.categories.map(::bookGenreLabel).filter(String::isNotBlank).distinct()
    BackHandler(onBack = onBack)
    LaunchedEffect(initial.detail, retry) {
        val address = initial.detail ?: return@LaunchedEffect
        pending = true
        failed = false
        try {
            val page = withContext(Dispatchers.IO) { store.load(source, address) }
            detail = page.books.firstOrNull { it.site != null && it.site == initial.site }
                ?: page.books.firstOrNull { it.title.equals(initial.title, ignoreCase = true) }
                ?: page.books.singleOrNull()?.takeIf { it.availableFiles.isNotEmpty() && page.sections.isEmpty() }
            failed = detail == null
        } catch (c: CancellationException) {
            throw c
        } catch (_: Exception) {
            failed = true
        } finally {
            pending = false
        }
    }
    Column(Modifier.fillMaxSize().background(colors.background)) {
        Row(Modifier.fillMaxWidth().background(colors.surfaceContainer).padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically) {
            IconButton(onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Kembali ke buku") }
            Text("Detail buku", Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
            if (site != null || tags.isNotEmpty() || book.isbn != null) Box {
                IconButton({ actions = true }) { Icon(Icons.Rounded.MoreVert, "Opsi buku") }
                DropdownMenu(actions, onDismissRequest = { actions = false }) {
                    if (site != null) {
                        DropdownMenuItem(text = { Text("Buka di situs sumber") }, onClick = {
                            actions = false; onOpenSite(site)
                        })
                        DropdownMenuItem(text = { Text("Bagikan tautan buku") },
                            leadingIcon = { Icon(Icons.Rounded.Share, null) }, onClick = {
                                actions = false
                                context.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND)
                                    .setType("text/plain").putExtra(Intent.EXTRA_TEXT, "${book.title}\n$site"),
                                    "Bagikan buku"))
                            })
                    }
                    if (book.isbn != null) DropdownMenuItem(text = { Text("Salin ISBN") }, onClick = {
                        actions = false
                        context.getSystemService(android.content.ClipboardManager::class.java)
                            .setPrimaryClip(android.content.ClipData.newPlainText("ISBN", book.isbn))
                    })
                    if (tags.isNotEmpty()) DropdownMenuItem(text = { Text("Buku dengan genre serupa") },
                        onClick = { actions = false; onTopic(tags.first()) })
                }
            }
        }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            Row(Modifier.fillMaxWidth().background(Brush.verticalGradient(listOf(
                colors.primaryContainer, colors.background))).padding(18.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically) {
                CatalogCover(book.copy(cover = book.cover ?: initial.cover), 104.dp)
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(book.title, style = MaterialTheme.typography.headlineSmall)
                    if (book.authors.isNotBlank()) Text(book.authors, color = colors.onSurfaceVariant)
                    BookDownloadAction(book, onDownload, onOpenSite, onViewDetail = { retry++ },
                        compact = false, pending = pending)
                }
            }
            Column(Modifier.padding(horizontal = 18.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)) {
                if (pending) LinearProgressIndicator(Modifier.fillMaxWidth())
                if (failed) {
                    Text("Informasi lengkap belum dapat dimuat.", color = colors.onSurfaceVariant)
                    TextButton({ retry++ }) { Text("Coba lagi") }
                }
                val rows = listOfNotNull(
                    "Sumber" to source.name,
                    book.publisher?.let { "Penerbit" to it },
                    book.editionYear?.let { "Tahun edisi" to it.toString() },
                    book.pages?.let { "Halaman" to it.toString() },
                    book.bookLanguages().takeIf { it.isNotEmpty() }?.let {
                        "Bahasa" to it.joinToString(", ", transform = ::catalogLanguageLabel)
                    },
                    book.isbn?.let { "ISBN" to it },
                    book.availableFiles.takeIf { it.isNotEmpty() }?.let {
                        "Format" to it.joinToString(" · ") { option -> option.format.label() }
                    }
                )
                Surface(shape = RoundedCornerShape(16.dp), color = colors.surfaceContainer) {
                    Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        rows.forEach { (label, value) ->
                            Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(label, Modifier.weight(.36f), style = MaterialTheme.typography.bodySmall,
                                    color = colors.onSurfaceVariant)
                                Text(value, Modifier.weight(.64f), style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
                rating?.let { CatalogRatingLabel(it) }
                if (book.summary.isNotBlank()) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text("Sinopsis", Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                        if (book.summary.length > 280) TextButton({ summaryExpanded = !summaryExpanded }) {
                            Text(if (summaryExpanded) "Ringkas" else "Selengkapnya")
                        }
                    }
                    Text(book.summary, maxLines = if (summaryExpanded) Int.MAX_VALUE else 5,
                        overflow = TextOverflow.Ellipsis, color = colors.onSurfaceVariant)
                }
                if (tags.isNotEmpty()) {
                    Text("Genre dan topik", style = MaterialTheme.typography.titleMedium)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        tags.forEach { tag ->
                            FilterChip(selected = false, onClick = { onTopic(tag) }, label = { Text(tag) })
                        }
                    }
                }
                Spacer(Modifier.height(30.dp))
            }
        }
    }
}

@Composable
private fun BookDownloadAction(book: BookCatalogEntry, onDownload: (BookCatalogEntry) -> Unit,
    onOpenSite: (String) -> Unit, onViewDetail: () -> Unit, compact: Boolean, pending: Boolean = false) {
    val files = book.availableFiles
    val site = book.site
    var formats by remember { mutableStateOf(false) }
    val action: (() -> Unit)? = when {
        files.size > 1 -> {{ formats = true }}
        files.size == 1 -> {{ onDownload(book.forDownload(files.single())) }}
        book.detail != null && compact -> onViewDetail
        site != null && !pending -> {{ onOpenSite(site) }}
        else -> null
    }
    if (action != null) {
        val label = when {
            files.size > 1 -> "Unduh"
            files.size == 1 -> "Unduh ${files.single().format.label()}"
            book.detail != null && compact -> "Lihat detail"
            else -> "Buka di situs"
        }
        Box {
            val buttonContent: @Composable RowScope.() -> Unit = {
                if (files.isNotEmpty()) {
                    Icon(Icons.Rounded.Download, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                }
                Text(label)
                if (files.size > 1) Icon(Icons.Rounded.ArrowDropDown, null, Modifier.size(16.dp))
            }
            if (compact) TextButton(action, content = buttonContent)
            else Button(action, content = buttonContent)
            DropdownMenu(formats, onDismissRequest = { formats = false }) {
                files.forEach { option ->
                    DropdownMenuItem(text = { Text("Unduh ${option.format.label()}") },
                        onClick = { formats = false; onDownload(book.forDownload(option)) })
                }
            }
        }
    }
}
