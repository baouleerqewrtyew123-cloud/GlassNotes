package com.glassnotes.app

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.TextFields
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private const val WELCOME_PAGES = 3

/**
 * Стартовые экраны знакомства: что умеет Glass Notes, выбор оформления
 * (старый интерфейс, Frosted Glass, Liquid Glass) и короткая инструкция «как всё устроено».
 */
@Composable
fun WelcomeScreen(vm: MainVm) {
    val st by vm.settings.state.collectAsState()
    val style = UiStyle.fromKey(st.uiStyle)
    val palette = GlassPalette.fromKey(st.glassPalette)
    val c = LocalGlassColors.current
    var page by rememberSaveable { mutableIntStateOf(0) }

    BackHandler(enabled = page > 0) { page-- }

    fun finish() {
        vm.settings.update { it.copy(onboarded = true) }
    }

    Box(Modifier.fillMaxSize()) {
        StyleBackdrop(
            colors = c,
            modifier = Modifier.fillMaxSize(),
            animated = true,
            imagePath = null,
            dim = 0.52f,
        )
        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
        ) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 12.dp, top = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                NewBadge("GLASS NOTES · ЗНАКОМСТВО")
                Spacer(Modifier.weight(1f))
                TextButton(onClick = { finish() }) {
                    Text("Пропустить", color = c.textSecondary, fontSize = 13.sp)
                }
            }

            AnimatedContent(
                targetState = page,
                modifier = Modifier.weight(1f),
                transitionSpec = {
                    val forward = targetState > initialState
                    (
                        slideInHorizontally(tween(340, easing = FastOutSlowInEasing)) { if (forward) it / 3 else -it / 3 } +
                            fadeIn(tween(240))
                        ) togetherWith (
                        slideOutHorizontally(tween(300, easing = FastOutSlowInEasing)) { if (forward) -it / 4 else it / 4 } +
                            fadeOut(tween(180))
                        )
                },
                label = "welcomePages",
            ) { p ->
                when (p) {
                    0 -> WelcomeIntroPage(c)
                    1 -> WelcomeStylePage(
                        c = c,
                        style = style,
                        palette = palette,
                        onStyle = { s -> vm.settings.update { it.copy(uiStyle = s.key) } },
                        onPalette = { pal -> vm.settings.update { it.copy(glassPalette = pal.key) } },
                    )
                    else -> WelcomeHowPage(c, style, palette)
                }
            }

            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
            ) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    repeat(WELCOME_PAGES) { i ->
                        val active = i == page
                        val w by animateDpAsState(
                            targetValue = if (active) 22.dp else 7.dp,
                            animationSpec = spring(dampingRatio = 0.7f, stiffness = 420f),
                            label = "welcomeDot",
                        )
                        Box(
                            Modifier
                                .padding(horizontal = 3.dp)
                                .height(7.dp)
                                .width(w)
                                .clip(CircleShape)
                                .background(if (active) c.accent else c.textTertiary.copy(alpha = 0.45f)),
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (page > 0) {
                        NewSecondaryButton(
                            text = "Назад",
                            onClick = { page-- },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    NewPrimaryButton(
                        text = if (page == WELCOME_PAGES - 1) "Начать" else "Далее",
                        onClick = { if (page == WELCOME_PAGES - 1) finish() else page++ },
                        modifier = Modifier.weight(1.4f),
                    )
                }
            }
        }
    }
}

