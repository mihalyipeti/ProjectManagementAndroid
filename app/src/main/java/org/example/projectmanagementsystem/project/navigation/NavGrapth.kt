package org.example.projectmanagementsystem.project.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import org.example.projectmanagementsystem.project.feature.projectmanagement.ui.ProjectScreen
import org.example.projectmanagementsystem.project.techcore.auth.ui.LoginScreen
import org.example.projectmanagementsystem.project.feature.settings.ui.SettingsScreen

@Composable
fun NavGraph(
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = Screen.LoginScreen.route
    ) {
        composable(Screen.LoginScreen.route) {
            LoginScreen(onLoginSuccess = {
                navController.navigate("settings")
            })
        }
        composable(Screen.SettingsScreen.route) {
            SettingsScreen()
        }
        composable(Screen.ProjectScreen.route) {
            ProjectScreen()
        }
    }
}