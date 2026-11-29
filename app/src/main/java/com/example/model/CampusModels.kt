package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.IndigoPrimary
import com.example.ui.theme.VioletSecondary
import java.text.NumberFormat
import java.util.Locale

enum class UserRole(
    val label: String,
    val displayName: String,
    val title: String,
    val avatarInitials: String,
    val badgeColor: Color,
    val studentId: String? = null,
    val linkedChildrenIds: List<String> = emptyList(),
) {
    ADMIN(
        label = "Admin",
        displayName = "Dr. Rajeshwar Rao",
        title = "Principal & Campus Admin",
        avatarInitials = "RR",
        badgeColor = IndigoPrimary,
    ),
    TEACHER(
        label = "Teacher",
        displayName = "Prof. Ananya Verma",
        title = "Senior Faculty · Grade 10-A",
        avatarInitials = "AV",
        badgeColor = VioletSecondary,
    ),
    STUDENT(
        label = "Student",
        displayName = "Aarav Sharma",
        title = "Student · Grade 10-A",
        avatarInitials = "AS",
        badgeColor = EmeraldAccent,
        studentId = "stu-1",
    ),
    PARENT(
        label = "Parent",
        displayName = "Meera Sharma",
        title = "Parent · 2 Linked Children",
        avatarInitials = "MS",
        badgeColor = AmberAccent,
        linkedChildrenIds = listOf("stu-1", "stu-6"),
    );

    val isStaff: Boolean get() = this == ADMIN || this == TEACHER
}

enum class NavCategory(val label: String) {
    OVERVIEW("Overview"),
    ACADEMICS("Academics & Exams"),
    FINANCE("Finance & Billing"),
    COMMUNITY("Parent & Community"),
    CAMPUS_LIFE("Campus Life"),
}

enum class CampusTab(val label: String, val category: NavCategory) {
    DASHBOARD("Dashboard", NavCategory.OVERVIEW),
    GRADEBOOK("Gradebook & Assessments", NavCategory.ACADEMICS),
    ASSIGNMENTS("Assignments & Sharing", NavCategory.ACADEMICS),
    ATTENDANCE("Attendance Tracker", NavCategory.ACADEMICS),
    COURSES("Courses & Schedule", NavCategory.ACADEMICS),
    ONLINE_EXAM("Online Exam & Enrollment", NavCategory.ACADEMICS),
    ADMISSIONS("Admission Management", NavCategory.ACADEMICS),
    PAYMENTS("Payments & Fee Portal", NavCategory.FINANCE),
    INVOICES("Invoices & Credit Notes", NavCategory.FINANCE),
    COMMUNITY("Parent Community Hub", NavCategory.COMMUNITY),
    MESSAGES("Direct Messages", NavCategory.COMMUNITY),
    MY_POSTS("My Posts", NavCategory.COMMUNITY),
    CALENDAR("Campus Calendar", NavCategory.CAMPUS_LIFE),
    DRIVE("Campus Drive", NavCategory.CAMPUS_LIFE),
    VENUES("Book a Venue", NavCategory.CAMPUS_LIFE),
    GATEPASS("Gatepass & My Passes", NavCategory.CAMPUS_LIFE),
    HOSTEL("Hostel Management", NavCategory.CAMPUS_LIFE),
    CLUBS("Clubs & Societies", NavCategory.CAMPUS_LIFE),
    EXTERNAL_LINKS("External Links", NavCategory.CAMPUS_LIFE),
}

data class Student(
    val id: String,
    val name: String,
    val gradeLevel: String,
    val rollNo: String,
    val parentName: String,
    val parentEmail: String,
    val attendanceRate: Int,
    val presentDays: Int,
    val totalDays: Int,
)

data class Course(
    val id: String,
    val code: String,
    val title: String,
    val instructor: String,
    val room: String,
    val schedule: String,
    val enrolled: Int,
    val completion: Int,
    val gradeLevel: String,
    val accentName: String,
)

