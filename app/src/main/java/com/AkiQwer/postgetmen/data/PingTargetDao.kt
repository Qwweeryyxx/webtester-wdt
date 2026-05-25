package com.AkiQwer.postgetmen.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface PingTargetDao {

    @Query("SELECT * FROM ping_targets ORDER BY id DESC")
    fun observeAll(): Flow<List<PingTargetEntity>>

    @Query("SELECT * FROM ping_targets WHERE enabled = 1")
    suspend fun getEnabled(): List<PingTargetEntity>

    @Query("SELECT * FROM ping_targets WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): PingTargetEntity?

    @Insert
    suspend fun insert(target: PingTargetEntity): Long

    @Update
    suspend fun update(target: PingTargetEntity)

    @Query("DELETE FROM ping_targets WHERE id = :id")
    suspend fun deleteById(id: Long)
}
