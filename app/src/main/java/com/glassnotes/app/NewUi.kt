package com.glassnotes.app

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import java.io.File

/**
 * Фон нового интерфейса в духе GlassAlarm: градиент, живые цветные сферы,
 * светящаяся «плёнка» и (опционально) картинка пользователя с затемнением.
 */
@Composable
fun StyleBackdrop(
    colors: GlassColors,
    modifier: Modifier = Modifier,
    animated: Boolean = true,
    imagePath: String? = null,
    dim: Float = 0.52f,
) {
    Box(
        modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(colors.bgTop, colors.bgBottom))),
    ) {
        if (imagePath != null) {
            AsyncImage(
                model = File(imagePath),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize(),
            )
            Box(
                Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                colors.scrim.copy(alpha = (dim * 0.70f).coerceIn(0f, 0.9f)),
                                colors.scrim.copy(alpha = dim.coerceIn(0f, 0.9f)),
                                colors.scrim.copy(alpha = (dim + 0.16f).coerceIn(0f, 0.92f)),
                            ),
                        ),
                    ),
            )
        } else {
            val transition = rememberInfiniteTransition(label = "backdrop")
            val driftState by transition.animateFloat(
                initialValue = -1f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(18000, easing = LinearEasing),
                    repeatMode = RepeatMode.Reverse,
                ),
                label = "drift",
            )
            val drift = if (animated) driftState else 0f

            // Слой A — две мягкие цветные сферы, дрейфуют вправо-вниз.
            Box(
                Modifier
                    .matchParentSize()
                    .graphicsLayer {
                        translationX = drift * 26.dp.toPx()
                        translationY = drift * 18.dp.toPx()
                    },
            ) {
                Canvas(Modifier.matchParentSize()) {
                    val w = size.width
                    val h = size.height
                    val strength = if (colors.isGlass) 1f else 0.18f
                    val orbAlpha = if (colors.isFrosted) 0.36f else 0.44f

                    val r1 = w * 0.86f
                    val c1 = Offset(w * 0.92f, h * 0.06f)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                colors.glowA.copy(alpha = orbAlpha * strength),
                                colors.glowA.copy(alpha = 0.12f * strength),
                                Color.Transparent,
                            ),
                            center = c1,
                            radius = r1,
                        ),
                        radius = r1,
                        center = c1,
                    )
                    val r2 = w * 0.74f
                    val c2 = Offset(w * 0.04f, h * 0.42f)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                colors.glowB.copy(alpha = 0.30f * strength),
                                colors.glowB.copy(alpha = 0.07f * strength),
                                Color.Transparent,
                            ),
                            center = c2,
                            radius = r2,
                        ),
                        radius = r2,
                        center = c2,
                    )
                }
            }

            // Слой B — третья сфера, световая плёнка и мелкие блики.
            Box(
                Modifier
                    .matchParentSize()
                    .graphicsLayer {
                        translationX = -drift * 18.dp.toPx()
                        translationY = drift * 10.dp.toPx()
                    },
            ) {
                Canvas(Modifier.matchParentSize()) {
                    val w = size.width
                    val h = size.height
                    val strength = if (colors.isGlass) 1f else 0.16f
                    val r3 = w * 0.9f
                    val c3 = Offset(w * 0.86f, h * 0.96f)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                colors.glowC.copy(alpha = 0.28f * strength),
                                colors.glowC.copy(alpha = 0.05f * strength),
                                Color.Transparent,
                            ),
                            center = c3,
                            radius = r3,
                        ),
                        radius = r3,
                        center = c3,
                    )
                    if (colors.isGlass) {
                        drawRect(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    colors.specular.copy(alpha = if (colors.isFrosted) 0.30f else 0.055f),
                                    Color.Transparent,
                                    colors.specular.copy(alpha = if (colors.isFrosted) 0.14f else 0.022f),
                                ),
                                start = Offset(0f, 0f),
                                end = Offset(w, h * 0.55f),
                            ),
                        )
                        if (!colors.isFrosted) {
                            for (i in 0 until 30) {
                                val x = ((i * 73 + 17) % 101) / 101f * w
                                val y = ((i * 37 + 11) % 97) / 97f * h
                                val a = 0.035f + 0.075f * (((i * 13) % 7) / 7f)
                                drawCircle(
                                    color = Color.White.copy(alpha = a),
                                    radius = 1.1f * density,
                                    center = Offset(x, y),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------- мини-превью стилей

@Composable
fun StylePreview(style: UiStyle, palette: GlassPalette, modifier: Modifier = Modifier) {
    when (style) {
        UiStyle.OLD -> OldStylePreview(palette, modifier)
        UiStyle.FROSTED_GLASS -> FrostedStylePreview(palette, modifier)
        UiStyle.LIQUID_GLASS -> LiquidStylePreview(palette, modifier)
    }
}

@Composable
private fun OldStylePreview(palette: GlassPalette, modifier: Modifier = Modifier) {
    val accent = Color(palette.primary)
    Box(modifier.background(Color(0xFF0A0A0F)).padding(8.dp)) {
        Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.height(5.dp).width(30.dp).clip(RoundedCornerShape(50)).background(Color.White.copy(alpha = 0.22f)))
                Spacer(Modifier.weight(1f))
                Box(Modifier.size(7.dp).clip(CircleShape).background(accent))
            }
            Row(Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Box(
                    Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(6.dp))
                        .background(Color(0xFF1B1B22))
                        .border(0.5.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(6.dp))
                        .padding(5.dp),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Box(Modifier.fillMaxWidth(0.8f).height(4.dp).clip(RoundedCornerShape(50)).background(Color.White.copy(alpha = 0.35f)))
                        Box(Modifier.fillMaxWidth(0.55f).height(3.dp).clip(RoundedCornerShape(50)).background(Color.White.copy(alpha = 0.18f)))
                        Spacer(Modifier.weight(1f))
                        Box(Modifier.fillMaxWidth(0.5f).height(3.dp).clip(RoundedCornerShape(50)).background(accent))
                    }
                }
                Box(
                    Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(6.dp))
                        .background(accent.copy(alpha = 0.35f))
                        .border(0.5.dp, accent.copy(alpha = 0.6f), RoundedCornerShape(6.dp))
                        .padding(5.dp),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Box(Modifier.fillMaxWidth(0.7f).height(4.dp).clip(RoundedCornerShape(50)).background(Color.White.copy(alpha = 0.6f)))
                        Box(Modifier.fillMaxWidth(0.5f).height(3.dp).clip(RoundedCornerShape(50)).background(Color.White.copy(alpha = 0.3f)))
                    }
                }
            }
        }
    }
}

