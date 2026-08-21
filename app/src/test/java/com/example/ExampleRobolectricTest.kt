package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.model.AIRiskLevel
import com.example.data.model.ReportTargetType
import com.example.data.model.UserRole
import com.example.data.repository.InstagramRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Instagram", appName)
    }

    @Test
    fun `verify database seeding and moderation heuristics`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = AppDatabase.getDatabase(context)
        val repository = InstagramRepository(db)

        // Verify users were seeded
        val users = repository.allUsers.first()
        assertTrue(users.isNotEmpty())

        // Verify posts were seeded
        val posts = repository.feedPosts.first()
        assertTrue(posts.isNotEmpty())

        // Submit high risk report
        val report = repository.submitReport(
            targetType = ReportTargetType.POST,
            targetId = posts.first().id,
            targetUserId = posts.first().userId,
            reporterUserId = "user_me",
            reason = "This post contains extreme hate speech and threats"
        )
        assertNotNull(report)
        assertEquals(AIRiskLevel.HIGH, report.aiRiskLevel)

        // Resolve report by banning user
        repository.resolveReport(
            reportId = report.id,
            action = "BAN_USER",
            adminId = "user_me",
            adminUsername = "alex.creates",
            notes = "User banned"
        )

        val updatedReports = repository.allReports.first()
        val resolvedReport = updatedReports.find { it.id == report.id }
        assertNotNull(resolvedReport)
    }
}
