package com.glassnotes.app

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.staggeredgrid.LazyStaggeredGridItemScope
import androidx.compose.foundation.lazy.staggeredgrid.LazyStaggeredGridState
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CreateNewFolder
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.CheckBox
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.TextFields
import androidx.compose.material.icons.outlined.ViewAgenda
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.toSize
import androidx.compose.ui.zIndex
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.material3.MaterialTheme as M3Theme
import coil.compose.AsyncImage
import java.io.File
import kotlinx.coroutines.delay
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private sealed interface FolderEdit {
    data object New : FolderEdit
    data class Rename(val folder: Folder) : FolderEdit
}

@Composable
fun HomeScreen(
    vm: MainVm,
    gridState: LazyStaggeredGridState,
    onOpen: (Note) -> Unit,
    onNew: (InitialAction) -> Unit,
    onSettings: () -> Unit,
) {
    val notes by vm.repo.notes.collectAsState()
    val folders by vm.repo.folders.collectAsState()
    val st by vm.settings.state.collectAsState()
    val visible = remember(notes, folders, vm.query, vm.filter, st.sortManual) {
        filterNotes(notes, folders, vm.query, vm.filter, st.sortManual)
    }
    val inArchive = vm.filter == "archive"
    val inTrash = vm.filter == "trash"
    val canDrag = st.sortManual && !inTrash && !inArchive
    val pinned = if (inArchive || inTrash) emptyList() else visible.filter { it.pinned }
    val others = if (inArchive || inTrash) visible else visible.filter { !it.pinned }
    val folderNames = remember(folders) { folders.associate { it.id to it.name } }

    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    var fabOpen by remember { mutableStateOf(false) }
    var unlockFor by remember { mutableStateOf<Note?>(null) }
    var folderEdit by remember { mutableStateOf<FolderEdit?>(null) }
    var deleteNote by remember { mutableStateOf<Note?>(null) }
    var purgeNote by remember { mutableStateOf<Note?>(null) }
    var confirmEmptyTrash by remember { mutableStateOf(false) }
    var menuFor by remember { mutableStateOf<String?>(null) }

    // ----- перетаскивание карточек
    val reorder = remember { GridReorder() }
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    SideEffect {
        reorder.enabled = canDrag
        reorder.sortable = visible.mapTo(HashSet()) { it.id }
        reorder.pinnedIds = pinned.mapTo(HashSet()) { it.id }
        reorder.onLongPress = { haptic.performHapticFeedback(HapticFeedbackType.LongPress) }
        reorder.onFinish = { id, moved -> if (!moved) menuFor = id }
        reorder.onSwap = { from, to ->
            val section = if (pinned.any { it.id == from }) pinned else others
            val ids = section.map { it.id }.toMutableList()
            val fi = ids.indexOf(from)
            val ti = ids.indexOf(to)
            if (fi >= 0 && ti >= 0) {
                ids.add(ti, ids.removeAt(fi))
                vm.repo.applyOrder(ids)
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            }
        }
    }
    // автопрокрутка у краёв экрана, пока карточка в руке
    LaunchedEffect(reorder.key) {
        if (reorder.key == null) return@LaunchedEffect
        val top = with(density) { 190.dp.toPx() }
        val bottom = with(density) { 150.dp.toPx() }
        while (reorder.key != null) {
            val c = reorder.container
            val y = reorder.centerY()
            val v = when {
                y < c.top + top -> -(((c.top + top - y) / top) * 26f + 6f)
                y > c.bottom - bottom -> (((y - (c.bottom - bottom)) / bottom) * 26f + 6f)
                else -> 0f
            }
            if (v != 0f) {
                gridState.scrollBy(v)
                reorder.trySwap()
            }
            delay(16)
        }
    }

    LaunchedEffect(vm.pendingUnlock) {
        vm.pendingUnlock?.let { unlockFor = vm.repo.get(it); vm.pendingUnlock = null }
    }
    BackHandler(fabOpen) { fabOpen = false }
    BackHandler(!fabOpen && vm.query.isNotEmpty()) { vm.query = "" }

    val openNote: (Note) -> Unit = { n ->
        if (n.locked) unlockFor = n else onOpen(n)
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            DrawerContent(
                st = st,
                filter = vm.filter, folders = folders, notes = notes,
                avatarPath = st.avatarPath, profileName = st.profileName,
                onFilter = { vm.filter = it; scope.launch { drawerState.close() } },
                onSettings = { scope.launch { drawerState.close() }; onSettings() },
                onNewFolder = { folderEdit = FolderEdit.New },
                onRename = { folderEdit = FolderEdit.Rename(it) },
                onDelete = { f -> if (vm.filter == f.id) vm.filter = "all"; vm.repo.deleteFolder(f.id) },
            )
        }
    ) {
        Box(Modifier.fillMaxSize()) {
            val topPad = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
            val botPad = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

            LazyVerticalStaggeredGrid(
                columns = StaggeredGridCells.Fixed(if (st.grid) 2 else 1),
                state = gridState,
                contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = topPad + 132.dp, bottom = botPad + 120.dp),
                verticalItemSpacing = 10.dp,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
                    .onGloballyPositioned { reorder.container = Rect(it.positionInRoot(), it.size.toSize()) }
                    .reorderGestures(reorder)
            ) {
                if (inArchive && visible.isNotEmpty()) {
                    item(key = "h_archive", span = StaggeredGridItemSpan.FullLine) { SectionLabel("Архив") }
                }
                if (inTrash) {
                    item(key = "h_trash", span = StaggeredGridItemSpan.FullLine) {
                        TrashHeader(visible.size) { if (visible.isNotEmpty()) confirmEmptyTrash = true }
                    }
                }
                if (pinned.isNotEmpty()) {
                    item(key = "h_pin", span = StaggeredGridItemSpan.FullLine) { SectionLabel("Закреплённые") }
                    items(pinned, key = { it.id }) { n ->
                        NoteItem(
                            n, folderNames[n.folderId], reorder, menuFor == n.id,
                            onOpen = { openNote(n) }, onPin = { vm.togglePin(n.id) }, onDelete = { deleteNote = n },
                            onArchive = { vm.setArchived(n.id, true) },
                            onRestore = { vm.restore(n.id) },
                            onDeleteForever = { purgeNote = n },
                            onMenuDismiss = { menuFor = null },
                            onLongClick = if (canDrag) null else ({ menuFor = n.id })
                        )
                    }
                }
                if (others.isNotEmpty()) {
                    if (pinned.isNotEmpty()) item(key = "h_other", span = StaggeredGridItemSpan.FullLine) { SectionLabel("Другие") }
                    items(others, key = { it.id }) { n ->
                        NoteItem(
                            n, folderNames[n.folderId], reorder, menuFor == n.id,
                            onOpen = { openNote(n) }, onPin = { vm.togglePin(n.id) }, onDelete = { deleteNote = n },
                            onArchive = { vm.setArchived(n.id, !n.archived) },
                            onRestore = { vm.restore(n.id) },
                            onDeleteForever = { purgeNote = n },
                            onMenuDismiss = { menuFor = null },
                            onLongClick = if (canDrag) null else ({ menuFor = n.id })
                        )
                    }
                }
            }

            // мягкий градиент под верхней панелью
            Box(
                Modifier.fillMaxWidth().height(topPad + 130.dp).align(Alignment.TopCenter)
                    .background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.28f), Color.Transparent)))
            )

            Column(Modifier.statusBarsPadding().padding(top = 8.dp)) {
                SearchPill(
                    query = vm.query, onQuery = { vm.query = it }, grid = st.grid,
                    onToggleGrid = { vm.settings.update { s -> s.copy(grid = !s.grid) } },
                    onMenu = { scope.launch { drawerState.open() } }, onSettings = onSettings
                )
                Spacer(Modifier.height(10.dp))
                FolderChips(vm.filter, folders) { vm.filter = it }
            }

            if (visible.isEmpty()) EmptyState(
                Modifier.align(Alignment.Center),
                when {
                    vm.query.isNotEmpty() -> "Ничего не найдено"
                    inArchive -> "Архив пуст"
                    inTrash -> "Корзина пуста"
                    else -> "Здесь появятся ваши заметки"
                }
            )

            // затемнение под раскрытым FAB
            AnimatedVisibility(fabOpen, enter = fadeIn(tween(250)), exit = fadeOut(tween(200))) {
                Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.5f)).noRippleClickable { fabOpen = false })
            }
            if (!inTrash) ExpandableFab(
                expanded = fabOpen,
                onToggle = { fabOpen = !fabOpen },
                onPick = { fabOpen = false; onNew(it) },
                modifier = Modifier.align(Alignment.BottomEnd).navigationBarsPadding().padding(20.dp)
            )
        }
    }

    val lastLocked = remember { mutableStateOf<Note?>(null) }
    if (unlockFor != null) lastLocked.value = unlockFor
    AnimatedVisibility(
        unlockFor != null,
        enter = fadeIn(tween(300)) + scaleIn(tween(350), initialScale = 1.06f),
        exit = fadeOut(tween(300)) + scaleOut(tween(300), targetScale = 0.96f)
    ) {
        lastLocked.value?.let { n ->
            PasswordScreen(
                title = "Введите пароль", askConfirm = false, minLen = 1, st = st,
                verify = { p -> withContext(Dispatchers.Default) { vm.unlock(n, p) } },
                onSuccess = { unlockFor = null; onOpen(n) },
                onCancel = { unlockFor = null }
            )
        }
    }
    deleteNote?.let { n ->
        ConfirmDialog(
            "Удалить заметку?", "Заметка переместится в корзину. Её можно будет восстановить в течение 7 дней.",
            "Удалить", { vm.trash(n.id); deleteNote = null }, { deleteNote = null }
        )
    }
    purgeNote?.let { n ->
        ConfirmDialog(
            "Удалить навсегда?", "Заметка и все её вложения будут удалены без возможности восстановления.",
            "Удалить", { vm.deleteForever(n.id); purgeNote = null }, { purgeNote = null }
        )
    }
    if (confirmEmptyTrash) ConfirmDialog(
        "Очистить корзину?", "Все заметки из корзины будут удалены навсегда вместе с вложениями.",
        "Очистить", { vm.emptyTrash(); confirmEmptyTrash = false }, { confirmEmptyTrash = false }
    )
    folderEdit?.let { e ->
        when (e) {
            FolderEdit.New -> TextInputDialog("Новая папка", "", "Название", "Создать",
                { vm.repo.addFolder(it) }, { folderEdit = null })
            is FolderEdit.Rename -> TextInputDialog("Переименовать", e.folder.name, "Название", "Сохранить",
                { vm.repo.renameFolder(e.folder.id, it) }, { folderEdit = null })
        }
    }
}

