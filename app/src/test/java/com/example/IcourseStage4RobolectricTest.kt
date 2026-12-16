package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.IcourseDatabase
import com.example.data.local.SampleDataSeeder
import com.example.data.repository.IcourseRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.concurrent.TimeUnit

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class IcourseStage4RobolectricTest {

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
    fun `pending teacher cannot create live session while verified teacher can create availability and sessions`() = runTest {
        repository.ensureSeeded()

        val futureMs = System.currentTimeMillis() + TimeUnit.DAYS.toMillis(3)
        // Pending teacher_farhan must be blocked
        val blocked = repository.createLiveClassSession(
            teacherId = "teacher_farhan",
            classTypeId = "PRIVAT",
            gradeId = "SD_5",
            subjectId = "SUBJ_SD_MTK",
            title = "Privat Matematika Oleh Guru Pending",
            startEpochMs = futureMs,
            meetingProvider = "ZOOM",
            meetingUrl = "https://zoom.us/j/pending"
        )
        assertTrue(blocked.isFailure)

        // Verified teacher_dimas can add availability slot & open new session
        val slot = repository.saveTeacherAvailabilitySlot(
            existingId = null,
            teacherId = SampleDataSeeder.DEMO_TEACHER_DIMAS_ID,
            dayOfWeek = 1,
            startTimeHHmm = "19:00",
            endTimeHHmm = "20:00",
            isActive = true
        ).getOrThrow()
        assertEquals(1, slot.dayOfWeek)

        val session = repository.createLiveClassSession(
            teacherId = SampleDataSeeder.DEMO_TEACHER_DIMAS_ID,
            classTypeId = "KELOMPOK_KECIL",
            gradeId = "SD_5",
            subjectId = "SUBJ_SD_MTK",
            title = "Kelompok Kecil Pecahan Lanjutan",
            startEpochMs = futureMs,
            meetingProvider = "GOOGLE_MEET",
            meetingUrl = "https://meet.google.com/dimas-pecahan"
        ).getOrThrow()
        assertEquals("OPEN", session.status)
        assertEquals(5, session.maxQuota)
        assertTrue(repository.observeAllSessions().first().any { it.id == session.id })
    }

    @Test
    fun `teacher unavailable status unlocks full refund for parent even within 24 hours`() = runTest {
        repository.ensureSeeded()

        val now = System.currentTimeMillis()
        // Book sess_8_soon (+6h, <24h) owned by teacher_budi
        val held = repository.holdClassSlot("child_raka", "sess_8_soon", false, now).getOrThrow()
        repository.confirmBookingPayment(held.id, "MIDTRANS", "QRIS", null, false, now).getOrThrow()

        // Normal cancellation < 24h is blocked
        assertTrue(repository.cancelBookingWithRefund(held.id, "Alasan biasa", now).isFailure)

        // teacher_budi marks session as TEACHER_UNAVAILABLE
        val updatedSession = repository.markSessionTeacherUnavailable("sess_8_soon", "teacher_budi").getOrThrow()
        assertEquals("TEACHER_UNAVAILABLE", updatedSession.status)

        // Now parent is entitled to full refund despite < 24h
        val cancelled = repository.cancelBookingWithRefund(held.id, "Guru berhalangan", now).getOrThrow()
        assertEquals("CANCELLED", cancelled.status)
        assertEquals("FULL_REFUND", cancelled.refundStatus)
    }

    @Test
    fun `teacher attendance, session completion, and parent-only progress note persist properly`() = runTest {
        repository.ensureSeeded()

        val now = System.currentTimeMillis()
        val held = repository.holdClassSlot("child_alya", "sess_5", false, now).getOrThrow()
        repository.confirmBookingPayment(held.id, "XENDIT", "VA_BCA", null, false, now).getOrThrow()

        // Record attendance & save progress note for Alya's parent
        val att = repository.recordSessionAttendance("sess_5", held.id, "HADIR").getOrThrow()
        assertEquals("HADIR", att.status)

        val note = repository.saveTeacherStudentNote(
            sessionId = "sess_5",
            teacherId = SampleDataSeeder.DEMO_TEACHER_DIMAS_ID,
            childId = "child_alya",
            summaryNote = "Alya memahami pecahan senilai dengan cepat saat sesi berlangsung.",
            nextStepNote = "Kerjakan Kuis Berpembahasan Bab 1."
        ).getOrThrow()
        assertEquals(SampleDataSeeder.DEMO_PARENT_ID, note.parentId)

        // Complete session -> booking becomes COMPLETED
        repository.completeClassSessionByTeacher("sess_5", SampleDataSeeder.DEMO_TEACHER_DIMAS_ID).getOrThrow()
        val updatedBooking = repository.observeAllBookings().first().first { it.id == held.id }
        assertEquals("COMPLETED", updatedBooking.status)
        assertTrue(repository.observeAllTeacherStudentNotes().first().any { it.id == note.id })
    }

    @Test
    fun `teacher honor calculation, payout request, and admin approval update balances accurately`() = runTest {
        repository.ensureSeeded()

        // Kak Dimas starts with 1 completed session (sess_11_dimas_completed, rate 95000)
        val before = repository.calculateTeacherHonorSummary(SampleDataSeeder.DEMO_TEACHER_DIMAS_ID)
        assertEquals(1, before.completedSessionsCount)
        assertEquals(95000, before.totalEarnedIdr)
        assertEquals(95000, before.availableToWithdrawIdr)

        val payout = repository.requestTeacherPayout(
            teacherId = SampleDataSeeder.DEMO_TEACHER_DIMAS_ID,
            bankChannel = "BCA 8899001122"
        ).getOrThrow()
        assertEquals("PENDING", payout.status)
        assertEquals(95000, payout.amountIdr)

        val duringPending = repository.calculateTeacherHonorSummary(SampleDataSeeder.DEMO_TEACHER_DIMAS_ID)
        assertEquals(0, duringPending.availableToWithdrawIdr)
        assertEquals(95000, duringPending.pendingPayoutIdr)

        // Admin approves payout -> PAID
        val approved = repository.processTeacherPayoutByAdmin(payout.id, approve = true).getOrThrow()
        assertEquals("PAID", approved.status)

        val afterPaid = repository.calculateTeacherHonorSummary(SampleDataSeeder.DEMO_TEACHER_DIMAS_ID)
        assertEquals(95000, afterPaid.paidOutIdr)
        assertEquals(0, afterPaid.pendingPayoutIdr)
    }

    @Test
    fun `admin CMS creates chapter and quiz question, activates grade, and creates valid promo voucher`() = runTest {
        repository.ensureSeeded()

        // Activate SD_3 grade
        repository.toggleGradeStatus("SD_3", isActive = true)
        assertTrue(repository.observeActiveGrades().first().any { it.id == "SD_3" })

        // Create new chapter & add quiz question
        val chapter = repository.createCurriculumChapter(
            gradeId = "SD_5",
            subjectId = "SUBJ_SD_MTK",
            orderIndex = 3,
            title = "Kecepatan, Jarak & Waktu",
            description = "Menghitung kecepatan rata-rata kendaraan.",
            videoStreamId = "bunny_sd5_mtk_03",
            videoDurationSec = 420,
            summaryContent = "Rumus dasar: Kecepatan = Jarak dibagi Waktu (v = s / t).",
            isFreePreview = false,
            isPublished = true
        ).getOrThrow()
        assertTrue(repository.observeAllChapters().first().any { it.id == chapter.id })

        val question = repository.addQuizQuestionToChapter(
            chapterId = chapter.id,
            questionText = "Jarak 120 km ditempuh dalam 2 jam. Kecepatannya adalah ...",
            optionA = "40 km/jam",
            optionB = "60 km/jam",
            optionC = "80 km/jam",
            optionD = "100 km/jam",
            correctIndex = 1,
            explanationText = "v = s / t = 120 / 2 = 60 km/jam."
        ).getOrThrow()
        assertEquals(1, question.orderIndex)

        // Create new voucher HEMAT50 and validate it
        val voucher = repository.createOrUpdateVoucher(
            code = "HEMAT50",
            discountType = "FIXED",
            discountValue = 50000,
            minTransactionIdr = 100000,
            quota = 25,
            validDays = 30
        ).getOrThrow()
        val validation = repository.validateVoucher(voucher.code, 120000).getOrThrow()
        assertEquals(50000, validation.discountIdr)
        assertEquals(70000, validation.finalPriceIdr)
    }
}
