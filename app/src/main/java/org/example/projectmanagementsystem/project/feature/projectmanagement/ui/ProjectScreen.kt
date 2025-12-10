package org.example.projectmanagementsystem.project.feature.projectmanagement.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import org.example.projectmanagementsystem.project.feature.projectmanagement.viewmodel.ProjectViewModel

@Composable
fun ProjectScreen(
    viewModel: ProjectViewModel = hiltViewModel(),
) {

    Column(Modifier.padding(16.dp)) {

        // Project selector
        ProjectDropdown(
            projects = viewModel.projectDropDownItems,
            selectedProjectId = viewModel.selectedProjectId,
            onSelected = { viewModel.selectedProjectId = it }
        )

        Spacer(Modifier.height(12.dp))

        Button(
            onClick = {  }
        ) {
            Text("Fetch tasks")
        }

        Spacer(Modifier.height(24.dp))

    }

}
