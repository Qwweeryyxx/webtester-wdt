package com.AkiQwer.postgetmen.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/**
 * Room DAO for SSH connection profiles.
 */
@Dao
interface SshTargetDao {

    /** Observe all saved SSH targets, newest first. */
    @Query("SELECT * FROM ssh_targets ORDER BY id DESC")
    fun observeAll(): Flow<List<SshTargetEntity>>

    /** Fetch a single target by its primary key. */
    @Query("SELECT * FROM ssh_targets WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): SshTargetEntity?

    /** Insert a new SSH target and return the generated row id. */
    @Insert
    suspend fun insert(target: SshTargetEntity): Long

    /** Update an existing SSH target (matched by primary key). */
    @Update
    suspend fun update(target: SshTargetEntity)

    /** Permanently remove an SSH target by id. */
    @Query("DELETE FROM ssh_targets WHERE id = :id")
    suspend fun deleteById(id: Long)
}
