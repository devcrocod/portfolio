package io.github.devcrocod.nav

import io.github.devcrocod.data.PROJECTS
import kotlin.test.Test
import kotlin.test.assertEquals

class RouteTest {

    @Test
    fun everyRoutePathLeadsBackToTheRoute() {
        val routes = listOf(Route.Home, Route.Work, Route.Info) + PROJECTS.map { Route.ProjectDetail(it.id) }
        for (route in routes) {
            assertEquals(route, parsePath(route.path), route.path)
        }
    }

    @Test
    fun trailingSlashCaseAndHtmlSuffixDoNotMatter() {
        assertEquals(Route.Home, parsePath("/index.html"))
        assertEquals(Route.Work, parsePath("/Work/"))
        assertEquals(Route.Info, parsePath("/info.html"))
        assertEquals(Route.ProjectDetail("kotlin-sdk"), parsePath("/project/Kotlin-SDK.html"))
    }

    @Test
    fun unknownAddressIsNotFoundAndKeepsItsPath() {
        for (path in listOf("/nope", "/work/extra", "/project", "/project/koog/extra")) {
            assertEquals(Route.NotFound(path), parsePath(path), path)
        }
    }
}
