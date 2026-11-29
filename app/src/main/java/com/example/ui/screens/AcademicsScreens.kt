package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.model.AttendanceStatus
import com.example.model.CampusUiState
import com.example.model.GradeRecord
import com.example.model.Student
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.IndigoContainer
import com.example.ui.theme.IndigoPrimary
import com.example.ui.theme.RoseAccent
import com.example.ui.theme.RoseContainer
import com.example.ui.theme.Slate100
import com.example.ui.theme.Slate50
import com.example.ui.theme.Slate500
import com.example.ui.theme.VioletContainer
import com.example.ui.theme.VioletSecondary
import com.example.ui.theme.White

@Composable
fun GradebookScreen(
    state: CampusUiState,
    activeStudent: Student?,
    onFilterChange: (String, String) -> Unit,
    onEditGrade: (GradeRecord?) -> Unit,
    onOpenReportCard: (String) -> Unit,
) {
    val staff = state.currentRole.isStaff
    val stu = activeStudent ?: state.students.first()
    val availableCourses = if (staff) state.courses else state.courses.filter { it.gradeLevel == stu.gradeLevel }
    val filtered = state.grades.filter { g ->
        if (!staff && g.studentId != stu.id) return@filter false
        if (state.gradebookFilterCourse != "all" && g.courseId != state.gradebookFilterCourse) return@filter false
        if (state.gradebookSearch.isNotBlank()) {
            val s = state.students.find { it.id == g.studentId }?.name.orEmpty()
            val c = state.courses.find { it.id == g.courseId }?.title.orEmpty()
            val q = state.gradebookSearch.trim().lowercase()
            if (!s.lowercase().contains(q) && !c.lowercase().contains(q)) return@filter false
        }
        true
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Surface(shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surface, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = state.gradebookSearch,
                        onValueChange = { onFilterChange(state.gradebookFilterCourse, it) },
                        placeholder = { Text("Filter student or subject...") },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("gradebook_search_input"),
                    )
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = state.gradebookFilterCourse == "all",
                            onClick = { onFilterChange("all", state.gradebookSearch) },
                            label = { Text("All Subjects") },
                        )
                        availableCourses.forEach { c ->
                            FilterChip(
                                selected = state.gradebookFilterCourse == c.id,
                                onClick = { onFilterChange(c.id, state.gradebookSearch) },
                                label = { Text(c.code) },
                            )
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        Button(
                            onClick = { if (staff) onEditGrade(null) else onOpenReportCard(stu.id) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("gradebook_action_button"),
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (staff) "Add / Update Grade" else "View Report Card")
                        }
                    }
                }
            }
        }

        items(filtered, key = { it.id }) { g ->
            val student = state.students.find { it.id == g.studentId }
            val course = state.courses.find { it.id == g.courseId }
            val isTop = g.weightedTotal >= 83
            val badgeBg = if (isTop) EmeraldContainer else if (g.weightedTotal >= 73) IndigoContainer else AmberContainer
            val badgeText = if (isTop) EmeraldAccent else if (g.weightedTotal >= 73) IndigoPrimary else AmberAccent

            Surface(shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surface, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(student?.name ?: "Student", style = MaterialTheme.typography.titleSmall)
                            Text("${course?.code ?: ""} · ${course?.title ?: ""}", style = MaterialTheme.typography.bodySmall, color = Slate500)
                        }
                        Surface(shape = CircleShape, color = badgeBg) {
                            Text("${g.letterGrade} (${g.weightedTotal}%)", style = MaterialTheme.typography.labelMedium, color = badgeText, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        ScorePill("Assign", "${g.assignments}%")
                        ScorePill("Quiz", "${g.quizzes}%")
                        ScorePill("Midterm", "${g.midterm}%")
                        ScorePill("Final", "${g.finalExam}%")
                    }
                    Text(g.remarks, style = MaterialTheme.typography.bodySmall, color = Slate500)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
                        if (staff) {
                            TextButton(onClick = { onEditGrade(g) }) { Text("Edit Marks") }
                        }
                        OutlinedButton(onClick = { onOpenReportCard(g.studentId) }, shape = RoundedCornerShape(10.dp)) {
                            Text("Report Card")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ScorePill(label: String, value: String) {
    Surface(shape = RoundedCornerShape(10.dp), color = Slate50) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = Slate500)
            Text(value, style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
fun AttendanceScreen(
    state: CampusUiState,
    activeStudent: Student?,
    onFilterChange: (String, String) -> Unit,
    onToggleAttendance: (String, AttendanceStatus) -> Unit,
    onSaveAndNotify: () -> Unit,
) {
    val staff = state.currentRole.isStaff
    val stu = activeStudent ?: state.students.first()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (!staff) {
            val isLow = stu.attendanceRate < 75
            item {
                Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surface, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column {
                                Text("${stu.name} — Attendance", style = MaterialTheme.typography.titleMedium)
                                Text("${stu.gradeLevel} · ${stu.presentDays}/${stu.totalDays} Days Attended", style = MaterialTheme.typography.bodySmall, color = Slate500)
                            }
                            Surface(shape = CircleShape, color = if (isLow) RoseContainer else EmeraldContainer) {
                                Text(if (isLow) "Low (<75%)" else "Good Standing", style = MaterialTheme.typography.labelSmall, color = if (isLow) RoseAccent else EmeraldAccent, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                            }
                        }
                        LinearProgressIndicator(
                            progress = { (stu.attendanceRate / 100f).coerceIn(0f, 1f) },
                            color = if (isLow) RoseAccent else EmeraldAccent,
                            trackColor = Slate100,
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                        )
                        Text("${stu.attendanceRate}% overall rate", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
            val dates = state.attendanceRecords.keys.sortedDescending()
            items(dates) { date ->
                val status = state.attendanceRecords[date]?.get(stu.id) ?: AttendanceStatus.PRESENT
                val (bg, fg) = when (status) {
                    AttendanceStatus.PRESENT -> EmeraldContainer to EmeraldAccent
                    AttendanceStatus.LATE -> AmberContainer to AmberAccent
                    AttendanceStatus.ABSENT -> RoseContainer to RoseAccent
                }
                Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surface, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)) {
                    Row(modifier = Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(date, style = MaterialTheme.typography.labelLarge)
                        Surface(shape = CircleShape, color = bg) {
                            Text(status.label, style = MaterialTheme.typography.labelSmall, color = fg, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                        }
                    }
                }
            }
        } else {
            item {
                Surface(shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surface, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Grade 10-A", "Grade 7-B").forEach { cls ->
                                FilterChip(
                                    selected = state.attendanceClass == cls,
                                    onClick = { onFilterChange(cls, state.attendanceDate) },
                                    label = { Text(cls) },
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            state.attendanceRecords.keys.sortedDescending().forEach { date ->
                                FilterChip(
                                    selected = state.attendanceDate == date,
                                    onClick = { onFilterChange(state.attendanceClass, date) },
                                    label = { Text(date.takeLast(5)) },
                                )
                            }
                        }
                        Button(
                            onClick = onSaveAndNotify,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().testTag("save_attendance_button"),
                        ) {
                            Icon(Icons.Filled.Notifications, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Save & Notify Absent Parents")
                        }
                    }
                }
            }
            val roster = state.students.filter { it.gradeLevel == state.attendanceClass }
            val dayMap = state.attendanceRecords[state.attendanceDate] ?: emptyMap()
            items(roster, key = { it.id }) { student ->
                val current = dayMap[student.id] ?: AttendanceStatus.PRESENT
                val isLow = student.attendanceRate < 75
                Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(student.name, style = MaterialTheme.typography.titleSmall)
                                    if (isLow) {
                                        Surface(shape = CircleShape, color = RoseContainer) {
                                            Text("Low (<75%)", style = MaterialTheme.typography.labelSmall, color = RoseAccent, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                        }
                                    }
                                }
                                Text("Parent: ${student.parentName} · ${student.attendanceRate}%", style = MaterialTheme.typography.bodySmall, color = Slate500)
                            }
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AttendanceStatus.entries.forEach { st ->
                                val selected = current == st
                                val activeBg = when (st) {
                                    AttendanceStatus.PRESENT -> EmeraldAccent
                                    AttendanceStatus.LATE -> AmberAccent
                                    AttendanceStatus.ABSENT -> RoseAccent
                                }
                                Surface(
                                    onClick = { onToggleAttendance(student.id, st) },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (selected) activeBg else Slate100,
                                    modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                                ) {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 10.dp)) {
                                        Text(
                                            st.label,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (selected) White else Slate500,
                                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                        )
                                    }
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
fun CoursesScreen(
    state: CampusUiState,
    activeStudent: Student?,
    onAddCourse: (String, String, String, String, String, String) -> Unit,
) {
    val staff = state.currentRole.isStaff
    val stu = activeStudent ?: state.students.first()
    val courses = if (staff) state.courses else state.courses.filter { it.gradeLevel == stu.gradeLevel }
    var showAddDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (staff) {
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    Button(onClick = { showAddDialog = true }, shape = RoundedCornerShape(12.dp)) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Add Course")
                    }
                }
            }
        }
        items(courses, key = { it.id }) { c ->
            Surface(shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surface, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Surface(shape = RoundedCornerShape(8.dp), color = Slate100) {
                            Text(c.code, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                        }
                        Surface(shape = CircleShape, color = IndigoContainer) {
                            Text(c.gradeLevel, style = MaterialTheme.typography.labelSmall, color = IndigoPrimary, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                        }
                    }
                    Text(c.title, style = MaterialTheme.typography.titleMedium)
                    Text("Faculty: ${c.instructor} · ${c.room}", style = MaterialTheme.typography.bodySmall, color = Slate500)
                    Text("Schedule: ${c.schedule}", style = MaterialTheme.typography.bodySmall, color = Slate500)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Syllabus Progress", style = MaterialTheme.typography.labelSmall, color = Slate500)
                        Text("${c.completion}%", style = MaterialTheme.typography.labelSmall, color = IndigoPrimary)
                    }
                    LinearProgressIndicator(
                        progress = { c.completion / 100f },
                        color = IndigoPrimary,
                        trackColor = Slate100,
                        modifier = Modifier.fillMaxWidth().height(7.dp).clip(CircleShape),
                    )
                }
            }
        }
    }

    if (showAddDialog) {
        var code by remember { mutableStateOf("") }
        var title by remember { mutableStateOf("") }
        var instructor by remember { mutableStateOf("") }
        var room by remember { mutableStateOf("") }
        var schedule by remember { mutableStateOf("Mon, Wed · 02:00 PM") }
        var grade by remember { mutableStateOf("Grade 10-A") }
        Dialog(onDismissRequest = { showAddDialog = false }) {
            Surface(shape = RoundedCornerShape(22.dp), color = MaterialTheme.colorScheme.surface) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Add New Course", style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(value = code, onValueChange = { code = it }, label = { Text("Code (e.g. BIO-104)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Course Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = instructor, onValueChange = { instructor = it }, label = { Text("Instructor") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = room, onValueChange = { room = it }, label = { Text("Room / Lab") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = schedule, onValueChange = { schedule = it }, label = { Text("Schedule") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Grade 10-A", "Grade 7-B").forEach { g ->
                            FilterChip(selected = grade == g, onClick = { grade = g }, label = { Text(g) })
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = { showAddDialog = false }) { Text("Cancel") }
                        Button(
                            onClick = {
                                if (code.isNotBlank() && title.isNotBlank()) {
                                    onAddCourse(code, title, instructor.ifBlank { "Faculty" }, room.ifBlank { "Room 101" }, schedule, grade)
                                    showAddDialog = false
                                }
                            },
                        ) { Text("Create") }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnlineExamScreen(
    state: CampusUiState,
    activeStudent: Student?,
    onSelectSubTab: (Int) -> Unit,
    onSelectOption: (Int, Int) -> Unit,
    onSetExamIndex: (Int) -> Unit,
    onSubmitExam: () -> Unit,
    onResetExam: () -> Unit,
    onToggleEnrollment: (String) -> Unit,
    onOpenAdmitCard: (String) -> Unit,
) {
    val stu = activeStudent ?: state.students.first()
    val enrollments = state.examEnrollments.filter { state.currentRole.isStaff || it.studentId == stu.id }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = state.examSubTab == 0, onClick = { onSelectSubTab(0) }, label = { Text("Live Online MCQ Exam") })
                FilterChip(selected = state.examSubTab == 1, onClick = { onSelectSubTab(1) }, label = { Text("Enrollment & Admit Card") })
            }
        }

        if (state.examSubTab == 0) {
            if (state.examSubmitted) {
                val qs = state.examQuestions
                val correct = qs.indices.count { idx -> state.examAnswers[idx] == qs[idx].correctIndex }
                val pct = if (qs.isEmpty()) 0 else ((correct.toFloat() / qs.size) * 100).toInt()
                item {
                    Surface(shape = RoundedCornerShape(22.dp), color = MaterialTheme.colorScheme.surface, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)) {
                        Column(modifier = Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Box(modifier = Modifier.size(64.dp).clip(RoundedCornerShape(18.dp)).background(EmeraldContainer), contentAlignment = Alignment.Center) {
                                Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = EmeraldAccent, modifier = Modifier.size(34.dp))
                            }
                            Text("Online Assessment Completed!", style = MaterialTheme.typography.headlineSmall)
                            Text("STEM & Aptitude Mock Examination · Auto-Graded", style = MaterialTheme.typography.bodySmall, color = Slate500)
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                ScorePillBox("Score", "$correct / ${qs.size}", IndigoPrimary, Modifier.weight(1f))
                                ScorePillBox("Percentage", "$pct%", EmeraldAccent, Modifier.weight(1f))
                                ScorePillBox("Status", if (pct >= 60) "PASSED" else "REVIEW", IndigoPrimary, Modifier.weight(1f))
                            }
                            Button(onClick = onResetExam, shape = RoundedCornerShape(12.dp)) { Text("Retake Practice Exam") }
                        }
                    }
                }
            } else if (state.examQuestions.isNotEmpty()) {
                val curIdx = state.examIndex.coerceIn(0, state.examQuestions.lastIndex)
                val q = state.examQuestions[curIdx]
                val mins = (state.examSecondsLeft / 60).toString().padStart(2, '0')
                val secs = (state.examSecondsLeft % 60).toString().padStart(2, '0')

                item {
                    Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surface, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)) {
                        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("Question ${curIdx + 1} of ${state.examQuestions.size}", style = MaterialTheme.typography.labelMedium, color = IndigoPrimary)
                                Surface(shape = CircleShape, color = RoseContainer) {
                                    Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Icon(Icons.Filled.Timer, contentDescription = null, tint = RoseAccent, modifier = Modifier.size(14.dp))
                                        Text("$mins:$secs", style = MaterialTheme.typography.labelSmall, color = RoseAccent)
                                    }
                                }
                            }
                            HorizontalDivider()
                            Text(q.question, style = MaterialTheme.typography.titleMedium)
                            q.options.forEachIndexed { oIdx, opt ->
                                val selected = state.examAnswers[curIdx] == oIdx
                                Surface(
                                    onClick = { onSelectOption(curIdx, oIdx) },
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (selected) IndigoContainer.copy(alpha = 0.6f) else MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) IndigoPrimary else MaterialTheme.colorScheme.outline),
                                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                                ) {
                                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Box(
                                            modifier = Modifier.size(28.dp).clip(RoundedCornerShape(8.dp)).background(if (selected) IndigoPrimary else Slate100),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Text(('A' + oIdx).toString(), style = MaterialTheme.typography.labelSmall, color = if (selected) White else Slate500)
                                        }
                                        Text(opt, style = MaterialTheme.typography.bodyMedium, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal)
                                    }
                                }
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                OutlinedButton(onClick = { onSetExamIndex(curIdx - 1) }, enabled = curIdx > 0, shape = RoundedCornerShape(12.dp)) { Text("← Previous") }
                                if (curIdx < state.examQuestions.lastIndex) {
                                    Button(onClick = { onSetExamIndex(curIdx + 1) }, shape = RoundedCornerShape(12.dp)) { Text("Next →") }
                                } else {
                                    Button(onClick = onSubmitExam, colors = ButtonDefaults.buttonColors(containerColor = EmeraldAccent), shape = RoundedCornerShape(12.dp)) { Text("Submit Exam") }
                                }
                            }
                        }
                    }
                }
                item {
                    Surface(shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surface, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Question Palette", style = MaterialTheme.typography.titleSmall)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                state.examQuestions.forEachIndexed { idx, _ ->
                                    val answered = state.examAnswers.containsKey(idx)
                                    val active = idx == curIdx
                                    Surface(
                                        onClick = { onSetExamIndex(idx) },
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (answered) EmeraldAccent else Slate50,
                                        border = BorderStroke(if (active) 2.dp else 1.dp, if (active) IndigoPrimary else MaterialTheme.colorScheme.outline),
                                        modifier = Modifier.size(48.dp),
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text("${idx + 1}", style = MaterialTheme.typography.labelMedium, color = if (answered) White else Slate500)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Winter Term 2026 Enrollment", style = MaterialTheme.typography.titleMedium)
                    Button(onClick = { onOpenAdmitCard(stu.id) }, shape = RoundedCornerShape(12.dp)) {
                        Icon(Icons.Filled.Badge, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Admit Card")
                    }
                }
            }
            items(enrollments, key = { it.id }) { en ->
                val st = state.students.find { it.id == en.studentId }
                Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)) {
                    Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${en.courseCode} · ${en.subject}", style = MaterialTheme.typography.titleSmall)
                            Text("${st?.name ?: ""} · ${en.examDate}", style = MaterialTheme.typography.bodySmall, color = Slate500)
                            Text(en.hall, style = MaterialTheme.typography.bodySmall, color = Slate500)
                        }
                        Surface(
                            onClick = { onToggleEnrollment(en.id) },
                            shape = CircleShape,
                            color = if (en.enrolled) EmeraldContainer else AmberContainer,
                            modifier = Modifier.heightIn(min = 42.dp),
                        ) {
                            Row(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                if (en.enrolled) Icon(Icons.Filled.Check, contentDescription = null, tint = EmeraldAccent, modifier = Modifier.size(14.dp))
                                Text(if (en.enrolled) "Enrolled" else "+ Enroll", style = MaterialTheme.typography.labelSmall, color = if (en.enrolled) EmeraldAccent else AmberAccent)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ScorePillBox(label: String, value: String, color: androidx.compose.ui.graphics.Color, modifier: Modifier = Modifier) {
    Surface(modifier = modifier, shape = RoundedCornerShape(12.dp), color = Slate50, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)) {
        Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = Slate500)
            Text(value, style = MaterialTheme.typography.titleMedium, color = color)
        }
    }
}

