
package com.example.bugtrackerapp.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.ListenableWorker
import com.example.bugtrackerapp.data.DatabaseProvider
import com.example.bugtrackerapp.network.RetrofitClient
import com.example.bugtrackerapp.repository.IssueRepository

class SyncWorker(
    context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): ListenableWorker.Result {

        return try {

            val database =
                DatabaseProvider.getDatabase(applicationContext)

            val repository = IssueRepository(
                database.issueDao(),
                RetrofitClient.api
            )

            repository.syncIssues()

            ListenableWorker.Result.success()

        } catch (e: Exception) {

            ListenableWorker.Result.retry()
        }
    }
}
