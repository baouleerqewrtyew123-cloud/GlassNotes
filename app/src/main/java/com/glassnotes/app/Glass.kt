package com.glassnotes.app

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.expandIn
import androidx.compose.animation.shrinkOut
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import java.io.File

/** Клик без ripple. */
fun Modifier.noRippleClickable(onClick: () -> Unit): Modifier = composed {
    clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onClick)
}

/** Клик с «пружинным» сжатием при нажатии и опциональным долгим нажатием. */
@OptIn(ExperimentalFoundationApi::class)
fun Modifier.pressable(
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
    scaleTo: Float = 0.96f,
): Modifier = composed {
    val src = remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    val s by animateFloatAsState(
        if (pressed) scaleTo else 1f,
        spring(dampingRatio = 0.55f, stiffness = 500f),
        label = "press"
    )
    this
        .graphicsLayer { scaleX = s; scaleY = s }
        .combinedClickable(
            interactionSource = src,
            indication = null,
            onClick = onClick,
            onLongClick = onLongClick,
        )
}

/**
 * Поверхность «жидкого стекла»: полупрозрачный градиент, зеркальный блик, светящаяся кромка.
 * Размытие достигается за счёт размытого фонового слоя (AppBackground) под интерфейсом.
 * При выключенном режиме — обычная материал-поверхность.
 */
@Composable
fun GlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(28.dp),
    tint: Color = Color.Unspecified,
    strong: Boolean = false,
    content: @Composable BoxScope.() -> Unit,
) {
    val glass = LocalGlass.current
    val dark = LocalDark.current
    val cs = MaterialTheme.colorScheme
    val k = LocalThemeSpec.current.glassStrength
    val m = if (glass) {
        val boost = if (strong) 0.12f else 0f
        val a1 = (((if (dark) 0.20f else 0.60f) + boost) * k).coerceIn(0f, 0.95f)
        val a2 = (((if (dark) 0.07f else 0.34f) + boost) * k).coerceIn(0f, 0.95f)
        var mm = modifier.clip(shape)
        if (!dark) mm = mm.background(Color.Black.copy(alpha = 0.04f))
        if (tint.isSpecified) mm = mm.background(tint.copy(alpha = 0.42f))
        mm.background(Brush.verticalGradient(listOf(Color.White.copy(a1), Color.White.copy(a2))))
            .drawBehind {
                drawRect(
                    Brush.radialGradient(
                        listOf(Color.White.copy(if (dark) 0.16f else 0.35f), Color.Transparent),
                        center = Offset(size.width * 0.15f, 0f),
                        radius = size.width * 0.75f + 1f
                    )
                )
            }
            .border(
                1.dp,
                Brush.linearGradient(
                    listOf(
                        Color.White.copy(if (dark) 0.55f else 0.9f),
                        Color.White.copy(0.06f),
                        Color.White.copy(if (dark) 0.30f else 0.6f)
                    )
                ),
                shape
            )
    } else {
        modifier.clip(shape)
            .background(if (tint.isSpecified) tint else cs.surfaceContainerHigh)
            .border(1.dp, cs.outlineVariant.copy(alpha = 0.5f), shape)
    }
    Box(m, content = content)
}

@Composable
fun GlassIconButton(
    icon: ImageVector,
    desc: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    active: Boolean = false,
    size: Int = 44,
    tint: Color = Color.Unspecified,
    shape: Shape = CircleShape,
) {
    val cs = MaterialTheme.colorScheme
    val iconTint by animateColorAsStateCompat(if (active) cs.primary else if (tint.isSpecified) tint else cs.onSurface)
    GlassSurface(
        modifier.size(size.dp).pressable(onClick = onClick, scaleTo = 0.88f),
        shape,
        tint = if (active) cs.primary.copy(alpha = 0.5f) else Color.Unspecified
    ) {
        Icon(icon, desc, tint = iconTint, modifier = Modifier.align(Alignment.Center).size((size * 0.5f).dp))
    }
}

