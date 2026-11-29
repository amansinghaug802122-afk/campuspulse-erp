package com.example

import com.example.data.CampusSeedData
import com.example.model.GradeRecord
import com.example.model.InvoiceStatus
import com.example.model.UserRole
import com.example.model.formatInr
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun `grade record weighted calculation and letter grade are accurate`() {
        val record = GradeRecord(
            id = "test",
            studentId = "stu-1",
            courseId = "crs-math",
            assignments = 92,
            quizzes = 88,
            midterm = 91,
            finalExam = 94,
            remarks = "Great",
        )
        assertEquals(91.6, record.weightedTotal, 0.01)
        assertEquals("A", record.letterGrade)
        assertEquals(3.8, record.gpa, 0.01)
    }

    @Test
    fun `seed data includes all roles, invoices, and community channels`() {
        val seed = CampusSeedData.createDefaultState()
        assertEquals(UserRole.ADMIN, seed.currentRole)
        assertEquals(7, seed.students.size)
        assertEquals(6, seed.courses.size)
        assertEquals(9, seed.feeInvoices.size)
        assertTrue(seed.feeInvoices.any { it.status == InvoiceStatus.PENDING })
        assertTrue(seed.feeInvoices.any { it.status == InvoiceStatus.OVERDUE })
        assertEquals(4, seed.channels.size)
        assertEquals(4, seed.assignments.size)
        assertTrue(seed.assignments.any { it.submissions.isNotEmpty() })
    }

    @Test
    fun `indian rupee formatting formats amounts cleanly`() {
        assertEquals("₹42,000", formatInr(42000))
        assertEquals("₹8,500", formatInr(8500))
    }
}
