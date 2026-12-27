@file:OptIn(ExperimentalWasmJsInterop::class)

package io.github.devcrocod.nav

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import kotlinx.browser.document
import kotlinx.browser.window
import org.w3c.dom.events.Event

@Composable
actual fun rememberRouter(): Router {
    val router = remember { Router(BrowserHistory) }
    DisposableEffect(router) {
        val listener: (Event) -> Unit = { router.syncWithHistory() }
        window.addEventListener("popstate", listener)
        onDispose { window.removeEventListener("popstate", listener) }
    }
    return router
}

/** `window.history`, with the router's position kept in each entry's `state`. */
private object BrowserHistory : SessionHistory {
    /** Where the site is mounted, from `<base href>`: empty at a domain root, `/portfolio` under a project page. */
    private val basePath: String = run {
        val href = document.querySelector("base")?.getAttribute("href").orEmpty()
        val origin = window.location.origin
        val pathPart = when {
            href.startsWith(origin) -> href.removePrefix(origin)
            href.startsWith("/") -> href
            else -> ""
        }
        pathPart.trimEnd('/')
    }

    override val path: String
        get() {
            val pathname = window.location.pathname
            return when {
                basePath.isEmpty() -> pathname
                pathname == basePath -> "/"
                pathname.startsWith("$basePath/") -> pathname.removePrefix(basePath)
                else -> pathname
            }
        }

    override val position: Int?
        get() = statePosition().takeIf { it >= 0 }

    override fun push(path: String, position: Int) = pushState(position, basePath + path)

    // The current entry stays the same page, so its query and fragment stay with it.
    override fun replace(path: String, position: Int) =
        replaceState(position, basePath + path + window.location.search + window.location.hash)

    override fun back() = window.history.back()
}

private fun statePosition(): Int = js("Number.isInteger(history.state) ? history.state : -1")

private fun pushState(position: Int, url: String): Unit = js("history.pushState(position, '', url)")

private fun replaceState(position: Int, url: String): Unit = js("history.replaceState(position, '', url)")
