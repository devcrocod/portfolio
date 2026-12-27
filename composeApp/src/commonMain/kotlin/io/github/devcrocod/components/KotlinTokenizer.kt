package io.github.devcrocod.components

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.withStyle
import io.github.devcrocod.theme.CodePalette

internal enum class TokenKind {
    Whitespace, Comment, StringLiteral, NumberLiteral, Keyword, TypeName, FunctionName, Identifier, Punctuation
}

internal data class Token(val kind: TokenKind, val text: String)

private val HARD_KEYWORDS = setOf(
    "as", "break", "class", "continue", "do", "else", "false", "for", "fun", "if", "in", "interface",
    "is", "null", "object", "package", "return", "super", "this", "throw", "true", "try", "typealias",
    "val", "var", "when", "while",
)

/** Soft keywords that are practically never used as names, so they are highlighted everywhere. */
private val UNAMBIGUOUS_SOFT_KEYWORDS = setOf(
    "by", "catch", "constructor", "crossinline", "finally", "import", "noinline", "reified", "suspend", "vararg",
)

/** Modifiers are keywords only in front of a declaration; elsewhere (`val data = …`) they are ordinary names. */
private val MODIFIERS = setOf(
    "abstract", "actual", "annotation", "companion", "const", "data", "enum", "expect", "external", "final",
    "infix", "inline", "inner", "internal", "lateinit", "open", "operator", "override", "private",
    "protected", "public", "sealed", "tailrec", "value",
)

/** Words that can follow a modifier in a declaration, besides another modifier. */
private val DECLARATION_STARTERS = setOf(
    "class", "constructor", "fun", "get", "interface", "object", "set", "suspend", "typealias", "val", "var",
)

/**
 * Splits Kotlin [source] into tokens for syntax highlighting. The split is lossless:
 * joining the token texts gives [source] back.
 *
 * This is a highlighter, not a parser. It knows comments and literals exactly, and guesses what a name is
 * from its neighbours on the same line: good for short snippets, not a substitute for the compiler.
 */
internal fun tokenizeKotlin(source: String): List<Token> {
    val raw = Lexer(source).lex()
    return raw.mapIndexed { index, token ->
        if (token.kind == TokenKind.Identifier) token.copy(kind = raw.identifierKind(index)) else token
    }
}

/** Highlights Kotlin [code] with the colors of [palette]. */
fun highlightKotlin(code: String, palette: CodePalette): AnnotatedString = buildAnnotatedString {
    for (token in tokenizeKotlin(code)) {
        val style = palette.styleOf(token.kind)
        if (style == null) append(token.text) else withStyle(style) { append(token.text) }
    }
}

private fun CodePalette.styleOf(kind: TokenKind): SpanStyle? = when (kind) {
    TokenKind.Whitespace -> null
    TokenKind.Comment -> SpanStyle(color = comment, fontStyle = FontStyle.Italic)
    TokenKind.StringLiteral -> SpanStyle(color = string)
    TokenKind.NumberLiteral -> SpanStyle(color = number)
    TokenKind.Keyword -> SpanStyle(color = keyword)
    TokenKind.TypeName -> SpanStyle(color = type)
    TokenKind.FunctionName -> SpanStyle(color = fn)
    TokenKind.Identifier -> SpanStyle(color = fg)
    TokenKind.Punctuation -> SpanStyle(color = punct)
}

private fun List<Token>.identifierKind(index: Int): TokenKind {
    val word = this[index].text
    val next = nextOnLine(index)
    return when {
        word in HARD_KEYWORDS || word in UNAMBIGUOUS_SOFT_KEYWORDS -> TokenKind.Keyword
        word in MODIFIERS && next.startsDeclaration() -> TokenKind.Keyword
        word == "init" && next.isPunctuation("{") -> TokenKind.Keyword
        word.first().isUpperCase() -> TokenKind.TypeName
        // A call: `name(…)`, or `name { … }` with a trailing lambda.
        next.isPunctuation("(") || next.isPunctuation("{") -> TokenKind.FunctionName
        else -> TokenKind.Identifier
    }
}

/** The token that follows [index] on the same line; `null` when the rest of the line is blank or a comment. */
private fun List<Token>.nextOnLine(index: Int): Token? =
    subList(index + 1, size)
        .firstOrNull { it.kind != TokenKind.Whitespace || '\n' in it.text }
        ?.takeUnless { it.kind == TokenKind.Whitespace || it.kind == TokenKind.Comment }

private fun Token?.startsDeclaration(): Boolean =
    this != null && kind == TokenKind.Identifier && (text in MODIFIERS || text in DECLARATION_STARTERS)

private fun Token?.isPunctuation(text: String): Boolean =
    this != null && kind == TokenKind.Punctuation && this.text == text

private fun Char.isIdentifierStart() = isLetter() || this == '_'
private fun Char.isIdentifierPart() = isLetterOrDigit() || this == '_'

/** Cuts the source into raw tokens; every name comes out as [TokenKind.Identifier] and is classified later. */
private class Lexer(private val source: String) {
    private var pos = 0

