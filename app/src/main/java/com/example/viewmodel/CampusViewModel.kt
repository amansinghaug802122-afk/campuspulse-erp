package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.CampusRepository
import com.example.data.CampusSeedData
import com.example.data.remote.CampusCloudRepository
import com.example.data.remote.CloudAssignment
import com.example.data.remote.CloudUiState
import com.example.data.remote.UserProfile
import com.example.model.AdmissionApplication
import com.example.model.AppNotification
import com.example.model.AssignmentItem
import com.example.model.AssignmentSubmission
import com.example.model.AssignmentSubmissionStatus
import com.example.model.AttendanceStatus
import com.example.model.CalendarEvent
import com.example.model.CampusTab
import com.example.model.CampusUiState
import com.example.model.CommunityPost
import com.example.model.Course
import com.example.model.CreditNote
import com.example.model.DirectMessage
import com.example.model.DriveFile
import com.example.model.FeeInvoice
import com.example.model.FinancialSummary
import com.example.model.Gatepass
import com.example.model.GradeRecord
import com.example.model.InvoiceStatus
import com.example.model.NavCategory
import com.example.model.PostComment
import com.example.model.Student
import com.example.model.UserRole
import com.example.model.VenueBooking
import com.example.model.formatInr
import com.google.firebase.firestore.FirebaseFirestoreException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CampusViewModel(
    private val repository: CampusRepository,
    private val cloudRepository: CampusCloudRepository? = null,
    private val currentUserId: String = "",
    private val signedInDisplayName: String = "",
    private val signedInEmail: String = "",
    private val signedInPhotoUrl: String? = null,
) : ViewModel() {

    private val _uiState = MutableStateFlow(CampusSeedData.createDefaultState())
    val uiState: StateFlow<CampusUiState> = _uiState.asStateFlow()

    private val _toastEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val toastEvents: SharedFlow<String> = _toastEvents.asSharedFlow()

    val cloudProfileState: StateFlow<CloudUiState<UserProfile?>> =
        if (cloudRepository != null && currentUserId.isNotBlank()) {
            cloudRepository.observeUserProfile(currentUserId)
                .map<UserProfile?, CloudUiState<UserProfile?>> { CloudUiState.Success(it) }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val rootError = firestoreError ?: error
                    Log.w("CampusVM", "Error observing user profile", rootError)
                    emit(CloudUiState.Error(rootError.message ?: "Failed to sync profile"))
                }
                .stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(5000L),
                    initialValue = CloudUiState.Loading,
                )
        } else {
            MutableStateFlow(CloudUiState.Success(null))
        }

    val cloudAssignmentsState: StateFlow<CloudUiState<List<CloudAssignment>>> =
        if (cloudRepository != null && currentUserId.isNotBlank()) {
            cloudRepository.observeAssignments(currentUserId)
                .map<List<CloudAssignment>, CloudUiState<List<CloudAssignment>>> { CloudUiState.Success(it) }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val rootError = firestoreError ?: error
                    Log.w("CampusVM", "Error observing cloud assignments", rootError)
                    emit(CloudUiState.Error(rootError.message ?: "Failed to sync assignments"))
                }
                .stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(5000L),
                    initialValue = CloudUiState.Loading,
                )
        } else {
            MutableStateFlow(CloudUiState.Success(emptyList()))
        }

    private var examTimerJob: Job? = null

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            val initial = repository.observeState().first()
            _uiState.value = initial
            syncExamTimer(initial)

            if (cloudRepository != null && currentUserId.isNotBlank()) {
                val syncResult = cloudRepository.syncSignedInUser(
                    userId = currentUserId,
                    displayName = signedInDisplayName,
                    email = signedInEmail,
                    photoUrl = signedInPhotoUrl,
                    defaultRole = initial.currentRole,
                    defaultChildId = initial.selectedChildId,
                )
                syncResult.getOrNull()?.let { profile ->
                    val cloudRole = enumValues<UserRole>().firstOrNull { it.name == profile.preferredRole }
                    if (cloudRole != null && (cloudRole != _uiState.value.currentRole || profile.selectedChildId != _uiState.value.selectedChildId)) {
                        updateAndPersist { cur ->
                            cur.copy(
                                currentRole = cloudRole,
                                selectedChildId = profile.selectedChildId.ifBlank { cur.selectedChildId },
                            )
                        }
                    }
                }
            }
        }
    }

    private fun updateAndPersist(transform: (CampusUiState) -> CampusUiState) {
        val next = transform(_uiState.value)
        _uiState.value = next
        syncExamTimer(next)
        viewModelScope.launch {
            repository.saveState(next)
        }
    }

    private fun syncExamTimer(state: CampusUiState) {
        val shouldRun = state.currentTab == CampusTab.ONLINE_EXAM && state.examSubTab == 0 && !state.examSubmitted
        if (shouldRun && examTimerJob == null) {
            examTimerJob = viewModelScope.launch {
                while (true) {
                    delay(1000L)
                    val cur = _uiState.value
                    if (cur.currentTab != CampusTab.ONLINE_EXAM || cur.examSubTab != 0 || cur.examSubmitted) {
                        break
                    }
                    if (cur.examSecondsLeft <= 0) {
                        submitOnlineExam()
                        break
                    }
                    _uiState.value = cur.copy(examSecondsLeft = cur.examSecondsLeft - 1)
                }
            }
        } else if (!shouldRun) {
            examTimerJob?.cancel()
            examTimerJob = null
        }
    }

    fun emitToast(message: String) {
        _toastEvents.tryEmit(message)
    }

    fun switchTab(tab: CampusTab) {
        updateAndPersist { it.copy(currentTab = tab) }
    }

    fun switchRole(role: UserRole) {
        updateAndPersist { it.copy(currentRole = role) }
        if (cloudRepository != null && currentUserId.isNotBlank()) {
            viewModelScope.launch {
                cloudRepository.updateUserPreferences(
                    userId = currentUserId,
                    preferredRole = role,
                    selectedChildId = _uiState.value.selectedChildId,
                )
            }
        }
        emitToast("Switched to ${role.title}")
    }

    fun selectParentChild(childId: String) {
        val child = _uiState.value.students.find { it.id == childId }
        updateAndPersist { it.copy(selectedChildId = childId) }
        if (cloudRepository != null && currentUserId.isNotBlank()) {
            viewModelScope.launch {
                cloudRepository.updateUserPreferences(
                    userId = currentUserId,
                    preferredRole = _uiState.value.currentRole,
                    selectedChildId = childId,
                )
            }
        }
        if (child != null) emitToast("Viewing ${child.name} (${child.gradeLevel})")
    }

    fun toggleCategoryCollapsed(category: NavCategory) {
        updateAndPersist { state ->
            val updated = state.collapsedCategories.toMutableSet()
            if (!updated.add(category)) updated.remove(category)
            state.copy(collapsedCategories = updated)
        }
    }

    fun getActiveStudent(state: CampusUiState = _uiState.value): Student? {
        return when (state.currentRole) {
            UserRole.STUDENT -> state.students.find { it.id == UserRole.STUDENT.studentId } ?: state.students.firstOrNull()
            UserRole.PARENT -> state.students.find { it.id == state.selectedChildId } ?: state.students.firstOrNull()
            else -> null
        }
    }

    fun getFinancialSummary(studentId: String? = null, state: CampusUiState = _uiState.value): FinancialSummary {
        val invoices = if (studentId != null) state.feeInvoices.filter { it.studentId == studentId } else state.feeInvoices
        val credits = if (studentId != null) state.creditNotes.filter { it.studentId == studentId } else state.creditNotes
        val totalAnnual = invoices.sumOf { it.amount }
        val totalPaid = invoices.sumOf { it.paidAmount }
        val totalCredits = credits.sumOf { it.amount }
        val pending = (totalAnnual - totalPaid - totalCredits).coerceAtLeast(0)
        return FinancialSummary(totalAnnual, totalPaid, totalCredits, pending, invoices, credits)
    }

    fun getStudentAverageGpa(studentId: String, state: CampusUiState = _uiState.value): Double {
        val list = state.grades.filter { it.studentId == studentId }
        if (list.isEmpty()) return 0.0
        return list.map { it.gpa }.average()
    }

    fun getCampusAverageGpa(state: CampusUiState = _uiState.value): Double {
        if (state.grades.isEmpty()) return 0.0
        return state.grades.map { it.gpa }.average()
    }

    // Notifications
    fun markNotificationRead(id: String) {
        updateAndPersist { s ->
            s.copy(notifications = s.notifications.map { if (it.id == id) it.copy(read = true) else it })
        }
    }

    fun markAllNotificationsRead() {
        updateAndPersist { s ->
            s.copy(notifications = s.notifications.map { it.copy(read = true) })
        }
    }

    private fun prependNotification(state: CampusUiState, type: String, title: String, message: String): List<AppNotification> {
        val item = AppNotification(
            id = "n-${System.currentTimeMillis()}-${(100..999).random()}",
            type = type,
            title = title,
            message = message,
            time = "Just now",
            read = false,
        )
        return listOf(item) + state.notifications
    }

    // Gradebook
    fun setGradebookFilter(courseId: String, search: String) {
        updateAndPersist { it.copy(gradebookFilterCourse = courseId, gradebookSearch = search) }
    }

    fun saveGrade(existingId: String?, studentId: String, courseId: String, assign: Int, quiz: Int, midterm: Int, finalExam: Int, remarks: String) {
        updateAndPersist { state ->
            val updated = state.grades.toMutableList()
            val idx = if (existingId != null) {
                updated.indexOfFirst { it.id == existingId }
            } else {
                updated.indexOfFirst { it.studentId == studentId && it.courseId == courseId }
            }
            if (idx >= 0) {
                updated[idx] = updated[idx].copy(
                    assignments = assign,
                    quizzes = quiz,
                    midterm = midterm,
                    finalExam = finalExam,
                    remarks = remarks,
                )
            } else {
                updated.add(
                    GradeRecord(
                        id = "g-${System.currentTimeMillis()}",
                        studentId = studentId,
                        courseId = courseId,
                        assignments = assign,
                        quizzes = quiz,
                        midterm = midterm,
                        finalExam = finalExam,
                        remarks = remarks,
                    )
                )
            }
            state.copy(grades = updated)
        }
        emitToast("Assessment marks saved!")
    }

    // Assignments
    fun setAssignmentFilterCourse(courseId: String) {
        updateAndPersist { it.copy(assignmentFilterCourse = courseId) }
    }

    fun shareNewAssignment(
        courseId: String,
        title: String,
        description: String,
        dueDate: String,
        maxPoints: Int,
        attachmentName: String,
    ) {
        val course = _uiState.value.courses.find { it.id == courseId } ?: return
        var createdItem: AssignmentItem? = null
        updateAndPersist { state ->
            val item = AssignmentItem(
                id = "asg-${System.currentTimeMillis()}",
                courseId = courseId,
                gradeLevel = course.gradeLevel,
                title = title.trim(),
                description = description.trim(),
                dueDate = dueDate.trim(),
                maxPoints = maxPoints.coerceIn(5, 500),
                attachmentName = attachmentName.trim().ifEmpty { "${course.code}_Assignment.pdf" },
                sharedBy = state.currentRole.displayName,
                sharedAt = "Nov 28, 2026",
                submissions = emptyList(),
            )
            createdItem = item
            val notifs = prependNotification(
                state,
                "grade",
                "New Assignment Shared (${course.code})",
                "${state.currentRole.displayName} shared \"${item.title}\" with ${course.gradeLevel} students.",
            )
            state.copy(assignments = listOf(item) + state.assignments, notifications = notifs)
        }
        createdItem?.let { item ->
            if (cloudRepository != null && currentUserId.isNotBlank()) {
                viewModelScope.launch {
                    cloudRepository.upsertAssignment(currentUserId, item)
                }
            }
        }
        emitToast("Assignment shared with ${course.gradeLevel} students!")
    }

    fun submitAssignmentWork(
        assignmentId: String,
        studentId: String,
        noteOrLink: String,
        attachmentName: String,
    ) {
        val time = SimpleDateFormat("MMM dd, yyyy · hh:mm a", Locale.getDefault()).format(Date())
        val stu = _uiState.value.students.find { it.id == studentId }
        val asg = _uiState.value.assignments.find { it.id == assignmentId }
        var updatedTarget: AssignmentItem? = null
        updateAndPersist { state ->
            val updatedAssignments = state.assignments.map { item ->
                if (item.id == assignmentId) {
                    val remaining = item.submissions.filterNot { it.studentId == studentId }
                    val newSub = AssignmentSubmission(
                        studentId = studentId,
                        submittedAt = time,
                        noteOrLink = noteOrLink.trim(),
                        attachmentName = attachmentName.trim().ifEmpty { "Submission_${stu?.rollNo ?: "work"}.pdf" },
                        status = AssignmentSubmissionStatus.SUBMITTED,
                    )
                    item.copy(submissions = listOf(newSub) + remaining).also { updatedTarget = it }
                } else item
            }
            val notifs = prependNotification(
                state,
                "grade",
                "Assignment Submitted",
                "${stu?.name ?: "Student"} shared work for \"${asg?.title ?: "Assignment"}\".",
            )
            state.copy(assignments = updatedAssignments, notifications = notifs)
        }
        updatedTarget?.let { item ->
            if (cloudRepository != null && currentUserId.isNotBlank()) {
                viewModelScope.launch { cloudRepository.upsertAssignment(currentUserId, item) }
            }
        }
        emitToast("Assignment work shared with teacher!")
    }

    fun gradeAssignmentSubmission(
        assignmentId: String,
        studentId: String,
        score: Int,
        feedback: String,
    ) {
        val stu = _uiState.value.students.find { it.id == studentId }
        var updatedTarget: AssignmentItem? = null
        updateAndPersist { state ->
            val updatedAssignments = state.assignments.map { item ->
                if (item.id == assignmentId) {
                    val updatedSubs = item.submissions.map { sub ->
                        if (sub.studentId == studentId) {
                            sub.copy(
                                status = AssignmentSubmissionStatus.GRADED,
                                score = score.coerceIn(0, item.maxPoints),
                                teacherFeedback = feedback.trim(),
                            )
                        } else sub
                    }
                    item.copy(submissions = updatedSubs).also { updatedTarget = it }
                } else item
            }
            val notifs = prependNotification(
                state,
                "grade",
                "Assignment Graded",
                "Feedback published for ${stu?.name ?: "Student"}.",
            )
            state.copy(assignments = updatedAssignments, notifications = notifs)
        }
        updatedTarget?.let { item ->
            if (cloudRepository != null && currentUserId.isNotBlank()) {
                viewModelScope.launch { cloudRepository.upsertAssignment(currentUserId, item) }
            }
        }
        emitToast("Score & feedback shared with ${stu?.name ?: "student"}!")
    }

    // Attendance
    fun setAttendanceFilter(gradeClass: String, date: String) {
        updateAndPersist { it.copy(attendanceClass = gradeClass, attendanceDate = date) }
    }

    fun toggleAttendance(studentId: String, status: AttendanceStatus) {
        updateAndPersist { state ->
            val date = state.attendanceDate
            val dayMap = (state.attendanceRecords[date] ?: emptyMap()).toMutableMap()
            val prev = dayMap[studentId] ?: AttendanceStatus.PRESENT
            dayMap[studentId] = status
            val newRecords = state.attendanceRecords.toMutableMap()
            newRecords[date] = dayMap

            val updatedStudents = state.students.map { stu ->
                if (stu.id == studentId && prev != status) {
                    val newPresent = when {
                        prev == AttendanceStatus.ABSENT && status != AttendanceStatus.ABSENT -> (stu.presentDays + 1).coerceAtMost(stu.totalDays)
                        prev != AttendanceStatus.ABSENT && status == AttendanceStatus.ABSENT -> (stu.presentDays - 1).coerceAtLeast(0)
                        else -> stu.presentDays
                    }
                    val rate = ((newPresent.toFloat() / stu.totalDays) * 100).toInt()
                    stu.copy(presentDays = newPresent, attendanceRate = rate)
                } else stu
            }
            state.copy(attendanceRecords = newRecords, students = updatedStudents)
        }
    }

    fun saveAttendanceAndNotifyAbsent() {
        val state = _uiState.value
        val roster = state.students.filter { it.gradeLevel == state.attendanceClass }
        val dayMap = state.attendanceRecords[state.attendanceDate] ?: emptyMap()
        val absent = roster.filter { dayMap[it.id] == AttendanceStatus.ABSENT }
        if (absent.isNotEmpty()) {
            updateAndPersist { s ->
                var notifs = s.notifications
                absent.forEach { stu ->
                    notifs = listOf(
                        AppNotification(
                            id = "n-${System.currentTimeMillis()}-${stu.id}",
                            type = "attendance",
                            title = "Absence Alert Dispatched",
                            message = "${stu.name} marked Absent on ${s.attendanceDate}. Parent ${stu.parentName} notified.",
                            time = "Just now",
                            read = false,
                        )
                    ) + notifs
                }
                s.copy(notifications = notifs)
            }
            emitToast("Saved & notified ${absent.size} absent parent(s)!")
        } else {
            emitToast("Attendance saved — 100% present!")
        }
    }

    // Courses
    fun addCourse(code: String, title: String, instructor: String, room: String, schedule: String, gradeLevel: String) {
        updateAndPersist { state ->
            val newCourse = Course(
                id = "crs-${System.currentTimeMillis()}",
                code = code.uppercase(),
                title = title,
                instructor = instructor,
                room = room,
                schedule = schedule,
                enrolled = 28,
                completion = 10,
                gradeLevel = gradeLevel,
                accentName = "indigo",
            )
            state.copy(courses = listOf(newCourse) + state.courses)
        }
        emitToast("Course $code added!")
    }

    // Online Exam & Enrollment
    fun setExamSubTab(subTab: Int) {
        updateAndPersist { it.copy(examSubTab = subTab) }
    }

    fun selectExamAnswer(questionIdx: Int, optionIdx: Int) {
        updateAndPersist { state ->
            val map = state.examAnswers.toMutableMap()
            map[questionIdx] = optionIdx
            state.copy(examAnswers = map)
        }
    }

    fun setExamIndex(idx: Int) {
        updateAndPersist { it.copy(examIndex = idx.coerceIn(0, (it.examQuestions.size - 1).coerceAtLeast(0))) }
    }

    fun submitOnlineExam() {
        updateAndPersist { it.copy(examSubmitted = true) }
        emitToast("Online Exam submitted & auto-graded!")
    }

    fun resetOnlineExam() {
        updateAndPersist { it.copy(examIndex = 0, examAnswers = emptyMap(), examSubmitted = false, examSecondsLeft = 900) }
    }

    fun toggleExamEnrollment(enrollmentId: String) {
        val target = _uiState.value.examEnrollments.find { it.id == enrollmentId }
        updateAndPersist { state ->
            state.copy(
                examEnrollments = state.examEnrollments.map {
                    if (it.id == enrollmentId) it.copy(enrolled = !it.enrolled) else it
                }
            )
        }
        if (target != null) {
            emitToast(if (!target.enrolled) "Enrolled in ${target.subject}" else "Unenrolled from ${target.subject}")
        }
    }

    // Admissions
    fun updateAdmissionStatus(id: String, status: String) {
        updateAndPersist { state ->
            state.copy(admissions = state.admissions.map { if (it.id == id) it.copy(status = status) else it })
        }
        emitToast("Application moved to $status")
    }

    fun submitAdmission(applicantName: String, guardian: String, grade: String, entranceScore: Int) {
        updateAndPersist { state ->
            val app = AdmissionApplication(
                id = "ADM-2027-0${(46..99).random()}",
                applicantName = applicantName,
                grade = grade,
                guardian = guardian,
                entranceScore = entranceScore,
                appliedDate = "2026-11-28",
                status = "Applied",
            )
            state.copy(admissions = listOf(app) + state.admissions)
        }
        emitToast("Admission application logged!")
    }

    // Payments, Invoices & Credit Notes
    fun setFeeFilters(status: String, head: String) {
        updateAndPersist { it.copy(feeFilterStatus = status, feeFilterHead = head) }
    }

    fun processFeePayment(invoiceId: String, payAmount: Int, paymentMethod: String): FeeInvoice? {
        var updatedInvoice: FeeInvoice? = null
        updateAndPersist { state ->
            val nextCounter = state.receiptCounter + 1
            val receiptNo = "REC-2026-$nextCounter"
            val updatedInvoices = state.feeInvoices.map { inv ->
                if (inv.id == invoiceId) {
                    val newPaid = (inv.paidAmount + payAmount).coerceAtMost(inv.amount)
                    val newStatus = if (newPaid >= inv.amount) InvoiceStatus.PAID else InvoiceStatus.PENDING
                    inv.copy(
                        paidAmount = newPaid,
                        status = newStatus,
                        receiptNo = receiptNo,
                        paymentMethod = paymentMethod,
                        paidDate = "2026-11-28",
                    ).also { updatedInvoice = it }
                } else inv
            }
            val stu = state.students.find { it.id == updatedInvoice?.studentId }
            val notifs = prependNotification(
                state,
                "finance",
                "Fee Receipt $receiptNo Generated",
                "Received ${formatInr(payAmount)} via $paymentMethod for ${stu?.name ?: "Student"}.",
            )
            state.copy(receiptCounter = nextCounter, feeInvoices = updatedInvoices, notifications = notifs)
        }
        emitToast("Payment of ${formatInr(payAmount)} successful!")
        return updatedInvoice
    }

    fun sendFeeReminder(invoiceId: String) {
        val state = _uiState.value
        val inv = state.feeInvoices.find { it.id == invoiceId } ?: return
        val stu = state.students.find { it.id == inv.studentId } ?: return
        updateAndPersist { s ->
            s.copy(
                notifications = prependNotification(
                    s,
                    "finance",
                    "Overdue Fee Reminder Sent",
                    "Reminder dispatched to ${stu.parentName} for ${inv.feeHead} (${formatInr(inv.balanceDue)}).",
                )
            )
        }
        emitToast("Reminder sent to ${stu.parentName}")
    }

    fun createInvoice(studentId: String, feeHead: String, amount: Int, term: String, dueDate: String) {
        val id = "INV-2026-${(100..999).random()}"
        val stu = _uiState.value.students.find { it.id == studentId }
        updateAndPersist { state ->
            val inv = FeeInvoice(
                id = id,
                studentId = studentId,
                feeHead = feeHead,
                term = term,
                dueDate = dueDate,
                amount = amount,
                paidAmount = 0,
                status = InvoiceStatus.PENDING,
            )
            val notifs = prependNotification(
                state,
                "finance",
                "New Fee Invoice $id",
                "$feeHead (${formatInr(amount)}) assigned to ${stu?.name ?: "Student"}.",
            )
            state.copy(feeInvoices = listOf(inv) + state.feeInvoices, notifications = notifs)
        }
        emitToast("Invoice $id created!")
    }

    fun issueCreditNote(studentId: String, title: String, amount: Int, reason: String) {
        val id = "CN-2026-0${(20..99).random()}"
        val stu = _uiState.value.students.find { it.id == studentId }
        updateAndPersist { state ->
            val cn = CreditNote(
                id = id,
                studentId = studentId,
                title = title,
                reason = reason,
                issuedDate = "2026-11-28",
                amount = amount,
                status = "Applied",
            )
            val notifs = prependNotification(
                state,
                "finance",
                "Credit Note $id Issued",
                "${formatInr(amount)} ($title) credited to ${stu?.name ?: "Student"}.",
            )
            state.copy(creditNotes = listOf(cn) + state.creditNotes, notifications = notifs)
        }
        emitToast("Credit Note $id applied!")
    }

    // Community & DMs
    fun selectChannel(channelId: String) {
        updateAndPersist { it.copy(activeChannelId = channelId) }
    }

    fun toggleChannelMode(channelId: String) {
        updateAndPersist { state ->
            state.copy(
                channels = state.channels.map {
                    if (it.id == channelId) it.copy(announcementOnly = !it.announcementOnly) else it
                }
            )
        }
    }

    fun togglePostLike(postId: String) {
        updateAndPersist { state ->
            state.copy(
                posts = state.posts.map { p ->
                    if (p.id == postId) {
                        val liked = !p.likedByMe
                        p.copy(likedByMe = liked, likes = p.likes + if (liked) 1 else -1)
                    } else p
                }
            )
        }
    }

    fun togglePostRsvp(postId: String) {
        updateAndPersist { state ->
            state.copy(
                posts = state.posts.map { p ->
                    if (p.id == postId) {
                        val going = !p.rsvpedByMe
                        p.copy(rsvpedByMe = going, rsvpCount = p.rsvpCount + if (going) 1 else -1)
                    } else p
                }
            )
        }
        emitToast("RSVP updated!")
    }

    fun addPostComment(postId: String, text: String) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        updateAndPersist { state ->
            val role = state.currentRole
            state.copy(
                posts = state.posts.map { p ->
                    if (p.id == postId) {
                        p.copy(
                            comments = p.comments + PostComment(
                                id = "c-${System.currentTimeMillis()}",
                                author = role.displayName,
                                role = role.label,
                                text = clean,
                                time = "Just now",
                            )
                        )
                    } else p
                }
            )
        }
    }

    fun createCommunityPost(channelId: String, tag: String, title: String, body: String) {
        updateAndPersist { state ->
            val role = state.currentRole
            val isEvent = tag == "Event"
            val post = CommunityPost(
                id = "post-${System.currentTimeMillis()}",
                channelId = channelId,
                author = role.displayName,
                role = role.label,
                avatar = role.avatarInitials,
                timestamp = "Just now",
                tag = tag,
                title = title.trim(),
                body = body.trim(),
                likes = 1,
                likedByMe = true,
                isEvent = isEvent,
                rsvpCount = if (isEvent) 1 else 0,
                rsvpedByMe = isEvent,
                comments = emptyList(),
            )
            state.copy(posts = listOf(post) + state.posts)
        }
        emitToast("Published to community!")
    }

    fun selectDmThread(dmId: String) {
        updateAndPersist { state ->
            state.copy(
                activeDmId = dmId,
                directMessages = state.directMessages.map { if (it.id == dmId) it.copy(unread = 0) else it },
            )
        }
    }

    fun sendDirectMessage(dmId: String, text: String) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        val time = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())
        updateAndPersist { state ->
            state.copy(
                directMessages = state.directMessages.map { dm ->
                    if (dm.id == dmId) {
                        dm.copy(messages = dm.messages + DirectMessage(senderIsMe = true, text = clean, time = time))
                    } else dm
                }
            )
        }
    }

    // Campus Life
    fun addCalendarEvent(title: String, date: String, category: String, location: String) {
        updateAndPersist { state ->
            val ev = CalendarEvent(
                id = "ev-${System.currentTimeMillis()}",
                date = date,
                title = title.trim(),
                time = "10:00 AM",
                location = location.trim(),
                category = category,
            )
            state.copy(calendarEvents = state.calendarEvents + ev)
        }
        emitToast("Event added to calendar!")
    }

    fun addDriveFile(name: String, folder: String, summary: String) {
        updateAndPersist { state ->
            val df = DriveFile(
                id = "drv-${System.currentTimeMillis()}",
                name = name.trim(),
                folder = folder,
                size = "1.1 MB",
                updated = "Nov 28, 2026",
                uploader = state.currentRole.displayName,
                summary = summary.trim(),
            )
            state.copy(driveFiles = listOf(df) + state.driveFiles)
        }
        emitToast("Document uploaded to Campus Drive!")
    }

    fun bookVenue(venue: String, date: String, slot: String, purpose: String): Boolean {
        val conflict = _uiState.value.venueBookings.any { it.venue == venue && it.date == date && it.slot == slot }
        if (conflict) {
            emitToast("Conflict: $venue is already booked for that slot!")
            return false
        }
        updateAndPersist { state ->
            val vb = VenueBooking(
                id = "vb-${System.currentTimeMillis()}",
                venue = venue,
                date = date,
                slot = slot,
                purpose = purpose.trim(),
                bookedBy = state.currentRole.displayName,
                status = "Confirmed",
            )
            state.copy(venueBookings = listOf(vb) + state.venueBookings)
        }
        emitToast("$venue booked successfully!")
        return true
    }

    fun requestGatepass(studentId: String, type: String, outTime: String, reason: String) {
        val id = "GP-2026-${(305..399).random()}"
        updateAndPersist { state ->
            val staff = state.currentRole.isStaff
            val gp = Gatepass(
                id = id,
                studentId = studentId,
                type = type,
                reason = reason.trim(),
                outTime = outTime.trim(),
                returnTime = "Same Day",
                status = if (staff) "Approved" else "Pending",
                approvedBy = if (staff) state.currentRole.displayName else "Awaiting Approval",
            )
            state.copy(gatepasses = listOf(gp) + state.gatepasses)
        }
        emitToast("Gatepass $id submitted!")
    }

    fun updateGatepassStatus(id: String, status: String) {
        updateAndPersist { state ->
            val updated = state.gatepasses.map {
                if (it.id == id) it.copy(status = status, approvedBy = state.currentRole.displayName) else it
            }
            val notifs = prependNotification(
                state,
                "gatepass",
                "Gatepass $id $status",
                "Gatepass updated to $status by ${state.currentRole.displayName}.",
            )
            state.copy(gatepasses = updated, notifications = notifs)
        }
        emitToast("Gatepass $status")
    }

    fun setHostelDay(day: String) {
        updateAndPersist { it.copy(hostelDay = day) }
    }

    fun toggleClubMembership(clubId: String) {
        val target = _uiState.value.clubs.find { it.id == clubId }
        updateAndPersist { state ->
            state.copy(
                clubs = state.clubs.map { cl ->
                    if (cl.id == clubId) {
                        val joined = !cl.joined
                        cl.copy(joined = joined, members = cl.members + if (joined) 1 else -1)
                    } else cl
                }
            )
        }
        if (target != null) {
            emitToast(if (!target.joined) "Joined ${target.name}!" else "Left ${target.name}")
        }
    }

    fun resetDemoData() {
        viewModelScope.launch {
            val fresh = repository.resetDemoData()
            _uiState.value = fresh
            syncExamTimer(fresh)
            emitToast("Demo data restored!")
        }
    }

    class Factory(
        private val repository: CampusRepository,
        private val cloudRepository: CampusCloudRepository? = null,
        private val currentUserId: String = "",
        private val signedInDisplayName: String = "",
        private val signedInEmail: String = "",
        private val signedInPhotoUrl: String? = null,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return CampusViewModel(
                repository = repository,
                cloudRepository = cloudRepository,
                currentUserId = currentUserId,
                signedInDisplayName = signedInDisplayName,
                signedInEmail = signedInEmail,
                signedInPhotoUrl = signedInPhotoUrl,
            ) as T
        }
    }
}
