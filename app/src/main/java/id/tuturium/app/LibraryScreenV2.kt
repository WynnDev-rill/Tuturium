package id.tuturium.app

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.DateFormat
import java.util.Date
import java.util.Locale

private val Panel = Color(0xFF202020)
private val Blue = Color(0xFF5360FA)
private val Secondary = Color(0xFF9D9D9D)
private val CompleteGreen = Color(0xFF72D99C)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryV2(model: TuturiumModel, playback: Playback, onAdd: (String?) -> Unit,
    folderRefresh: Int = 0, folder: String? = null, onFolderChanged: (String?) -> Unit = {},
    revealFolderRevision: Int = 0, active: Boolean = true) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("library_display", 0) }
    var folders by remember { mutableStateOf(FolderStore.names(context)) }
    var filter by rememberSaveable { mutableStateOf("Buku") }
    var sort by rememberSaveable { mutableStateOf(prefs.getString("sort", "Terbaru") ?: "Terbaru") }
    var layout by rememberSaveable { mutableStateOf(prefs.getString("view", "Daftar") ?: "Daftar") }
    var groupByFormat by rememberSaveable { mutableStateOf(prefs.getBoolean("group", false)) }
    var search by rememberSaveable { mutableStateOf("") }
    var searching by rememberSaveable { mutableStateOf(false) }
    var menu by remember { mutableStateOf(false) }
    var filterMenu by remember { mutableStateOf(false) }
    var selecting by remember { mutableStateOf(false) }
    var selectedIds by remember { mutableStateOf(setOf<String>()) }
    var activeFile by remember { mutableStateOf<Book?>(null) }
    var coverBookId by rememberSaveable { mutableStateOf<String?>(null) }
    val pickCover = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        val id = coverBookId
        coverBookId = null
        if (uri != null && id != null) model.changeCover(id, uri)
    }
    var moveFile by remember { mutableStateOf<Book?>(null) }
    var downloadBook by remember { mutableStateOf<Book?>(null) }
    var downloadIsPdf by remember { mutableStateOf(false) }
    val exportPdf = androidx.activity.compose.rememberLauncherForActivityResult(androidx.activity.result.contract.ActivityResultContracts.CreateDocument("application/pdf")) { uri ->
        val book = downloadBook
        downloadBook = null
        if (uri != null && book != null) model.exportBook(book, uri, true)
    }
    val exportText = androidx.activity.compose.rememberLauncherForActivityResult(androidx.activity.result.contract.ActivityResultContracts.CreateDocument("text/plain")) { uri ->
        val book = downloadBook
        downloadBook = null
        if (uri != null && book != null) model.exportBook(book, uri, false)
    }
    var renameFile by remember { mutableStateOf<Book?>(null) }
    var deleteFile by remember { mutableStateOf<Book?>(null) }
    var movingFolder by remember { mutableStateOf<String?>(null) }
    var folderOptions by remember { mutableStateOf<String?>(null) }
    var renameFolder by remember { mutableStateOf<String?>(null) }
    var deleteFolder by remember { mutableStateOf<String?>(null) }
    var folderEditor by remember { mutableStateOf(false) }
    var folderDraft by remember { mutableStateOf("") }
    var choosingForFolder by remember { mutableStateOf(false) }
    var chooseTargetForSelection by remember { mutableStateOf(false) }
    var revision by remember { mutableIntStateOf(0) }
    LaunchedEffect(folderRefresh, model.cloudRestoreRevision) {
        folders = FolderStore.names(context)
        if (folder != null && folder !in folders) onFolderChanged(null)
        revision++
    }
    var lastReveal by rememberSaveable { mutableIntStateOf(0) }
    LaunchedEffect(revealFolderRevision, active) {
        if (active && lastReveal != revealFolderRevision) {
            lastReveal = revealFolderRevision
            filter = "Buku"
            search = ""
            searching = false
        }
    }
    var groupByDate by rememberSaveable { mutableStateOf(prefs.getBoolean("group_date", false)) }
    val keyboard = LocalSoftwareKeyboardController.current
    val focus = remember { FocusRequester() }
    val allFolders = remember(folders, revision) {
        folders.sortedWith(compareByDescending<String> { FolderStore.isPinned(context, it) }
            .thenBy { it.lowercase(Locale.ROOT) })
    }
    val savingId = model.savingBookId
    val visible = remember(model.books, search, filter, folder, sort, revision, savingId) {
        sortBooks(model.books.filter { book ->
            isInLibraryFolder(FolderStore.folderOf(context, book.id), folder) &&
            ((book.id == savingId && search.isBlank()) || (matchesLibraryFilter(book, filter, BookActions.later(context, book.id)) &&
                book.title.contains(search.trim(), ignoreCase = true)))
        }, sort).sortedWith(compareByDescending<Book> { BookActions.pinned(context, it.id) })
    }
    val pinnedBooks = remember(model.books, revision) { model.books.filter { BookActions.pinned(context, it.id) }.map { it.id }.toSet() }
    val shownFolders = allFolders.filter {
        FolderStore.parentOf(context, it) == folder && it.contains(search.trim(), ignoreCase = true)
    }
    val listState = rememberLazyListState()
    val groups = if ((groupByFormat || groupByDate) && !selecting) {
        val dateFormat = DateFormat.getDateInstance(DateFormat.MEDIUM, Locale.forLanguageTag("id-ID"))
        visible.groupBy { if (groupByDate) dateFormat.format(Date(if (sort == "Terbaru") it.updated else it.created)) else it.format }
    } else null
    LaunchedEffect(active, savingId, visible, folder, filter, layout, groups) {
        if (!active || savingId == null || (filter == "Folder" && folder == null)) return@LaunchedEffect
        val columns = when (layout) { "Daftar" -> 1; "Kotak Kecil" -> 3; else -> 2 }
        var index = if (filter in listOf("Buku", "Folder")) shownFolders.size else 0
        for (group in groups?.values ?: listOf(visible)) {
            if (groups != null) index++
            val item = group.indexOfFirst { it.id == savingId }
            if (item >= 0) {
                index += item / columns
                val key = if (columns == 1) "book:$savingId" else
                    group.drop(item / columns * columns).take(columns).joinToString("-") { it.id }
                if (listState.layoutInfo.visibleItemsInfo.none { it.key == key })
                    listState.scrollToItem(index)
                break
            }
            index += (group.size + columns - 1) / columns
        }
    }
    BackHandler(active && (searching || folder != null || selecting)) {
        when {
            searching -> { searching = false; search = ""; keyboard?.hide() }
            selecting -> { selectedIds = emptySet(); selecting = false }
            else -> onFolderChanged(folder?.let { FolderStore.parentOf(context, it) })
        }
    }
    Column(Modifier.fillMaxSize().background(Color.Black).padding(horizontal = 16.dp)) {
        // Keep the toolbar and filters outside the scrolling list.
        Column(Modifier.padding(top = 18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(Modifier.fillMaxWidth().heightIn(min = 54.dp),
                verticalAlignment = Alignment.CenterVertically) {
                when {
                    searching -> {
                        IconButton(onClick = { searching = false; search = ""; keyboard?.hide() }) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Tutup pencarian")
                        }
                        BasicTextField(search, { search = it }, singleLine = true,
                            textStyle = MaterialTheme.typography.titleLarge.copy(color = Color.White),
                            cursorBrush = SolidColor(Blue),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(onSearch = { keyboard?.hide() }),
                            modifier = Modifier.weight(1f).focusRequester(focus),
                            decorationBox = { input ->
                                Box {
                                    if (search.isBlank()) Text(if (folder == null) "Cari" else "Cari di folder ini", color = Secondary,
                                        style = MaterialTheme.typography.titleLarge)
                                    input()
                                }
                            })
                        IconButton(onClick = { search = "" }) {
                            Icon(Icons.Rounded.Close, "Hapus pencarian", tint = Secondary)
                        }
                    }
                    selecting -> {
                        IconButton(onClick = { selecting = false; selectedIds = emptySet() }) {
                            Icon(Icons.Rounded.Close, "Batal pilih")
                        }
                        Text("${selectedIds.size} dipilih", Modifier.weight(1f),
                            style = MaterialTheme.typography.titleLarge)
                        IconButton(onClick = { chooseTargetForSelection = true }, enabled = selectedIds.isNotEmpty()) {
                            Icon(Icons.Rounded.DriveFileMove, "Pindahkan yang dipilih")
                        }
                        IconButton(onClick = {
                            model.removeMany(model.books.filter { it.id in selectedIds })
                            selectedIds = emptySet(); selecting = false
                        }, enabled = selectedIds.isNotEmpty()) {
                            Icon(Icons.Rounded.DeleteOutline, "Hapus yang dipilih", tint = Color.Red)
                        }
                    }
                    else -> {
                        if (folder != null) IconButton(onClick = { onFolderChanged(FolderStore.parentOf(context, folder)) }) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Daftar folder")
                        }
                        Text(folder ?: "Perpustakaan", Modifier.weight(1f),
                            style = MaterialTheme.typography.headlineLarge, maxLines = 1,
                            overflow = TextOverflow.Ellipsis)
                        if (folder == null) {
                            IconButton(onClick = { folderDraft = ""; folderEditor = true }) {
                                Icon(Icons.Rounded.CreateNewFolder, "Buat folder")
                            }
                        }
                        IconButton(onClick = { searching = true }) {
                            Icon(Icons.Rounded.Search, if (folder == null) "Cari dokumen" else "Cari di folder")
                        }
                        Box {
                            IconButton(onClick = { menu = true }) {
                                Icon(Icons.Rounded.MoreHoriz, "Opsi perpustakaan")
                            }
                            TuturiumMenu(expanded = menu, onDismissRequest = { menu = false },
                                modifier = Modifier.width(275.dp), shape = RoundedCornerShape(20.dp), containerColor = Panel) {
                                if (folder != null) {
                                    DropdownMenuItem(text = { Text("Tambahkan bacaan yang ada") }, leadingIcon = { Icon(Icons.Rounded.Add, null) }, onClick = { choosingForFolder = true; menu = false })
                                    DropdownMenuItem(text = { Text("Buat Folder") }, leadingIcon = { Icon(Icons.Rounded.CreateNewFolder, null) }, onClick = { folderDraft = ""; folderEditor = true; menu = false })
                                    DropdownMenuItem(text = { Text("Ubah Nama Folder") }, leadingIcon = { Icon(Icons.Rounded.Edit, null) }, onClick = { folderDraft = folder.orEmpty(); renameFolder = folder; menu = false })
                                    HorizontalDivider(color = Color.DarkGray)
                                }
                                DropdownMenuItem(text = { Text("Pilih beberapa") },
                                    leadingIcon = { Icon(Icons.Rounded.Checklist, null) },
                                    onClick = { selecting = true; menu = false })
                                HorizontalDivider(color = Color.DarkGray)
                                Text("Lihat", Modifier.padding(start = 16.dp, top = 12.dp, bottom = 6.dp),
                                    color = Secondary, style = MaterialTheme.typography.labelMedium)
                                listOf(
                                    Triple("Daftar", Icons.Rounded.ViewList, layout == "Daftar"),
                                    Triple("Kotak-kotak Besar", Icons.Rounded.GridView, layout == "Kotak-kotak Besar"),
                                    Triple("Kotak Kecil", Icons.Rounded.Apps, layout == "Kotak Kecil")
                                ).forEach { (name, icon, active) ->
                                    DropdownMenuItem(text = { Text(name) }, leadingIcon = { Icon(icon, null) },
                                        trailingIcon = { if (active) Icon(Icons.Rounded.Check, null) },
                                        onClick = {
                                            layout = name; prefs.edit().putString("view", name).apply(); menu = false
                                        })
                                }
                                HorizontalDivider(color = Color.DarkGray)
                                Text("Urutan", Modifier.padding(start = 16.dp, top = 12.dp, bottom = 6.dp),
                                    color = Secondary, style = MaterialTheme.typography.labelMedium)
                                listOf(
                                    Triple("Terbaru", Icons.Rounded.Schedule, sort == "Terbaru"),
                                    Triple("Tanggal ditambahkan", Icons.Rounded.CalendarMonth,
                                        sort == "Tanggal ditambahkan"),
                                    Triple("Abjad", Icons.Rounded.SortByAlpha, sort == "Abjad")
                                ).forEach { (name, icon, active) ->
                                    DropdownMenuItem(text = { Text(name) }, leadingIcon = { Icon(icon, null) },
                                        trailingIcon = { if (active) Icon(Icons.Rounded.Check, null) },
                                        onClick = {
                                            sort = name; prefs.edit().putString("sort", name).apply(); menu = false
                                        })
                                }
                                HorizontalDivider(color = Color.DarkGray)
                                DropdownMenuItem(text = { Text("Kelompokkan berdasarkan tanggal") },
                                    leadingIcon = { Icon(Icons.Rounded.CalendarMonth, null) },
                                    trailingIcon = { if (groupByDate) Icon(Icons.Rounded.Check, null) },
                                    onClick = { groupByDate = !groupByDate; groupByFormat = false; prefs.edit().putBoolean("group_date", groupByDate).putBoolean("group", false).apply(); menu = false })
                                DropdownMenuItem(text = { Text("Kelompokkan berdasarkan format") },
                                    leadingIcon = { Icon(Icons.Rounded.Category, null) },
                                    trailingIcon = { if (groupByFormat) Icon(Icons.Rounded.Check, null) },
                                    onClick = {
                                        groupByFormat = !groupByFormat
                                        groupByDate = false
                                        prefs.edit().putBoolean("group", groupByFormat).putBoolean("group_date", false).apply()
                                        menu = false
                                    })
                            }
                        }
                    }
                }
            }
            Row(Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box {
                    FilledIconButton(onClick = { filterMenu = true },
                        modifier = Modifier.size(44.dp),
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = Panel, contentColor = Color.White)) {
                        Icon(Icons.Rounded.FilterList, "Filter perpustakaan")
                    }
                    TuturiumMenu(expanded = filterMenu, onDismissRequest = { filterMenu = false },
                        modifier = Modifier.width(240.dp),
                        shape = RoundedCornerShape(20.dp),
                        containerColor = Color(0xFF2D2D2D)) {
                                listOf(
                                    "Belum dibaca" to Icons.Rounded.AutoStories,
                                    "Baca nanti" to Icons.Rounded.Schedule,
                                    "PDF" to Icons.Rounded.PictureAsPdf,
                                    "Dokumen" to Icons.Rounded.Description,
                                    "Halaman web" to Icons.Rounded.Language,
                                    "Pindai" to Icons.Rounded.CameraAlt,
                                    "Lainnya" to Icons.Rounded.MoreHoriz
                                ).forEach { (name, icon) ->
                                    if (name == "PDF") HorizontalDivider(color = Color.DarkGray, modifier = Modifier.padding(horizontal = 16.dp))
                                    DropdownMenuItem(text = { Text(name) },
                                        leadingIcon = { Icon(icon, null) },
                                        trailingIcon = { if (filter == name) Icon(Icons.Rounded.Check, null) },
                                        onClick = { filter = name; filterMenu = false })
                                }
                    }
                }
                if (filter !in listOf("Buku", "Folder")) {
                    FilterChip(selected = true, onClick = { filter = "Buku" },
                        label = { Text(filter) }, trailingIcon = { Icon(Icons.Rounded.Close, "Hapus filter") },
                        shape = RoundedCornerShape(26.dp), border = null)
                }
                listOf("Buku", "Folder").forEach { name ->
                    FilterChip(selected = filter == name, onClick = { filter = name },
                        label = { Text(name) }, shape = RoundedCornerShape(26.dp),
                        border = null, colors = FilterChipDefaults.filterChipColors(
                            containerColor = Panel, selectedContainerColor = Color(0xFF343450),
                            labelColor = Color.White, selectedLabelColor = Color.White))
                }
            }
        }
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth().testTag("library-document-list"),
            state = listState,
            contentPadding = PaddingValues(top = 12.dp, bottom = 30.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (filter in listOf("Buku", "Folder")) {
                items(shownFolders, key = { "folder:$it" }) { name ->
                    Row(Modifier.fillMaxWidth().height(82.dp)
                        .clickable { searching = false; search = ""; keyboard?.hide(); onFolderChanged(name); filter = "Buku" },
                        verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Folder, null, Modifier.size(60.dp), tint = Color(0xFF2F9ED6))
                        Spacer(Modifier.width(12.dp))
                        if (FolderStore.isPinned(context, name)) {
                            Icon(Icons.Rounded.PushPin, "Disematkan", Modifier.size(16.dp), tint = Color.White)
                            Spacer(Modifier.width(5.dp))
                        }
                        Text(name, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
                        IconButton(onClick = { folderOptions = name }) {
                            Icon(Icons.Rounded.MoreHoriz, "Opsi folder $name", tint = Secondary)
                        }
                    }
                }
            }
            if (filter != "Folder" || folder != null) {
                if (groups != null) {
                    groups.forEach { (format, group) ->
                        item(key = "group:$format") {
                            Text(format, color = Secondary, style = MaterialTheme.typography.labelLarge)
                        }
                        bookRows(group, layout, model, playback, selecting, selectedIds, pinnedBooks,
                            onClick = {
                                if (selecting) selectedIds = toggleSelected(selectedIds, it.id)
                                else model.open(it.id)
                            }, onOptions = { activeFile = it })
                    }
                } else {
                    bookRows(visible, layout, model, playback, selecting, selectedIds, pinnedBooks,
                        onClick = {
                            if (selecting) selectedIds = toggleSelected(selectedIds, it.id)
                            else model.open(it.id)
                        }, onOptions = { activeFile = it })
                }
            }
            if ((filter == "Folder" && shownFolders.isEmpty() && (folder == null || visible.isEmpty())) ||
                (filter != "Folder" && visible.isEmpty() &&
                    (filter != "Buku" || shownFolders.isEmpty()))) item {
                Column(Modifier.fillMaxWidth().padding(top = 65.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(17.dp)) {
                    Icon(if (folder == null) Icons.Rounded.MenuBook else Icons.Rounded.FolderOpen,
                        null, Modifier.size(105.dp), tint = Color(0xFF444444))
                    Text(when {
                        search.isNotBlank() -> "Tidak ada hasil pencarian."
                        folder != null -> "Folder ini kosong. Impor atau pindahkan file ke sini."
                        filter == "Baca nanti" -> "Belum ada bacaan untuk nanti."
                        else -> "Belum ada dokumen."
                    }, color = Secondary)
                    Button(onClick = {
                        onAdd(folder)
                    }, colors = ButtonDefaults.buttonColors(containerColor = Blue)) {
                        Icon(Icons.Rounded.Add, null); Spacer(Modifier.width(6.dp))
                        Text("Tambahkan")
                    }
                }
            }
        }
    }
    LaunchedEffect(searching) { if (searching) { focus.requestFocus(); keyboard?.show() } }
    if (folderEditor) FolderEditorV2(folderDraft, { folderDraft = it },
        "Buat Folder", { folderEditor = false }, {
            if (FolderStore.add(context, it, folder)) {
                folders = FolderStore.names(context); onFolderChanged(it.trim().take(60))
                filter = "Buku"; folderEditor = false; revision++
            } else model.status = "Nama folder tidak valid atau sudah digunakan."
        })
    renameFolder?.let { name ->
        FolderEditorV2(folderDraft, { folderDraft = it },
            "Ubah Nama Folder", { renameFolder = null }, { new ->
                if (FolderStore.rename(context, name, new)) {
                    if (folder == name) onFolderChanged(new.trim().take(60))
                    folders = FolderStore.names(context); renameFolder = null; revision++
                } else model.status = "Nama folder sudah digunakan."
            })
    }
    deleteFolder?.let { name ->
        TuturiumDialog(onDismissRequest = { deleteFolder = null },
            title = { Text("Hapus folder?") },
            text = { Text("Isi folder “$name” akan dipindahkan satu tingkat ke atas.") },
            confirmButton = { TextButton(onClick = {
                val parent = FolderStore.parentOf(context, name)
                FolderStore.remove(context, name)
                if (folder == name) onFolderChanged(parent)
                folders = FolderStore.names(context); deleteFolder = null; revision++
            }) { Text("Hapus") } },
            dismissButton = { TextButton(onClick = { deleteFolder = null }) { Text("Batal") } })
    }
    folderOptions?.let { name ->
        val members = model.books.filter { FolderStore.folderOf(context, it.id) == name }
        TuturiumSheet(onDismissRequest = { folderOptions = null }, containerColor = Panel) {
            Column(Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 10.dp)) {
                Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(color = Color(0xFF243751), shape = RoundedCornerShape(14.dp)) {
                        Icon(Icons.Rounded.Folder, null, Modifier.padding(10.dp).size(28.dp), tint = Color(0xFF68BCF3))
                    }
                    Column(Modifier.padding(start = 14.dp)) {
                        Text(name, style = MaterialTheme.typography.titleMedium)
                        Text("${members.size} dokumen", style = MaterialTheme.typography.bodySmall, color = Secondary)
                    }
                }
                SheetAction(Icons.Rounded.PushPin,
                    if (FolderStore.isPinned(context, name)) "Lepas sematan" else "Sematkan di atas") {
                    FolderStore.togglePinned(context, name)
                    folderOptions = null
                    revision++
                }
                HorizontalDivider(color = Color.DarkGray)
                if (members.isNotEmpty()) {
                    SheetAction(Icons.Rounded.CheckCircleOutline, "Pilih isi") {
                        onFolderChanged(name)
                        filter = "Buku"
                        search = ""
                        selecting = true
                        selectedIds = members.map { it.id }.toSet()
                        folderOptions = null
                    }
                }
                SheetAction(Icons.Rounded.DriveFileMove, "Pindahkan ke folder") {
                    movingFolder = name
                    folderOptions = null
                }
                SheetAction(Icons.Rounded.Edit, "Ubah nama") {
                    folderDraft = name
                    renameFolder = name
                    folderOptions = null
                }
                HorizontalDivider(color = Color.DarkGray)
                SheetAction(Icons.Rounded.DeleteOutline, "Hapus folder", danger = true) {
                    deleteFolder = name
                    folderOptions = null
                }
                Spacer(Modifier.height(14.dp))
            }
        }
    }
    activeFile?.let { book ->
        val cover = rememberBookCover(book.id, model.coverRevision(book.id))
        TuturiumSheet(onDismissRequest = { activeFile = null }, containerColor = Panel) {
            Column(Modifier.fillMaxWidth().heightIn(max = 680.dp)
                .verticalScroll(rememberScrollState()).padding(horizontal = 22.dp, vertical = 10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    FileArtwork(book.format, Modifier.size(48.dp, 56.dp), book.id, model.coverRevision(book.id))
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(book.title, maxLines = 2, overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.titleMedium)
                        Text("${DateFormat.getDateInstance(DateFormat.MEDIUM, Locale.forLanguageTag("id-ID")).format(Date(book.created))} · ${book.words} kata · ${book.format}",
                            color = Secondary, style = MaterialTheme.typography.bodySmall)
                    }
                    IconButton(onClick = { model.shareBook(book); activeFile = null }) {
                        Icon(Icons.Rounded.Share, "Bagikan")
                    }
                }
                Spacer(Modifier.height(14.dp))
                SheetAction(Icons.Rounded.PushPin,
                    if (BookActions.pinned(context, book.id)) "Lepas sematan" else "Sematkan di atas") {
                    BookActions.togglePin(context, book.id); revision++; activeFile = null
                }
                SheetAction(Icons.Rounded.Image, if (cover == null) "Tambahkan sampul" else "Ganti sampul") {
                    coverBookId = book.id
                    activeFile = null
                    runCatching {
                        pickCover.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    }.onFailure {
                        coverBookId = null
                        model.status = "Pemilih gambar tidak tersedia."
                    }
                }
                if (cover != null) SheetAction(Icons.Rounded.HideImage, "Hapus sampul") {
                    activeFile = null
                    model.changeCover(book.id, null)
                }
                SheetAction(Icons.Rounded.Schedule,
                    if (BookActions.later(context, book.id)) "Hapus dari Baca nanti" else "Baca nanti") {
                    BookActions.toggleLater(context, book.id); revision++; activeFile = null
                }
                if (!book.isReadComplete(playback)) {
                    SheetAction(Icons.Rounded.CheckCircle, "Tandai selesai", iconTint = CompleteGreen) {
                        model.markBookComplete(book)
                        activeFile = null
                    }
                }
                HorizontalDivider(color = Color.DarkGray)
                SheetAction(Icons.Rounded.PlaylistPlay, "Mainkan Berikutnya") {
                    BookActions.enqueue(context, book.id, true)
                    model.status = "Ditambahkan sebagai bacaan berikutnya."; activeFile = null
                }
                SheetAction(Icons.Rounded.PlaylistAdd, "Tambahkan ke Antrean") {
                    BookActions.enqueue(context, book.id)
                    model.status = "Ditambahkan ke antrean mendengarkan."; activeFile = null
                }
                HorizontalDivider(color = Color.DarkGray)
                SheetAction(Icons.Rounded.CheckCircleOutline, "Pilih") {
                    selecting = true; selectedIds = toggleSelected(selectedIds, book.id); activeFile = null
                }
                SheetAction(Icons.Rounded.DriveFileMove, "Pindahkan ke folder") {
                    moveFile = book; activeFile = null
                }
                SheetAction(Icons.Rounded.Edit, "Ubah nama") {
                    renameFile = book; activeFile = null
                }
                SheetAction(Icons.Rounded.FileDownload, "Unduh") {
                    downloadBook = book
                    downloadIsPdf = model.hasOriginalPdf(book)
                    val name = book.title.replace(Regex("[/\\\\:*?\"<>|]"), "_").take(180).ifBlank { "Tuturium" }
                    activeFile = null
                    runCatching {
                        if (downloadIsPdf) exportPdf.launch(name.removeSuffix(".pdf") + ".pdf")
                        else exportText.launch(name.removeSuffix(".txt") + ".txt")
                    }.onFailure { downloadBook = null; model.status = "Pemilih penyimpanan tidak tersedia." }
                }
                SheetAction(Icons.Rounded.CloudDone, "Tersimpan offline") {
                    model.status = "Dokumen tersedia secara offline di Tuturium."
                    activeFile = null
                }
                HorizontalDivider(color = Color.DarkGray)
                SheetAction(Icons.Rounded.DeleteOutline, "Hapus", danger = true) {
                    deleteFile = book; activeFile = null
                }
                Spacer(Modifier.height(14.dp))
            }
        }
    }
    if (moveFile != null || movingFolder != null || chooseTargetForSelection || choosingForFolder) {
        val moving = moveFile
        var destination by remember(moving?.id, movingFolder, chooseTargetForSelection) { mutableStateOf<String?>(null) }
        var destinationQuery by remember { mutableStateOf("") }
        var searchDestination by remember { mutableStateOf(false) }
        var createDestination by remember { mutableStateOf(false) }
        var destinationDraft by remember { mutableStateOf("") }
        TuturiumSheet(onDismissRequest = {
            moveFile = null; chooseTargetForSelection = false; choosingForFolder = false
            movingFolder = null
        }, containerColor = Panel) {
            Column(Modifier.fillMaxWidth().heightIn(max = 680.dp)
                .padding(horizontal = 22.dp, vertical = 12.dp)) {
                if (choosingForFolder) Text("Tambahkan bacaan", style = MaterialTheme.typography.titleLarge)
                else Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Pindahkan ke “${destination ?: "Perpustakaan"}”", Modifier.weight(1f),
                        style = MaterialTheme.typography.titleMedium, maxLines = 2)
                    IconButton(onClick = { searchDestination = !searchDestination }) { Icon(Icons.Rounded.Search, "Cari folder") }
                    IconButton(onClick = { destinationDraft = ""; createDestination = true }) { Icon(Icons.Rounded.CreateNewFolder, "Buat folder tujuan") }
                }
                Spacer(Modifier.height(12.dp))
                if (choosingForFolder) {
                    Column(Modifier.heightIn(max = 480.dp).verticalScroll(rememberScrollState())) {
                    model.books.filter { FolderStore.folderOf(context, it.id) != folder }.forEach { book ->
                        SheetAction(Icons.Rounded.Description, book.title) {
                            FolderStore.assign(context, book.id, folder)
                            choosingForFolder = false; revision++
                        }
                    }
                    }
                } else {
                    if (searchDestination) OutlinedTextField(destinationQuery, { destinationQuery = it },
                        modifier = Modifier.fillMaxWidth(), singleLine = true, placeholder = { Text("Cari folder") })
                    Column(Modifier.fillMaxWidth().height(260.dp).verticalScroll(rememberScrollState())) {
                        if ("Perpustakaan".contains(destinationQuery, true)) {
                            ListItem(headlineContent = { Text("Perpustakaan") },
                                leadingContent = { Icon(Icons.Rounded.MenuBook, null) },
                                trailingContent = { if (destination == null) Icon(Icons.Rounded.Check, "Dipilih") },
                                colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                                modifier = Modifier.clickable { destination = null })
                        }
                        allFolders.filter { name ->
                            name.contains(destinationQuery, true) &&
                                (movingFolder?.let { FolderStore.canMove(context, it, name) } ?: true)
                        }.forEach { name ->
                            ListItem(headlineContent = { Text(name) },
                                leadingContent = { Icon(Icons.Rounded.Folder, null, tint = Color(0xFF2F9ED6)) },
                                trailingContent = { if (destination == name) Icon(Icons.Rounded.Check, "Dipilih") },
                                colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                                modifier = Modifier.clickable { destination = name })
                        }
                    }
                    Button(onClick = {
                        val source = movingFolder
                        if (source != null) {
                            if (!FolderStore.move(context, source, destination)) {
                                model.status = "Folder tujuan tidak tersedia."
                                return@Button
                            }
                            model.status = "Folder dipindahkan ke ${destination ?: "Perpustakaan"}."
                        } else {
                            val ids = if (moving != null) listOf(moving.id) else selectedIds.toList()
                            ids.forEach { FolderStore.assign(context, it, destination) }
                            model.status = "Bacaan dipindahkan ke ${destination ?: "Perpustakaan"}."
                        }
                        selectedIds = emptySet()
                        selecting = false
                        moveFile = null
                        chooseTargetForSelection = false
                        movingFolder = null
                        revision++
                    }, modifier = Modifier.fillMaxWidth().height(52.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Blue)) { Text("Pindahkan") }
                }
                Spacer(Modifier.height(14.dp))
            }
        }
        if (createDestination) TuturiumDialog(onDismissRequest = { createDestination = false },
            title = { Text("Buat Folder") },
            text = { OutlinedTextField(destinationDraft, { destinationDraft = it.take(60) }, singleLine = true) },
            confirmButton = { TextButton(onClick = {
                if (FolderStore.add(context, destinationDraft)) {
                    folders = FolderStore.names(context); revision++
                    destination = destinationDraft.trim().take(60); createDestination = false
                } else model.status = "Nama folder tidak valid atau sudah digunakan."
            }) { Text("Buat") } },
            dismissButton = { TextButton(onClick = { createDestination = false }) { Text("Batal") } })
    }
    renameFile?.let { book ->
        RenameBookSheet(book.title, { renameFile = null }) {
            model.rename(book, it)
            renameFile = null
        }
    }
    deleteFile?.let { book ->
        TuturiumDialog(onDismissRequest = { deleteFile = null },
            title = { Text("Hapus dokumen?") },
            text = { Text("Bacaan dipindahkan ke File yang Dihapus dan dapat dipulihkan.") },
            confirmButton = { TextButton(onClick = { model.remove(book); deleteFile = null }) {
                Text("Hapus") } },
            dismissButton = { TextButton(onClick = { deleteFile = null }) { Text("Batal") } })
    }
}

