
package com.example.bugtrackerapp.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bugtrackerapp.data.Issue
import com.example.bugtrackerapp.repository.IssueRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class IssueViewModel(
    private val repository: IssueRepository,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    val issues: Flow<List<Issue>> =
        repository.getAllIssues()

    // Preserve form values
    val title: StateFlow<String> =
        savedStateHandle.getStateFlow("title", "")

    val description: StateFlow<String> =
        savedStateHandle.getStateFlow("description", "")

    val priority: StateFlow<String> =
        savedStateHandle.getStateFlow("priority", "Medium")

    val status: StateFlow<String> =
        savedStateHandle.getStateFlow("status", "Open")

    // Update saved form values
    fun updateTitle(value: String) {
        savedStateHandle["title"] = value
    }

    fun updateDescription(value: String) {
        savedStateHandle["description"] = value
    }

    fun updatePriority(value: String) {
        savedStateHandle["priority"] = value
    }

    fun updateStatus(value: String) {
        savedStateHandle["status"] = value
    }

    // Add a new issue and schedule immediate synchronization
    fun addIssue(
        issue: Issue,
        onSaved: () -> Unit
    ) {
        viewModelScope.launch {
            repository.insertIssue(issue)
            onSaved()
        }
    }

    // Update an existing issue
    fun updateIssue(issue: Issue) {
        viewModelScope.launch {
            repository.updateIssue(issue)
        }
    }

    // Delete an issue
    fun deleteIssue(issue: Issue) {
        viewModelScope.launch {
            repository.deleteIssue(issue)
        }
    }

    // Synchronize issues
    fun syncIssues() {
        viewModelScope.launch {
            repository.syncIssues()
        }
    }
}
