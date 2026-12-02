
package com.example.bugtrackerapp.network

data class IssueDto(

    val id: Int? = null,

    val title: String,

    val description: String,

    val priority: String,

    val status: String
)
