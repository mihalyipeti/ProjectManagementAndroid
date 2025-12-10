package org.example.projectmanagementsystem.project.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController

@Composable
fun AppRoot() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val showDrawer = currentRoute != Screen.LoginScreen.route

    if (showDrawer) {
        AppDrawer(navController = navController) {
            NavGraph(navController)
        }
    } else {
        NavGraph(navController)
    }
}
