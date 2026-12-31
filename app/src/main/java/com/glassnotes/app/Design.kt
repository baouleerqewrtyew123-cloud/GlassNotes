package com.glassnotes.app

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb

/**
 * Стиль интерфейса приложения.
 *  OLD           — прежний интерфейс Glass Notes (темы, классика, старый Liquid Glass).
 *  LIQUID_GLASS  — тёмное полупрозрачное стекло, живые цветные сферы, тонкий блик по кромке.
 *  FROSTED_GLASS — светлые молочные панели над мягким пастельным фоном.
 */
enum class UiStyle(
    val key: String,
    val label: String,
    val shortLabel: String,
    val description: String,
) {
    OLD(
        "old", "Старый интерфейс", "Старый",
        "Привычное оформление Glass Notes: прежние темы, классика и старый Liquid Glass.",
    ),
    LIQUID_GLASS(
        "liquid", "Liquid Glass", "Liquid Glass",
        "Тёмное полупрозрачное стекло, живые цветные сферы и тонкий блик по кромке.",
    ),
    FROSTED_GLASS(
        "frosted", "Frosted Glass", "Frosted Glass",
        "Светлые молочные панели над мягким пастельным фоном — воздушно и легко.",
    );

    companion object {
        fun fromKey(key: String?): UiStyle = entries.firstOrNull { it.key == key } ?: OLD
    }
}

/** Палитры для нового интерфейса (вдохновлены GlassAlarm). */
enum class GlassPalette(
    val key: String,
    val label: String,
    val primary: Long,
    val secondary: Long,
    val glow: Long,
    val onAccent: Long,
    val lightPrimary: Long,
    val lightSecondary: Long,
    val lightGlow: Long,
) {
    GLASS_DARK("glass", "Glass Dark", 0xFFA5B4FF, 0xFF7DD3FC, 0xFF5B6CFF, 0xFF0A0A1A, 0xFF4F5BD5, 0xFF3B82F6, 0xFF6366F1),
    CRIMSON("crimson", "Crimson", 0xFFFF6B81, 0xFFFFB3C1, 0xFFE11D48, 0xFFFFFFFF, 0xFFE11D48, 0xFFFB7185, 0xFFF43F5E),
    BLUE("blue", "Blue", 0xFF3B9EFF, 0xFF7DD3FC, 0xFF2563EB, 0xFF06101F, 0xFF2563EB, 0xFF0EA5E9, 0xFF3B82F6),
    VIOLET("violet", "Violet", 0xFFA78BFA, 0xFFE0C3FC, 0xFF7C3AED, 0xFF120A24, 0xFF7C3AED, 0xFFA855F7, 0xFF8B5CF6),
    EMERALD("emerald", "Emerald", 0xFF34D399, 0xFFA7F3D0, 0xFF059669, 0xFF04150E, 0xFF059669, 0xFF10B981, 0xFF10B981),
    ORANGE("orange", "Orange", 0xFFFB923C, 0xFFFDBA74, 0xFFEA580C, 0xFF1D0B02, 0xFFEA580C, 0xFFF97316, 0xFFFB923C),
    SOLAR("solar", "Solar", 0xFFFACC15, 0xFFFDE68A, 0xFFD97706, 0xFF1A1400, 0xFFD97706, 0xFFEAB308, 0xFFF59E0B),
    TEAL("teal", "Teal", 0xFF2DD4BF, 0xFF99F6E4, 0xFF0D9488, 0xFF031A17, 0xFF0D9488, 0xFF14B8A6, 0xFF14B8A6),
    ROSE("rose", "Rose", 0xFFF472B6, 0xFFFBCFE8, 0xFFDB2777, 0xFF250617, 0xFFDB2777, 0xFFEC4899, 0xFFF472B6),
    MINIMAL("minimal", "Minimal", 0xFFE5E7EB, 0xFFFFFFFF, 0xFF9CA3AF, 0xFF0B0B0F, 0xFF4B5563, 0xFF6B7280, 0xFF9CA3AF);

    companion object {
        fun fromKey(key: String?): GlassPalette = entries.firstOrNull { it.key == key } ?: CRIMSON
    }
}

/** Токены нового интерфейса — перенесены из GlassAlarm для единого стиля. */
data class GlassColors(
    val isGlass: Boolean,
    val isFrosted: Boolean,
    val isLight: Boolean,
    val bgTop: Color,
    val bgBottom: Color,
    val cardTop: Color,
    val cardBottom: Color,
    val cardBorderStrong: Color,
    val cardBorder: Color,
    val cardBorderSoft: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color,
    val accent: Color,
    val accentSecondary: Color,
    val glowA: Color,
    val glowB: Color,
    val glowC: Color,
    val onAccent: Color,
    val surface: Color,
    val surfaceHigh: Color,
    val fieldBg: Color,
    val fieldBorder: Color,
    val divider: Color,
    val success: Color,
    val danger: Color,
    val navBackground: Color,
    val navSelected: Color,
    val sheet: Color,
    val dialog: Color,
    val scrim: Color,
    val specular: Color,
    val shadow: Color,
)

