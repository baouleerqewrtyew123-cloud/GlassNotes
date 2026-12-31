package com.glassnotes.app

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import org.json.JSONObject

val LocalGlass = compositionLocalOf { true }
val LocalDark = compositionLocalOf { true }

/** Шрифт, выбранный пользователем (null — системный). */
val LocalAppFont = compositionLocalOf<FontFamily?> { null }

// ---------------------------------------------------------------- описание темы

/**
 * Полное описание темы. Цвета — ARGB-Int.
 * [adaptive] — встроенные «Liquid Glass» и «Классика»: следуют режиму Системная/Светлая/Тёмная
 * и используют оригинальную палитру приложения.
 */
data class ThemeSpec(
    val id: String,
    val name: String,
    val dark: Boolean,
    val glass: Boolean,
    val primary: Int,
    val background: Int,
    val background2: Int? = null,   // второй цвет вертикального градиента фона
    val surface: Int,
    val onSurface: Int,
    val blob1: Int = 0xFF5B6CFF.toInt(),
    val blob2: Int = 0xFFFF5FA2.toInt(),
    val blob3: Int = 0xFF2EE6C5.toInt(),
    val glassStrength: Float = 1f,  // 0.4..1.6 — «густота» стекла
    val corner: Int = 22,           // скругление карточек, dp
    val adaptive: Boolean = false,
)

private fun c(v: Long): Int = v.toInt()

val GlassDarkTheme = ThemeSpec(
    id = "glass", name = "Liquid Glass", dark = true, glass = true,
    primary = c(0xFF9DB8FF), background = c(0xFF0B0E16), surface = c(0xFF14171F), onSurface = c(0xFFEDEFF7),
    adaptive = true
)
val GlassLightTheme = GlassDarkTheme.copy(
    dark = false,
    primary = c(0xFF3B4BD8), background = c(0xFFF2F4FB), surface = c(0xFFFFFFFF), onSurface = c(0xFF14161F)
)
val ClassicDarkTheme = GlassDarkTheme.copy(id = "classic", name = "Классика", glass = false)
val ClassicLightTheme = GlassLightTheme.copy(id = "classic", name = "Классика", glass = false)

/** Готовые темы, которые можно выбрать или скопировать и изменить. */
val PresetThemes: List<ThemeSpec> = listOf(
    ThemeSpec(
        "ocean", "Океан", dark = true, glass = true,
        primary = c(0xFF4FC3F7), background = c(0xFF06141F), background2 = c(0xFF0B2A3D),
        surface = c(0xFF0E2233), onSurface = c(0xFFE8F6FF),
        blob1 = c(0xFF0288D1), blob2 = c(0xFF26C6DA), blob3 = c(0xFF5C6BC0)
    ),
    ThemeSpec(
        "sunset", "Закат", dark = true, glass = true,
        primary = c(0xFFFF8A65), background = c(0xFF1A0E1F), background2 = c(0xFF2D1230),
        surface = c(0xFF241328), onSurface = c(0xFFFFEEF2),
        blob1 = c(0xFFFF5F6D), blob2 = c(0xFFFFC371), blob3 = c(0xFF9B5DE5)
    ),
    ThemeSpec(
        "paper", "Бумага", dark = false, glass = false,
        primary = c(0xFF8D6E3F), background = c(0xFFF7F1E6), surface = c(0xFFFFFBF2), onSurface = c(0xFF2B241A),
        corner = 14
    ),
    ThemeSpec(
        "amoled", "AMOLED", dark = true, glass = false,
        primary = c(0xFFBB86FC), background = c(0xFF000000), surface = c(0xFF121212), onSurface = c(0xFFEDEDED),
        corner = 18
    ),
)

val LocalThemeSpec = compositionLocalOf { GlassDarkTheme }

fun ThemeSpec.toJson(): JSONObject = JSONObject()
    .put("id", id).put("name", name).put("dark", dark).put("glass", glass)
    .put("primary", primary).put("bg", background).put("surface", surface).put("on", onSurface)
    .put("b1", blob1).put("b2", blob2).put("b3", blob3)
    .put("strength", glassStrength.toDouble()).put("corner", corner)
    .also { o -> background2?.let { o.put("bg2", it) } }

fun themeFromJson(o: JSONObject): ThemeSpec = ThemeSpec(
    id = o.getString("id"),
    name = o.optString("name", "Тема"),
    dark = o.optBoolean("dark", true),
    glass = o.optBoolean("glass", true),
    primary = o.optInt("primary", GlassDarkTheme.primary),
    background = o.optInt("bg", GlassDarkTheme.background),
    background2 = if (o.has("bg2")) o.getInt("bg2") else null,
    surface = o.optInt("surface", GlassDarkTheme.surface),
    onSurface = o.optInt("on", GlassDarkTheme.onSurface),
    blob1 = o.optInt("b1", GlassDarkTheme.blob1),
    blob2 = o.optInt("b2", GlassDarkTheme.blob2),
    blob3 = o.optInt("b3", GlassDarkTheme.blob3),
    glassStrength = o.optDouble("strength", 1.0).toFloat().coerceIn(0.4f, 1.6f),
    corner = o.optInt("corner", 22).coerceIn(4, 40),
)

/** Выбор темы по настройкам. */
fun resolveTheme(st: Settings, systemDark: Boolean): ThemeSpec {
    val dark = when (st.theme) {
        1 -> false
        2 -> true
        else -> systemDark
    }
    st.themes.firstOrNull { it.id == st.themeId }?.let { return it }
    PresetThemes.firstOrNull { it.id == st.themeId }?.let { return it }
    return if (st.themeId == "classic") (if (dark) ClassicDarkTheme else ClassicLightTheme)
    else (if (dark) GlassDarkTheme else GlassLightTheme)
}

