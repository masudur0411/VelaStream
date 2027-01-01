package app.velastream.ui

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.sp

// VelaStream Liquid Glass palette: near-black surfaces, crisp white text, emerald green + gold accents (zero Material blue).
val Red = Color(0xFFFF0033)
val Emerald = Color(0xFF10B981)
val EmeraldBright = Color(0xFF34D399)
val Gold = Color(0xFFF59E0B)
val GoldBright = Color(0xFFFBBF24)
/** Liquid Glass primary highlight (emerald-tinted rim/focus) */
val Teal = EmeraldBright

/** Active tab, switch & focus accent tuned for Liquid Glass dark/light surfaces */
val accent: Color
    @Composable @ReadOnlyComposable get() = when {
        LocalLook.current == 4 -> YouTubeRed
        MaterialTheme.colorScheme.background.luminance() < 0.5f -> EmeraldBright
        else -> Emerald
    }

/** Readable emerald-gold link color inside descriptions, comments and posts */
val linkBlue: Color
    @Composable @ReadOnlyComposable get() = if (MaterialTheme.colorScheme.background.luminance() < 0.5f) EmeraldBright else Emerald

/** Translucent emerald-gold glass pill tint behind active tab and selected section */
val accentSoft: Color
    @Composable @ReadOnlyComposable get() = when {
        LocalLook.current == 4 -> YouTubeRed.copy(alpha = if (MaterialTheme.colorScheme.background.luminance() < 0.5f) 0.2f else 0.12f)
        MaterialTheme.colorScheme.background.luminance() < 0.5f -> Emerald.copy(alpha = 0.22f)
        else -> Emerald.copy(alpha = 0.12f)
    }

/** Settings → Design: 0 classic, 3 VelaStream 1.5, 4 YouTube (1 and 2 were the big cards and glass looks, now shown as 3) */
val LocalLook = androidx.compose.runtime.compositionLocalOf { 0 }

private val auroraDark by lazy { dark.copy(
    background = Color(0xFF0A0B0D), surface = Color(0xFF0A0B0D), surfaceContainerLowest = Color(0xFF050507),
    surfaceContainerLow = Color(0xFF111317), surfaceContainer = Color(0xFF17191E), surfaceContainerHigh = Color(0xFF20232A),
    surfaceContainerHighest = Color(0xFF2B2F38), surfaceVariant = Color(0xFF1E2026), onSurfaceVariant = Color(0xFFA7ABB4),
    outline = Color(0xFF2C3038), outlineVariant = Color(0xFF23262D),
    primary = EmeraldBright, onPrimary = Color(0xFF04140D),
    secondary = GoldBright, onSecondary = Color(0xFF1A1100),
    secondaryContainer = Emerald.copy(alpha = 0.22f), onSecondaryContainer = Color(0xFFF5F7FA),
) }
private val auroraLight by lazy { light.copy(
    background = Color.White, surface = Color.White, surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF8FAF9), surfaceContainer = Color(0xFFF1F4F2), surfaceContainerHigh = Color.White,
    surfaceContainerHighest = Color(0xFFE3E7E5), surfaceVariant = Color(0xFFF1F4F2), onSurfaceVariant = Color(0xFF5A6065),
    outline = Color(0xFFE2E6E4), outlineVariant = Color(0xFFE2E6E4),
    primary = Emerald, onPrimary = Color.White,
    secondary = Gold, onSecondary = Color.Black,
    secondaryContainer = Emerald.copy(alpha = 0.14f), onSecondaryContainer = Color(0xFF062E20),
) }

/** the YouTube look's red: the colour of YouTube's logo, its progress bar and Subscribe */
private val YouTubeRed = Color(0xFFFF0033)

// the YouTube look: YouTube's own greys (as VelaStream 1.5), with its red where that one has emerald
private val youtubeDark by lazy { auroraDark.copy(primary = YouTubeRed, secondary = YouTubeRed, secondaryContainer = YouTubeRed.copy(alpha = 0.2f)) }
private val youtubeLight by lazy { auroraLight.copy(primary = YouTubeRed, secondary = YouTubeRed, secondaryContainer = YouTubeRed.copy(alpha = 0.12f)) }

