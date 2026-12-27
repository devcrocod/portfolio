package io.github.devcrocod

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.zIndex
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import io.github.devcrocod.chrome.*
import io.github.devcrocod.data.SITE_NAME
import io.github.devcrocod.data.findProject
import io.github.devcrocod.nav.PageHost
import io.github.devcrocod.nav.Route
import io.github.devcrocod.nav.Router
import io.github.devcrocod.nav.rememberRouter
import io.github.devcrocod.pages.HomePage
import io.github.devcrocod.pages.InfoPage
import io.github.devcrocod.pages.NotFoundPage
import io.github.devcrocod.pages.ProjectDetailPage
import io.github.devcrocod.pages.WorkPage
import io.github.devcrocod.platform.saveDarkTheme
import io.github.devcrocod.platform.savedDarkTheme
import io.github.devcrocod.platform.setDocumentTitle
import io.github.devcrocod.theme.*

@Composable
fun App() {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val sizeClass = maxWidth.toWindowSize()
        CompositionLocalProvider(LocalWindowSize provides sizeClass) {
            // Dark unless the visitor has picked otherwise; the system setting is deliberately not consulted.
            var darkTheme by remember { mutableStateOf(savedDarkTheme() ?: true) }
            var drawerOpen by remember { mutableStateOf(false) }

            LaunchedEffect(sizeClass) {
                if (!sizeClass.isCompact) drawerOpen = false
            }

            PortfolioTheme(darkTheme = darkTheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = tokens.paper,
                ) {
                    val router = rememberRouter()
                    val hazeState = rememberHazeState()

                    LaunchedEffect(router.route) {
                        drawerOpen = false
                        setDocumentTitle(router.route.documentTitle())
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(color = tokens.paper),
                    ) {
                        // The bar is composed first, so the Tab key reaches it before the page;
                        // zIndex keeps it, and the blur under it, drawn above the page.
                        Nav(
                            currentRoute = router.route,
                            onNavigate = router::navigate,
                            isDark = darkTheme,
                            onToggleDark = {
                                darkTheme = !darkTheme
                                saveDarkTheme(darkTheme)
                            },
                            menuOpen = drawerOpen,
                            onMenuClick = { drawerOpen = true },
                            modifier = Modifier
                                .zIndex(LayerNav)
                                .fillMaxWidth()
                                .align(Alignment.TopCenter)
                                // The bar lies over the page. Scrolling the page from here keeps the wheel
                                // and touch drags working on it, and stops clicks from reaching what is underneath.
                                .scrollable(
                                    state = router.entry.scrollState,
                                    orientation = Orientation.Vertical,
                                    reverseDirection = true,
                                ),
                        )
                        NavBackdrop(
                            modifier = Modifier
                                .zIndex(LayerNavBackdrop)
                                .fillMaxWidth()
                                .align(Alignment.TopCenter),
                            hazeState = hazeState,
                        )
                        // SelectionContainer is a focus target itself, so Tab stops on it once with nothing
                        // to show for it. Do not take it out of the focus order with focusProperties:
                        // that was tried, and Cmd/Ctrl+C stopped copying the selection.
                        SelectionContainer {
                            PageHost(
                                router = router,
                                modifier = Modifier.fillMaxSize().hazeSource(hazeState),
                                contentTopPadding = NavHeight,
                                footer = { Footer(onNavigate = router::navigate) },
                            ) { route ->
                                Page(route = route, router = router)
                            }
                        }
                        MobileNavDrawer(
                            open = drawerOpen,
                            currentRoute = router.route,
                            onNavigate = router::navigate,
                            onDismiss = { drawerOpen = false },
                            modifier = Modifier.zIndex(LayerDrawer).fillMaxSize(),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun Page(route: Route, router: Router) {
    when (route) {
        Route.Home -> HomePage(onNavigate = router::navigate)
        Route.Work -> WorkPage(onNavigate = router::navigate)
        Route.Info -> InfoPage()
        is Route.ProjectDetail -> {
            val project = findProject(route.id)
            if (project != null) {
                ProjectDetailPage(project = project, onBack = { router.back(fallback = Route.Work) })
            } else {
                NotFoundPage(path = route.path, onNavigate = router::navigate)
            }
        }

        is Route.NotFound -> NotFoundPage(path = route.path, onNavigate = router::navigate)
    }
}

private const val LayerNavBackdrop = 1f
private const val LayerNav = 2f
private const val LayerDrawer = 3f

private fun Route.documentTitle(): String = when (this) {
    Route.Home -> "$SITE_NAME · Kotlin developer"
    Route.Work -> "Work · $SITE_NAME"
    Route.Info -> "Info · $SITE_NAME"
    is Route.ProjectDetail -> "${findProject(id)?.title ?: "Not found"} · $SITE_NAME"
    is Route.NotFound -> "Not found · $SITE_NAME"
}
