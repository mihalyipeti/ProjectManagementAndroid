package org.example.projectmanagementsystem.project.feature.projectmanagement.viewmodel

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import org.example.api.ProjectManagementApi
import org.example.model.ChannelTypeAbbreviation
import org.example.model.ProjectDropDownItem
import javax.inject.Inject

@HiltViewModel
class ProjectViewModel @Inject constructor(
    private val projectManagementApi: ProjectManagementApi
): ViewModel() {

    var projectDropDownItems by mutableStateOf<List<ProjectDropDownItem>>(emptyList())
        private set

    var selectedProjectId by mutableIntStateOf(0)

    init {
        loadProjects()
    }

    private fun loadProjects() {
        viewModelScope.launch {
            try {
                projectDropDownItems =
                    projectManagementApi.getProjectsDropDownItems(ChannelTypeAbbreviation.MBL).execute().body()?.projects ?: emptyList()
            }
            catch (e: Exception) {
                Log.e("ProjectViewModel", "Error loading projects", e)
            }
        }
    }

}