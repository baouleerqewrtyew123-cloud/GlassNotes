package com.glassnotes.app

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Какой именно цвет сейчас выбираем. */
private enum class Slot(val title: String) {
    PRIMARY("Акцент"), BG("Фон"), BG2("Второй цвет фона"), SURFACE("Панели и карточки"),
    TEXT("Текст"), B1("Свет 1"), B2("Свет 2"), B3("Свет 3")
}

/** Редактор пользовательской темы. Изменения применяются кнопкой «Сохранить». */
@Composable
fun ThemeEditorScreen(vm: MainVm, themeId: String, onBack: () -> Unit) {
    val st by vm.settings.state.collectAsState()
    val cs = MaterialTheme.colorScheme
    val original = st.themes.firstOrNull { it.id == themeId }
    if (original == null) {
        LaunchedEffect(Unit) { onBack() }
        return
    }
    var spec by remember(themeId) { mutableStateOf(original) }
    var slot by remember { mutableStateOf<Slot?>(null) }
    var confirmExit by remember { mutableStateOf(false) }
    val dirty = spec != original

    fun save() {
        vm.settings.saveTheme(spec)
        vm.settings.update { it.copy(themeId = spec.id) }
        onBack()
    }
    BackHandler { if (dirty) confirmExit = true else onBack() }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().statusBarsPadding()) {
            Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                GlassIconButton(Icons.Outlined.ArrowBack, "Назад", { if (dirty) confirmExit = true else onBack() })
                Spacer(Modifier.width(14.dp))
                Text("Своя тема", fontSize = 24.sp, fontWeight = FontWeight.SemiBold, color = cs.onSurface, modifier = Modifier.weight(1f))
                TextButton({ save() }) { Text("Сохранить") }
            }
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()).navigationBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // предпросмотр в выбранной теме
                ThemePreview(spec, Modifier.fillMaxWidth().height(250.dp))

                SettingsCard("Название") {
                    OutlinedTextField(
                        spec.name, { v -> spec = spec.copy(name = v.take(30)) },
                        singleLine = true, modifier = Modifier.fillMaxWidth(), label = { Text("Название темы") }
                    )
                }

                SettingsCard("Основа") {
                    SwitchRow("Тёмная тема", "Влияет на цвета заметок и системные панели", spec.dark) { spec = spec.copy(dark = it) }
                    Spacer(Modifier.height(8.dp))
                    SwitchRow("Эффект стекла", "Полупрозрачные панели, блики и живой фон", spec.glass) { spec = spec.copy(glass = it) }
                }

                SettingsCard("Цвета") {
                    ColorRow(Slot.PRIMARY.title, spec.primary) { slot = Slot.PRIMARY }
                    ColorRow(Slot.BG.title, spec.background) { slot = Slot.BG }
                    SwitchRow("Градиент фона", null, spec.background2 != null) {
                        spec = spec.copy(background2 = if (it) (spec.background2 ?: spec.surface) else null)
                    }
                    spec.background2?.let { ColorRow(Slot.BG2.title, it) { slot = Slot.BG2 } }
                    ColorRow(Slot.SURFACE.title, spec.surface) { slot = Slot.SURFACE }
                    ColorRow(Slot.TEXT.title, spec.onSurface) { slot = Slot.TEXT }
                    if (spec.glass) {
                        Spacer(Modifier.height(6.dp))
                        Text("Цветные «капли» живого фона", fontSize = 13.sp, color = cs.onSurfaceVariant)
                        ColorRow(Slot.B1.title, spec.blob1) { slot = Slot.B1 }
                        ColorRow(Slot.B2.title, spec.blob2) { slot = Slot.B2 }
                        ColorRow(Slot.B3.title, spec.blob3) { slot = Slot.B3 }
                    }
                }

                SettingsCard("Форма") {
                    Text("Скругление карточек: ${spec.corner} dp", fontSize = 14.sp, color = cs.onSurface)
                    Slider(spec.corner.toFloat(), { spec = spec.copy(corner = it.toInt()) }, valueRange = 4f..36f)
                    if (spec.glass) {
                        Text("Густота стекла: ${(spec.glassStrength * 100).toInt()}%", fontSize = 14.sp, color = cs.onSurface)
                        Slider(spec.glassStrength, { spec = spec.copy(glassStrength = it) }, valueRange = 0.4f..1.6f)
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton({ save() }) { Text("Сохранить и применить") }
                    TextButton({ vm.settings.deleteTheme(spec.id); onBack() }) { Text("Удалить тему") }
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }

    slot?.let { s ->
        val initial = when (s) {
            Slot.PRIMARY -> spec.primary
            Slot.BG -> spec.background
            Slot.BG2 -> spec.background2 ?: spec.background
            Slot.SURFACE -> spec.surface
            Slot.TEXT -> spec.onSurface
            Slot.B1 -> spec.blob1
            Slot.B2 -> spec.blob2
            Slot.B3 -> spec.blob3
        }
        ColorPickerDialog(s.title, initial, onPick = { c ->
            spec = when (s) {
                Slot.PRIMARY -> spec.copy(primary = c)
                Slot.BG -> spec.copy(background = c)
                Slot.BG2 -> spec.copy(background2 = c)
                Slot.SURFACE -> spec.copy(surface = c)
                Slot.TEXT -> spec.copy(onSurface = c)
                Slot.B1 -> spec.copy(blob1 = c)
                Slot.B2 -> spec.copy(blob2 = c)
                Slot.B3 -> spec.copy(blob3 = c)
            }
        }, onDismiss = { slot = null })
    }
    if (confirmExit) ConfirmDialog(
        "Выйти без сохранения?", "Изменения темы будут потеряны.", "Выйти", { onBack() }, { confirmExit = false }
    )
}

