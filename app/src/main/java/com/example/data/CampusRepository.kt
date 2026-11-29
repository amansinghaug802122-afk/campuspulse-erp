package com.example.data

import com.example.data.local.CampusSnapshotDao
import com.example.data.local.CampusSnapshotEntity
import com.example.model.AdmissionApplication
import com.example.model.AppNotification
import com.example.model.AssignmentItem
import com.example.model.AssignmentSubmission
import com.example.model.AssignmentSubmissionStatus
import com.example.model.AttendanceStatus
import com.example.model.CalendarEvent
import com.example.model.CampusTab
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
import com.example.model.NavCategory
import com.example.model.PostComment
import com.example.model.Student
import com.example.model.UserRole
import com.example.model.VenueBooking
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

class CampusRepository(private val dao: CampusSnapshotDao) {

    fun observeState(): Flow<CampusUiState> = dao.observeSnapshot().map { entity ->
        if (entity == null) {
            CampusSeedData.createDefaultState()
        } else {
            runCatching { decodeState(entity.stateJson) }
                .getOrElse { CampusSeedData.createDefaultState() }
        }
    }

    suspend fun ensureSeeded() {
        if (dao.getSnapshotOnce() == null) {
            val seed = CampusSeedData.createDefaultState()
            dao.saveSnapshot(CampusSnapshotEntity(id = 1, stateJson = encodeState(seed)))
        }
    }

    suspend fun saveState(state: CampusUiState) {
        dao.saveSnapshot(CampusSnapshotEntity(id = 1, stateJson = encodeState(state)))
    }

    suspend fun resetDemoData(): CampusUiState {
        dao.clearAll()
        val seed = CampusSeedData.createDefaultState()
        saveState(seed)
        return seed
    }

