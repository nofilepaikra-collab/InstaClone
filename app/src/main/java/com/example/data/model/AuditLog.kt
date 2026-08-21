package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "audit_logs")
data class AuditLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val adminUsername: String,
    val actionType: String,
    val targetDescription: String,
    val timestamp: Long = System.currentTimeMillis(),
    val details: String = ""
)