@Composable
private fun FrostedStylePreview(palette: GlassPalette, modifier: Modifier = Modifier) {
    val accent = Color(palette.lightPrimary)
    val glow = Color(palette.lightSecondary)
    Box(modifier.background(Brush.linearGradient(listOf(Color(0xFFF6F8FE), Color(0xFFD7E2F5))))) {
        Canvas(Modifier.fillMaxSize()) {
            val c1 = Offset(size.width * 0.85f, size.height * 0.1f)
            drawCircle(
                brush = Brush.radialGradient(listOf(glow.copy(alpha = 0.55f), Color.Transparent), center = c1, radius = size.width * 0.55f),
                radius = size.width * 0.55f,
                center = c1,
            )
            val c2 = Offset(size.width * 0.1f, size.height * 0.95f)
            drawCircle(
                brush = Brush.radialGradient(listOf(accent.copy(alpha = 0.35f), Color.Transparent), center = c2, radius = size.width * 0.5f),
                radius = size.width * 0.5f,
                center = c2,
            )
        }
        Column(
            Modifier.fillMaxSize().padding(9.dp).clip(RoundedCornerShape(12.dp))
                .background(Color.White.copy(alpha = 0.55f))
                .border(0.8.dp, Color.White.copy(alpha = 0.95f), RoundedCornerShape(12.dp))
                .padding(7.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.height(5.dp).width(28.dp).clip(RoundedCornerShape(50)).background(Color(0xFF0F1320).copy(alpha = 0.25f)))
                Spacer(Modifier.weight(1f))
                Box(Modifier.size(7.dp).clip(CircleShape).background(accent))
            }
            Box(
                Modifier.fillMaxWidth().weight(1f).clip(RoundedCornerShape(7.dp))
                    .background(Color.White.copy(alpha = 0.78f))
                    .padding(5.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Box(Modifier.fillMaxWidth(0.75f).height(4.dp).clip(RoundedCornerShape(50)).background(Color(0xFF0F1320).copy(alpha = 0.30f)))
                    Box(Modifier.fillMaxWidth(0.5f).height(3.dp).clip(RoundedCornerShape(50)).background(Color(0xFF0F1320).copy(alpha = 0.15f)))
                    Box(Modifier.fillMaxWidth(0.35f).height(3.dp).clip(RoundedCornerShape(50)).background(accent))
                }
            }
        }
    }
}

