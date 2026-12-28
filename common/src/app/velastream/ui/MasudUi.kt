package app.velastream.ui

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
import ui.masud.theme.MasudMaterials as BaseMasudMaterials
import ui.masud.theme.MasudTheme as BaseMasudTheme
import ui.masud.theme.ThemeController
import ui.masud.theme.masudGlassMaterials as baseMasudGlassMaterials

// Centralized Masud UI adapter used across all VelaStream screens.
typealias MasudBackdrop = BaseMasudBackdrop
typealias MasudGlowState = BaseMasudGlowState
typealias MasudThemeController = ThemeController
typealias MasudColorSchemeMode = ColorSchemeMode
typealias MasudMaterials = BaseMasudMaterials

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
