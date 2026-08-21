package com.example.ui.screens.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Report
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.AIRiskLevel
import com.example.data.model.AuditLog
import com.example.data.model.ModerationReport
import com.example.data.model.Post
import com.example.data.model.ReportStatus
import com.example.data.model.ReportTargetType
import com.example.data.model.Story
import com.example.data.model.User
import com.example.data.model.UserRole
import com.example.ui.components.getTimeAgo
import com.example.ui.theme.InstaBlue
import com.example.ui.theme.InstaHeartRed
import com.example.ui.theme.InstaVerifiedBlue

@Composable
fun AdminPanelScreen(
    currentUser: User?,
    allUsers: List<User>,
    reports: List<ModerationReport>,
    posts: List<Post>,
    stories: List<Story>,
    auditLogs: List<AuditLog>,
    onBack: () -> Unit,
    onResolveReport: (reportId: String, action: String, notes: String) -> Unit,
    onToggleUserBan: (User) -> Unit,
    onToggleUserVerification: (User) -> Unit,
    onChangeUserRole: (User, UserRole) -> Unit,
    onRemoveContentDirectly: (targetType: ReportTargetType, targetId: String, reason: String) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val userMap = remember(allUsers) { allUsers.associateBy { it.id } }
    val postMap = remember(posts) { posts.associateBy { it.id } }

    val pendingReports = remember(reports) { reports.filter { it.status == ReportStatus.PENDING } }
    val highRiskReports = remember(reports) { reports.filter { it.aiRiskLevel == AIRiskLevel.HIGH && it.status == ReportStatus.PENDING } }
    val bannedUsersCount = remember(allUsers) { allUsers.count { it.isBanned } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("admin_panel_screen")
    ) {
        // Top Navigation Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("admin_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Icon(Icons.Default.Security, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Admin & Moderation Console",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(InstaHeartRed.copy(alpha = 0.15f))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(
                    text = currentUser?.role?.name ?: "ADMIN",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = InstaHeartRed
                )
            }
        }

        // Executive KPI Metrics Dashboard
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            KPICard(
                title = "Pending Reports",
                value = "${pendingReports.size}",
                subtext = "${highRiskReports.size} AI High Risk",
                color = if (highRiskReports.isNotEmpty()) InstaHeartRed else InstaBlue,
                modifier = Modifier.weight(1f)
            )
            KPICard(
                title = "Active Users",
                value = "${allUsers.size}",
                subtext = "$bannedUsersCount Banned",
                color = Color(0xFF4CAF50),
                modifier = Modifier.weight(1f)
            )
            KPICard(
                title = "Published Content",
                value = "${posts.size + stories.size}",
                subtext = "${posts.size} Posts, ${stories.size} Stories",
                color = Color(0xFF9C27B0),
                modifier = Modifier.weight(1f)
            )
        }

        // Navigation Tabs (Queue, Users, Audit Logs)
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Queue")
                        if (pendingReports.isNotEmpty()) {
                            Spacer(modifier = Modifier.width(4.dp))
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(InstaHeartRed)
                                    .padding(horizontal = 5.dp, vertical = 1.dp)
                            ) {
                                Text("${pendingReports.size}", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("Users (${allUsers.size})") }
            )
            Tab(
                selected = selectedTab == 2,
                onClick = { selectedTab = 2 },
                text = { Text("Audit Logs") }
            )
        }

        // Tab Content
        when (selectedTab) {
            0 -> ModerationQueueView(
                reports = reports,
                userMap = userMap,
                postMap = postMap,
                onResolve = onResolveReport
            )
            1 -> UserManagementView(
                users = allUsers,
                onToggleBan = onToggleUserBan,
                onToggleVerify = onToggleUserVerification,
                onChangeRole = onChangeUserRole
            )
            2 -> AuditLogsView(auditLogs = auditLogs)
        }
    }
}