private val light = lightColorScheme(
    primary = Emerald, onPrimary = Color.White,
    primaryContainer = Emerald.copy(alpha = 0.15f), onPrimaryContainer = Color(0xFF052E1E),
    secondary = Gold, onSecondary = Color.Black,
    secondaryContainer = Emerald.copy(alpha = 0.14f), onSecondaryContainer = Color(0xFF052E1E),
    background = Color.White, onBackground = Color(0xFF0F1115),
    surface = Color.White, onSurface = Color(0xFF0F1115),
    surfaceVariant = Color(0xFFEEF1F0), onSurfaceVariant = Color(0xFF5A6065),
    surfaceContainerLowest = Color.White, surfaceContainerLow = Color(0xFFF7F9F8),
    surfaceContainer = Color(0xFFF1F4F2), surfaceContainerHigh = Color.White, surfaceContainerHighest = Color(0xFFE1E5E3),
    outline = Color(0xFFE2E6E4), outlineVariant = Color(0xFFE2E6E4), error = Color(0xFFCC0000),
)

private val dark = darkColorScheme(
    primary = EmeraldBright, onPrimary = Color(0xFF04140D),
    primaryContainer = Emerald.copy(alpha = 0.24f), onPrimaryContainer = Color(0xFFF5F7FA),
    secondary = GoldBright, onSecondary = Color(0xFF1A1100),
    secondaryContainer = Emerald.copy(alpha = 0.20f), onSecondaryContainer = Color(0xFFF5F7FA),
    background = Color(0xFF090A0D), onBackground = Color(0xFFF5F5F7),
    surface = Color(0xFF090A0D), onSurface = Color(0xFFF5F5F7),
    surfaceVariant = Color(0xFF1B1D22), onSurfaceVariant = Color(0xFFA0A4AE),
    surfaceContainerLowest = Color(0xFF050507), surfaceContainerLow = Color(0xFF111317),
    surfaceContainer = Color(0xFF17191E), surfaceContainerHigh = Color(0xFF21242B), surfaceContainerHighest = Color(0xFF2B2F38),
    outline = Color(0xFF2D313A), outlineVariant = Color(0xFF22252C), error = Color(0xFFFF453A),
    inverseSurface = Color(0xFF181B20), inverseOnSurface = Color(0xFFF5F5F7), inversePrimary = EmeraldBright,
)

/** a design's dark side with pure black behind everything: the pixels of an AMOLED screen switch off, the design's colours stay */
private fun blackOf(d: ColorScheme) = d.copy(
    background = Color.Black, surface = Color.Black, surfaceContainerLowest = Color.Black, surfaceContainerLow = Color(0xFF0B0C0E),
    surfaceVariant = Color(0xFF1A1C20), surfaceContainer = Color(0xFF131519), surfaceContainerHigh = Color(0xFF202329),
)
private val black by lazy { blackOf(dark) }
private val auroraBlack by lazy { blackOf(auroraDark) }
private val youtubeBlack by lazy { blackOf(youtubeDark) }

/** the web's type: bold titles drawn a touch tighter, quiet details */
private fun type(f: FontFamily?): Typography {
    val d = Typography()
    fun TextStyle.f() = if (f != null) copy(fontFamily = f) else this
    return Typography(
        displayLarge = d.displayLarge.f(), displayMedium = d.displayMedium.f(), displaySmall = d.displaySmall.f(),
        headlineLarge = d.headlineLarge.copy(fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.6).sp).f(),
        headlineMedium = d.headlineMedium.copy(fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.5).sp).f(),
        headlineSmall = d.headlineSmall.copy(fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.4).sp).f(),
        titleLarge = TextStyle(fontSize = 21.sp, fontWeight = FontWeight.ExtraBold, lineHeight = 28.sp, letterSpacing = (-0.4).sp).f(),
        titleMedium = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.SemiBold, lineHeight = 22.sp, letterSpacing = (-0.1).sp).f(),
        titleSmall = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.SemiBold, lineHeight = 21.sp, letterSpacing = (-0.1).sp).f(),
        bodyLarge = TextStyle(fontSize = 16.sp, lineHeight = 23.sp).f(),
        bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 20.sp).f(),
        bodySmall = TextStyle(fontSize = 13.sp, lineHeight = 18.sp).f(),
        labelLarge = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.SemiBold).f(),
        labelMedium = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.SemiBold, lineHeight = 16.sp).f(),
        labelSmall = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.Medium, lineHeight = 14.sp).f(),
    )
}

