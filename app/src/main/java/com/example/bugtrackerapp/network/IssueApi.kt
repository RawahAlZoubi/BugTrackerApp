
package com.example.bugtrackerapp.network

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface IssueApi {

    // Get all issues from the server
    @GET("issues")
    suspend fun getIssues(): IssueListResponse

    // Create a new issue
    @POST("issues")
    suspend fun createIssue(
        @Body issue: IssueDto
    ): IssueResponse

    // Update an existing issue
    @PUT("issues/{id}")
    suspend fun updateIssue(
        @Path("id") id: Int,
        @Body issue: IssueDto
    ): Response<Unit>

    // Delete an issue
    @DELETE("issues/{id}")
    suspend fun deleteIssue(
        @Path("id") id: Int
    ): Response<Unit>
}

