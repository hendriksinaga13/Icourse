package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.IcourseDatabase
import com.example.data.local.TimezoneId
import com.example.data.local.UserRole
import com.example.data.repository.IcourseRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class IcourseStage1RobolectricTest {

    private lateinit var database: IcourseDatabase
    private lateinit var repository: IcourseRepository

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = IcourseDatabase.createInMemory(context)
        repository = IcourseRepository(database)
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun `seed populates TK-SMA schema with SD 4-6 active and sample children`() = runTest {
        repository.ensureSeeded()

        val levels = repository.observeEducationLevels().first()
        val activeGrades = repository.observeActiveGrades().first()
        val allGrades = repository.observeAllGrades().first()
        val subjects = repository.observeActiveSubjects().first()
        val children = repository.observeChildren().first()

        assertEquals(4, levels.size) // TK, SD, SMP, SMA
        assertEquals(listOf("SD"), levels.filter { it.isActive }.map { it.id })
        assertEquals(14, allGrades.size)
        assertEquals(listOf("SD_4", "SD_5", "SD_6"), activeGrades.map { it.id })
        assertEquals(3, subjects.size) // Matematika, IPA, Bahasa Indonesia
        assertEquals(2, children.size) // Alya & Raka
    }

    @Test
    fun `parent PDP consent and account update persist properly`() = runTest {
        repository.ensureSeeded()

        val initialConsent = repository.observeParentConsent().first()
        assertFalse(initialConsent?.pdpAccepted ?: true)

        repository.acceptParentConsent(defaultRecordingConsent = true)
        val updatedConsent = repository.observeParentConsent().first()
        assertTrue(updatedConsent?.pdpAccepted == true)
        assertTrue(updatedConsent?.defaultPrivateRecordingConsent == true)

        val updateResult = repository.updateParentAccount(
            fullName = "Ibu Nadia Wijaya",
            email = "nadia.wijaya@contoh.id",
            phone = "081299990000",
            timezone = TimezoneId.WITA
        )
        assertTrue(updateResult.isSuccess)
        val parent = repository.observeDemoParent().first()
        assertEquals("Ibu Nadia Wijaya", parent?.fullName)
        assertEquals(TimezoneId.WITA.name, parent?.timezone)
    }

    @Test
    fun `parent PIN verification and update enforces 4 digits`() = runTest {
        repository.ensureSeeded()

        assertTrue(repository.verifyParentPin("1234"))
        assertFalse(repository.verifyParentPin("0000"))

        val invalidUpdate = repository.updateParentPin("1234", "12a4")
        assertTrue(invalidUpdate.isFailure)

        val validUpdate = repository.updateParentPin("1234", "5678")
        assertTrue(validUpdate.isSuccess)
        assertTrue(repository.verifyParentPin("5678"))
        assertFalse(repository.verifyParentPin("1234"))
    }

    @Test
    fun `child profile CRUD and daily study limit capping work accurately`() = runTest {
        repository.ensureSeeded()

        val created = repository.saveChildProfile(
            existingId = null,
            nickname = "Bima",
            gradeId = "SD_6",
            avatarKey = "sains",
            dailyLimitMinutes = 30,
            allowPrivateRecording = false
        ).getOrThrow()

        assertEquals("Bima", created.nickname)
        assertEquals(3, repository.observeChildren().first().size)

        // Adding 45 minutes should cap at dailyLimitMinutes (30)
        repository.recordChildStudySession(created.id, minutes = 45, stars = 20)
        val afterStudy = repository.observeChildren().first().first { it.id == created.id }
        assertEquals(30, afterStudy.dailyUsedMinutes)
        assertEquals(20, afterStudy.totalStars)

        // Reset daily limit returns usage to 0 while keeping stars
        repository.resetChildDailyLimit(created.id)
        val afterReset = repository.observeChildren().first().first { it.id == created.id }
        assertEquals(0, afterReset.dailyUsedMinutes)
        assertEquals(20, afterReset.totalStars)

        // Soft delete hides child from active list
        repository.deleteChildProfile(created.id)
        assertEquals(2, repository.observeChildren().first().size)
    }

    @Test
    fun `admin teacher verification and safety report submission persist`() = runTest {
        repository.ensureSeeded()

        val pendingBefore = repository.observeAllTeachers().first().first { it.id == "teacher_farhan" }
        assertEquals("PENDING", pendingBefore.verificationStatus)

        repository.verifyTeacherByAdmin("teacher_farhan", approve = true)
        val verifiedAfter = repository.observeAllTeachers().first().first { it.id == "teacher_farhan" }
        assertEquals("VERIFIED", verifiedAfter.verificationStatus)
        assertTrue(verifiedAfter.backgroundCheckVerified)

        val reportResult = repository.submitSafetyReport(
            reporterRole = UserRole.PARENT,
            category = "KEAMANAN_ANAK",
            description = "Mohon pastikan fitur rekaman kelas privat selalu meminta izin."
        )
        assertTrue(reportResult.isSuccess)
        val reports = repository.observeSafetyReports().first()
        assertEquals(2, reports.size)
        assertEquals("BARU", reports.first().status)
    }
}
