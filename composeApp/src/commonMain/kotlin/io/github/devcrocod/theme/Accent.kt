package io.github.devcrocod.theme

import androidx.compose.ui.graphics.Color

/** The colour a project is tinted with: the glow behind its code sample, the lines of its diagram. */
enum class Accent(val color: Color) {
    Violet(KotlinViolet),
    Blue(Color(0xFF3D6FB8)),
    Green(Color(0xFF2E8B57)),
    Cyan(Color(0xFF69C9FF)),
    Magenta(Color(0xFFC711E1)),
    Red(Color(0xFFE44857)),
    Amber(Color(0xFFFFC66D)),
    Orange(KotlinOrange),
}
