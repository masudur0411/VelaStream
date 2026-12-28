package app.tubehaus.ui

import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ui.feice.mochi.basic.MochiProgressDefaults
import ui.feice.mochi.basic.MochiProgressRing
import ui.feice.mochi.basic.MochiSearchBar
import ui.feice.mochi.basic.MochiSearchBarDefaults
import ui.feice.mochi.basic.MochiSlider
import ui.feice.mochi.basic.MochiSwitch
import ui.feice.mochi.effect.elastic.MochiPressDefaults
import ui.feice.mochi.effect.elastic.mochiPressDeform
import ui.feice.mochi.effect.glass.MochiBackdrop
import ui.feice.mochi.effect.glass.MochiGlassSurface
import ui.feice.mochi.effect.glass.mochiBackdropSource
import ui.feice.mochi.effect.glass.rememberMochiBackdrop
import ui.feice.mochi.effect.glow.MochiGlowState
import ui.feice.mochi.effect.glow.mochiPressGlow
import ui.feice.mochi.effect.glow.rememberMochiGlowState
import ui.feice.mochi.effect.overscroll.ProvideMochiOverscroll
import ui.feice.mochi.theme.ColorSchemeMode
import ui.feice.mochi.theme.MochiMaterials
import ui.feice.mochi.theme.MochiTheme
import ui.feice.mochi.theme.ThemeController
import ui.feice.mochi.theme.mochiGlassMaterials

// Centralized Masud UI adapter so all VelaStream screens use Masud* components & effects consistently.
typealias MasudBackdrop = MochiBackdrop
typealias MasudGlowState = MochiGlowState
typealias MasudThemeController = ThemeController
typealias MasudColorSchemeMode = ColorSchemeMode
typealias MasudMaterials = MochiMaterials

@Composable
fun MasudTheme(
    controller: MasudThemeController = remember { MasudThemeController() },
    materials: MasudMaterials = masudGlassMaterials(),
    content: @Composable () -> Unit,
) = MochiTheme(controller = controller, materials = materials, content = content)

@Composable
fun masudGlassMaterials(): MasudMaterials = mochiGlassMaterials()

@Composable
fun ProvideMasudOverscroll(content: @Composable () -> Unit) = ProvideMochiOverscroll(content = content)

fun Modifier.masudPressDeform(scale: Float = MochiPressDefaults.Scale, follow: Dp = MochiPressDefaults.Follow): Modifier =
    mochiPressDeform(scale = scale, follow = follow)

@Composable
fun rememberMasudGlowState(): MasudGlowState = rememberMochiGlowState()

fun Modifier.masudPressGlow(state: MasudGlowState, shape: Shape, radius: Dp? = null): Modifier =
    mochiPressGlow(state = state, shape = shape, radius = radius)

@Composable
fun rememberMasudBackdrop(background: Color): MasudBackdrop = rememberMochiBackdrop(background = background)

fun Modifier.masudBackdropSource(backdrop: MasudBackdrop?): Modifier = mochiBackdropSource(backdrop)

@Composable
fun MasudGlassSurface(
    modifier: Modifier = Modifier,
    backdrop: MasudBackdrop? = null,
    cornerRadius: Dp? = null,
    interactionSource: InteractionSource? = null,
    contentAlignment: Alignment = Alignment.Center,
    content: @Composable BoxScope.() -> Unit,
) = MochiGlassSurface(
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
) = MochiSwitch(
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
) = MochiSlider(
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
    height: Dp = MochiSearchBarDefaults.Height,
) = MochiSearchBar(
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
    size: Dp = MochiProgressDefaults.RingSize,
    strokeWidth: Dp = 3.dp,
    color: Color = MochiTheme.colorScheme.onSurface,
) = MochiProgressRing(
    progress = progress,
    modifier = modifier,
    size = size,
    strokeWidth = strokeWidth,
    color = color,
)
