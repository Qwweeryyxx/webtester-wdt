package com.AkiQwer.postgetmen.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "request_history")
data class RequestEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val method: String,
    val url: String,
    val body: String?,
    val isJson: Boolean,
    val statusCode: Int?,
    val responsePreview: String?,
    val durationMs: Long?,
    val timestamp: Long,
    val scheduledIntervalSec: Long? = null
)
