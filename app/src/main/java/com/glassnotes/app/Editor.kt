package com.glassnotes.app

import android.Manifest
import android.content.pm.PackageManager
import android.media.MediaPlayer
import android.os.Build
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.outlined.AddBox
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.AttachFile
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.FormatColorReset
import androidx.compose.material.icons.outlined.InsertDriveFile
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.ArrowDownward
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CheckBox
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.FormatBold
import androidx.compose.material.icons.outlined.FormatClear
import androidx.compose.material.icons.outlined.FormatItalic
import androidx.compose.material.icons.outlined.FormatUnderlined
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.Redo
import androidx.compose.material.icons.outlined.StrikethroughS
import androidx.compose.material.icons.outlined.TextFields
import androidx.compose.material.icons.outlined.Undo
import androidx.compose.material.icons.outlined.Unarchive
import androidx.compose.material.icons.outlined.Wallpaper
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.OffsetMapping
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.compose.ui.platform.LocalLifecycleOwner
import coil.compose.AsyncImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

private enum class Panel { NONE, ADD, FORMAT, BACKGROUND, MORE }

/** Совпадение при поиске по заметке: блок ("title" — заголовок), пункт чек-листа (если есть) и позиция в тексте. */
private data class Hit(val blockId: String, val itemId: String?, val start: Int)

/** Состояние поиска, которое получают блоки для подсветки; пустой [query] — подсветки нет. */
private data class Find(val query: String, val cur: Hit?)

private fun findHits(ed: EditorState, q: String): List<Hit> {
    if (q.isEmpty()) return emptyList()
    val out = ArrayList<Hit>()
    fun scan(text: String, bid: String, iid: String?) {
        var i = text.indexOf(q, 0, true)
        while (i >= 0) {
            out.add(Hit(bid, iid, i))
            i = text.indexOf(q, i + q.length, true)
        }
    }
    scan(ed.title.text, "title", null)
    ed.blocks.forEach { b ->
        when (b) {
            is ETextBlock -> scan(b.value.text, b.id, null)
            is ECheckBlock -> b.items.forEach { scan(it.text, b.id, it.id) }
            else -> {}
        }
    }
    return out
}

/** Подсвечивает все вхождения [q]; вхождение с началом [cur] — «текущее», ярче остальных. */
private fun highlight(base: AnnotatedString, q: String, cur: Int): AnnotatedString {
    if (q.isEmpty()) return base
    val t = base.text
    return buildAnnotatedString {
        append(base)
        var i = t.indexOf(q, 0, true)
        while (i >= 0) {
            val c = if (i == cur) Color(0xFFFF9800) else Color(0xFFFFEB3B).copy(alpha = 0.6f)
            addStyle(SpanStyle(background = c, color = Color.Black), i, i + q.length)
            i = t.indexOf(q, i + q.length, true)
        }
    }
}

