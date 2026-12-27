package io.github.devcrocod.chrome

import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.hazeBlur
import dev.chrisbanes.haze.blur.materials.HazeMaterials
import io.github.devcrocod.components.interaction.collectIsActiveAsState
import io.github.devcrocod.components.interaction.focusRing
import io.github.devcrocod.components.interaction.interactive
import io.github.devcrocod.components.interaction.rememberInteractiveSource
import io.github.devcrocod.data.PrimaryNav
import io.github.devcrocod.icons.PortfolioIcons
import io.github.devcrocod.nav.Route
import io.github.devcrocod.theme.*

val NavHeight = 72.dp

@Composable
fun NavBackdrop(
    modifier: Modifier = Modifier,
    hazeState: HazeState? = null,
) {
    val paper = tokens.paper
    val borderColor = tokens.border
    val material = HazeMaterials.thin()
    // Presets compare by value, but a style extended with `then` compares by identity:
    // remember it so the effect node isn't handed a "new" style on every recomposition.
    val hazeStyle = remember(material) {
        material.then {
            blurRadius(98.dp)
            noiseFactor(0.3f)
            backgroundColor(Color.Transparent)
        }
    }
    val surface = if (hazeState != null) {
        Modifier.hazeBlur(input = HazeInput.Backdrop(hazeState), style = hazeStyle)
    } else {
        Modifier.background(color = paper.copy(alpha = 0.7f))
    }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(NavHeight)
            .then(surface)
            .drawBehind {
                drawLine(
                    color = borderColor,
                    start = Offset(0f, size.height),
                    end = Offset(size.width, size.height),
                    strokeWidth = 1f,
                )
            },
    )
}

@Composable
fun Nav(
    currentRoute: Route,
    onNavigate: (Route) -> Unit,
    isDark: Boolean,
    onToggleDark: () -> Unit,
    menuOpen: Boolean,
    onMenuClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val ws = windowSize
    val edge = edgePadding()
    val showHamburger = ws.isCompact
    val navItemGap = ws.pick(20.dp, 32.dp, 36.dp)
    val toggleGap = ws.pick(16.dp, 24.dp, 28.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(NavHeight),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            modifier = Modifier
                .widthIn(max = Spacing.MaxContentWidth)
                .fillMaxWidth()
                .padding(horizontal = edge),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BrandLink(onClick = { onNavigate(Route.Home) })
            Spacer(Modifier.weight(1f))

            if (showHamburger) {
                ThemeToggle(isDark = isDark, onClick = onToggleDark, sizeDp = Spacing.TouchTargetMin)
                Spacer(Modifier.size(toggleGap))
                MenuButton(menuOpen = menuOpen, onClick = onMenuClick)
            } else {
                PrimaryNav.forEachIndexed { index, entry ->
                    if (index > 0) Spacer(Modifier.size(navItemGap))
                    NavItem(
                        label = entry.label,
                        selected = currentRoute == entry.route,
                        onClick = { onNavigate(entry.route) },
                    )
                }
                Spacer(Modifier.size(toggleGap))
                ThemeToggle(isDark = isDark, onClick = onToggleDark, sizeDp = 36.dp)
            }
        }
    }
}

@Composable
private fun BrandLink(onClick: () -> Unit) {
    val interactionSource = rememberInteractiveSource()
    val active by interactionSource.collectIsActiveAsState()
    val textColor by animateColorAsState(
        targetValue = if (active) KotlinViolet else tokens.fg1,
        animationSpec = tween(DurState, easing = PortfolioEasing),
        label = "brand-text-color",
    )
    val brandText = if (windowSize.isCompact) "P. GORGULOV" else "PAVEL GORGULOV"

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
            .focusRing(interactionSource)
            .interactive(interactionSource, onClick = onClick),
    ) {
        Crossfade(
            targetState = active,
            animationSpec = tween(DurState, easing = PortfolioEasing),
            label = "brand-mark",
        ) { isActive ->
            Image(
                painter = if (isActive) PortfolioIcons.KotlinMarkPrimary else PortfolioIcons.KotlinMarkMono,
                contentDescription = "Kotlin",
                modifier = Modifier.size(14.dp),
            )
        }
        Text(
            text = brandText,
            style = type.brandName,
            color = textColor,
        )
    }
}

