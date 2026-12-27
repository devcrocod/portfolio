package io.github.devcrocod.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.devcrocod.theme.ShapePill
import io.github.devcrocod.theme.tokens
import io.github.devcrocod.theme.type

enum class TagSize { Sm, Md }

private data class TagSpec(val style: TextStyle, val paddingX: Dp, val paddingY: Dp)

@Composable
private fun TagSize.spec(): TagSpec = when (this) {
    TagSize.Sm -> TagSpec(style = type.tag, paddingX = 10.dp, paddingY = 5.dp)
    TagSize.Md -> TagSpec(
        style = type.tag.copy(fontSize = 13.sp, lineHeight = 13.sp),
        paddingX = 14.dp,
        paddingY = 8.dp,
    )
}

@Composable
fun Tag(
    text: String,
    modifier: Modifier = Modifier,
    size: TagSize = TagSize.Sm,
) {
    val s = size.spec()
    Text(
        text = text.uppercase(),
        style = s.style,
        color = tokens.fg2,
        maxLines = 1,
        softWrap = false,
        modifier = modifier
            .border(width = 1.dp, color = tokens.border, shape = ShapePill)
            .padding(horizontal = s.paddingX, vertical = s.paddingY),
    )
}
