package com.AkiQwer.postgetmen.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "ping_targets")
data class PingTargetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val url: String,
    val intervalMinutes: Long,
    val enabled: Boolean = true,
    val lastStatus: String? = null,
    val lastCheckedAt: Long? = null,
    val lastFailureAt: Long? = null
)
