package com.glassnotes.app

import android.widget.Toast
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.time.Instant
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZoneOffset

@Composable
private fun DialogTitle(text: String) {
    Text(text, fontSize = 22.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
    Spacer(Modifier.height(16.dp))
}

@Composable
private fun DialogButtons(content: @Composable () -> Unit) {
    Spacer(Modifier.height(12.dp))
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) { content() }
}

@Composable
fun ConfirmDialog(title: String, text: String, confirm: String, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    GlassDialog(onDismiss) {
        DialogTitle(title)
        Text(text, color = MaterialTheme.colorScheme.onSurfaceVariant)
        DialogButtons {
            TextButton(onDismiss) { Text("Отмена") }
            TextButton({ onConfirm(); onDismiss() }) { Text(confirm) }
        }
    }
}

@Composable
fun TextInputDialog(title: String, initial: String, label: String, confirm: String, onConfirm: (String) -> Unit, onDismiss: () -> Unit) {
    var v by remember { mutableStateOf(initial) }
    GlassDialog(onDismiss) {
        DialogTitle(title)
        OutlinedTextField(v, { v = it }, label = { Text(label) }, singleLine = true, modifier = Modifier.fillMaxWidth())
        DialogButtons {
            TextButton(onDismiss) { Text("Отмена") }
            TextButton({ if (v.isNotBlank()) { onConfirm(v.trim()); onDismiss() } }) { Text(confirm) }
        }
    }
}

@Composable
fun PasswordDialog(title: String, askConfirm: Boolean, error: String?, onSubmit: (String) -> Unit, onDismiss: () -> Unit) {
    var p1 by remember { mutableStateOf("") }
    var p2 by remember { mutableStateOf("") }
    var localErr by remember { mutableStateOf<String?>(null) }
    GlassDialog(onDismiss) {
        DialogTitle(title)
        OutlinedTextField(
            p1, { p1 = it; localErr = null }, label = { Text("Пароль") }, singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier = Modifier.fillMaxWidth()
        )
        if (askConfirm) {
            Spacer(Modifier.height(8.dp))
            Text("Пароль нельзя восстановить: если забудете его, содержимое заметки будет потеряно.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                p2, { p2 = it; localErr = null }, label = { Text("Повторите пароль") }, singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                modifier = Modifier.fillMaxWidth()
            )
        }
        val e = localErr ?: error
        if (e != null) {
            Spacer(Modifier.height(8.dp))
            Text(e, color = MaterialTheme.colorScheme.error, fontSize = 13.sp)
        }
        DialogButtons {
            TextButton(onDismiss) { Text("Отмена") }
            TextButton({
                when {
                    p1.length < 6 && askConfirm -> localErr = "Минимум 6 символов"
                    askConfirm && p1 != p2 -> localErr = "Пароли не совпадают"
                    p1.isEmpty() -> localErr = "Введите пароль"
                    else -> onSubmit(p1)
                }
            }) { Text("ОК") }
        }
    }
}

@Composable
fun FolderPickerDialog(
    folders: List<Folder>, current: String?,
    onPick: (String?) -> Unit, onCreate: (String) -> Unit, onDismiss: () -> Unit,
) {
    var newName by remember { mutableStateOf("") }
    GlassDialog(onDismiss) {
        DialogTitle("Папка")
        LazyColumn(Modifier.heightIn(max = 280.dp)) {
            item { FolderRow("Без папки", current == null, Icons.Outlined.FolderOpen) { onPick(null); onDismiss() } }
            items(folders, key = { it.id }) { f ->
                FolderRow(f.name, current == f.id, Icons.Outlined.Folder) { onPick(f.id); onDismiss() }
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                newName, { newName = it }, label = { Text("Новая папка") }, singleLine = true,
                modifier = Modifier.weight(1f)
            )
            TextButton({ if (newName.isNotBlank()) { onCreate(newName.trim()); onDismiss() } }) {
                Icon(Icons.Outlined.Add, "Создать")
            }
        }
        DialogButtons { TextButton(onDismiss) { Text("Закрыть") } }
    }
}