data class GradeRecord(
    val id: String,
    val studentId: String,
    val courseId: String,
    val assignments: Int,
    val quizzes: Int,
    val midterm: Int,
    val finalExam: Int,
    val remarks: String,
) {
    val weightedTotal: Double
        get() = ((assignments * 0.2 + quizzes * 0.2 + midterm * 0.25 + finalExam * 0.35) * 10).toInt() / 10.0

    val letterGrade: String
        get() = when {
            weightedTotal >= 93.0 -> "A+"
            weightedTotal >= 88.0 -> "A"
            weightedTotal >= 83.0 -> "A-"
            weightedTotal >= 78.0 -> "B+"
            weightedTotal >= 73.0 -> "B"
            weightedTotal >= 68.0 -> "C+"
            weightedTotal >= 60.0 -> "C"
            else -> "D"
        }

    val gpa: Double
        get() = when {
            weightedTotal >= 93.0 -> 4.0
            weightedTotal >= 88.0 -> 3.8
            weightedTotal >= 83.0 -> 3.6
            weightedTotal >= 78.0 -> 3.3
            weightedTotal >= 73.0 -> 3.0
            weightedTotal >= 68.0 -> 2.6
            weightedTotal >= 60.0 -> 2.2
            else -> 1.5
        }
}

enum class AttendanceStatus(val label: String) {
    PRESENT("Present"),
    LATE("Late"),
    ABSENT("Absent"),
}

enum class InvoiceStatus(val label: String) {
    PAID("Paid"),
    PENDING("Pending"),
    OVERDUE("Overdue"),
}

enum class AssignmentSubmissionStatus(val label: String) {
    PENDING("Pending"),
    SUBMITTED("Submitted"),
    GRADED("Graded"),
}

data class AssignmentSubmission(
    val studentId: String,
    val submittedAt: String,
    val noteOrLink: String,
    val attachmentName: String,
    val status: AssignmentSubmissionStatus,
    val score: Int? = null,
    val teacherFeedback: String = "",
)

data class AssignmentItem(
    val id: String,
    val courseId: String,
    val gradeLevel: String,
    val title: String,
    val description: String,
    val dueDate: String,
    val maxPoints: Int,
    val attachmentName: String,
    val sharedBy: String,
    val sharedAt: String,
    val submissions: List<AssignmentSubmission> = emptyList(),
)

data class FeeInvoice(
    val id: String,
    val studentId: String,
    val feeHead: String,
    val term: String,
    val dueDate: String,
    val amount: Int,
    val paidAmount: Int,
    val status: InvoiceStatus,
    val receiptNo: String? = null,
    val paymentMethod: String? = null,
    val paidDate: String? = null,
) {
    val balanceDue: Int get() = (amount - paidAmount).coerceAtLeast(0)
}

data class CreditNote(
    val id: String,
    val studentId: String,
    val title: String,
    val reason: String,
    val issuedDate: String,
    val amount: Int,
    val status: String,
)

data class ExamQuestion(
    val id: String,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
)

data class ExamEnrollment(
    val id: String,
    val studentId: String,
    val courseCode: String,
    val subject: String,
    val examDate: String,
    val hall: String,
    val enrolled: Boolean,
)

data class AdmissionApplication(
    val id: String,
    val applicantName: String,
    val grade: String,
    val guardian: String,
    val entranceScore: Int,
    val appliedDate: String,
    val status: String,
)

data class CommunityChannel(
    val id: String,
    val name: String,
    val description: String,
    val announcementOnly: Boolean,
)

data class PostComment(
    val id: String,
    val author: String,
    val role: String,
    val text: String,
    val time: String,
)

data class CommunityPost(
    val id: String,
    val channelId: String,
    val author: String,
    val role: String,
    val avatar: String,
    val timestamp: String,
    val tag: String,
    val title: String,
    val body: String,
    val likes: Int,
    val likedByMe: Boolean,
    val isEvent: Boolean,
    val rsvpCount: Int,
    val rsvpedByMe: Boolean,
    val comments: List<PostComment>,
)

data class DirectMessage(
    val senderIsMe: Boolean,
    val text: String,
    val time: String,
)

data class DirectMessageThread(
    val id: String,
    val participantName: String,
    val participantRole: String,
    val avatar: String,
    val online: Boolean,
    val unread: Int,
    val messages: List<DirectMessage>,
)

