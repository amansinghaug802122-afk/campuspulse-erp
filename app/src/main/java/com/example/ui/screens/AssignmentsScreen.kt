package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.model.AssignmentItem
import com.example.model.AssignmentSubmission
import com.example.model.AssignmentSubmissionStatus
import com.example.model.CampusUiState
import com.example.model.Course
import com.example.model.Student
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.IndigoContainer
import com.example.ui.theme.IndigoPrimary
import com.example.ui.theme.Slate50
import com.example.ui.theme.Slate500
import com.example.ui.theme.VioletContainer
import com.example.ui.theme.VioletSecondary

@Composable
fun AssignmentsScreen(
    state: CampusUiState,
    activeStudent: Student?,
    onFilterCourseChange: (String) -> Unit,
    onShareAssignment: (String, String, String, String, Int, String) -> Unit,
    onSubmitWork: (String, String, String, String) -> Unit,
    onGradeSubmission: (String, String, Int, String) -> Unit,
    onNotifyToast: (String) -> Unit,
) {
    val context = LocalContext.current
    val staff = state.currentRole.isStaff
    val stu = activeStudent ?: state.students.first()
    val availableCourses = if (staff) state.courses else state.courses.filter { it.gradeLevel == stu.gradeLevel }

    val visibleAssignments = state.assignments.filter { item ->
        val matchesRole = staff || item.gradeLevel == stu.gradeLevel
        val matchesCourse = state.assignmentFilterCourse == "all" || item.courseId == state.assignmentFilterCourse
        matchesRole && matchesCourse
    }

    var showShareDialog by remember { mutableStateOf(false) }
    var submitTarget by remember { mutableStateOf<AssignmentItem?>(null) }
    var reviewTarget by remember { mutableStateOf<AssignmentItem?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Assignments & Class Sharing", style = MaterialTheme.typography.titleMedium)
                            Text(
                                if (staff) {
                                    "Share assignments with students and review submitted work."
                                } else {
                                    "Shared by teachers for ${stu.name} (${stu.gradeLevel})."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = Slate500,
                            )
                        }
                        if (staff) {
                            Button(
                                onClick = { showShareDialog = true },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.testTag("share_assignment_button"),
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Share New")
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        FilterChip(
                            selected = state.assignmentFilterCourse == "all",
                            onClick = { onFilterCourseChange("all") },
                            label = { Text("All (${visibleAssignments.size})") },
                        )
                        availableCourses.forEach { course ->
                            FilterChip(
                                selected = state.assignmentFilterCourse == course.id,
                                onClick = { onFilterCourseChange(course.id) },
                                label = { Text(course.code) },
                            )
                        }
                    }
                }
            }
        }

        if (visibleAssignments.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                ) {
                    Text(
                        "No assignments shared for this filter yet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Slate500,
                        modifier = Modifier.fillMaxWidth().padding(24.dp),
                    )
                }
            }
        }

        items(visibleAssignments, key = { it.id }) { item ->
            val course = state.courses.find { it.id == item.courseId }
            val mySubmission = if (!staff) item.submissions.find { it.studentId == stu.id } else null
            val totalClassStudents = state.students.count { it.gradeLevel == item.gradeLevel }.coerceAtLeast(1)

            val (badgeBg, badgeFg, badgeLabel) = if (staff) {
                val count = item.submissions.size
                Triple(IndigoContainer, IndigoPrimary, "$count/$totalClassStudents Submitted")
            } else {
                when (mySubmission?.status) {
                    AssignmentSubmissionStatus.GRADED -> Triple(
                        EmeraldContainer,
                        EmeraldAccent,
                        "Graded · ${mySubmission.score ?: 0}/${item.maxPoints}",
                    )
                    AssignmentSubmissionStatus.SUBMITTED -> Triple(VioletContainer, VioletSecondary, "Submitted")
                    else -> Triple(AmberContainer, AmberAccent, "Pending")
                }
            }

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.testTag("assignment_card_${item.id}"),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Surface(shape = RoundedCornerShape(8.dp), color = IndigoContainer) {
                                Text(
                                    "${course?.code ?: "CRS"} · ${item.gradeLevel}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = IndigoPrimary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                )
                            }
                            Surface(shape = CircleShape, color = badgeBg) {
                                Text(
                                    badgeLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = badgeFg,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                )
                            }
                        }
                        IconButton(
                            onClick = {
                                val shareText = buildString {
                                    append("${course?.code ?: ""} Assignment: ${item.title}\n")
                                    append("Class: ${item.gradeLevel} | Due: ${item.dueDate} | Max Points: ${item.maxPoints}\n")
                                    append("Shared by: ${item.sharedBy}\n\n")
                                    append(item.description)
                                }
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_SUBJECT, item.title)
                                    putExtra(Intent.EXTRA_TEXT, shareText)
                                }
                                runCatching {
                                    context.startActivity(Intent.createChooser(sendIntent, "Share Assignment"))
                                }.onFailure {
                                    onNotifyToast("Assignment summary ready to share.")
                                }
                            },
                            modifier = Modifier.testTag("external_share_${item.id}"),
                        ) {
                            Icon(Icons.Filled.Share, contentDescription = "Share Assignment", tint = IndigoPrimary)
                        }
                    }

                    Text(item.title, style = MaterialTheme.typography.titleMedium)
                    Text(item.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Shared by ${item.sharedBy} · Due ${item.dueDate}", style = MaterialTheme.typography.labelSmall, color = Slate500)
                        Text("${item.maxPoints} pts", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = IndigoPrimary)
                    }

                    if (item.attachmentName.isNotBlank()) {
                        Surface(
                            onClick = { onNotifyToast("Opening ${item.attachmentName}...") },
                            shape = RoundedCornerShape(10.dp),
                            color = Slate50,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.heightIn(min = 42.dp),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(Icons.Filled.AttachFile, contentDescription = null, tint = IndigoPrimary, modifier = Modifier.size(16.dp))
                                Text(item.attachmentName, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }

                    if (!staff && mySubmission != null) {
                        Surface(shape = RoundedCornerShape(12.dp), color = Slate50, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)) {
                            Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("Your Shared Work (${mySubmission.submittedAt})", style = MaterialTheme.typography.labelMedium, color = IndigoPrimary)
                                if (mySubmission.noteOrLink.isNotBlank()) {
                                    Text(mySubmission.noteOrLink, style = MaterialTheme.typography.bodySmall)
                                }
                                Text("File: ${mySubmission.attachmentName}", style = MaterialTheme.typography.labelSmall, color = Slate500)
                                if (mySubmission.teacherFeedback.isNotBlank()) {
                                    Text(
                                        "Teacher Feedback: ${mySubmission.teacherFeedback}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = EmeraldAccent,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(top = 2.dp),
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (staff) {
                            Button(
                                onClick = { reviewTarget = item },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.testTag("review_submissions_${item.id}"),
                            ) {
                                Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Submissions (${item.submissions.size})")
                            }
                        } else {
                            Button(
                                onClick = { submitTarget = item },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (mySubmission == null) IndigoPrimary else VioletSecondary,
                                ),
                                modifier = Modifier.testTag("submit_assignment_${item.id}"),
                            ) {
                                Icon(Icons.Filled.UploadFile, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (mySubmission == null) "Submit & Share Work" else "Update Submission")
                            }
                        }
                    }
                }
            }
        }
    }

    if (showShareDialog && availableCourses.isNotEmpty()) {
        ShareAssignmentDialog(
            courses = availableCourses,
            onDismiss = { showShareDialog = false },
            onShare = { courseId, title, desc, due, pts, attachment ->
                onShareAssignment(courseId, title, desc, due, pts, attachment)
                showShareDialog = false
            },
        )
    }

    submitTarget?.let { item ->
        SubmitWorkDialog(
            assignment = item,
            student = stu,
            existing = item.submissions.find { it.studentId == stu.id },
            onDismiss = { submitTarget = null },
            onSubmit = { note, file ->
                onSubmitWork(item.id, stu.id, note, file)
                submitTarget = null
            },
        )
    }

    reviewTarget?.let { item ->
        val freshItem = state.assignments.find { it.id == item.id } ?: item
        SubmissionsReviewDialog(
            assignment = freshItem,
            students = state.students,
            onDismiss = { reviewTarget = null },
            onGrade = { stuId, score, feedback ->
                onGradeSubmission(freshItem.id, stuId, score, feedback)
            },
        )
    }
}

