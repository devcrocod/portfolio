package io.github.devcrocod.data

import io.github.devcrocod.nav.Route

/** The name the site goes under: in the tab title and in the footer. */
const val SITE_NAME = "Pavel Gorgulov"

data class SocialLink(val label: String, val url: String)

/** Profiles on other sites. The fallback screen in index.html repeats these addresses. */
val SOCIAL_LINKS: List<SocialLink> = listOf(
    SocialLink("github", "https://github.com/devcrocod"),
    SocialLink("linkedin", "https://www.linkedin.com/in/pavelgorgulov/"),
)

data class NavEntry(val label: String, val route: Route)

val PrimaryNav: List<NavEntry> = listOf(
    NavEntry("work", Route.Work),
    NavEntry("info", Route.Info),
)
