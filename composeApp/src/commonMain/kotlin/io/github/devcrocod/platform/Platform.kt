package io.github.devcrocod.platform

expect fun openExternalUrl(url: String)

/** Puts [text] on the system clipboard. Returns whether it got there: the browser may refuse. */
expect suspend fun copyToClipboard(text: String): Boolean

/** Sets the title of the browser tab. */
expect fun setDocumentTitle(title: String)
