package com.glassnotes.app

import android.os.SystemClock
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.changedToUp
import androidx.compose.ui.input.pointer.changedToUpIgnoreConsumed
import androidx.compose.ui.input.pointer.pointerInput

/**
 * Состояние перетаскивания карточек в сетке заметок.
 * Все координаты — в системе координат окна (root), поэтому не зависят от прокрутки и перестановок.
 */
class GridReorder {
    /** Текущие прямоугольники карточек (обновляются через onGloballyPositioned). */
    val rects = HashMap<String, Rect>()

    var enabled = true
    var sortable: Set<String> = emptySet()
    var pinnedIds: Set<String> = emptySet()

    var onLongPress: () -> Unit = {}
    var onSwap: (String, String) -> Unit = { _, _ -> }
    /** [moved] == false — карточку «зажали и отпустили» без перетаскивания (покажем меню). */
    var onFinish: (String, Boolean) -> Unit = { _, _ -> }

    var container by mutableStateOf(Rect.Zero)
    var key by mutableStateOf<String?>(null)
    var cur by mutableStateOf(Rect.Zero)
    var delta by mutableStateOf(Offset.Zero)
    var origin = Offset.Zero
    var moved = false
    private var fingerStart = Offset.Zero
    private var lockUntil = 0L

    /** Смещение, которое нужно применить к перетаскиваемой карточке, чтобы она шла за пальцем. */
    fun translation(): Offset = if (key == null) Offset.Zero else origin + delta - cur.topLeft

    fun placed(id: String, r: Rect) {
        rects[id] = r
        if (id == key && cur != r) cur = r
    }

    fun hit(p: Offset): String? =
        rects.entries.firstOrNull { it.key in sortable && it.value.contains(p) }?.key

    fun begin(id: String, finger: Offset) {
        val r = rects[id] ?: return
        origin = r.topLeft
        fingerStart = finger
        moved = false
        lockUntil = 0L
        delta = Offset.Zero
        cur = r
        key = id
    }

    fun end() {
        key = null
        delta = Offset.Zero
    }

    fun centerY(): Float = origin.y + delta.y + cur.height / 2f

    fun move(finger: Offset, slop: Float) {
        delta = finger - fingerStart
        if (delta.getDistance() > slop) moved = true
    }

    fun trySwap() {
        val k = key ?: return
        if (SystemClock.uptimeMillis() < lockUntil) return
        val center = origin + delta + Offset(cur.width / 2f, cur.height / 2f)
        val pinned = k in pinnedIds
        val target = rects.entries.firstOrNull {
            it.key != k && it.key in sortable && (it.key in pinnedIds) == pinned && it.value.contains(center)
        }?.key ?: return
        lockUntil = SystemClock.uptimeMillis() + 180
        onSwap(k, target)
    }
}

/**
 * Жесты контейнера сетки: долгое нажатие на карточку берёт её «в руку», дальше она двигается за пальцем.
 * Работает в проходе Initial, поэтому после долгого нажатия прокрутка и клики карточек не срабатывают.
 */
fun Modifier.reorderGestures(r: GridReorder): Modifier = pointerInput(r) {
    awaitEachGesture {
        val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
        if (!r.enabled) return@awaitEachGesture
        val startPos = r.container.topLeft + down.position
        val hit = r.hit(startPos) ?: return@awaitEachGesture
        val slop = viewConfiguration.touchSlop

        // ждём долгое нажатие; если палец ушёл/поднят раньше — это обычный тап или прокрутка
        val early = withTimeoutOrNull(viewConfiguration.longPressTimeoutMillis) {
            while (true) {
                val ev = awaitPointerEvent(PointerEventPass.Initial)
                val c = ev.changes.firstOrNull { it.id == down.id }
                if (c == null || c.isConsumed || c.changedToUp()) break
                if ((c.position - down.position).getDistance() > slop) break
            }
            true
        }
        if (early != null) return@awaitEachGesture

        r.begin(hit, startPos)
        if (r.key == null) return@awaitEachGesture
        r.onLongPress()
        try {
            while (true) {
                val ev = awaitPointerEvent(PointerEventPass.Initial)
                val c = ev.changes.firstOrNull { it.id == down.id } ?: break
                if (c.changedToUpIgnoreConsumed()) {
                    ev.changes.forEach { it.consume() }
                    break
                }
                r.move(r.container.topLeft + c.position, slop)
                ev.changes.forEach { it.consume() }
                r.trySwap()
            }
        } finally {
            val k = r.key
            val moved = r.moved
            r.end()
            if (k != null) r.onFinish(k, moved)
        }
    }
}
