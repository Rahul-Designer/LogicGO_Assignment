package com.company.logicgo_assignment.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.company.logicgo_assignment.model.AppCategory
import com.company.logicgo_assignment.screens.CategoryDetailScreen
import com.company.logicgo_assignment.screens.HomeScreen
import com.company.logicgo_assignment.screens.LimitReachedScreen
import com.company.logicgo_assignment.screens.ManageLimitScreen
import com.company.logicgo_assignment.screens.PermissionScreen
import com.company.logicgo_assignment.screens.SplashScreen
import com.company.logicgo_assignment.viewModels.HomeViewModel
import com.company.logicgo_assignment.viewModels.LimitViewModel

@Composable
fun AppNavigation() {

    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "splash") {

        composable("splash") {
            SplashScreen(onNavigate = { destination ->
                when (destination) {
                    "home" -> {
                        navController.navigate("home") {
                            popUpTo("splash") { inclusive = true } // Splash hata do
                        }
                    }

                    "permission" -> {
                        navController.navigate("permission") {
                            popUpTo("splash") { inclusive = true }
                        }
                    }
                }
            })
        }

        composable("permission") {
            PermissionScreen(navController)
        }

        composable("home") { backStackEntry ->
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry("home")
            }
            val limitViewModel: LimitViewModel = hiltViewModel(parentEntry)
            HomeScreen(
                navController,
                limitViewModel = limitViewModel,
                onManageLimits = { appCategory ->
                    navController.navigate("manage_limit/${appCategory.name}")
                }
            )
        }

        composable("category/{category}") { backStackEntry ->
            val categoryName = backStackEntry.arguments?.getString("category") ?: ""

            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry("home")
            }

            val viewModel: HomeViewModel = hiltViewModel(parentEntry)
            val limitViewModel: LimitViewModel = hiltViewModel(parentEntry)
            CategoryDetailScreen(navController, categoryName, viewModel, limitViewModel)
        }

        composable(
            route = "manage_limit/{category}",
            arguments = listOf(navArgument("category") { type = NavType.StringType })
        ) { backStackEntry ->

            val categoryName = backStackEntry.arguments?.getString("category") ?: ""
            val category = AppCategory.valueOf(categoryName)

            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry("home")
            }
            val viewModel: LimitViewModel = hiltViewModel(parentEntry)

            ManageLimitScreen(
                navController = navController,
                viewModel = viewModel
            )
        }

        composable(
            route = "limit_reached/{category}",
            arguments = listOf(navArgument("category") { type = NavType.StringType })
        ) { backStackEntry ->

            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry("home")
            }

            val limitViewModel: LimitViewModel = hiltViewModel(parentEntry)
            val viewModel: HomeViewModel = hiltViewModel(parentEntry)

            LimitReachedScreen(
                navController = navController,
                categoryName = backStackEntry.arguments?.getString("category") ?: "",
                viewModel = viewModel,
                limitViewModel = limitViewModel
            )
        }
    }

}