@Composable
private fun animateColorAsStateCompat(target: Color) =
    androidx.compose.animation.animateColorAsState(target, tween(250), label = "c")

/** Диалог в стиле стекла с плавным появлением. */
@Composable
fun GlassDialog(onDismiss: () -> Unit, cancelable: Boolean = true, content: @Composable ColumnScope.() -> Unit) {
    val cs = MaterialTheme.colorScheme
    val glass = LocalGlass.current
    var shown by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { shown = true }
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            dismissOnBackPress = cancelable, dismissOnClickOutside = cancelable, usePlatformDefaultWidth = false
        )
    ) {
        AnimatedVisibility(shown, enter = fadeIn(tween(220)) + scaleIn(tween(300, easing = FastOutSlowInEasing), initialScale = 0.88f)) {
            val shape = RoundedCornerShape(32.dp)
            Box(
                Modifier.padding(horizontal = 24.dp).fillMaxWidth()
                    .clip(shape)
                    .background(cs.surface.copy(alpha = if (glass) 0.90f else 1f))
                    .background(Brush.verticalGradient(listOf(Color.White.copy(0.10f), Color.Transparent)))
                    .border(1.dp, Color.White.copy(alpha = 0.25f), shape)
            ) {
                Column(Modifier.padding(24.dp), content = content)
            }
        }
    }
}

/** Фон приложения: своя картинка (с размытием/затемнением), градиент темы или живые цветные «капли». */
@Composable
fun AppBackground(path: String?, blur: Float, dim: Float, dark: Boolean, glass: Boolean) {
    val cs = MaterialTheme.colorScheme
    val t = LocalThemeSpec.current
    Box(Modifier.fillMaxSize().background(cs.background)) {
        if (path != null && File(path).exists()) {
            AsyncImage(
                model = File(path),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
                    .graphicsLayer { scaleX = 1.12f; scaleY = 1.12f }
                    .blur(blur.dp, BlurredEdgeTreatment.Unbounded)
            )
            Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = dim)))
        } else {
            t.background2?.let { b2 ->
                Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(t.background), Color(b2)))))
            }
            if (glass) AmbientBlobs(dark, t)
        }
    }
}

@Composable
private fun AmbientBlobs(dark: Boolean, t: ThemeSpec) {
    val tr = rememberInfiniteTransition(label = "blobs")
    val p by tr.animateFloat(
        0f, 1f,
        infiniteRepeatable(tween(20000, easing = LinearEasing), RepeatMode.Reverse),
        label = "p"
    )
    val a = if (dark) 0.50f else 0.42f
    Canvas(Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        fun blob(c: Color, cx: Float, cy: Float, r: Float) {
            drawCircle(
                Brush.radialGradient(listOf(c, Color.Transparent), center = Offset(cx, cy), radius = r),
                radius = r, center = Offset(cx, cy)
            )
        }
        blob(Color(t.blob1).copy(a), w * (0.15f + 0.35f * p), h * (0.12f + 0.10f * p), w * 0.85f)
        blob(Color(t.blob2).copy(a * 0.8f), w * (0.95f - 0.40f * p), h * (0.45f + 0.10f * p), w * 0.80f)
        blob(Color(t.blob3).copy(a * 0.7f), w * (0.30f + 0.30f * p), h * (0.92f - 0.12f * p), w * 0.90f)
    }
}

/**
 * AnimatedVisibility без неявного ресивера. Внутри вложенных Box/Column компилятор иначе выбирает
 * ColumnScope.AnimatedVisibility и падает из-за @LayoutScopeMarker.
 */
@Composable
fun PlainAnimatedVisibility(
    visible: Boolean,
    modifier: Modifier = Modifier,
    enter: EnterTransition = fadeIn() + expandIn(),
    exit: ExitTransition = fadeOut() + shrinkOut(),
    content: @Composable AnimatedVisibilityScope.() -> Unit,
) {
    AnimatedVisibility(visible, modifier, enter, exit, content = content)
}
