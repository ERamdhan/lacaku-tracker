package com.lacaku.tracker.ui

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.lacaku.tracker.ui.screens.AddEditScreen
import com.lacaku.tracker.ui.screens.DetailScreen
import com.lacaku.tracker.ui.screens.HomeScreen
import com.lacaku.tracker.ui.screens.StatsSettingsScreen

private object Routes {
    const val HOME = "home"
    const val ADD_EDIT = "add_edit/{itemId}"
    const val DETAIL = "detail/{itemId}"
    const val STATS = "stats"

    fun addEdit(itemId: Long = 0L) = "add_edit/$itemId"
    fun detail(itemId: Long) = "detail/$itemId"
}

@Composable
fun AppNavigation(viewModel: MediaViewModel) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Routes.HOME
    ) {
        composable(Routes.HOME) {
            HomeScreen(
                viewModel = viewModel,
                onAddClick = { navController.navigate(Routes.addEdit(0L)) },
                onItemClick = { id -> navController.navigate(Routes.detail(id)) },
                onStatsClick = { navController.navigate(Routes.STATS) }
            )
        }

        composable(
            route = Routes.ADD_EDIT,
            arguments = listOf(navArgument("itemId") { type = NavType.LongType })
        ) { backStackEntry ->
            val itemId = backStackEntry.arguments?.getLong("itemId") ?: 0L
            AddEditScreen(
                itemId = itemId,
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() },
                onOpenExisting = { existingId ->
                    navController.navigate(Routes.detail(existingId)) {
                        popUpTo(Routes.HOME)
                    }
                }
            )
        }

        composable(
            route = Routes.DETAIL,
            arguments = listOf(navArgument("itemId") { type = NavType.LongType })
        ) { backStackEntry ->
            val itemId = backStackEntry.arguments?.getLong("itemId") ?: 0L
            DetailScreen(
                itemId = itemId,
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() },
                onEditClick = { id -> navController.navigate(Routes.addEdit(id)) }
            )
        }

        composable(Routes.STATS) {
            StatsSettingsScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
