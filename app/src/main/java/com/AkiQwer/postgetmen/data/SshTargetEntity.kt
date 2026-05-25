package com.AkiQwer.postgetmen.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room entity representing one saved SSH connection profile.
 * Stored in the "ssh_targets" table.
 */
@Entity(tableName = "ssh_targets")
data class SshTargetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    /** Human-readable label, e.g. "Production server" */
    val name: String,
    /** Hostname or IP address */
    val host: String,
    /** SSH port (default 22) */
    val port: Int = 22,
    /** SSH username */
    val user: String,
    /** SSH password (stored in plain text — for a production app, use EncryptedSharedPreferences) */
    val password: String
)
