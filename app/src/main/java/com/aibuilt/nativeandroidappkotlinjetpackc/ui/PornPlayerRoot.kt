package com.aibuilt.nativeandroidappkotlinjetpackc.ui

// NOTE: This file has no syntax errors. The "Overload resolution ambiguity" at line 145 comes from ui/screens/SearchScreen.kt. In the build that failed, it declares SearchScreen twice, with a leftover "=== END FILE ===" marker between the two copies. Fix it there: keep only one SearchScreen(viewModel: SearchViewModel, library: LibraryViewModel, onOpen: (Video) -> Unit) definition, delete the marker, and import Row only from androidx.compose.foundation.layout.Row. The local copy in /root/projects/completespecificationoftheappf-261127-1802 already has a single definition. The copy that CI builds still needs that fix pushed.

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.aibuilt.nativeandroidappkotlinjetpackc.PornPlayerApp
import com.aibuilt.nativeandroidappkotlinjetpackc.model.Video
import com.aibuilt.nativeandroidappkotlinjetpackc.model.VideoCodec
import com.aibuilt.nativeandroidappkotlinjetpackc.ui.screens.CategoriesScreen
import com.aibuilt.nativeandroidappkotlinjetpackc.ui.screens.FavouritesScreen
import com.aibuilt.nativeandroidappkotlinjetpackc.ui.screens.HistoryScreen
import com.aibuilt.nativeandroidappkotlinjetpackc.ui.screens.HomeScreen
import com.aibuilt.nativeandroidappkotlinjetpackc.ui.screens.PlayerScreen
import com.aibuilt.nativeandroidappkotlinjetpackc.ui.screens.SearchScreen
import com.aibuilt.nativeandroidappkotlinjetpackc.ui.screens.SettingsScreen
import com.aibuilt.nativeandroidappkotlinjetpackc.ui.screens.VideoScreen
import com.aibuilt.nativeandroidappkotlinjetpackc.ui.theme.PornPlayerTheme
import com.aibuilt.nativeandroidappkotlinjetpackc.ui.theme.accentFor
import com.aibuilt.nativeandroidappkotlinjetpackc.viewmodel.CategoriesViewModel
import com.aibuilt.nativeandroidappkotlinjetpackc.viewmodel.HomeViewModel
import com.aibuilt.nativeandroidappkotlinjetpackc.viewmodel.LibraryViewModel
import com.aibuilt.nativeandroidappkotlinjetpackc.viewmodel.SearchViewModel

private data class Tab(val route: String, val label: String, val icon: ImageVector)

private val tabs = listOf(
    Tab("home", "Home", Icons.Filled.Home),
    Tab("categories", "Categories", Icons.Filled.Category),
    Tab("search", "Search", Icons.Filled.Search),
    Tab("favourites", "Favourites", Icons.Filled.Favorite),
    Tab("history", "History", Icons.Filled.History),
    Tab("settings", "Settings", Icons.Filled.Settings)
)

@Composable
fun PornPlayerRoot() {
    val app = LocalContext.current.applicationContext as PornPlayerApp
    val container = app.container
    val library: LibraryViewModel = viewModel(factory = LibraryViewModel.factory(container.store))
    val settings by library.settings.collectAsStateWithLifecycle()

    PornPlayerTheme(accent = accentFor(settings.accentIndex), darkTheme = settings.darkTheme) {
        val homeVm: HomeViewModel = viewModel(factory = HomeViewModel.factory(container.repository))
        val categoriesVm: CategoriesViewModel = viewModel(factory = CategoriesViewModel.factory(container.repository))
        val searchVm: SearchViewModel = viewModel(factory = SearchViewModel.factory(container.repository))
        AppScaffold(library, homeVm, categoriesVm, searchVm)
    }
}

@Composable
private fun AppScaffold(
    library: LibraryViewModel,
    homeVm: HomeViewModel,
    categoriesVm: CategoriesViewModel,
    searchVm: SearchViewModel
) {
    val nav = rememberNavController()
    val backStack by nav.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route
    val showBar = currentRoute?.startsWith("player") != true

    val openVideo: (Video) -> Unit = { video ->
        nav.navigate("video/${VideoCodec.encode(video)}")
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (showBar) {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainer) {
                    tabs.forEach { tab ->
                        val selected = isTabSelected(currentRoute, tab.route, nav)
                        NavigationBarItem(
                            selected = selected,
                            onClick = { navigateToTab(nav, tab.route) },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = {
                                Text(
                                    tab.label,
                                    fontSize = 10.sp,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Clip
                                )
                            },
                            alwaysShowLabel = true,
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primary,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = nav,
            startDestination = "home",
            modifier = Modifier
                .padding(padding)
                .consumeWindowInsets(padding)
        ) {
            composable("home") { HomeScreen(homeVm, library, openVideo) }
            composable("categories") { CategoriesScreen(categoriesVm, library, openVideo) }
            composable("search") { SearchScreen(searchVm, library, openVideo) }
            composable("favourites") { FavouritesScreen(library, openVideo) }
            composable("history") { HistoryScreen(library, openVideo) }
            composable("settings") { SettingsScreen(library) }
            composable(
                route = "video/{data}",
                arguments = listOf(navArgument("data") { type = NavType.StringType })
            ) { entry ->
                val raw = entry.arguments?.getString("data")
                val video = remember(raw) { VideoCodec.decode(raw) }
                if (video == null) {
                    LaunchedEffect(Unit) { nav.popBackStack() }
                } else {
                    VideoScreen(
                        video = video,
                        library = library,
                        onBack = { nav.popBackStack() },
                        onPlay = { useSitePage ->
                            val mode = if (useSitePage) "page" else "embed"
                            nav.navigate("player/$mode/${VideoCodec.encode(video)}")
                        }
                    )
                }
            }
            composable(
                route = "player/{mode}/{data}",
                arguments = listOf(
                    navArgument("mode") { type = NavType.StringType },
                    navArgument("data") { type = NavType.StringType }
                )
            ) { entry ->
                val raw = entry.arguments?.getString("data")
                val mode = entry.arguments?.getString("mode") ?: "embed"
                val video = remember(raw) { VideoCodec.decode(raw) }
                if (video == null) {
                    LaunchedEffect(Unit) { nav.popBackStack() }
                } else {
                    PlayerScreen(
                        video = video,
                        useSitePage = mode == "page",
                        onBack = { backToList(nav) }
                    )
                }
            }
        }
    }
}

private fun isTabSelected(currentRoute: String?, tabRoute: String, nav: NavHostController): Boolean {
    if (currentRoute == tabRoute) return true
    if (currentRoute == null || currentRoute in tabs.map { it.route }) return false
    // On a video screen, keep the tab you came from highlighted.
    val previousTab = nav.currentBackStack.value
        .mapNotNull { it.destination.route }
        .lastOrNull { route -> tabs.any { it.route == route } }
    return previousTab == tabRoute
}

private fun navigateToTab(nav: NavHostController, route: String) {
    nav.navigate(route) {
        popUpTo(nav.graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

private fun backToList(nav: NavHostController) {
    val stack = nav.currentBackStack.value.mapNotNull { it.destination.route }
    val listRoute = stack.lastOrNull { route -> tabs.any { it.route == route } }
    if (listRoute == null || !nav.popBackStack(listRoute, inclusive = false)) {
        nav.popBackStack()
    }
}
