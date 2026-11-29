package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Wallet
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.AttendanceStatus
import com.example.model.CampusTab
import com.example.model.CampusUiState
import com.example.model.FinancialSummary
import com.example.model.Student
import com.example.model.UserRole
import com.example.model.formatInr
import com.example.ui.components.AttendanceTrendCard
import com.example.ui.components.ChartSlice
import com.example.ui.components.GradeDistributionDonutCard
import com.example.ui.components.SubjectScoreBarCard
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.IndigoContainer
import com.example.ui.theme.IndigoPrimary
import com.example.ui.theme.RoseAccent
import com.example.ui.theme.RoseContainer
import com.example.ui.theme.Slate50
import com.example.ui.theme.Slate500
import com.example.ui.theme.VioletContainer
import com.example.ui.theme.VioletSecondary
import com.example.ui.theme.White
import java.util.Locale

private data class KpiItem(
    val label: String,
    val value: String,
    val sub: String,
    val icon: ImageVector,
    val tint: Color,
    val bg: Color,
    val onClick: (() -> Unit)? = null,
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DashboardScreen(
    state: CampusUiState,
    activeStudent: Student?,
    financialSummary: FinancialSummary,
    campusGpa: Double,
    studentGpa: Double,
    onNavigate: (CampusTab) -> Unit,
    onOpenGradeEditor: () -> Unit,
    onOpenReportCard: (String) -> Unit,
    onOpenChannel: (String) -> Unit,
) {
    val staff = state.currentRole.isStaff
    val stu = activeStudent ?: state.students.first()

    val kpis = if (staff) {
        val todayRecs = state.attendanceRecords[state.attendanceDate] ?: emptyMap()
        val presentCount = todayRecs.values.count { it == AttendanceStatus.PRESENT || it == AttendanceStatus.LATE }
        val totalCount = todayRecs.size.coerceAtLeast(state.students.size)
        val attPct = if (todayRecs.isEmpty()) 92 else ((presentCount.toFloat() / totalCount) * 100).toInt()
        listOf(
            KpiItem("Enrolled Students", "${state.students.size}", "Grades 7–10 Active", Icons.Filled.Groups, IndigoPrimary, IndigoContainer) { onNavigate(CampusTab.ADMISSIONS) },
            KpiItem("Average Campus GPA", String.format(Locale.US, "%.2f", campusGpa), "Out of 4.00 Scale", Icons.Filled.EmojiEvents, EmeraldAccent, EmeraldContainer) { onNavigate(CampusTab.GRADEBOOK) },
            KpiItem("Today's Attendance", "$attPct%", "$presentCount/$totalCount Present", Icons.Filled.EventAvailable, VioletSecondary, VioletContainer) { onNavigate(CampusTab.ATTENDANCE) },
            KpiItem("Pending Fee Dues", formatInr(financialSummary.pendingBalance), "${formatInr(financialSummary.totalPaid)} Collected", Icons.Filled.Wallet, AmberAccent, AmberContainer) { onNavigate(CampusTab.PAYMENTS) },
        )
    } else {
        val activePasses = state.gatepasses.count { it.studentId == stu.id }
        val isLowAtt = stu.attendanceRate < 75
        listOf(
            KpiItem(
                label = if (state.currentRole == UserRole.PARENT) "${stu.name.substringBefore(" ")}'s GPA" else "My GPA",
                value = String.format(Locale.US, "%.2f", studentGpa),
                sub = "Honor Roll Standing",
                icon = Icons.Filled.EmojiEvents,
                tint = EmeraldAccent,
                bg = EmeraldContainer,
            ) { onNavigate(CampusTab.GRADEBOOK) },
            KpiItem(
                label = "Attendance Rate",
                value = "${stu.attendanceRate}%",
                sub = "${stu.presentDays}/${stu.totalDays} Days",
                icon = Icons.Filled.EventAvailable,
                tint = if (isLowAtt) RoseAccent else IndigoPrimary,
                bg = if (isLowAtt) RoseContainer else IndigoContainer,
            ) { onNavigate(CampusTab.ATTENDANCE) },
            KpiItem(
                label = "Pending Fee Balance",
                value = formatInr(financialSummary.pendingBalance),
                sub = if (financialSummary.pendingBalance > 0) "Tap to Pay Online" else "All Dues Cleared",
                icon = Icons.Filled.Wallet,
                tint = if (financialSummary.pendingBalance > 0) AmberAccent else EmeraldAccent,
                bg = if (financialSummary.pendingBalance > 0) AmberContainer else EmeraldContainer,
            ) { onNavigate(CampusTab.PAYMENTS) },
            KpiItem(
                label = "Active Gatepasses",
                value = "$activePasses",
                sub = "Digital QR Passes",
                icon = Icons.Filled.ConfirmationNumber,
                tint = VioletSecondary,
                bg = VioletContainer,
            ) { onNavigate(CampusTab.GATEPASS) },
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Welcome Header
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Welcome back, ${state.currentRole.displayName.substringBefore(" ")}",
                    style = MaterialTheme.typography.headlineMedium,
                )
                Text(
                    if (staff) {
                        "Real-time academic performance, fee collection, and parent community overview."
                    } else {
                        "Unified academic, fee payment, and campus life portal for ${stu.name} (${stu.gradeLevel})."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = Slate500,
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { onNavigate(CampusTab.PAYMENTS) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("dashboard_fees_button"),
                    ) {
                        Icon(Icons.Filled.Wallet, contentDescription = null, modifier = Modifier.size(16.dp), tint = IndigoPrimary)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (staff) "Fee Ledger" else "Pay Fees")
                    }
                    Button(
                        onClick = {
                            if (staff) onOpenGradeEditor() else onOpenReportCard(stu.id)
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = IndigoPrimary),
                        modifier = Modifier.testTag("dashboard_primary_cta"),
                    ) {
                        Icon(if (staff) Icons.Filled.Add else Icons.Filled.Description, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (staff) "Enter Grade" else "Report Card")
                    }
                }
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    val shortcuts = listOf(
                        Triple(CampusTab.ASSIGNMENTS, "Assignments", Icons.Filled.Assignment),
                        Triple(CampusTab.GRADEBOOK, "Gradebook", Icons.Filled.Book),
                        Triple(CampusTab.ATTENDANCE, "Attendance", Icons.Filled.EventAvailable),
                        Triple(CampusTab.ONLINE_EXAM, "Exams", Icons.Filled.Quiz),
                        Triple(CampusTab.COMMUNITY, "Community", Icons.Filled.Groups),
                        Triple(CampusTab.GATEPASS, "Gatepass", Icons.Filled.ConfirmationNumber),
                    )
                    shortcuts.forEach { (tab, label, icon) ->
                        AssistChip(
                            onClick = { onNavigate(tab) },
                            label = { Text(label) },
                            leadingIcon = { Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp), tint = IndigoPrimary) },
                        )
                    }
                }
            }
        }

        // Responsive KPI Grid
        item {
            BoxWithConstraints {
                val twoCol = maxWidth >= 520.dp
                if (twoCol) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        kpis.chunked(2).forEach { pair ->
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                pair.forEach { item ->
                                    KpiCard(item = item, modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        kpis.forEach { item -> KpiCard(item = item, modifier = Modifier.fillMaxWidth()) }
                    }
                }
            }
        }

        // Charts
        item {
            if (staff) {
                var aCount = 0f
                var bPlusCount = 0f
                var bCount = 0f
                var cCount = 0f
                state.grades.forEach { g ->
                    when {
                        g.weightedTotal >= 88 -> aCount += 1f
                        g.weightedTotal >= 78 -> bPlusCount += 1f
                        g.weightedTotal >= 73 -> bCount += 1f
                        else -> cCount += 1f
                    }
                }
                GradeDistributionDonutCard(
                    slices = listOf(
                        ChartSlice("A+ / A", aCount, EmeraldAccent),
                        ChartSlice("A- / B+", bPlusCount, IndigoPrimary),
                        ChartSlice("B", bCount, VioletSecondary),
                        ChartSlice("C / Below", cCount, AmberAccent),
                    ),
                    modifier = Modifier.clickable { onNavigate(CampusTab.GRADEBOOK) },
                )
            } else {
                val bars = state.grades.filter { it.studentId == stu.id }.map { g ->
                    val code = state.courses.find { it.id == g.courseId }?.code ?: g.courseId
                    code to g.weightedTotal.toFloat()
                }
                SubjectScoreBarCard(
                    bars = bars,
                    modifier = Modifier.clickable { onNavigate(CampusTab.GRADEBOOK) },
                )
            }
        }

        item {
            val trend = if (staff) {
                listOf("Jun" to 88f, "Jul" to 90f, "Aug" to 89f, "Sep" to 92f, "Oct" to 91f, "Nov" to 94f)
            } else {
                listOf("Jun" to 90f, "Jul" to 92f, "Aug" to 88f, "Sep" to 95f, "Oct" to 93f, "Nov" to stu.attendanceRate.toFloat())
            }
            AttendanceTrendCard(
                subtitle = if (staff) "Campus-wide presence (%)" else "${stu.name}'s monthly attendance (%)",
                points = trend,
                modifier = Modifier.clickable { onNavigate(CampusTab.ATTENDANCE) },
            )
        }

        // Upcoming Campus Events
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Upcoming Campus Events", style = MaterialTheme.typography.titleMedium)
                        TextButton(onClick = { onNavigate(CampusTab.CALENDAR) }) { Text("Full Calendar →") }
                    }
                    state.calendarEvents.take(3).forEach { ev ->
                        val day = ev.date.split("-").getOrNull(2) ?: "05"
                        Surface(
                            onClick = { onNavigate(CampusTab.CALENDAR) },
                            shape = RoundedCornerShape(14.dp),
                            color = Slate50,
                        ) {
                            Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Box(
                                    modifier = Modifier.size(46.dp).clip(RoundedCornerShape(12.dp)).background(IndigoPrimary),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("DEC", style = MaterialTheme.typography.labelSmall, color = White.copy(alpha = 0.8f))
                                        Text(day, style = MaterialTheme.typography.titleMedium, color = White)
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(ev.title, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("${ev.time} · ${ev.location}", style = MaterialTheme.typography.bodySmall, color = Slate500)
                                }
                                Surface(shape = RoundedCornerShape(8.dp), color = White, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)) {
                                    Text(ev.category, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        // Parent Community Highlights
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Parent Community Highlights", style = MaterialTheme.typography.titleMedium)
                            Text("Circulars, PTA announcements & class updates", style = MaterialTheme.typography.bodySmall, color = Slate500)
                        }
                        TextButton(onClick = { onNavigate(CampusTab.COMMUNITY) }) { Text("Open Hub") }
                    }
                    state.posts.take(3).forEach { post ->
                        val ch = state.channels.find { it.id == post.channelId }
                        Surface(
                            onClick = { onOpenChannel(post.channelId) },
                            shape = RoundedCornerShape(14.dp),
                            color = Slate50,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("#${ch?.name ?: "general"} · ${post.author}", style = MaterialTheme.typography.labelSmall, color = IndigoPrimary)
                                    Text(post.timestamp, style = MaterialTheme.typography.labelSmall, color = Slate500)
                                }
                                Text(post.title, style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(top = 4.dp))
                                Text(post.body, style = MaterialTheme.typography.bodySmall, color = Slate500, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 2.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KpiCard(item: KpiItem, modifier: Modifier = Modifier) {
    Surface(
        onClick = { item.onClick?.invoke() },
        enabled = item.onClick != null,
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Row(modifier = Modifier.padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
            Column(modifier = Modifier.weight(1f)) {
                Text(item.label.uppercase(), style = MaterialTheme.typography.labelSmall, color = Slate500)
                Spacer(modifier = Modifier.height(6.dp))
                Text(item.value, style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.ExtraBold)
                Spacer(modifier = Modifier.height(4.dp))
                Text(item.sub, style = MaterialTheme.typography.bodySmall, color = Slate500)
            }
            Box(
                modifier = Modifier.size(44.dp).clip(RoundedCornerShape(14.dp)).background(item.bg),
                contentAlignment = Alignment.Center,
            ) {
                Icon(item.icon, contentDescription = item.label, tint = item.tint, modifier = Modifier.size(22.dp))
            }
        }
    }
}
