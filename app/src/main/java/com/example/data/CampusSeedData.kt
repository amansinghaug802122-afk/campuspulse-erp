package com.example.data

import com.example.model.AdmissionApplication
import com.example.model.AppNotification
import com.example.model.AssignmentItem
import com.example.model.AssignmentSubmission
import com.example.model.AssignmentSubmissionStatus
import com.example.model.AttendanceStatus
import com.example.model.CalendarEvent
import com.example.model.CampusUiState
import com.example.model.Club
import com.example.model.CommunityChannel
import com.example.model.CommunityPost
import com.example.model.Course
import com.example.model.CreditNote
import com.example.model.DirectMessage
import com.example.model.DirectMessageThread
import com.example.model.DriveFile
import com.example.model.ExamEnrollment
import com.example.model.ExamQuestion
import com.example.model.FeeInvoice
import com.example.model.Gatepass
import com.example.model.GradeRecord
import com.example.model.HostelRoom
import com.example.model.HostelTicket
import com.example.model.InvoiceStatus
import com.example.model.PostComment
import com.example.model.Student
import com.example.model.VenueBooking

object CampusSeedData {
    fun createDefaultState(): CampusUiState = CampusUiState(
        students = listOf(
            Student("stu-1", "Aarav Sharma", "Grade 10-A", "10A-01", "Meera Sharma", "meera.sharma@email.com", 94, 47, 50),
            Student("stu-2", "Priya Nair", "Grade 10-A", "10A-02", "Suresh Nair", "suresh.nair@email.com", 96, 48, 50),
            Student("stu-3", "Rohan Malhotra", "Grade 10-A", "10A-03", "Vikram Malhotra", "vikram.m@email.com", 70, 35, 50),
            Student("stu-4", "Zoya Khan", "Grade 10-A", "10A-04", "Farhan Khan", "farhan.k@email.com", 88, 44, 50),
            Student("stu-5", "Kabir Patel", "Grade 10-A", "10A-05", "Neha Patel", "neha.p@email.com", 72, 36, 50),
            Student("stu-6", "Diya Sharma", "Grade 7-B", "7B-08", "Meera Sharma", "meera.sharma@email.com", 92, 46, 50),
            Student("stu-7", "Ishaan Verma", "Grade 7-B", "7B-12", "Ritu Verma", "ritu.v@email.com", 84, 42, 50),
        ),
        courses = listOf(
            Course("crs-math", "MATH-101", "Advanced Mathematics", "Prof. Ananya Verma", "Room 204", "Mon, Wed, Fri · 09:00 AM", 32, 78, "Grade 10-A", "indigo"),
            Course("crs-cs", "CS-204", "Computer Science & Python", "Mr. Devansh Kulkarni", "Lab 02", "Tue, Thu · 10:30 AM", 28, 85, "Grade 10-A", "violet"),
            Course("crs-phy", "PHY-102", "Applied Physics", "Dr. Kavita Iyer", "Science Wing 3B", "Mon, Wed · 11:30 AM", 30, 72, "Grade 10-A", "emerald"),
            Course("crs-eng", "ENG-105", "English Literature", "Ms. Clara D’Souza", "Room 108", "Tue, Thu, Fri · 01:30 PM", 34, 90, "Grade 10-A", "amber"),
            Course("crs-sci7", "SCI-071", "Integrated Science (7-B)", "Dr. Kavita Iyer", "Room 112", "Mon, Wed, Fri · 10:00 AM", 29, 80, "Grade 7-B", "sky"),
            Course("crs-math7", "MATH-072", "Pre-Algebra & Geometry (7-B)", "Prof. Ananya Verma", "Room 115", "Tue, Thu · 09:00 AM", 29, 74, "Grade 7-B", "rose"),
        ),
        grades = listOf(
            GradeRecord("g-1", "stu-1", "crs-math", 92, 88, 91, 94, "Consistently strong analytical thinking and problem-solving."),
            GradeRecord("g-2", "stu-1", "crs-cs", 96, 95, 93, 98, "Outstanding coding project and clean documentation."),
            GradeRecord("g-3", "stu-1", "crs-phy", 85, 82, 86, 88, "Good grasp of mechanics; lab reports are very neat."),
            GradeRecord("g-4", "stu-1", "crs-eng", 88, 90, 84, 89, "Thoughtful essays and active classroom participation."),
            GradeRecord("g-5", "stu-2", "crs-math", 95, 94, 96, 95, "Top performer in the cohort."),
            GradeRecord("g-6", "stu-2", "crs-cs", 90, 92, 89, 93, "Excellent debugging skills and teamwork."),
            GradeRecord("g-7", "stu-3", "crs-math", 68, 64, 62, 70, "Needs regular attendance and extra practice on trigonometry."),
            GradeRecord("g-8", "stu-3", "crs-phy", 72, 68, 70, 74, "Improving steadily; encourage lab participation."),
            GradeRecord("g-9", "stu-4", "crs-math", 84, 86, 82, 87, "Very methodical approach to equations."),
            GradeRecord("g-10", "stu-6", "crs-sci7", 91, 89, 93, 92, "Very curious learner; won best model at the Science Expo."),
            GradeRecord("g-11", "stu-6", "crs-math7", 86, 84, 88, 90, "Strong geometry skills and neat classwork."),
            GradeRecord("g-12", "stu-7", "crs-sci7", 80, 78, 82, 84, "Good conceptual understanding."),
        ),
        assignments = listOf(
            AssignmentItem(
                id = "asg-1",
                courseId = "crs-math",
                gradeLevel = "Grade 10-A",
                title = "Trigonometric Identities Problem Set #4",
                description = "Solve exercises 1–12 on trigonometric identities and inverse functions. Show all algebraic steps clearly.",
                dueDate = "2026-12-03",
                maxPoints = 50,
                attachmentName = "Trigonometry_Problem_Set_04.pdf",
                sharedBy = "Prof. Ananya Verma",
                sharedAt = "Nov 26, 2026",
                submissions = listOf(
                    AssignmentSubmission(
                        studentId = "stu-1",
                        submittedAt = "Nov 28, 2026 · 11:20 AM",
                        noteOrLink = "Completed all 12 proofs with double-angle verification.",
                        attachmentName = "Aarav_Trig_Set04.pdf",
                        status = AssignmentSubmissionStatus.GRADED,
                        score = 48,
                        teacherFeedback = "Excellent step-by-step derivations!",
                    ),
                    AssignmentSubmission(
                        studentId = "stu-2",
                        submittedAt = "Nov 28, 2026 · 01:05 PM",
                        noteOrLink = "Attached scanned solution sheet.",
                        attachmentName = "Priya_Trig_Solutions.pdf",
                        status = AssignmentSubmissionStatus.SUBMITTED,
                    ),
                ),
            ),
            AssignmentItem(
                id = "asg-2",
                courseId = "crs-cs",
                gradeLevel = "Grade 10-A",
                title = "Python Recursion & Binary Search Lab",
                description = "Implement recursive binary search and merge sort in Python, including unit tests for edge cases.",
                dueDate = "2026-12-06",
                maxPoints = 100,
                attachmentName = "Python_Recursion_Lab_Prompt.md",
                sharedBy = "Mr. Devansh Kulkarni",
                sharedAt = "Nov 27, 2026",
                submissions = listOf(
                    AssignmentSubmission(
                        studentId = "stu-1",
                        submittedAt = "Nov 28, 2026 · 02:10 PM",
                        noteOrLink = "Submitted repo link and test output screenshot.",
                        attachmentName = "binary_search_lab.py",
                        status = AssignmentSubmissionStatus.SUBMITTED,
                    ),
                ),
            ),
            AssignmentItem(
                id = "asg-3",
                courseId = "crs-phy",
                gradeLevel = "Grade 10-A",
                title = "Newton’s Laws & Friction Lab Report",
                description = "Record inclined-plane acceleration observations and calculate static vs. kinetic friction coefficients.",
                dueDate = "2026-12-08",
                maxPoints = 40,
                attachmentName = "Newton_Laws_Lab_Worksheet.pdf",
                sharedBy = "Dr. Kavita Iyer",
                sharedAt = "Nov 28, 2026",
                submissions = emptyList(),
            ),
            AssignmentItem(
                id = "asg-4",
                courseId = "crs-sci7",
                gradeLevel = "Grade 7-B",
                title = "Solar Energy Model & Sustainability Brief",
                description = "Prepare a 2-page summary of your solar car circuit diagram and energy efficiency findings.",
                dueDate = "2026-12-04",
                maxPoints = 50,
                attachmentName = "Solar_Energy_Project_Brief.pdf",
                sharedBy = "Dr. Kavita Iyer",
                sharedAt = "Nov 25, 2026",
                submissions = listOf(
                    AssignmentSubmission(
                        studentId = "stu-6",
                        submittedAt = "Nov 27, 2026 · 04:40 PM",
                        noteOrLink = "Uploaded circuit diagram and efficiency table.",
                        attachmentName = "Diya_Solar_Brief.pdf",
                        status = AssignmentSubmissionStatus.GRADED,
                        score = 47,
                        teacherFeedback = "Great diagram and clear measurements!",
                    ),
                ),
            ),
        ),
        attendanceRecords = mapOf(
            "2026-11-28" to mapOf(
                "stu-1" to AttendanceStatus.PRESENT,
                "stu-2" to AttendanceStatus.PRESENT,
                "stu-3" to AttendanceStatus.ABSENT,
                "stu-4" to AttendanceStatus.PRESENT,
                "stu-5" to AttendanceStatus.LATE,
                "stu-6" to AttendanceStatus.PRESENT,
                "stu-7" to AttendanceStatus.PRESENT,
            ),
            "2026-11-27" to mapOf(
                "stu-1" to AttendanceStatus.PRESENT,
                "stu-2" to AttendanceStatus.PRESENT,
                "stu-3" to AttendanceStatus.PRESENT,
                "stu-4" to AttendanceStatus.LATE,
                "stu-5" to AttendanceStatus.ABSENT,
                "stu-6" to AttendanceStatus.PRESENT,
                "stu-7" to AttendanceStatus.PRESENT,
            ),
            "2026-11-26" to mapOf(
                "stu-1" to AttendanceStatus.PRESENT,
                "stu-2" to AttendanceStatus.PRESENT,
                "stu-3" to AttendanceStatus.ABSENT,
                "stu-4" to AttendanceStatus.PRESENT,
                "stu-5" to AttendanceStatus.PRESENT,
                "stu-6" to AttendanceStatus.LATE,
                "stu-7" to AttendanceStatus.PRESENT,
            ),
        ),
        feeInvoices = listOf(
            FeeInvoice("INV-2026-081", "stu-1", "Tuition Fee", "Term 1 (Jul–Oct 2026)", "2026-08-15", 42000, 42000, InvoiceStatus.PAID, "REC-2026-1018", "UPI (GPay)", "2026-08-10"),
            FeeInvoice("INV-2026-082", "stu-1", "Tuition Fee", "Term 2 (Nov 2026–Feb 2027)", "2026-12-05", 42000, 0, InvoiceStatus.PENDING),
            FeeInvoice("INV-2026-083", "stu-1", "Lab & Library Fee", "Annual STEM & Robotics Lab", "2026-12-10", 8500, 0, InvoiceStatus.PENDING),
            FeeInvoice("INV-2026-084", "stu-1", "Exam Enrollment Fee", "Winter Term Finals 2026", "2026-11-20", 2500, 0, InvoiceStatus.OVERDUE),
            FeeInvoice("INV-2026-085", "stu-6", "Tuition Fee", "Term 1 (Jul–Oct 2026)", "2026-08-15", 34000, 34000, InvoiceStatus.PAID, "REC-2026-1024", "HDFC NetBanking", "2026-08-12"),
            FeeInvoice("INV-2026-086", "stu-6", "Tuition Fee", "Term 2 (Nov 2026–Feb 2027)", "2026-12-05", 34000, 0, InvoiceStatus.PENDING),
            FeeInvoice("INV-2026-087", "stu-6", "Transport Fee", "Route #4 — Malviya Nagar Shuttle", "2026-12-01", 9000, 0, InvoiceStatus.PENDING),
            FeeInvoice("INV-2026-088", "stu-2", "Hostel & Mess Fee", "Kaveri Girls Hostel · Q2", "2026-11-15", 28000, 28000, InvoiceStatus.PAID, "REC-2026-1039", "Credit Card", "2026-11-12"),
            FeeInvoice("INV-2026-089", "stu-3", "Tuition Fee", "Term 2 (Nov 2026–Feb 2027)", "2026-11-18", 42000, 0, InvoiceStatus.OVERDUE),
        ),
        creditNotes = listOf(
            CreditNote("CN-2026-011", "stu-6", "Sibling Concession Waiver (10%)", "Second child enrolled in CampusPulse Academy (Linked to Aarav Sharma)", "2026-08-05", 3400, "Applied"),
            CreditNote("CN-2026-012", "stu-1", "STEM Olympiad Merit Scholarship", "State-level 1st Rank in Regional Coding & Math Olympiad", "2026-10-18", 5000, "Applied"),
            CreditNote("CN-2026-013", "stu-2", "Academic Excellence Credit Note", "Top 1% Cohort GPA Distinction", "2026-10-20", 4000, "Applied"),
        ),
        examQuestions = listOf(
            ExamQuestion("q1", "What is the time complexity of binary search on a sorted array of n elements?", listOf("O(n)", "O(log n)", "O(n log n)", "O(1)"), 1),
            ExamQuestion("q2", "If f(x) = 3x² - 4x + 5, what is the value of the derivative f′(2)?", listOf("8", "12", "4", "10"), 0),
            ExamQuestion("q3", "Which law of thermodynamics states that entropy of an isolated system always increases?", listOf("Zeroth Law", "First Law", "Second Law", "Third Law"), 2),
            ExamQuestion("q4", "In Python, which keyword is used to handle exceptions cleanly?", listOf("catch", "except", "handle", "rescue"), 1),
            ExamQuestion("q5", "What is the SI unit of electric potential difference?", listOf("Ampere", "Ohm", "Volt", "Coulomb"), 2),
        ),
        examEnrollments = listOf(
            ExamEnrollment("enr-1", "stu-1", "MATH-101", "Advanced Mathematics", "2026-12-14 · 09:30 AM", "Main Exam Hall A · Seat 14", true),
            ExamEnrollment("enr-2", "stu-1", "CS-204", "Computer Science & Python", "2026-12-16 · 09:30 AM", "Computer Wing Lab 02 · Seat 04", true),
            ExamEnrollment("enr-3", "stu-1", "PHY-102", "Applied Physics", "2026-12-18 · 09:30 AM", "Main Exam Hall A · Seat 14", true),
            ExamEnrollment("enr-4", "stu-1", "ENG-105", "English Literature", "2026-12-21 · 09:30 AM", "Main Exam Hall A · Seat 14", false),
            ExamEnrollment("enr-5", "stu-6", "SCI-071", "Integrated Science (7-B)", "2026-12-15 · 09:30 AM", "Junior Block Room 112 · Seat 08", true),
            ExamEnrollment("enr-6", "stu-6", "MATH-072", "Pre-Algebra & Geometry (7-B)", "2026-12-17 · 09:30 AM", "Junior Block Room 112 · Seat 08", true),
        ),
        admissions = listOf(
            AdmissionApplication("ADM-2027-041", "Vivaan Deshmukh", "Grade 10-A", "Sanjay Deshmukh", 91, "2026-11-22", "Approved"),
            AdmissionApplication("ADM-2027-042", "Anika Choudhary", "Grade 7-B", "Rajeev Choudhary", 86, "2026-11-24", "Interview"),
            AdmissionApplication("ADM-2027-043", "Reyansh Joshi", "Grade 9-A", "Pooja Joshi", 79, "2026-11-25", "Doc Verification"),
            AdmissionApplication("ADM-2027-044", "Myra Kapoor", "Grade 7-B", "Amit Kapoor", 94, "2026-11-27", "Approved"),
            AdmissionApplication("ADM-2027-045", "Devansh Rathore", "Grade 11-Sci", "Mahendra Rathore", 83, "2026-11-28", "Applied"),
        ),
        channels = listOf(
            CommunityChannel("ch-announcements", "campus-announcements", "Official school circulars, fee deadlines & exam timetables", true),
            CommunityChannel("ch-10a-parents", "grade-10A-parents", "Class 10-A parent-teacher coordination & study updates", false),
            CommunityChannel("ch-pta-events", "pta-and-events", "Parent-Teacher Association meetings, annual day & volunteering", false),
            CommunityChannel("ch-sports", "sports-and-clubs", "Inter-school tournaments, robotics club & art workshops", false),
        ),
        posts = listOf(
            CommunityPost(
                id = "post-1",
                channelId = "ch-announcements",
                author = "Dr. Rajeshwar Rao",
                role = "Admin",
                avatar = "RR",
                timestamp = "2 hours ago",
                tag = "Exam Alert",
                title = "Winter Term Final Examinations & Admit Card Release",
                body = "Dear Parents and Students, Winter Term Final Examinations commence on December 14, 2026. Students can verify subject enrollment and download their Admit Cards under Academics & Exams → Online Exam & Enrollment.",
                likes = 28,
                likedByMe = false,
                isEvent = false,
                rsvpCount = 0,
                rsvpedByMe = false,
                comments = listOf(
                    PostComment("c-1", "Prof. Ananya Verma", "Teacher", "Grade 10-A revision worksheets are uploaded in Campus Drive.", "1 hour ago"),
                ),
            ),
            CommunityPost(
                id = "post-2",
                channelId = "ch-10a-parents",
                author = "Prof. Ananya Verma",
                role = "Teacher",
                avatar = "AV",
                timestamp = "3 hours ago",
                tag = "Discussion",
                title = "Grade 10-A Science & Math Mock Test Feedback",
                body = "Hello Grade 10-A parents! Overall class performance in this week’s mock assessment jumped by 6%. Optional doubt-clearing session runs this Wednesday at 2:45 PM.",
                likes = 15,
                likedByMe = false,
                isEvent = false,
                rsvpCount = 0,
                rsvpedByMe = false,
                comments = listOf(
                    PostComment("c-2", "Meera Sharma", "Parent", "Thank you Ma’am! Aarav will definitely attend Wednesday’s session.", "2 hours ago"),
                ),
            ),
            CommunityPost(
                id = "post-3",
                channelId = "ch-pta-events",
                author = "Meera Sharma",
                role = "Parent",
                avatar = "MS",
                timestamp = "5 hours ago",
                tag = "Event",
                title = "Annual Winter Science & Cultural Carnival — Parent Volunteers!",
                body = "Join us on Saturday, December 5 at the Main Auditorium Courtyard (10:00 AM – 3:00 PM). Click RSVP below if your family is attending!",
                likes = 22,
                likedByMe = false,
                isEvent = true,
                rsvpCount = 34,
                rsvpedByMe = false,
                comments = emptyList(),
            ),
        ),
        directMessages = listOf(
            DirectMessageThread(
                id = "dm-1",
                participantName = "Prof. Ananya Verma",
                participantRole = "Class Advisor · Grade 10-A (Math)",
                avatar = "AV",
                online = true,
                unread = 1,
                messages = listOf(
                    DirectMessage(false, "Hello Mrs. Sharma! Aarav scored 94% in the recent Mathematics final prep quiz.", "10:15 AM"),
                    DirectMessage(true, "That is wonderful news, Prof. Verma! Thank you for the update.", "10:22 AM"),
                    DirectMessage(false, "Please remind him to bring his signed lab consent form on Monday.", "10:25 AM"),
                ),
            ),
            DirectMessageThread(
                id = "dm-2",
                participantName = "Dr. Kavita Iyer",
                participantRole = "Physics & Grade 7-B Science Faculty",
                avatar = "KI",
                online = true,
                unread = 0,
                messages = listOf(
                    DirectMessage(false, "Hi Meera! Diya’s solar energy model won 1st place in the Grade 7-B Science exhibition!", "Yesterday"),
                    DirectMessage(true, "She will be thrilled! Thank you so much for mentoring her.", "Yesterday"),
                ),
            ),
        ),
        calendarEvents = listOf(
            CalendarEvent("ev-1", "2026-12-05", "Annual Winter Science & Cultural Carnival", "10:00 AM – 03:00 PM", "Main Auditorium Courtyard", "Community"),
            CalendarEvent("ev-2", "2026-12-09", "Parent-Teacher Progress Conference (PTM)", "02:00 PM – 05:00 PM", "Main Hall", "PTA"),
            CalendarEvent("ev-3", "2026-12-14", "Winter Term Final Examinations Begin", "09:30 AM", "All Academic Blocks", "Exams"),
            CalendarEvent("ev-4", "2026-12-20", "Inter-School Robotics & AI Hackathon", "11:00 AM", "STEM Innovation Lab", "Clubs"),
        ),
        driveFiles = listOf(
            DriveFile("drv-1", "Grade_10A_Winter_Exam_Syllabus_2026.pdf", "Exam Syllabi", "1.4 MB", "Nov 26, 2026", "Dr. Rajeshwar Rao", "Complete chapter-wise weightage and blueprint for Mathematics, Applied Physics, Computer Science, and English."),
            DriveFile("drv-2", "Annual_Fee_Structure_&_Concession_Policy.pdf", "Finance & Circulars", "820 KB", "Nov 15, 2026", "Accounts Office", "Term-wise tuition, lab, transport, and hostel fee breakdown along with sibling discount and merit scholarship guidelines."),
            DriveFile("drv-3", "Python_Data_Structures_Lab_Manual.pdf", "Lab Manuals", "3.1 MB", "Nov 20, 2026", "Mr. Devansh Kulkarni", "15 hands-on Python lab exercises covering recursion, sorting algorithms, file I/O, and exception handling."),
            DriveFile("drv-4", "Winter_Carnival_Volunteer_Roster.xlsx", "PTA & Events", "410 KB", "Nov 27, 2026", "Meera Sharma", "Booth assignments, safety guidelines, and parent volunteer shift schedules for December 5."),
        ),
        venueBookings = listOf(
            VenueBooking("vb-1", "Main Auditorium", "2026-12-05", "09:00 AM – 03:00 PM", "Annual Winter Science & Cultural Carnival", "PTA Committee", "Confirmed"),
            VenueBooking("vb-2", "Computer Lab 02", "2026-12-03", "02:00 PM – 04:00 PM", "Robotics Hackathon Team Trials", "Mr. Devansh Kulkarni", "Confirmed"),
            VenueBooking("vb-3", "Seminar Hall A", "2026-12-09", "01:30 PM – 04:30 PM", "Grade 10-A Parent-Teacher Conference", "Prof. Ananya Verma", "Confirmed"),
        ),
        gatepasses = listOf(
            Gatepass("GP-2026-301", "stu-1", "Early Leave", "Dental Orthodontist Appointment with Parent", "2026-11-29 · 01:15 PM", "Same Day (Home)", "Approved", "Dr. Rajeshwar Rao"),
            Gatepass("GP-2026-302", "stu-6", "Weekend Home Visit", "Family Wedding Function in Udaipur", "2026-12-04 · 03:00 PM", "2026-12-06 · 06:00 PM", "Pending", "Awaiting Warden/Admin"),
            Gatepass("GP-2026-303", "stu-2", "Outing Pass", "National Science Book Fair Visit", "2026-11-30 · 04:00 PM", "2026-11-30 · 07:30 PM", "Approved", "Dr. Kavita Iyer"),
        ),
        hostelRooms = listOf(
            HostelRoom("Aravalli Boys Hostel", "A-204", "Rohan Malhotra (10-A)", "Mr. Harish Sharma", "2/2", "Occupied"),
            HostelRoom("Aravalli Boys Hostel", "A-208", "Kabir Patel (10-A)", "Mr. Harish Sharma", "1/2", "1 Bed Vacant"),
            HostelRoom("Kaveri Girls Hostel", "K-105", "Priya Nair (10-A)", "Mrs. Sunita Rao", "2/2", "Occupied"),
            HostelRoom("Kaveri Girls Hostel", "K-112", "Zoya Khan (10-A)", "Mrs. Sunita Rao", "2/2", "Occupied"),
        ),
        hostelTickets = listOf(
            HostelTicket("HM-101", "A-204", "Study desk LED lamp flickering", "Rohan Malhotra", "Resolved"),
            HostelTicket("HM-102", "K-105", "Solar water heater thermostat check", "Priya Nair", "In Progress"),
        ),
        clubs = listOf(
            Club("clb-1", "Robotics & AI Club", "STEM & Tech", "Mr. Devansh Kulkarni", "Thu · 03:30 PM (Lab 02)", 42, true, "Design autonomous bots, Arduino sensors, and compete in regional STEM hackathons."),
            Club("clb-2", "Coding & Algorithms Society", "Computer Science", "Prof. Ananya Verma", "Tue · 03:30 PM (Lab 01)", 56, true, "Weekly competitive programming sprints, Python workshops, and open-source app builds."),
            Club("clb-3", "Literary & Drama Guild", "Arts & Culture", "Ms. Clara D’Souza", "Fri · 03:00 PM (Auditorium)", 38, false, "Debate tournaments, Model UN prep, creative writing anthologies, and annual theater."),
            Club("clb-4", "Eco Warriors & Sustainability", "Social Impact", "Dr. Kavita Iyer", "Wed · 03:15 PM (Botanical Garden)", 31, false, "Campus solar audits, zero-waste drives, and urban hydroponics gardening."),
        ),
        notifications = listOf(
            AppNotification("n-1", "finance", "Term 2 Fee Invoice Generated", "Invoice INV-2026-082 (₹42,000) for Aarav Sharma is due Dec 5.", "10 mins ago", false),
            AppNotification("n-2", "grade", "New Grade Published", "Aarav Sharma scored 96% in Computer Science & Python.", "45 mins ago", false),
            AppNotification("n-3", "attendance", "Low Attendance Alert", "Rohan Malhotra (Grade 10-A) is at 70% attendance (<75%).", "1 hour ago", false),
            AppNotification("n-4", "gatepass", "Gatepass Approved", "Gatepass GP-2026-301 for Aarav Sharma has been approved.", "2 hours ago", true),
        ),
    )
}
