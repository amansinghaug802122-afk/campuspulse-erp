package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.model.CampusUiState
import com.example.model.Gatepass
import com.example.model.Student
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
import com.example.ui.theme.White

@Composable
fun CalendarScreen(
    state: CampusUiState,
    onAddEvent: (String, String, String, String) -> Unit,
) {
    var showAdd by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Campus Events Calendar", style = MaterialTheme.typography.titleMedium)
                    Text("December 2026 · Exams, PTA & Carnivals", style = MaterialTheme.typography.bodySmall, color = Slate500)
                }
                if (state.currentRole.isStaff) {
                    Button(onClick = { showAdd = true }, shape = RoundedCornerShape(12.dp)) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add Event")
                    }
                }
            }
        }
        items(state.calendarEvents, key = { it.id }) { ev ->
            val day = ev.date.split("-").getOrNull(2) ?: "05"
            Surface(shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surface, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)) {
                Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Box(modifier = Modifier.size(52.dp).clip(RoundedCornerShape(14.dp)).background(IndigoPrimary), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("DEC", style = MaterialTheme.typography.labelSmall, color = White.copy(alpha = 0.8f))
                            Text(day, style = MaterialTheme.typography.titleMedium, color = White)
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Surface(shape = CircleShape, color = IndigoContainer) {
                            Text(ev.category, style = MaterialTheme.typography.labelSmall, color = IndigoPrimary, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                        }
                        Text(ev.title, style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = 4.dp))
                        Text("${ev.time} · ${ev.location}", style = MaterialTheme.typography.bodySmall, color = Slate500)
                    }
                }
            }
        }
    }

    if (showAdd) {
        var title by remember { mutableStateOf("") }
        var date by remember { mutableStateOf("2026-12-22") }
        var category by remember { mutableStateOf("Community") }
        var location by remember { mutableStateOf("Main Hall · 10:00 AM") }
        Dialog(onDismissRequest = { showAdd = false }) {
            Surface(shape = RoundedCornerShape(22.dp), color = MaterialTheme.colorScheme.surface) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Add Calendar Event", style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Event Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = date, onValueChange = { date = it }, label = { Text("Date (YYYY-MM-DD)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Community", "Exams", "PTA", "Clubs").forEach { c ->
                            FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c) })
                        }
                    }
                    OutlinedTextField(value = location, onValueChange = { location = it }, label = { Text("Location") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = { showAdd = false }) { Text("Cancel") }
                        Button(onClick = {
                            if (title.isNotBlank()) {
                                onAddEvent(title, date, category, location)
                                showAdd = false
                            }
                        }) { Text("Add") }
                    }
                }
            }
        }
    }
}

@Composable
fun CampusDriveScreen(
    state: CampusUiState,
    onUploadFile: (String, String, String) -> Unit,
    onDownloadFile: (String) -> Unit,
) {
    var showUpload by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Campus Drive", style = MaterialTheme.typography.titleMedium)
                    Text("Shared syllabi, fee circulars & lab manuals.", style = MaterialTheme.typography.bodySmall, color = Slate500)
                }
                if (state.currentRole.isStaff) {
                    Button(onClick = { showUpload = true }, shape = RoundedCornerShape(12.dp)) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Upload")
                    }
                }
            }
        }
        items(state.driveFiles, key = { it.id }) { file ->
            Surface(shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surface, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)) {
                Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(modifier = Modifier.size(42.dp).clip(RoundedCornerShape(12.dp)).background(IndigoContainer), contentAlignment = Alignment.Center) {
                        Icon(Icons.Filled.Description, contentDescription = null, tint = IndigoPrimary)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(file.folder.uppercase(), style = MaterialTheme.typography.labelSmall, color = IndigoPrimary)
                        Text(file.name, style = MaterialTheme.typography.titleSmall)
                        Text(file.summary, style = MaterialTheme.typography.bodySmall, color = Slate500, modifier = Modifier.padding(top = 2.dp))
                        Text("${file.size} · ${file.uploader}", style = MaterialTheme.typography.labelSmall, color = Slate500, modifier = Modifier.padding(top = 4.dp))
                    }
                    OutlinedButton(onClick = { onDownloadFile(file.name) }, shape = RoundedCornerShape(10.dp)) {
                        Icon(Icons.Filled.Download, contentDescription = "Download", modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }

    if (showUpload) {
        var name by remember { mutableStateOf("") }
        var folder by remember { mutableStateOf("Exam Syllabi") }
        var summary by remember { mutableStateOf("") }
        Dialog(onDismissRequest = { showUpload = false }) {
            Surface(shape = RoundedCornerShape(22.dp), color = MaterialTheme.colorScheme.surface) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Upload to Campus Drive", style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("File Name (.pdf)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Exam Syllabi", "Finance & Circulars", "Lab Manuals", "PTA & Events").forEach { f ->
                            FilterChip(selected = folder == f, onClick = { folder = f }, label = { Text(f) })
                        }
                    }
                    OutlinedTextField(value = summary, onValueChange = { summary = it }, label = { Text("Description") }, maxLines = 2, modifier = Modifier.fillMaxWidth())
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = { showUpload = false }) { Text("Cancel") }
                        Button(onClick = {
                            if (name.isNotBlank() && summary.isNotBlank()) {
                                onUploadFile(name, folder, summary)
                                showUpload = false
                            }
                        }) { Text("Upload") }
                    }
                }
            }
        }
    }
}

