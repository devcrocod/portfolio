package io.github.devcrocod.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.text.selection.DisableSelection
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import io.github.devcrocod.components.interaction.collectIsActiveAsState
import io.github.devcrocod.components.interaction.focusRing
import io.github.devcrocod.components.interaction.interactive
import io.github.devcrocod.components.interaction.rememberInteractiveSource
import io.github.devcrocod.theme.DurState
import io.github.devcrocod.theme.KotlinGradientColors
import io.github.devcrocod.theme.PortfolioEasing
import io.github.devcrocod.theme.tokens

@Composable
fun GradientUnderlineLink(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: TextStyle? = null,
    color: Color = tokens.fg1,
    baseUnderlineColor: Color? = null,
    maxLines: Int = Int.MAX_VALUE,
    softWrap: Boolean = true,
) {
    val interactionSource = rememberInteractiveSource()
    val active by interactionSource.collectIsActiveAsState()
    val progress by animateFloatAsState(
        targetValue = if (active) 1f else 0f,
        animationSpec = tween(durationMillis = DurState, easing = PortfolioEasing),
        label = "gradient-underline-progress",
    )
    val resolvedStyle = style ?: LocalTextStyle.current

    DisableSelection {
        Text(
            text = text,
            style = resolvedStyle,
            color = color,
            maxLines = maxLines,
            softWrap = softWrap,
            modifier = modifier
                .focusRing(interactionSource)
                .interactive(interactionSource, onClick = onClick)
                .drawWithCache {
                    val y = size.height - 2.dp.toPx()
                    val stroke = 1.5.dp.toPx()
                    val gradient = Brush.linearGradient(
                        colors = KotlinGradientColors,
                        start = Offset.Zero,
                        end = Offset(size.width, size.height),
                    )
                    onDrawBehind {
                        if (baseUnderlineColor != null) {
                            drawLine(
                                color = baseUnderlineColor,
                                start = Offset(0f, y),
                                end = Offset(size.width, y),
                                strokeWidth = stroke,
                            )
                        }
                        if (progress > 0f) {
                            drawLine(
                                brush = gradient,
                                start = Offset(0f, y),
                                end = Offset(size.width * progress, y),
                                strokeWidth = stroke,
                            )
                        }
                    }
                },
        )
    }
}
