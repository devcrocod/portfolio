package io.github.devcrocod.nav

import kotlin.test.Test
import kotlin.test.assertEquals

class RouterTest {

    /** Behaves like the browser: a push cuts off the entries ahead, a step back only moves the cursor. */
    private class FakeHistory(startPath: String) : SessionHistory {
        private class Entry(val path: String, val position: Int?)

        private val entries = mutableListOf(Entry(startPath, position = null))
        private var index = 0

        val paths: List<String> get() = entries.map { it.path }

        override val path: String get() = entries[index].path
        override val position: Int? get() = entries[index].position

        override fun push(path: String, position: Int) {
            while (entries.lastIndex > index) entries.removeAt(entries.lastIndex)
            entries += Entry(path, position)
            index++
        }

        override fun replace(path: String, position: Int) {
            entries[index] = Entry(path, position)
        }

        override fun back() {
            if (index > 0) index--
        }
    }

    private val koog = Route.ProjectDetail("koog")

    @Test
    fun navigateAddsAnEntryAndBackReturnsToThePreviousPage() {
        val history = FakeHistory("/")
        val router = Router(history)

        router.navigate(Route.Work)
        router.navigate(koog)

        assertEquals(koog, router.route)
        assertEquals(listOf("/", "/work", "/project/koog"), history.paths)

        router.back(fallback = Route.Home)
        router.syncWithHistory() // in the browser the popstate event does this

        assertEquals(Route.Work, router.route)
        assertEquals(listOf("/", "/work", "/project/koog"), history.paths)
    }

    @Test
    fun backOpensTheFallbackWhenTheVisitStartedOnThePage() {
        val history = FakeHistory("/project/koog")
        val router = Router(history)
        assertEquals(koog, router.route)

        router.back(fallback = Route.Work)

        assertEquals(Route.Work, router.route)
        assertEquals(listOf("/project/koog", "/work"), history.paths)
    }
}