@Composable
fun EditorScreen(vm: MainVm, noteId: String, initial: InitialAction, onClose: () -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val dark = LocalDark.current
    val glass = LocalGlass.current
    val cs = MaterialTheme.colorScheme
    val focusManager = LocalFocusManager.current
    val folders by vm.repo.folders.collectAsState()
    val settingsState by vm.settings.state.collectAsState()
    val loaded = remember(noteId) { vm.noteFor(noteId) }
    if (loaded.locked) {
        // защищённая заметка без ключа (например, после перезапуска процесса) — не открываем и не перезаписываем
        LaunchedEffect(Unit) { vm.pendingUnlock = noteId; onClose() }
        return
    }
    val ed = remember(noteId) { EditorState(loaded, initial).also { it.lockKey = vm.keys[noteId] } }

    var panel by remember { mutableStateOf(Panel.NONE) }
    var showFolder by remember { mutableStateOf(false) }
    var showReminder by remember { mutableStateOf(false) }
    var showSetPwd by remember { mutableStateOf(false) }
    var showRemovePwd by remember { mutableStateOf(false) }
    var showDelete by remember { mutableStateOf(false) }
    var showRecord by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var findOpen by remember { mutableStateOf(false) }
    var findQ by remember { mutableStateOf("") }
    var findIdx by remember { mutableIntStateOf(0) }
    var savingFile by remember { mutableStateOf<EFileBlock?>(null) }
    val listState = rememberLazyListState()

    fun toast(s: String) = Toast.makeText(ctx, s, Toast.LENGTH_SHORT).show()
    // TODO: тосты иногда накладываются друг на друга — нужен одиночный

    fun commit() {
        if (ed.deleted) return
        val n = ed.toNote()
        if (n.isBlank() && n.mediaPaths().isEmpty()) vm.discard(n.id) else vm.save(n, ed.lockKey)
    }

    // автосохранение при уходе в фон и закрытии
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, ed) {
        val obs = LifecycleEventObserver { _, e -> if (e == Lifecycle.Event.ON_PAUSE) commit() }
        lifecycleOwner.lifecycle.addObserver(obs)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(obs)
            commit()
            vm.keys.remove(ed.base.id)
            FileCrypto.clearCache(ctx) // убираем расшифрованные копии вложений
        }
    }
    BackHandler {
        when {
            panel != Panel.NONE -> { panel = Panel.NONE }
            findOpen -> { findOpen = false; findQ = "" }
            else -> { commit(); onClose() }
        }
    }

    // ----- launchers
    val pickImage = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) scope.launch {
            val p = withContext(Dispatchers.IO) { vm.repo.copyToMedia(uri) }
            if (p != null) ed.insertBlock(EImageBlock(newId(), p))
        }
    }
    val pickBg = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) scope.launch {
            val p = withContext(Dispatchers.IO) { vm.repo.copyToMedia(uri) }
            if (p != null) { ed.recordHistory(); ed.bgImage = p }
        }
    }
    val pickFile = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) scope.launch {
            busy = true
            val b = withContext(Dispatchers.IO) { vm.repo.importFile(uri) }
            busy = false
            if (b != null) ed.insertBlock(EFileBlock(b.id, b.path, b.name, b.size, b.mime, b.key))
            else toast("Не удалось добавить файл")
        }
    }
    val saveFile = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("*/*")) { uri ->
        val b = savingFile
        savingFile = null
        if (uri != null && b != null) scope.launch {
            val ok = withContext(Dispatchers.IO) {
                runCatching {
                    ctx.contentResolver.openOutputStream(uri)!!.use { FileCrypto.decrypt(File(b.path), it, b.key) }
                }.isSuccess
            }
            toast(if (ok) "Файл сохранён" else "Не удалось сохранить файл")
        }
    }
    var cameraPath by rememberSaveable { mutableStateOf<String?>(null) }
    val takePhoto = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        val f = cameraPath?.let { File(it) }
        if (ok && f != null) ed.insertBlock(EImageBlock(newId(), f.absolutePath)) else f?.delete()
        cameraPath = null
    }
    val micPerm = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { if (it) showRecord = true }
    val notifPerm = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }

    fun launchCamera() {
        val f = vm.repo.newMediaFile("jpg")
        cameraPath = f.absolutePath
        takePhoto.launch(FileProvider.getUriForFile(ctx, "${ctx.packageName}.files", f))
    }
    fun startRecord() {
        if (ContextCompat.checkSelfPermission(ctx, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) showRecord = true
        else micPerm.launch(Manifest.permission.RECORD_AUDIO)
    }
    fun pickPhoto() = pickImage.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))

    /** Расшифровывает вложение во временную копию и открывает во внешнем приложении. */
    fun openFile(b: EFileBlock) {
        scope.launch {
            val f = withContext(Dispatchers.IO) { FileCrypto.openCopy(ctx, b.path, b.key, b.name) }
            if (f == null) { toast("Не удалось расшифровать файл"); return@launch }
            val uri = FileProvider.getUriForFile(ctx, "${ctx.packageName}.files", f)
            val i = Intent(Intent.ACTION_VIEW).setDataAndType(uri, FileCrypto.mimeOf(b.mime, b.name))
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            try { ctx.startActivity(i) } catch (e: Exception) { toast("Нет приложения для этого типа файла") }
        }
    }

    /** Текст заметки для «Скопировать» / «Отправить». */
    fun noteText(): String = ed.toNote().searchableText().trim()

    var initialDone by rememberSaveable(noteId) { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (initialDone) return@LaunchedEffect
        initialDone = true
        when (initial) {
            InitialAction.IMAGE -> pickPhoto()
            InitialAction.AUDIO -> startRecord()
            else -> {}
        }
    }

    // шторки открываются поверх клавиатуры, как в Google Keep: клавиатуру прячем
    fun togglePanel(p: Panel) {
        focusManager.clearFocus()
        panel = if (panel == p) Panel.NONE else p
    }
    // панель форматирования не забирает фокус — можно менять шрифт прямо во время письма
    fun toggleFormat() {
        if (panel == Panel.FORMAT) { panel = Panel.NONE; return }
        panel = Panel.FORMAT
        val cur = ed.blocks.firstOrNull { it.id == ed.focusedId } as? ETextBlock
        if (cur == null) {
            val tb = ed.blocks.lastOrNull { it is ETextBlock } as? ETextBlock
            if (tb != null) {
                ed.focusedId = tb.id
                ed.pendingFocus = tb.id
            }
        }
    }
    val lastPanel = remember { arrayOf(Panel.ADD) }
    if (panel != Panel.NONE && panel != Panel.FORMAT) lastPanel[0] = panel

    // ----- поиск по заметке
    val hits = if (findOpen) findHits(ed, findQ) else emptyList()
    val curHit = if (hits.isEmpty()) null else hits[findIdx.mod(hits.size)]
    val find = Find(if (findOpen) findQ else "", curHit)
    LaunchedEffect(curHit) {
        val h = curHit ?: return@LaunchedEffect
        val idx = if (h.blockId == "title") 0 else 1 + ed.blocks.indexOfFirst { it.id == h.blockId }
        if (idx >= 0) runCatching { listState.animateScrollToItem(idx) }
    }

    // ----- цвета
    val hasImg = ed.bgImage != null && File(ed.bgImage!!).exists()
    val fg by animateColorAsState(if (hasImg) Color.White else cs.onSurface, tween(300), label = "fg")
    val tint = noteColorOf(ed.bgColor, dark)
    val tintAnim by animateColorAsState(tint ?: Color.Transparent, tween(400), label = "tint")
    val topPad = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val focused = ed.blocks.firstOrNull { it.id == ed.focusedId } as? ETextBlock
    val folderName = folders.firstOrNull { it.id == ed.folderId }?.name

    Box(Modifier.fillMaxSize()) {
        // фон заметки
        Box(Modifier.fillMaxSize().background(tintAnim.copy(alpha = tintAnim.alpha * (if (glass) 0.85f else 1f))))
        Crossfade(ed.bgImage, animationSpec = tween(500), label = "bgimg") { p ->
            if (p != null && File(p).exists()) {
                Box(Modifier.fillMaxSize()) {
                    AsyncImage(File(p), null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                    Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.38f)))
                }
            }
        }

        Box(Modifier.fillMaxSize().imePadding()) {
            LazyColumn(
                Modifier.fillMaxSize(),
                state = listState,
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = topPad + 84.dp, bottom = if (panel == Panel.FORMAT) 200.dp else 130.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                item(key = "title") {
                    val titleCur = find.cur?.takeIf { it.blockId == "title" }?.start ?: -1
                    val titleVt = remember(find.query, titleCur) {
                        VisualTransformation { t ->
                            TransformedText(highlight(AnnotatedString(t.text), find.query, titleCur), OffsetMapping.Identity)
                        }
                    }
                    BasicTextField(
                        value = ed.title, onValueChange = { ed.onTitleChange(it) },
                        textStyle = TextStyle(color = fg, fontSize = 28.sp, fontWeight = FontWeight.Medium, fontFamily = LocalAppFont.current),
                        cursorBrush = SolidColor(fg),
                        visualTransformation = titleVt,
                        modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp).onFocusChanged { if (it.isFocused) ed.focusedId = null },
                        decorationBox = { inner ->
                            Box {
                                if (ed.title.text.isEmpty()) Text("Название", color = fg.copy(alpha = 0.45f), fontSize = 28.sp, fontWeight = FontWeight.Medium)
                                inner()
                            }
                        }
                    )
                }
                items(ed.blocks, key = { it.id }) { b ->
                    BlockHost(
                        b, ed, fg, find,
                        onOpenFile = { openFile(it) },
                        onSaveFile = { savingFile = it; saveFile.launch(it.name) },
                        modifier = Modifier.animateItem()
                    )
                }
                // папка — «ярлык» под текстом, как в Google Keep
                if (folderName != null) item(key = "folder") {
                    FolderChip(folderName, fg) { showFolder = true }
                }
            }

            // верхняя панель
            if (findOpen) {
                FindBar(
                    q = findQ, onQ = { findQ = it; findIdx = 0 },
                    count = hits.size, index = if (hits.isEmpty()) 0 else findIdx.mod(hits.size),
                    onPrev = { findIdx-- }, onNext = { findIdx++ },
                    onClose = { findOpen = false; findQ = "" }
                )
            } else {
                Row(
                    Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        Modifier.size(44.dp).clip(CircleShape).pressable(onClick = { commit(); onClose() }, scaleTo = 0.85f),
                        contentAlignment = Alignment.Center
                    ) { Icon(Icons.Outlined.ArrowBack, "Назад", tint = fg) }
                    Box(Modifier.alpha(if (ed.canUndo) 1f else 0.35f)) {
                        GlassIconButton(
                            Icons.Outlined.Undo, "Отменить", { if (ed.canUndo) ed.undo() },
                            size = 44, shape = RoundedCornerShape(15.dp)
                        )
                    }
                    Box(Modifier.alpha(if (ed.canRedo) 1f else 0.35f)) {
                        GlassIconButton(
                            Icons.Outlined.Redo, "Повторить", { if (ed.canRedo) ed.redo() },
                            size = 44, shape = RoundedCornerShape(15.dp)
                        )
                    }
                    Spacer(Modifier.weight(1f))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        GlassIconButton(
                            if (ed.pinned) Icons.Filled.PushPin else Icons.Outlined.PushPin, "Закрепить",
                            { ed.recordHistory(); ed.pinned = !ed.pinned },
                            active = ed.pinned, size = 44, shape = RoundedCornerShape(15.dp)
                        )
                        GlassIconButton(
                            if (ed.reminderAt != null) Icons.Outlined.NotificationsActive else Icons.Outlined.Notifications, "Напоминание",
                            {
                                if (Build.VERSION.SDK_INT >= 33 &&
                                    ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                                ) notifPerm.launch(Manifest.permission.POST_NOTIFICATIONS)
                                showReminder = true
                            }, active = ed.reminderAt != null, size = 44, shape = RoundedCornerShape(15.dp)
                        )
                        GlassIconButton(
                            if (ed.lockKey != null) Icons.Outlined.Lock else Icons.Outlined.LockOpen, "Пароль",
                            { if (ed.lockKey != null) showRemovePwd = true else showSetPwd = true },
                            active = ed.lockKey != null, size = 44, shape = RoundedCornerShape(15.dp)
                        )
                    }
                }
            }

            // нижняя панель — как в Google Keep: «+», фон, формат слева, «ещё» справа
            Column(
                Modifier.align(Alignment.BottomCenter).fillMaxWidth().navigationBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // панель форматирования видна прямо над клавиатурой, фокус с текста не снимается
                AnimatedVisibility(
                    panel == Panel.FORMAT,
                    enter = fadeIn(tween(180)) + slideInVertically(tween(220)) { it / 2 },
                    exit = fadeOut(tween(140)) + slideOutVertically(tween(180)) { it / 2 }
                ) {
                    FormatBar(
                        b = focused,
                        onToggle = { flag -> focused?.let { ed.toggleFlag(it, flag) } },
                        onSize = { lvl -> focused?.let { ed.setSize(it, lvl) } },
                        onClear = { focused?.let { ed.clearFormatting(it) } },
                    )
                }
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    GlassIconButton(Icons.Outlined.AddBox, "Добавить", { togglePanel(Panel.ADD) }, active = panel == Panel.ADD, size = 52)
                    GlassIconButton(Icons.Outlined.Palette, "Цвет и фон", { togglePanel(Panel.BACKGROUND) }, active = panel == Panel.BACKGROUND, size = 52)
                    GlassIconButton(Icons.Outlined.TextFields, "Формат", { toggleFormat() }, active = panel == Panel.FORMAT, size = 52)
                    Spacer(Modifier.weight(1f))
                    GlassIconButton(Icons.Outlined.MoreVert, "Ещё", { togglePanel(Panel.MORE) }, active = panel == Panel.MORE, size = 52)
                }
            }
        }

        // затемнение и шторка снизу (в стиле Google Keep)
        AnimatedVisibility(panel != Panel.NONE && panel != Panel.FORMAT, enter = fadeIn(tween(200)), exit = fadeOut(tween(200))) {
            Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.40f)).noRippleClickable { panel = Panel.NONE })
        }
        AnimatedVisibility(
            panel != Panel.NONE && panel != Panel.FORMAT,
            modifier = Modifier.align(Alignment.BottomCenter),
            enter = fadeIn(tween(200)) + slideInVertically(tween(300)) { it },
            exit = fadeOut(tween(160)) + slideOutVertically(tween(220)) { it }
        ) {
            KeepSheet {
                when (lastPanel[0]) {
                    Panel.ADD -> {
                        SheetItem(Icons.Outlined.PhotoCamera, "Сделать снимок") { panel = Panel.NONE; launchCamera() }
                        SheetItem(Icons.Outlined.Image, "Добавить картинку") { panel = Panel.NONE; pickPhoto() }
                        SheetItem(Icons.Outlined.Mic, "Аудиозапись") { panel = Panel.NONE; startRecord() }
                        SheetItem(Icons.Outlined.AttachFile, "Файл (шифруется)") { panel = Panel.NONE; pickFile.launch(arrayOf("*/*")) }
                        SheetItem(Icons.Outlined.CheckBox, "Чек-лист") {
                            ed.insertBlock(ECheckBlock(newId(), listOf(ECheckItem(newId(), "", false)))); panel = Panel.NONE
                        }
                        SheetItem(Icons.Outlined.TextFields, "Текстовый блок") {
                            ed.insertBlock(ETextBlock(newId(), "", emptyList())); panel = Panel.NONE
                        }
                    }
                    Panel.BACKGROUND -> ColorSheet(ed, dark, onPickImage = {
                        pickBg.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    })
                    Panel.FORMAT -> {}
                    Panel.MORE -> {
                        SheetTitle("Изменено ${formatTime(ed.base.updatedAt)}")
                        SheetItem(Icons.Outlined.Folder, if (folderName != null) "Папка: $folderName" else "Папка") {
                            panel = Panel.NONE; showFolder = true
                        }
                        if (ed.base.deletedAt == null) SheetItem(
                            if (ed.archived) Icons.Outlined.Unarchive else Icons.Outlined.Archive,
                            if (ed.archived) "Убрать из архива" else "В архив"
                        ) {
                            panel = Panel.NONE
                            ed.archived = !ed.archived
                            if (ed.archived) { ed.pinned = false; ed.reminderAt = null }
                            commit()
                            onClose()
                        }
                        SheetItem(Icons.Outlined.Search, "Найти в заметке") { panel = Panel.NONE; findOpen = true }
                        SheetItem(Icons.Outlined.ContentCopy, "Скопировать") {
                            panel = Panel.NONE
                            val cm = ctx.getSystemService(ClipboardManager::class.java)
                            cm?.setPrimaryClip(ClipData.newPlainText("note", noteText()))
                            toast("Скопировано")
                        }
                        SheetItem(Icons.Outlined.Share, "Отправить") {
                            panel = Panel.NONE
                            val i = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, noteText())
                            runCatching { ctx.startActivity(Intent.createChooser(i, null)) }
                        }
                        SheetItem(
                            Icons.Outlined.Delete,
                            if (ed.base.deletedAt != null) "Удалить навсегда" else "Удалить"
                        ) { panel = Panel.NONE; showDelete = true }
                    }
                    Panel.NONE -> {}
                }
            }
        }

        if (busy) Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.35f)).noRippleClickable { }, contentAlignment = Alignment.Center) {
            GlassSurface(shape = RoundedCornerShape(24.dp), strong = true) {
                Row(Modifier.padding(horizontal = 24.dp, vertical = 18.dp), verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 3.dp, color = cs.primary)
                    Spacer(Modifier.width(16.dp))
                    Text("Шифрование файла…", color = cs.onSurface, fontSize = 15.sp)
                }
            }
        }
    }

    // ----- диалоги
    if (showFolder) FolderPickerDialog(
        folders, ed.folderId,
        onPick = { ed.recordHistory(); ed.folderId = it },
        onCreate = { ed.recordHistory(); ed.folderId = vm.repo.addFolder(it) },
        onDismiss = { showFolder = false }
    )
    if (showReminder) ReminderDialog(ed.reminderAt, onSet = { ed.recordHistory(); ed.reminderAt = it }, onDismiss = { showReminder = false })
    AnimatedVisibility(
        showSetPwd,
        enter = fadeIn(tween(300)) + scaleIn(tween(350), initialScale = 1.06f),
        exit = fadeOut(tween(300)) + scaleOut(tween(300), targetScale = 0.96f)
    ) {
        PasswordScreen(
            title = "Пароль на заметку (AES-256)", askConfirm = true, minLen = settingsState.minPwd, st = settingsState,
            verify = { p ->
                val salt = ed.lockSalt ?: Crypto.newSalt()
                val key = withContext(Dispatchers.Default) { Crypto.deriveKey(p, salt) }
                ed.lockSalt = salt; ed.lockKey = key; vm.keys[ed.base.id] = key
                true
            },
            onSuccess = { showSetPwd = false; commit() },
            onCancel = { showSetPwd = false },
            hint = null
        )
    }
    if (showRemovePwd) ConfirmDialog("Снять шифрование?", "Заметка снова будет храниться в открытом виде.", "Снять",
        { ed.lockKey = null; ed.lockSalt = null; vm.keys.remove(ed.base.id); commit() }, { showRemovePwd = false })
    if (showDelete) {
        if (ed.base.deletedAt != null) ConfirmDialog(
            "Удалить навсегда?", "Заметка и все её вложения будут удалены без возможности восстановления.",
            "Удалить", {
                ed.deleted = true; ed.deletedForever = true; vm.deleteForever(ed.base.id); onClose()
            }, { showDelete = false }
        ) else ConfirmDialog(
            "Удалить заметку?", "Заметка переместится в корзину. Её можно будет восстановить в течение 7 дней.",
            "Удалить", {
                ed.deleted = true; vm.trash(ed.base.id); onClose()
            }, { showDelete = false }
        )
    }
    if (showRecord) RecordDialog(
        newFile = { vm.repo.newMediaFile("m4a") },
        onDone = { path, dur -> ed.insertBlock(EAudioBlock(newId(), path, dur)) },
        onDismiss = { showRecord = false }
    )
}