val LocalUiStyle = compositionLocalOf { UiStyle.OLD }
val LocalGlassPalette = compositionLocalOf { GlassPalette.CRIMSON }
val LocalGlassColors = compositionLocalOf { buildGlassColors(UiStyle.OLD, GlassPalette.CRIMSON) }

fun palettePreview(palette: GlassPalette, style: UiStyle): Pair<Color, Color> =
    if (style == UiStyle.FROSTED_GLASS) {
        Color(palette.lightPrimary) to Color(palette.lightSecondary)
    } else {
        Color(palette.primary) to Color(palette.secondary)
    }

fun buildGlassColors(
    style: UiStyle,
    palette: GlassPalette,
    glassDepth: Float = 0.5f,
): GlassColors {
    val depth = 0.55f + glassDepth.coerceIn(0f, 1f) * 0.9f
    return when (style) {
        UiStyle.LIQUID_GLASS -> GlassColors(
            isGlass = true,
            isFrosted = false,
            isLight = false,
            bgTop = Color(0xFF070A16),
            bgBottom = Color(0xFF04050B),
            cardTop = Color(0xFFB9CAFF).copy(alpha = 0.105f * depth),
            cardBottom = Color(0xFF9FB4FF).copy(alpha = 0.038f * depth),
            cardBorderStrong = Color.White.copy(alpha = 0.34f),
            cardBorder = Color.White.copy(alpha = 0.13f),
            cardBorderSoft = Color.White.copy(alpha = 0.035f),
            textPrimary = Color(0xFFF8FAFF),
            textSecondary = Color(0xFFC6D0E8),
            textTertiary = Color(0xFF8D99B8),
            accent = Color(palette.primary),
            accentSecondary = Color(palette.secondary),
            glowA = Color(palette.glow),
            glowB = Color(palette.secondary),
            glowC = Color(palette.primary),
            onAccent = Color(palette.onAccent),
            surface = Color.White.copy(alpha = 0.065f * depth),
            surfaceHigh = Color.White.copy(alpha = 0.11f * depth),
            fieldBg = Color.White.copy(alpha = 0.055f * depth),
            fieldBorder = Color.White.copy(alpha = 0.13f),
            divider = Color.White.copy(alpha = 0.07f),
            success = Color(0xFF34D399),
            danger = Color(0xFFFF5D7A),
            navBackground = Color(0xFF0E1226).copy(alpha = 0.58f),
            navSelected = Color.White.copy(alpha = 0.12f),
            sheet = Color(0xFF0B0F1F),
            dialog = Color(0xFF10152A),
            scrim = Color.Black,
            specular = Color.White,
            shadow = Color.Black,
        )
        UiStyle.FROSTED_GLASS -> GlassColors(
            isGlass = true,
            isFrosted = true,
            isLight = true,
            bgTop = Color(0xFFF3F6FD),
            bgBottom = Color(0xFFDCE4F4),
            cardTop = Color.White.copy(alpha = (0.68f * depth).coerceAtMost(0.94f)),
            cardBottom = Color.White.copy(alpha = (0.36f * depth).coerceAtMost(0.82f)),
            cardBorderStrong = Color.White.copy(alpha = 0.98f),
            cardBorder = Color.White.copy(alpha = 0.72f),
            cardBorderSoft = Color.White.copy(alpha = 0.28f),
            textPrimary = Color(0xFF0F1320),
            textSecondary = Color(0xFF4B556B),
            textTertiary = Color(0xFF8792A8),
            accent = Color(palette.lightPrimary),
            accentSecondary = Color(palette.lightSecondary),
            glowA = Color(palette.lightGlow),
            glowB = Color(palette.lightSecondary),
            glowC = Color(palette.primary),
            onAccent = Color.White,
            surface = Color.White.copy(alpha = (0.50f * depth).coerceAtMost(0.85f)),
            surfaceHigh = Color.White.copy(alpha = (0.72f * depth).coerceAtMost(0.95f)),
            fieldBg = Color.White.copy(alpha = (0.56f * depth).coerceAtMost(0.9f)),
            fieldBorder = Color.White.copy(alpha = 0.90f),
            divider = Color(0xFF0F1320).copy(alpha = 0.08f),
            success = Color(0xFF059669),
            danger = Color(0xFFE11D48),
            navBackground = Color.White.copy(alpha = (0.62f * depth).coerceAtMost(0.9f)),
            navSelected = Color.White.copy(alpha = 0.88f),
            sheet = Color(0xFFF6F8FD),
            dialog = Color(0xFFF8FAFF),
            scrim = Color(0xFFE7EDF9),
            specular = Color.White,
            shadow = Color(0xFF1B2A4A),
        )
        UiStyle.OLD -> GlassColors(
            isGlass = false,
            isFrosted = false,
            isLight = false,
            bgTop = Color(0xFF08080D),
            bgBottom = Color(0xFF050508),
            cardTop = Color(0xFF15151B),
            cardBottom = Color(0xFF101015),
            cardBorderStrong = Color.White.copy(alpha = 0.13f),
            cardBorder = Color.White.copy(alpha = 0.055f),
            cardBorderSoft = Color.White.copy(alpha = 0.02f),
            textPrimary = Color(0xFFF5F5F7),
            textSecondary = Color(0xFFA2A2AE),
            textTertiary = Color(0xFF6B6B76),
            accent = Color(palette.primary),
            accentSecondary = Color(palette.secondary),
            glowA = Color(palette.glow),
            glowB = Color(palette.secondary),
            glowC = Color(palette.primary),
            onAccent = Color(palette.onAccent),
            surface = Color(0xFF1A1A21),
            surfaceHigh = Color(0xFF23232C),
            fieldBg = Color(0xFF17171D),
            fieldBorder = Color.White.copy(alpha = 0.09f),
            divider = Color.White.copy(alpha = 0.06f),
            success = Color(0xFF34D399),
            danger = Color(0xFFFF4D6D),
            navBackground = Color(0xFF0C0C11),
            navSelected = Color.White.copy(alpha = 0.09f),
            sheet = Color(0xFF111116),
            dialog = Color(0xFF17171D),
            scrim = Color.Black,
            specular = Color.White,
            shadow = Color.Black,
        )
    }
}