@Composable
fun BookVenueScreen(
    state: CampusUiState,
    onBookVenue: (String, String, String, String) -> Boolean,
) {
    var venue by remember { mutableStateOf("Main Auditorium") }
    var date by remember { mutableStateOf("2026-12-10") }
    var slot by remember { mutableStateOf("09:00 AM – 12:00 PM") }
    var purpose by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Surface(shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surface, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Reserve a Campus Venue", style = MaterialTheme.typography.titleMedium)
                    Text("Facility", style = MaterialTheme.typography.labelMedium, color = Slate500)
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Main Auditorium", "Seminar Hall A", "Computer Lab 02", "Indoor Sports Complex").forEach { v ->
                            FilterChip(selected = venue == v, onClick = { venue = v }, label = { Text(v) })
                        }
                    }
                    OutlinedTextField(value = date, onValueChange = { date = it }, label = { Text("Date (YYYY-MM-DD)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Text("Time Slot", style = MaterialTheme.typography.labelMedium, color = Slate500)
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("09:00 AM – 12:00 PM", "02:00 PM – 04:00 PM", "04:00 PM – 06:00 PM").forEach { s ->
                            FilterChip(selected = slot == s, onClick = { slot = s }, label = { Text(s) })
                        }
                    }
                    OutlinedTextField(value = purpose, onValueChange = { purpose = it }, label = { Text("Event / Purpose") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Button(
                        onClick = {
                            if (purpose.isNotBlank() && onBookVenue(venue, date, slot, purpose)) {
                                purpose = ""
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) { Text("Confirm Venue Booking") }
                }
            }
        }
        item { Text("Confirmed Venue Schedule", style = MaterialTheme.typography.titleMedium) }
        items(state.venueBookings, key = { it.id }) { b ->
            Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)) {
                Row(modifier = Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${b.venue} — ${b.purpose}", style = MaterialTheme.typography.titleSmall)
                        Text("${b.date} · ${b.slot} · ${b.bookedBy}", style = MaterialTheme.typography.bodySmall, color = Slate500)
                    }
                    Surface(shape = CircleShape, color = EmeraldContainer) {
                        Text(b.status, style = MaterialTheme.typography.labelSmall, color = EmeraldAccent, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun GatepassScreen(
    state: CampusUiState,
    activeStudent: Student?,
    onRequestGatepass: (String, String, String, String) -> Unit,
    onUpdateStatus: (String, String) -> Unit,
    onOpenQrPass: (Gatepass) -> Unit,
) {
    val staff = state.currentRole.isStaff
    val stu = activeStudent ?: state.students.first()
    val passes = if (staff) state.gatepasses else state.gatepasses.filter { it.studentId == stu.id }
    val selectableStudents = if (staff) state.students else listOf(stu)

    var selectedStuId by remember(stu.id, staff) { mutableStateOf(selectableStudents.first().id) }
    var passType by remember { mutableStateOf("Early Leave") }
    var outTime by remember { mutableStateOf("2026-12-01 · 02:00 PM") }
    var reason by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Surface(shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surface, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Request Digital Gatepass", style = MaterialTheme.typography.titleMedium)
                    Text("Student", style = MaterialTheme.typography.labelMedium, color = Slate500)
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        selectableStudents.forEach { s ->
                            FilterChip(
                                selected = selectedStuId == s.id,
                                onClick = { selectedStuId = s.id },
                                label = { Text("${s.name} (${s.gradeLevel.removePrefix("Grade ")})") },
                            )
                        }
                    }
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Early Leave", "Outing Pass", "Weekend Home Visit").forEach { t ->
                            FilterChip(selected = passType == t, onClick = { passType = t }, label = { Text(t) })
                        }
                    }
                    OutlinedTextField(value = outTime, onValueChange = { outTime = it }, label = { Text("Out Date & Time") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = reason, onValueChange = { reason = it }, label = { Text("Reason") }, maxLines = 2, modifier = Modifier.fillMaxWidth())
                    Button(
                        onClick = {
                            if (reason.isNotBlank()) {
                                onRequestGatepass(selectedStuId, passType, outTime, reason)
                                reason = ""
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) { Text("Submit Gatepass Request") }
                }
            }
        }

        item { Text("My Digital Passes (${passes.size})", style = MaterialTheme.typography.titleMedium) }

        items(passes, key = { it.id }) { gp ->
            val st = state.students.find { it.id == gp.studentId }
            val (bg, fg) = when (gp.status) {
                "Approved" -> EmeraldContainer to EmeraldAccent
                "Rejected" -> RoseContainer to RoseAccent
                else -> AmberContainer to AmberAccent
            }
            Surface(shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surface, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(gp.id, style = MaterialTheme.typography.labelSmall, color = IndigoPrimary)
                        Surface(shape = CircleShape, color = bg) {
                            Text(gp.status, style = MaterialTheme.typography.labelSmall, color = fg, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                        }
                    }
                    Text("${st?.name ?: ""} · ${gp.type}", style = MaterialTheme.typography.titleSmall)
                    Text(gp.reason, style = MaterialTheme.typography.bodySmall, color = Slate500)
                    Text("Out: ${gp.outTime}", style = MaterialTheme.typography.labelSmall, color = Slate500)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
                        if (gp.status == "Approved") {
                            OutlinedButton(onClick = { onOpenQrPass(gp) }, shape = RoundedCornerShape(10.dp)) {
                                Icon(Icons.Filled.QrCode2, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Show QR Pass")
                            }
                        }
                        if (staff && gp.status == "Pending") {
                            Button(onClick = { onUpdateStatus(gp.id, "Approved") }, colors = ButtonDefaults.buttonColors(containerColor = EmeraldAccent), shape = RoundedCornerShape(10.dp), modifier = Modifier.padding(end = 6.dp)) { Text("Approve") }
                            Button(onClick = { onUpdateStatus(gp.id, "Rejected") }, colors = ButtonDefaults.buttonColors(containerColor = RoseAccent), shape = RoundedCornerShape(10.dp)) { Text("Reject") }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HostelScreen(
    state: CampusUiState,
    onSelectDay: (String) -> Unit,
) {
    val menu = mapOf(
        "Monday" to "Breakfast: Poha & Milk · Lunch: Dal Tadka, Jeera Rice, Roti, Mix Veg · Dinner: Paneer Butter Masala & Chapati",
        "Wednesday" to "Breakfast: Idli Sambar · Lunch: Rajma Chawal, Boondi Raita · Dinner: Aloo Gobhi, Dal Fry & Roti",
        "Friday" to "Breakfast: Aloo Paratha & Curd · Lunch: Chole Bhature & Salad · Dinner: Veg Pulao & Kadhi Pakora",
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item { Text("Hostel Room Directory", style = MaterialTheme.typography.titleMedium) }
        items(state.hostelRooms) { r ->
            Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)) {
                Row(modifier = Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${r.block} · Room ${r.room}", style = MaterialTheme.typography.titleSmall)
                        Text("${r.occupant} · Warden: ${r.warden}", style = MaterialTheme.typography.bodySmall, color = Slate500)
                    }
                    Surface(shape = CircleShape, color = IndigoContainer) {
                        Text(r.status, style = MaterialTheme.typography.labelSmall, color = IndigoPrimary, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                    }
                }
            }
        }
        item {
            Surface(shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surface, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Weekly Hostel Mess Menu", style = MaterialTheme.typography.titleMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        menu.keys.forEach { day ->
                            FilterChip(selected = state.hostelDay == day, onClick = { onSelectDay(day) }, label = { Text(day) })
                        }
                    }
                    Surface(shape = RoundedCornerShape(12.dp), color = Slate50) {
                        Text(menu[state.hostelDay] ?: menu.values.first(), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.fillMaxWidth().padding(14.dp))
                    }
                }
            }
        }
        item { Text("Room Maintenance Tickets", style = MaterialTheme.typography.titleMedium) }
        items(state.hostelTickets, key = { it.id }) { t ->
            Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surface, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)) {
                Row(modifier = Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Room ${t.room}: ${t.issue}", style = MaterialTheme.typography.labelLarge)
                        Text("Reported by ${t.reportedBy}", style = MaterialTheme.typography.bodySmall, color = Slate500)
                    }
                    Surface(shape = CircleShape, color = if (t.status == "Resolved") EmeraldContainer else AmberContainer) {
                        Text(t.status, style = MaterialTheme.typography.labelSmall, color = if (t.status == "Resolved") EmeraldAccent else AmberAccent, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun ClubsScreen(
    state: CampusUiState,
    onToggleMembership: (String) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Column {
                Text("Clubs & Student Societies", style = MaterialTheme.typography.titleMedium)
                Text("Explore chapters and manage memberships.", style = MaterialTheme.typography.bodySmall, color = Slate500)
            }
        }
        items(state.clubs, key = { it.id }) { club ->
            Surface(shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surface, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Surface(shape = CircleShape, color = IndigoContainer) {
                            Text(club.category, style = MaterialTheme.typography.labelSmall, color = IndigoPrimary, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                        }
                        Text("${club.members} Members", style = MaterialTheme.typography.labelSmall, color = Slate500)
                    }
                    Text(club.name, style = MaterialTheme.typography.titleMedium)
                    Text(club.description, style = MaterialTheme.typography.bodySmall, color = Slate500)
                    Text("Mentor: ${club.mentor} · ${club.schedule}", style = MaterialTheme.typography.labelSmall, color = Slate500)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        Button(
                            onClick = { onToggleMembership(club.id) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (club.joined) EmeraldContainer else IndigoPrimary,
                                contentColor = if (club.joined) EmeraldAccent else White,
                            ),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Text(if (club.joined) "✓ Member (Leave)" else "+ Join Club")
                        }
                    }
                }
            }
        }
    }
}

private data class ExternalLinkItem(
    val title: String,
    val description: String,
    val url: String,
    val tag: String,
)

@Composable
fun ExternalLinksScreen(onShowBusTelemetry: () -> Unit) {
    val uriHandler = LocalUriHandler.current
    val links = listOf(
        ExternalLinkItem("National Digital Library of India (NDLI)", "Access textbooks, research papers & STEM video lectures.", "https://ndl.iitkgp.ac.in", "Academic Library"),
        ExternalLinkItem("National Scholarship Portal (NSP)", "Apply for central & state merit-cum-means student scholarships.", "https://scholarships.gov.in", "Scholarships"),
        ExternalLinkItem("CBSE Academic & Sample Papers", "Official curriculum circulars, marking schemes & question banks.", "https://cbseacademic.nic.in", "Board Portal"),
        ExternalLinkItem("Campus Bus Live GPS Telemetry", "Real-time school shuttle tracking and ETA alerts for parents.", "gps", "Transport Safety"),
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Column {
                Text("External Academic & Campus Portals", style = MaterialTheme.typography.titleMedium)
                Text("Verified educational resources, scholarship portals & shuttle ETA.", style = MaterialTheme.typography.bodySmall, color = Slate500)
            }
        }
        items(links) { item ->
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                onClick = {
                    if (item.url == "gps") onShowBusTelemetry() else runCatching { uriHandler.openUri(item.url) }
                },
            ) {
                Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(item.tag.uppercase(), style = MaterialTheme.typography.labelSmall, color = IndigoPrimary)
                        Text(item.title, style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = 4.dp))
                        Text(item.description, style = MaterialTheme.typography.bodySmall, color = Slate500, modifier = Modifier.padding(top = 2.dp))
                    }
                    Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = "Open Link", tint = Slate500)
                }
            }
        }
    }
}
