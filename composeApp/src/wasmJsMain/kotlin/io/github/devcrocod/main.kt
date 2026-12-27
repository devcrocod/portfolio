@file:OptIn(ExperimentalWasmJsInterop::class)

package io.github.devcrocod

import androidx.compose.foundation.ComposeFoundationFlags
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.window.ComposeViewport
import io.github.devcrocod.icons.PortfolioIcons
import kotlinx.browser.window
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.preloadFont
import portfolio.composeapp.generated.resources.Res
import portfolio.composeapp.generated.resources.ibm_plex_mono_regular
import portfolio.composeapp.generated.resources.ibm_plex_sans_bold
import portfolio.composeapp.generated.resources.ibm_plex_sans_regular
import portfolio.composeapp.generated.resources.jetbrains_mono_regular
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalComposeUiApi::class, ExperimentalFoundationApi::class)
fun main() {
    // Selection auto-scroll reacts to a plain mouse press as well: SelectionContainer scrolls the page
    // towards the nearest selectable text, which can be a screen away. Most of a page here is cards
    // that are not selectable, so a click on a card or on empty space made the page jump.
    ComposeFoundationFlags.isSelectionAutoScrollEnabled = false

    ComposeViewport(viewportContainerId = "app") {
        // index.html keeps its loading screen up until there is a finished frame to replace it with.
        if (fontsReady()) {
            CompositionLocalProvider(LocalUriHandler provides NewTabUriHandler) {
                App()
            }
            LaunchedEffect(Unit) {
                withFrameNanos { } // the frame after the one that drew the app for the first time
                removeLoadingScreen()
            }
        } else {
            WarmUpIcons()
        }
    }
}

private val FontWait = 4.seconds

/**
 * Whether the fonts of the theme have arrived. Until they do, text would be set in a fallback face
 * and jump when the real one comes in, so the first frame waits for them, but not past [FontWait]:
 * a page in the wrong face is still better than no page.
 */
@OptIn(ExperimentalResourceApi::class)
@Composable
private fun fontsReady(): Boolean {
    val fonts = listOf(
        preloadFont(Res.font.ibm_plex_sans_regular, FontWeight.Normal),
        preloadFont(Res.font.ibm_plex_sans_bold, FontWeight.Bold),
        preloadFont(Res.font.ibm_plex_mono_regular, FontWeight.Normal),
        preloadFont(Res.font.jetbrains_mono_regular, FontWeight.Normal),
    )
    var waitedLongEnough by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(FontWait)
        waitedLongEnough = true
    }
    return waitedLongEnough || fonts.all { it.value != null }
}

/** Starts loading the icons while the fonts are on their way, so that they do not pop in after the first frame. */
@Composable
private fun WarmUpIcons() {
    for (icon in PortfolioIcons.resources) painterResource(icon)
}

/** Opens a link in a new tab that gets no handle on this page, which `window.open` hands out by default. */
private object NewTabUriHandler : UriHandler {
    override fun openUri(uri: String) {
        window.open(uri, "_blank", "noopener")
    }
}

private fun removeLoadingScreen() {
    js(
        """{
            const splash = document.getElementById('splash');
            if (!splash) return;
            splash.classList.add('done');
            setTimeout(() => splash.remove(), 200);
        }"""
    )
}