@Composable
private fun ShareAssignmentDialog(
    courses: List<Course>,
    onDismiss: () -> Unit,
    onShare: (String, String, String, String, Int, String) -> Unit,
) {
    var selectedCourseId by remember { mutableStateOf(courses.first().id) }
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var dueDate by remember { mutableStateOf("2026-12-10") }
    var maxPoints by remember { mutableStateOf("50") }
    var attachment by remember { mutableStateOf("") }
    val curCourse = courses.find { it.id == selectedCourseId }

    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(22.dp), color = MaterialTheme.colorScheme.surface) {
            Column(
                modifier = Modifier.padding(20.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Share Assignment with Class", style = MaterialTheme.typography.titleMedium)
                    IconButton(onClick = onDismiss) { Icon(Icons.Filled.Close, contentDescription = "Close") }
                }

                Text("Target Course & Class", style = MaterialTheme.typography.labelMedium, color = Slate500)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    courses.forEach { c ->
                        FilterChip(
                            selected = selectedCourseId == c.id,
                            onClick = { selectedCourseId = c.id },
                            label = { Text("${c.code} (${c.gradeLevel})") },
                        )
                    }
                }
                if (curCourse != null) {
                    Text(
                        "${curCourse.title} · ${curCourse.gradeLevel}",
                        style = MaterialTheme.typography.bodySmall,
                        color = IndigoPrimary,
                    )
                }

                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Assignment Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Instructions & Prompt") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = dueDate, onValueChange = { dueDate = it }, label = { Text("Due Date") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = maxPoints, onValueChange = { maxPoints = it }, label = { Text("Max Pts") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(0.7f))
                }
                OutlinedTextField(value = attachment, onValueChange = { attachment = it }, label = { Text("Attachment Filename (optional)") }, placeholder = { Text("e.g. Lab_Worksheet_05.pdf") }, singleLine = true, modifier = Modifier.fillMaxWidth())

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Button(
                        onClick = {
                            if (title.isNotBlank() && description.isNotBlank()) {
                                onShare(
                                    selectedCourseId,
                                    title,
                                    description,
                                    dueDate,
                                    maxPoints.toIntOrNull() ?: 50,
                                    attachment,
                                )
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Share Now")
                    }
                }
            }
        }
    }
}

