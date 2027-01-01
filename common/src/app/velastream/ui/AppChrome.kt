package app.velastream.ui

import app.velastream.engine.YouTube
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.foundation.Canvas
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.zIndex
import androidx.compose.ui.graphics.Brush
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** The VelaStream mark: a sleek geometric play prism in electric indigo to luminous cyan */
@Composable
fun HouseMark(modifier: Modifier = Modifier) {
    val outer = remember {
        PathParser().parsePathString(
            "M18 14 C10 10 4 14 4 23 L4 77 C4 86 10 90 18 86 L86 56 C94 52 94 48 86 44 Z"
        ).toPath()
    }
    val inner = remember {
        PathParser().parsePathString(
            "M28 34 L62 50 L28 66 Z"
        ).toPath()
    }
    Canvas(modifier) {
        val s = minOf(size.width / 100f, size.height / 100f)
        withTransform({
            translate((size.width - 100f * s) / 2f, (size.height - 100f * s) / 2f)
            scale(s, s, pivot = Offset.Zero)
        }) {
            drawPath(
                outer,
                Brush.linearGradient(
                    colors = listOf(Color(0xFFF5F5F7), Color(0xFFD1D1D6), Color(0xFFA1A1A6)),
                    start = Offset(0f, 0f),
                    end = Offset(100f, 100f),
                ),
            )
            drawPath(inner, Color(0xFF0A0D14).copy(alpha = 0.72f))
        }
    }
}

/** shown once per start of the app (not again when the language or the TV look rebuilds the page) */
private var introDone = false

/**
 * VelaStream opening splash animation: the indigo-cyan play prism drops in with a soft radial glow,
 * slides aside as "VelaStream" glides out letter by letter, holds a beat, and smoothly transitions into the app.
 */
@Composable
internal fun OpeningIntro(app: AppState) {
    // Settings → Display → Opening animation, off: the page at once (it is ready under the animation anyway)
    if (introDone || app.store.settings.value.noIntro) return
    val word = "VelaStream"
    val mark = remember { Animatable(0f) }
    val slide = remember { Animatable(0f) }
    val letters = remember { List(word.length) { Animatable(0f) } }
    val glow = remember { Animatable(0f) }
    val zoom = remember { Animatable(0f) }
    var gone by remember { mutableStateOf(false) }
    var wordW by remember { mutableStateOf(0f) }
    LaunchedEffect(Unit) {
        if (app.platform.weak) {
            // a small TV stick: everything at once and a short fade
            mark.snapTo(1f); slide.snapTo(1f); letters.forEach { it.snapTo(1f) }
            delay(400); zoom.animateTo(1f, tween(250))
        } else {
            launch { glow.animateTo(1f, tween(700, easing = Motion.out)) }
            mark.animateTo(1f, spring(dampingRatio = 0.5f, stiffness = 260f))
            // the house steps aside while the letters come out from behind it, one after another
            launch { slide.animateTo(1f, tween(520, easing = Motion.emphasizedIn)) }
            letters.forEachIndexed { i, a ->
                launch { delay(i * 45L); a.animateTo(1f, spring(dampingRatio = 0.62f, stiffness = 420f)) }
            }
            delay(word.length * 45L + 520)
            zoom.animateTo(1f, tween(480, easing = androidx.compose.animation.core.CubicBezierEasing(0.55f, 0f, 0.9f, 0.4f)))
        }
        introDone = true
        gone = true
    }
    if (gone) return
    val c = MaterialTheme.colorScheme
    val accent = Color(0xFFFFFFFF)
    Box(
        Modifier.fillMaxSize().graphicsLayer { alpha = (1f - zoom.value * 1.25f).coerceIn(0f, 1f) }.background(Color(0xFF0B0B0E))
            // nothing under it takes a tap while it shows
            .pointerInput(Unit) { awaitPointerEventScope { while (true) awaitPointerEvent().changes.forEach { it.consume() } } },
        contentAlignment = Alignment.Center,
    ) {
        // the soft light behind the mark, swelling as it lands
        Box(Modifier.size(340.dp).graphicsLayer { val k = 0.5f + 0.7f * glow.value + 2.5f * zoom.value; scaleX = k; scaleY = k; alpha = glow.value * 0.45f }
            .background(Brush.radialGradient(listOf(accent.copy(alpha = 0.24f), Color.White.copy(alpha = 0.06f), Color.Transparent))))
        Row(
            Modifier.graphicsLayer {
                // centred on the prism alone at first, on the whole name once it is out; then the rush forward
                translationX = (1f - slide.value) * wordW / 2
                val k = 1f + 5f * zoom.value * zoom.value
                scaleX = k; scaleY = k
            },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            HouseMark(Modifier.zIndex(1f).size(width = 62.dp, height = 62.dp).graphicsLayer {
                val k = 2.2f - 1.2f * mark.value; scaleX = k; scaleY = k; alpha = mark.value.coerceIn(0f, 1f)
            })
            Row(Modifier.padding(start = 12.dp).onSizeChanged { wordW = it.width.toFloat() }) {
                word.forEachIndexed { i, ch ->
                    val a = letters[i]
                    Text(ch.toString(), Modifier.graphicsLayer {
                        alpha = a.value.coerceIn(0f, 1f)
                        // each letter slides out from the prism's side
                        translationX = -(i + 1) * 18.dp.toPx() * (1f - a.value)
                    }, fontWeight = FontWeight.ExtraBold, fontSize = 38.sp, letterSpacing = (-1.2).sp, color = Color(0xFFF3F6FF))
                }
            }
        }
    }
}

