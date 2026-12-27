package io.github.devcrocod.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.selection.DisableSelection
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.devcrocod.components.interaction.collectIsActiveAsState
import io.github.devcrocod.components.interaction.focusRing
import io.github.devcrocod.components.interaction.interactive
import io.github.devcrocod.components.interaction.rememberInteractiveSource
import io.github.devcrocod.theme.*

enum class PillSize { Md, Lg }

private data class PillSpec(val fontSize: TextUnit, val paddingX: Dp, val paddingY: Dp)

private fun PillSize.spec(compact: Boolean): PillSpec = when (this) {
    PillSize.Md -> if (compact) PillSpec(12.sp, 14.dp, 8.dp) else PillSpec(15.sp, 22.dp, 14.dp)
    PillSize.Lg -> if (compact) PillSpec(14.sp, 20.dp, 12.dp) else PillSpec(17.sp, 28.dp, 18.dp)
}

@Composable
fun PillLink(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: PillSize = PillSize.Md,
    trailing: (@Composable () -> Unit)? = null,
) {
    val interactionSource = rememberInteractiveSource()
    val active by interactionSource.collectIsActiveAsState()
    val s = size.spec(windowSize.isCompact)
    val accentColor = KotlinMagenta

    val borderColor by animateColorAsState(
        targetValue = if (active) accentColor else tokens.border,
        animationSpec = tween(DurState, easing = PortfolioEasing),
        label = "pill-border",
    )
    val bgColor by animateColorAsState(
        targetValue = if (active) accentColor.copy(alpha = 0.08f) else Color.Transparent,
        animationSpec = tween(DurState, easing = PortfolioEasing),
        label = "pill-bg",
    )

    val labelStyle = type.pillLabel.copy(fontSize = s.fontSize, lineHeight = s.fontSize)

    DisableSelection {
        Row(
            modifier = modifier
                .focusRing(interactionSource, ShapePill)
                // The design system allows no glow, with this one exception: the pills are the only
                // calls to action shown at hero scale, and a soft halo on hover carries the eye to them.
                .accentGlow(active = active, color = accentColor)
                .clip(ShapePill)
                .background(color = bgColor, shape = ShapePill)
                .border(width = 1.dp, color = borderColor, shape = ShapePill)
                .interactive(interactionSource, onClick = onClick)
                .padding(horizontal = s.paddingX, vertical = s.paddingY),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = text.uppercase(),
                style = labelStyle,
                color = tokens.fg2,
            )
            trailing?.invoke()
        }
    }
}
