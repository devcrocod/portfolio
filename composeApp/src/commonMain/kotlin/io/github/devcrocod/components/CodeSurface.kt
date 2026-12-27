package io.github.devcrocod.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import io.github.devcrocod.theme.*

/** The code sample on a project card: highlighted code over ruled lines, with a glow in the project's colour. */
@Composable
fun CodeSurface(
    snippet: String,
    modifier: Modifier = Modifier,
    accent: Color = KotlinViolet,
    size: CardSize = CardSize.Md,
) {
    val palette = tokens.code
    val annotated = remember(snippet, palette) { highlightKotlin(snippet, palette) }
    val big = size == CardSize.Lg
    val padX = if (big) 26.dp else 22.dp
    val padY = if (big) 22.dp else 18.dp
    val codeStyle = if (big) type.code else type.codeSm
    val scrollNarrow = !windowSize.isExpanded

    val outline = palette.outline?.let { Modifier.border(width = 1.dp, color = it, shape = ShapeCodeSurface) }

    Box(
        modifier = modifier
            .clip(ShapeCodeSurface)
            .background(color = palette.bg, shape = ShapeCodeSurface)
            .then(outline ?: Modifier),
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .lineGrid(spacing = 32.dp, lineWidth = 1.dp, color = palette.grid),
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .drawWithCache {
                    // A glow tucked into the top right corner.
                    val radius = 110.dp.toPx()
                    val center = Offset(this.size.width - 80.dp.toPx() + radius, -80.dp.toPx() + radius)
                    val glow = Brush.radialGradient(
                        colors = listOf(accent.copy(alpha = palette.glowAlpha), Color.Transparent),
                        center = center,
                        radius = radius,
                    )
                    onDrawBehind { drawCircle(brush = glow, radius = radius, center = center) }
                },
        )
        val codeText: @Composable () -> Unit = {
            Text(
                text = annotated,
                style = codeStyle,
                color = palette.fg,
                softWrap = !scrollNarrow,
                modifier = Modifier.padding(horizontal = padX, vertical = padY),
            )
        }
        if (scrollNarrow) {
            Box(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                codeText()
            }
        } else {
            codeText()
        }
    }
}
