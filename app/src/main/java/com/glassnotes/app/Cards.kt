package com.glassnotes.app

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.AttachFile
import androidx.compose.material.icons.outlined.CheckBox
import androidx.compose.material.icons.outlined.CheckBoxOutlineBlank
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.DeleteForever
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material.icons.outlined.Unarchive
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val timeFmt = SimpleDateFormat("d MMM, HH:mm", Locale("ru"))
fun formatTime(ms: Long): String = timeFmt.format(Date(ms))

@Composable
fun MiniChip(icon: ImageVector?, text: String, fg: Color) {
    Row(
        Modifier.clip(RoundedCornerShape(10.dp)).background(fg.copy(alpha = 0.14f))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(icon, null, tint = fg.copy(alpha = 0.85f), modifier = Modifier.size(13.dp))
            Spacer(Modifier.width(4.dp))
        }
        Text(text, color = fg.copy(alpha = 0.85f), fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NoteCard(
    note: Note,
    folderName: String?,
    onClick: () -> Unit,
    onTogglePin: () -> Unit,
    onDelete: () -> Unit,
    onArchive: () -> Unit = {},
    onRestore: () -> Unit = {},
    onDeleteForever: () -> Unit = {},
    modifier: Modifier = Modifier,
    menuOpen: Boolean = false,
    onMenuDismiss: () -> Unit = {},
    onLongClick: (() -> Unit)? = null,
) {
    val dark = LocalDark.current
    val theme = LocalThemeSpec.current
    val haptic = LocalHapticFeedback.current
    val appear = remember { Animatable(0f) }
    LaunchedEffect(Unit) { appear.animateTo(1f, tween(400, easing = FastOutSlowInEasing)) }

    val hasImg = note.bgImage != null && File(note.bgImage).exists()
    val fg = if (hasImg) Color.White else MaterialTheme.colorScheme.onSurface
    val tint = noteColorOf(note.bgColor, dark) ?: Color.Unspecified
    val locked = note.locked

    Box(modifier.graphicsLayer {
        val s = 0.9f + 0.1f * appear.value
        scaleX = s; scaleY = s; alpha = appear.value
    }) {
        GlassSurface(
            Modifier.fillMaxWidth().pressable(
                onClick = onClick,
                onLongClick = onLongClick?.let { cb -> { haptic.performHapticFeedback(HapticFeedbackType.LongPress); cb() } }
            ),
            RoundedCornerShape(theme.corner.dp), tint
        ) {
            if (hasImg) {
                AsyncImage(
                    model = File(note.bgImage!!), contentDescription = null,
                    contentScale = ContentScale.Crop, modifier = Modifier.matchParentSize()
                )
                Box(Modifier.matchParentSize().background(Color.Black.copy(alpha = 0.45f)))
            }
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                if (note.title.isNotBlank()) {
                    Text(
                        note.title, color = fg, fontSize = 17.sp, fontWeight = FontWeight.SemiBold,
                        maxLines = 2, overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(end = if (note.pinned) 22.dp else 0.dp)
                    )
                }
                if (locked) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Lock, null, tint = fg.copy(alpha = 0.7f), modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Заметка защищена", color = fg.copy(alpha = 0.7f), fontSize = 14.sp)
                    }
                } else {
                    Preview(note, fg)
                }
                if (folderName != null || note.reminderAt != null) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (folderName != null) MiniChip(Icons.Outlined.Folder, folderName, fg)
                        note.reminderAt?.let { MiniChip(Icons.Outlined.Notifications, formatTime(it), fg) }
                    }
                }
                if (note.inTrash) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
                        CardAction(Icons.Outlined.Restore, "Восстановить", fg, onRestore)
                        Spacer(Modifier.width(4.dp))
                        CardAction(Icons.Outlined.DeleteForever, "Удалить навсегда", fg, onDeleteForever)
                    }
                }
            }
            if (note.pinned && !note.inTrash && !note.archived) {
                Icon(
                    Icons.Filled.PushPin, null, tint = fg.copy(alpha = 0.8f),
                    modifier = Modifier.align(Alignment.TopEnd).padding(10.dp).size(16.dp)
                )
            }
        }
        DropdownMenu(menuOpen, onMenuDismiss) {
            if (note.inTrash) {
                DropdownMenuItem(
                    text = { Text("Восстановить") },
                    leadingIcon = { Icon(Icons.Outlined.Restore, null) },
                    onClick = { onMenuDismiss(); onRestore() }
                )
                DropdownMenuItem(
                    text = { Text("Удалить навсегда") },
                    leadingIcon = { Icon(Icons.Outlined.DeleteForever, null) },
                    onClick = { onMenuDismiss(); onDeleteForever() }
                )
            } else {
                if (!note.archived) {
                    DropdownMenuItem(
                        text = { Text(if (note.pinned) "Открепить" else "Закрепить") },
                        leadingIcon = { Icon(Icons.Outlined.PushPin, null) },
                        onClick = { onMenuDismiss(); onTogglePin() }
                    )
                }
                DropdownMenuItem(
                    text = { Text(if (note.archived) "Убрать из архива" else "В архив") },
                    leadingIcon = { Icon(if (note.archived) Icons.Outlined.Unarchive else Icons.Outlined.Archive, null) },
                    onClick = { onMenuDismiss(); onArchive() }
                )
                DropdownMenuItem(
                    text = { Text("Удалить") },
                    leadingIcon = { Icon(Icons.Outlined.Delete, null) },
                    onClick = { onMenuDismiss(); onDelete() }
                )
            }
        }
    }
}

