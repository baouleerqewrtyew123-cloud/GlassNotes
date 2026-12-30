package com.glassnotes.app

import android.os.SystemClock
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.sp

fun sizeSp(level: Int): Float = when (level) {
    1 -> 13f
    2 -> 22f
    3 -> 30f
    else -> 16f
}

fun spanStyleOf(code: Int, withSize: Boolean): SpanStyle {
    val deco = buildList {
        if ((code and St.UNDER) != 0) add(TextDecoration.Underline)
        if ((code and St.STRIKE) != 0) add(TextDecoration.LineThrough)
    }
    val lvl = St.size(code)
    return SpanStyle(
        fontWeight = if ((code and St.BOLD) != 0) FontWeight.Bold else null,
        fontStyle = if ((code and St.ITALIC) != 0) FontStyle.Italic else null,
        textDecoration = if (deco.isEmpty()) null else TextDecoration.combine(deco),
        fontSize = if (withSize && lvl != 0) sizeSp(lvl).sp else androidx.compose.ui.unit.TextUnit.Unspecified,
    )
}

fun buildStyled(text: String, styles: List<Int>, withSize: Boolean = true): AnnotatedString =
    buildAnnotatedString {
        append(text)
        var i = 0
        while (i < text.length) {
            val c = styles.getOrElse(i) { 0 }
            var j = i + 1
            while (j < text.length && styles.getOrElse(j) { 0 } == c) j++
            if (c != 0) addStyle(spanStyleOf(c, withSize), i, j)
            i = j
        }
    }

/** Пересчёт посимвольных стилей после правки текста (по общему префиксу/суффиксу). */
fun adjustStyles(old: String, new: String, styles: List<Int>, typing: Int): List<Int> {
    if (old == new) return styles
    val minLen = minOf(old.length, new.length)
    var p = 0
    while (p < minLen && old[p] == new[p]) p++
    var s = 0
    while (s < minLen - p && old[old.length - 1 - s] == new[new.length - 1 - s]) s++
    val removedEnd = old.length - s
    val insertedEnd = new.length - s
    val out = ArrayList<Int>(new.length)
    for (i in 0 until p) out.add(styles.getOrElse(i) { 0 })
    repeat(insertedEnd - p) { out.add(typing) }
    for (i in removedEnd until old.length) out.add(styles.getOrElse(i) { 0 })
    return out
}

/**
 * Диапазон абзаца (строки), в котором находится выделение/курсор.
 * Размер шрифта в Google Keep применяется к целому абзацу, а не к одному символу.
 */
fun paragraphRange(text: String, sel: TextRange): IntRange {
    val lo = sel.min.coerceIn(0, text.length)
    val hi = sel.max.coerceIn(lo, text.length)
    val start = if (lo == 0) 0 else text.lastIndexOf('\n', lo - 1) + 1
    var end = text.indexOf('\n', hi)
    if (end < 0) end = text.length
    return start until end
}

// ---------------------------------------------------------------- состояние редактора

sealed class EBlock(val id: String)

class ETextBlock(id: String, text: String, initialStyles: List<Int>) : EBlock(id) {
    var value by mutableStateOf(TextFieldValue(text))
    var styles by mutableStateOf(initialStyles)
    var typing by mutableIntStateOf(0)

    private fun normalize() {
        val n = value.text.length
        if (styles.size != n) styles = decodeStyles(encodeStyles(styles), n)
    }

    fun onChange(nv: TextFieldValue) {
        val old = value
        if (nv.text != old.text) {
            normalize()
            // новый текст наследует стиль выделения (или «будущего» стиля под курсором)
            val base = if (!old.selection.collapsed) {
                styles.getOrElse(old.selection.min.coerceIn(0, old.text.length)) { typing }
            } else typing
            styles = adjustStyles(old.text, nv.text, styles, base)
            if (nv.selection.collapsed) {
                val p = nv.selection.start.coerceIn(0, nv.text.length)
                typing = when {
                    p > 0 && styles.isNotEmpty() -> styles.getOrElse(p - 1) { base }
                    styles.isNotEmpty() -> styles.getOrElse(0) { base }
                    else -> base
                }
            }
        } else if (nv.selection != old.selection && nv.selection.collapsed) {
            normalize()
            val p = nv.selection.start.coerceIn(0, old.text.length)
            typing = when {
                p > 0 -> styles.getOrElse(p - 1) { typing }
                styles.isNotEmpty() -> styles.getOrElse(0) { typing }
                else -> typing
            }
        }
        value = nv
    }

