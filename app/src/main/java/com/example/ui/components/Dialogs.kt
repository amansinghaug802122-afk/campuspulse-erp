package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.model.AppNotification
import com.example.model.CampusTab
import com.example.model.CampusUiState
import com.example.model.Course
import com.example.model.FeeInvoice
import com.example.model.Gatepass
import com.example.model.GradeRecord
import com.example.model.Student
import com.example.model.formatInr
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.IndigoContainer
import com.example.ui.theme.IndigoPrimary
import com.example.ui.theme.RoseAccent
import com.example.ui.theme.Slate50
import com.example.ui.theme.Slate500
import com.example.ui.theme.White
import java.util.Locale

@Composable
fun GlobalSearchDialog(
    state: CampusUiState,
    onDismiss: () -> Unit,
    onOpenReportCard: (String) -> Unit,
    onNavigate: (CampusTab) -> Unit,
) {
    var query by remember { mutableStateOf("") }
    val term = query.trim().lowercase()
    val students = if (term.isEmpty()) emptyList() else state.students.filter { it.name.lowercase().contains(term) }.take(4)
    val invoices = if (term.isEmpty()) emptyList() else state.feeInvoices.filter { it.id.lowercase().contains(term) || it.feeHead.lowercase().contains(term) }.take(4)
    val courses = if (term.isEmpty()) emptyList() else state.courses.filter { it.title.lowercase().contains(term) || it.code.lowercase().contains(term) }.take(4)

    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(22.dp), color = MaterialTheme.colorScheme.surface) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("Quick Search", style = MaterialTheme.typography.titleMedium)
                    IconButton(onClick = onDismiss) { Icon(Icons.Filled.Close, contentDescription = "Close") }
                }
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search students, invoices, courses...") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(modifier = Modifier.height(12.dp))
                LazyColumn(modifier = Modifier.heightIn(max = 280.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (term.isEmpty()) {
                        item { Text("Type a student name, invoice ID, or course code.", style = MaterialTheme.typography.bodySmall, color = Slate500) }
                    } else if (students.isEmpty() && invoices.isEmpty() && courses.isEmpty()) {
                        item { Text("No matches found.", style = MaterialTheme.typography.bodySmall, color = Slate500) }
                    } else {
                        items(students) { s ->
                            SearchResultRow("🎓 ${s.name}", s.gradeLevel) {
                                onDismiss()
                                onOpenReportCard(s.id)
                            }
                        }
                        items(invoices) { i ->
                            SearchResultRow("💳 ${i.id} · ${i.feeHead}", formatInr(i.amount)) {
                                onDismiss()
                                onNavigate(CampusTab.PAYMENTS)
                            }
                        }
                        items(courses) { c ->
                            SearchResultRow("📚 ${c.title}", c.code) {
                                onDismiss()
                                onNavigate(CampusTab.COURSES)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchResultRow(title: String, trailing: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = Slate50,
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
    ) {
        Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(title, style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
            Text(trailing, style = MaterialTheme.typography.labelSmall, color = IndigoPrimary)
        }
    }
}

@Composable
fun NotificationsDialog(
    notifications: List<AppNotification>,
    onDismiss: () -> Unit,
    onMarkRead: (String) -> Unit,
    onMarkAllRead: () -> Unit,
) {
    val unread = notifications.count { !it.read }
    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(22.dp), color = MaterialTheme.colorScheme.surface) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Notifications", style = MaterialTheme.typography.titleMedium)
                        Surface(shape = CircleShape, color = IndigoContainer) {
                            Text("$unread new", style = MaterialTheme.typography.labelSmall, color = IndigoPrimary, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                        }
                    }
                    TextButton(onClick = onMarkAllRead) { Text("Mark all read") }
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                LazyColumn(modifier = Modifier.heightIn(max = 340.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(notifications, key = { it.id }) { n ->
                        Surface(
                            onClick = { onMarkRead(n.id) },
                            shape = RoundedCornerShape(14.dp),
                            color = if (n.read) Slate50 else IndigoContainer.copy(alpha = 0.35f),
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                        ) {
                            Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Box(
                                    modifier = Modifier.size(34.dp).clip(RoundedCornerShape(10.dp)).background(IndigoContainer),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(Icons.Filled.Notifications, contentDescription = null, tint = IndigoPrimary, modifier = Modifier.size(18.dp))
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(n.title, style = MaterialTheme.typography.labelLarge)
                                    Text(n.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(n.time, style = MaterialTheme.typography.labelSmall, color = Slate500, modifier = Modifier.padding(top = 4.dp))
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Close") }
                }
            }
        }
    }
}

@Composable
fun ResetDemoDialog(onDismiss: () -> Unit, onConfirm: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Reset All Demo Data?") },
        text = { Text("Restores initial grades, fee invoices, receipts, credit notes, attendance, and community posts.") },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = RoseAccent),
            ) { Text("Reset Now") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

@Composable
fun ReportCardDialog(
    student: Student,
    grades: List<GradeRecord>,
    courses: List<Course>,
    gpa: Double,
    onDismiss: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(22.dp), color = MaterialTheme.colorScheme.surface) {
            Column(modifier = Modifier.padding(20.dp).verticalScroll(rememberScrollState())) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Official Report Card", style = MaterialTheme.typography.headlineSmall)
                        Text("CampusPulse Academy · Term 1 (2026–27)", style = MaterialTheme.typography.bodySmall, color = Slate500)
                    }
                    IconButton(onClick = onDismiss) { Icon(Icons.Filled.Close, contentDescription = "Close") }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Surface(shape = RoundedCornerShape(14.dp), color = Slate50, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)) {
                    Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Student: ${student.name}", style = MaterialTheme.typography.labelLarge)
                            Text("Roll: ${student.rollNo}", style = MaterialTheme.typography.labelMedium, color = Slate500)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("GPA: ${String.format(Locale.US, "%.2f", gpa)} / 4.00", style = MaterialTheme.typography.labelLarge, color = IndigoPrimary)
                            Text("Attendance: ${student.attendanceRate}%", style = MaterialTheme.typography.labelLarge, color = EmeraldAccent)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                grades.forEach { g ->
                    val course = courses.find { it.id == g.courseId }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(course?.title ?: g.courseId, style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
                                Surface(shape = CircleShape, color = EmeraldContainer) {
                                    Text("${g.weightedTotal}% · ${g.letterGrade}", style = MaterialTheme.typography.labelSmall, color = EmeraldAccent, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                                }
                            }
                            Text(g.remarks, style = MaterialTheme.typography.bodySmall, color = Slate500, modifier = Modifier.padding(top = 4.dp))
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    Button(onClick = onDismiss, shape = RoundedCornerShape(12.dp)) { Text("Done") }
                }
            }
        }
    }
}

@Composable
fun FeeReceiptDialog(
    invoice: FeeInvoice,
    student: Student?,
    onDismiss: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(22.dp), color = MaterialTheme.colorScheme.surface) {
            Column(modifier = Modifier.padding(20.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(modifier = Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(EmeraldAccent), contentAlignment = Alignment.Center) {
                            Icon(Icons.Filled.ReceiptLong, contentDescription = null, tint = White)
                        }
                        Column {
                            Text("CampusPulse Academy", style = MaterialTheme.typography.titleMedium)
                            Text("GSTIN: 08AAACC1206D1Z5", style = MaterialTheme.typography.bodySmall, color = Slate500)
                        }
                    }
                    IconButton(onClick = onDismiss) { Icon(Icons.Filled.Close, contentDescription = "Close") }
                }
                Surface(shape = RoundedCornerShape(14.dp), color = EmeraldContainer) {
                    Row(modifier = Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text("OFFICIAL FEE RECEIPT", style = MaterialTheme.typography.labelSmall, color = EmeraldAccent)
                            Text(invoice.receiptNo ?: "REC-2026-1042", style = MaterialTheme.typography.titleMedium)
                        }
                        Surface(shape = CircleShape, color = EmeraldAccent) {
                            Text("VERIFIED", style = MaterialTheme.typography.labelSmall, color = White, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                        }
                    }
                }
                Surface(shape = RoundedCornerShape(14.dp), color = Slate50, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)) {
                    Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Student: ${student?.name ?: "Student"} (${student?.gradeLevel ?: ""})", style = MaterialTheme.typography.labelLarge)
                        Text("Parent / Payer: ${student?.parentName ?: ""}", style = MaterialTheme.typography.bodySmall, color = Slate500)
                        Text("Invoice Ref: ${invoice.id} · ${invoice.feeHead}", style = MaterialTheme.typography.bodySmall)
                        Text("Term: ${invoice.term}", style = MaterialTheme.typography.bodySmall, color = Slate500)
                        Text("Payment Mode: ${invoice.paymentMethod ?: "UPI"} · ${invoice.paidDate ?: "2026-11-28"}", style = MaterialTheme.typography.bodySmall)
                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Amount Paid", style = MaterialTheme.typography.titleSmall)
                            Text(formatInr(invoice.paidAmount), style = MaterialTheme.typography.titleMedium, color = EmeraldAccent)
                        }
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    Button(onClick = onDismiss, shape = RoundedCornerShape(12.dp)) { Text("Close Receipt") }
                }
            }
        }
    }
}