@Composable
private fun NavItem(label: String, selected: Boolean, onClick: () -> Unit) {
    val interactionSource = rememberInteractiveSource()
    val active by interactionSource.collectIsActiveAsState()
    val targetColor = when {
        active -> KotlinViolet
        selected -> tokens.fg1
        else -> tokens.fg2
    }
    val color by animateColorAsState(
        targetValue = targetColor,
        animationSpec = tween(DurState, easing = PortfolioEasing),
        label = "nav-item-color",
    )
    val progress by animateFloatAsState(
        targetValue = if (selected || active) 1f else 0f,
        animationSpec = tween(DurState, easing = PortfolioEasing),
        label = "nav-item-underline",
    )

    Text(
        text = label.uppercase(),
        style = type.navItem,
        color = color,
        modifier = Modifier
            .focusRing(interactionSource)
            .interactive(interactionSource, onClick = onClick)
            .drawBehind {
                if (progress <= 0f) return@drawBehind
                val y = size.height - 4.dp.toPx()
                drawLine(
                    color = color,
                    start = Offset(0f, y),
                    end = Offset(size.width * progress, y),
                    strokeWidth = 1.5.dp.toPx(),
                )
            }
            .padding(vertical = 8.dp),
    )
}

@Composable
private fun ThemeToggle(isDark: Boolean, onClick: () -> Unit, sizeDp: Dp = 36.dp) {
    val interactionSource = rememberInteractiveSource()
    val active by interactionSource.collectIsActiveAsState()
    val tint by animateColorAsState(
        targetValue = if (active) KotlinViolet else tokens.fg2,
        animationSpec = tween(DurHover, easing = PortfolioEasing),
        label = "theme-toggle-tint",
    )
    Box(
        modifier = Modifier
            .size(sizeDp)
            .focusRing(interactionSource, CircleShape)
            .accentGlow(
                active = active,
                color = KotlinViolet,
                innerAlpha = 0.32f,
                midAlpha = 0.10f,
                radius = { it.minDimension * 0.5f },
            )
            .interactive(interactionSource, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = if (isDark) PortfolioIcons.Sun else PortfolioIcons.Moon,
            contentDescription = if (isDark) "Switch to light theme" else "Switch to dark theme",
            tint = tint,
            modifier = Modifier.size(16.dp),
        )
    }
}

@Composable
private fun MenuButton(menuOpen: Boolean, onClick: () -> Unit) {
    // The menu takes the focus while it is open; when it closes, the focus comes back to where it was opened.
    val focusRequester = remember { FocusRequester() }
    var returnFocus by remember { mutableStateOf(false) }
    LaunchedEffect(menuOpen) {
        if (menuOpen) {
            returnFocus = true
        } else if (returnFocus) {
            returnFocus = false
            focusRequester.requestFocus()
        }
    }

    val interactionSource = rememberInteractiveSource()
    val active by interactionSource.collectIsActiveAsState()
    val tint by animateColorAsState(
        targetValue = if (active) KotlinViolet else tokens.fg1,
        animationSpec = tween(DurHover, easing = PortfolioEasing),
        label = "menu-tint",
    )
    Box(
        modifier = Modifier
            .size(Spacing.TouchTargetMin)
            .focusRequester(focusRequester)
            .focusRing(interactionSource, CircleShape)
            .interactive(interactionSource, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = PortfolioIcons.Menu,
            contentDescription = "Open menu",
            tint = tint,
            modifier = Modifier.size(22.dp),
        )
    }
}