// ---------------------------------------------------------------- шторки и панели

/** Нижняя шторка со скруглёнными верхними углами; тапы по ней не доходят до затемнения. */
@Composable
private fun KeepSheet(content: @Composable ColumnScope.() -> Unit) {
    val cs = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    Box(Modifier.fillMaxWidth().clip(shape).background(cs.surface.copy(alpha = 0.93f)).noRippleClickable { }) {
        GlassSurface(Modifier.fillMaxWidth(), shape, strong = true) {
            Column(Modifier.fillMaxWidth().navigationBarsPadding().padding(top = 8.dp, bottom = 12.dp), content = content)
        }
    }
}

@Composable
private fun SheetTitle(text: String) {
    Text(
        text, color = MaterialTheme.colorScheme.onSurface, fontSize = 17.sp, fontWeight = FontWeight.Medium,
        modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 14.dp, bottom = 10.dp)
    )
}

@Composable
private fun SheetItem(icon: ImageVector, label: String, onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    Row(
        Modifier.fillMaxWidth().pressable(onClick = onClick, scaleTo = 0.98f).padding(horizontal = 24.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = cs.onSurface, modifier = Modifier.size(26.dp))
        Spacer(Modifier.width(28.dp))
        Text(label, color = cs.onSurface, fontSize = 17.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun FolderChip(name: String, fg: Color, onClick: () -> Unit) {
    Row(
        Modifier.padding(top = 18.dp).clip(RoundedCornerShape(14.dp)).background(fg.copy(alpha = 0.14f))
            .pressable(onClick = onClick, scaleTo = 0.95f).padding(horizontal = 18.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) { Text(name, color = fg, fontSize = 15.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) }
}

@Composable
private fun FindBar(
    q: String, onQ: (String) -> Unit, count: Int, index: Int,
    onPrev: () -> Unit, onNext: () -> Unit, onClose: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val fr = remember { FocusRequester() }
    LaunchedEffect(Unit) { delay(60); runCatching { fr.requestFocus() } }
    GlassSurface(
        Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 12.dp, vertical = 8.dp),
        RoundedCornerShape(26.dp), strong = true
    ) {
        Row(Modifier.fillMaxWidth().height(52.dp).padding(start = 18.dp, end = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                if (q.isEmpty()) Text("Найти в заметке", color = cs.onSurfaceVariant, fontSize = 16.sp)
                BasicTextField(
                    value = q, onValueChange = onQ, singleLine = true,
                    textStyle = TextStyle(color = cs.onSurface, fontSize = 16.sp, fontFamily = LocalAppFont.current),
                    cursorBrush = SolidColor(cs.onSurface),
                    modifier = Modifier.fillMaxWidth().focusRequester(fr)
                )
            }
            if (q.isNotEmpty()) Text(
                if (count == 0) "0" else "${index + 1}/$count",
                color = cs.onSurfaceVariant, fontSize = 13.sp, modifier = Modifier.padding(horizontal = 6.dp)
            )
            MiniAction(Icons.Outlined.ArrowUpward, "Предыдущее", count > 0, onPrev)
            MiniAction(Icons.Outlined.ArrowDownward, "Следующее", count > 0, onNext)
            MiniAction(Icons.Outlined.Close, "Закрыть поиск", true, onClose)
        }
    }
}

/**
 * Панель форматирования как в Google Keep: H1/H2/Aa + мелкий, жирный, курсив,
 * подчёркивание, зачёркивание и сброс. Не забирает фокус у текстового поля.
 */
@Composable
private fun FormatBar(
    b: ETextBlock?,
    onToggle: (Int) -> Unit,
    onSize: (Int) -> Unit,
    onClear: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val scroll = rememberScrollState()
    GlassSurface(Modifier.fillMaxWidth(), RoundedCornerShape(24.dp), strong = true) {
        if (b == null) {
            Text(
                "Нажмите на текст заметки, чтобы менять шрифт",
                color = cs.onSurfaceVariant, fontSize = 14.sp,
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp)
            )
        } else {
            Row(
                Modifier.fillMaxWidth().horizontalScroll(scroll).padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                SizeButton("H1", 17, b.sizeActive(3)) { onSize(3) }
                SizeButton("H2", 15, b.sizeActive(2)) { onSize(2) }
                SizeButton("Aa", 14, b.sizeActive(0)) { onSize(0) }
                SizeButton("a", 11, b.sizeActive(1)) { onSize(1) }
                Box(Modifier.padding(horizontal = 2.dp).width(1.dp).height(24.dp).background(cs.onSurface.copy(alpha = 0.18f)))
                InlineFmt(Icons.Outlined.FormatBold, "Жирный", b.flagActive(St.BOLD), St.BOLD, onToggle)
                InlineFmt(Icons.Outlined.FormatItalic, "Курсив", b.flagActive(St.ITALIC), St.ITALIC, onToggle)
                InlineFmt(Icons.Outlined.FormatUnderlined, "Подчёркнутый", b.flagActive(St.UNDER), St.UNDER, onToggle)
                InlineFmt(Icons.Outlined.StrikethroughS, "Зачёркнутый", b.flagActive(St.STRIKE), St.STRIKE, onToggle)
                Box(Modifier.padding(horizontal = 2.dp).width(1.dp).height(24.dp).background(cs.onSurface.copy(alpha = 0.18f)))
                Box(
                    Modifier.size(width = 42.dp, height = 40.dp).clip(RoundedCornerShape(12.dp))
                        .pressable(onClick = onClear, scaleTo = 0.85f),
                    contentAlignment = Alignment.Center
                ) { Icon(Icons.Outlined.FormatClear, "Очистить форматирование", tint = cs.onSurface, modifier = Modifier.size(21.dp)) }
            }
        }
    }
}

@Composable
private fun SizeButton(label: String, fontSize: Int, active: Boolean, onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    val bg by animateColorAsState(
        if (active) cs.primary.copy(alpha = 0.55f) else Color.Transparent,
        tween(200), label = "szb"
    )
    Box(
        Modifier.size(width = 44.dp, height = 40.dp).clip(RoundedCornerShape(12.dp)).background(bg)
            .pressable(onClick = onClick, scaleTo = 0.88f),
        contentAlignment = Alignment.Center
    ) {
        Text(
            label, color = cs.onSurface, fontSize = fontSize.sp, maxLines = 1,
            fontWeight = if (label.startsWith("H")) FontWeight.Bold else FontWeight.Medium
        )
    }
}

@Composable
private fun InlineFmt(icon: ImageVector, desc: String, active: Boolean, flag: Int, onToggle: (Int) -> Unit) {
    val cs = MaterialTheme.colorScheme
    val bg by animateColorAsState(
        if (active) cs.primary.copy(alpha = 0.55f) else Color.Transparent,
        tween(200), label = "ifb"
    )
    Box(
        Modifier.size(width = 42.dp, height = 40.dp).clip(RoundedCornerShape(12.dp)).background(bg)
            .pressable(onClick = { onToggle(flag) }, scaleTo = 0.88f),
        contentAlignment = Alignment.Center
    ) { Icon(icon, desc, tint = cs.onSurface, modifier = Modifier.size(21.dp)) }
}

/** «Цвет» и «Фон» в одной шторке, как в Google Keep: кружки, выбранный отмечен галочкой. */
@Composable
private fun ColorSheet(ed: EditorState, dark: Boolean, onPickImage: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    SheetTitle("Цвет")
    LazyRow(contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            KeepCircle(cs.onSurface.copy(alpha = 0.06f), ed.bgColor == null && ed.bgImage == null, { ed.recordHistory(); ed.bgColor = null; ed.bgImage = null }) {
                Icon(Icons.Outlined.FormatColorReset, "Без цвета", tint = cs.onSurface.copy(alpha = 0.8f), modifier = Modifier.size(26.dp))
            }
        }
        items(NoteColors.size) { i ->
            KeepCircle(noteColorOf(i, dark) ?: Color.Transparent, ed.bgColor == i && ed.bgImage == null, { ed.recordHistory(); ed.bgColor = i; ed.bgImage = null })
        }
    }
    SheetTitle("Фон")
    Row(Modifier.padding(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        KeepCircle(cs.onSurface.copy(alpha = 0.06f), ed.bgImage == null, { ed.recordHistory(); ed.bgImage = null }) {
            Icon(Icons.Outlined.Close, "Без фона", tint = cs.onSurface.copy(alpha = 0.8f), modifier = Modifier.size(26.dp))
        }
        KeepCircle(cs.primary.copy(alpha = 0.30f), false, onPickImage) {
            Icon(Icons.Outlined.AddPhotoAlternate, "Своя картинка", tint = cs.onSurface, modifier = Modifier.size(26.dp))
        }
        val img = ed.bgImage
        if (img != null && File(img).exists()) {
            KeepCircle(Color.Transparent, true, onPickImage) {
                AsyncImage(File(img), null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
            }
        }
    }
    Spacer(Modifier.height(8.dp))
}

@Composable
private fun KeepCircle(fill: Color, selected: Boolean, onClick: () -> Unit, content: @Composable BoxScope.() -> Unit = {}) {
    val cs = MaterialTheme.colorScheme
    Box(Modifier.size(64.dp).pressable(onClick = onClick, scaleTo = 0.9f)) {
        Box(
            Modifier.align(Alignment.Center).size(56.dp).clip(CircleShape).background(fill)
                .border(
                    if (selected) 2.dp else 1.dp,
                    if (selected) cs.onSurface.copy(alpha = 0.85f) else cs.onSurface.copy(alpha = 0.25f), CircleShape
                ),
            contentAlignment = Alignment.Center, content = content
        )
        if (selected) Box(
            Modifier.align(Alignment.TopEnd).size(22.dp).clip(CircleShape).background(cs.primary),
            contentAlignment = Alignment.Center
        ) { Icon(Icons.Outlined.Check, null, tint = cs.onPrimary, modifier = Modifier.size(14.dp)) }
    }
}

// ---------------------------------------------------------------- блоки

@Composable
private fun BlockHost(
    b: EBlock, ed: EditorState, fg: Color, find: Find,
    onOpenFile: (EFileBlock) -> Unit, onSaveFile: (EFileBlock) -> Unit, modifier: Modifier,
) {
    val idx = ed.blocks.indexOf(b)
    val showControls = ed.focusedId == b.id && (ed.blocks.size > 1 || b !is ETextBlock)
    Column(modifier.fillMaxWidth().animateContentSize()) {
        AnimatedVisibility(showControls, enter = fadeIn() + expandVertically(), exit = fadeOut() + shrinkVertically()) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                GlassSurface(shape = CircleShape) {
                    Row(Modifier.padding(horizontal = 4.dp)) {
                        MiniAction(Icons.Outlined.ArrowUpward, "Выше", idx > 0) { ed.move(b, -1) }
                        MiniAction(Icons.Outlined.ArrowDownward, "Ниже", idx < ed.blocks.size - 1) { ed.move(b, 1) }
                        MiniAction(Icons.Outlined.Delete, "Удалить", true) { ed.removeBlock(b) }
                    }
                }
            }
        }
        when (b) {
            is ETextBlock -> TextBlockUi(b, ed, fg, find, hint = ed.blocks.size == 1)
            is ECheckBlock -> CheckBlockUi(b, ed, fg, find)
            is EImageBlock -> ImageBlockUi(b, ed)
            is EAudioBlock -> AudioBlockUi(b, ed, fg)
            is EFileBlock -> FileBlockUi(b, ed, fg, { onOpenFile(b) }, { onSaveFile(b) })
        }
    }
}

@Composable
private fun MiniAction(icon: ImageVector, desc: String, enabled: Boolean, onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    Box(
        Modifier.size(36.dp).clip(CircleShape).pressable(onClick = { if (enabled) onClick() }, scaleTo = 0.8f),
        contentAlignment = Alignment.Center
    ) { Icon(icon, desc, tint = cs.onSurface.copy(alpha = if (enabled) 1f else 0.3f), modifier = Modifier.size(18.dp)) }
}

@Composable
private fun TextBlockUi(b: ETextBlock, ed: EditorState, fg: Color, find: Find, hint: Boolean) {
    val fr = remember { FocusRequester() }
    LaunchedEffect(ed.pendingFocus) {
        if (ed.pendingFocus == b.id) {
            delay(30)
            runCatching { fr.requestFocus() }
            ed.pendingFocus = null
        }
    }
    val cur = find.cur?.takeIf { it.blockId == b.id && it.itemId == null }?.start ?: -1
    val vt = remember(b.styles, find.query, cur) {
        VisualTransformation { t ->
            TransformedText(highlight(buildStyled(t.text, b.styles), find.query, cur), OffsetMapping.Identity)
        }
    }
    BasicTextField(
        value = b.value, onValueChange = { ed.onTextChange(b, it) },
        textStyle = TextStyle(color = fg, fontSize = 16.sp, fontFamily = LocalAppFont.current),
        cursorBrush = SolidColor(fg),
        visualTransformation = vt,
        modifier = Modifier.fillMaxWidth().focusRequester(fr).onFocusChanged { if (it.isFocused) ed.focusedId = b.id },
        decorationBox = { inner ->
            Box(Modifier.padding(vertical = 4.dp)) {
                if (hint && b.value.text.isEmpty()) Text("Заметка", color = fg.copy(alpha = 0.45f), fontSize = 16.sp)
                inner()
            }
        }
    )
}

@Composable
private fun CheckBlockUi(b: ECheckBlock, ed: EditorState, fg: Color, find: Find) {
    Column(Modifier.fillMaxWidth()) {
        b.items.forEachIndexed { idx, item -> key(item.id) { CheckRow(b, item, idx, ed, fg, find) } }
        Row(
            Modifier.fillMaxWidth().noRippleClickable {
                ed.recordHistory()
                val n = ECheckItem(newId(), "", false)
                b.items.add(n); ed.focusedId = b.id; ed.pendingFocus = n.id
            }.padding(vertical = 8.dp, horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Outlined.Add, null, tint = fg.copy(alpha = 0.6f))
            Spacer(Modifier.width(14.dp))
            Text("Новый пункт", color = fg.copy(alpha = 0.6f), fontSize = 16.sp)
        }
    }
}

@Composable
private fun CheckRow(b: ECheckBlock, item: ECheckItem, idx: Int, ed: EditorState, fg: Color, find: Find) {
    val cs = MaterialTheme.colorScheme
    val fr = remember { FocusRequester() }
    var focused by remember { mutableStateOf(false) }
    LaunchedEffect(ed.pendingFocus) {
        if (ed.pendingFocus == item.id) {
            delay(30)
            runCatching { fr.requestFocus() }
            ed.pendingFocus = null
        }
    }
    fun remove() {
        ed.recordHistory()
        b.items.remove(item)
        if (b.items.isEmpty()) ed.removeBlock(b, record = false)
        else b.items.getOrNull(idx - 1)?.let { ed.pendingFocus = it.id }
    }
    val cur = find.cur?.takeIf { it.itemId == item.id }?.start ?: -1
    val vt = remember(find.query, cur) {
        VisualTransformation { t -> TransformedText(highlight(AnnotatedString(t.text), find.query, cur), OffsetMapping.Identity) }
    }
    val textAlpha by androidx.compose.animation.core.animateFloatAsState(if (item.checked) 0.5f else 1f, tween(250), label = "ta")
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
        Checkbox(
            checked = item.checked,
            onCheckedChange = { ed.recordHistory(); item.checked = it; ed.focusedId = b.id },
            colors = CheckboxDefaults.colors(checkedColor = cs.primary, uncheckedColor = fg.copy(alpha = 0.7f), checkmarkColor = cs.onPrimary)
        )
        BasicTextField(
            value = item.text,
            onValueChange = { nv ->
                if (nv.contains('\n')) {
                    ed.recordHistory()
                    item.text = nv.replace("\n", "")
                    val n = ECheckItem(newId(), "", false)
                    b.items.add(idx + 1, n)
                    ed.pendingFocus = n.id
                } else if (nv != item.text) {
                    ed.recordHistory("check:${item.id}")
                    item.text = nv
                }
            },
            textStyle = TextStyle(
                color = fg.copy(alpha = textAlpha), fontSize = 16.sp, fontFamily = LocalAppFont.current,
                textDecoration = if (item.checked) TextDecoration.LineThrough else TextDecoration.None
            ),
            cursorBrush = SolidColor(fg),
            visualTransformation = vt,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Default),
            modifier = Modifier.weight(1f).padding(top = 12.dp)
                .focusRequester(fr)
                .onFocusChanged { focused = it.isFocused; if (it.isFocused) ed.focusedId = b.id }
                .onPreviewKeyEvent { e ->
                    if (e.key == Key.Backspace && e.type == KeyEventType.KeyDown && item.text.isEmpty()) { remove(); true } else false
                }
        )
        AnimatedVisibility(focused, enter = fadeIn() + scaleIn(), exit = fadeOut() + scaleOut()) {
            Box(Modifier.size(40.dp).clip(CircleShape).pressable(onClick = { remove() }, scaleTo = 0.8f), contentAlignment = Alignment.Center) {
                Icon(Icons.Outlined.Close, "Удалить пункт", tint = fg.copy(alpha = 0.7f), modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
private fun ImageBlockUi(b: EImageBlock, ed: EditorState) {
    val f = remember(b.path) { File(b.path) }
    Box(
        Modifier.fillMaxWidth().padding(vertical = 4.dp).clip(RoundedCornerShape(18.dp))
            .noRippleClickable { ed.focusedId = b.id }
            .animateContentSize()
    ) {
        if (f.exists()) AsyncImage(
            model = f, contentDescription = null, contentScale = ContentScale.FillWidth,
            modifier = Modifier.fillMaxWidth()
        ) else Box(Modifier.fillMaxWidth().height(80.dp)) {
            Text("Файл недоступен", Modifier.align(Alignment.Center), color = Color.Gray)
        }
    }
}

@Composable
private fun AudioBlockUi(b: EAudioBlock, ed: EditorState, fg: Color) {
    var playing by remember { mutableStateOf(false) }
    var pos by remember { mutableIntStateOf(0) }
    val mp = remember(b.path) { newPlayer(b.path) }
    val total = remember(mp) {
        val d = runCatching { mp?.duration ?: 0 }.getOrDefault(0)
        (if (d > 0) d.toLong() else b.durationMs).coerceAtLeast(1L)
    }
    DisposableEffect(mp) { onDispose { runCatching { mp?.release() } } }
    LaunchedEffect(mp) {
        mp?.setOnCompletionListener { playing = false; pos = 0 }
    }
    LaunchedEffect(playing) {
        while (playing) { pos = runCatching { mp?.currentPosition ?: 0 }.getOrDefault(0); delay(100) }
    }
    // пауза при сворачивании приложения
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, mp) {
        val obs = LifecycleEventObserver { _, e ->
            if (e == Lifecycle.Event.ON_PAUSE && playing) { runCatching { mp?.pause() }; playing = false }
        }
        lifecycleOwner.lifecycle.addObserver(obs)
        onDispose { lifecycleOwner.lifecycle.removeObserver(obs) }
    }
    GlassSurface(Modifier.fillMaxWidth().padding(vertical = 4.dp).noRippleClickable { ed.focusedId = b.id }, RoundedCornerShape(20.dp)) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            GlassIconButton(
                if (playing) Icons.Outlined.Pause else Icons.Outlined.PlayArrow, "Воспроизвести",
                {
                    if (mp != null) {
                        runCatching {
                            if (playing) { mp.pause(); playing = false } else { mp.start(); playing = true }
                        }
                    }
                }, size = 44, active = playing
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                if (mp == null) {
                    Text("Файл записи недоступен", color = fg.copy(alpha = 0.7f), fontSize = 13.sp)
                } else {
                    Slider(
                        value = pos.toFloat().coerceIn(0f, total.toFloat()),
                        onValueChange = { v -> pos = v.toInt(); runCatching { mp.seekTo(v.toInt()) } },
                        valueRange = 0f..total.toFloat(),
                        modifier = Modifier.fillMaxWidth().height(28.dp)
                    )
                    Text("${formatDuration(pos.toLong())} / ${formatDuration(total)}", color = fg.copy(alpha = 0.7f), fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
private fun FileBlockUi(b: EFileBlock, ed: EditorState, fg: Color, onOpen: () -> Unit, onSave: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    val exists = remember(b.path) { File(b.path).exists() }
    GlassSurface(
        Modifier.fillMaxWidth().padding(vertical = 4.dp)
            .pressable(onClick = { ed.focusedId = b.id; if (exists) onOpen() }, scaleTo = 0.98f),
        RoundedCornerShape(20.dp)
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(44.dp).clip(RoundedCornerShape(14.dp)).background(cs.primary.copy(alpha = 0.35f)),
                contentAlignment = Alignment.Center
            ) { Icon(Icons.Outlined.InsertDriveFile, null, tint = cs.onSurface) }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(b.name, color = fg, fontSize = 15.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    if (exists) "${formatSize(b.size)} · зашифрован" else "Файл недоступен",
                    color = fg.copy(alpha = 0.7f), fontSize = 12.sp
                )
            }
            if (exists) Box(
                Modifier.size(40.dp).clip(CircleShape).pressable(onClick = onSave, scaleTo = 0.85f),
                contentAlignment = Alignment.Center
            ) { Icon(Icons.Outlined.Download, "Сохранить копию", tint = fg.copy(alpha = 0.85f), modifier = Modifier.size(22.dp)) }
        }
    }
}