@Composable
fun AdmitCardDialog(
    student: Student,
    state: CampusUiState,
    onDismiss: () -> Unit,
) {
    val enrolledSubjects = state.examEnrollments.filter { it.studentId == student.id && it.enrolled }
    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(22.dp), color = MaterialTheme.colorScheme.surface) {
            Column(modifier = Modifier.padding(20.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.Badge, contentDescription = null, tint = IndigoPrimary)
                        Text("Official Exam Admit Card", style = MaterialTheme.typography.titleMedium)
                    }
                    IconButton(onClick = onDismiss) { Icon(Icons.Filled.Close, contentDescription = "Close") }
                }
                Surface(shape = RoundedCornerShape(14.dp), color = Slate50, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)) {
                    Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Candidate: ${student.name}", style = MaterialTheme.typography.labelLarge)
                        Text("Roll No: ${student.rollNo} · ${student.gradeLevel}", style = MaterialTheme.typography.bodySmall, color = Slate500)
                    }
                }
                if (enrolledSubjects.isEmpty()) {
                    Text("No enrolled exam subjects selected.", style = MaterialTheme.typography.bodyMedium, color = Slate500)
                } else {
                    enrolledSubjects.forEach { en ->
                        Surface(shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)) {
                            Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                                Text("${en.courseCode} · ${en.subject}", style = MaterialTheme.typography.labelLarge)
                                Text("${en.examDate} · ${en.hall}", style = MaterialTheme.typography.bodySmall, color = Slate500)
                            }
                        }
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    Button(onClick = onDismiss, shape = RoundedCornerShape(12.dp)) { Text("Close") }
                }
            }
        }
    }
}