@Composable
fun KPICard(
    title: String,
    value: String,
    subtext: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(title, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(2.dp))
            Text(value, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = color)
            Spacer(modifier = Modifier.height(2.dp))
            Text(subtext, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun ModerationQueueView(
    reports: List<ModerationReport>,
    userMap: Map<String, User>,
    postMap: Map<String, Post>,
    onResolve: (reportId: String, action: String, notes: String) -> Unit
) {
    var statusFilter by remember { mutableStateOf("PENDING") }

    val filtered = remember(reports, statusFilter) {
        when (statusFilter) {
            "PENDING" -> reports.filter { it.status == ReportStatus.PENDING }
            "HIGH_RISK" -> reports.filter { it.aiRiskLevel == AIRiskLevel.HIGH && it.status == ReportStatus.PENDING }
            "RESOLVED" -> reports.filter { it.status == ReportStatus.RESOLVED }
            "DISMISSED" -> reports.filter { it.status == ReportStatus.DISMISSED }
            else -> reports
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(12.dp)) {
        // Filter Chips
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
        ) {
            listOf(
                "PENDING" to "Pending Queue",
                "HIGH_RISK" to "🚨 High Risk",
                "RESOLVED" to "Resolved",
                "DISMISSED" to "Dismissed",
                "ALL" to "All"
            ).forEach { (key, label) ->
                item {
                    FilterChip(
                        selected = statusFilter == key,
                        onClick = { statusFilter = key },
                        label = { Text(label, fontSize = 12.sp) }
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.fillMaxSize().padding(32.dp)
            ) {
                Text(
                    text = "🎉 Moderation queue is clear!\nNo reports under this category.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 14.sp
                )
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize().testTag("moderation_queue_list")
            ) {
                items(filtered, key = { it.id }) { report ->
                    val reportedUser = userMap[report.targetUserId]
                    val reporterUser = userMap[report.reporterUserId]
                    val targetPost = if (report.targetType == ReportTargetType.POST) postMap[report.targetId] else null

                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        modifier = Modifier.fillMaxWidth().testTag("report_card_${report.id}")
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            // Top Bar of Card (Target Type & AI Risk Level Badge)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "${report.targetType.name} REPORT",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = getTimeAgo(report.timestamp),
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                // AI Risk Badge
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(
                                            when (report.aiRiskLevel) {
                                                AIRiskLevel.HIGH -> InstaHeartRed
                                                AIRiskLevel.MEDIUM -> Color(0xFFFF9800)
                                                AIRiskLevel.LOW -> Color(0xFF2196F3)
                                            }
                                        )
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "AI: ${report.aiRiskLevel.name}",
                                        color = Color.White,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            // Offender & Reporter Info
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Reported user: ", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("@${reportedUser?.username ?: report.targetUserId}", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                Spacer(modifier = Modifier.width(12.dp))
                                Text("Reporter: ", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("@${reporterUser?.username ?: report.reporterUserId}", fontSize = 12.sp)
                            }

                            // Reason
                            Text(
                                text = "Reason: ${report.reason}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(vertical = 4.dp)
                            )

                            // Media preview if Post
                            if (targetPost != null) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(MaterialTheme.colorScheme.surface)
                                        .padding(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    AsyncImage(
                                        model = targetPost.imageUrl,
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.size(50.dp).clip(RoundedCornerShape(6.dp))
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(targetPost.caption.ifBlank { "[No caption]" }, maxLines = 2, fontSize = 11.sp)
                                        Text("${targetPost.likesCount} likes · ${targetPost.commentsCount} comments", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }

                            // Status or Action Buttons
                            if (report.status == ReportStatus.PENDING) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Button(
                                        onClick = { onResolve(report.id, "REMOVE", "Content removed due to violation") },
                                        colors = ButtonDefaults.buttonColors(containerColor = InstaHeartRed),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.weight(1f).height(34.dp).testTag("action_remove_content_${report.id}")
                                    ) {
                                        Text("Remove", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                    }

                                    Button(
                                        onClick = { onResolve(report.id, "BAN_USER", "User banned for violation") },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF424242)),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.weight(1f).height(34.dp).testTag("action_ban_user_${report.id}")
                                    ) {
                                        Text("Ban User", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                    }

                                    OutlinedButton(
                                        onClick = { onResolve(report.id, "DISMISS", "Report reviewed and dismissed") },
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.weight(1f).height(34.dp).testTag("action_dismiss_${report.id}")
                                    ) {
                                        Text("Dismiss", fontSize = 11.sp)
                                    }
                                }
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Status: ${report.status.name}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF4CAF50))
                                    Text("Resolved by @${report.resolvedByAdminId}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun UserManagementView(
    users: List<User>,
    onToggleBan: (User) -> Unit,
    onToggleVerify: (User) -> Unit,
    onChangeRole: (User, UserRole) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    val filteredUsers = remember(users, searchQuery) {
        if (searchQuery.isBlank()) users
        else users.filter { it.username.contains(searchQuery, ignoreCase = true) || it.displayName.contains(searchQuery, ignoreCase = true) }
    }

    Column(modifier = Modifier.fillMaxSize().padding(12.dp)) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search users to manage...", fontSize = 13.sp) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            shape = RoundedCornerShape(12.dp),
            singleLine = true,
            modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp).testTag("admin_user_search")
        )

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(filteredUsers, key = { it.id }) { user ->
                var roleMenuExpanded by remember { mutableStateOf(false) }

                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (user.isBanned) InstaHeartRed.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surfaceVariant
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("user_management_card_${user.username}")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            AsyncImage(
                                model = user.avatarUrl,
                                contentDescription = user.username,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.size(44.dp).clip(CircleShape)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(user.username, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    if (user.isVerified) {
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Icon(Icons.Default.CheckCircle, contentDescription = "Verified", tint = InstaVerifiedBlue, modifier = Modifier.size(14.dp))
                                    }
                                }
                                Text(
                                    "${user.displayName} · ${user.followersCount} followers",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                if (user.isBanned) {
                                    Text("⛔ BANNED ACCOUNT", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = InstaHeartRed)
                                }
                            }
                        }

                        // Actions: Role button, Verification toggle, Ban toggle
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            // Role selector button
                            Box {
                                OutlinedButton(
                                    onClick = { roleMenuExpanded = true },
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                                    modifier = Modifier.height(32.dp)
                                ) {
                                    Text(user.role.name, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }

                                DropdownMenu(
                                    expanded = roleMenuExpanded,
                                    onDismissRequest = { roleMenuExpanded = false }
                                ) {
                                    UserRole.values().forEach { role ->
                                        DropdownMenuItem(
                                            text = { Text(role.name) },
                                            onClick = {
                                                roleMenuExpanded = false
                                                onChangeRole(user, role)
                                            }
                                        )
                                    }
                                }
                            }

                            // Verify Badge Toggle
                            IconButton(onClick = { onToggleVerify(user) }, modifier = Modifier.size(32.dp)) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "Toggle Verification",
                                    tint = if (user.isVerified) InstaVerifiedBlue else Color.Gray,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            // Ban Toggle
                            IconButton(onClick = { onToggleBan(user) }, modifier = Modifier.size(32.dp)) {
                                Icon(
                                    imageVector = Icons.Default.Block,
                                    contentDescription = "Toggle Ban",
                                    tint = if (user.isBanned) InstaHeartRed else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AuditLogsView(auditLogs: List<AuditLog>) {
    if (auditLogs.isEmpty()) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.fillMaxSize().padding(32.dp)
        ) {
            Text("No administrative audit actions recorded yet.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(auditLogs, key = { it.id }) { log ->
                Card(
                    shape = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(log.actionType, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
                            Text(getTimeAgo(log.timestamp), fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Text("Target: ${log.targetDescription}", fontSize = 11.sp)
                        if (log.details.isNotBlank()) {
                            Text("Details: ${log.details}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text("Admin: @${log.adminUsername}", fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
        }
    }
}