/**
 * Settings → Display → Corners: every rounded corner in the app times [k], from square (0) to
 * twice as round (2); a pill (50%) stays a pill unless the corners are square.
 */
object Corners {
    var k by androidx.compose.runtime.mutableFloatStateOf(1f)
}

fun Round(size: Dp): RoundedCornerShape = RoundedCornerShape(size * Corners.k)
fun Round(percent: Int): RoundedCornerShape = RoundedCornerShape(if (Corners.k == 0f) 0 else percent)
fun Round(topStart: Dp = 0.dp, topEnd: Dp = 0.dp, bottomEnd: Dp = 0.dp, bottomStart: Dp = 0.dp): RoundedCornerShape {
    val k = Corners.k
    return RoundedCornerShape(topStart * k, topEnd * k, bottomEnd * k, bottomStart * k)
}

/** rounder everything: menus 16, cards 18, sheets and dialogs 24 */
private fun shapes() = Shapes(
    extraSmall = Round(12.dp),
    small = Round(14.dp),
    medium = Round(18.dp),
    large = Round(24.dp),
    extraLarge = Round(24.dp),
)

/**
 * How things move (the Material 3 motion tokens): short for presses and small things, medium for
 * pages, long for big surfaces. Pages arrive on the emphasized curve: quick out, a soft landing.
 */
object Motion {
    const val SHORT = 150
    const val MEDIUM = 250
    const val LONG = 350
    val standard = CubicBezierEasing(0.2f, 0f, 0f, 1f)
    val emphasizedIn = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f)
    val emphasizedOut = CubicBezierEasing(0.3f, 0f, 0.8f, 0.15f)
    /** the web's --e-out: things that arrive (pages, cards) */
    val out = CubicBezierEasing(0.2f, 0.8f, 0.2f, 1f)
}

@Composable
fun TubeTheme(mode: Int, wallpaper: ((Boolean) -> ColorScheme?)? = null, font: FontFamily? = null, look: Int = 0, night: Int = 2,
              corners: Int = 100, content: @Composable () -> Unit) {
    (corners.coerceIn(0, 200) / 100f).let { if (Corners.k != it) Corners.k = it }
    // 0 follow the system, 1 light, 2 dark, 3 black (pure black for AMOLED screens),
    // 4 the wallpaper's colours (Material You, Android 12+), light or dark with the system
    val darkOn = when (mode) { 1 -> false; 2, 3 -> true; else -> isSystemInDarkTheme() }
    // black keeps the design's colours (the bar's accent among them)
    val blackFor = when (look) { 3 -> auroraBlack; 4 -> youtubeBlack; else -> black }
    val scheme = when {
        mode == 3 -> blackFor
        // following the system, its dark side can be the black one (#78)
        mode == 0 && darkOn && night == 3 -> blackFor
        mode == 4 -> wallpaper?.invoke(darkOn) ?: if (darkOn) dark else light
        look == 3 -> if (darkOn) auroraDark else auroraLight
        look == 4 -> if (darkOn) youtubeDark else youtubeLight
        darkOn -> dark
        else -> light
    }
    val typography = androidx.compose.runtime.remember(font) { type(font) }
    androidx.compose.runtime.CompositionLocalProvider(LocalLook provides look) {
        val shapes = androidx.compose.runtime.remember(Corners.k) { shapes() }
        MaterialTheme(colorScheme = scheme, typography = typography, shapes = shapes, content = content)
    }
}