private fun toggleSelected(ids: Set<String>, id: String) =
    if (id in ids) ids - id else ids + id

private fun LazyListScope.bookRows(
    books: List<Book>, layout: String, model: TuturiumModel, playback: Playback,
    selecting: Boolean, selected: Set<String>, pinnedBooks: Set<String>, onClick: (Book) -> Unit, onOptions: (Book) -> Unit
) {
    if (layout == "Daftar") items(books, key = { "book:${it.id}" }) { book ->
        Row(Modifier.fillMaxWidth().heightIn(min = 82.dp).combinedClickable(
            onClick = { onClick(book) },
            onLongClick = if (selecting) null else ({ onOptions(book) }),
            onLongClickLabel = "Buka opsi dokumen"),
            verticalAlignment = Alignment.CenterVertically) {
            FileArtwork(book.format, Modifier.size(69.dp, 80.dp), book.id, model.coverRevision(book.id))
            Spacer(Modifier.width(9.dp))
            Column(Modifier.weight(1f)) {
                PinnedBookTitle(book, 1, book.id in pinnedBooks)
                Spacer(Modifier.height(7.dp))
                BookProgressLabel(model, book, playback)
            }
            if (model.savingBookId == book.id) {
                CircularProgressIndicator(Modifier.padding(12.dp).size(20.dp).testTag("saving-book-progress"), strokeWidth = 2.dp,
                    color = Blue)
            } else if (selecting) Checkbox(checked = book.id in selected,
                onCheckedChange = { onClick(book) })
            else IconButton(onClick = { onOptions(book) }) {
                Icon(Icons.Rounded.MoreHoriz, "Opsi ${book.title}", tint = Secondary)
            }
        }
    } else {
        val cols = if (layout == "Kotak Kecil") 3 else 2
        items(books.chunked(cols), key = { row -> row.joinToString("-") { it.id } }) { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEach { book ->
                    Column(Modifier.weight(1f).combinedClickable(onClick = { onClick(book) },
                        onLongClick = if (selecting) null else ({ onOptions(book) }),
                        onLongClickLabel = "Buka opsi dokumen")
                        .padding(bottom = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        FileArtwork(book.format,
                            Modifier.size(if (cols == 2) 105.dp else 82.dp,
                                if (cols == 2) 122.dp else 98.dp), book.id, model.coverRevision(book.id))
                        PinnedBookTitle(book, 2, book.id in pinnedBooks)
                        BookProgressLabel(model, book, playback, compact = true)
                        if (model.savingBookId == book.id) {
                            CircularProgressIndicator(Modifier.size(20.dp).testTag("saving-book-progress"), strokeWidth = 2.dp, color = Blue)
                        } else if (selecting) Checkbox(checked = book.id in selected, onCheckedChange = { onClick(book) })
                        else IconButton(onClick = { onOptions(book) }) {
                            Icon(Icons.Rounded.MoreHoriz, "Opsi ${book.title}")
                        }
                    }
                }
                repeat(cols - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun BookProgressLabel(model: TuturiumModel, book: Book, playback: Playback, compact: Boolean = false) {
    val completed = book.isReadComplete(playback)
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        if (completed) Icon(Icons.Rounded.CheckCircle, null, Modifier.size(14.dp), tint = CompleteGreen)
        Text(libraryReadingLabel(model, book, playback), color = if (completed) CompleteGreen else Secondary,
            style = if (compact) MaterialTheme.typography.labelSmall else MaterialTheme.typography.bodySmall,
            maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun PinnedBookTitle(book: Book, lines: Int, pinned: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        if (pinned) {
            Icon(Icons.Rounded.PushPin, "Disematkan", Modifier.size(15.dp), tint = Color.White)
            Spacer(Modifier.width(4.dp))
        }
        Text(book.title, maxLines = lines, overflow = TextOverflow.Ellipsis,
            style = if (lines == 1) MaterialTheme.typography.bodyLarge else MaterialTheme.typography.bodySmall)
    }
}

@Composable
internal fun rememberBookCover(id: String?, revision: Int): android.graphics.Bitmap? {
    val context = LocalContext.current.applicationContext
    return key(id, revision) {
        produceState<android.graphics.Bitmap?>(null) {
            if (id != null) value = withContext(Dispatchers.IO) { BookCovers.read(context, id) }
        }.value
    }
}

@Composable
internal fun FileArtwork(format: String, modifier: Modifier, bookId: String? = null, revision: Int = 0) {
    val cover = rememberBookCover(bookId, revision)
    Box(modifier, contentAlignment = Alignment.Center) {
        Box(Modifier.fillMaxWidth(.83f).fillMaxHeight(.94f)
            .clip(RoundedCornerShape(8.dp)).background(Color(0xFFF7F7F8))) {
            if (cover != null) {
                Image(remember(cover) { cover.asImageBitmap() }, null,
                    Modifier.matchParentSize().testTag("custom-book-cover:$bookId"), contentScale = ContentScale.Crop)
            } else {
                Icon(Icons.Rounded.Subject, null, modifier = Modifier.align(Alignment.TopCenter)
                    .padding(top = 12.dp).size(32.dp), tint = Color(0xFFD0D0D6))
            }
            Text(format.take(5).uppercase(Locale.ROOT), color = Color.White,
                fontSize = 10.sp, modifier = Modifier.align(Alignment.BottomStart)
                    .padding(start = 5.dp, bottom = 5.dp)
                    .clip(RoundedCornerShape(4.dp)).background(Blue)
                    .padding(horizontal = 4.dp, vertical = 2.dp))
        }
    }
}

@Composable
private fun SheetAction(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String,
    danger: Boolean = false, iconTint: Color? = null, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().heightIn(min = 55.dp).clickable(onClick = onClick)
        .padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, modifier = Modifier.size(25.dp),
            tint = iconTint ?: if (danger) Color(0xFFFF5757) else Color.White)
        Spacer(Modifier.width(17.dp))
        Text(title, style = MaterialTheme.typography.bodyLarge,
            color = if (danger) Color(0xFFFF5757) else Color.White,
            maxLines = 2, modifier = Modifier.weight(1f))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FolderEditorV2(value: String, onChange: (String) -> Unit, title: String,
    onDismiss: () -> Unit, onSave: (String) -> Unit) {
    val requester = remember { FocusRequester() }
    TuturiumSheet(onDismissRequest = onDismiss, containerColor = Panel) {
        Column(Modifier.fillMaxWidth().imePadding()
            .padding(horizontal = 24.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)) {
            Text(title, style = MaterialTheme.typography.titleLarge)
            OutlinedTextField(value = value, onValueChange = { onChange(it.take(60)) },
                label = { Text("Nama") }, singleLine = true,
                modifier = Modifier.fillMaxWidth().focusRequester(requester),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { if (value.isNotBlank()) onSave(value) }))
            LaunchedEffect(Unit) {
                // The sheet's content enters composition after its animation begins.
                // Focus only after the text field has attached to its FocusRequester.
                withFrameNanos { }
                requester.requestFocus()
            }
            Button(onClick = { onSave(value) }, enabled = value.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = Blue),
                modifier = Modifier.fillMaxWidth().height(58.dp)) {
                Text("Simpan", style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}
