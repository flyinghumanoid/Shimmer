package com.flyinghumanoids.shimmer.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.flyinghumanoids.shimmer.ui.detail.DetailScreen
import com.flyinghumanoids.shimmer.ui.editor.EditorScreen
import com.flyinghumanoids.shimmer.ui.editor.ITEM_ID_ARG
import com.flyinghumanoids.shimmer.ui.home.HomeScreen

private const val HOME = "home"
private const val NEW_ITEM = "edit"
private const val EDIT_ITEM = "edit/{$ITEM_ID_ARG}"
private const val DETAIL = "detail/{$ITEM_ID_ARG}"

// One home screen (search + browse) rather than tabs: finding and adding are each one tap away.
@Composable
fun ShimmerNavHost(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    val itemIdArg = listOf(navArgument(ITEM_ID_ARG) { type = NavType.StringType })

    NavHost(navController = navController, startDestination = HOME, modifier = modifier) {
        composable(HOME) {
            HomeScreen(
                onAdd = { navController.navigate(NEW_ITEM) },
                onOpen = { id -> navController.navigate("detail/$id") },
            )
        }
        composable(NEW_ITEM) {
            EditorScreen(onDone = { navController.popBackStack() })
        }
        composable(EDIT_ITEM, arguments = itemIdArg) {
            EditorScreen(onDone = { navController.popBackStack() })
        }
        composable(DETAIL, arguments = itemIdArg) {
            DetailScreen(
                onBack = { navController.popBackStack() },
                onEdit = { id -> navController.navigate("edit/$id") },
            )
        }
    }
}