@Composable
private fun LiquidStylePreview(palette: GlassPalette, modifier: Modifier = Modifier) {
    val accent = Color(palette.primary)
    val secondary = Color(palette.secondary)
    val glow = Color(palette.glow)
    Box(modifier.background(Brush.linearGradient(listOf(Color(0xFF0A1028), Color(0xFF1B2454), Color(0xFF3A2A6A))))) {
        Canvas(Modifier.fillMaxSize()) {
            val c1 = Offset(size.width * 0.82f, size.height * 0.18f)
            drawCircle(
                brush = Brush.radialGradient(listOf(secondary.copy(alpha = 0.55f), Color.Transparent), center = c1, radius = size.width * 0.55f),
                radius = size.width * 0.55f,
                center = c1,
            )
            val c2 = Offset(size.width * 0.15f, size.height * 0.9f)
            drawCircle(
                brush = Brush.radialGradient(listOf(glow.copy(alpha = 0.55f), Color.Transparent), center = c2, radius = size.width * 0.5f),
                radius = size.width * 0.5f,
                center = c2,
            )
        }
        Column(
            Modifier.fillMaxSize().padding(9.dp).clip(RoundedCornerShape(12.dp))
                .background(Color.White.copy(alpha = 0.12f))
                .border(0.8.dp, Color.White.copy(alpha = 0.36f), RoundedCornerShape(12.dp))
                .padding(7.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.height(5.dp).width(28.dp).clip(RoundedCornerShape(50)).background(Color.White.copy(alpha = 0.35f)))
                Spacer(Modifier.weight(1f))
                Box(Modifier.size(7.dp).clip(CircleShape).background(accent.copy(alpha = 0.9f)))
            }
            Box(
                Modifier.fillMaxWidth().weight(1f).clip(RoundedCornerShape(7.dp))
                    .background(Color.White.copy(alpha = 0.10f))
                    .border(0.5.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(7.dp))
                    .padding(5.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Box(Modifier.fillMaxWidth(0.75f).height(4.dp).clip(RoundedCornerShape(50)).background(Color.White.copy(alpha = 0.75f)))
                    Box(Modifier.fillMaxWidth(0.5f).height(3.dp).clip(RoundedCornerShape(50)).background(Color.White.copy(alpha = 0.35f)))
                    Box(Modifier.fillMaxWidth(0.35f).height(3.dp).clip(RoundedCornerShape(50)).background(accent))
                }
            }
        }
    }
}

// ---------------------------------------------------------------- компоненты нового UI

/** Плитка выбора стиля с мини-превью и пружинным нажатием. */
@Composable
fun NewStyleTile(
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    preview: @Composable () -> Unit,
) {
    val c = LocalGlassColors.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val press by animateFloatAsState(
        targetValue = if (pressed) 0.95f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 640f),
        label = "tilePress",
    )
    val scale by animateFloatAsState(
        targetValue = if (selected) 1f else 0.965f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 420f),
        label = "styleTileScale",
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) c.accent else c.cardBorder,
        animationSpec = tween(220),
        label = "styleTileBorder",
    )
    val shape = RoundedCornerShape(22.dp)
    Column(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale * press
                scaleY = scale * press
            }
            .clip(shape)
            .background(if (selected) c.accent.copy(alpha = if (c.isLight) 0.12f else 0.16f) else c.surface)
            .border(if (selected) 1.4.dp else 0.8.dp, borderColor, shape)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .padding(7.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(Modifier.fillMaxWidth().height(80.dp).clip(RoundedCornerShape(16.dp))) { preview() }
        Spacer(Modifier.height(7.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) c.textPrimary else c.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false),
            )
            if (selected) {
                Spacer(Modifier.width(3.dp))
                Icon(Icons.Outlined.Check, null, tint = c.accent, modifier = Modifier.size(14.dp))
            }
        }
        Spacer(Modifier.height(3.dp))
    }
}

@Composable
fun NewPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
) {
    val c = LocalGlassColors.current
    val shape = RoundedCornerShape(50)
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val press by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.96f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 700f),
        label = "primaryPress",
    )
    Box(
        modifier = modifier
            .height(52.dp)
            .graphicsLayer {
                scaleX = press
                scaleY = press
                alpha = if (enabled) 1f else 0.4f
            }
            .clip(shape)
            .background(Brush.horizontalGradient(listOf(c.accent, c.accentSecondary)))
            .background(
                Brush.verticalGradient(
                    listOf(c.specular.copy(alpha = 0.28f), Color.Transparent),
                ),
            )
            .border(0.8.dp, c.specular.copy(alpha = 0.40f), shape)
            .clickable(interactionSource = interaction, indication = null, enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
            if (icon != null) {
                Icon(icon, null, tint = c.onAccent, modifier = Modifier.size(19.dp))
                Spacer(Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = c.onAccent,
                fontSize = 15.sp,
            )
        }
    }
}

@Composable
fun NewSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
) {
    val c = LocalGlassColors.current
    val shape = RoundedCornerShape(50)
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val press by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.96f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 700f),
        label = "secondaryPress",
    )
    Box(
        modifier = modifier
            .height(52.dp)
            .graphicsLayer {
                scaleX = press
                scaleY = press
                alpha = if (enabled) 1f else 0.4f
            }
            .clip(shape)
            .background(Brush.verticalGradient(listOf(c.cardTop, c.cardBottom)))
            .border(
                width = 0.8.dp,
                brush = Brush.linearGradient(listOf(c.cardBorderStrong, c.cardBorder, c.cardBorderSoft)),
                shape = shape,
            )
            .clickable(interactionSource = interaction, indication = null, enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
            if (icon != null) {
                Icon(icon, null, tint = c.textPrimary, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Medium,
                color = c.textPrimary,
                fontSize = 15.sp,
            )
        }
    }
}

