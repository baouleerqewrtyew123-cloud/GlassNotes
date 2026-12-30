package com.glassnotes.app

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

/** Готовые цвета палитры (ARGB). */
val PalettePresets: List<Int> = listOf(
    0xFF9DB8FF, 0xFF5B6CFF, 0xFF3B4BD8, 0xFF7C4DFF, 0xFFB388FF, 0xFFFF5FA2,
    0xFFFF5A67, 0xFFFF8A4C, 0xFFFFC857, 0xFF39D98A, 0xFF2EE6C5, 0xFF4FC3F7,
    0xFFFFFFFF, 0xFFE8EBF5, 0xFF9AA0B5, 0xFF2A2F3E, 0xFF14171F, 0xFF000000,
).map { it.toInt() }

/** Читаемый цвет текста поверх фона [bg]. */
fun contrastOn(bg: Color): Color = if (bg.luminance() > 0.5f) Color(0xFF14161F) else Color(0xFFEDEFF7)

fun parseHex(text: String): Int? {
    val t = text.trim().removePrefix("#")
    if (t.length != 6 && t.length != 8) return null
    val v = t.toLongOrNull(16) ?: return null
    return if (t.length == 6) (0xFF000000L or v).toInt() else v.toInt()
}

fun toHex(argb: Int): String = "#%06X".format(argb and 0xFFFFFF)

/** Круглый образец цвета. [color] == null — значок «авто / нет». */
@Composable
fun ColorDot(color: Int?, selected: Boolean, onClick: () -> Unit, size: Int = 38, rainbow: Boolean = false) {
    val cs = MaterialTheme.colorScheme
    val fill = when {
        rainbow -> Modifier.background(
            Brush.sweepGradient(
                listOf(Color.Red, Color.Yellow, Color.Green, Color.Cyan, Color.Blue, Color.Magenta, Color.Red)
            )
        )
        color != null -> Modifier.background(Color(color))
        else -> Modifier.background(cs.onSurface.copy(alpha = 0.08f))
    }
    Box(
        Modifier.size(size.dp).clip(CircleShape).then(fill)
            .border(
                if (selected) 3.dp else 1.dp,
                if (selected) cs.primary else cs.onSurface.copy(alpha = 0.25f), CircleShape
            )
            .pressable(onClick = onClick, scaleTo = 0.85f),
        contentAlignment = Alignment.Center
    ) {
        if (color == null && !rainbow) {
            Icon(Icons.Outlined.Close, "Авто", tint = cs.onSurface.copy(alpha = 0.6f), modifier = Modifier.size((size * 0.45f).dp))
        } else if (selected && !rainbow) {
            Icon(
                Icons.Outlined.Check, null,
                tint = contrastOn(Color(color ?: 0)), modifier = Modifier.size((size * 0.5f).dp)
            )
        }
    }
}

/** Строка настройки цвета: образец + подпись. */
@Composable
fun ColorRow(label: String, color: Int, onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    Row(
        Modifier.fillMaxWidth().pressable(onClick = onClick, scaleTo = 0.98f).padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(34.dp).clip(CircleShape).background(Color(color))
                .border(1.dp, cs.onSurface.copy(alpha = 0.3f), CircleShape)
        )
        Spacer(Modifier.width(14.dp))
        Text(label, color = cs.onSurface, fontSize = 15.sp, modifier = Modifier.weight(1f))
        Text(toHex(color), color = cs.onSurfaceVariant, fontSize = 13.sp)
    }
}

