package com.yariration.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.yariration.presentation.screens.animalinfo.AnimalInfoScreen
import com.yariration.presentation.screens.backup.BackupScreen
import com.yariration.presentation.screens.formulation.FormulationScreen
import com.yariration.presentation.screens.history.RationHistoryScreen
import com.yariration.presentation.screens.home.HomeScreen
import com.yariration.presentation.screens.ingredients.IngredientListScreen
import com.yariration.presentation.screens.reports.ReportsScreen
import com.yariration.presentation.screens.requirements.RequirementsScreen
import com.yariration.presentation.screens.settings.SettingsScreen
import com.yariration.presentation.viewmodel.AnimalInfoViewModel
import com.yariration.presentation.viewmodel.FormulationViewModel
import com.yariration.presentation.viewmodel.IngredientViewModel
import com.yariration.presentation.viewmodel.RequirementsViewModel

/**
 * مسیریابی اصلی برنامه
 */
@Composable
fun NavigationGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Screen.Home.route
    ) {
        composable(Screen.Home.route) {
            HomeScreen(navController = navController)
        }
        
        composable(Screen.Ingredients.route) {
            val viewModel: IngredientViewModel = viewModel()
            IngredientListScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
        
        composable(Screen.AnimalInfo.route) {
            val viewModel: AnimalInfoViewModel = viewModel()
            AnimalInfoScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
        
        composable(Screen.Requirements.route) {
            val viewModel: RequirementsViewModel = viewModel()
            RequirementsScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
        
        composable(Screen.Formulation.route) {
            val viewModel: FormulationViewModel = viewModel()
            FormulationScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
        
        composable(Screen.History.route) {
            val viewModel: FormulationViewModel = viewModel()
            RationHistoryScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
        
        composable(Screen.Reports.route) {
            val viewModel: FormulationViewModel = viewModel()
            ReportsScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
        
        composable(Screen.Backup.route) {
            BackupScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
        
        composable(Screen.Settings.route) {
            SettingsScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToBackup = { navController.navigate(Screen.Backup.route) }
            )
        }
    }
}

/**
 * تعریف مسیرها
 */
sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Ingredients : Screen("ingredients")
    object AnimalInfo : Screen("animal_info")
    object Requirements : Screen("requirements")
    object Formulation : Screen("formulation")
    object History : Screen("history")
    object Reports : Screen("reports")
    object Backup : Screen("backup")
    object Settings : Screen("settings")
}