@Composable
fun QrPassDialog(
    gatepass: Gatepass,
    student: Student?,
    onDismiss: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(22.dp), color = MaterialTheme.colorScheme.surface) {
            Column(modifier = Modifier.padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("CampusPulse Security Gatepass", style = MaterialTheme.typography.titleMedium)
                QrCodeCanvas(seed = gatepass.id, sizeDp = 112.dp)
                Text(gatepass.id, style = MaterialTheme.typography.titleMedium, color = IndigoPrimary)
                Text("${student?.name ?: ""} (${student?.gradeLevel ?: ""})", style = MaterialTheme.typography.labelLarge)
                Text("${gatepass.type} · ${gatepass.outTime}", style = MaterialTheme.typography.bodySmall, color = Slate500, textAlign = TextAlign.Center)
                Text("Approved by ${gatepass.approvedBy}", style = MaterialTheme.typography.labelSmall, color = EmeraldAccent)
                Button(onClick = onDismiss, shape = RoundedCornerShape(12.dp)) { Text("Done") }
            }
        }
    }
}

@Composable
fun GradeEditorDialog(
    existing: GradeRecord?,
    students: List<Student>,
    courses: List<Course>,
    onDismiss: () -> Unit,
    onSave: (String?, String, String, Int, Int, Int, Int, String) -> Unit,
) {
    var selectedStudentId by remember { mutableStateOf(existing?.studentId ?: students.first().id) }
    var selectedCourseId by remember { mutableStateOf(existing?.courseId ?: courses.first().id) }
    var assignText by remember { mutableStateOf((existing?.assignments ?: 85).toString()) }
    var quizText by remember { mutableStateOf((existing?.quizzes ?: 85).toString()) }
    var midText by remember { mutableStateOf((existing?.midterm ?: 85).toString()) }
    var finalText by remember { mutableStateOf((existing?.finalExam ?: 85).toString()) }
    var remarks by remember { mutableStateOf(existing?.remarks ?: "Good progress.") }

    val preview = GradeRecord(
        id = "preview",
        studentId = selectedStudentId,
        courseId = selectedCourseId,
        assignments = assignText.toIntOrNull()?.coerceIn(0, 100) ?: 0,
        quizzes = quizText.toIntOrNull()?.coerceIn(0, 100) ?: 0,
        midterm = midText.toIntOrNull()?.coerceIn(0, 100) ?: 0,
        finalExam = finalText.toIntOrNull()?.coerceIn(0, 100) ?: 0,
        remarks = remarks,
    )

    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(22.dp), color = MaterialTheme.colorScheme.surface) {
            Column(modifier = Modifier.padding(20.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(if (existing == null) "Enter Student Grade" else "Edit Assessment Marks", style = MaterialTheme.typography.titleMedium)

                if (existing != null) {
                    val stuName = students.find { it.id == selectedStudentId }?.name ?: selectedStudentId
                    val crsLabel = courses.find { it.id == selectedCourseId }?.let { "${it.code} — ${it.title}" } ?: selectedCourseId
                    Surface(shape = RoundedCornerShape(12.dp), color = Slate50, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)) {
                        Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(stuName, style = MaterialTheme.typography.labelLarge)
                            Text(crsLabel, style = MaterialTheme.typography.bodySmall, color = Slate500)
                        }
                    }
                } else {
                    Text("Select Student", style = MaterialTheme.typography.labelMedium, color = Slate500)
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        students.forEach { s ->
                            FilterChip(
                                selected = selectedStudentId == s.id,
                                onClick = { selectedStudentId = s.id },
                                label = { Text(s.name) },
                            )
                        }
                    }
                    Text("Select Subject", style = MaterialTheme.typography.labelMedium, color = Slate500)
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        courses.forEach { c ->
                            FilterChip(
                                selected = selectedCourseId == c.id,
                                onClick = { selectedCourseId = c.id },
                                label = { Text(c.code) },
                            )
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = assignText, onValueChange = { assignText = it }, label = { Text("Assign") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = quizText, onValueChange = { quizText = it }, label = { Text("Quiz") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = midText, onValueChange = { midText = it }, label = { Text("Mid") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = finalText, onValueChange = { finalText = it }, label = { Text("Final") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                }

                Surface(shape = RoundedCornerShape(14.dp), color = IndigoContainer) {
                    Row(modifier = Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text("Live Weighted Total", style = MaterialTheme.typography.labelSmall, color = IndigoPrimary)
                            Text("${preview.weightedTotal}%", style = MaterialTheme.typography.titleMedium)
                        }
                        Surface(shape = RoundedCornerShape(10.dp), color = EmeraldContainer) {
                            Text("${preview.letterGrade} · GPA ${preview.gpa}", style = MaterialTheme.typography.labelMedium, color = EmeraldAccent, modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp))
                        }
                    }
                }

                OutlinedTextField(value = remarks, onValueChange = { remarks = it }, label = { Text("Faculty Remarks") }, maxLines = 3, modifier = Modifier.fillMaxWidth())

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Button(
                        onClick = {
                            onSave(
                                existing?.id,
                                selectedStudentId,
                                selectedCourseId,
                                preview.assignments,
                                preview.quizzes,
                                preview.midterm,
                                preview.finalExam,
                                remarks.trim().ifEmpty { "Good progress." },
                            )
                        },
                        shape = RoundedCornerShape(12.dp),
                    ) { Text("Save Marks") }
                }
            }
        }
    }
}