    fun toggleFlag(flag: Int) {
        val sel = value.selection
        if (sel.collapsed) {
            typing = typing xor flag
            return
        }
        normalize()
        val lo = sel.min.coerceIn(0, value.text.length)
        val hi = sel.max.coerceIn(lo, value.text.length)
        if (lo == hi) { typing = typing xor flag; return }
        val all = (lo until hi).all { (styles.getOrElse(it) { 0 } and flag) != 0 }
        styles = styles.mapIndexed { i, c ->
            if (i in lo until hi) (if (all) c and flag.inv() else c or flag) else c
        }
    }

    /** Размер применяется к абзацу (строке), как в Google Keep. */
    fun setSize(level: Int) {
        val sel = value.selection
        normalize()
        val r = paragraphRange(value.text, sel)
        if (!r.isEmpty()) {
            styles = styles.mapIndexed { i, c -> if (i in r) St.withSize(c, level) else c }
        }
        if (sel.collapsed) typing = St.withSize(typing, level)
    }

    fun clearFormatting() {
        val sel = value.selection
        normalize()
        if (sel.collapsed) {
            val r = paragraphRange(value.text, sel)
            if (!r.isEmpty()) styles = styles.mapIndexed { i, c -> if (i in r) 0 else c }
            typing = 0
        } else {
            val lo = sel.min.coerceIn(0, value.text.length)
            val hi = sel.max.coerceIn(lo, value.text.length)
            styles = styles.mapIndexed { i, c -> if (i in lo until hi) 0 else c }
        }
    }

    fun flagActive(flag: Int): Boolean {
        val s = value.selection
        if (s.collapsed) return (typing and flag) != 0
        val lo = s.min.coerceIn(0, value.text.length)
        val hi = s.max.coerceIn(lo, value.text.length)
        return (lo until hi).all { (styles.getOrElse(it) { 0 } and flag) != 0 }
    }

    fun sizeActive(level: Int): Boolean {
        val s = value.selection
        val r = paragraphRange(value.text, s)
        if (r.isEmpty()) return St.size(typing) == level
        return r.all { St.size(styles.getOrElse(it) { 0 }) == level }
    }

    fun toModel() = TextBlock(id, value.text, styles.let {
        if (it.size == value.text.length) it else decodeStyles(encodeStyles(it), value.text.length)
    })
}

class ECheckItem(val id: String, text: String, checked: Boolean) {
    var text by mutableStateOf(text)
    var checked by mutableStateOf(checked)
}

class ECheckBlock(id: String, items: List<ECheckItem>) : EBlock(id) {
    val items = mutableStateListOf<ECheckItem>().apply { addAll(items) }
}

class EImageBlock(id: String, val path: String) : EBlock(id)
class EAudioBlock(id: String, val path: String, val durationMs: Long) : EBlock(id)
class EFileBlock(
    id: String, val path: String, val name: String, val size: Long, val mime: String, val key: String,
) : EBlock(id)

/** Снимок состояния редактора для отмены/повтора действий. */
data class EditorSnapshot(
    val title: TextFieldValue,
    val blocks: List<Block>,
    val values: Map<String, TextFieldValue>,
    val typings: Map<String, Int>,
    val bgColor: Int?,
    val bgImage: String?,
    val folderId: String?,
    val pinned: Boolean,
    val reminderAt: Long?,
    val archived: Boolean,
    val focusedId: String?,
)

