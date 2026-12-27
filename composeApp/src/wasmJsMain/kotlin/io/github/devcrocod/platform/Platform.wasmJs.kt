@file:OptIn(ExperimentalWasmJsInterop::class)

package io.github.devcrocod.platform

import kotlinx.browser.window

actual fun openExternalUrl(url: String) {
    window.open(url, "_blank")
}

actual fun copyToClipboard(text: String) {
    // Clipboard access can throw (e.g. insecure context); copying is best-effort, so the result is ignored on purpose.
    val _ = runCatching { window.navigator.clipboard.writeText(text) }
}
