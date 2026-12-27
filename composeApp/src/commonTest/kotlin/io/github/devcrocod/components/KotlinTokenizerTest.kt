package io.github.devcrocod.components

import io.github.devcrocod.components.TokenKind.Comment
import io.github.devcrocod.components.TokenKind.FunctionName
import io.github.devcrocod.components.TokenKind.Identifier
import io.github.devcrocod.components.TokenKind.Keyword
import io.github.devcrocod.components.TokenKind.NumberLiteral
import io.github.devcrocod.components.TokenKind.Punctuation
import io.github.devcrocod.components.TokenKind.StringLiteral
import io.github.devcrocod.components.TokenKind.TypeName
import io.github.devcrocod.data.PROJECTS
import kotlin.test.Test
import kotlin.test.assertEquals

class KotlinTokenizerTest {

    @Test
    fun tokensJoinBackIntoTheSource() {
        val sources = PROJECTS.map { it.snippet } + listOf("", "val s = \"unterminated", "/* never closed", "a ` b ' c")
        for (source in sources) {
            assertEquals(source, tokenizeKotlin(source).joinToString("") { it.text })
        }
    }

    @Test
    fun everyKindOfTokenIsRecognised() {
        val tokens = tokenizeKotlin("val data = Normal(0.0, 1.0).pdf(\"x\") // density")
            .filter { it.kind != TokenKind.Whitespace }
            .map { it.text to it.kind }

        assertEquals(
            listOf(
                "val" to Keyword, "data" to Identifier, "=" to Punctuation,
                "Normal" to TypeName, "(" to Punctuation, "0.0" to NumberLiteral, "," to Punctuation,
                "1.0" to NumberLiteral, ")" to Punctuation, "." to Punctuation,
                "pdf" to FunctionName, "(" to Punctuation, "\"x\"" to StringLiteral, ")" to Punctuation,
                "// density" to Comment,
            ),
            tokens,
        )
    }
}