    fun lex(): List<Token> = buildList {
        while (pos < source.length) {
            val start = pos
            val kind = scan()
            add(Token(kind, source.substring(start, pos)))
        }
    }

    /** Consumes one token starting at [pos] and tells its kind. Always advances. */
    private fun scan(): TokenKind {
        val char = source[pos]
        return when {
            char.isWhitespace() -> {
                skipWhile { it.isWhitespace() }
                TokenKind.Whitespace
            }

            at("//") -> {
                skipWhile { it != '\n' }
                TokenKind.Comment
            }

            at("/*") -> {
                skipBlockComment()
                TokenKind.Comment
            }

            at("\"\"\"") -> {
                skipRawString()
                TokenKind.StringLiteral
            }

            char == '"' -> {
                skipString()
                TokenKind.StringLiteral
            }

            char == '\'' && skipCharLiteral() -> TokenKind.StringLiteral

            char.isDigit() -> {
                skipNumber()
                TokenKind.NumberLiteral
            }

            char.isIdentifierStart() -> {
                skipWhile { it.isIdentifierPart() }
                TokenKind.Identifier
            }

            char == '`' && skipBacktickedName() -> TokenKind.Identifier

            else -> {
                // One character per token; a surrogate pair (an emoji, say) must not be torn in two.
                pos += if (char.isHighSurrogate() && source.getOrNull(pos + 1)?.isLowSurrogate() == true) 2 else 1
                TokenKind.Punctuation
            }
        }
    }

    private fun at(prefix: String) = source.startsWith(prefix, pos)

    private inline fun skipWhile(predicate: (Char) -> Boolean) {
        while (pos < source.length && predicate(source[pos])) pos++
    }

    /** Block comments nest in Kotlin. An unterminated one runs to the end of the source. */
    private fun skipBlockComment() {
        var depth = 0
        while (pos < source.length) {
            when {
                at("/*") -> {
                    depth++
                    pos += 2
                }

                at("*/") -> {
                    depth--
                    pos += 2
                    if (depth == 0) return
                }

                else -> pos++
            }
        }
    }

    private fun skipRawString() {
        val close = source.indexOf("\"\"\"", startIndex = pos + 3)
        pos = if (close < 0) source.length else close + 3
        skipWhile { it == '"' } // `""""` ends with a quote that belongs to the content
    }

    /** A single-line string. Stops at the closing quote, or at the end of the line when it is missing. */
    private fun skipString() {
        pos++
        while (pos < source.length) {
            when (source[pos]) {
                '\\' -> pos = minOf(pos + 2, source.length)
                '"' -> {
                    pos++
                    return
                }

                '\n' -> return
                '$' -> if (at("\${")) skipTemplateExpression() else pos++
                else -> pos++
            }
        }
    }

    /** `${ … }` inside a string: the expression may hold braces and strings of its own. */
    private fun skipTemplateExpression() {
        pos += 2
        var depth = 1
        while (pos < source.length && depth > 0) {
            when (source[pos]) {
                '{' -> {
                    depth++
                    pos++
                }

                '}' -> {
                    depth--
                    pos++
                }

                '"' -> skipString()
                '\n' -> return
                else -> pos++
            }
        }
    }

    /** Consumes a `'x'` or `'\n'` literal at [pos]; leaves [pos] alone when the quote does not start one. */
    private fun skipCharLiteral(): Boolean {
        val escaped = source.getOrNull(pos + 1) == '\\'
        val close = if (escaped) source.indexOf('\'', startIndex = pos + 3) else pos + 2
        val longest = if (escaped) pos + 7 else pos + 2 // '\uXXXX' is the longest form
        if (close !in pos + 2..longest || source.getOrNull(close) != '\'') return false
        pos = close + 1
        return true
    }

    /** Consumes a `` `name in backticks` `` at [pos]; leaves [pos] alone when the backtick is unpaired. */
    private fun skipBacktickedName(): Boolean {
        val close = source.indexOf('`', startIndex = pos + 1)
        if (close <= pos + 1 || '\n' in source.substring(pos, close)) return false
        pos = close + 1
        return true
    }

    private fun skipNumber() {
        if (at("0x") || at("0X") || at("0b") || at("0B")) {
            pos += 2
            skipWhile { it.isLetterOrDigit() || it == '_' }
            return
        }
        skipDigits()
        // A fraction, but not the first dot of a range such as `1..10`.
        if (source.getOrNull(pos) == '.' && source.getOrNull(pos + 1)?.isDigit() == true) {
            pos++
            skipDigits()
        }
        if (source.getOrNull(pos)?.lowercaseChar() == 'e') {
            val sign = source.getOrNull(pos + 1)
            val digitsAt = if (sign == '+' || sign == '-') pos + 2 else pos + 1
            if (source.getOrNull(digitsAt)?.isDigit() == true) {
                pos = digitsAt
                skipDigits()
            }
        }
        skipWhile { it in "fFLuU" }
    }

    private fun skipDigits() = skipWhile { it.isDigit() || it == '_' }
}
