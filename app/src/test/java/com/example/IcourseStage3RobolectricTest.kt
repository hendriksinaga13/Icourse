package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.IcourseDatabase
import com.example.data.repository.IcourseRepository
import com.example.ui.components.formatEpochInTimezone
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.concurrent.TimeUnit

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class IcourseStage3RobolectricTest {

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
    fun `timezone formatter converts WIB, WITA, and WIT with exact 1-hour offsets`() {
        // 2026-12-20T03:00:00Z -> WIB 10:00, WITA 11:00, WIT 12:00
        val utcEpoch = 1797735600000L
        val wib = formatEpochInTimezone(utcEpoch, "WIB")
        val wita = formatEpochInTimezone(utcEpoch, "WITA")
        val wit = formatEpochInTimezone(utcEpoch, "WIT")

        assertTrue("Expected 10:00 WIB, got $wib", wib.contains("10:00 WIB"))
        assertTrue("Expected 11:00 WITA, got $wita", wita.contains("11:00 WITA"))
        assertTrue("Expected 12:00 WIT, got $wit", wit.contains("12:00 WIT"))
        assertNotEquals(wib, wita)
        assertNotEquals(wita, wit)
    }

    @Test
    fun `unverified pending teacher session cannot be booked until admin verifies teacher`() = runTest {
        repository.ensureSeeded()

        val blocked = repository.holdClassSlot(
            childId = "child_raka",
            sessionId = "sess_9_pending_teacher",
            recordingConsent = true
        )
        assertTrue(blocked.isFailure)

        // Admin approves teacher_farhan
        repository.verifyTeacherByAdmin("teacher_farhan", approve = true)

        val allowed = repository.holdClassSlot(
            childId = "child_raka",
            sessionId = "sess_9_pending_teacher",
            recordingConsent = true
        )
        assertTrue(allowed.isSuccess)
    }

    @Test
    fun `15-minute slot hold reserves seat, prevents double booking, and auto-releases when expired`() = runTest {
        repository.ensureSeeded()

        val now = System.currentTimeMillis()
        val beforeSession = repository.observeAllSessions().first().first { it.id == "sess_4" }
        assertEquals(0, beforeSession.bookedCount)
        assertEquals("OPEN", beforeSession.status)

        // Hold private slot (maxQuota = 1 -> becomes FULL)
        val heldBooking = repository.holdClassSlot(
            childId = "child_raka",
            sessionId = "sess_4",
            recordingConsent = true,
            nowMs = now
        ).getOrThrow()
        assertEquals("HELD", heldBooking.status)
        assertEquals(now + IcourseRepository.SLOT_HOLD_DURATION_MS, heldBooking.holdExpiresAtMs)

        val duringHold = repository.observeAllSessions().first().first { it.id == "sess_4" }
        assertEquals(1, duringHold.bookedCount)
        assertEquals("FULL", duringHold.status)

        // Second child cannot book while slot is held/FULL
        val duplicateAttempt = repository.holdClassSlot(
            childId = "child_alya",
            sessionId = "sess_4",
            recordingConsent = true,
            nowMs = now + 60_000L
        )
        assertTrue(duplicateAttempt.isFailure)

        // Fast-forward 16 minutes -> hold expires and seat releases back to OPEN
        val expiredCount = repository.expireHeldBookings(now + TimeUnit.MINUTES.toMillis(16))
        assertEquals(1, expiredCount)

        val afterExpire = repository.observeAllSessions().first().first { it.id == "sess_4" }
        assertEquals(0, afterExpire.bookedCount)
        assertEquals("OPEN", afterExpire.status)

        val expiredBooking = repository.observeParentBookings().first().first { it.id == heldBooking.id }
        assertEquals("EXPIRED", expiredBooking.status)
    }

    @Test
    fun `Midtrans and Xendit checkout applies voucher, confirms booking, and activates reminders`() = runTest {
        repository.ensureSeeded()

        val now = System.currentTimeMillis()
        val held = repository.holdClassSlot(
            childId = "child_alya",
            sessionId = "sess_5", // Kelompok Kecil Rp 65.000
            recordingConsent = false,
            nowMs = now
        ).getOrThrow()

        val tx = repository.confirmBookingPayment(
            bookingId = held.id,
            gateway = "XENDIT",
            paymentMethod = "QRIS",
            voucherCode = "BELAJAR20", // 20% off 65.000 = 13.000 -> 52.000
            recordingConsent = false,
            nowMs = now + 120_000L
        ).getOrThrow()

        assertEquals("PAID", tx.status)
        assertEquals("XENDIT", tx.gateway)
        assertEquals("QRIS", tx.paymentMethod)
        assertEquals(13000, tx.discountAmountIdr)
        assertEquals(52000, tx.finalAmountIdr)

        val confirmed = repository.observeParentBookings().first().first { it.id == held.id }
        assertEquals("CONFIRMED", confirmed.status)
        assertTrue(confirmed.reminderH1Scheduled)
        assertTrue(confirmed.reminder1hScheduled)
    }

    @Test
    fun `24-hour policy allows reschedule and full refund when at least 24h away and blocks when under 24h`() = runTest {
        repository.ensureSeeded()

        val now = System.currentTimeMillis()
        // 1. Book session > 24h away (sess_5, KELOMPOK_KECIL) and reschedule to sess_6 (KELOMPOK_KECIL)
        val heldFar = repository.holdClassSlot("child_alya", "sess_5", false, now).getOrThrow()
        repository.confirmBookingPayment(heldFar.id, "MIDTRANS", "VA_BCA", null, false, now).getOrThrow()

        val rescheduled = repository.rescheduleBooking(heldFar.id, "sess_6", now).getOrThrow()
        assertEquals("RESCHEDULED", rescheduled.status)
        assertEquals("sess_6", rescheduled.sessionId)
        assertEquals(1, rescheduled.rescheduleCount)

        // Cancel with full refund (>= 24h)
        val cancelled = repository.cancelBookingWithRefund(heldFar.id, "Ubah rencana keluarga", now).getOrThrow()
        assertEquals("CANCELLED", cancelled.status)
        assertEquals("FULL_REFUND", cancelled.refundStatus)
        val refundedTx = repository.observeParentPaymentTransactions().first().first { it.bookingId == heldFar.id }
        assertEquals("REFUNDED", refundedTx.status)

        // 2. Book session < 24h away (sess_8_soon, +6h) -> reschedule & cancel must be rejected
        val heldSoon = repository.holdClassSlot("child_raka", "sess_8_soon", false, now).getOrThrow()
        repository.confirmBookingPayment(heldSoon.id, "MIDTRANS", "GOPAY", null, false, now).getOrThrow()

        val blockedReschedule = repository.rescheduleBooking(heldSoon.id, "sess_7", now)
        assertTrue(blockedReschedule.isFailure)

        val blockedCancel = repository.cancelBookingWithRefund(heldSoon.id, "Ingin batal mendadak", now)
        assertTrue(blockedCancel.isFailure)
    }

    @Test
    fun `parent teacher review persists on completed booking and updates teacher rating`() = runTest {
        repository.ensureSeeded()

        val teacherBefore = repository.observeAllTeachers().first().first { it.id == "teacher_sari" }
        val countBefore = teacherBefore.ratingCount

        val review = repository.submitTeacherReview(
            bookingId = "book_demo_completed_1",
            rating = 5,
            comment = "Kak Sari sangat interaktif saat eksperimen IPA!"
        ).getOrThrow()
        assertEquals(5, review.rating)
        assertEquals("teacher_sari", review.teacherId)

        // Duplicate review on same booking is rejected
        val duplicate = repository.submitTeacherReview(
            bookingId = "book_demo_completed_1",
            rating = 4,
            comment = "Ulasan kedua seharusnya ditolak."
        )
        assertTrue(duplicate.isFailure)
        assertFalse(duplicate.isSuccess)

        val teacherAfter = repository.observeAllTeachers().first().first { it.id == "teacher_sari" }
        assertEquals(countBefore + 1, teacherAfter.ratingCount)
    }
}
