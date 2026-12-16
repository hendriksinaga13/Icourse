package com.example.data.remote

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@Keep
@IgnoreExtraProperties
data class UserProfileDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val role: String = "PARENT",
    val fullName: String = "",
    val email: String = "",
    val phone: String = "",
    val timezone: String = "WIB",
    val parentPin: String = "",
    val pdpAccepted: Boolean = false,
    @ServerTimestamp val pdpAcceptedAt: Timestamp? = null,
    val termsVersion: String = "ToS-v2.0-2026",
    val privacyVersion: String = "UU-PDP-v2.0-2026",
    val defaultPrivateRecordingConsent: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ChildProfileDoc(
    @DocumentId val id: String = "",
    val parentId: String = "",
    val nickname: String = "",
    val gradeId: String = "SD_4",
    val avatarKey: String = "roket",
    val dailyLimitMinutes: Int = 60,
    val dailyUsedMinutes: Int = 0,
    val lastStudyDateIso: String = todayDateIso(),
    val allowPrivateRecording: Boolean = false,
    val totalStars: Int = 0,
    val badgesCount: Int = 0,
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class EducationLevelDoc(
    @DocumentId val id: String = "",
    val code: String = "SD",
    val name: String = "",
    val orderIndex: Int = 1,
    val active: Boolean = true
)

@Keep
@IgnoreExtraProperties
data class GradeDoc(
    @DocumentId val id: String = "",
    val levelId: String = "SD",
    val name: String = "",
    val gradeNumber: Int = 4,
    val active: Boolean = true
)

@Keep
@IgnoreExtraProperties
data class SubjectDoc(
    @DocumentId val id: String = "",
    val levelId: String = "SD",
    val name: String = "",
    val iconKey: String = "math",
    val colorHex: String = "#1E78FF",
    val active: Boolean = true
)

@Keep
@IgnoreExtraProperties
data class ChapterDoc(
    @DocumentId val id: String = "",
    val gradeId: String = "SD_4",
    val subjectId: String = "SD_MTK",
    val orderIndex: Int = 1,
    val title: String = "",
    val description: String = "",
    val videoUrl: String = "",
    val videoDurationSec: Int = 300,
    val summaryContent: String = "",
    val freePreview: Boolean = false,
    val published: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class QuizQuestionDoc(
    @DocumentId val id: String = "",
    val chapterId: String = "",
    val orderIndex: Int = 1,
    val questionText: String = "",
    val options: List<String> = emptyList(),
    val correctIndex: Int = 0,
    val explanationText: String = "",
    val published: Boolean = true
)

@Keep
@IgnoreExtraProperties
data class ChapterProgressDoc(
    @DocumentId val id: String = "",
    val childId: String = "",
    val chapterId: String = "",
    val videoWatchedSec: Int = 0,
    val videoCompleted: Boolean = false,
    val summaryRead: Boolean = false,
    val quizCompleted: Boolean = false,
    val bestQuizScore: Int = 0,
    val starsEarned: Int = 0,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class QuizAttemptDoc(
    @DocumentId val id: String = "",
    val childId: String = "",
    val chapterId: String = "",
    val scorePercent: Int = 0,
    val correctCount: Int = 0,
    val totalQuestions: Int = 1,
    val starsEarned: Int = 0,
    @ServerTimestamp val completedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SubscriptionDoc(
    @DocumentId val id: String = "",
    val parentId: String = "",
    val childId: String = "",
    val planId: String = "BULANAN",
    val planName: String = "",
    val status: String = "ACTIVE",
    val priceIdr: Int = 99000,
    val paymentChannel: String = "PLAY_BILLING",
    val startEpochMs: Long = 0L,
    val endEpochMs: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TeacherProfileDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val email: String = "",
    val displayName: String = "",
    val verificationStatus: String = "PENDING",
    val idCardVerified: Boolean = false,
    val backgroundCheckVerified: Boolean = false,
    val educationSummary: String = "",
    val bio: String = "",
    val specialtySubjects: String = "",
    val hourlyRateIdr: Int = 0,
    val ratingAvg: Double = 0.0,
    val ratingCount: Int = 0,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ClassSessionDoc(
    @DocumentId val id: String = "",
    val classTypeId: String = "PRIVAT",
    val gradeId: String = "SD_4",
    val subjectId: String = "SD_MTK",
    val teacherId: String = "",
    val teacherName: String = "",
    val title: String = "",
    val startEpochMs: Long = 0L,
    val endEpochMs: Long = 0L,
    val maxQuota: Int = 1,
    val bookedCount: Int = 0,
    val priceIdr: Int = 0,
    val meetingProvider: String = "GOOGLE_MEET",
    val meetingUrl: String = "",
    val status: String = "OPEN",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class BookingDoc(
    @DocumentId val id: String = "",
    val sessionId: String = "",
    val sessionTitle: String = "",
    val parentId: String = "",
    val childId: String = "",
    val childNickname: String = "",
    val teacherId: String = "",
    val teacherName: String = "",
    val startEpochMs: Long = 0L,
    val priceIdr: Int = 0,
    val meetingProvider: String = "GOOGLE_MEET",
    val meetingUrl: String = "",
    val status: String = "HELD",
    val holdExpiresAtMs: Long? = null,
    val recordingConsent: Boolean = false,
    val reminderH1Scheduled: Boolean = true,
    val reminder1hScheduled: Boolean = true,
    val attendanceStatus: String = "PENDING",
    val teacherNoteForParent: String? = null,
    val parentRating: Int? = null,
    val parentReview: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class VoucherDoc(
    @DocumentId val id: String = "",
    val code: String = "",
    val discountType: String = "PERCENT",
    val discountValue: Int = 10,
    val minTransactionIdr: Int = 0,
    val quota: Int = 100,
    val usedCount: Int = 0,
    val active: Boolean = true
)

@Keep
@IgnoreExtraProperties
data class InvoiceDoc(
    @DocumentId val id: String = "",
    val invoiceNumber: String = "",
    val parentId: String = "",
    val referenceType: String = "SUBSCRIPTION",
    val referenceId: String = "",
    val itemTitle: String = "",
    val paymentGateway: String = "PLAY_BILLING",
    val subtotalIdr: Int = 0,
    val voucherCode: String? = null,
    val discountIdr: Int = 0,
    val totalIdr: Int = 0,
    val status: String = "PAID",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class RefundRequestDoc(
    @DocumentId val id: String = "",
    val invoiceId: String = "",
    val parentId: String = "",
    val reasonType: String = "BATAL_H24",
    val reasonDetail: String = "",
    val refundAmountIdr: Int = 0,
    val status: String = "MENUNGGU",
    val adminNote: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FaqItemDoc(
    @DocumentId val id: String = "",
    val category: String = "",
    val question: String = "",
    val answer: String = "",
    val orderIndex: Int = 1,
    val active: Boolean = true
)

@Keep
@IgnoreExtraProperties
data class SafetyReportDoc(
    @DocumentId val id: String = "",
    val reporterUserId: String = "",
    val reporterEmail: String = "",
    val category: String = "TEKNIS",
    val description: String = "",
    val status: String = "BARU",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

// Derived gamification & plan models
data class BadgeMilestone(
    val id: String,
    val title: String,
    val description: String,
    val iconKey: String,
    val unlocked: Boolean
)

data class SubscriptionPlanOption(
    val planId: String,
    val planName: String,
    val durationDays: Int,
    val priceIdr: Int,
    val badgeLabel: String,
    val description: String
)

object IcourseDomainRules {
    const val HOLD_DURATION_MS = 15L * 60L * 1000L
    const val RESCHEDULE_WINDOW_MS = 24L * 60L * 60L * 1000L

    val subscriptionPlans = listOf(
        SubscriptionPlanOption(
            planId = "BULANAN",
            planName = "Paket Belajar Mandiri Bulanan",
            durationDays = 30,
            priceIdr = 99_000,
            badgeLabel = "Fleksibel",
            description = "Akses semua bab video tutorial, rangkuman, dan kuis selama 30 hari per anak."
        ),
        SubscriptionPlanOption(
            planId = "SEMESTER",
            planName = "Paket Belajar Mandiri Semester",
            durationDays = 180,
            priceIdr = 499_000,
            badgeLabel = "Hemat 16%",
            description = "Akses penuh 6 bulan untuk 1 anak: Matematika, IPA, dan Bahasa Indonesia."
        )
    )

    val classTypeLabels = mapOf(
        "PRIVAT" to "Privat (1 Siswa)",
        "KELOMPOK_KECIL" to "Kelompok Kecil (Maks. 5)",
        "REGULER" to "Reguler (Maks. 15)"
    )

    fun calculateVoucherDiscount(subtotalIdr: Int, voucher: VoucherDoc?): Int {
        if (voucher == null || !voucher.active) return 0
        if (voucher.usedCount >= voucher.quota) return 0
        if (subtotalIdr < voucher.minTransactionIdr) return 0
        val raw = when (voucher.discountType.uppercase()) {
            "PERCENT" -> (subtotalIdr * voucher.discountValue) / 100
            "FIXED" -> voucher.discountValue
            else -> 0
        }
        return raw.coerceIn(0, subtotalIdr)
    }

    fun canRescheduleOrCancel(booking: BookingDoc, nowMs: Long = System.currentTimeMillis()): Boolean {
        if (booking.status !in listOf("CONFIRMED", "RESCHEDULED")) return false
        if (booking.attendanceStatus == "GURU_BERHALANGAN") return true
        return (booking.startEpochMs - nowMs) >= RESCHEDULE_WINDOW_MS
    }

    fun evaluateBadges(progressList: List<ChapterProgressDoc>, totalStars: Int): List<BadgeMilestone> {
        val videosDone = progressList.count { it.videoCompleted }
        val summariesDone = progressList.count { it.summaryRead }
        val quizzesDone = progressList.count { it.quizCompleted }
        val perfectQuiz = progressList.any { it.bestQuizScore == 100 }
        return listOf(
            BadgeMilestone(
                id = "badge_first_video",
                title = "Penjelajah Video",
                description = "Menyelesaikan 1 video tutorial pertama",
                iconKey = "video",
                unlocked = videosDone >= 1
            ),
            BadgeMilestone(
                id = "badge_summary_reader",
                title = "Pembaca Hebat",
                description = "Membaca 2 rangkuman bab",
                iconKey = "summary",
                unlocked = summariesDone >= 2
            ),
            BadgeMilestone(
                id = "badge_quiz_starter",
                title = "Penakluk Kuis",
                description = "Menyelesaikan kuis latihan pertama",
                iconKey = "quiz",
                unlocked = quizzesDone >= 1
            ),
            BadgeMilestone(
                id = "badge_perfect_score",
                title = "Nilai Sempurna 100",
                description = "Meraih skor 100 pada kuis bab",
                iconKey = "trophy",
                unlocked = perfectQuiz
            ),
            BadgeMilestone(
                id = "badge_star_collector",
                title = "Kolektor 100 Bintang",
                description = "Mengumpulkan minimal 100 bintang belajar",
                iconKey = "star",
                unlocked = totalStars >= 100
            )
        )
    }
}

fun todayDateIso(): String {
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    sdf.timeZone = TimeZone.getTimeZone("GMT+07:00")
    return sdf.format(Date())
}
