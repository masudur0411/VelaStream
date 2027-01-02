package app.velastream.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ui.masud.basic.MasudProgressDefaults
import ui.masud.basic.MasudProgressRing as BaseMasudProgressRing
import ui.masud.basic.MasudSearchBar as BaseMasudSearchBar
import ui.masud.basic.MasudSearchBarDefaults
import ui.masud.basic.MasudSlider as BaseMasudSlider
import ui.masud.basic.MasudSwitch as BaseMasudSwitch
import ui.masud.effect.elastic.MasudPressDefaults
import ui.masud.effect.elastic.masudPressDeform as baseMasudPressDeform
import ui.masud.effect.glass.MasudBackdrop as BaseMasudBackdrop
import ui.masud.effect.glass.MasudGlassSurface as BaseMasudGlassSurface
import ui.masud.effect.glass.masudBackdropSource as baseMasudBackdropSource
import ui.masud.effect.glass.rememberMasudBackdrop as baseRememberMasudBackdrop
import ui.masud.effect.glow.MasudGlowState as BaseMasudGlowState
import ui.masud.effect.glow.masudPressGlow as baseMasudPressGlow
import ui.masud.effect.glow.rememberMasudGlowState as baseRememberMasudGlowState
import ui.masud.effect.overscroll.ProvideMasudOverscroll as BaseProvideMasudOverscroll
import ui.masud.theme.ColorSchemeMode
import ui.masud.theme.MasudGlass
import ui.masud.theme.MasudGlassStyle
import ui.masud.theme.MasudMaterials as BaseMasudMaterials
import ui.masud.theme.MasudTheme as BaseMasudTheme
import ui.masud.theme.ThemeController
import ui.masud.theme.masudGlassMaterials as baseMasudGlassMaterials

// Centralized Masud UI + Kyant0/AndroidLiquidGlass adapter used across all VelaStream screens.
typealias MasudBackdrop = BaseMasudBackdrop
typealias MasudGlowState = BaseMasudGlowState
typealias MasudThemeController = ThemeController
typealias MasudColorSchemeMode = ColorSchemeMode
typealias MasudMaterials = BaseMasudMaterials

/** Live backdrop shared across floating Liquid Glass surfaces (max 2-3 live surfaces visible at once). */
val LocalLiquidGlassBackdrop = staticCompositionLocalOf<MasudBackdrop?> { null }

/** Standard iOS-style bouncy spring (falls back to quick fade/snap when reduced motion is enabled). */
fun <T> liquidGlassSpring(): androidx.compose.animation.core.FiniteAnimationSpec<T> =
    if (Moving.level >= 2) tween(90) else spring(dampingRatio = 0.6f, stiffness = 300f)

@Composable
fun ProvideLiquidGlassBackdrop(backdrop: MasudBackdrop?, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalLiquidGlassBackdrop provides backdrop, content = content)
}

/**
 * Unified iOS 26-style Liquid Glass surface backed by Kyant0/AndroidLiquidGlass (`com.kyant.backdrop`).
 * Combines backdrop blur + saturation boost, edge refraction/lensing, 1dp specular top/leading rim highlight,
 * dark readability tint, soft drop shadow, inner top glow, and bouncy spring press feedback.
 */
