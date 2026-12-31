package com.glassnotes.app

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val ImageOnly = ActivityResultContracts.PickVisualMedia.ImageOnly

// ---------------------------------------------------------------- Оформление / темы

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThemeSection(vm: MainVm, st: Settings, onEditTheme: (String) -> Unit) {
    val cs = MaterialTheme.colorScheme
    val sysDark = isSystemInDarkTheme()
    val current = resolveTheme(st, sysDark)
    val all = listOf(GlassDarkTheme, ClassicDarkTheme) + PresetThemes + st.themes
    val custom = st.themes.any { it.id == st.themeId }

    fun preview(t: ThemeSpec): ThemeSpec = if (t.adaptive) resolveTheme(Settings(themeId = t.id, theme = st.theme), sysDark) else t

    fun duplicate(base: ThemeSpec, name: String) {
        val t = base.copy(id = "t_" + newId().take(8), name = name, adaptive = false)
        vm.settings.saveTheme(t)
        vm.settings.update { it.copy(themeId = t.id) }
        onEditTheme(t.id)
    }

    SettingsCard("Оформление") {
        if (UiStyle.fromKey(st.uiStyle) != UiStyle.OLD) {
            Text(
                "Темы и режим ниже применяются к старому интерфейсу. Для Frosted Glass и Liquid Glass палитра выбирается в разделе «Интерфейс».",
                fontSize = 12.sp, color = cs.onSurfaceVariant,
            )
            Spacer(Modifier.height(10.dp))
        }
        Text("Тема", fontSize = 14.sp, color = cs.onSurfaceVariant)
        Spacer(Modifier.height(8.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(all, key = { it.id }) { t ->
                ThemeTile(preview(t), t.name, st.themeId == t.id) { vm.settings.update { it.copy(themeId = t.id) } }
            }
            item {
                Column(
                    Modifier.width(84.dp).pressable(onClick = { duplicate(current, "Моя тема") }, scaleTo = 0.93f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        Modifier.size(84.dp, 108.dp).clip(RoundedCornerShape(18.dp))
                            .border(1.dp, cs.onSurface.copy(alpha = 0.3f), RoundedCornerShape(18.dp)),
                        contentAlignment = Alignment.Center
                    ) { Icon(Icons.Outlined.Add, "Создать тему", tint = cs.onSurface, modifier = Modifier.size(32.dp)) }
                    Spacer(Modifier.height(6.dp))
                    Text("Своя тема", fontSize = 12.sp, color = cs.onSurface, maxLines = 1)
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            if (custom) TextButton({ onEditTheme(st.themeId) }) { Text("Изменить") }
            TextButton({ duplicate(current, current.name + " (копия)") }) { Text("Копировать и изменить") }
            if (custom) TextButton({ vm.settings.deleteTheme(st.themeId) }) { Text("Удалить") }
        }

        Spacer(Modifier.height(10.dp))
        Text("Режим (для Liquid Glass и Классики)", fontSize = 14.sp, color = cs.onSurfaceVariant)
        Spacer(Modifier.height(6.dp))
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
            listOf("Системная", "Светлая", "Тёмная").forEachIndexed { i, l ->
                SegmentedButton(
                    selected = st.theme == i,
                    onClick = { vm.settings.update { it.copy(theme = i) } },
                    shape = SegmentedButtonDefaults.itemShape(i, 3)
                ) { Text(l, maxLines = 1, fontSize = 13.sp) }
            }
        }
        Text(
            "«Классика» — та же палитра без стеклянных эффектов. Любую тему можно скопировать и настроить: цвета, фон, скругления.",
            fontSize = 12.sp, color = cs.onSurfaceVariant, modifier = Modifier.padding(top = 6.dp)
        )
    }
}

@Composable
private fun ThemeTile(spec: ThemeSpec, name: String, selected: Boolean, onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(18.dp)
    val bg2 = spec.background2 ?: spec.background
    Column(Modifier.width(84.dp).pressable(onClick = onClick, scaleTo = 0.93f), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier.size(84.dp, 108.dp).clip(shape)
                .background(Brush.verticalGradient(listOf(Color(spec.background), Color(bg2))))
                .drawBehind {
                    if (spec.glass) {
                        drawCircle(
                            Brush.radialGradient(listOf(Color(spec.blob1).copy(alpha = 0.6f), Color.Transparent), Offset(size.width * 0.2f, size.height * 0.15f), size.width * 0.7f),
                            radius = size.width * 0.7f, center = Offset(size.width * 0.2f, size.height * 0.15f)
                        )
                        drawCircle(
                            Brush.radialGradient(listOf(Color(spec.blob2).copy(alpha = 0.5f), Color.Transparent), Offset(size.width * 0.9f, size.height * 0.8f), size.width * 0.7f),
                            radius = size.width * 0.7f, center = Offset(size.width * 0.9f, size.height * 0.8f)
                        )
                    }
                }
                .border(if (selected) 3.dp else 1.dp, if (selected) cs.primary else cs.onSurface.copy(alpha = 0.25f), shape)
        ) {
            Column(Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                val card = Color(spec.surface).copy(alpha = if (spec.glass) 0.45f else 1f)
                val r = RoundedCornerShape((spec.corner / 3).coerceIn(3, 10).dp)
                Box(Modifier.fillMaxWidth().height(14.dp).clip(CircleShape).background(card))
                Box(Modifier.fillMaxWidth().height(26.dp).clip(r).background(card))
                Box(Modifier.fillMaxWidth(0.7f).height(18.dp).clip(r).background(card))
                Box(Modifier.size(14.dp).clip(CircleShape).background(Color(spec.primary)))
            }
            if (selected) {
                Icon(
                    Icons.Outlined.Check, null, tint = Color(spec.onSurface),
                    modifier = Modifier.align(Alignment.TopEnd).padding(6.dp).size(16.dp)
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(name, fontSize = 12.sp, color = cs.onSurface, maxLines = 1)
    }
}

// ---------------------------------------------------------------- Заметки

@Composable
fun NotesSection(vm: MainVm, st: Settings) {
    val cs = MaterialTheme.colorScheme
    SettingsCard("Заметки") {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Ручной порядок", fontSize = 16.sp, color = cs.onSurface)
                Text(
                    "Заметки стоят на своих местах. Зажмите карточку и перетащите, куда удобно. Отпустили не двигая — меню.",
                    fontSize = 13.sp, color = cs.onSurfaceVariant
                )
            }
            Switch(st.sortManual, { v -> vm.settings.update { it.copy(sortManual = v) } })
        }
        Spacer(Modifier.height(14.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Заголовки защищённых заметок", fontSize = 16.sp, color = cs.onSurface)
                Text(
                    "Заголовок виден в списке без пароля, содержимое остаётся зашифрованным. " +
                        "Применяется при следующем сохранении заметки.",
                    fontSize = 13.sp, color = cs.onSurfaceVariant
                )
            }
            Switch(st.showLockedTitles, { v -> vm.settings.update { it.copy(showLockedTitles = v) } })
        }
    }
}

// ---------------------------------------------------------------- Шторка

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DrawerSection(vm: MainVm, st: Settings) {
    val cs = MaterialTheme.colorScheme
    val scope = rememberCoroutineScope()
    var picker by remember { mutableStateOf(false) }

    val pickImg = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) scope.launch {
            val p = withContext(Dispatchers.IO) { vm.repo.copyToMedia(uri) }
            if (p != null) {
                val old = vm.settings.state.value.drawerImage
                vm.settings.update { it.copy(drawerImage = p) }
                old?.let { runCatching { File(it).delete() } }
            }
        }
    }

    SettingsCard("Шторка (боковое меню)") {
        // живой предпросмотр
        Box(Modifier.fillMaxWidth().height(200.dp).clip(RoundedCornerShape(20.dp))) {
            AppBackground(st.bgPath, st.blur, st.dim, LocalDark.current, LocalGlass.current)
            DrawerBackdrop(
                st, Modifier.fillMaxHeight().fillMaxWidth(0.6f),
                RoundedCornerShape(topEnd = (st.drawerCorner * 0.6f).dp, bottomEnd = (st.drawerCorner * 0.6f).dp)
            ) { fg ->
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Avatar(st.avatarPath, st.profileName, 30.dp)
                        Spacer(Modifier.width(8.dp))
                        Text(st.profileName.ifBlank { "Glass Notes" }, color = fg, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, maxLines = 1)
                    }
                    Box(Modifier.fillMaxWidth().height(26.dp).clip(CircleShape).background(cs.primary.copy(alpha = 0.35f)), contentAlignment = Alignment.CenterStart) {
                        Text("Заметки", color = fg, fontSize = 13.sp, modifier = Modifier.padding(start = 12.dp))
                    }
                    Text("Напоминания", color = fg, fontSize = 13.sp, modifier = Modifier.padding(start = 12.dp))
                    Text("Папки", color = fg.copy(alpha = 0.7f), fontSize = 12.sp, modifier = Modifier.padding(start = 12.dp))
                }
            }
        }

        Spacer(Modifier.height(14.dp))
        Text("Цвет", fontSize = 14.sp, color = cs.onSurfaceVariant)
        Spacer(Modifier.height(8.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            ColorDot(null, st.drawerColor == null, { vm.settings.update { it.copy(drawerColor = null) } })
            PalettePresets.forEach { c ->
                ColorDot(c, st.drawerColor == c, { vm.settings.update { it.copy(drawerColor = c) } })
            }
            ColorDot(null, st.drawerColor != null && st.drawerColor !in PalettePresets, { picker = true }, rainbow = true)
        }

        Spacer(Modifier.height(12.dp))
        Text("Картинка", fontSize = 14.sp, color = cs.onSurfaceVariant)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextButton({ pickImg.launch(PickVisualMediaRequest(ImageOnly)) }) {
                Text(if (st.drawerImage == null) "Выбрать картинку" else "Заменить")
            }
            if (st.drawerImage != null) TextButton({
                val old = st.drawerImage
                vm.settings.update { it.copy(drawerImage = null) }
                old?.let { runCatching { File(it).delete() } }
            }) { Text("Убрать") }
        }
        if (st.drawerImage != null) {
            Text("Размытие: ${st.drawerBlur.toInt()}", fontSize = 14.sp, color = cs.onSurface)
            Slider(st.drawerBlur, { v -> vm.settings.update { it.copy(drawerBlur = v) } }, valueRange = 0f..40f)
            Text("Затемнение: ${(st.drawerDim * 100).toInt()}%", fontSize = 14.sp, color = cs.onSurface)
            Slider(st.drawerDim, { v -> vm.settings.update { it.copy(drawerDim = v) } }, valueRange = 0f..0.9f)
        }
        Text("Непрозрачность: ${(st.drawerOpacity * 100).toInt()}%", fontSize = 14.sp, color = cs.onSurface)
        Slider(st.drawerOpacity, { v -> vm.settings.update { it.copy(drawerOpacity = v) } }, valueRange = 0.3f..1f)
        Text("Ширина: ${st.drawerWidth} dp", fontSize = 14.sp, color = cs.onSurface)
        Slider(st.drawerWidth.toFloat(), { v -> vm.settings.update { it.copy(drawerWidth = v.toInt()) } }, valueRange = 240f..360f)
        Text("Скругление: ${st.drawerCorner} dp", fontSize = 14.sp, color = cs.onSurface)
        Slider(st.drawerCorner.toFloat(), { v -> vm.settings.update { it.copy(drawerCorner = v.toInt()) } }, valueRange = 0f..48f)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Стеклянный блик и кромка", fontSize = 15.sp, color = cs.onSurface, modifier = Modifier.weight(1f))
            Switch(st.drawerGlass, { v -> vm.settings.update { it.copy(drawerGlass = v) } })
        }
        TextButton({
            val old = st.drawerImage
            vm.settings.update {
                it.copy(
                    drawerColor = null, drawerImage = null, drawerOpacity = 0.94f, drawerBlur = 12f,
                    drawerDim = 0.35f, drawerWidth = 320, drawerCorner = 32, drawerGlass = true
                )
            }
            old?.let { runCatching { File(it).delete() } }
        }) { Text("Сбросить шторку") }
    }

    if (picker) ColorPickerDialog(
        "Цвет шторки", st.drawerColor ?: cs.surface.toArgb(),
        onPick = { c -> vm.settings.update { it.copy(drawerColor = c) } },
        onDismiss = { picker = false }
    )
}