@Composable
private fun SwitchRow(title: String, subtitle: String?, value: Boolean, onChange: (Boolean) -> Unit) {
    val cs = MaterialTheme.colorScheme
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, fontSize = 15.sp, color = cs.onSurface)
            if (subtitle != null) Text(subtitle, fontSize = 12.sp, color = cs.onSurfaceVariant)
        }
        Switch(value, onChange)
    }
}

/** Мини-экран приложения в оформлении редактируемой темы. */
@Composable
fun ThemePreview(spec: ThemeSpec, modifier: Modifier = Modifier) {
    GlassNotesTheme(spec, LocalAppFont.current) {
        val cs = MaterialTheme.colorScheme
        Box(modifier.clip(RoundedCornerShape(26.dp))) {
            AppBackground(null, 0f, 0f, spec.dark, spec.glass)
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                GlassSurface(Modifier.fillMaxWidth().height(44.dp), CircleShape) {
                    Text("Поиск по заметкам", color = cs.onSurface.copy(alpha = 0.55f), fontSize = 14.sp, modifier = Modifier.align(Alignment.CenterStart).padding(start = 18.dp))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    SampleCard("Покупки", "Молоко, хлеб, кофе", null, Modifier.weight(1f))
                    SampleCard("Идея", "Сделать тёмную тему для заметок", 2, Modifier.weight(1f))
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    GlassSurface(Modifier.weight(1f).height(40.dp), RoundedCornerShape(spec.corner.dp)) {
                        Text("Заметка", color = cs.onSurface, fontSize = 14.sp, modifier = Modifier.align(Alignment.CenterStart).padding(start = 14.dp))
                    }
                    Spacer(Modifier.width(10.dp))
                    GlassSurface(Modifier.height(40.dp).width(40.dp), CircleShape, tint = cs.primary, strong = true) {}
                }
            }
        }
    }
}

@Composable
private fun SampleCard(title: String, body: String, colorIdx: Int?, modifier: Modifier) {
    val cs = MaterialTheme.colorScheme
    val spec = LocalThemeSpec.current
    GlassSurface(modifier, RoundedCornerShape(spec.corner.dp), tint = noteColorOf(colorIdx, spec.dark) ?: Color.Unspecified) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, color = cs.onSurface, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            Text(body, color = cs.onSurface.copy(alpha = 0.9f), fontSize = 13.sp)
        }
    }
}
