package io.github.devcrocod.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalUriHandler
import io.github.devcrocod.data.SOCIAL_LINKS

/** A pill for each profile on another site. Lays nothing out itself: call it inside a row or a column. */
@Composable
fun SocialPills() {
    val uriHandler = LocalUriHandler.current
    for (link in SOCIAL_LINKS) {
        PillLink(text = link.label, onClick = { uriHandler.openUri(link.url) })
    }
}