// ---------------------------------------------------------------- Шрифты

@Composable
fun FontSection(vm: MainVm, st: Settings) {
    val cs = MaterialTheme.colorScheme
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var busy by remember { mutableStateOf(false) }

    val pick = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            busy = true
            scope.launch {
                val e = withContext(Dispatchers.IO) { Fonts.import(ctx, vm.repo, uri) }
                busy = false
                if (e == null) Toast.makeText(ctx, "Не удалось прочитать шрифт (нужен .ttf или .otf)", Toast.LENGTH_LONG).show()
                else vm.settings.update { it.copy(fonts = it.fonts + e, fontPath = e.path) }
            }
        }
    }

    SettingsCard("Шрифт") {
        FontRow("Системный", null, st.fontPath == null) { vm.settings.update { it.copy(fontPath = null) } }
        st.fonts.forEach { f ->
            FontRow(f.name, f.path, st.fontPath == f.path, onDelete = {
                runCatching { File(f.path).delete() }
                vm.settings.update { s ->
                    s.copy(fonts = s.fonts.filter { it.path != f.path }, fontPath = if (s.fontPath == f.path) null else s.fontPath)
                }
            }) { vm.settings.update { it.copy(fontPath = f.path) } }
        }
        Spacer(Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedButton({ pick.launch(arrayOf("*/*")) }, enabled = !busy) { Text("Добавить шрифт (.ttf / .otf)") }
            if (busy) {
                Spacer(Modifier.width(12.dp))
                CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp)
            }
        }
        Text(
            "Шрифт применяется ко всему приложению и сохраняется в резервной копии.",
            fontSize = 12.sp, color = cs.onSurfaceVariant, modifier = Modifier.padding(top = 6.dp)
        )
    }
}

