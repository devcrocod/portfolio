package io.github.devcrocod

import androidx.compose.foundation.ComposeFoundationFlags
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeViewport
import kotlinx.browser.document

@OptIn(ExperimentalComposeUiApi::class, ExperimentalFoundationApi::class)
fun main() {
    // Selection auto-scroll reacts to a plain mouse press as well: SelectionContainer scrolls the page
    // towards the nearest selectable text, which can be a screen away. Most of a page here is cards
    // that are not selectable, so a click on a card or on empty space made the page jump.
    ComposeFoundationFlags.isSelectionAutoScrollEnabled = false

    ComposeViewport(viewportContainer = document.body!!) {
        App()
    }
}