@Composable
private fun FolderRow(name: String, selected: Boolean, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().noRippleClickable(onClick).padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(selected, onClick)
        Icon(icon, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.width(10.dp))
        Text(name, color = MaterialTheme.colorScheme.onSurface)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReminderDialog(current: Long?, onSet: (Long?) -> Unit, onDismiss: () -> Unit) {
    val ctx = LocalContext.current
    val zone = ZoneId.systemDefault()
    val base = current?.let { LocalDateTime.ofInstant(Instant.ofEpochMilli(it), zone) }
        ?: LocalDateTime.now().plusHours(1).withMinute(0)
    var step by remember { mutableStateOf(0) }
    val dps = rememberDatePickerState(
        initialSelectedDateMillis = base.toLocalDate().atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
    )
    val tps = rememberTimePickerState(base.hour, base.minute, is24Hour = true)

    if (step == 0) {
        DatePickerDialog(
            onDismissRequest = onDismiss,
            confirmButton = { TextButton({ if (dps.selectedDateMillis != null) step = 1 }) { Text("Далее") } },
            dismissButton = {
                if (current != null) TextButton({ onSet(null); onDismiss() }) { Text("Убрать") }
                else TextButton(onDismiss) { Text("Отмена") }
            }
        ) { DatePicker(dps) }
    } else {
        GlassDialog(onDismiss) {
            DialogTitle("Время напоминания")
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { TimePicker(tps) }
            DialogButtons {
                TextButton({ step = 0 }) { Text("Назад") }
                TextButton({
                    val ms = dps.selectedDateMillis ?: return@TextButton
                    val date = Instant.ofEpochMilli(ms).atZone(ZoneOffset.UTC).toLocalDate()
                    val t = LocalDateTime.of(date, LocalTime.of(tps.hour, tps.minute)).atZone(zone).toInstant().toEpochMilli()
                    if (t <= System.currentTimeMillis()) {
                        Toast.makeText(ctx, "Выберите время в будущем", Toast.LENGTH_SHORT).show()
                    } else {
                        onSet(t); onDismiss()
                    }
                }) { Text("Готово") }
            }
        }
    }
}

@Composable
fun RecordDialog(newFile: () -> java.io.File, onDone: (String, Long) -> Unit, onDismiss: () -> Unit) {
    val ctx = LocalContext.current
    val rec = remember { AudioRecorder(ctx) }
    var recording by remember { mutableStateOf(false) }
    var elapsed by remember { mutableLongStateOf(0L) }

    LaunchedEffect(Unit) {
        if (rec.start(newFile())) recording = true else {
            Toast.makeText(ctx, "Не удалось начать запись", Toast.LENGTH_SHORT).show()
            onDismiss()
        }
    }
    LaunchedEffect(recording) {
        while (recording) { elapsed = rec.elapsed(); delay(100) }
    }
    DisposableEffect(Unit) { onDispose { rec.cancel() } }

    val pulse = rememberInfiniteTransition(label = "rec").animateFloat(
        0.85f, 1.2f, infiniteRepeatable(tween(700), RepeatMode.Reverse), label = "pulse"
    )

    GlassDialog(onDismiss = { rec.cancel(); onDismiss() }, cancelable = false) {
        DialogTitle("Голосовая запись")
        Box(Modifier.fillMaxWidth().height(110.dp), contentAlignment = Alignment.Center) {
            Box(
                Modifier.size(64.dp).scale(if (recording) pulse.value else 1f)
                    .alpha(0.35f).clip(CircleShape).background(Color(0xFFFF4D5E))
            )
            Box(Modifier.size(56.dp).clip(CircleShape).background(Color(0xFFFF4D5E)), contentAlignment = Alignment.Center) {
                Icon(Icons.Outlined.Mic, null, tint = Color.White, modifier = Modifier.size(28.dp))
            }
        }
        Text(
            formatDuration(elapsed), fontSize = 28.sp, fontWeight = FontWeight.Light,
            color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.fillMaxWidth(),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
        DialogButtons {
            TextButton({ rec.cancel(); onDismiss() }) { Text("Отмена") }
            TextButton({
                val r = rec.stop()
                recording = false
                if (r != null) onDone(r.first, r.second)
                else Toast.makeText(ctx, "Запись слишком короткая или не удалась", Toast.LENGTH_SHORT).show()
                onDismiss()
            }) { Text("Сохранить") }
        }
    }
}

fun formatDuration(ms: Long): String {
    val s = ms / 1000
    return "%d:%02d".format(s / 60, s % 60)
}
