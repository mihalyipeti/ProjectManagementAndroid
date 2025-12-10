package org.example.projectmanagementsystem.project.navigation

sealed class Screen(val route: String) {
    object LoginScreen: Screen("login")
    object SettingsScreen: Screen("settings")
    object ProjectScreen: Screen("projectmanagement")

}