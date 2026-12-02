
package com.example.bugtrackerapp.repository

import com.example.bugtrackerapp.data.Issue
import com.example.bugtrackerapp.data.IssueDao
import com.example.bugtrackerapp.network.IssueApi
import com.example.bugtrackerapp.network.IssueDto
import kotlinx.coroutines.flow.Flow

class IssueRepository(
    private val issueDao: IssueDao,
    private val issueApi: IssueApi
) {

    // Get all active issues from the local database
    fun getAllIssues(): Flow<List<Issue>> {
        return issueDao.getAllIssues()
    }

    // Insert a new issue locally
    suspend fun insertIssue(issue: Issue) {
        issueDao.insertIssue(
            issue.copy(isSynced = false)
        )
    }

    // Update an existing issue
    suspend fun updateIssue(issue: Issue) {
        issueDao.updateIssue(
            issue.copy(isSynced = false)
        )
    }

    // Mark an issue as deleted
    suspend fun deleteIssue(issue: Issue) {
        issueDao.updateIssue(
            issue.copy(
                isDeleted = true,
                isSynced = false
            )
        )
    }

    // Convert local Issue to API IssueDto
    private fun Issue.toDto(): IssueDto {
        return IssueDto(
            id = remoteId,
            title = title,
            description = description,
            priority = priority,
            status = status
        )
    }

    // Synchronize local issues with the remote server
    suspend fun syncIssues() {

        val unsyncedIssues = issueDao.getUnsyncedIssues()

        for (issue in unsyncedIssues) {

            try {

                // Handle deleted issues
                if (issue.isDeleted) {

                    val remoteId = issue.remoteId

                    if (remoteId != null) {

                        val response =
                            issueApi.deleteIssue(remoteId)

                        if (!response.isSuccessful) {
                            throw Exception(
                                "Delete synchronization failed"
                            )
                        }

                        // Fetch issues from the remote server
                        val remoteIssues = issueApi.getIssues().data

                        for (dto in remoteIssues) {
                            val remoteId = dto.id ?: continue

                            val localIssue = issueDao.getIssueByRemoteId(remoteId)

                            if (localIssue == null) {
                                issueDao.insertRemoteIssue(
                                    Issue(
                                        remoteId = remoteId,
                                        title = dto.title,
                                        description = dto.description,
                                        priority = dto.priority,
                                        status = dto.status,
                                        isSynced = true
                                    )
                                )
                            } else if (localIssue.isSynced) {
                                issueDao.updateIssue(
                                    localIssue.copy(
                                        title = dto.title,
                                        description = dto.description,
                                        priority = dto.priority,
                                        status = dto.status,
                                        isSynced = true
                                    )
                                )
                            }
                        }

                    }

                    issueDao.deleteIssueById(issue.id)

                }

                // Create a new issue on the server
                else if (issue.remoteId == null) {

                    val createdIssue =
                        issueApi.createIssue(issue.toDto())

                    val remoteId = createdIssue.data.id
                        ?: throw Exception(
                            "Server did not return an issue ID"
                        )

                    issueDao.markAsSyncedWithRemoteId(
                        issue.id,
                        remoteId
                    )
                }

                // Update an existing issue on the server
                else {

                    val response = issueApi.updateIssue(
                        issue.remoteId,
                        issue.toDto()
                    )

                    if (!response.isSuccessful) {
                        throw Exception(
                            "Update synchronization failed"
                        )
                    }

                    issueDao.markAsSynced(issue.id)
                }

            } catch (e: Exception) {

                // Stop synchronization so WorkManager can retry
                throw e
            }
        }
    }
}
