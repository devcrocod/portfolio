package io.github.devcrocod.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/** The colours of a code sample: its surface and the syntax highlighting. */
@Immutable
data class CodePalette(
    val bg: Color,
    val fg: Color,
    val comment: Color,
    val string: Color,
    val number: Color,
    val keyword: Color,
    val type: Color,
    val fn: Color,
    val punct: Color,
    /** The ruled lines behind a code sample on a card. */
    val grid: Color,
    /** The outline of a code sample on a card, where the surface does not stand out on its own. */
    val outline: Color?,
    /** How strong the accent glow in the corner of a code sample is. */
    val glowAlpha: Float,
)

private val CodeDarkPalette = CodePalette(
    bg = Color(0xFF0E0E12),
    fg = Color(0xFFE4E4E0),
    comment = Color(0xFF6B6B70),
    string = Color(0xFFA8E0A0),
    number = Color(0xFFFFC66D),
    keyword = Color(0xFFC77DFF),
    type = Color(0xFF69C9FF),
    fn = Color(0xFF82AAFF),
    punct = Color(0xFF9A9AA0),
    grid = Color(0x0AFFFFFF),
    outline = null,
    glowAlpha = 0.25f,
)

private val CodeLightPalette = CodePalette(
    bg = Color(0xFFF4F2EE),
    fg = Color(0xFF2A2A2E),
    comment = Color(0xFF9A9A92),
    string = Color(0xFF3A8A3A),
    number = Color(0xFFB5651D),
    keyword = Color(0xFF7F52FF),
    type = Color(0xFF0E62B5),
    fn = Color(0xFF3D6FB8),
    punct = Color(0xFF6E6E68),
    grid = Color(0x0B000000),
    outline = Color(0x0F000000),
    glowAlpha = 0.20f,
)

@Immutable
data class PortfolioColors(
    val paper: Color,
    val ink: Color,
    val n50: Color,
    val n100: Color,
    val n200: Color,
    val n300: Color,
    val n400: Color,
    val n500: Color,
    val n600: Color,
    val n700: Color,
    val n800: Color,
    val bgSubtle: Color,
    val fg1: Color,
    val fg2: Color,
    val fg3: Color,
    val border: Color,
    val borderStrong: Color,
    val success: Color,
    val warning: Color,
    val danger: Color,
    val info: Color,
    val code: CodePalette,
    val isDark: Boolean,
)

val LightColors = PortfolioColors(
    paper = Color(0xFFFDFDFC),
    ink = Color(0xFF19191C),
    n50 = Color(0xFFF6F6F4),
    n100 = Color(0xFFEDEDEA),
    n200 = Color(0xFFDCDCD7),
    n300 = Color(0xFFBDBDB5),
    n400 = Color(0xFF8E8E85),
    n500 = Color(0xFF6B6B62),
    n600 = Color(0xFF4A4A43),
    n700 = Color(0xFF2E2E29),
    n800 = Color(0xFF1F1F1C),
    bgSubtle = Color(0xFFF6F6F4),
    fg1 = Color(0xFF19191C),
    fg2 = Color(0xFF4A4A43),
    fg3 = Color(0xFF8E8E85),
    border = Color(0xFFDCDCD7),
    borderStrong = Color(0xFF8E8E85),
    success = Color(0xFF2E8B57),
    warning = Color(0xFFC28A1F),
    danger = Color(0xFFC0463A),
    info = Color(0xFF3D6FB8),
    code = CodeLightPalette,
    isDark = false,
)

val DarkColors = PortfolioColors(
    paper = Color(0xFF0E0E10),
    ink = Color(0xFFF4F4F2),
    n50 = Color(0xFF16161A),
    n100 = Color(0xFF1C1C20),
    n200 = Color(0xFF26262C),
    n300 = Color(0xFF3A3A42),
    n400 = Color(0xFF5C5C66),
    n500 = Color(0xFF8A8A92),
    n600 = Color(0xFFB0B0B6),
    n700 = Color(0xFFD2D2D6),
    n800 = Color(0xFFEAEAEC),
    bgSubtle = Color(0xFF16161A),
    fg1 = Color(0xFFF4F4F2),
    fg2 = Color(0xFFD2D2D6),
    fg3 = Color(0xFF8A8A92),
    border = Color(0xFF26262C),
    borderStrong = Color(0xFF5C5C66),
    success = Color(0xFF2E8B57),
    warning = Color(0xFFC28A1F),
    danger = Color(0xFFC0463A),
    info = Color(0xFF3D6FB8),
    code = CodeDarkPalette,
    isDark = true,
)

val LocalPortfolioTokens = staticCompositionLocalOf<PortfolioColors> {
    error("PortfolioTheme not provided")
}
