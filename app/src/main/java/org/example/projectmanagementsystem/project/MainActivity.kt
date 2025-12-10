package org.example.projectmanagementsystem.project

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import dagger.hilt.android.AndroidEntryPoint
import org.example.projectmanagementsystem.project.navigation.AppRoot
import org.example.projectmanagementsystem.ui.theme.ProjectManagementSystemTheme


@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ProjectManagementSystemTheme {
                AppRoot()
            }
        }
    }

}