@Composable
private fun LazyStaggeredGridItemScope.NoteItem(
    n: Note, folderName: String?, reorder: GridReorder, menuOpen: Boolean,
    onOpen: () -> Unit, onPin: () -> Unit, onDelete: () -> Unit,
    onArchive: () -> Unit, onRestore: () -> Unit, onDeleteForever: () -> Unit,
    onMenuDismiss: () -> Unit, onLongClick: (() -> Unit)?,
) {
    val dragging = reorder.key == n.id
    DisposableEffect(n.id) { onDispose { reorder.rects.remove(n.id) } }
    Box(
        Modifier
            .then(if (dragging) Modifier else Modifier.animateItem())
            .zIndex(if (dragging) 1f else 0f)
            .onGloballyPositioned { c -> reorder.placed(n.id, Rect(c.positionInRoot(), c.size.toSize())) }
    ) {
        NoteCard(
            n, folderName, onOpen, onPin, onDelete,
            onArchive = onArchive, onRestore = onRestore, onDeleteForever = onDeleteForever,
            modifier = Modifier.graphicsLayer {
                if (reorder.key == n.id) {
                    val t = reorder.translation()
                    translationX = t.x
                    translationY = t.y
                    scaleX = 1.05f
                    scaleY = 1.05f
                }
            },
            menuOpen = menuOpen, onMenuDismiss = onMenuDismiss, onLongClick = onLongClick
        )
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text.uppercase(), color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
        fontSize = 12.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.sp,
        modifier = Modifier.padding(start = 8.dp, top = 6.dp)
    )
}