@Composable
private fun FontRow(name: String, path: String?, selected: Boolean, onDelete: (() -> Unit)? = null, onSelect: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    val family = remember(path) { Fonts.family(path) }
    Row(Modifier.fillMaxWidth().pressable(onClick = onSelect, scaleTo = 0.98f), verticalAlignment = Alignment.CenterVertically) {
        RadioButton(selected, onSelect)
        Column(Modifier.weight(1f)) {
            Text(name, color = cs.onSurface, fontSize = 15.sp, fontFamily = family)
            Text("Съешь ещё этих мягких французских булок 123", color = cs.onSurfaceVariant, fontSize = 12.sp, fontFamily = family, maxLines = 1)
        }
        if (onDelete != null) IconButton(onDelete) { Icon(Icons.Outlined.Delete, "Удалить шрифт", tint = cs.onSurfaceVariant) }
    }
}

// ---------------------------------------------------------------- Резервная копия

@Composable
fun BackupSection(vm: MainVm) {
    val cs = MaterialTheme.colorScheme
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var busy by remember { mutableStateOf(false) }
    var pendingImport by remember { mutableStateOf<android.net.Uri?>(null) }

    fun toast(m: String) = Toast.makeText(ctx, m, Toast.LENGTH_LONG).show()

    val export = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/zip")) { uri ->
        if (uri != null) {
            busy = true
            scope.launch {
                val msg = try {
                    withContext(Dispatchers.IO) {
                        ctx.contentResolver.openOutputStream(uri, "w")!!.use { Backup.write(ctx, vm.repo, vm.settings, it) }
                    }
                    "Копия сохранена"
                } catch (e: Exception) {
                    "Не удалось сохранить: ${e.message ?: e.javaClass.simpleName}"
                }
                busy = false
                toast(msg)
            }
        }
    }
    val import = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) pendingImport = uri
    }

    SettingsCard("Резервная копия") {
        Text(
            "Сохраняет заметки, папки, фоны, вложения, темы, шторку и шрифты в один zip-файл. " +
                "После переустановки приложения импортируйте его — всё вернётся. " +
                "Защищённые заметки остаются зашифрованными, остальное в файле не шифруется — храните его надёжно.",
            fontSize = 13.sp, color = cs.onSurfaceVariant
        )
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedButton({
                val name = "GlassNotes_" + SimpleDateFormat("yyyy-MM-dd_HH-mm", Locale.US).format(Date()) + ".zip"
                export.launch(name)
            }, enabled = !busy) { Text("Экспорт") }
            OutlinedButton({ import.launch(arrayOf("*/*")) }, enabled = !busy) { Text("Импорт") }
            if (busy) CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp)
        }
    }

    pendingImport?.let { uri ->
        fun run(replace: Boolean) {
            pendingImport = null
            busy = true
            scope.launch {
                val msg = try {
                    val r = withContext(Dispatchers.IO) {
                        ctx.contentResolver.openInputStream(uri)!!.use { Backup.read(ctx, vm.repo, vm.settings, it, replace) }
                    }
                    "Импортировано заметок: ${r.notes}"
                } catch (e: Exception) {
                    "Не удалось импортировать: ${e.message ?: e.javaClass.simpleName}"
                }
                busy = false
                toast(msg)
            }
        }
        GlassDialog({ pendingImport = null }) {
            Text("Импорт копии", fontSize = 22.sp, fontWeight = FontWeight.SemiBold, color = cs.onSurface)
            Spacer(Modifier.height(12.dp))
            Text(
                "Заменить — удалить текущие данные и взять всё из файла (вместе с настройками).\n" +
                    "Объединить — добавить заметки из файла к текущим; при совпадении побеждает более свежая версия.",
                color = cs.onSurfaceVariant
            )
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton({ pendingImport = null }) { Text("Отмена") }
                TextButton({ run(false) }) { Text("Объединить") }
                TextButton({ run(true) }) { Text("Заменить") }
            }
        }
    }
}

