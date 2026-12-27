package io.github.devcrocod.pages

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import io.github.devcrocod.components.*
import io.github.devcrocod.data.Project
import io.github.devcrocod.icons.PortfolioIcons
import io.github.devcrocod.theme.*

@Composable
fun ProjectDetailPage(
    project: Project,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val ws = windowSize
    val pagePadding = when (ws) {
        WindowSize.Compact -> PaddingValues(top = 32.dp, bottom = 64.dp)
        WindowSize.Medium -> PaddingValues(top = 40.dp, bottom = 96.dp)
        WindowSize.Expanded -> PaddingValues(top = 48.dp, bottom = 128.dp)
    }

    val uriHandler = LocalUriHandler.current
    val titleGap = ws.pick(40.dp, 48.dp, 56.dp)
    val eyebrowGap = ws.pick(12.dp, 14.dp, 16.dp)
    val metaGap = ws.pick(32.dp, 40.dp, 48.dp)
    val tagsGap = ws.pick(24.dp, 32.dp, 40.dp)
    val heroGap = ws.pick(48.dp, 60.dp, 72.dp)
    val overviewTopGap = ws.pick(64.dp, 80.dp, 96.dp)
    val codeGap = ws.pick(28.dp, 32.dp, 40.dp)
    val ctaGap = ws.pick(40.dp, 48.dp, 56.dp)

    PageContainer(modifier = modifier.padding(pagePadding)) {
        IconButton(
            icon = PortfolioIcons.ArrowLeft,
            onClick = onBack,
            contentDescription = "Back",
        )

        Spacer(Modifier.height(titleGap))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = project.year,
                style = type.eyebrow,
                color = tokens.fg3,
            )
            if (!project.stars.isNullOrBlank()) {
                Text(
                    text = "·",
                    style = type.eyebrow,
                    color = tokens.fg3,
                )
                Icon(
                    painter = PortfolioIcons.Star,
                    contentDescription = null,
                    tint = tokens.fg3,
                    modifier = Modifier.size(14.dp),
                )
                Text(
                    text = project.stars.uppercase(),
                    style = type.eyebrow,
                    color = tokens.fg3,
                )
            }
        }

        Spacer(Modifier.height(eyebrowGap))

        Text(text = project.title, style = type.projectTitle, color = tokens.fg1)

        Spacer(Modifier.height(metaGap))

        Grid(modifier = Modifier.fillMaxWidth()) {
            MetaItem(
                label = "Project",
                modifier = Modifier.span(compact = 4, medium = 4, expanded = 2),
            ) {
                Text(
                    text = project.kind.uppercase(),
                    style = type.metaValue,
                    color = tokens.fg1,
                )
            }
            val role = project.role
            if (role != null) {
                MetaItem(
                    label = "Role",
                    modifier = Modifier.span(compact = 4, medium = 4, expanded = 2),
                ) {
                    Text(
                        text = role.display.uppercase(),
                        style = type.metaValue,
                        color = tokens.fg1,
                    )
                }
            } else {
                GridOffset(expanded = 2)
            }
            MetaItem(
                label = "Link",
                modifier = Modifier.span(compact = 4, medium = 4, expanded = 4),
            ) {
                GradientUnderlineLink(
                    text = "${project.repo} ↗".uppercase(),
                    onClick = { uriHandler.openUri(project.href) },
                    style = type.metaValue,
                    color = tokens.fg1,
                    baseUnderlineColor = tokens.fg1,
                    maxLines = 1,
                    softWrap = false,
                )
            }
            GridOffset(expanded = 4)
        }

        Spacer(Modifier.height(tagsGap))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            for (tag in project.tags) Tag(text = tag, size = TagSize.Md)
        }

        Spacer(Modifier.height(heroGap))

        ProjectHero(project = project, modifier = Modifier.fillMaxWidth())

        Spacer(Modifier.height(overviewTopGap))

        Grid(modifier = Modifier.fillMaxWidth()) {
            GridOffset(expanded = 2)
            Column(modifier = Modifier.span(compact = 4, medium = 8, expanded = 8)) {
                Text(text = "Overview", style = type.sectionH3, color = tokens.fg1)
                Spacer(Modifier.height(if (ws.isCompact) 16.dp else 24.dp))
                Prose(text = project.overview ?: project.desc, style = type.proseBodyLg, color = tokens.fg1)
                Spacer(Modifier.height(codeGap))
                CodeBlock(filename = "${project.id}.kt", code = project.snippet)
                Spacer(Modifier.height(ctaGap))
                PillLink(
                    text = "Check out ${project.title}",
                    onClick = { uriHandler.openUri(project.href) },
                    size = PillSize.Lg,
                    trailing = {
                        Text(
                            text = "↗",
                            style = type.pillLabel,
                            color = tokens.fg2,
                        )
                    },
                )
            }
            GridOffset(expanded = 2)
        }
    }
}