@Composable
private fun WelcomeIntroPage(c: GlassColors) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(2.dp))
        Box(
            Modifier
                .size(88.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(Brush.linearGradient(listOf(c.accent, c.accentSecondary)))
                .border(0.9.dp, c.specular.copy(alpha = 0.55f), RoundedCornerShape(28.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                Icons.Outlined.Edit,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(40.dp),
            )
            Box(
                Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.26f))
                    .border(0.6.dp, Color.White.copy(alpha = 0.55f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.Outlined.Lightbulb,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(12.dp),
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        Text(
            text = "Glass Notes",
            style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 5.sp),
            color = c.accentSecondary,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "Заметки под стеклом",
            style = MaterialTheme.typography.displaySmall,
            color = c.textPrimary,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Всё, что важно: текст, чек-листы, фото, аудио и файлы. " +
                "Без аккаунтов и облака — данные остаются на устройстве.",
            style = MaterialTheme.typography.bodyMedium,
            color = c.textSecondary,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(20.dp))
        FeatureRowNew(
            icon = Icons.Outlined.TextFields,
            tint = c.accent,
            title = "Текст, списки и вложения",
            description = "Форматирование, чек-листы, отмена и повтор действий, картинки, аудио и файлы.",
        )
        Spacer(Modifier.height(12.dp))
        FeatureRowNew(
            icon = Icons.Outlined.Lock,
            tint = Color(0xFF34D399),
            title = "Приватность",
            description = "Пароль шифрует содержимое заметки (AES-256-GCM), вложения шифруются всегда.",
        )
        Spacer(Modifier.height(12.dp))
        FeatureRowNew(
            icon = Icons.Outlined.Notifications,
            tint = Color(0xFFFBBF24),
            title = "Порядок и напоминания",
            description = "Папки, закрепление, перетаскивание карточек и напоминания о важном.",
        )
        Spacer(Modifier.height(12.dp))
        FeatureRowNew(
            icon = Icons.Outlined.Archive,
            tint = Color(0xFF60A5FA),
            title = "Резервные копии",
            description = "ZIP-бэкап и синхронизация по FTP/FTPS — чтобы ничего не потерять.",
        )
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun WelcomeStylePage(
    c: GlassColors,
    style: UiStyle,
    palette: GlassPalette,
    onStyle: (UiStyle) -> Unit,
    onPalette: (GlassPalette) -> Unit,
) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(2.dp))
        Text(
            text = "Выберите оформление",
            style = MaterialTheme.typography.headlineMedium,
            color = c.textPrimary,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "Тему можно сменить в любой момент: Настройки → Интерфейс.",
            style = MaterialTheme.typography.bodyMedium,
            color = c.textSecondary,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(18.dp))
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            UiStyle.entries.forEach { s ->
                NewStyleTile(
                    title = s.shortLabel,
                    selected = style == s,
                    onClick = { onStyle(s) },
                    modifier = Modifier.weight(1f),
                ) {
                    StylePreview(s, palette, Modifier.fillMaxSize())
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        AnimatedContent(
            targetState = style,
            transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(140)) },
            label = "styleDescription",
        ) { s ->
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(c.surface)
                    .border(0.8.dp, c.cardBorder, RoundedCornerShape(20.dp))
                    .padding(14.dp),
            ) {
                Text(s.label, style = MaterialTheme.typography.titleMedium, color = c.textPrimary)
                Spacer(Modifier.height(4.dp))
                Text(s.description, style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
            }
        }
        if (style != UiStyle.OLD) {
            Spacer(Modifier.height(16.dp))
            Text(
                text = "Цветовая палитра",
                style = MaterialTheme.typography.labelMedium,
                color = c.textTertiary,
                modifier = Modifier.fillMaxWidth().padding(start = 4.dp),
            )
            Spacer(Modifier.height(6.dp))
            LazyRow(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(GlassPalette.entries, key = { it.key }) { pal ->
                    PalettePill(pal, palette == pal, style) { onPalette(pal) }
                }
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun WelcomeHowPage(c: GlassColors, style: UiStyle, palette: GlassPalette) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(2.dp))
        Text(
            text = "Как всё устроено",
            style = MaterialTheme.typography.headlineMedium,
            color = c.textPrimary,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "Четыре шага — и заметки всегда под рукой.",
            style = MaterialTheme.typography.bodyMedium,
            color = c.textSecondary,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(16.dp))
        HowRow("1", Icons.Outlined.Add, c.accent, "Создайте заметку", "Кнопка «+» внизу справа: текст, чек-лист, фото, аудио или файл.")
        Spacer(Modifier.height(12.dp))
        HowRow("2", Icons.Outlined.Edit, Color(0xFF60A5FA), "Настройте под себя", "Закрепите, выберите цвет, папку и напоминание прямо в заметке.")
        Spacer(Modifier.height(12.dp))
        HowRow("3", Icons.Outlined.Lock, Color(0xFF34D399), "Защитите важное", "Пароль шифрует содержимое заметки; вложения шифруются всегда.")
        Spacer(Modifier.height(12.dp))
        HowRow("4", Icons.Outlined.Archive, Color(0xFFFBBF24), "Сохраните копию", "ZIP-бэкап и FTP-синхронизация в настройках.")
        Spacer(Modifier.height(16.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(c.surface)
                .border(0.8.dp, c.cardBorder, RoundedCornerShape(24.dp))
                .padding(16.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(54.dp, 68.dp).clip(RoundedCornerShape(14.dp))) {
                    StylePreview(style, palette, Modifier.fillMaxSize())
                }
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text("Выбрано: ${style.label}", style = MaterialTheme.typography.titleSmall, color = c.textPrimary)
                    Spacer(Modifier.height(3.dp))
                    Text(
                        if (style == UiStyle.OLD) "Старые темы и настройки оформления останутся как прежде."
                        else "Палитра «${palette.label}». Сменить стиль можно в настройках.",
                        style = MaterialTheme.typography.bodySmall,
                        color = c.textSecondary,
                    )
                }
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun HowRow(number: String, icon: ImageVector, tint: Color, title: String, description: String) {
    val c = LocalGlassColors.current
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
        Box(
            Modifier.size(38.dp).clip(RoundedCornerShape(12.dp))
                .background(tint.copy(alpha = 0.14f))
                .border(0.75.dp, tint.copy(alpha = 0.24f), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, null, tint = tint, modifier = Modifier.size(19.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = number,
                    color = tint,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.width(6.dp))
                Text(title, style = MaterialTheme.typography.titleSmall, color = c.textPrimary)
            }
            Text(description, style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
        }
    }
}
