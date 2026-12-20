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

// "Blueprint 2.0" palette: crisp paper & deep architectural navy with accessible light/dark foregrounds.
object Palette {
    val Navy = Color(0xFF0A1324)
    val NavyRaised = Color(0xFF122038)
    val NavyElevated = Color(0xFF192B4A)
    val NavyLine = Color(0xFF213659)

    val Paper = Color(0xFFF3F6FB)
    val PaperRaised = Color(0xFFFFFFFF)
    val PaperMuted = Color(0xFFE9EFF8)
    val PaperLine = Color(0xFFD5DFEE)

    // Luminous accents (ideal for dark surfaces & graphic strokes)
    val Cyan = Color(0xFF2EC5D3)
    val CyanDeep = Color(0xFF0B7D8A)
    val Ember = Color(0xFFFF9F43)
    val EmberDeep = Color(0xFFC25B00)
    val Mint = Color(0xFF3DDC97)
    val MintDeep = Color(0xFF118253)
    val Coral = Color(0xFFFF6B6B)
    val CoralDeep = Color(0xFFC9343B)
    val Violet = Color(0xFF8B7CF6)
    val VioletDeep = Color(0xFF5A48D6)
    val Ice = Color(0xFF6BCBFF)
    val IceDeep = Color(0xFF1876AD)

    val Ink = Color(0xFF0E1A2E)
    val Slate = Color(0xFF4A5D7A)
    val Mist = Color(0xFF93A8C7)
}

@Immutable
data class ExtraColors(
    val grid: Color,
    val correct: Color,
    val correctContainer: Color,
    val wrong: Color,
    val wrongContainer: Color,
    val flame: Color,
    val flameContainer: Color,
    val freeze: Color,
    val muted: Color,
    val isDark: Boolean,
)

val LocalExtraColors = staticCompositionLocalOf {
    ExtraColors(
        grid = Palette.PaperLine,
        correct = Palette.MintDeep,
        correctContainer = Color(0xFFDDF7EC),
        wrong = Palette.CoralDeep,
        wrongContainer = Color(0xFFFDE3E4),
        flame = Palette.EmberDeep,
        flameContainer = Color(0xFFFFECD9),
        freeze = Palette.IceDeep,
        muted = Palette.Slate,
        isDark = false,
    )
}

/** True when the user turned off system animations: we skip confetti and long motion. */
val LocalReduceMotion = staticCompositionLocalOf { false }

/** Graphic/stroke accent color for a topic. */
fun Topic.color(): Color = when (this) {
    Topic.DATABASES -> Palette.Cyan
    Topic.INFRASTRUCTURE -> Palette.Violet
    Topic.APIS -> Palette.Ember
    Topic.THEORY -> Palette.Mint
    Topic.PRODUCT -> Palette.Coral
}

/** High-contrast foreground color for text/icons representing this topic in the active theme. */
@Composable
fun Topic.inkColor(): Color {
    val dark = LocalExtraColors.current.isDark
    return when (this) {
        Topic.DATABASES -> if (dark) Palette.Cyan else Palette.CyanDeep
        Topic.INFRASTRUCTURE -> if (dark) Palette.Violet else Palette.VioletDeep
        Topic.APIS -> if (dark) Palette.Ember else Palette.EmberDeep
        Topic.THEORY -> if (dark) Palette.Mint else Palette.MintDeep
        Topic.PRODUCT -> if (dark) Palette.Coral else Palette.CoralDeep
    }
}

/** Soft tinted background container for a topic pill or card. */
@Composable
fun Topic.containerColor(): Color {
    val dark = LocalExtraColors.current.isDark
    return color().copy(alpha = if (dark) 0.16f else 0.12f)
}

/** High-contrast foreground color for generic accent tiles (Ember, Mint, Cyan, Violet, Coral). */
@Composable
fun accessibleAccent(accent: Color): Color {
    if (LocalExtraColors.current.isDark) return accent
    return when (accent) {
        Palette.Cyan -> Palette.CyanDeep
        Palette.Ember -> Palette.EmberDeep
        Palette.Mint -> Palette.MintDeep
        Palette.Coral -> Palette.CoralDeep
        Palette.Violet -> Palette.VioletDeep
        Palette.Ice -> Palette.IceDeep
        else -> accent
    }
}

private val LightScheme = lightColorScheme(
    primary = Palette.CyanDeep,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD2F3F7),
    onPrimaryContainer = Color(0xFF063B42),
    secondary = Palette.EmberDeep,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFE8D1),
    onSecondaryContainer = Color(0xFF4A2100),
    tertiary = Palette.VioletDeep,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFE9E5FF),
    onTertiaryContainer = Color(0xFF23146E),
    background = Palette.Paper,
    onBackground = Palette.Ink,
    surface = Palette.PaperRaised,
    onSurface = Palette.Ink,
    surfaceVariant = Palette.PaperMuted,
    onSurfaceVariant = Palette.Slate,
    surfaceContainerLowest = Palette.PaperRaised,
    surfaceContainerLow = Color(0xFFF8FAFD),
    surfaceContainer = Palette.PaperRaised,
    surfaceContainerHigh = Palette.PaperMuted,
    outline = Palette.PaperLine,
    outlineVariant = Color(0xFFE3EAF4),
    error = Palette.CoralDeep,
    onError = Color.White,
)