    private fun encodeState(s: CampusUiState): String {
        val root = JSONObject()
        root.put("currentRole", s.currentRole.name)
        root.put("currentTab", s.currentTab.name)
        root.put("selectedChildId", s.selectedChildId)
        root.put("collapsedCategories", JSONArray(s.collapsedCategories.map { it.name }))
        root.put("activeChannelId", s.activeChannelId)
        root.put("activeDmId", s.activeDmId)
        root.put("gradebookFilterCourse", s.gradebookFilterCourse)
        root.put("gradebookSearch", s.gradebookSearch)
        root.put("assignmentFilterCourse", s.assignmentFilterCourse)
        root.put("attendanceClass", s.attendanceClass)
        root.put("attendanceDate", s.attendanceDate)
        root.put("feeFilterStatus", s.feeFilterStatus)
        root.put("feeFilterHead", s.feeFilterHead)
        root.put("examSubTab", s.examSubTab)
        root.put("examIndex", s.examIndex)
        root.put("examSubmitted", s.examSubmitted)
        root.put("examSecondsLeft", s.examSecondsLeft)
        root.put("hostelDay", s.hostelDay)
        root.put("receiptCounter", s.receiptCounter)

        val examAns = JSONObject()
        s.examAnswers.forEach { (k, v) -> examAns.put(k.toString(), v) }
        root.put("examAnswers", examAns)

        root.put("students", JSONArray().apply {
            s.students.forEach { st ->
                put(JSONObject().apply {
                    put("id", st.id)
                    put("name", st.name)
                    put("gradeLevel", st.gradeLevel)
                    put("rollNo", st.rollNo)
                    put("parentName", st.parentName)
                    put("parentEmail", st.parentEmail)
                    put("attendanceRate", st.attendanceRate)
                    put("presentDays", st.presentDays)
                    put("totalDays", st.totalDays)
                })
            }
        })

        root.put("courses", JSONArray().apply {
            s.courses.forEach { c ->
                put(JSONObject().apply {
                    put("id", c.id)
                    put("code", c.code)
                    put("title", c.title)
                    put("instructor", c.instructor)
                    put("room", c.room)
                    put("schedule", c.schedule)
                    put("enrolled", c.enrolled)
                    put("completion", c.completion)
                    put("gradeLevel", c.gradeLevel)
                    put("accentName", c.accentName)
                })
            }
        })

        root.put("grades", JSONArray().apply {
            s.grades.forEach { g ->
                put(JSONObject().apply {
                    put("id", g.id)
                    put("studentId", g.studentId)
                    put("courseId", g.courseId)
                    put("assignments", g.assignments)
                    put("quizzes", g.quizzes)
                    put("midterm", g.midterm)
                    put("finalExam", g.finalExam)
                    put("remarks", g.remarks)
                })
            }
        })

        root.put("assignments", JSONArray().apply {
            s.assignments.forEach { a ->
                put(JSONObject().apply {
                    put("id", a.id)
                    put("courseId", a.courseId)
                    put("gradeLevel", a.gradeLevel)
                    put("title", a.title)
                    put("description", a.description)
                    put("dueDate", a.dueDate)
                    put("maxPoints", a.maxPoints)
                    put("attachmentName", a.attachmentName)
                    put("sharedBy", a.sharedBy)
                    put("sharedAt", a.sharedAt)
                    put("submissions", JSONArray().apply {
                        a.submissions.forEach { sub ->
                            put(JSONObject().apply {
                                put("studentId", sub.studentId)
                                put("submittedAt", sub.submittedAt)
                                put("noteOrLink", sub.noteOrLink)
                                put("attachmentName", sub.attachmentName)
                                put("status", sub.status.name)
                                put("score", sub.score ?: JSONObject.NULL)
                                put("teacherFeedback", sub.teacherFeedback)
                            })
                        }
                    })
                })
            }
        })

        val attObj = JSONObject()
        s.attendanceRecords.forEach { (date, map) ->
            val dayObj = JSONObject()
            map.forEach { (stuId, status) -> dayObj.put(stuId, status.name) }
            attObj.put(date, dayObj)
        }
        root.put("attendanceRecords", attObj)

        root.put("feeInvoices", JSONArray().apply {
            s.feeInvoices.forEach { inv ->
                put(JSONObject().apply {
                    put("id", inv.id)
                    put("studentId", inv.studentId)
                    put("feeHead", inv.feeHead)
                    put("term", inv.term)
                    put("dueDate", inv.dueDate)
                    put("amount", inv.amount)
                    put("paidAmount", inv.paidAmount)
                    put("status", inv.status.name)
                    put("receiptNo", inv.receiptNo ?: JSONObject.NULL)
                    put("paymentMethod", inv.paymentMethod ?: JSONObject.NULL)
                    put("paidDate", inv.paidDate ?: JSONObject.NULL)
                })
            }
        })

        root.put("creditNotes", JSONArray().apply {
            s.creditNotes.forEach { cn ->
                put(JSONObject().apply {
                    put("id", cn.id)
                    put("studentId", cn.studentId)
                    put("title", cn.title)
                    put("reason", cn.reason)
                    put("issuedDate", cn.issuedDate)
                    put("amount", cn.amount)
                    put("status", cn.status)
                })
            }
        })

        root.put("examQuestions", JSONArray().apply {
            s.examQuestions.forEach { q ->
                put(JSONObject().apply {
                    put("id", q.id)
                    put("question", q.question)
                    put("options", JSONArray(q.options))
                    put("correctIndex", q.correctIndex)
                })
            }
        })

        root.put("examEnrollments", JSONArray().apply {
            s.examEnrollments.forEach { en ->
                put(JSONObject().apply {
                    put("id", en.id)
                    put("studentId", en.studentId)
                    put("courseCode", en.courseCode)
                    put("subject", en.subject)
                    put("examDate", en.examDate)
                    put("hall", en.hall)
                    put("enrolled", en.enrolled)
                })
            }
        })

        root.put("admissions", JSONArray().apply {
            s.admissions.forEach { a ->
                put(JSONObject().apply {
                    put("id", a.id)
                    put("applicantName", a.applicantName)
                    put("grade", a.grade)
                    put("guardian", a.guardian)
                    put("entranceScore", a.entranceScore)
                    put("appliedDate", a.appliedDate)
                    put("status", a.status)
                })
            }
        })

        root.put("channels", JSONArray().apply {
            s.channels.forEach { ch ->
                put(JSONObject().apply {
                    put("id", ch.id)
                    put("name", ch.name)
                    put("description", ch.description)
                    put("announcementOnly", ch.announcementOnly)
                })
            }
        })

        root.put("posts", JSONArray().apply {
            s.posts.forEach { p ->
                put(JSONObject().apply {
                    put("id", p.id)
                    put("channelId", p.channelId)
                    put("author", p.author)
                    put("role", p.role)
                    put("avatar", p.avatar)
                    put("timestamp", p.timestamp)
                    put("tag", p.tag)
                    put("title", p.title)
                    put("body", p.body)
                    put("likes", p.likes)
                    put("likedByMe", p.likedByMe)
                    put("isEvent", p.isEvent)
                    put("rsvpCount", p.rsvpCount)
                    put("rsvpedByMe", p.rsvpedByMe)
                    put("comments", JSONArray().apply {
                        p.comments.forEach { c ->
                            put(JSONObject().apply {
                                put("id", c.id)
                                put("author", c.author)
                                put("role", c.role)
                                put("text", c.text)
                                put("time", c.time)
                            })
                        }
                    })
                })
            }
        })

        root.put("directMessages", JSONArray().apply {
            s.directMessages.forEach { dm ->
                put(JSONObject().apply {
                    put("id", dm.id)
                    put("participantName", dm.participantName)
                    put("participantRole", dm.participantRole)
                    put("avatar", dm.avatar)
                    put("online", dm.online)
                    put("unread", dm.unread)
                    put("messages", JSONArray().apply {
                        dm.messages.forEach { m ->
                            put(JSONObject().apply {
                                put("senderIsMe", m.senderIsMe)
                                put("text", m.text)
                                put("time", m.time)
                            })
                        }
                    })
                })
            }
        })

        root.put("calendarEvents", JSONArray().apply {
            s.calendarEvents.forEach { ev ->
                put(JSONObject().apply {
                    put("id", ev.id)
                    put("date", ev.date)
                    put("title", ev.title)
                    put("time", ev.time)
                    put("location", ev.location)
                    put("category", ev.category)
                })
            }
        })

        root.put("driveFiles", JSONArray().apply {
            s.driveFiles.forEach { df ->
                put(JSONObject().apply {
                    put("id", df.id)
                    put("name", df.name)
                    put("folder", df.folder)
                    put("size", df.size)
                    put("updated", df.updated)
                    put("uploader", df.uploader)
                    put("summary", df.summary)
                })
            }
        })

        root.put("venueBookings", JSONArray().apply {
            s.venueBookings.forEach { vb ->
                put(JSONObject().apply {
                    put("id", vb.id)
                    put("venue", vb.venue)
                    put("date", vb.date)
                    put("slot", vb.slot)
                    put("purpose", vb.purpose)
                    put("bookedBy", vb.bookedBy)
                    put("status", vb.status)
                })
            }
        })

        root.put("gatepasses", JSONArray().apply {
            s.gatepasses.forEach { gp ->
                put(JSONObject().apply {
                    put("id", gp.id)
                    put("studentId", gp.studentId)
                    put("type", gp.type)
                    put("reason", gp.reason)
                    put("outTime", gp.outTime)
                    put("returnTime", gp.returnTime)
                    put("status", gp.status)
                    put("approvedBy", gp.approvedBy)
                })
            }
        })

        root.put("hostelRooms", JSONArray().apply {
            s.hostelRooms.forEach { hr ->
                put(JSONObject().apply {
                    put("block", hr.block)
                    put("room", hr.room)
                    put("occupant", hr.occupant)
                    put("warden", hr.warden)
                    put("capacity", hr.capacity)
                    put("status", hr.status)
                })
            }
        })

        root.put("hostelTickets", JSONArray().apply {
            s.hostelTickets.forEach { ht ->
                put(JSONObject().apply {
                    put("id", ht.id)
                    put("room", ht.room)
                    put("issue", ht.issue)
                    put("reportedBy", ht.reportedBy)
                    put("status", ht.status)
                })
            }
        })

        root.put("clubs", JSONArray().apply {
            s.clubs.forEach { cl ->
                put(JSONObject().apply {
                    put("id", cl.id)
                    put("name", cl.name)
                    put("category", cl.category)
                    put("mentor", cl.mentor)
                    put("schedule", cl.schedule)
                    put("members", cl.members)
                    put("joined", cl.joined)
                    put("description", cl.description)
                })
            }
        })

        root.put("notifications", JSONArray().apply {
            s.notifications.forEach { n ->
                put(JSONObject().apply {
                    put("id", n.id)
                    put("type", n.type)
                    put("title", n.title)
                    put("message", n.message)
                    put("time", n.time)
                    put("read", n.read)
                })
            }
        })

        return root.toString()
    }