@Composable
fun LiquidGlassSurface(
    modifier: Modifier = Modifier,
    cornerRadius: Dp? = 22.dp,
    tint: Color? = null,
    blurRadius: Dp = 22.dp,
    refractionStrength: Float = 1f,
    thick: Boolean = false,
    live: Boolean = true,
    backdrop: MasudBackdrop? = LocalLiquidGlassBackdrop.current,
    interactionSource: InteractionSource? = null,
    shadowElevation: Dp = 14.dp,
    rimAlpha: Float = 1f,
    contentAlignment: Alignment = Alignment.Center,
    content: @Composable BoxScope.() -> Unit,
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val shape = remember(cornerRadius) { if (cornerRadius == null) CircleShape else Round(cornerRadius) }
    val pressedState = interactionSource?.collectIsPressedAsState()
    val pressed = pressedState?.value == true
    val pressScale by animateFloatAsState(
        targetValue = if (pressed) 0.97f else 1f,
        animationSpec = liquidGlassSpring(),
        label = "glassScale",
    )
    val rimBoost by animateFloatAsState(
        targetValue = if (pressed) 1.35f else 1f,
        animationSpec = liquidGlassSpring(),
        label = "glassRim",
    )

    val topRim = (if (isDark) 0.42f else 0.85f) * rimAlpha * rimBoost
    val midRim = (if (isDark) 0.12f else 0.20f) * rimAlpha
    val botRim = (if (isDark) 0.22f else 0.18f) * rimAlpha
    val rimBrush = Brush.verticalGradient(
        listOf(
            Color.White.copy(alpha = topRim.coerceIn(0f, 0.95f)),
            (if (isDark) Color.White else Color.Black).copy(alpha = midRim.coerceIn(0f, 0.5f)),
            (if (isDark) Color.White else Color.Black).copy(alpha = botRim.coerceIn(0f, 0.5f)),
        ),
    )

    val resolvedTint = tint ?: if (isDark) Color(0x52000000) else Color(0x78FFFFFF)
    val fallbackBg = tint?.copy(alpha = (tint.alpha + 0.55f).coerceAtMost(0.92f))
        ?: if (isDark) Color(0xE014161B) else Color(0xEDF4F6F9)

    val shellMod = modifier
        .graphicsLayer { scaleX = pressScale; scaleY = pressScale }
        .let {
            if (shadowElevation > 0.dp) it.shadow(
                elevation = shadowElevation,
                shape = shape,
                ambientColor = Color.Black.copy(alpha = if (isDark) 0.28f else 0.10f),
                spotColor = Color.Black.copy(alpha = if (isDark) 0.42f else 0.16f),
            ) else it
        }

    val activeStyle = when {
        thick -> MasudGlassStyle.Thick
        refractionStrength > 0.35f -> MasudGlassStyle.Regular
        else -> MasudGlassStyle.Frosted
    }
    val useLive = live && backdrop != null && blurRadius > 0.dp

    if (useLive) {
        val material = remember(activeStyle, resolvedTint, fallbackBg) {
            MasudGlass(style = activeStyle, tint = resolvedTint, adaptive = true, fallback = fallbackBg)
        }
        BaseMasudGlassSurface(
            modifier = shellMod
                .border(1.dp, rimBrush, shape)
                .drawBehind {
                    // Subtle inner top specular glow
                    drawRect(
                        Brush.verticalGradient(
                            0f to Color.White.copy(alpha = if (isDark) 0.08f else 0.35f),
                            0.35f to Color.Transparent,
                        ),
                    )
                },
            material = material,
            backdrop = backdrop,
            cornerRadius = cornerRadius,
            interactionSource = interactionSource,
            contentAlignment = contentAlignment,
            content = content,
        )
    } else {
        // Lightweight / fallback glass: semi-opaque surface + inner lensing gradient + 1dp specular rim
        Box(
            modifier = shellMod
                .clip(shape)
                .background(fallbackBg, shape)
                .drawBehind {
                    drawRect(
                        Brush.verticalGradient(
                            0f to Color.White.copy(alpha = if (isDark) 0.09f else 0.38f),
                            0.45f to Color.Transparent,
                            1f to Color.Black.copy(alpha = if (isDark) 0.12f else 0.04f),
                        ),
                    )
                }
                .border(1.dp, rimBrush, shape),
            contentAlignment = contentAlignment,
            content = content,
        )
    }
}

/**
 * Lightweight static Liquid Glass modifier for scrolling list items (Video cards, Library rows, Playlist cards, Chips).
 * Adapts automatically to Light and Dark themes with crisp borders and high-contrast surfaces.
 */
