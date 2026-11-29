package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.CampusRepository
import com.example.data.local.CampusDatabase
import com.example.model.GradeRecord
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read app_name string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("CampusPulse", appName)
    }

    @Test
    fun `repository seeds and persists demo data`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, CampusDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val repo = CampusRepository(db.snapshotDao())

        repo.ensureSeeded()
        val seeded = repo.observeState().first()

        assertTrue(seeded.students.isNotEmpty())
        assertTrue(seeded.feeInvoices.isNotEmpty())
        assertEquals("Aarav Sharma", seeded.students.first().name)
        db.close()
    }

    @Test
    fun `grade record weighted calculation is accurate`() {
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
}