class EditorState(val base: Note, initial: InitialAction) {
    var title by mutableStateOf(TextFieldValue(base.title))
    val blocks = mutableStateListOf<EBlock>()
    var bgColor by mutableStateOf(base.bgColor)
    var bgImage by mutableStateOf(base.bgImage)
    var folderId by mutableStateOf(base.folderId)
    var pinned by mutableStateOf(base.pinned)
    var reminderAt by mutableStateOf(base.reminderAt)
    var archived by mutableStateOf(base.archived)
    var lockKey by mutableStateOf<javax.crypto.SecretKey?>(null)
    var lockSalt by mutableStateOf(base.salt)
    var focusedId by mutableStateOf<String?>(null)
    var pendingFocus by mutableStateOf<String?>(null)
    var deleted = false
    var deletedForever = false

    // ----- история действий
    val undoStack = mutableStateListOf<EditorSnapshot>()
    val redoStack = mutableStateListOf<EditorSnapshot>()
    private var lastMergeKey: String? = null
    private var lastMergeAt = 0L

    val canUndo: Boolean get() = undoStack.isNotEmpty()
    val canRedo: Boolean get() = redoStack.isNotEmpty()

    init {
        blocks.addAll(base.blocks.map { toE(it) })
        if (initial == InitialAction.CHECKLIST && blocks.none { it is ECheckBlock }) {
            val item = ECheckItem(newId(), "", false)
            blocks.add(ECheckBlock(newId(), listOf(item)))
            pendingFocus = item.id
        }
        if (blocks.isEmpty() || blocks.last() !is ETextBlock) {
            val t = ETextBlock(newId(), "", emptyList())
            blocks.add(t)
            if (initial == InitialAction.TEXT || initial == InitialAction.NONE && base.isBlank()) pendingFocus = pendingFocus ?: t.id
        }
    }

    private fun toE(b: Block): EBlock = when (b) {
        is TextBlock -> ETextBlock(b.id, b.text, b.styles)
        is CheckBlock -> ECheckBlock(b.id, b.items.map { ECheckItem(it.id, it.text, it.checked) })
        is ImageBlock -> EImageBlock(b.id, b.path)
        is AudioBlock -> EAudioBlock(b.id, b.path, b.durationMs)
        is FileBlock -> EFileBlock(b.id, b.path, b.name, b.size, b.mime, b.key)
    }

    private fun toModel(b: EBlock): Block = when (b) {
        is ETextBlock -> b.toModel()
        is ECheckBlock -> CheckBlock(b.id, b.items.map { CheckItem(it.id, it.text, it.checked) })
        is EImageBlock -> ImageBlock(b.id, b.path)
        is EAudioBlock -> AudioBlock(b.id, b.path, b.durationMs)
        is EFileBlock -> FileBlock(b.id, b.path, b.name, b.size, b.mime, b.key)
    }

    fun toNote(): Note = base.copy(
        title = title.text,
        blocks = blocks.map { toModel(it) }.filter {
            // пустые текстовые блоки не храним (кроме случая, когда это единственный блок)
            !(it is TextBlock && it.text.isEmpty())
        },
        bgColor = bgColor, bgImage = bgImage, folderId = folderId, pinned = pinned,
        reminderAt = reminderAt, archived = archived,
        salt = if (lockKey != null) lockSalt else null, enc = null, lockedMedia = emptyList(),
    )

    private fun snapshot(): EditorSnapshot = EditorSnapshot(
        title = title,
        blocks = blocks.map { toModel(it) },
        values = blocks.filterIsInstance<ETextBlock>().associate { it.id to it.value },
        typings = blocks.filterIsInstance<ETextBlock>().associate { it.id to it.typing },
        bgColor = bgColor, bgImage = bgImage, folderId = folderId, pinned = pinned,
        reminderAt = reminderAt, archived = archived, focusedId = focusedId,
    )

    /**
     * Запоминает текущее состояние для отмены. [mergeKey] объединяет быстрый ввод в один шаг:
     * пока ключ совпадает и пауза меньше 1.5 с, промежуточные снимки не плодятся.
     */
    fun recordHistory(mergeKey: String? = null) {
        val now = SystemClock.uptimeMillis()
        if (mergeKey != null && mergeKey == lastMergeKey && now - lastMergeAt < 1500L) {
            lastMergeAt = now
            return
        }
        undoStack.add(snapshot())
        if (undoStack.size > 100) undoStack.removeAt(0)
        redoStack.clear()
        lastMergeKey = mergeKey
        lastMergeAt = now
    }

