package com.sysdesign.app.ui.theme

import android.provider.Settings
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.sysdesign.app.data.model.ThemeMode
import com.sysdesign.app.data.model.Topic

// Organic notebook & pastel bento palette inspired by UI Design references:
// airy dot-grid paper, soft pastel surfaces, cobalt blue & deep emerald CTAs.
object Palette {
    // Dark surfaces (calm midnight slate — matches UI Design dark mode)
    val Navy = Color(0xFF11161F)
    val NavyRaised = Color(0xFF181F2C)
    val NavyElevated = Color(0xFF202938)
    val NavyLine = Color(0xFF273245)

    // Light surfaces (crisp bright paper — matches UI Design light mode)
    val Paper = Color(0xFFF6F8FB)
    val PaperRaised = Color(0xFFFFFFFF)
    val PaperMuted = Color(0xFFEEF2F7)
    val PaperLine = Color(0xFFE3E8F0)

    // Signature accents
    val Cobalt = Color(0xFF2563EB)
    val CobaltLight = Color(0xFF6094FF)
    val Emerald = Color(0xFF0F9478)
    val EmeraldLight = Color(0xFF34D399)

    // Semantic & topic colors (natural, balanced saturation)
    val Cyan = Color(0xFF2563EB)
    val Ember = Color(0xFFF58220)
    val EmberDeep = Color(0xFFC85A0A)
    val Mint = Color(0xFF16A34A)
    val MintDeep = Color(0xFF15803D)
    val Coral = Color(0xFFEF4444)
    val CoralDeep = Color(0xFFDC2626)
    val Violet = Color(0xFF7C5CFA)
    val VioletDeep = Color(0xFF6242E8)
    val Ice = Color(0xFF0EA5E9)
    val IceDeep = Color(0xFF0284C7)

    val Ink = Color(0xFF141923)
    val Slate = Color(0xFF647084)
    val Mist = Color(0xFF94A3B8)
}

@Immutable
data class BentoStyle(
    val container: Color,
    val border: Color,
    val accent: Color,
)

@Immutable
data class ExtraColors(
    val grid: Color,
    val dot: Color,
    val correct: Color,
    val correctContainer: Color,
    val wrong: Color,
    val wrongContainer: Color,
    val flame: Color,
    val flameContainer: Color,
    val freeze: Color,
    val muted: Color,
    val barMuted: Color,
    val tealCta: Color,
    val bentoMint: BentoStyle,
    val bentoTeal: BentoStyle,
    val bentoBlue: BentoStyle,
    val bentoYellow: BentoStyle,
    val bentoLavender: BentoStyle,
    val bentoSky: BentoStyle,
    val bentoRose: BentoStyle,
    val isDark: Boolean,
)

private val LightExtra = ExtraColors(
    grid = Color(0xFFE5EAF2),
    dot = Color(0xFFD5DCE6),
    correct = Color(0xFF16A34A),
    correctContainer = Color(0xFFE6F9EE),
    wrong = Color(0xFFDC2626),
    wrongContainer = Color(0xFFFEECEC),
    flame = Color(0xFFE06612),
    flameContainer = Color(0xFFFFF1E5),
    freeze = Color(0xFF0284C7),
    muted = Palette.Slate,
    barMuted = Color(0xFFB4CBFA),
    tealCta = Color(0xFF0E8F76),
    bentoMint = BentoStyle(Color(0xFFE4FAEE), Color(0xFFC5EED8), Color(0xFF16A34A)),
    bentoTeal = BentoStyle(Color(0xFFDDF6F1), Color(0xFFBBEAE1), Color(0xFF0E8F76)),
    bentoBlue = BentoStyle(Color(0xFFE8F0FF), Color(0xFFCEDFFF), Color(0xFF2563EB)),
    bentoYellow = BentoStyle(Color(0xFFFEF7DC), Color(0xFFF6E7B0), Color(0xFFB87503)),
    bentoLavender = BentoStyle(Color(0xFFF1E9FF), Color(0xFFDFCEFF), Color(0xFF6D4AFF)),
    bentoSky = BentoStyle(Color(0xFFE3F3FC), Color(0xFFC4E4F8), Color(0xFF0284C7)),
    bentoRose = BentoStyle(Color(0xFFFDECF2), Color(0xFFF7D1DF), Color(0xFFDB2777)),
    isDark = false,
)

