package com.glassnotes.app

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Backspace
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.max
import kotlin.math.min

private enum class PwPhase { INPUT, BUSY, SUCCESS, ERROR }

private val Green = Color(0xFF39D98A)
private val Red = Color(0xFFFF5A67)

/**
 * Полноэкранный ввод пароля. Режим (цифровая клавиатура / текст), фон, размытие и затемнение — из настроек.
 * [verify] возвращает true, если пароль принят; экран сам играет анимацию успеха или «тряску» при ошибке.
 * [askConfirm] — режим создания пароля (ввод + повтор, минимум [minLen] символов).
 */
@Composable
fun PasswordScreen(
    title: String,
    askConfirm: Boolean,
    minLen: Int,
    st: Settings,
    verify: suspend (String) -> Boolean,
    onSuccess: () -> Unit,
    onCancel: () -> Unit,
    hint: String? = null,
) {
    val dark = LocalDark.current
    val glass = LocalGlass.current
    val cs = MaterialTheme.colorScheme
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current

    var usePin by remember { mutableStateOf(st.pinMode) }
    var input by remember { mutableStateOf("") }
    var first by remember { mutableStateOf<String?>(null) }
    var phase by remember { mutableStateOf(PwPhase.INPUT) }
    var message by remember { mutableStateOf<String?>(null) }
    var showText by remember { mutableStateOf(false) }
    val shake = remember { Animatable(0f) }
    val pop = remember { Animatable(0f) }
    val ripple = remember { Animatable(0f) }
    val fr = remember { FocusRequester() }

    val fg = if (st.lockBgPath != null || dark) Color.White else cs.onSurface
    val creating = askConfirm && first == null
    val required = if (creating) max(1, minLen) else 1
    val canSubmit = input.length >= required && phase == PwPhase.INPUT
    val unit = if (usePin) "цифр" else "символов"
    val stepTitle = if (askConfirm && first != null) "Повторите пароль" else title

    BackHandler { if (phase != PwPhase.SUCCESS) onCancel() }
    LaunchedEffect(usePin) { if (!usePin) runCatching { fr.requestFocus() } }

    suspend fun fail(msg: String, resetFirst: Boolean) {
        phase = PwPhase.ERROR
        message = msg
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        for (t in listOf(-28f, 24f, -18f, 12f, -6f, 0f)) shake.animateTo(t, tween(55))
        delay(120)
        input = ""
        if (resetFirst) first = null
        phase = PwPhase.INPUT
    }

    fun submit() {
        if (!canSubmit) return
        val value = input
        if (askConfirm && first == null) {
            first = value; input = ""; message = null
            return
        }
        scope.launch {
            if (askConfirm && first != value) {
                fail("Пароли не совпадают", resetFirst = true)
                return@launch
            }
            phase = PwPhase.BUSY
            val ok = verify(value)
            if (ok) {
                phase = PwPhase.SUCCESS
                message = null
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                launch { ripple.animateTo(1f, tween(800)) }
                pop.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = 260f))
                delay(550)
                onSuccess()
            } else {
                fail("Неверный пароль", resetFirst = false)
            }
        }
    }

    val ring by animateColorAsState(
        when (phase) { PwPhase.SUCCESS -> Green; PwPhase.ERROR -> Red; else -> Color.White.copy(alpha = 0.35f) },
        tween(250), label = "ring"
    )

    Box(Modifier.fillMaxSize()) {
        AppBackground(st.lockBgPath, st.lockBlur, st.lockDim, dark, glass)

        Column(
            Modifier.fillMaxSize().systemBarsPadding().imePadding().padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.weight(0.5f))

            // аватарка + кольцо, пульсация и «волна» при успехе
            Box(
                Modifier.size(104.dp)
                    .drawBehind {
                        val r = size.minDimension / 2f
                        drawCircle(ring, radius = r, style = Stroke(3.dp.toPx()))
                        if (ripple.value > 0f) {
                            drawCircle(
                                Green.copy(alpha = (1f - ripple.value).coerceIn(0f, 1f) * 0.7f),
                                radius = r * (1f + ripple.value * 1.1f), style = Stroke(4.dp.toPx())
                            )
                        }
                    }
                    .scale(1f + 0.12f * pop.value.coerceAtMost(1.4f)),
                contentAlignment = Alignment.Center
            ) {
                Avatar(st.avatarPath, st.profileName, 92.dp)
                Box(Modifier.align(Alignment.BottomEnd)) {
                    PlainAnimatedVisibility(
                        phase == PwPhase.SUCCESS,
                        enter = scaleIn(spring<Float>(dampingRatio = 0.4f, stiffness = 300f)) + fadeIn(), exit = scaleOut() + fadeOut()
                    ) {
                        Box(Modifier.size(34.dp).clip(CircleShape).background(Green), contentAlignment = Alignment.Center) {
                            Icon(Icons.Outlined.Check, null, tint = Color.White, modifier = Modifier.size(22.dp))
                        }
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            Text(
                st.profileName.ifBlank { "Защищённая заметка" },
                color = fg, fontSize = 22.sp, fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(6.dp))
            AnimatedContent(stepTitle, transitionSpec = { fadeIn(tween(250)) togetherWith fadeOut(tween(150)) }, label = "title") { t ->
                Text(t, color = fg.copy(alpha = 0.75f), fontSize = 15.sp)
            }
            Box(Modifier.height(24.dp), contentAlignment = Alignment.Center) {
                val msg = message ?: when {
                    creating -> "Минимум $minLen $unit"
                    else -> hint
                }
                if (msg != null) Text(msg, color = if (phase == PwPhase.ERROR) Red else fg.copy(alpha = 0.55f), fontSize = 13.sp, textAlign = TextAlign.Center)
            }

            Spacer(Modifier.height(10.dp))

            Box(Modifier.offset { IntOffset(shake.value.dp.roundToPx(), 0) }) {
                if (usePin) {
                    val base = when {
                        creating -> minLen
                        first != null -> first!!.length
                        else -> 4
                    }
                    PinDots(input.length, base, phase, fg)
                } else {
                    GlassSurface(Modifier.fillMaxWidth().height(60.dp), CircleShape, strong = true) {
                        Row(Modifier.padding(start = 22.dp, end = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                            BasicTextField(
                                value = input, onValueChange = { if (phase == PwPhase.INPUT) input = it },
                                singleLine = true,
                                textStyle = TextStyle(color = cs.onSurface, fontSize = 18.sp),
                                cursorBrush = SolidColor(cs.primary),
                                visualTransformation = if (showText) VisualTransformation.None else PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                                keyboardActions = KeyboardActions(onDone = { submit() }),
                                modifier = Modifier.weight(1f).focusRequester(fr)
                            )
                            IconButton({ showText = !showText }) {
                                Icon(if (showText) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility, "Показать", tint = cs.onSurface)
                            }
                        }
                    }
                }
            }

            // кнопка подтверждения / индикатор
            Box(Modifier.height(84.dp).fillMaxWidth(), contentAlignment = Alignment.Center) {
                PlainAnimatedVisibility(visible = canSubmit, enter = scaleIn(spring<Float>(dampingRatio = 0.55f, stiffness = 400f)) + fadeIn(), exit = scaleOut() + fadeOut()) {
                    GlassSurface(
                        Modifier.size(58.dp).pressable(onClick = { submit() }, scaleTo = 0.88f),
                        CircleShape, tint = cs.primary, strong = true
                    ) { Icon(Icons.Outlined.Check, "Подтвердить", tint = cs.onSurface, modifier = Modifier.align(Alignment.Center).size(28.dp)) }
                }
                if (phase == PwPhase.BUSY) CircularProgressIndicator(Modifier.size(30.dp), color = fg, strokeWidth = 2.5.dp)
            }

            if (usePin) {
                Keypad(
                    fg = fg, enabled = phase == PwPhase.INPUT,
                    onDigit = {
                        if (phase == PwPhase.INPUT && input.length < 64) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            input += it; message = null
                        }
                    },
                    onBackspace = { if (phase == PwPhase.INPUT && input.isNotEmpty()) input = input.dropLast(1) },
                    onClear = { if (phase == PwPhase.INPUT) input = "" },
                    onCancel = { if (phase != PwPhase.SUCCESS) onCancel() },
                )
                Spacer(Modifier.height(8.dp))
            } else {
                Spacer(Modifier.weight(1f))
                TextButton({ if (phase != PwPhase.SUCCESS) onCancel() }) { Text("Отмена", color = fg.copy(alpha = 0.8f)) }
            }

            // при вводе уже существующего пароля можно переключить способ ввода
            if (!askConfirm) {
                TextButton({ usePin = !usePin; input = ""; message = null }) {
                    Text(if (usePin) "Ввести пароль текстом" else "Цифровая клавиатура", color = fg.copy(alpha = 0.7f), fontSize = 13.sp)
                }
            }
            if (usePin) Spacer(Modifier.weight(0.1f))
        }
    }
}

@Composable
private fun PinDots(count: Int, base: Int, phase: PwPhase, fg: Color) {
    val slots = min(max(count, base), 12)
    val dot = if (slots > 8) 13.dp else 16.dp
    val gap = if (slots > 8) 10.dp else 20.dp
    Row(horizontalArrangement = Arrangement.spacedBy(gap), modifier = Modifier.height(24.dp), verticalAlignment = Alignment.CenterVertically) {
        repeat(slots) { i ->
            val filled = i < count
            val s by animateFloatAsState(if (filled) 1f else 0.6f, spring(dampingRatio = 0.4f, stiffness = 600f), label = "dot")
            val color by animateColorAsState(
                when {
                    phase == PwPhase.ERROR -> Red
                    phase == PwPhase.SUCCESS -> Green
                    filled -> fg
                    else -> fg.copy(alpha = 0.28f)
                }, tween(200), label = "dotc"
            )
            val bounce = remember { Animatable(1f) }
            LaunchedEffect(phase) {
                if (phase == PwPhase.SUCCESS) {
                    delay(i * 70L)
                    bounce.animateTo(1.6f, tween(130))
                    bounce.animateTo(1f, spring(Spring.DampingRatioMediumBouncy))
                }
            }
            Box(Modifier.size(dot).scale(s * bounce.value).clip(CircleShape).background(color))
        }
    }
}

@Composable
private fun Keypad(
    fg: Color, enabled: Boolean,
    onDigit: (Char) -> Unit, onBackspace: () -> Unit, onClear: () -> Unit, onCancel: () -> Unit,
) {
    val a by animateFloatAsState(if (enabled) 1f else 0.45f, tween(200), label = "kp")
    Column(Modifier.graphicsLayer { alpha = a }, verticalArrangement = Arrangement.spacedBy(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        listOf("123", "456", "789").forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(28.dp)) {
                row.forEach { ch -> Key(ch.toString(), fg) { onDigit(ch) } }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(28.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(76.dp).clip(CircleShape).pressable(onClick = onCancel, scaleTo = 0.9f), contentAlignment = Alignment.Center) {
                Text("ОТМЕНА", color = fg.copy(alpha = 0.7f), fontSize = 13.sp, fontWeight = FontWeight.Medium)
            }
            Key("0", fg) { onDigit('0') }
            Box(
                Modifier.size(76.dp).clip(CircleShape).pressable(onClick = onBackspace, onLongClick = onClear, scaleTo = 0.85f),
                contentAlignment = Alignment.Center
            ) { Icon(Icons.Outlined.Backspace, "Стереть", tint = fg.copy(alpha = 0.85f), modifier = Modifier.size(28.dp)) }
        }
    }
}

@Composable
private fun Key(label: String, fg: Color, onClick: () -> Unit) {
    GlassSurface(Modifier.size(76.dp).pressable(onClick = onClick, scaleTo = 0.86f), CircleShape) {
        Text(label, Modifier.align(Alignment.Center), color = if (LocalGlass.current) fg else MaterialTheme.colorScheme.onSurface, fontSize = 32.sp, fontWeight = FontWeight.Light)
    }
}