@Composable
fun Logo(modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        HouseMark(Modifier.size(width = 26.dp, height = 26.dp))
        Spacer(Modifier.width(7.dp))
        Text("VelaStream", fontWeight = FontWeight.ExtraBold, fontSize = 19.sp, letterSpacing = (-0.5).sp)
    }
}

@Composable
// page, depth: the page shown and how deep it is, without the watch sheet over it (so the bar under
// the sheet is already what it will be when the video folds away)
internal fun TopBar(app: AppState, onMenu: (() -> Unit)? = null, page: Screen = app.current, depth: Int = app.stack.size, tabs: Boolean = true, scrolled: Boolean = false) {
    // the settings read as state, so the bar is drawn again when one changes: the logo and the bell switched in
    // Settings show at once (a plain read of them waited for something else to redraw the bar)
    val set = app.store.settings.state.collectAsState().value
    val incognito = app.store.incognito.collectAsState().value
    LiquidGlassSurface(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 0.dp,
        blurRadius = if (scrolled) 26.dp else 18.dp,
        refractionStrength = if (scrolled) 0.85f else 0.45f,
        shadowElevation = if (scrolled) 10.dp else 0.dp,
        rimAlpha = if (scrolled) 0.85f else 0.35f,
    ) {
        Column {
            Row(Modifier.fillMaxWidth().height(52.dp).padding(start = 14.dp, end = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                if (onMenu != null) IconButton(onClick = onMenu) { Icon(Sym.Menu.fill, tr("Menu")) }
                if (depth > 1) {
                    IconButton(onClick = { app.back() }) { Icon(Sym.ArrowBack.fill, tr("Back")) }
                }
                if (!set.hideLogo) Logo(Modifier.clickable { app.go(Screen.Home) })
                Spacer(Modifier.weight(1f))
                if (app.bellShown()) NotifBell(app)
                // Recessed Liquid Glass search capsule
                Box(
                    Modifier.padding(horizontal = 4.dp)
                        .height(36.dp)
                        .liquidGlassCard(androidx.compose.foundation.shape.CircleShape)
                        .clickable { app.go(Screen.Search()) }
                        .padding(horizontal = 12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Sym.Search.outline, tr("Search"), Modifier.size(18.dp))
                        if (!LocalCompact.current) {
                            Spacer(Modifier.width(6.dp))
                            Text(tr("Search"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                if (incognito) IconButton(onClick = { app.store.incognito.value = false; app.toast(tr("Incognito off")) }) {
                    Icon(Sym.Incognito.fill, tr("Turn off incognito"), tint = MaterialTheme.colorScheme.primary)
                }
                if (!LocalCompact.current && !app.platform.touch && !app.platform.tv && app.bellShown()) NotifBell(app)
                if (!app.platform.tv && (!LocalCompact.current || app.store.people.state.collectAsState().value.names.size > 1)) PersonButton(app)
                if (LocalCompact.current || (onMenu != null && app.store.settings.value.railCollapsed)) IconButton(onClick = { app.go(Screen.Settings) }) { Icon(Sym.Settings.outline, tr("Settings")) }
            }
            if (tabs && depth == 1 && page.underHome() && !(LocalCompact.current && page == Screen.Subs)) TopTabs(app)
        }
    }
}