// ---------------------------------------------------------------- цветовые схемы

private val DarkScheme = darkColorScheme(
    primary = Color(0xFF9DB8FF),
    onPrimary = Color(0xFF0B1B4D),
    background = Color(0xFF0B0E16),
    surface = Color(0xFF14171F),
    onSurface = Color(0xFFEDEFF7),
    onSurfaceVariant = Color(0xFFB4B9C9),
    surfaceContainerHigh = Color(0xFF222633),
    outlineVariant = Color(0xFF3A3F50),
)

private val LightScheme = lightColorScheme(
    primary = Color(0xFF3B4BD8),
    onPrimary = Color.White,
    background = Color(0xFFF2F4FB),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF14161F),
    onSurfaceVariant = Color(0xFF515669),
    surfaceContainerHigh = Color(0xFFE8EBF5),
    outlineVariant = Color(0xFFC6CAD9),
)

fun ThemeSpec.toScheme(): ColorScheme {
    if (adaptive) return if (dark) DarkScheme else LightScheme
    val bg = Color(background)
    val sf = Color(surface)
    val on = Color(onSurface)
    val pr = Color(primary)
    val onPr = if (pr.luminance() > 0.5f) Color(0xFF101010) else Color.White
    val base = if (dark) darkColorScheme() else lightColorScheme()
    return base.copy(
        primary = pr, onPrimary = onPr,
        primaryContainer = lerp(sf, pr, 0.35f), onPrimaryContainer = on,
        secondary = pr, onSecondary = onPr,
        secondaryContainer = lerp(sf, pr, 0.28f), onSecondaryContainer = on,
        background = bg, onBackground = on,
        surface = sf, onSurface = on,
        surfaceVariant = lerp(sf, on, 0.10f), onSurfaceVariant = lerp(sf, on, 0.72f),
        surfaceTint = pr,
        surfaceContainerLowest = lerp(sf, bg, 0.5f),
        surfaceContainerLow = lerp(sf, on, 0.03f),
        surfaceContainer = lerp(sf, on, 0.06f),
        surfaceContainerHigh = lerp(sf, on, 0.09f),
        surfaceContainerHighest = lerp(sf, on, 0.12f),
        outline = lerp(sf, on, 0.5f), outlineVariant = lerp(sf, on, 0.2f),
    )
}

private fun Typography.withFont(f: FontFamily?): Typography {
    if (f == null) return this
    fun TextStyle.ff() = copy(fontFamily = f)
    return Typography(
        displayLarge = displayLarge.ff(), displayMedium = displayMedium.ff(), displaySmall = displaySmall.ff(),
        headlineLarge = headlineLarge.ff(), headlineMedium = headlineMedium.ff(), headlineSmall = headlineSmall.ff(),
        titleLarge = titleLarge.ff(), titleMedium = titleMedium.ff(), titleSmall = titleSmall.ff(),
        bodyLarge = bodyLarge.ff(), bodyMedium = bodyMedium.ff(), bodySmall = bodySmall.ff(),
        labelLarge = labelLarge.ff(), labelMedium = labelMedium.ff(), labelSmall = labelSmall.ff(),
    )
}

@Composable
fun GlassNotesTheme(
    spec: ThemeSpec,
    font: FontFamily? = null,
    uiStyle: UiStyle = UiStyle.OLD,
    glassPalette: GlassPalette = GlassPalette.CRIMSON,
    glassColors: GlassColors = buildGlassColors(uiStyle, glassPalette),
    content: @Composable () -> Unit,
) {
    val scheme = if (uiStyle == UiStyle.OLD) spec.toScheme() else glassColors.toScheme()
    CompositionLocalProvider(
        LocalGlass provides if (uiStyle == UiStyle.OLD) spec.glass else true,
        LocalDark provides spec.dark,
        LocalThemeSpec provides spec,
        LocalAppFont provides font,
        LocalUiStyle provides uiStyle,
        LocalGlassPalette provides glassPalette,
        LocalGlassColors provides glassColors,
    ) {
        MaterialTheme(colorScheme = scheme, typography = Typography().withFont(font), content = content)
    }
}

// ---------------------------------------------------------------- цвета заметок

class NoteColor(val name: String, val light: Color, val dark: Color)

val NoteColors = listOf(
    NoteColor("Коралл", Color(0xFFFAAFA8), Color(0xFF77172E)),
    NoteColor("Персик", Color(0xFFF39F76), Color(0xFF692B17)),
    NoteColor("Песок", Color(0xFFFFF8B8), Color(0xFF7C4A03)),
    NoteColor("Мята", Color(0xFFE2F6D3), Color(0xFF264D3B)),
    NoteColor("Бирюза", Color(0xFFB4DDD3), Color(0xFF0C625D)),
    NoteColor("Небо", Color(0xFFD4E4ED), Color(0xFF256377)),
    NoteColor("Синий", Color(0xFFAECCDC), Color(0xFF284255)),
    NoteColor("Сирень", Color(0xFFD3BFDB), Color(0xFF472E5B)),
    NoteColor("Роза", Color(0xFFF6E2DD), Color(0xFF6C394F)),
    NoteColor("Графит", Color(0xFFE9E3D4), Color(0xFF4B443A)),
)

fun noteColorOf(idx: Int?, dark: Boolean): Color? =
    idx?.let { NoteColors.getOrNull(it) }?.let { if (dark) it.dark else it.light }
