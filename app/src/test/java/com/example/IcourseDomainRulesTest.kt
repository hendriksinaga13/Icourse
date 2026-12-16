package com.example

import com.example.data.legal.LegalDocumentsContent
import com.example.data.legal.SupportContactHelper
import com.example.data.remote.BookingDoc
import com.example.data.remote.ChapterProgressDoc
import com.example.data.remote.IcourseDomainRules
import com.example.data.remote.VideoUrlHelper
import com.example.data.remote.VoucherDoc
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class IcourseDomainRulesTest {

    @Test
    fun calculateVoucherDiscount_appliesPercentAndFixedCorrectly() {
        val percentVoucher = VoucherDoc(
            id = "v1",
            code = "HEMAT20",
            discountType = "PERCENT",
            discountValue = 20,
            minTransactionIdr = 50_000,
            quota = 50,
            usedCount = 5,
            active = true
        )
        assertEquals(19_800, IcourseDomainRules.calculateVoucherDiscount(99_000, percentVoucher))
        assertEquals(0, IcourseDomainRules.calculateVoucherDiscount(40_000, percentVoucher))

        val fixedVoucher = VoucherDoc(
            id = "v2",
            code = "POTONG50K",
            discountType = "FIXED",
            discountValue = 50_000,
            minTransactionIdr = 0,
            quota = 10,
            usedCount = 10,
            active = true
        )
        // Quota exhausted -> 0 discount
        assertEquals(0, IcourseDomainRules.calculateVoucherDiscount(100_000, fixedVoucher))
    }

    @Test
    fun canRescheduleOrCancel_enforces24HourWindowAndTeacherUnavailableException() {
        val now = 1_700_000_000_000L
        val farBooking = BookingDoc(
            status = "CONFIRMED",
            startEpochMs = now + 26L * 60L * 60L * 1000L,
            attendanceStatus = "PENDING"
        )
        val nearBooking = BookingDoc(
            status = "CONFIRMED",
            startEpochMs = now + 6L * 60L * 60L * 1000L,
            attendanceStatus = "PENDING"
        )
        val teacherUnavailableBooking = nearBooking.copy(attendanceStatus = "GURU_BERHALANGAN")

        assertTrue(IcourseDomainRules.canRescheduleOrCancel(farBooking, now))
        assertFalse(IcourseDomainRules.canRescheduleOrCancel(nearBooking, now))
        assertTrue(IcourseDomainRules.canRescheduleOrCancel(teacherUnavailableBooking, now))
    }

    @Test
    fun evaluateBadges_unlocksExpectedMilestones() {
        val progress = listOf(
            ChapterProgressDoc(
                childId = "c1",
                chapterId = "ch1",
                videoCompleted = true,
                summaryRead = true,
                quizCompleted = true,
                bestQuizScore = 100
            ),
            ChapterProgressDoc(
                childId = "c1",
                chapterId = "ch2",
                summaryRead = true
            )
        )
        val badges = IcourseDomainRules.evaluateBadges(progress, totalStars = 120)
        assertEquals(5, badges.count { it.unlocked })
    }

    @Test
    fun supportWhatsAppUri_containsIkaCourseBrandAndEncodedMessage() {
        val uri = SupportContactHelper.buildWhatsAppSupportUri(
            topic = LegalDocumentsContent.supportTopics.first(),
            userName = "Orang Tua iCourse",
            roleLabel = "Orang Tua",
            timezone = "WIB"
        )
        assertTrue(uri.startsWith("https://wa.me/${LegalDocumentsContent.CS_WHATSAPP_NUMBER}?text="))
        assertTrue(uri.contains("iCourse"))
    }

    @Test
    fun extractYouTubeVideoId_parsesAllYouTubeFormatsAndIgnoresBunnyMp4() {
        assertEquals(
            "dQw4w9WgXcQ",
            VideoUrlHelper.extractYouTubeVideoId("https://www.youtube.com/watch?v=dQw4w9WgXcQ&t=12s")
        )
        assertEquals(
            "dQw4w9WgXcQ",
            VideoUrlHelper.extractYouTubeVideoId("https://youtu.be/dQw4w9WgXcQ?si=abc123")
        )
        assertEquals(
            "dQw4w9WgXcQ",
            VideoUrlHelper.extractYouTubeVideoId("https://www.youtube.com/shorts/dQw4w9WgXcQ")
        )
        assertEquals(
            "dQw4w9WgXcQ",
            VideoUrlHelper.extractYouTubeVideoId("https://www.youtube.com/embed/dQw4w9WgXcQ")
        )
        assertEquals(
            "dQw4w9WgXcQ",
            VideoUrlHelper.extractYouTubeVideoId("https://www.youtube.com/live/dQw4w9WgXcQ?feature=share")
        )
        assertNull(
            VideoUrlHelper.extractYouTubeVideoId("https://vz-demo.b-cdn.net/abc/playlist.m3u8")
        )
        assertNull(
            VideoUrlHelper.extractYouTubeVideoId("https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4")
        )
    }
}