data class CalendarEvent(
    val id: String,
    val date: String,
    val title: String,
    val time: String,
    val location: String,
    val category: String,
)

data class DriveFile(
    val id: String,
    val name: String,
    val folder: String,
    val size: String,
    val updated: String,
    val uploader: String,
    val summary: String,
)

data class VenueBooking(
    val id: String,
    val venue: String,
    val date: String,
    val slot: String,
    val purpose: String,
    val bookedBy: String,
    val status: String,
)

data class Gatepass(
    val id: String,
    val studentId: String,
    val type: String,
    val reason: String,
    val outTime: String,
    val returnTime: String,
    val status: String,
    val approvedBy: String,
)

data class HostelRoom(
    val block: String,
    val room: String,
    val occupant: String,
    val warden: String,
    val capacity: String,
    val status: String,
)

data class HostelTicket(
    val id: String,
    val room: String,
    val issue: String,
    val reportedBy: String,
    val status: String,
)

data class Club(
    val id: String,
    val name: String,
    val category: String,
    val mentor: String,
    val schedule: String,
    val members: Int,
    val joined: Boolean,
    val description: String,
)

data class AppNotification(
    val id: String,
    val type: String,
    val title: String,
    val message: String,
    val time: String,
    val read: Boolean,
)

data class FinancialSummary(
    val totalAnnual: Int,
    val totalPaid: Int,
    val totalCredits: Int,
    val pendingBalance: Int,
    val invoices: List<FeeInvoice>,
    val credits: List<CreditNote>,
)

data class CampusUiState(
    val currentRole: UserRole = UserRole.ADMIN,
    val currentTab: CampusTab = CampusTab.DASHBOARD,
    val selectedChildId: String = "stu-1",
    val collapsedCategories: Set<NavCategory> = emptySet(),
    val activeChannelId: String = "ch-announcements",
    val activeDmId: String = "dm-1",
    val gradebookFilterCourse: String = "all",
    val gradebookSearch: String = "",
    val assignmentFilterCourse: String = "all",
    val attendanceClass: String = "Grade 10-A",
    val attendanceDate: String = "2026-11-28",
    val feeFilterStatus: String = "all",
    val feeFilterHead: String = "all",
    val examSubTab: Int = 0, // 0 = Live MCQ Exam, 1 = Enrollment & Admit Card
    val examIndex: Int = 0,
    val examAnswers: Map<Int, Int> = emptyMap(),
    val examSubmitted: Boolean = false,
    val examSecondsLeft: Int = 900,
    val hostelDay: String = "Monday",
    val receiptCounter: Int = 1042,
    val students: List<Student> = emptyList(),
    val courses: List<Course> = emptyList(),
    val grades: List<GradeRecord> = emptyList(),
    val assignments: List<AssignmentItem> = emptyList(),
    val attendanceRecords: Map<String, Map<String, AttendanceStatus>> = emptyMap(),
    val feeInvoices: List<FeeInvoice> = emptyList(),
    val creditNotes: List<CreditNote> = emptyList(),
    val examQuestions: List<ExamQuestion> = emptyList(),
    val examEnrollments: List<ExamEnrollment> = emptyList(),
    val admissions: List<AdmissionApplication> = emptyList(),
    val channels: List<CommunityChannel> = emptyList(),
    val posts: List<CommunityPost> = emptyList(),
    val directMessages: List<DirectMessageThread> = emptyList(),
    val calendarEvents: List<CalendarEvent> = emptyList(),
    val driveFiles: List<DriveFile> = emptyList(),
    val venueBookings: List<VenueBooking> = emptyList(),
    val gatepasses: List<Gatepass> = emptyList(),
    val hostelRooms: List<HostelRoom> = emptyList(),
    val hostelTickets: List<HostelTicket> = emptyList(),
    val clubs: List<Club> = emptyList(),
    val notifications: List<AppNotification> = emptyList(),
)

fun formatInr(amount: Int): String {
    val format = NumberFormat.getNumberInstance(Locale("en", "IN"))
    return "₹${format.format(amount)}"
}