// ---------------------------------------------------------------- FTP

@Composable
fun FtpSection(vm: MainVm, st: Settings) {
    val cs = MaterialTheme.colorScheme
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var busy by remember { mutableStateOf(false) }
    var msg by remember { mutableStateOf<String?>(null) }
    var confirmPull by remember { mutableStateOf(false) }
    var portTxt by remember(st.ftpPort) { mutableStateOf(st.ftpPort.toString()) }

    fun run(block: () -> String) {
        if (busy) return
        busy = true
        msg = null
        scope.launch {
            msg = try {
                withContext(Dispatchers.IO) { block() }
            } catch (e: Exception) {
                "Ошибка: ${e.message ?: e.javaClass.simpleName}"
            }
            busy = false
        }
    }

    SettingsCard("Синхронизация по FTP") {
        OutlinedTextField(
            st.ftpHost, { v -> vm.settings.update { it.copy(ftpHost = v.trim()) } },
            label = { Text("Сервер (адрес)") }, singleLine = true, modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri)
        )
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                portTxt,
                { v ->
                    val d = v.filter { it.isDigit() }.take(5)
                    portTxt = d
                    d.toIntOrNull()?.let { n -> if (n in 1..65535) vm.settings.update { it.copy(ftpPort = n) } }
                },
                label = { Text("Порт") }, singleLine = true, modifier = Modifier.width(110.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
            OutlinedTextField(
                st.ftpDir, { v -> vm.settings.update { it.copy(ftpDir = v) } },
                label = { Text("Папка на сервере") }, singleLine = true, modifier = Modifier.weight(1f)
            )
        }
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            st.ftpUser, { v -> vm.settings.update { it.copy(ftpUser = v) } },
            label = { Text("Логин") }, singleLine = true, modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            st.ftpPass, { v -> vm.settings.update { it.copy(ftpPass = v) } },
            label = { Text("Пароль") }, singleLine = true, modifier = Modifier.fillMaxWidth(),
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
        )
        Spacer(Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Шифрование FTPS (TLS)", fontSize = 15.sp, color = cs.onSurface)
                Text("Нужен сервер с поддержкой явного FTPS и действительным сертификатом", fontSize = 12.sp, color = cs.onSurfaceVariant)
            }
            Switch(st.ftpTls, { v ->
                vm.settings.update { it.copy(ftpTls = v, ftpPort = if (v && it.ftpPort == 21) 21 else it.ftpPort) }
            })
        }
        if (!st.ftpTls) {
            Text(
                "Без TLS логин, пароль и копия передаются открыто. Для защиты используйте FTPS.",
                fontSize = 12.sp, color = cs.onSurfaceVariant, modifier = Modifier.padding(top = 4.dp)
            )
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton({ run { FtpSync.test(vm.settings.state.value) } }, enabled = !busy) { Text("Проверить") }
            OutlinedButton({ run { FtpSync.sync(ctx, vm.repo, vm.settings) } }, enabled = !busy) { Text("Синхронизировать") }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextButton({ run { FtpSync.push(ctx, vm.repo, vm.settings) } }, enabled = !busy) { Text("Отправить на сервер") }
            TextButton({ confirmPull = true }, enabled = !busy) { Text("Загрузить с сервера") }
        }
        if (busy) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
                CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                Spacer(Modifier.width(10.dp))
                Text("Идёт обмен с сервером…", fontSize = 13.sp, color = cs.onSurfaceVariant)
            }
        }
        msg?.let { Text(it, fontSize = 13.sp, color = cs.onSurface, modifier = Modifier.padding(top = 6.dp)) }
        Text(
            "«Синхронизировать» объединяет данные: новее побеждает. Удалённые на одном устройстве заметки при слиянии могут вернуться. " +
                "На сервере хранится один файл ${FtpSync.REMOTE_NAME}. Пароль хранится только на этом устройстве и в копии не сохраняется.",
            fontSize = 12.sp, color = cs.onSurfaceVariant, modifier = Modifier.padding(top = 6.dp)
        )
    }

    if (confirmPull) ConfirmDialog(
        "Загрузить с сервера?", "Текущие заметки и настройки будут заменены данными с сервера.", "Заменить",
        { run { FtpSync.pull(ctx, vm.repo, vm.settings, replace = true) } }, { confirmPull = false }
    )
}