@Composable
fun AdmissionsScreen(
    state: CampusUiState,
    onUpdateStatus: (String, String) -> Unit,
    onSubmitApplication: (String, String, String, Int) -> Unit,
) {
    var showNewDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Admissions Pipeline (2027–28)", style = MaterialTheme.typography.titleMedium)
                    Text("Incoming applications, entrance scores & review stages.", style = MaterialTheme.typography.bodySmall, color = Slate500)
                }
                Button(onClick = { showNewDialog = true }, shape = RoundedCornerShape(12.dp)) {
                    Icon(Icons.Filled.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("New App")
                }
            }
        }
        items(state.admissions, key = { it.id }) { adm ->
            var stageMenu by remember { mutableStateOf(false) }
            val (bg, fg) = when (adm.status) {
                "Approved" -> EmeraldContainer to EmeraldAccent
                "Interview" -> VioletContainer to VioletSecondary
                "Doc Verification" -> AmberContainer to AmberAccent
                else -> Slate100 to Slate500
            }
            Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)) {
                Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${adm.id} · ${adm.grade}", style = MaterialTheme.typography.labelSmall, color = IndigoPrimary)
                        Text(adm.applicantName, style = MaterialTheme.typography.titleSmall)
                        Text("Guardian: ${adm.guardian} · Entrance: ${adm.entranceScore}%", style = MaterialTheme.typography.bodySmall, color = Slate500)
                    }
                    Box {
                        Surface(
                            onClick = { stageMenu = true },
                            enabled = state.currentRole.isStaff,
                            shape = CircleShape,
                            color = bg,
                            modifier = Modifier.heightIn(min = 40.dp),
                        ) {
                            Text(adm.status, style = MaterialTheme.typography.labelSmall, color = fg, modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp))
                        }
                        DropdownMenu(expanded = stageMenu, onDismissRequest = { stageMenu = false }) {
                            listOf("Applied", "Doc Verification", "Interview", "Approved").forEach { st ->
                                DropdownMenuItem(text = { Text(st) }, onClick = { stageMenu = false; onUpdateStatus(adm.id, st) })
                            }
                        }
                    }
                }
            }
        }
    }

    if (showNewDialog) {
        var name by remember { mutableStateOf("") }
        var guardian by remember { mutableStateOf("") }
        var grade by remember { mutableStateOf("Grade 10-A") }
        var score by remember { mutableStateOf("88") }
        Dialog(onDismissRequest = { showNewDialog = false }) {
            Surface(shape = RoundedCornerShape(22.dp), color = MaterialTheme.colorScheme.surface) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Submit Admission Application", style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Applicant Full Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = guardian, onValueChange = { guardian = it }, label = { Text("Parent / Guardian Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = score, onValueChange = { score = it }, label = { Text("Entrance Score %") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Grade 7-B", "Grade 10-A").forEach { g ->
                            FilterChip(selected = grade == g, onClick = { grade = g }, label = { Text(g) })
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = { showNewDialog = false }) { Text("Cancel") }
                        Button(
                            onClick = {
                                if (name.isNotBlank() && guardian.isNotBlank()) {
                                    onSubmitApplication(name, guardian, grade, score.toIntOrNull()?.coerceIn(0, 100) ?: 85)
                                    showNewDialog = false
                                }
                            },
                        ) { Text("Submit") }
                    }
                }
            }
        }
    }
}