@Composable
private fun SubmitWorkDialog(
    assignment: AssignmentItem,
    student: Student,
    existing: AssignmentSubmission?,
    onDismiss: () -> Unit,
    onSubmit: (String, String) -> Unit,
) {
    var noteOrLink by remember { mutableStateOf(existing?.noteOrLink ?: "") }
    var fileName by remember { mutableStateOf(existing?.attachmentName ?: "${student.name.substringBefore(" ")}_${assignment.id}.pdf") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(22.dp), color = MaterialTheme.colorScheme.surface) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Submit & Share Work with Teacher", style = MaterialTheme.typography.titleMedium)
                Text("${assignment.title} · Shared by ${assignment.sharedBy}", style = MaterialTheme.typography.bodySmall, color = Slate500)
                OutlinedTextField(
                    value = noteOrLink,
                    onValueChange = { noteOrLink = it },
                    label = { Text("Notes / Solution Link") },
                    placeholder = { Text("Summarize your work or paste doc link...") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = fileName,
                    onValueChange = { fileName = it },
                    label = { Text("Attachment Filename") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Button(
                        onClick = {
                            if (noteOrLink.isNotBlank() || fileName.isNotBlank()) {
                                onSubmit(noteOrLink, fileName)
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                    ) { Text("Share Submission") }
                }
            }
        }
    }
}

@Composable
private fun SubmissionsReviewDialog(
    assignment: AssignmentItem,
    students: List<Student>,
    onDismiss: () -> Unit,
    onGrade: (String, Int, String) -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(22.dp), color = MaterialTheme.colorScheme.surface) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Student Submissions", style = MaterialTheme.typography.titleMedium)
                        Text("${assignment.title} (Max ${assignment.maxPoints} pts)", style = MaterialTheme.typography.bodySmall, color = Slate500)
                    }
                    IconButton(onClick = onDismiss) { Icon(Icons.Filled.Close, contentDescription = "Close") }
                }
                HorizontalDivider()
                if (assignment.submissions.isEmpty()) {
                    Text("No students have submitted work yet.", style = MaterialTheme.typography.bodyMedium, color = Slate500, modifier = Modifier.padding(vertical = 16.dp))
                } else {
                    LazyColumn(modifier = Modifier.heightIn(max = 360.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(assignment.submissions, key = { it.studentId }) { sub ->
                            val student = students.find { it.id == sub.studentId }
                            var scoreText by remember(sub.studentId, sub.score) { mutableStateOf((sub.score ?: assignment.maxPoints).toString()) }
                            var feedbackText by remember(sub.studentId, sub.teacherFeedback) { mutableStateOf(sub.teacherFeedback) }

                            Surface(shape = RoundedCornerShape(14.dp), color = Slate50, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)) {
                                Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(student?.name ?: sub.studentId, style = MaterialTheme.typography.labelLarge)
                                        Text(sub.status.label, style = MaterialTheme.typography.labelSmall, color = if (sub.status == AssignmentSubmissionStatus.GRADED) EmeraldAccent else IndigoPrimary)
                                    }
                                    Text(sub.noteOrLink, style = MaterialTheme.typography.bodySmall)
                                    Text("Attachment: ${sub.attachmentName} · ${sub.submittedAt}", style = MaterialTheme.typography.labelSmall, color = Slate500)
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                        OutlinedTextField(
                                            value = scoreText,
                                            onValueChange = { scoreText = it },
                                            label = { Text("Score") },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            singleLine = true,
                                            modifier = Modifier.width(88.dp),
                                        )
                                        OutlinedTextField(
                                            value = feedbackText,
                                            onValueChange = { feedbackText = it },
                                            label = { Text("Feedback") },
                                            singleLine = true,
                                            modifier = Modifier.weight(1f),
                                        )
                                    }
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                        Button(
                                            onClick = {
                                                onGrade(
                                                    sub.studentId,
                                                    scoreText.toIntOrNull() ?: assignment.maxPoints,
                                                    feedbackText.ifBlank { "Reviewed by teacher." },
                                                )
                                            },
                                            shape = RoundedCornerShape(10.dp),
                                        ) { Text("Save Feedback") }
                                    }
                                }
                            }
                        }
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    OutlinedButton(onClick = onDismiss, shape = RoundedCornerShape(12.dp)) { Text("Close") }
                }
            }
        }
    }
}