    private fun decodeState(json: String): CampusUiState {
        val root = JSONObject(json)
        val fallback = CampusSeedData.createDefaultState()

        val collapsed = mutableSetOf<NavCategory>()
        root.optJSONArray("collapsedCategories")?.let { arr ->
            for (i in 0 until arr.length()) {
                runCatching { NavCategory.valueOf(arr.getString(i)) }.getOrNull()?.let { collapsed.add(it) }
            }
        }

        val examAnswers = mutableMapOf<Int, Int>()
        root.optJSONObject("examAnswers")?.let { obj ->
            obj.keys().forEach { k ->
                k.toIntOrNull()?.let { idx -> examAnswers[idx] = obj.getInt(k) }
            }
        }

        val students = root.optJSONArray("students")?.let { arr ->
            List(arr.length()) { i ->
                val o = arr.getJSONObject(i)
                Student(
                    id = o.getString("id"),
                    name = o.getString("name"),
                    gradeLevel = o.getString("gradeLevel"),
                    rollNo = o.getString("rollNo"),
                    parentName = o.getString("parentName"),
                    parentEmail = o.getString("parentEmail"),
                    attendanceRate = o.getInt("attendanceRate"),
                    presentDays = o.getInt("presentDays"),
                    totalDays = o.getInt("totalDays"),
                )
            }
        } ?: fallback.students

        val courses = root.optJSONArray("courses")?.let { arr ->
            List(arr.length()) { i ->
                val o = arr.getJSONObject(i)
                Course(
                    id = o.getString("id"),
                    code = o.getString("code"),
                    title = o.getString("title"),
                    instructor = o.getString("instructor"),
                    room = o.getString("room"),
                    schedule = o.getString("schedule"),
                    enrolled = o.getInt("enrolled"),
                    completion = o.getInt("completion"),
                    gradeLevel = o.getString("gradeLevel"),
                    accentName = o.optString("accentName", "indigo"),
                )
            }
        } ?: fallback.courses

        val grades = root.optJSONArray("grades")?.let { arr ->
            List(arr.length()) { i ->
                val o = arr.getJSONObject(i)
                GradeRecord(
                    id = o.getString("id"),
                    studentId = o.getString("studentId"),
                    courseId = o.getString("courseId"),
                    assignments = o.getInt("assignments"),
                    quizzes = o.getInt("quizzes"),
                    midterm = o.getInt("midterm"),
                    finalExam = o.getInt("finalExam"),
                    remarks = o.getString("remarks"),
                )
            }
        } ?: fallback.grades

        val assignments = root.optJSONArray("assignments")?.let { arr ->
            List(arr.length()) { i ->
                val o = arr.getJSONObject(i)
                val subArr = o.optJSONArray("submissions") ?: JSONArray()
                AssignmentItem(
                    id = o.getString("id"),
                    courseId = o.getString("courseId"),
                    gradeLevel = o.getString("gradeLevel"),
                    title = o.getString("title"),
                    description = o.getString("description"),
                    dueDate = o.getString("dueDate"),
                    maxPoints = o.getInt("maxPoints"),
                    attachmentName = o.optString("attachmentName", ""),
                    sharedBy = o.optString("sharedBy", ""),
                    sharedAt = o.optString("sharedAt", ""),
                    submissions = List(subArr.length()) { j ->
                        val s = subArr.getJSONObject(j)
                        AssignmentSubmission(
                            studentId = s.getString("studentId"),
                            submittedAt = s.getString("submittedAt"),
                            noteOrLink = s.optString("noteOrLink", ""),
                            attachmentName = s.optString("attachmentName", ""),
                            status = runCatching { AssignmentSubmissionStatus.valueOf(s.getString("status")) }
                                .getOrDefault(AssignmentSubmissionStatus.SUBMITTED),
                            score = if (s.isNull("score")) null else s.optInt("score"),
                            teacherFeedback = s.optString("teacherFeedback", ""),
                        )
                    },
                )
            }
        } ?: fallback.assignments

        val attendanceRecords = mutableMapOf<String, Map<String, AttendanceStatus>>()
        root.optJSONObject("attendanceRecords")?.let { attObj ->
            attObj.keys().forEach { date ->
                val dayObj = attObj.getJSONObject(date)
                val dayMap = mutableMapOf<String, AttendanceStatus>()
                dayObj.keys().forEach { stuId ->
                    dayMap[stuId] = runCatching { AttendanceStatus.valueOf(dayObj.getString(stuId)) }
                        .getOrDefault(AttendanceStatus.PRESENT)
                }
                attendanceRecords[date] = dayMap
            }
        }

        val feeInvoices = root.optJSONArray("feeInvoices")?.let { arr ->
            List(arr.length()) { i ->
                val o = arr.getJSONObject(i)
                FeeInvoice(
                    id = o.getString("id"),
                    studentId = o.getString("studentId"),
                    feeHead = o.getString("feeHead"),
                    term = o.getString("term"),
                    dueDate = o.getString("dueDate"),
                    amount = o.getInt("amount"),
                    paidAmount = o.getInt("paidAmount"),
                    status = InvoiceStatus.valueOf(o.getString("status")),
                    receiptNo = if (o.isNull("receiptNo")) null else o.optString("receiptNo"),
                    paymentMethod = if (o.isNull("paymentMethod")) null else o.optString("paymentMethod"),
                    paidDate = if (o.isNull("paidDate")) null else o.optString("paidDate"),
                )
            }
        } ?: fallback.feeInvoices

        val creditNotes = root.optJSONArray("creditNotes")?.let { arr ->
            List(arr.length()) { i ->
                val o = arr.getJSONObject(i)
                CreditNote(
                    id = o.getString("id"),
                    studentId = o.getString("studentId"),
                    title = o.getString("title"),
                    reason = o.getString("reason"),
                    issuedDate = o.getString("issuedDate"),
                    amount = o.getInt("amount"),
                    status = o.getString("status"),
                )
            }
        } ?: fallback.creditNotes

        val examQuestions = root.optJSONArray("examQuestions")?.let { arr ->
            List(arr.length()) { i ->
                val o = arr.getJSONObject(i)
                val optsArr = o.getJSONArray("options")
                ExamQuestion(
                    id = o.getString("id"),
                    question = o.getString("question"),
                    options = List(optsArr.length()) { j -> optsArr.getString(j) },
                    correctIndex = o.getInt("correctIndex"),
                )
            }
        } ?: fallback.examQuestions

        val examEnrollments = root.optJSONArray("examEnrollments")?.let { arr ->
            List(arr.length()) { i ->
                val o = arr.getJSONObject(i)
                ExamEnrollment(
                    id = o.getString("id"),
                    studentId = o.getString("studentId"),
                    courseCode = o.getString("courseCode"),
                    subject = o.getString("subject"),
                    examDate = o.getString("examDate"),
                    hall = o.getString("hall"),
                    enrolled = o.getBoolean("enrolled"),
                )
            }
        } ?: fallback.examEnrollments

        val admissions = root.optJSONArray("admissions")?.let { arr ->
            List(arr.length()) { i ->
                val o = arr.getJSONObject(i)
                AdmissionApplication(
                    id = o.getString("id"),
                    applicantName = o.getString("applicantName"),
                    grade = o.getString("grade"),
                    guardian = o.getString("guardian"),
                    entranceScore = o.getInt("entranceScore"),
                    appliedDate = o.getString("appliedDate"),
                    status = o.getString("status"),
                )
            }
        } ?: fallback.admissions

        val channels = root.optJSONArray("channels")?.let { arr ->
            List(arr.length()) { i ->
                val o = arr.getJSONObject(i)
                CommunityChannel(
                    id = o.getString("id"),
                    name = o.getString("name"),
                    description = o.getString("description"),
                    announcementOnly = o.getBoolean("announcementOnly"),
                )
            }
        } ?: fallback.channels

        val posts = root.optJSONArray("posts")?.let { arr ->
            List(arr.length()) { i ->
                val o = arr.getJSONObject(i)
                val cArr = o.getJSONArray("comments")
                CommunityPost(
                    id = o.getString("id"),
                    channelId = o.getString("channelId"),
                    author = o.getString("author"),
                    role = o.getString("role"),
                    avatar = o.getString("avatar"),
                    timestamp = o.getString("timestamp"),
                    tag = o.getString("tag"),
                    title = o.getString("title"),
                    body = o.getString("body"),
                    likes = o.getInt("likes"),
                    likedByMe = o.getBoolean("likedByMe"),
                    isEvent = o.getBoolean("isEvent"),
                    rsvpCount = o.getInt("rsvpCount"),
                    rsvpedByMe = o.getBoolean("rsvpedByMe"),
                    comments = List(cArr.length()) { j ->
                        val c = cArr.getJSONObject(j)
                        PostComment(
                            id = c.getString("id"),
                            author = c.getString("author"),
                            role = c.getString("role"),
                            text = c.getString("text"),
                            time = c.getString("time"),
                        )
                    },
                )
            }
        } ?: fallback.posts

        val directMessages = root.optJSONArray("directMessages")?.let { arr ->
            List(arr.length()) { i ->
                val o = arr.getJSONObject(i)
                val mArr = o.getJSONArray("messages")
                DirectMessageThread(
                    id = o.getString("id"),
                    participantName = o.getString("participantName"),
                    participantRole = o.getString("participantRole"),
                    avatar = o.getString("avatar"),
                    online = o.getBoolean("online"),
                    unread = o.getInt("unread"),
                    messages = List(mArr.length()) { j ->
                        val m = mArr.getJSONObject(j)
                        DirectMessage(
                            senderIsMe = m.getBoolean("senderIsMe"),
                            text = m.getString("text"),
                            time = m.getString("time"),
                        )
                    },
                )
            }
        } ?: fallback.directMessages

        val calendarEvents = root.optJSONArray("calendarEvents")?.let { arr ->
            List(arr.length()) { i ->
                val o = arr.getJSONObject(i)
                CalendarEvent(
                    id = o.getString("id"),
                    date = o.getString("date"),
                    title = o.getString("title"),
                    time = o.getString("time"),
                    location = o.getString("location"),
                    category = o.getString("category"),
                )
            }
        } ?: fallback.calendarEvents

        val driveFiles = root.optJSONArray("driveFiles")?.let { arr ->
            List(arr.length()) { i ->
                val o = arr.getJSONObject(i)
                DriveFile(
                    id = o.getString("id"),
                    name = o.getString("name"),
                    folder = o.getString("folder"),
                    size = o.getString("size"),
                    updated = o.getString("updated"),
                    uploader = o.getString("uploader"),
                    summary = o.getString("summary"),
                )
            }
        } ?: fallback.driveFiles

        val venueBookings = root.optJSONArray("venueBookings")?.let { arr ->
            List(arr.length()) { i ->
                val o = arr.getJSONObject(i)
                VenueBooking(
                    id = o.getString("id"),
                    venue = o.getString("venue"),
                    date = o.getString("date"),
                    slot = o.getString("slot"),
                    purpose = o.getString("purpose"),
                    bookedBy = o.getString("bookedBy"),
                    status = o.getString("status"),
                )
            }
        } ?: fallback.venueBookings

        val gatepasses = root.optJSONArray("gatepasses")?.let { arr ->
            List(arr.length()) { i ->
                val o = arr.getJSONObject(i)
                Gatepass(
                    id = o.getString("id"),
                    studentId = o.getString("studentId"),
                    type = o.getString("type"),
                    reason = o.getString("reason"),
                    outTime = o.getString("outTime"),
                    returnTime = o.getString("returnTime"),
                    status = o.getString("status"),
                    approvedBy = o.getString("approvedBy"),
                )
            }
        } ?: fallback.gatepasses

        val hostelRooms = root.optJSONArray("hostelRooms")?.let { arr ->
            List(arr.length()) { i ->
                val o = arr.getJSONObject(i)
                HostelRoom(
                    block = o.getString("block"),
                    room = o.getString("room"),
                    occupant = o.getString("occupant"),
                    warden = o.getString("warden"),
                    capacity = o.getString("capacity"),
                    status = o.getString("status"),
                )
            }
        } ?: fallback.hostelRooms

        val hostelTickets = root.optJSONArray("hostelTickets")?.let { arr ->
            List(arr.length()) { i ->
                val o = arr.getJSONObject(i)
                HostelTicket(
                    id = o.getString("id"),
                    room = o.getString("room"),
                    issue = o.getString("issue"),
                    reportedBy = o.getString("reportedBy"),
                    status = o.getString("status"),
                )
            }
        } ?: fallback.hostelTickets

        val clubs = root.optJSONArray("clubs")?.let { arr ->
            List(arr.length()) { i ->
                val o = arr.getJSONObject(i)
                Club(
                    id = o.getString("id"),
                    name = o.getString("name"),
                    category = o.getString("category"),
                    mentor = o.getString("mentor"),
                    schedule = o.getString("schedule"),
                    members = o.getInt("members"),
                    joined = o.getBoolean("joined"),
                    description = o.getString("description"),
                )
            }
        } ?: fallback.clubs

        val notifications = root.optJSONArray("notifications")?.let { arr ->
            List(arr.length()) { i ->
                val o = arr.getJSONObject(i)
                AppNotification(
                    id = o.getString("id"),
                    type = o.getString("type"),
                    title = o.getString("title"),
                    message = o.getString("message"),
                    time = o.getString("time"),
                    read = o.getBoolean("read"),
                )
            }
        } ?: fallback.notifications

        return CampusUiState(
            currentRole = runCatching { UserRole.valueOf(root.optString("currentRole")) }.getOrDefault(UserRole.ADMIN),
            currentTab = runCatching { CampusTab.valueOf(root.optString("currentTab")) }.getOrDefault(CampusTab.DASHBOARD),
            selectedChildId = root.optString("selectedChildId", "stu-1"),
            collapsedCategories = collapsed,
            activeChannelId = root.optString("activeChannelId", "ch-announcements"),
            activeDmId = root.optString("activeDmId", "dm-1"),
            gradebookFilterCourse = root.optString("gradebookFilterCourse", "all"),
            gradebookSearch = root.optString("gradebookSearch", ""),
            assignmentFilterCourse = root.optString("assignmentFilterCourse", "all"),
            attendanceClass = root.optString("attendanceClass", "Grade 10-A"),
            attendanceDate = root.optString("attendanceDate", "2026-11-28"),
            feeFilterStatus = root.optString("feeFilterStatus", "all"),
            feeFilterHead = root.optString("feeFilterHead", "all"),
            examSubTab = root.optInt("examSubTab", 0),
            examIndex = root.optInt("examIndex", 0),
            examAnswers = examAnswers,
            examSubmitted = root.optBoolean("examSubmitted", false),
            examSecondsLeft = root.optInt("examSecondsLeft", 900),
            hostelDay = root.optString("hostelDay", "Monday"),
            receiptCounter = root.optInt("receiptCounter", 1042),
            students = students,
            courses = courses,
            grades = grades,
            assignments = assignments,
            attendanceRecords = if (attendanceRecords.isEmpty()) fallback.attendanceRecords else attendanceRecords,
            feeInvoices = feeInvoices,
            creditNotes = creditNotes,
            examQuestions = examQuestions,
            examEnrollments = examEnrollments,
            admissions = admissions,
            channels = channels,
            posts = posts,
            directMessages = directMessages,
            calendarEvents = calendarEvents,
            driveFiles = driveFiles,
            venueBookings = venueBookings,
            gatepasses = gatepasses,
            hostelRooms = hostelRooms,
            hostelTickets = hostelTickets,
            clubs = clubs,
            notifications = notifications,
        )
    }
}
