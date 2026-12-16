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
    val isPublished: Boolean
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
        Index(value = ["sessionId", "childId"], unique = true),
        Index(value = ["childId"]),
        Index(value = ["parentId"])
    ]
)
data class BookingEntity(
    @PrimaryKey val id: String,
    val sessionId: String,
    val childId: String,
    val parentId: String,
    val status: String, // HELD, CONFIRMED, RESCHEDULED, CANCELLED, COMPLETED
    val holdExpiresAtMs: Long?,
    val recordingConsent: Boolean,
    val reminderH1Scheduled: Boolean,
    val reminder1hScheduled: Boolean,
    val createdAt: Long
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
    val createdAt: Long
)