/** Ползунок с градиентной дорожкой (для оттенка / насыщенности / яркости). */
@Composable
fun GradientSlider(value: Float, onChange: (Float) -> Unit, brush: Brush, modifier: Modifier = Modifier) {
    var w by remember { mutableStateOf(0) }
    Box(
        modifier.fillMaxWidth().height(30.dp).onSizeChanged { w = it.width }
            .pointerInput(Unit) {
                detectTapGestures { o -> onChange((o.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)) }
            }
            .pointerInput(Unit) {
                detectHorizontalDragGestures { change, _ ->
                    change.consume()
                    onChange((change.position.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f))
                }
            }
    ) {
        Box(
            Modifier.align(Alignment.Center).fillMaxWidth().height(14.dp).clip(CircleShape).background(brush)
                .border(1.dp, Color.White.copy(alpha = 0.3f), CircleShape)
        )
        Box(
            Modifier.align(Alignment.CenterStart)
                .offset { IntOffset((w * value - 13.dp.toPx()).roundToInt(), 0) }
                .size(26.dp).clip(CircleShape).background(Color.White)
                .border(2.dp, Color.Black.copy(alpha = 0.35f), CircleShape)
        )
    }
}

/** Диалог выбора цвета: готовая палитра + свой цвет (оттенок/насыщенность/яркость или HEX). */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ColorPickerDialog(title: String, initial: Int, onPick: (Int) -> Unit, onDismiss: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    val hsv0 = remember { FloatArray(3).also { android.graphics.Color.colorToHSV(initial, it) } }
    var h by remember { mutableFloatStateOf(hsv0[0]) }
    var s by remember { mutableFloatStateOf(hsv0[1]) }
    var v by remember { mutableFloatStateOf(hsv0[2]) }
    var hex by remember { mutableStateOf(toHex(initial)) }

    fun current(): Int = android.graphics.Color.HSVToColor(floatArrayOf(h, s, v))
    fun setFrom(argb: Int) {
        val a = FloatArray(3)
        android.graphics.Color.colorToHSV(argb, a)
        h = a[0]; s = a[1]; v = a[2]
        hex = toHex(argb)
    }

    GlassDialog(onDismiss) {
        Text(title, fontSize = 22.sp, color = cs.onSurface)
        Spacer(Modifier.height(12.dp))
        Column(Modifier.heightIn(max = 460.dp).verticalScroll(rememberScrollState())) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(52.dp).clip(CircleShape).background(Color(current()))
                        .border(1.dp, cs.onSurface.copy(alpha = 0.3f), CircleShape)
                )
                Spacer(Modifier.width(12.dp))
                OutlinedTextField(
                    hex,
                    { t ->
                        hex = t.take(9)
                        parseHex(t)?.let { c ->
                            val a = FloatArray(3)
                            android.graphics.Color.colorToHSV(c, a)
                            h = a[0]; s = a[1]; v = a[2]
                        }
                    },
                    label = { Text("HEX") }, singleLine = true, modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(14.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                PalettePresets.forEach { c -> ColorDot(c, current() == c, { setFrom(c) }, size = 36) }
            }
            Spacer(Modifier.height(16.dp))
            Text("Оттенок", fontSize = 13.sp, color = cs.onSurfaceVariant)
            GradientSlider(
                h / 360f, { h = it * 360f; hex = toHex(current()) },
                Brush.horizontalGradient(
                    (0..6).map { Color(android.graphics.Color.HSVToColor(floatArrayOf(it * 60f, 1f, 1f))) }
                )
            )
            Text("Насыщенность", fontSize = 13.sp, color = cs.onSurfaceVariant)
            GradientSlider(
                s, { s = it; hex = toHex(current()) },
                Brush.horizontalGradient(
                    listOf(
                        Color(android.graphics.Color.HSVToColor(floatArrayOf(h, 0f, v))),
                        Color(android.graphics.Color.HSVToColor(floatArrayOf(h, 1f, v)))
                    )
                )
            )
            Text("Яркость", fontSize = 13.sp, color = cs.onSurfaceVariant)
            GradientSlider(
                v, { v = it; hex = toHex(current()) },
                Brush.horizontalGradient(
                    listOf(Color.Black, Color(android.graphics.Color.HSVToColor(floatArrayOf(h, s, 1f))))
                )
            )
        }
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            TextButton(onDismiss) { Text("Отмена") }
            TextButton({ onPick(current()); onDismiss() }) { Text("Выбрать") }
        }
    }
}
