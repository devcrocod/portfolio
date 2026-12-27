package io.github.devcrocod.platform

expect fun openExternalUrl(url: String)

/** Puts [text] on the system clipboard. Returns whether it got there: the browser may refuse. */
expect suspend fun copyToClipboard(text: String): Boolean

/** The calendar year on the visitor's clock. */
expect fun currentYear(): Int

/** Sets the title of the browser tab. */
expect fun setDocumentTitle(title: String)

/** The theme the visitor picked on an earlier visit: `true` for dark, `false` for light, `null` if they never picked. */
expect fun savedDarkTheme(): Boolean?

/** Keeps the visitor's pick for later visits and recolours the page around the app to match. */
expect fun saveDarkTheme(dark: Boolean)