@Composable
private fun CardAction(icon: ImageVector, desc: String, fg: Color, onClick: () -> Unit) {
    Box(
        Modifier.size(38.dp).clip(CircleShape).pressable(onClick = onClick, scaleTo = 0.85f),
        contentAlignment = Alignment.Center
    ) { Icon(icon, desc, tint = fg.copy(alpha = 0.85f), modifier = Modifier.size(22.dp)) }
}

@Composable
internal fun Preview(note: Note, fg: Color) {
    val shown = note.blocks.filter {
        when (it) {
            is TextBlock -> it.text.isNotBlank()
            is CheckBlock -> it.items.any { i -> i.text.isNotBlank() }
            else -> true
        }
    }
    shown.take(4).forEach { b ->
        when (b) {
            is TextBlock -> Text(
                buildStyled(b.text, b.styles, withSize = false), color = fg.copy(alpha = 0.92f),
                fontSize = 14.sp, maxLines = 6, overflow = TextOverflow.Ellipsis
            )
            is CheckBlock -> Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                b.items.filter { it.text.isNotBlank() }.take(5).forEach { i ->
                    Row(verticalAlignment = Alignment.Top) {
                        Icon(
                            if (i.checked) Icons.Outlined.CheckBox else Icons.Outlined.CheckBoxOutlineBlank, null,
                            tint = fg.copy(alpha = 0.7f), modifier = Modifier.size(16.dp).padding(top = 2.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            i.text, color = fg.copy(alpha = if (i.checked) 0.5f else 0.92f), fontSize = 14.sp,
                            maxLines = 2, overflow = TextOverflow.Ellipsis,
                            textDecoration = if (i.checked) androidx.compose.ui.text.style.TextDecoration.LineThrough else null
                        )
                    }
                }
            }
            is ImageBlock -> if (File(b.path).exists()) AsyncImage(
                model = File(b.path), contentDescription = null, contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxWidth().height(110.dp).clip(RoundedCornerShape(12.dp))
            )
            is AudioBlock -> MiniChip(Icons.Outlined.Mic, formatDuration(b.durationMs), fg)
            is FileBlock -> MiniChip(Icons.Outlined.AttachFile, b.name, fg)
        }
    }
    if (shown.size > 4) Text("…", color = fg.copy(alpha = 0.6f), fontSize = 14.sp)
}
