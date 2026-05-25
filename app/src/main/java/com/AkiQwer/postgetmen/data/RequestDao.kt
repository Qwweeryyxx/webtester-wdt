package com.AkiQwer.postgetmen.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface RequestDao {

    @Query("SELECT * FROM request_history ORDER BY timestamp DESC")
    fun observeAll(): Flow<List<RequestEntity>>

    @Query("SELECT * FROM request_history WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): RequestEntity?

    @Insert
    suspend fun insert(entity: RequestEntity): Long

    @Query("DELETE FROM request_history WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM request_history")
    suspend fun clear()
}