@Composable
private fun EmptyState(modifier: Modifier, text: String) {
    var shown by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { shown = true }
    AnimatedVisibility(shown, modifier, enter = fadeIn(tween(500)) + scaleIn(tween(500), initialScale = 0.9f)) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Outlined.Lightbulb, null, Modifier.size(64.dp), tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f))
            Spacer(Modifier.height(12.dp))
            Text(
                text,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f), fontSize = 16.sp
            )
        }
    }
}

@Composable
private fun TrashHeader(count: Int, onEmpty: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            if (count == 0) "Корзина пуста" else "В корзине: $count · хранится 7 дней",
            color = cs.onSurfaceVariant, fontSize = 13.sp, modifier = Modifier.weight(1f)
        )
        if (count > 0) GlassSurface(Modifier.pressable(onClick = onEmpty, scaleTo = 0.95f), CircleShape) {
            Text(
                "Очистить", color = cs.onSurface, fontSize = 13.sp, fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
            )
        }
    }
}

@Composable
private fun SearchPill(
    query: String, onQuery: (String) -> Unit, grid: Boolean,
    onToggleGrid: () -> Unit, onMenu: () -> Unit, onSettings: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    GlassSurface(Modifier.padding(horizontal = 12.dp).fillMaxWidth().height(56.dp), CircleShape) {
        Row(Modifier.fillMaxSize().padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onMenu) { Icon(Icons.Outlined.Menu, "Меню", tint = cs.onSurface) }
            Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                if (query.isEmpty()) Text("Поиск по заметкам и папкам", color = cs.onSurface.copy(alpha = 0.5f), fontSize = 16.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                BasicTextField(
                    value = query, onValueChange = onQuery, singleLine = true,
                    textStyle = TextStyle(color = cs.onSurface, fontSize = 16.sp),
                    cursorBrush = SolidColor(cs.primary),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            AnimatedVisibility(query.isNotEmpty(), enter = fadeIn() + scaleIn(), exit = fadeOut() + scaleOut()) {
                IconButton({ onQuery("") }) { Icon(Icons.Outlined.Close, "Очистить", tint = cs.onSurface) }
            }
            IconButton(onToggleGrid) {
                AnimatedContent(
                    grid,
                    transitionSpec = { (fadeIn(tween(220)) + scaleIn(tween(260), initialScale = 0.5f)) togetherWith (fadeOut(tween(120)) + scaleOut(tween(160), targetScale = 0.5f)) },
                    label = "gridIcon"
                ) { g -> Icon(if (g) Icons.Outlined.ViewAgenda else Icons.Outlined.GridView, "Вид", tint = cs.onSurface) }
            }
            IconButton(onSettings) { Icon(Icons.Outlined.Settings, "Настройки", tint = cs.onSurface) }
        }
    }
}

@Composable
private fun FolderChips(selected: String, folders: List<Folder>, onSelect: (String) -> Unit) {
    LazyRow(contentPadding = PaddingValues(horizontal = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        item { Chip("Все", selected == "all") { onSelect("all") } }
        item { Chip("Без папки", selected == "none") { onSelect("none") } }
        items(folders, key = { it.id }) { f -> Chip(f.name, selected == f.id) { onSelect(f.id) } }
    }
}

@Composable
private fun Chip(text: String, selected: Boolean, onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    val a by animateFloatAsState(if (selected) 1f else 0f, tween(280), label = "chip")
    GlassSurface(Modifier.pressable(onClick = onClick, scaleTo = 0.92f), CircleShape) {
        Box(Modifier.background(cs.primary.copy(alpha = a * 0.55f)).padding(horizontal = 16.dp, vertical = 9.dp)) {
            Text(text, color = cs.onSurface, fontSize = 14.sp, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal, maxLines = 1)
        }
    }
}

@Composable
private fun ExpandableFab(expanded: Boolean, onToggle: () -> Unit, onPick: (InitialAction) -> Unit, modifier: Modifier) {
    val cs = MaterialTheme.colorScheme
    val rot by animateFloatAsState(if (expanded) 135f else 0f, spring(dampingRatio = 0.65f, stiffness = 300f), label = "rot")
    val items = listOf(
        Triple(InitialAction.IMAGE, "Изображение", Icons.Outlined.Image),
        Triple(InitialAction.AUDIO, "Аудио", Icons.Outlined.Mic),
        Triple(InitialAction.CHECKLIST, "Список", Icons.Outlined.CheckBox),
        Triple(InitialAction.TEXT, "Текст", Icons.Outlined.TextFields),
    )
    Column(modifier, horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items.forEachIndexed { i, (action, label, icon) ->
            val delay = (items.size - 1 - i) * 45
            AnimatedVisibility(
                expanded,
                enter = fadeIn(tween(200, delay)) + scaleIn(tween(300, delay, FastOutSlowInEasing), 0.6f, TransformOrigin(1f, 1f)) +
                    slideInVertically(tween(300, delay, FastOutSlowInEasing)) { it / 2 },
                exit = fadeOut(tween(120)) + scaleOut(tween(160), 0.6f, TransformOrigin(1f, 1f))
            ) {
                GlassSurface(Modifier.pressable(onClick = { onPick(action) }), CircleShape, strong = true) {
                    Row(Modifier.padding(horizontal = 20.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(icon, null, tint = cs.onSurface)
                        Spacer(Modifier.width(12.dp))
                        Text(label, color = cs.onSurface, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }
        }
        GlassSurface(
            Modifier.size(64.dp).pressable(onClick = onToggle, scaleTo = 0.9f),
            RoundedCornerShape(22.dp), tint = cs.primary, strong = true
        ) {
            Icon(Icons.Outlined.Add, "Новая заметка", tint = cs.onSurface, modifier = Modifier.align(Alignment.Center).size(30.dp).rotate(rot))
        }
    }
}

/**
 * Подложка шторки. Всегда непрозрачна настолько, насколько задано в настройках
 * (по умолчанию почти сплошная), так что текст читается поверх заметок.
 */
@Composable
fun DrawerBackdrop(st: Settings, modifier: Modifier, shape: Shape, content: @Composable BoxScope.(fg: Color) -> Unit) {
    val cs = M3Theme.colorScheme
    val base = st.drawerColor?.let { Color(it) } ?: cs.surface
    val img = st.drawerImage?.takeIf { File(it).exists() }
    val fg = when {
        img != null -> Color.White
        st.drawerColor == null -> cs.onSurface
        else -> contrastOn(base.copy(alpha = st.drawerOpacity).compositeOver(cs.background))
    }
    Box(modifier.clip(shape)) {
        Box(Modifier.matchParentSize().background(cs.background))
        if (img != null) {
            AsyncImage(
                model = File(img), contentDescription = null, contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
                    .graphicsLayer { scaleX = 1.1f; scaleY = 1.1f; alpha = st.drawerOpacity }
                    .blur(st.drawerBlur.dp, BlurredEdgeTreatment.Unbounded)
            )
            Box(Modifier.matchParentSize().background(Color.Black.copy(alpha = st.drawerDim)))
        } else {
            Box(Modifier.matchParentSize().background(base.copy(alpha = st.drawerOpacity)))
        }
        if (st.drawerGlass) {
            Box(
                Modifier.matchParentSize()
                    .background(Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.10f), Color.Transparent, Color.White.copy(alpha = 0.04f))))
                    .border(
                        1.dp,
                        Brush.linearGradient(listOf(Color.White.copy(alpha = 0.45f), Color.White.copy(alpha = 0.05f), Color.White.copy(alpha = 0.25f))),
                        shape
                    )
            )
        }
        content(this, fg)
    }
}

@Composable
private fun DrawerContent(
    st: Settings,
    filter: String, folders: List<Folder>, notes: List<Note>,
    avatarPath: String?, profileName: String,
    onFilter: (String) -> Unit, onSettings: () -> Unit, onNewFolder: () -> Unit,
    onRename: (Folder) -> Unit, onDelete: (Folder) -> Unit,
) {
    ModalDrawerSheet(
        drawerContainerColor = Color.Transparent, drawerTonalElevation = 0.dp,
        drawerShape = RectangleShape,
        windowInsets = WindowInsets(0, 0, 0, 0), modifier = Modifier.width(st.drawerWidth.coerceIn(240, 360).dp)
    ) {
        DrawerBackdrop(
            st, Modifier.fillMaxHeight().fillMaxWidth(),
            RoundedCornerShape(topEnd = st.drawerCorner.dp, bottomEnd = st.drawerCorner.dp)
        ) { fg ->
            // внутри шторки цвета текста подстраиваются под её фон
            M3Theme(
                colorScheme = M3Theme.colorScheme.copy(onSurface = fg, onSurfaceVariant = fg.copy(alpha = 0.7f)),
                typography = M3Theme.typography
            ) {
                DrawerBody(filter, folders, notes, avatarPath, profileName, onFilter, onSettings, onNewFolder, onRename, onDelete)
            }
        }
    }
}

@Composable
fun DrawerBody(
    filter: String, folders: List<Folder>, notes: List<Note>,
    avatarPath: String?, profileName: String,
    onFilter: (String) -> Unit, onSettings: () -> Unit, onNewFolder: () -> Unit,
    onRename: (Folder) -> Unit, onDelete: (Folder) -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val active = notes.filter { it.deletedAt == null }
    Column(Modifier.verticalScroll(rememberScrollState()).statusBarsPadding().navigationBarsPadding().padding(16.dp)) {
        Row(Modifier.padding(start = 8.dp, top = 12.dp, bottom = 20.dp), verticalAlignment = Alignment.CenterVertically) {
            Avatar(avatarPath, profileName, 48.dp)
            Spacer(Modifier.width(12.dp))
            Text(profileName.ifBlank { "Glass Notes" }, fontSize = 22.sp, fontWeight = FontWeight.SemiBold, color = cs.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        DrawerItem(Icons.Outlined.Lightbulb, "Заметки", filter == "all", active.count { !it.archived }) { onFilter("all") }
        DrawerItem(Icons.Outlined.Notifications, "Напоминания", filter == "reminders", active.count { !it.archived && it.reminderAt != null }) { onFilter("reminders") }
        DrawerItem(Icons.Outlined.FolderOpen, "Без папки", filter == "none", active.count { !it.archived && it.folderId == null }) { onFilter("none") }
        Spacer(Modifier.height(12.dp))
        Text("ПАПКИ", fontSize = 12.sp, letterSpacing = 1.sp, color = cs.onSurfaceVariant, modifier = Modifier.padding(start = 12.dp, bottom = 6.dp))
        folders.forEach { f ->
            var menu by remember { mutableStateOf(false) }
            DrawerItem(
                Icons.Outlined.Folder, f.name, filter == f.id, active.count { !it.archived && it.folderId == f.id },
                trailing = {
                    Box {
                        IconButton({ menu = true }, Modifier.size(36.dp)) { Icon(Icons.Outlined.MoreVert, "Ещё", tint = cs.onSurfaceVariant) }
                        DropdownMenu(menu, { menu = false }) {
                            DropdownMenuItem({ Text("Переименовать") }, { menu = false; onRename(f) }, leadingIcon = { Icon(Icons.Outlined.Edit, null) })
                            DropdownMenuItem({ Text("Удалить папку") }, { menu = false; onDelete(f) }, leadingIcon = { Icon(Icons.Outlined.Delete, null) })
                        }
                    }
                }
            ) { onFilter(f.id) }
        }
        DrawerItem(Icons.Outlined.CreateNewFolder, "Создать папку", false, null) { onNewFolder() }
        Spacer(Modifier.height(12.dp))
        DrawerItem(Icons.Outlined.Archive, "Архив", filter == "archive", notes.count { it.inArchive }) { onFilter("archive") }
        DrawerItem(Icons.Outlined.Delete, "Корзина", filter == "trash", notes.count { it.inTrash }) { onFilter("trash") }
        Spacer(Modifier.height(12.dp))
        DrawerItem(Icons.Outlined.Settings, "Настройки", false, null) { onSettings() }
    }
}

@Composable
private fun DrawerItem(
    icon: ImageVector, label: String, selected: Boolean, count: Int?,
    trailing: (@Composable () -> Unit)? = null, onClick: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val a by animateFloatAsState(if (selected) 1f else 0f, tween(260), label = "sel")
    Row(
        Modifier.fillMaxWidth().padding(vertical = 2.dp).clip(CircleShape)
            .background(cs.primary.copy(alpha = a * 0.35f))
            .pressable(onClick = onClick, scaleTo = 0.97f)
            .padding(start = 14.dp, end = 8.dp, top = 6.dp, bottom = 6.dp)
            .height(36.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = cs.onSurface)
        Spacer(Modifier.width(16.dp))
        Text(label, color = cs.onSurface, fontSize = 16.sp, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
        if (count != null) Text("$count", color = cs.onSurfaceVariant, fontSize = 13.sp, modifier = Modifier.padding(end = 6.dp))
        trailing?.invoke()
    }
}
