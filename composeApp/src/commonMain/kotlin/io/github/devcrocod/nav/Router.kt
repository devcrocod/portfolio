package io.github.devcrocod.nav

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.gestures.BringIntoViewSpec
import androidx.compose.foundation.gestures.LocalBringIntoViewSpec
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.devcrocod.theme.DurPage
import io.github.devcrocod.theme.PortfolioEasing

/**
 * The browser's session history, cut down to what [Router] needs.
 * Paths are relative to the site root; every entry carries the position the router gave it.
 */
interface SessionHistory {
    /** Path of the current entry. */
    val path: String

    /** Position stored in the current entry, or `null` when the router has not seen this entry before. */
    val position: Int?

    /** Adds an entry after the current one and moves to it. The browser drops the entries that were ahead. */
    fun push(path: String, position: Int)

    /** Rewrites the current entry in place. */
    fun replace(path: String, position: Int)

    /** Asks the browser to step one entry back; [Router.syncWithHistory] has to follow once it has moved. */
    fun back()
}

/** One step of the session history: the page it shows and how far that page is scrolled. */
@Stable
class HistoryEntry internal constructor(val position: Int, val route: Route) {
    val scrollState = ScrollState(initial = 0)
}

/** Keeps the page on screen and the browser's address bar and history in step with each other. */
@Stable
class Router(private val history: SessionHistory) {
    private val entries = mutableMapOf<Int, HistoryEntry>()

    var entry: HistoryEntry by mutableStateOf(entryAt(history.position ?: 0, parsePath(history.path)))
        private set

    val route: Route get() = entry.route

    init {
        // Numbers the entry the visit starts on and tidies its address: `/work/` becomes `/work`.
        history.replace(route.path, entry.position)
    }

    fun navigate(route: Route) {
        if (route == this.route) return
        val position = entry.position + 1
        entries.keys.retainAll { it < position } // whatever was ahead is gone from the browser's history too
        history.push(route.path, position)
        entry = entryAt(position, route)
    }

    /** Returns to the previous page. A visit that began on this page has none, so it opens [fallback] instead. */
    fun back(fallback: Route) {
        if (entry.position > 0) history.back() else navigate(fallback)
    }

    /** Follows the browser after its back or forward button has moved to another entry. */
    fun syncWithHistory() {
        entry = entryAt(history.position ?: 0, parsePath(history.path))
    }

    private fun entryAt(position: Int, route: Route): HistoryEntry =
        entries[position]?.takeIf { it.route == route }
            ?: HistoryEntry(position, route).also { entries[position] = it }
}

@Composable
expect fun rememberRouter(): Router

/**
 * Shows the page of the router's current entry and cross-fades to the next one.
 * Each entry scrolls on its own, so going back lands where the reader left off.
 */
@OptIn(ExperimentalFoundationApi::class) // LocalBringIntoViewSpec
@Composable
fun PageHost(
    router: Router,
    modifier: Modifier = Modifier,
    contentTopPadding: Dp = 0.dp,
    footer: @Composable () -> Unit = {},
    page: @Composable (Route) -> Unit,
) {
    AnimatedContent(
        targetState = router.entry,
        modifier = modifier,
        transitionSpec = {
            fadeIn(animationSpec = tween(DurPage, easing = PortfolioEasing)) togetherWith
                    fadeOut(animationSpec = tween(DurPage, easing = PortfolioEasing))
        },
        label = "page",
    ) { entry ->
        val defaultBringIntoView = LocalBringIntoViewSpec.current
        val belowTheBar = with(LocalDensity.current) {
            remember(contentTopPadding, density) {
                BringIntoViewBelow(inset = contentTopPadding.toPx(), margin = BringIntoViewMargin.toPx())
            }
        }
        CompositionLocalProvider(LocalBringIntoViewSpec provides belowTheBar) {
            Column(
                // Filling the window makes the column at least that tall, and on a page shorter than
                // the window the arrangement then puts the footer at the bottom.
                modifier = Modifier.fillMaxSize().verticalScroll(entry.scrollState),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                // The inset is this scroller's alone: what scrolls inside the page has nothing over it.
                CompositionLocalProvider(LocalBringIntoViewSpec provides defaultBringIntoView) {
                    Column {
                        Spacer(Modifier.height(contentTopPadding))
                        page(entry.route)
                    }
                    footer()
                }
            }
        }
    }
}

private val BringIntoViewMargin = 12.dp

/**
 * Scrolls a focused element to where it can be seen: clear of the [inset] at the top of the viewport,
 * which the navigation bar covers, and with a [margin] around it for the focus ring.
 */
private class BringIntoViewBelow(private val inset: Float, private val margin: Float) : BringIntoViewSpec {
    override fun calculateScrollDistance(offset: Float, size: Float, containerSize: Float): Float =
        super.calculateScrollDistance(
            offset = offset - inset - margin,
            size = size + 2 * margin,
            containerSize = containerSize - inset,
        )
}
