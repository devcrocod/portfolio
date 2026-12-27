package io.github.devcrocod.platform

expect fun openExternalUrl(url: String)

expect fun copyToClipboard(text: String)

/** Sets the title of the browser tab. */
expect fun setDocumentTitle(title: String)
