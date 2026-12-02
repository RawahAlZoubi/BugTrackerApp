
package com.example.bugtrackerapp.viewmodel

data class IssueFormState(
    val title: String = "",
    val description: String = "",
    val priority: String = "Medium",
    val status: String = "Open"
)

