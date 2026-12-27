package io.github.devcrocod.components

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import io.github.devcrocod.theme.type

/** Running text. Words between a pair of backticks are set as code, the way Markdown marks inline code. */
@Composable
fun Prose(
    text: String,
    style: TextStyle,
    color: Color,
    modifier: Modifier = Modifier,
) {
    val codeStyle = type.inlineCode
    val annotated = remember(text, codeStyle) { withInlineCode(text, codeStyle) }
    Text(text = annotated, style = style, color = color, modifier = modifier)
}

private val INLINE_CODE = Regex("`([^`\n]+)`")

/**
 * Drops the backticks around inline code and gives the code [codeStyle].
 * A backtick with no partner on its line is ordinary text and stays.
 */
internal fun withInlineCode(text: String, codeStyle: SpanStyle): AnnotatedString = buildAnnotatedString {
    var copied = 0
    for (match in INLINE_CODE.findAll(text)) {
        append(text, copied, match.range.first)
        withStyle(codeStyle) { append(match.groupValues[1]) }
        copied = match.range.last + 1
    }
    append(text, copied, text.length)
}