private val DarkScheme = darkColorScheme(
    primary = Palette.Cyan,
    onPrimary = Palette.Navy,
    primaryContainer = Color(0xFF103F4D),
    onPrimaryContainer = Color(0xFFCFF4F7),
    secondary = Palette.Ember,
    onSecondary = Palette.Navy,
    secondaryContainer = Color(0xFF4A2E12),
    onSecondaryContainer = Color(0xFFFFE6CC),
    tertiary = Palette.Violet,
    onTertiary = Palette.Navy,
    tertiaryContainer = Color(0xFF2A2259),
    onTertiaryContainer = Color(0xFFE4E0FF),
    background = Palette.Navy,
    onBackground = Palette.Paper,
    surface = Palette.NavyRaised,
    onSurface = Palette.Paper,
    surfaceVariant = Palette.NavyElevated,
    onSurfaceVariant = Palette.Mist,
    surfaceContainerLowest = Palette.Navy,
    surfaceContainerLow = Color(0xFF0E1A2F),
    surfaceContainer = Palette.NavyRaised,
    surfaceContainerHigh = Palette.NavyElevated,
    outline = Palette.NavyLine,
    outlineVariant = Color(0xFF1A2C4A),
    error = Palette.Coral,
    onError = Palette.Navy,
)

private val Sans = FontFamily.SansSerif

private val AppTypography = Typography().let { base ->
    base.copy(
        displayLarge = base.displayLarge.copy(
            fontFamily = Sans,
            fontSize = 48.sp,
            lineHeight = 54.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = (-1.2).sp,
            fontFeatureSettings = "tnum",
        ),
        displaySmall = base.displaySmall.copy(
            fontFamily = Sans,
            fontSize = 32.sp,
            lineHeight = 38.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = (-0.6).sp,
        ),
        headlineMedium = base.headlineMedium.copy(
            fontFamily = Sans,
            fontSize = 26.sp,
            lineHeight = 32.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.5).sp,
        ),
        headlineSmall = base.headlineSmall.copy(
            fontFamily = Sans,
            fontSize = 21.sp,
            lineHeight = 27.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.3).sp,
            fontFeatureSettings = "tnum",
        ),
        titleLarge = base.titleLarge.copy(
            fontFamily = Sans,
            fontSize = 19.sp,
            lineHeight = 26.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.2).sp,
            fontFeatureSettings = "tnum",
        ),
        titleMedium = base.titleMedium.copy(
            fontFamily = Sans,
            fontSize = 16.sp,
            lineHeight = 22.sp,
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
            fontSize = 16.sp,
            lineHeight = 24.sp,
            fontWeight = FontWeight.Normal,
        ),
        bodyMedium = base.bodyMedium.copy(
            fontFamily = Sans,
            fontSize = 14.sp,
            lineHeight = 21.sp,
            fontWeight = FontWeight.Normal,
        ),
        bodySmall = base.bodySmall.copy(
            fontFamily = Sans,
            fontSize = 12.5.sp,
            lineHeight = 18.sp,
            fontWeight = FontWeight.Normal,
            fontFeatureSettings = "tnum",
        ),
        labelLarge = TextStyle(
            fontFamily = Sans,
            fontSize = 14.sp,
            lineHeight = 18.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.1.sp,
        ),
        labelMedium = TextStyle(
            fontFamily = Sans,
            fontSize = 12.sp,
            lineHeight = 16.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.35.sp,
            fontFeatureSettings = "tnum",
        ),
        labelSmall = TextStyle(
            fontFamily = Sans,
            fontSize = 11.sp,
            lineHeight = 14.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.55.sp,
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
    val extra = if (dark) {
        ExtraColors(
            grid = Palette.NavyLine,
            correct = Palette.Mint,
            correctContainer = Color(0xFF103B2C),
            wrong = Palette.Coral,
            wrongContainer = Color(0xFF471B20),
            flame = Palette.Ember,
            flameContainer = Color(0xFF4A2E12),
            freeze = Palette.Ice,
            muted = Palette.Mist,
            isDark = true,
        )
    } else {
        ExtraColors(
            grid = Palette.PaperLine,
            correct = Palette.MintDeep,
            correctContainer = Color(0xFFDDF7EC),
            wrong = Palette.CoralDeep,
            wrongContainer = Color(0xFFFDE3E4),
            flame = Palette.EmberDeep,
            flameContainer = Color(0xFFFFECD9),
            freeze = Palette.IceDeep,
            muted = Palette.Slate,
            isDark = false,
        )
    }
    CompositionLocalProvider(LocalExtraColors provides extra, LocalReduceMotion provides reduceMotion) {
        MaterialTheme(
            colorScheme = if (dark) DarkScheme else LightScheme,
            typography = AppTypography,
            content = content,
        )
    }
}
