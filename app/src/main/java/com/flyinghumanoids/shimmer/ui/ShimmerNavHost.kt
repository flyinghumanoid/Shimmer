package com.flyinghumanoids.shimmer.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.flyinghumanoids.shimmer.ui.capture.CaptureScreen
import com.flyinghumanoids.shimmer.ui.catalog.CatalogBrowseScreen
import com.flyinghumanoids.shimmer.ui.search.SearchScreen

private sealed class TopLevelDestination(val route: String, val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
    data object Catalog : TopLevelDestination("catalog", "Catalog", Icons.Filled.Category)
    data object Capture : TopLevelDestination("capture", "Capture", Icons.Filled.AddAPhoto)
    data object Search : TopLevelDestination("search", "Search", Icons.Filled.Search)
}

private val topLevelDestinations = listOf(
    TopLevelDestination.Catalog,
    TopLevelDestination.Capture,
    TopLevelDestination.Search,
)

@Composable
fun ShimmerNavHost(modifier: Modifier = Modifier) {
    val navController = rememberNavController()

    Scaffold(
        modifier = modifier,
        bottomBar = {
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentDestination = navBackStackEntry?.destination

            NavigationBar {
                topLevelDestinations.forEach { destination ->
                    val selected = currentDestination?.hierarchy?.any { it.route == destination.route } == true
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            navController.navigate(destination.route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(destination.icon, contentDescription = destination.label) },
                        label = { Text(destination.label) },
                    )
                }
            }
        },
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = TopLevelDestination.Catalog.route,
            modifier = Modifier.padding(padding),
        ) {
            composable(TopLevelDestination.Catalog.route) { CatalogBrowseScreen() }
            composable(TopLevelDestination.Capture.route) { CaptureScreen() }
            composable(TopLevelDestination.Search.route) { SearchScreen() }
        }
    }
}
