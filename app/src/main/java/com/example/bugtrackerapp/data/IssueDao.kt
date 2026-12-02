
package com.example.bugtrackerapp.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface IssueDao {

    // Add a new issue
    @Insert
    suspend fun insertIssue(issue: Issue)

    // Get all active issues
    @Query("SELECT * FROM issues WHERE isDeleted = 0 ORDER BY creationDate DESC")
    fun getAllIssues(): Flow<List<Issue>>

    // Update an existing issue
    @Update
    suspend fun updateIssue(issue: Issue)

    // Delete an issue permanently
    @Delete
    suspend fun deleteIssue(issue: Issue)

    // Get all issues that need synchronization
    @Query("SELECT * FROM issues WHERE isSynced = 0")
    suspend fun getUnsyncedIssues(): List<Issue>

    // Mark an issue as synchronized
    @Query("UPDATE issues SET isSynced = 1 WHERE id = :issueId")
    suspend fun markAsSynced(issueId: Int)

    // Save the server ID after creating an issue
    @Query("UPDATE issues SET remoteId = :remoteId, isSynced = 1 WHERE id = :localId")
    suspend fun markAsSyncedWithRemoteId(
        localId: Int,
        remoteId: Int
    )

    // Remove a synchronized deleted issue
    @Query("DELETE FROM issues WHERE id = :issueId")
    suspend fun deleteIssueById(issueId: Int)


    // Find a local issue using its server ID
    @Query("SELECT * FROM issues WHERE remoteId = :remoteId LIMIT 1")
    suspend fun getIssueByRemoteId(remoteId: Int): Issue?

    // Insert or replace an issue received from the server
    @Insert(onConflict = androidx.room.OnConflictStrategy.REPLACE)
    suspend fun insertRemoteIssue(issue: Issue)

}