    fun undo() {
        val s = undoStack.removeLastOrNull() ?: return
        redoStack.add(snapshot())
        if (redoStack.size > 100) redoStack.removeAt(0)
        restore(s)
        lastMergeKey = null
        lastMergeAt = 0L
    }

    fun redo() {
        val s = redoStack.removeLastOrNull() ?: return
        undoStack.add(snapshot())
        if (undoStack.size > 100) undoStack.removeAt(0)
        restore(s)
        lastMergeKey = null
        lastMergeAt = 0L
    }

    private fun restore(s: EditorSnapshot) {
        title = s.title
        blocks.clear()
        blocks.addAll(s.blocks.map { toE(it) })
        blocks.filterIsInstance<ETextBlock>().forEach { b ->
            s.values[b.id]?.let { b.value = it }
            s.typings[b.id]?.let { b.typing = it }
        }
        bgColor = s.bgColor
        bgImage = s.bgImage
        folderId = s.folderId
        pinned = s.pinned
        reminderAt = s.reminderAt
        archived = s.archived
        val fid = s.focusedId?.takeIf { id -> blocks.any { it.id == id } }
        focusedId = fid
        pendingFocus = fid?.takeIf { id -> blocks.any { it.id == id && it is ETextBlock } }
    }

    fun onTitleChange(nv: TextFieldValue) {
        if (nv.text != title.text) recordHistory("title")
        title = nv
    }

    fun onTextChange(b: ETextBlock, nv: TextFieldValue) {
        if (nv.text != b.value.text) recordHistory("text:${b.id}")
        b.onChange(nv)
    }

    fun toggleFlag(b: ETextBlock, flag: Int) {
        recordHistory()
        b.toggleFlag(flag)
    }

    fun setSize(b: ETextBlock, level: Int) {
        recordHistory()
        b.setSize(level)
    }

    fun clearFormatting(b: ETextBlock) {
        recordHistory()
        b.clearFormatting()
    }

    /** Вставка блока в позицию курсора: текущий текстовый блок при необходимости делится надвое. */
    fun insertBlock(b: EBlock) {
        recordHistory()
        val fi = blocks.indexOfFirst { it.id == focusedId }
        var at = blocks.size
        if (fi >= 0) {
            at = fi + 1
            val f = blocks[fi]
            if (f is ETextBlock) {
                val text = f.value.text
                val pos = f.value.selection.max.coerceIn(0, text.length)
                if (pos < text.length) {
                    val st = if (f.styles.size == text.length) f.styles else decodeStyles(encodeStyles(f.styles), text.length)
                    val tail = ETextBlock(newId(), text.substring(pos), st.drop(pos))
                    f.value = TextFieldValue(text.substring(0, pos), TextRange(pos))
                    f.styles = st.take(pos)
                    blocks.add(at, tail)
                } else if (text.isEmpty() && b !is ETextBlock) {
                    blocks.removeAt(fi)
                    at = fi
                }
            }
        }
        blocks.add(at.coerceAtMost(blocks.size), b)
        if (blocks.last() !is ETextBlock) blocks.add(ETextBlock(newId(), "", emptyList()))
        focusedId = b.id
        pendingFocus = when (b) {
            is ETextBlock -> b.id
            is ECheckBlock -> b.items.firstOrNull()?.id
            else -> null
        }
    }

    fun removeBlock(b: EBlock, record: Boolean = true) {
        if (record) recordHistory()
        blocks.remove(b)
        if (blocks.isEmpty() || blocks.last() !is ETextBlock) blocks.add(ETextBlock(newId(), "", emptyList()))
        if (focusedId == b.id) focusedId = null
    }

    fun move(b: EBlock, delta: Int) {
        val i = blocks.indexOf(b)
        val j = i + delta
        if (i < 0 || j < 0 || j >= blocks.size) return
        recordHistory()
        blocks.add(j, blocks.removeAt(i))
    }
}
