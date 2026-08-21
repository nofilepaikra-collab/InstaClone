package com.example.data.local

import androidx.room.TypeConverter
import com.example.data.model.AIRiskLevel
import com.example.data.model.MessageType
import com.example.data.model.ReportStatus
import com.example.data.model.ReportTargetType
import com.example.data.model.UserRole

class Converters {
    @TypeConverter
    fun fromUserRole(value: UserRole): String = value.name

    @TypeConverter
    fun toUserRole(value: String): UserRole = try {
        UserRole.valueOf(value)
    } catch (e: Exception) {
        UserRole.USER
    }

    @TypeConverter
    fun fromMessageType(value: MessageType): String = value.name

    @TypeConverter
    fun toMessageType(value: String): MessageType = try {
        MessageType.valueOf(value)
    } catch (e: Exception) {
        MessageType.TEXT
    }

    @TypeConverter
    fun fromReportTargetType(value: ReportTargetType): String = value.name

    @TypeConverter
    fun toReportTargetType(value: String): ReportTargetType = try {
        ReportTargetType.valueOf(value)
    } catch (e: Exception) {
        ReportTargetType.POST
    }

    @TypeConverter
    fun fromReportStatus(value: ReportStatus): String = value.name

    @TypeConverter
    fun toReportStatus(value: String): ReportStatus = try {
        ReportStatus.valueOf(value)
    } catch (e: Exception) {
        ReportStatus.PENDING
    }

    @TypeConverter
    fun fromAIRiskLevel(value: AIRiskLevel): String = value.name

    @TypeConverter
    fun toAIRiskLevel(value: String): AIRiskLevel = try {
        AIRiskLevel.valueOf(value)
    } catch (e: Exception) {
        AIRiskLevel.LOW
    }
}
