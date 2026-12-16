package com.example.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

enum class UserRole {
    PARENT,
    STUDENT,
    TEACHER,
    ADMIN
}

enum class TimezoneId(val label: String, val utcOffsetHours: Int) {
    WIB("WIB (UTC+7)", 7),
    WITA("WITA (UTC+8)", 8),
    WIT("WIT (UTC+9)", 9)
}

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: String,
    val role: String, // PARENT, TEACHER, ADMIN
    val fullName: String,
    val email: String,
    val phone: String,
    val parentPin: String = "1234",
    val timezone: String = TimezoneId.WIB.name,
    val createdAt: Long
)

@Entity(
    tableName = "parent_consents",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["parentId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["parentId"], unique = true)]
)
data class ParentConsentEntity(
    @PrimaryKey val parentId: String,
    val pdpAccepted: Boolean,
    val pdpAcceptedAt: Long?,
    val termsVersion: String,
    val privacyVersion: String,
    val defaultPrivateRecordingConsent: Boolean
)

@Entity(tableName = "education_levels")
data class EducationLevelEntity(
    @PrimaryKey val id: String, // TK, SD, SMP, SMA
    val name: String,
    val orderIndex: Int,
    val isActive: Boolean
)

@Entity(
    tableName = "grades",
    foreignKeys = [
        ForeignKey(
            entity = EducationLevelEntity::class,
            parentColumns = ["id"],
            childColumns = ["levelId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["levelId"])]
)
data class GradeEntity(
    @PrimaryKey val id: String, // e.g. SD_4, SD_5, SD_6
    val levelId: String,
    val name: String, // e.g. "SD Kelas 4"
    val gradeNumber: Int,
    val isActive: Boolean
)

@Entity(
    tableName = "subjects",
    foreignKeys = [
        ForeignKey(
            entity = EducationLevelEntity::class,
            parentColumns = ["id"],
            childColumns = ["levelId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["levelId"])]
)
data class SubjectEntity(
    @PrimaryKey val id: String,
    val levelId: String,
    val name: String,
    val iconKey: String,
    val colorHex: String,
    val isActive: Boolean
)

@Entity(
    tableName = "child_profiles",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["parentId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = GradeEntity::class,
            parentColumns = ["id"],
            childColumns = ["gradeId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [Index(value = ["parentId"]), Index(value = ["gradeId"])]
)
data class ChildProfileEntity(
    @PrimaryKey val id: String,
    val parentId: String,
    val nickname: String,
    val gradeId: String,
    val avatarKey: String, // roket, bintang, dinosaurus, kucing, astronot, kupu
    val dailyLimitMinutes: Int,
    val dailyUsedMinutes: Int,
    val lastStudyDateIso: String,
    val allowPrivateRecording: Boolean,
    val totalStars: Int,
    val badgesCount: Int,
    val isActive: Boolean = true
)

@Entity(
    tableName = "chapters",
    foreignKeys = [
        ForeignKey(
            entity = GradeEntity::class,
            parentColumns = ["id"],
            childColumns = ["gradeId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = SubjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["subjectId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["gradeId"]), Index(value = ["subjectId"])]
)
data class ChapterEntity(
    @PrimaryKey val id: String,
    val gradeId: String,
    val subjectId: String,
    val orderIndex: Int,
    val title: String,
    val description: String,
    val videoStreamId: String, // Siap Bunny Stream
    val videoDurationSec: Int,
    val summaryContent: String,
    val isPublished: Boolean,
    val isFreePreview: Boolean = false
)

@Entity(
    tableName = "quiz_questions",
    foreignKeys = [
        ForeignKey(
            entity = ChapterEntity::class,
            parentColumns = ["id"],
            childColumns = ["chapterId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["chapterId"])]
)
data class QuizQuestionEntity(
    @PrimaryKey val id: String,
    val chapterId: String,
    val orderIndex: Int,
    val questionText: String,
    val optionA: String,
    val optionB: String,
    val optionC: String,
    val optionD: String,
    val correctIndex: Int,
    val explanationText: String
)

@Entity(
    tableName = "teacher_profiles",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["userId"], unique = true)]
)
data class TeacherProfileEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val displayName: String,
    val verificationStatus: String, // PENDING, VERIFIED, REJECTED
    val idCardVerified: Boolean,
    val backgroundCheckVerified: Boolean,
    val educationSummary: String,
    val bio: String,
    val specialtySubjects: String,
    val hourlyRateIdr: Int,
    val ratingAvg: Double,
    val ratingCount: Int
)

@Entity(tableName = "class_types")
data class ClassTypeEntity(
    @PrimaryKey val id: String, // PRIVAT, KELOMPOK_KECIL, REGULER
    val name: String,
    val maxStudents: Int,
    val durationMinutes: Int,
    val basePriceIdr: Int
)

@Entity(
    tableName = "class_sessions",
    foreignKeys = [
        ForeignKey(
            entity = ClassTypeEntity::class,
            parentColumns = ["id"],
            childColumns = ["classTypeId"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = GradeEntity::class,
            parentColumns = ["id"],
            childColumns = ["gradeId"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = SubjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["subjectId"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = TeacherProfileEntity::class,
            parentColumns = ["id"],
            childColumns = ["teacherId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["classTypeId"]),
        Index(value = ["gradeId"]),
        Index(value = ["subjectId"]),
        Index(value = ["teacherId"])
    ]
)
data class ClassSessionEntity(
    @PrimaryKey val id: String,
    val classTypeId: String,
    val gradeId: String,
    val subjectId: String,
    val teacherId: String,
    val title: String,
    val startEpochMs: Long,
    val endEpochMs: Long,
    val maxQuota: Int,
    val bookedCount: Int,
    val priceIdr: Int,
    val meetingProvider: String, // ZOOM, GOOGLE_MEET
    val meetingUrl: String,
    val status: String // OPEN, FULL, COMPLETED, CANCELLED
)

@Entity(
    tableName = "bookings",
    foreignKeys = [
        ForeignKey(
            entity = ClassSessionEntity::class,
            parentColumns = ["id"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = ChildProfileEntity::class,
            parentColumns = ["id"],
            childColumns = ["childId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["parentId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["sessionId", "childId"]),
        Index(value = ["childId"]),
        Index(value = ["parentId"])
    ]
)
data class BookingEntity(
    @PrimaryKey val id: String,
    val sessionId: String,
    val childId: String,
    val parentId: String,
    val status: String, // HELD, CONFIRMED, RESCHEDULED, CANCELLED, EXPIRED, COMPLETED
    val holdExpiresAtMs: Long?,
    val recordingConsent: Boolean,
    val reminderH1Scheduled: Boolean,
    val reminder1hScheduled: Boolean,
    val createdAt: Long,
    val rescheduleCount: Int = 0,
    val cancellationReason: String? = null,
    val refundStatus: String = "NONE" // NONE, FULL_REFUND, NO_REFUND
)

@Entity(tableName = "subscription_plans")
data class SubscriptionPlanEntity(
    @PrimaryKey val id: String, // BULANAN, SEMESTER
    val name: String,
    val durationDays: Int,
    val priceIdr: Int,
    val storeProductId: String // Google Play Billing / Apple IAP product id
)

@Entity(
    tableName = "subscriptions",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["parentId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = ChildProfileEntity::class,
            parentColumns = ["id"],
            childColumns = ["childId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = SubscriptionPlanEntity::class,
            parentColumns = ["id"],
            childColumns = ["planId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [Index(value = ["parentId"]), Index(value = ["childId"]), Index(value = ["planId"])]
)
data class SubscriptionEntity(
    @PrimaryKey val id: String,
    val parentId: String,
    val childId: String,
    val planId: String,
    val status: String, // ACTIVE, EXPIRED, CANCELLED
    val startEpochMs: Long,
    val endEpochMs: Long,
    val paymentChannel: String // PLAY_BILLING
)

@Entity(tableName = "vouchers")
data class VoucherEntity(
    @PrimaryKey val code: String,
    val discountType: String, // PERCENT, FIXED
    val discountValue: Int,
    val minTransactionIdr: Int,
    val quota: Int,
    val usedCount: Int,
    val validUntilMs: Long,
    val isActive: Boolean
)

@Entity(tableName = "faq_items")
data class FaqItemEntity(
    @PrimaryKey val id: String,
    val category: String,
    val question: String,
    val answer: String,
    val orderIndex: Int
)

@Entity(tableName = "safety_reports")
data class SafetyReportEntity(
    @PrimaryKey val id: String,
    val reporterUserId: String,
    val reporterRole: String,
    val category: String, // KEAMANAN_ANAK, GURU, MATERI, PEMBAYARAN, TEKNIS
    val description: String,
    val status: String, // BARU, DITINJAU, SELESAI
    val createdAt: Long,
    val ticketCode: String = "",
    val priority: String = "NORMAL", // DARURAT, TINGGI, NORMAL
    val targetReference: String? = null,
    val adminResponseNote: String? = null,
    val updatedAtMs: Long = 0L
)

// --- Tahap 2: Belajar Mandiri (Progres Bab, Kuis, & Lencana) ---

@Entity(
    tableName = "chapter_progress",
    foreignKeys = [
        ForeignKey(
            entity = ChildProfileEntity::class,
            parentColumns = ["id"],
            childColumns = ["childId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = ChapterEntity::class,
            parentColumns = ["id"],
            childColumns = ["chapterId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["childId", "chapterId"], unique = true),
        Index(value = ["childId"]),
        Index(value = ["chapterId"])
    ]
)
data class ChapterProgressEntity(
    @PrimaryKey val id: String, // "${childId}_${chapterId}"
    val childId: String,
    val chapterId: String,
    val videoWatchedSec: Int = 0,
    val videoCompleted: Boolean = false,
    val summaryRead: Boolean = false,
    val quizCompleted: Boolean = false,
    val bestQuizScore: Int = 0, // 0..100
    val quizAttemptsCount: Int = 0,
    val starsEarnedFromChapter: Int = 0,
    val updatedAtMs: Long = 0L
)

@Entity(
    tableName = "quiz_attempts",
    foreignKeys = [
        ForeignKey(
            entity = ChildProfileEntity::class,
            parentColumns = ["id"],
            childColumns = ["childId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = ChapterEntity::class,
            parentColumns = ["id"],
            childColumns = ["chapterId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["childId"]),
        Index(value = ["chapterId"])
    ]
)
data class QuizAttemptEntity(
    @PrimaryKey val id: String,
    val childId: String,
    val chapterId: String,
    val scorePercent: Int,
    val correctCount: Int,
    val totalQuestions: Int,
    val starsEarned: Int,
    val completedAtMs: Long
)

@Entity(tableName = "badge_definitions")
data class BadgeDefinitionEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val iconKey: String,
    val colorHex: String,
    val orderIndex: Int
)

@Entity(
    tableName = "child_badges",
    foreignKeys = [
        ForeignKey(
            entity = ChildProfileEntity::class,
            parentColumns = ["id"],
            childColumns = ["childId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = BadgeDefinitionEntity::class,
            parentColumns = ["id"],
            childColumns = ["badgeId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["childId", "badgeId"], unique = true),
        Index(value = ["childId"]),
        Index(value = ["badgeId"])
    ]
)
data class ChildBadgeEntity(
    @PrimaryKey val id: String, // "${childId}_${badgeId}"
    val childId: String,
    val badgeId: String,
    val unlockedAtMs: Long
)

// --- Tahap 3: Kelas Live Online (Transaksi Midtrans/Xendit & Ulasan Guru) ---

@Entity(
    tableName = "payment_transactions",
    foreignKeys = [
        ForeignKey(
            entity = BookingEntity::class,
            parentColumns = ["id"],
            childColumns = ["bookingId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["parentId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["bookingId"], unique = true),
        Index(value = ["parentId"])
    ]
)
data class PaymentTransactionEntity(
    @PrimaryKey val id: String,
    val bookingId: String,
    val parentId: String,
    val gateway: String, // MIDTRANS, XENDIT
    val paymentMethod: String, // QRIS, VA_BCA, VA_BRI, VA_MANDIRI, GOPAY, OVO, DANA
    val originalAmountIdr: Int,
    val discountAmountIdr: Int,
    val finalAmountIdr: Int,
    val voucherCode: String? = null,
    val status: String, // PENDING, PAID, REFUNDED, EXPIRED
    val createdAtMs: Long,
    val paidAtMs: Long? = null,
    val refundedAtMs: Long? = null,
    val refundReason: String? = null
)

@Entity(
    tableName = "teacher_reviews",
    foreignKeys = [
        ForeignKey(
            entity = BookingEntity::class,
            parentColumns = ["id"],
            childColumns = ["bookingId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = TeacherProfileEntity::class,
            parentColumns = ["id"],
            childColumns = ["teacherId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["parentId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["bookingId"], unique = true),
        Index(value = ["teacherId"]),
        Index(value = ["parentId"])
    ]
)
data class TeacherReviewEntity(
    @PrimaryKey val id: String,
    val bookingId: String,
    val teacherId: String,
    val parentId: String,
    val rating: Int, // 1..5
    val comment: String,
    val createdAtMs: Long
)

// --- Tahap 4: Panel Guru & Panel Admin Operasional ---

@Entity(
    tableName = "teacher_availability_slots",
    foreignKeys = [
        ForeignKey(
            entity = TeacherProfileEntity::class,
            parentColumns = ["id"],
            childColumns = ["teacherId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["teacherId"])]
)
data class TeacherAvailabilitySlotEntity(
    @PrimaryKey val id: String,
    val teacherId: String,
    val dayOfWeek: Int, // 1 (Senin) .. 7 (Minggu)
    val startTimeHHmm: String,
    val endTimeHHmm: String,
    val isActive: Boolean = true
)

@Entity(
    tableName = "session_attendances",
    foreignKeys = [
        ForeignKey(
            entity = ClassSessionEntity::class,
            parentColumns = ["id"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = BookingEntity::class,
            parentColumns = ["id"],
            childColumns = ["bookingId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = ChildProfileEntity::class,
            parentColumns = ["id"],
            childColumns = ["childId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["sessionId", "childId"], unique = true),
        Index(value = ["bookingId"]),
        Index(value = ["childId"])
    ]
)
data class SessionAttendanceEntity(
    @PrimaryKey val id: String, // "${sessionId}_${childId}"
    val sessionId: String,
    val bookingId: String,
    val childId: String,
    val status: String, // HADIR, IZIN, TIDAK_HADIR
    val recordedAtMs: Long
)

@Entity(
    tableName = "teacher_student_notes",
    foreignKeys = [
        ForeignKey(
            entity = ClassSessionEntity::class,
            parentColumns = ["id"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = TeacherProfileEntity::class,
            parentColumns = ["id"],
            childColumns = ["teacherId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = ChildProfileEntity::class,
            parentColumns = ["id"],
            childColumns = ["childId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["parentId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["sessionId", "childId"], unique = true),
        Index(value = ["teacherId"]),
        Index(value = ["childId"]),
        Index(value = ["parentId"])
    ]
)
data class TeacherStudentNoteEntity(
    @PrimaryKey val id: String, // "note_${sessionId}_${childId}"
    val sessionId: String,
    val teacherId: String,
    val childId: String,
    val parentId: String,
    val summaryNote: String,
    val nextStepNote: String,
    val createdAtMs: Long
)

@Entity(
    tableName = "teacher_payouts",
    foreignKeys = [
        ForeignKey(
            entity = TeacherProfileEntity::class,
            parentColumns = ["id"],
            childColumns = ["teacherId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["teacherId"])]
)
data class TeacherPayoutEntity(
    @PrimaryKey val id: String,
    val teacherId: String,
    val amountIdr: Int,
    val sessionsCount: Int,
    val bankChannel: String,
    val status: String, // PENDING, PAID, REJECTED
    val requestedAtMs: Long,
    val processedAtMs: Long? = null,
    val adminNote: String? = null
)

// --- Tahap 5: Pusat Bantuan & Hak Subjek Data UU PDP ---

@Entity(
    tableName = "data_privacy_requests",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["parentId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["parentId"])]
)
data class DataPrivacyRequestEntity(
    @PrimaryKey val id: String,
    val parentId: String,
    val requestType: String, // EKSPOR_DATA, PERBAIKAN_DATA, HAPUS_DATA_ANAK, CABUT_PERSETUJUAN_REKAMAN
    val targetChildId: String? = null,
    val notes: String,
    val status: String, // DIAJUKAN, DIPROSES, SELESAI
    val responseNote: String? = null,
    val createdAtMs: Long,
    val updatedAtMs: Long
)

