package com.tcm.clinical.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.tcm.clinical.ui.screen.detail.DetailScreen
import com.tcm.clinical.ui.screen.search.SearchScreen

sealed class Screen(val route: String) {
    object Search : Screen("search")
    object Detail : Screen("detail/{patientId}") {
        fun createRoute(patientId: Int) = "detail/$patientId"
    }
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Screen.Search.route
    ) {
        composable(Screen.Search.route) {
            SearchScreen(
                onPatientClick = { patientId ->
                    navController.navigate(Screen.Detail.createRoute(patientId))
                }
            )
        }

        composable(
            route = Screen.Detail.route,
            arguments = listOf(
                navArgument("patientId") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val patientId = backStackEntry.arguments?.getInt("patientId") ?: 0
            DetailScreen(
                patientId = patientId,
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}
