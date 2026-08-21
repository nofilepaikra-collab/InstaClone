package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.AuditLog
import com.example.data.model.ModerationReport
import com.example.data.model.ReportStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface ModerationDao {
    @Query("SELECT * FROM moderation_reports ORDER BY timestamp DESC")
    fun getAllReports(): Flow<List<ModerationReport>>

    @Query("SELECT * FROM moderation_reports WHERE status = :status ORDER BY timestamp DESC")
    fun getReportsByStatus(status: ReportStatus): Flow<List<ModerationReport>>

    @Query("SELECT * FROM moderation_reports WHERE id = :reportId")
    suspend fun getReportById(reportId: String): ModerationReport?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReport(report: ModerationReport)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReports(reports: List<ModerationReport>)

    @Update
    suspend fun updateReport(report: ModerationReport)

    @Query("UPDATE moderation_reports SET status = :status, resolvedByAdminId = :adminId, resolvedAt = :resolvedAt, adminNotes = :notes WHERE id = :reportId")
    suspend fun resolveReport(reportId: String, status: ReportStatus, adminId: String, resolvedAt: Long, notes: String)

    @Query("SELECT COUNT(*) FROM moderation_reports WHERE status = 'PENDING'")
    fun getPendingReportCount(): Flow<Int>

    // Audit Logs
    @Query("SELECT * FROM audit_logs ORDER BY timestamp DESC")
    fun getAllAuditLogs(): Flow<List<AuditLog>>

    @Insert
    suspend fun insertAuditLog(log: AuditLog)
}