private val DarkExtra = ExtraColors(
    grid = Color(0xFF253042),
    dot = Color(0xFF263143),
    correct = Color(0xFF34D399),
    correctContainer = Color(0xFF132D24),
    wrong = Color(0xFFF87171),
    wrongContainer = Color(0xFF381C21),
    flame = Color(0xFFFB923C),
    flameContainer = Color(0xFF382415),
    freeze = Color(0xFF38BDF8),
    muted = Palette.Mist,
    barMuted = Color(0xFF2A3C5E),
    tealCta = Color(0xFF149F84),
    bentoMint = BentoStyle(Color(0xFF132A22), Color(0xFF1E4436), Color(0xFF34D399)),
    bentoTeal = BentoStyle(Color(0xFF122929), Color(0xFF1D4343), Color(0xFF2DD4BF)),
    bentoBlue = BentoStyle(Color(0xFF15223B), Color(0xFF233961), Color(0xFF6094FF)),
    bentoYellow = BentoStyle(Color(0xFF2A2414), Color(0xFF453B1F), Color(0xFFFBBF24)),
    bentoLavender = BentoStyle(Color(0xFF211A36), Color(0xFF362A59), Color(0xFFA78BFA)),
    bentoSky = BentoStyle(Color(0xFF122536), Color(0xFF1E3D58), Color(0xFF38BDF8)),
    bentoRose = BentoStyle(Color(0xFF2D1923), Color(0xFF4B283A), Color(0xFFF472B6)),
    isDark = true,
)

val LocalExtraColors = staticCompositionLocalOf { LightExtra }

/** True when the user turned off system animations: we skip confetti and long motion. */
val LocalReduceMotion = staticCompositionLocalOf { false }

/** Graphic/stroke accent color for a topic. */
fun Topic.color(): Color = when (this) {
    Topic.DATABASES -> Palette.Cobalt
    Topic.INFRASTRUCTURE -> Palette.Violet
    Topic.APIS -> Palette.Ember
    Topic.THEORY -> Palette.Mint
    Topic.PRODUCT -> Palette.Ice
}

/** High-contrast foreground color for text/icons representing this topic in the active theme. */
@Composable
fun Topic.inkColor(): Color {
    val dark = LocalExtraColors.current.isDark
    return when (this) {
        Topic.DATABASES -> if (dark) Palette.CobaltLight else Palette.Cobalt
        Topic.INFRASTRUCTURE -> if (dark) Color(0xFFA78BFA) else Palette.VioletDeep
        Topic.APIS -> if (dark) Color(0xFFFB923C) else Palette.EmberDeep
        Topic.THEORY -> if (dark) Color(0xFF34D399) else Palette.MintDeep
        Topic.PRODUCT -> if (dark) Color(0xFF38BDF8) else Palette.IceDeep
    }
}

/** Soft tinted background container for a topic pill or card. */
@Composable
fun Topic.containerColor(): Color {
    val dark = LocalExtraColors.current.isDark
    return color().copy(alpha = if (dark) 0.16f else 0.11f)
}

/** High-contrast foreground color for generic accent tiles. */
@Composable
fun accessibleAccent(accent: Color): Color {
    if (LocalExtraColors.current.isDark) {
        return when (accent) {
            Palette.Cobalt, Palette.Cyan -> Palette.CobaltLight
            Palette.Violet -> Color(0xFFA78BFA)
            Palette.Ember -> Color(0xFFFB923C)
            Palette.Mint -> Color(0xFF34D399)
            Palette.Coral -> Color(0xFFF87171)
            Palette.Ice -> Color(0xFF38BDF8)
            else -> accent
        }
    }
    return when (accent) {
        Palette.Cyan -> Palette.Cobalt
        Palette.Ember -> Palette.EmberDeep
        Palette.Mint -> Palette.MintDeep
        Palette.Coral -> Palette.CoralDeep
        Palette.Violet -> Palette.VioletDeep
        Palette.Ice -> Palette.IceDeep
        else -> accent
    }
}

private val LightScheme = lightColorScheme(
    primary = Palette.Cobalt,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE8F0FF),
    onPrimaryContainer = Color(0xFF173EA6),
    secondary = Palette.Emerald,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE0F7F1),
    onSecondaryContainer = Color(0xFF0A5C4B),
    tertiary = Palette.VioletDeep,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFF1E9FF),
    onTertiaryContainer = Color(0xFF3B1FA6),
    background = Palette.Paper,
    onBackground = Palette.Ink,
    surface = Palette.PaperRaised,
    onSurface = Palette.Ink,
    surfaceVariant = Palette.PaperMuted,
    onSurfaceVariant = Palette.Slate,
    surfaceContainerLowest = Palette.PaperRaised,
    surfaceContainerLow = Color(0xFFFAFBFE),
    surfaceContainer = Palette.PaperRaised,
    surfaceContainerHigh = Palette.PaperMuted,
    outline = Palette.PaperLine,
    outlineVariant = Color(0xFFEDF1F7),
    error = Palette.CoralDeep,
    onError = Color.White,
)

