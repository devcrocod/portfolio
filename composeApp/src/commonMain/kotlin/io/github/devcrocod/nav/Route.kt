package io.github.devcrocod.nav

sealed interface Route {
    val path: String

    data object Home : Route {
        override val path: String = "/"
    }

    data object Work : Route {
        override val path: String = "/work"
    }

    data object Info : Route {
        override val path: String = "/info"
    }

    data class ProjectDetail(val id: String) : Route {
        override val path: String = "/project/$id"
    }

    /** An address no page answers to. Keeps the [path] as it was requested, so the address bar is left alone. */
    data class NotFound(override val path: String) : Route
}

/**
 * Finds the route a location path leads to.
 *
 * Forgiving about what people and servers do to an address: letter case, a trailing slash,
 * a `.html` suffix and `/index.html` all lead to the same page.
 */
fun parsePath(rawPath: String): Route {
    val path = rawPath.trim().trim('/').lowercase().removeSuffix(".html")
    val segments = path.split('/')
    return when {
        path.isEmpty() || path == "index" -> Route.Home
        path == "work" -> Route.Work
        path == "info" -> Route.Info
        segments.size == 2 && segments[0] == "project" -> Route.ProjectDetail(id = segments[1])
        else -> Route.NotFound(rawPath)
    }
}
