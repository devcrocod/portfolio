package io.github.devcrocod.data

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ProjectsTest {

    // The id is a path segment, and the deploy workflow reads ids out of Projects.kt with this same pattern.
    @Test
    fun idsAreUniqueAndMadeOfLowercaseLettersDigitsAndHyphens() {
        val repeated = PROJECTS.groupBy { it.id }.filterValues { it.size > 1 }.keys
        assertEquals(emptySet(), repeated, "ids used more than once")

        val pattern = Regex("[a-z0-9-]+")
        for (project in PROJECTS) {
            assertTrue(pattern.matches(project.id), "id '${project.id}'")
        }
    }

    @Test
    fun highlightsAreDifferentProjectsFromTheList() {
        assertTrue(HIGHLIGHTS.isNotEmpty())
        assertEquals(HIGHLIGHTS.distinct(), HIGHLIGHTS)
        assertTrue(PROJECTS.containsAll(HIGHLIGHTS))
    }
}