private val DarkScheme = darkColorScheme(
    primary = Palette.CobaltLight,
    onPrimary = Color(0xFF0B162C),
    primaryContainer = Color(0xFF1A2B4C),
    onPrimaryContainer = Color(0xFFD6E4FF),
    secondary = Palette.EmeraldLight,
    onSecondary = Color(0xFF08241C),
    secondaryContainer = Color(0xFF122E27),
    onSecondaryContainer = Color(0xFFC6F6E7),
    tertiary = Color(0xFFA78BFA),
    onTertiary = Color(0xFF1C1040),
    tertiaryContainer = Color(0xFF261D42),
    onTertiaryContainer = Color(0xFFE9E2FF),
    background = Palette.Navy,
    onBackground = Color(0xFFF1F5F9),
    surface = Palette.NavyRaised,
    onSurface = Color(0xFFF1F5F9),
    surfaceVariant = Palette.NavyElevated,
    onSurfaceVariant = Palette.Mist,
    surfaceContainerLowest = Palette.Navy,
    surfaceContainerLow = Color(0xFF141B27),
    surfaceContainer = Palette.NavyRaised,
    surfaceContainerHigh = Palette.NavyElevated,
    outline = Palette.NavyLine,
    outlineVariant = Color(0xFF1E2838),
    error = Color(0xFFF87171),
    onError = Color(0xFF2C0B0E),
)

private val Sans = FontFamily.SansSerif
private val Mono = FontFamily.Monospace

private val AppTypography = Typography().let { base ->
    base.copy(
        displayLarge = base.displayLarge.copy(
            fontFamily = Sans,
            fontSize = 44.sp,
            lineHeight = 50.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = (-1.1).sp,
            fontFeatureSettings = "tnum",
        ),
        displaySmall = base.displaySmall.copy(
            fontFamily = Sans,
            fontSize = 30.sp,
            lineHeight = 36.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.6).sp,
        ),
        headlineMedium = base.headlineMedium.copy(
            fontFamily = Sans,
            fontSize = 25.sp,
            lineHeight = 31.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.5).sp,
        ),
        headlineSmall = base.headlineSmall.copy(
            fontFamily = Sans,
            fontSize = 20.sp,
            lineHeight = 26.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.3).sp,
            fontFeatureSettings = "tnum",
        ),
        titleLarge = base.titleLarge.copy(
            fontFamily = Sans,
            fontSize = 18.sp,
            lineHeight = 24.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.2).sp,
            fontFeatureSettings = "tnum",
        ),
        titleMedium = base.titleMedium.copy(
            fontFamily = Sans,
            fontSize = 15.5.sp,
            lineHeight = 21.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = (-0.1).sp,
            fontFeatureSettings = "tnum",
        ),
        titleSmall = base.titleSmall.copy(
            fontFamily = Sans,
            fontSize = 14.sp,
            lineHeight = 19.sp,
            fontWeight = FontWeight.SemiBold,
            fontFeatureSettings = "tnum",
        ),
        bodyLarge = base.bodyLarge.copy(
            fontFamily = Sans,
            fontSize = 15.5.sp,
            lineHeight = 23.sp,
            fontWeight = FontWeight.Normal,
        ),
        bodyMedium = base.bodyMedium.copy(
            fontFamily = Sans,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            fontWeight = FontWeight.Normal,
        ),
        bodySmall = base.bodySmall.copy(
            fontFamily = Sans,
            fontSize = 12.5.sp,
            lineHeight = 17.5.sp,
            fontWeight = FontWeight.Normal,
            fontFeatureSettings = "tnum",
        ),
        labelLarge = TextStyle(
            fontFamily = Sans,
            fontSize = 14.sp,
            lineHeight = 18.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.sp,
        ),
        labelMedium = TextStyle(
            fontFamily = Sans,
            fontSize = 12.sp,
            lineHeight = 16.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.2.sp,
            fontFeatureSettings = "tnum",
        ),
        labelSmall = TextStyle(
            fontFamily = Mono,
            fontSize = 10.5.sp,
            lineHeight = 14.sp,
            fontWeight = FontWeight.Medium,
            letterSpacing = 0.6.sp,
            fontFeatureSettings = "tnum",
        ),
    )
}

@Composable
fun isThemeDark(mode: ThemeMode): Boolean = when (mode) {
    ThemeMode.SYSTEM -> isSystemInDarkTheme()
    ThemeMode.LIGHT -> false
    ThemeMode.DARK -> true
}

@Composable
fun SysDesignTheme(mode: ThemeMode, content: @Composable () -> Unit) {
    val dark = isThemeDark(mode)
    val context = LocalContext.current
    val reduceMotion = remember {
        Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
    }
    CompositionLocalProvider(
        LocalExtraColors provides if (dark) DarkExtra else LightExtra,
        LocalReduceMotion provides reduceMotion,
    ) {
        MaterialTheme(
            colorScheme = if (dark) DarkScheme else LightScheme,
            typography = AppTypography,
            content = content,
        )
    }
}
