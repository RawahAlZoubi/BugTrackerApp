
package com.example.bugtrackerapp.data

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [Issue::class],
    version = 2,
    exportSchema = false
)
abstract class IssueDatabase : RoomDatabase() {

    abstract fun issueDao(): IssueDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE issues ADD COLUMN remoteId INTEGER"
                )
            }
        }
    }
}