@Composable
fun NewBadge(text: String, modifier: Modifier = Modifier) {
    val c = LocalGlassColors.current
    val shape = RoundedCornerShape(50)
    Box(
        modifier
            .clip(shape)
            .background(c.surface)
            .border(0.8.dp, c.cardBorder, shape)
            .padding(horizontal = 14.dp, vertical = 6.dp),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.4.sp, fontSize = 10.sp),
            color = c.textSecondary,
            maxLines = 1,
        )
    }
}

@Composable
fun NewIconBubble(
    icon: ImageVector,
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    iconSize: Dp = 20.dp,
    shape: androidx.compose.ui.graphics.Shape = RoundedCornerShape(13.dp),
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(tint.copy(alpha = 0.14f))
            .border(0.75.dp, tint.copy(alpha = 0.24f), shape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, null, tint = tint, modifier = Modifier.size(iconSize))
    }
}

@Composable
fun FeatureRowNew(
    icon: ImageVector,
    tint: Color,
    title: String,
    description: String,
    modifier: Modifier = Modifier,
) {
    val c = LocalGlassColors.current
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
        NewIconBubble(icon = icon, tint = tint, size = 38.dp, iconSize = 19.dp, shape = RoundedCornerShape(12.dp))
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = c.textPrimary)
            Text(description, style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
        }
    }
}

/** Пилюля выбора палитры для нового интерфейса. */
@Composable
fun PalettePill(
    palette: GlassPalette,
    selected: Boolean,
    style: UiStyle,
    onClick: () -> Unit,
) {
    val c = LocalGlassColors.current
    val shape = RoundedCornerShape(50)
    val (p1, p2) = palettePreview(palette, style)
    Row(
        Modifier
            .clip(shape)
            .background(if (selected) c.accent.copy(alpha = 0.14f) else c.surface)
            .border(if (selected) 1.2.dp else 0.8.dp, if (selected) c.accent else c.cardBorder, shape)
            .pressable(onClick = onClick, scaleTo = 0.95f)
            .padding(start = 6.dp, end = 12.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(24.dp).clip(CircleShape)
                .background(Brush.linearGradient(listOf(p1, p2)))
                .border(1.dp, Color.White.copy(alpha = 0.3f), CircleShape),
        )
        Spacer(Modifier.width(7.dp))
        Text(
            text = palette.label,
            color = if (selected) c.textPrimary else c.textSecondary,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            maxLines = 1,
        )
    }
}

/** Раздел настроек «Интерфейс»: старый UI / Frosted Glass / Liquid Glass, палитра, повтор знакомства. */
@Composable
fun UiStyleSection(vm: MainVm, st: Settings) {
    val cs = MaterialTheme.colorScheme
    val style = UiStyle.fromKey(st.uiStyle)
    val palette = GlassPalette.fromKey(st.glassPalette)
    SettingsCard("Интерфейс") {
        Text("Стиль оформления", fontSize = 14.sp, color = cs.onSurfaceVariant)
        Spacer(Modifier.height(8.dp))
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            UiStyle.entries.forEach { s ->
                NewStyleTile(
                    title = s.shortLabel,
                    selected = style == s,
                    onClick = { vm.settings.update { it.copy(uiStyle = s.key) } },
                    modifier = Modifier.weight(1f),
                ) {
                    StylePreview(s, palette, Modifier.fillMaxSize())
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(style.description, fontSize = 13.sp, color = cs.onSurfaceVariant)
        if (style != UiStyle.OLD) {
            Spacer(Modifier.height(14.dp))
            Text("Палитра акцента", fontSize = 14.sp, color = cs.onSurfaceVariant)
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(GlassPalette.entries, key = { it.key }) { p ->
                    PalettePill(p, palette == p, style) {
                        vm.settings.update { it.copy(glassPalette = p.key) }
                    }
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Знакомство", fontSize = 16.sp, color = cs.onSurface)
                Text(
                    "Показать стартовые экраны с выбором темы ещё раз.",
                    fontSize = 13.sp, color = cs.onSurfaceVariant,
                )
            }
            TextButton({
                vm.settings.update { it.copy(onboarded = false) }
            }) { Text("Открыть") }
        }
        Text(
            "Старый интерфейс использует темы и режим из раздела «Оформление» ниже. " +
                "Frosted Glass и Liquid Glass работают на выбранной палитре.",
            fontSize = 12.sp, color = cs.onSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}
