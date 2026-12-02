
package com.example.bugtrackerapp.data

import android.content.Context
import androidx.room.Room

object DatabaseProvider {

    @Volatile
    private var INSTANCE: IssueDatabase? = null

    fun getDatabase(context: Context): IssueDatabase {

        return INSTANCE ?: synchronized(this) {

            val instance = Room.databaseBuilder(
                context.applicationContext,
                IssueDatabase::class.java,
                "bug_tracker_database"
            )
                .addMigrations(IssueDatabase.MIGRATION_1_2)
                .build()

            INSTANCE = instance
            instance
        }
    }
}
