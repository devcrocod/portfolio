package io.github.devcrocod.pages

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.github.devcrocod.components.*
import io.github.devcrocod.data.FEATURED
import io.github.devcrocod.data.OREMIF
import io.github.devcrocod.data.PETS
import io.github.devcrocod.data.PROJECTS
import io.github.devcrocod.data.Project
import io.github.devcrocod.nav.Route
import io.github.devcrocod.theme.blockGap
import io.github.devcrocod.theme.pageVerticalPadding
import io.github.devcrocod.theme.sectionGap
import io.github.devcrocod.theme.tokens

@Composable
fun WorkPage(
    onNavigate: (Route) -> Unit,
    modifier: Modifier = Modifier,
) {
    PageContainer(modifier = modifier.padding(pageVerticalPadding())) {
        PageTitle(text = "Work", count = PROJECTS.size)

        ProjectSection("featured", FEATURED, CardSize.Lg, expandedSpan = 6, onNavigate)
        ProjectSection("pets · oremif", OREMIF, CardSize.Lg, expandedSpan = 6, onNavigate)
        ProjectSection("pets · personal", PETS, CardSize.Md, expandedSpan = 4, onNavigate)
    }
}

/**
 * A titled group of project cards under a rule.
 * [expandedSpan] is how many grid columns a card takes in a wide window.
 */
@Composable
private fun ProjectSection(
    title: String,
    projects: List<Project>,
    cardSize: CardSize,
    expandedSpan: Int,
    onNavigate: (Route) -> Unit,
) {
    Spacer(Modifier.height(sectionGap()))
    HorizontalDivider(color = tokens.fg1)
    Spacer(Modifier.height(blockGap()))

    Eyebrow(title)
    Spacer(Modifier.height(blockGap()))
    Grid(modifier = Modifier.fillMaxWidth()) {
        for (project in projects) {
            CodeCard(
                project = project,
                modifier = Modifier.span(compact = 4, medium = 4, expanded = expandedSpan),
                size = cardSize,
                onClick = { onNavigate(Route.ProjectDetail(project.id)) },
            )
        }
    }
}
