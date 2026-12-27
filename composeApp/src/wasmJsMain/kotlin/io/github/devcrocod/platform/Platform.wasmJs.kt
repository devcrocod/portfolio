@file:OptIn(ExperimentalWasmJsInterop::class)

package io.github.devcrocod.platform

import kotlinx.browser.document
import kotlinx.browser.window
import kotlinx.coroutines.await
import kotlin.coroutines.cancellation.CancellationException

actual fun openExternalUrl(url: String) {
    window.open(url, "_blank")
}

actual suspend fun copyToClipboard(text: String): Boolean =
    try {
        // Fails in two ways: there is no `navigator.clipboard` outside a secure context,
        // and the promise is rejected when the page may not write to the clipboard.
        window.navigator.clipboard.writeText(text).await<JsAny?>()
        true
    } catch (e: CancellationException) {
        throw e
    } catch (_: Throwable) {
        false
    }

actual fun setDocumentTitle(title: String) {
    document.title = title
}
