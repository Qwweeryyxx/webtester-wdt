package com.AkiQwer.postgetmen.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * Single Room database for the whole app.
 *
 * Version history:
 *   1 – initial (request_history, ping_targets)
 *   2 – added ssh_targets table
 *
 * fallbackToDestructiveMigration() is used so the dev build never crashes on
 * schema changes during active development. Remove (or add proper migrations)
 * before shipping to production users.
 */
@Database(
    entities = [
        RequestEntity::class,
        PingTargetEntity::class,
        SshTargetEntity::class         // NEW in v2
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun requestDao(): RequestDao
    abstract fun pingTargetDao(): PingTargetDao
    abstract fun sshTargetDao(): SshTargetDao       // NEW in v2

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun get(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "postgetmen.db"
                )
                    // Destroys and recreates the DB if the schema version changes
                    // without a defined Migration. Fine for dev; add Migrations
                    // before releasing to production.
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
