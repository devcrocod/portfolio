package io.github.devcrocod.pages

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.devcrocod.components.Eyebrow
import io.github.devcrocod.components.PageContainer
import io.github.devcrocod.components.PillLink
import io.github.devcrocod.nav.Route
import io.github.devcrocod.theme.pageVerticalPadding
import io.github.devcrocod.theme.sectionGap
import io.github.devcrocod.theme.tokens
import io.github.devcrocod.theme.type

/** Shown for an address that leads nowhere; [path] is that address. */
@Composable
fun NotFoundPage(
    path: String,
    onNavigate: (Route) -> Unit,
    modifier: Modifier = Modifier,
) {
    PageContainer(modifier = modifier.padding(pageVerticalPadding())) {
        Eyebrow("404")
        Spacer(Modifier.height(18.dp))
        Text(text = "There is no page at this address.", style = type.heroH1, color = tokens.fg1)
        Spacer(Modifier.height(16.dp))
        Text(
            text = path,
            style = type.code,
            color = tokens.fg3,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )

        Spacer(Modifier.height(sectionGap()))
        Eyebrow("go to")
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            PillLink(text = "home", onClick = { onNavigate(Route.Home) })
            PillLink(text = "work", onClick = { onNavigate(Route.Work) })
        }
    }
}
