package com.glassnotes.app

import android.net.Uri
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(vm: MainVm, onEditTheme: (String) -> Unit, onBack: () -> Unit) {
    val st by vm.settings.state.collectAsState()
    val cs = MaterialTheme.colorScheme
    val dark = LocalDark.current
    val glass = LocalGlass.current
    val scope = rememberCoroutineScope()
    var cropUri by remember { mutableStateOf<Uri?>(null) }
    var showPreview by remember { mutableStateOf(false) }
    BackHandler { onBack() }

    val image = ActivityResultContracts.PickVisualMedia.ImageOnly
    val pickBg = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) scope.launch {
            val p = withContext(Dispatchers.IO) { vm.repo.copyToMedia(uri) }
            if (p != null) {
                val old = vm.settings.state.value.bgPath
                vm.settings.update { it.copy(bgPath = p) }
                old?.let { runCatching { File(it).delete() } }
            }
        }
    }
    val pickLockBg = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) scope.launch {
            val p = withContext(Dispatchers.IO) { vm.repo.copyToMedia(uri) }
            if (p != null) {
                val old = vm.settings.state.value.lockBgPath
                vm.settings.update { it.copy(lockBgPath = p) }
                old?.let { runCatching { File(it).delete() } }
            }
        }
    }
    val pickAvatar = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) cropUri = uri
    }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().statusBarsPadding()) {
            Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                GlassIconButton(Icons.Outlined.ArrowBack, "Назад", onBack)
                Spacer(Modifier.width(14.dp))
                Text("Настройки", fontSize = 24.sp, fontWeight = FontWeight.SemiBold, color = cs.onSurface)
            }
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()).navigationBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                UiStyleSection(vm, st)
                ThemeSection(vm, st, onEditTheme)
                NotesSection(vm, st)

                SettingsCard("Профиль") {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Avatar(st.avatarPath, st.profileName, 80.dp)
                        Spacer(Modifier.width(16.dp))
                        Column(Modifier.weight(1f)) {
                            OutlinedTextField(
                                st.profileName, { v -> vm.settings.update { it.copy(profileName = v.take(40)) } },
                                label = { Text("Имя") }, singleLine = true, modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton({ pickAvatar.launch(PickVisualMediaRequest(image)) }) {
                            Text(if (st.avatarPath == null) "Выбрать фото" else "Сменить фото")
                        }
                        if (st.avatarPath != null) TextButton({
                            val old = st.avatarPath
                            vm.settings.update { it.copy(avatarPath = null) }
                            old?.let { runCatching { File(it).delete() } }
                        }) { Text("Убрать") }
                    }
                    Text("Аватарка и имя показываются в меню и на экране ввода пароля.", fontSize = 12.sp, color = cs.onSurfaceVariant)
                }

                SettingsCard("Фон главного экрана") {
                    if (st.bgPath != null && File(st.bgPath!!).exists()) {
                        AsyncImage(
                            File(st.bgPath!!), null, contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxWidth().height(120.dp).clip(RoundedCornerShape(18.dp))
                        )
                        Spacer(Modifier.height(10.dp))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton({ pickBg.launch(PickVisualMediaRequest(image)) }) {
                            Text(if (st.bgPath == null) "Выбрать картинку" else "Заменить")
                        }
                        if (st.bgPath != null) TextButton({
                            val old = st.bgPath
                            vm.settings.update { it.copy(bgPath = null) }
                            old?.let { runCatching { File(it).delete() } }
                        }) { Text("Убрать") }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text("Затемнение: ${(st.dim * 100).toInt()}%", fontSize = 14.sp, color = cs.onSurface)
                    Slider(st.dim, { v -> vm.settings.update { it.copy(dim = v) } }, valueRange = 0f..0.9f, enabled = st.bgPath != null)
                    Text("Размытие: ${st.blur.toInt()}", fontSize = 14.sp, color = cs.onSurface)
                    Slider(st.blur, { v -> vm.settings.update { it.copy(blur = v) } }, valueRange = 0f..40f, enabled = st.bgPath != null)
                    if (Build.VERSION.SDK_INT < 31) {
                        Text("Размытие фона работает на Android 12 и новее.", fontSize = 12.sp, color = cs.onSurfaceVariant)
                    }
                }

                DrawerSection(vm, st)
                FontSection(vm, st)

                SettingsCard("Защита заметок") {
                    Text("Способ ввода пароля", fontSize = 14.sp, color = cs.onSurfaceVariant)
                    Spacer(Modifier.height(6.dp))
                    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                        listOf("Текст", "Цифровая клавиатура").forEachIndexed { i, l ->
                            SegmentedButton(
                                selected = st.pinMode == (i == 1),
                                onClick = { vm.settings.update { it.copy(pinMode = i == 1) } },
                                shape = SegmentedButtonDefaults.itemShape(i, 2)
                            ) { Text(l, maxLines = 1, fontSize = 13.sp) }
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    Text("Минимальная длина пароля", fontSize = 14.sp, color = cs.onSurfaceVariant)
                    Spacer(Modifier.height(6.dp))
                    var txt by remember(st.minPwd) { mutableStateOf(st.minPwd.toString()) }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton({ vm.settings.update { it.copy(minPwd = (it.minPwd - 1).coerceAtLeast(1)) } }) {
                            Icon(Icons.Outlined.Remove, "Меньше", tint = cs.onSurface)
                        }
                        OutlinedTextField(
                            txt,
                            { v ->
                                val d = v.filter { it.isDigit() }.take(4)
                                txt = d
                                d.toIntOrNull()?.let { n -> if (n >= 1) vm.settings.update { it.copy(minPwd = n) } }
                            },
                            singleLine = true, textStyle = androidx.compose.ui.text.TextStyle(textAlign = TextAlign.Center, fontSize = 18.sp),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.width(96.dp)
                        )
                        IconButton({ vm.settings.update { it.copy(minPwd = (it.minPwd + 1).coerceAtMost(9999)) } }) {
                            Icon(Icons.Outlined.Add, "Больше", tint = cs.onSurface)
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(if (st.pinMode) "цифр" else "символов", color = cs.onSurfaceVariant, fontSize = 14.sp)
                    }
                    Text(
                        if (st.minPwd < 6) "Короткий пароль легко подобрать — для важных заметок лучше 6 и больше."
                        else "Действует при создании нового пароля.",
                        fontSize = 12.sp, color = cs.onSurfaceVariant, modifier = Modifier.padding(top = 4.dp)
                    )

                    Spacer(Modifier.height(18.dp))
                    Text("Фон экрана ввода пароля", fontSize = 14.sp, color = cs.onSurfaceVariant)
                    Spacer(Modifier.height(8.dp))
                    Box(Modifier.fillMaxWidth().height(150.dp).clip(RoundedCornerShape(20.dp))) {
                        AppBackground(st.lockBgPath, st.lockBlur, st.lockDim, dark, glass)
                        Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
                            Avatar(st.avatarPath, st.profileName, 52.dp)
                            Spacer(Modifier.height(8.dp))
                            Text("• • • •", color = androidx.compose.ui.graphics.Color.White, fontSize = 20.sp)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton({ pickLockBg.launch(PickVisualMediaRequest(image)) }) {
                            Text(if (st.lockBgPath == null) "Выбрать картинку" else "Заменить")
                        }
                        if (st.lockBgPath != null) TextButton({
                            val old = st.lockBgPath
                            vm.settings.update { it.copy(lockBgPath = null) }
                            old?.let { runCatching { File(it).delete() } }
                        }) { Text("Убрать") }
                    }
                    Text("Затемнение: ${(st.lockDim * 100).toInt()}%", fontSize = 14.sp, color = cs.onSurface)
                    Slider(st.lockDim, { v -> vm.settings.update { it.copy(lockDim = v) } }, valueRange = 0f..0.9f, enabled = st.lockBgPath != null)
                    Text("Размытие: ${st.lockBlur.toInt()}", fontSize = 14.sp, color = cs.onSurface)
                    Slider(st.lockBlur, { v -> vm.settings.update { it.copy(lockBlur = v) } }, valueRange = 0f..40f, enabled = st.lockBgPath != null)
                    TextButton({ showPreview = true }) { Text("Предпросмотр экрана ввода") }
                }

                BackupSection(vm)
                FtpSection(vm, st)

                SettingsCard("О приложении") {
                    Text(
                        "Содержимое защищённой заметки шифруется (AES-256-GCM). Фоны отдельных заметок меняются в самой заметке (кнопка с палитрой). Glass Notes 6.0",
                        fontSize = 13.sp, color = cs.onSurfaceVariant
                    )
                }
                Spacer(Modifier.height(24.dp))
            }
        }

        AnimatedVisibility(cropUri != null, enter = fadeIn(tween(250)), exit = fadeOut(tween(200))) {
            cropUri?.let { uri ->
                AvatarCropper(
                    uri, outFile = { vm.repo.newMediaFile("jpg") },
                    onDone = { path ->
                        val old = vm.settings.state.value.avatarPath
                        vm.settings.update { it.copy(avatarPath = path) }
                        old?.let { runCatching { File(it).delete() } }
                        cropUri = null
                    },
                    onCancel = { cropUri = null }
                )
            }
        }
        AnimatedVisibility(
            showPreview,
            enter = fadeIn(tween(300)) + scaleIn(tween(350), initialScale = 1.06f),
            exit = fadeOut(tween(300)) + scaleOut(tween(300), targetScale = 0.96f)
        ) {
            PasswordScreen(
                title = "Предпросмотр", askConfirm = false, minLen = 1, st = st,
                verify = { delay(450); it != "0000" },
                onSuccess = { showPreview = false },
                onCancel = { showPreview = false },
                hint = "Код 0000 — ошибка, любой другой — успех"
            )
        }
    }
}

@Composable
fun SettingsCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    GlassSurface(Modifier.fillMaxWidth(), RoundedCornerShape((LocalThemeSpec.current.corner + 4).dp)) {
        Column(Modifier.padding(18.dp)) {
            Text(title, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
            Spacer(Modifier.height(12.dp))
            content()
        }
    }
}