fun Modifier.liquidGlassCard(
    shape: Shape,
    selected: Boolean = false,
    accentTint: Color? = null,
    rimAlpha: Float = 1f,
): Modifier = composed {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val base = when {
        selected && accentTint != null -> accentTint
        selected -> if (isDark) Color.White.copy(alpha = 0.20f) else Color.Black.copy(alpha = 0.09f)
        isDark -> Color(0xD414161B)
        else -> Color(0xEEF3F5F8)
    }
    val topRimColor = if (selected) (accentTint ?: if (isDark) Color.White else Color.Black).copy(alpha = (if (isDark) 0.55f else 0.28f) * rimAlpha)
        else (if (isDark) Color.White.copy(alpha = 0.24f) else Color.Black.copy(alpha = 0.11f)).copy(alpha = (if (isDark) 0.24f else 0.11f) * rimAlpha)
    val botRimColor = if (selected) (if (isDark) Color.White else Color.Black).copy(alpha = (if (isDark) 0.25f else 0.12f) * rimAlpha)
        else (if (isDark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.08f)).copy(alpha = 0.08f * rimAlpha)
    this
        .clip(shape)
        .background(base, shape)
        .drawBehind {
            drawRect(
                Brush.verticalGradient(
                    0f to Color.White.copy(alpha = if (isDark) 0.07f else 0.45f),
                    0.5f to Color.Transparent,
                ),
            )
        }
        .border(
            width = 0.9.dp,
            brush = Brush.verticalGradient(listOf(topRimColor, Color.Transparent, botRimColor)),
            shape = shape,
        )
}

@Composable
fun MasudTheme(
    controller: MasudThemeController = remember { MasudThemeController() },
    materials: MasudMaterials = masudGlassMaterials(),
    content: @Composable () -> Unit,
) = BaseMasudTheme(controller = controller, materials = materials, content = content)

@Composable
fun masudGlassMaterials(): MasudMaterials = baseMasudGlassMaterials()

@Composable
fun ProvideMasudOverscroll(content: @Composable () -> Unit) = BaseProvideMasudOverscroll(content = content)

fun Modifier.masudPressDeform(scale: Float = MasudPressDefaults.Scale, follow: Dp = MasudPressDefaults.Follow): Modifier =
    baseMasudPressDeform(scale = scale, follow = follow)

@Composable
fun rememberMasudGlowState(): MasudGlowState = baseRememberMasudGlowState()

fun Modifier.masudPressGlow(state: MasudGlowState, shape: Shape, radius: Dp? = null): Modifier =
    baseMasudPressGlow(state = state, shape = shape, radius = radius)

@Composable
fun rememberMasudBackdrop(background: Color): MasudBackdrop = baseRememberMasudBackdrop(background = background)

fun Modifier.masudBackdropSource(backdrop: MasudBackdrop?): Modifier = baseMasudBackdropSource(backdrop)

@Composable
fun MasudGlassSurface(
    modifier: Modifier = Modifier,
    backdrop: MasudBackdrop? = null,
    cornerRadius: Dp? = null,
    interactionSource: InteractionSource? = null,
    contentAlignment: Alignment = Alignment.Center,
    content: @Composable BoxScope.() -> Unit,
) = BaseMasudGlassSurface(
    modifier = modifier,
    backdrop = backdrop,
    cornerRadius = cornerRadius,
    interactionSource = interactionSource,
    contentAlignment = contentAlignment,
    content = content,
)

@Composable
fun MasudSwitch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) = BaseMasudSwitch(
    checked = checked,
    onCheckedChange = onCheckedChange,
    modifier = modifier,
    enabled = enabled,
)

@Composable
fun MasudSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    steps: Int = 0,
    origin: Float? = null,
) = BaseMasudSlider(
    value = value,
    onValueChange = onValueChange,
    modifier = modifier,
    enabled = enabled,
    valueRange = valueRange,
    steps = steps,
    origin = origin,
)

@Composable
fun MasudSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Search",
    cancelText: String = "Cancel",
    onSearch: (String) -> Unit = {},
    onCancel: () -> Unit = {},
    height: Dp = MasudSearchBarDefaults.Height,
) = BaseMasudSearchBar(
    query = query,
    onQueryChange = onQueryChange,
    modifier = modifier,
    placeholder = placeholder,
    cancelText = cancelText,
    onSearch = onSearch,
    onCancel = onCancel,
    height = height,
)

@Composable
fun MasudProgressRing(
    progress: Float?,
    modifier: Modifier = Modifier,
    size: Dp = MasudProgressDefaults.RingSize,
    strokeWidth: Dp = 3.dp,
    color: Color = BaseMasudTheme.colorScheme.onSurface,
) = BaseMasudProgressRing(
    progress = progress,
    modifier = modifier,
    size = size,
    strokeWidth = strokeWidth,
    color = color,
)
