
package com.example.bugtrackerapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import com.example.bugtrackerapp.repository.IssueRepository

class IssueViewModelFactory(
    private val repository: IssueRepository
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {
        throw IllegalStateException(
            "CreationExtras are required to create IssueViewModel"
        )
    }

    override fun <T : ViewModel> create(
        modelClass: Class<T>,
        extras: CreationExtras
    ): T {
        if (modelClass.isAssignableFrom(IssueViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return IssueViewModel(
                repository,
                extras.createSavedStateHandle()
            ) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
