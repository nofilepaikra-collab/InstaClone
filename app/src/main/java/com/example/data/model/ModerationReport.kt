package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class ReportTargetType {
    POST,
    STORY,
    COMMENT,
    USER
}

enum class ReportStatus {
    PENDING,
    RESOLVED,
    DISMISSED
}

enum class AIRiskLevel {
    LOW,
    MEDIUM,
    HIGH
}

@Entity(tableName = "moderation_reports")
data class ModerationReport(
    @PrimaryKey val id: String,
    val targetType: ReportTargetType,
    val targetId: String,
    val targetUserId: String,
    val reporterUserId: String,
    val reason: String,
    val timestamp: Long = System.currentTimeMillis(),
    val status: ReportStatus = ReportStatus.PENDING,
    val aiRiskLevel: AIRiskLevel = AIRiskLevel.LOW,
    val aiAnalysis: String = "",
    val adminNotes: String = "",
    val resolvedByAdminId: String = "",
    val resolvedAt: Long? = null
)
