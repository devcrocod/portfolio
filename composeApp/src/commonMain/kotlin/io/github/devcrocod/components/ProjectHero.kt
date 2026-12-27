package io.github.devcrocod.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import io.github.devcrocod.data.Project
import io.github.devcrocod.data.ProjectDiagram
import io.github.devcrocod.theme.ShapeCard
import io.github.devcrocod.theme.accentGlow
import io.github.devcrocod.theme.isCompact
import io.github.devcrocod.theme.tokens
import io.github.devcrocod.theme.type
import io.github.devcrocod.theme.windowSize

/**
 * The hero panel of a project page: the project's diagram when it has one,
 * otherwise an empty stage carrying the project title.
 */
@Composable
fun ProjectHero(
    project: Project,
    modifier: Modifier = Modifier,
) {
    val diagram = project.diagram
    // A flow chart needs height more than width on a phone.
    val aspectRatio = if (diagram != null && windowSize.isCompact) 5f / 6f else 16f / 9f
    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(aspectRatio)
            .clip(ShapeCard)
            .background(color = tokens.bgSubtle, shape = ShapeCard)
            .border(width = 1.dp, color = tokens.border, shape = ShapeCard),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .matchParentSize()
                .dotGrid(spacing = 24.dp, dotRadius = 0.6.dp, color = tokens.border),
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .accentGlow(
                    active = true,
                    color = project.accent.color,
                    innerAlpha = 0.22f,
                    midAlpha = 0.06f,
                    radius = { it.minDimension * 0.55f },
                    center = { Offset(it.width * 0.72f, it.height * 0.32f) },
                ),
        )
        when (diagram) {
            ProjectDiagram.KoogAgentLoop -> KoogAgentDiagram(
                accent = project.accent.color,
                modifier = Modifier.matchParentSize(),
            )

            null -> Text(
                text = project.title.uppercase(),
                style = type.cardKind.copy(letterSpacing = 0.08.em),
                color = tokens.fg3,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 28.dp, bottom = 24.dp),
            )
        }
    }
}
