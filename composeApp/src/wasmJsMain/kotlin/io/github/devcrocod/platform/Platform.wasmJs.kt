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

actual fun currentYear(): Int = js("new Date().getFullYear()")

actual fun setDocumentTitle(title: String) {
    document.title = title
}

// The same key and values are read by the script in index.html, which paints the page before the app starts.
private const val THEME_KEY = "theme"
private const val THEME_DARK = "dark"
private const val THEME_LIGHT = "light"

actual fun savedDarkTheme(): Boolean? = when (readLocalStorage(THEME_KEY)) {
    THEME_DARK -> true
    THEME_LIGHT -> false
    else -> null
}

actual fun saveDarkTheme(dark: Boolean) {
    val theme = if (dark) THEME_DARK else THEME_LIGHT
    document.documentElement?.setAttribute("data-theme", theme)
    writeLocalStorage(THEME_KEY, theme)
}

// localStorage throws when the browser blocks site data. The pick then lasts for the visit only.
private fun readLocalStorage(key: String): String? =
    js("{ try { return localStorage.getItem(key); } catch (e) { return null; } }")

private fun writeLocalStorage(key: String, value: String) {
    js("{ try { localStorage.setItem(key, value); } catch (e) {} }")
}