fun GlassColors.toScheme(): ColorScheme {
    fun scheme(
        primary: Color, onPrimary: Color, primaryContainer: Color, onPrimaryContainer: Color,
        secondary: Color, onSecondary: Color, background: Color, onBackground: Color,
        surface: Color, onSurface: Color, surfaceVariant: Color, onSurfaceVariant: Color,
        outline: Color, outlineVariant: Color, error: Color, onError: Color,
    ): ColorScheme = if (isLight) {
        lightColorScheme(
            primary = primary, onPrimary = onPrimary,
            primaryContainer = primaryContainer, onPrimaryContainer = onPrimaryContainer,
            secondary = secondary, onSecondary = onSecondary,
            background = background, onBackground = onBackground,
            surface = surface, onSurface = onSurface,
            surfaceVariant = surfaceVariant, onSurfaceVariant = onSurfaceVariant,
            outline = outline, outlineVariant = outlineVariant,
            error = error, onError = onError,
        )
    } else {
        darkColorScheme(
            primary = primary, onPrimary = onPrimary,
            primaryContainer = primaryContainer, onPrimaryContainer = onPrimaryContainer,
            secondary = secondary, onSecondary = onSecondary,
            background = background, onBackground = onBackground,
            surface = surface, onSurface = onSurface,
            surfaceVariant = surfaceVariant, onSurfaceVariant = onSurfaceVariant,
            outline = outline, outlineVariant = outlineVariant,
            error = error, onError = onError,
        )
    }
    return scheme(
        primary = accent,
        onPrimary = onAccent,
        primaryContainer = accent.copy(alpha = 0.16f),
        onPrimaryContainer = textPrimary,
        secondary = accentSecondary,
        onSecondary = onAccent,
        background = bgTop,
        onBackground = textPrimary,
        surface = sheet,
        onSurface = textPrimary,
        surfaceVariant = surfaceHigh,
        onSurfaceVariant = textSecondary,
        outline = cardBorder,
        outlineVariant = divider,
        error = danger,
        onError = Color.White,
    )
}

/**
 * Описание темы для старого кода (LocalThemeSpec), когда активен новый интерфейс.
 * Держит скругления, цвета и «стеклянность» согласованными с GlassColors.
 */
fun glassThemeSpec(style: UiStyle, palette: GlassPalette): ThemeSpec {
    val c = buildGlassColors(style, palette)
    val id = if (style == UiStyle.FROSTED_GLASS) "ui_frosted" else "ui_liquid"
    return ThemeSpec(
        id = id,
        name = style.label,
        dark = !c.isLight,
        glass = true,
        primary = c.accent.toArgb(),
        background = c.bgTop.toArgb(),
        background2 = c.bgBottom.toArgb(),
        surface = c.sheet.toArgb(),
        onSurface = c.textPrimary.toArgb(),
        blob1 = c.glowA.toArgb(),
        blob2 = c.glowB.toArgb(),
        blob3 = c.glowC.toArgb(),
        glassStrength = 1f,
        corner = 28,
        adaptive = false,
    )
}
