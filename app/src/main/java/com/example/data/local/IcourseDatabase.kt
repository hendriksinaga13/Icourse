package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        UserEntity::class,
        ParentConsentEntity::class,
        EducationLevelEntity::class,
        GradeEntity::class,
        SubjectEntity::class,
        ChildProfileEntity::class,
        ChapterEntity::class,
        QuizQuestionEntity::class,
        ChapterProgressEntity::class,
        QuizAttemptEntity::class,
        BadgeDefinitionEntity::class,
        ChildBadgeEntity::class,
        TeacherProfileEntity::class,
        ClassTypeEntity::class,
        ClassSessionEntity::class,
        BookingEntity::class,
        PaymentTransactionEntity::class,
        TeacherReviewEntity::class,
        TeacherAvailabilitySlotEntity::class,
        SessionAttendanceEntity::class,
        TeacherStudentNoteEntity::class,
        TeacherPayoutEntity::class,
        SubscriptionPlanEntity::class,
        SubscriptionEntity::class,
        VoucherEntity::class,
        FaqItemEntity::class,
        SafetyReportEntity::class,
        DataPrivacyRequestEntity::class
    ],
    version = 5,
    exportSchema = false
)
abstract class IcourseDatabase : RoomDatabase() {
    abstract fun userAndConsentDao(): UserAndConsentDao
    abstract fun childProfileDao(): ChildProfileDao
    abstract fun curriculumDao(): CurriculumDao
    abstract fun learningProgressDao(): LearningProgressDao
    abstract fun scheduleAndBillingDao(): ScheduleAndBillingDao
    abstract fun teacherOperationsDao(): TeacherOperationsDao
    abstract fun supportDao(): SupportDao

    companion object {
        @Volatile
        private var INSTANCE: IcourseDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE chapters ADD COLUMN isFreePreview INTEGER NOT NULL DEFAULT 0"
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `chapter_progress` (
                        `id` TEXT NOT NULL,
                        `childId` TEXT NOT NULL,
                        `chapterId` TEXT NOT NULL,
                        `videoWatchedSec` INTEGER NOT NULL,
                        `videoCompleted` INTEGER NOT NULL,
                        `summaryRead` INTEGER NOT NULL,
                        `quizCompleted` INTEGER NOT NULL,
                        `bestQuizScore` INTEGER NOT NULL,
                        `quizAttemptsCount` INTEGER NOT NULL,
                        `starsEarnedFromChapter` INTEGER NOT NULL,
                        `updatedAtMs` INTEGER NOT NULL,
                        PRIMARY KEY(`id`),
                        FOREIGN KEY(`childId`) REFERENCES `child_profiles`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE,
                        FOREIGN KEY(`chapterId`) REFERENCES `chapters`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_chapter_progress_childId_chapterId` ON `chapter_progress` (`childId`, `chapterId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_chapter_progress_childId` ON `chapter_progress` (`childId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_chapter_progress_chapterId` ON `chapter_progress` (`chapterId`)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `quiz_attempts` (
                        `id` TEXT NOT NULL,
                        `childId` TEXT NOT NULL,
                        `chapterId` TEXT NOT NULL,
                        `scorePercent` INTEGER NOT NULL,
                        `correctCount` INTEGER NOT NULL,
                        `totalQuestions` INTEGER NOT NULL,
                        `starsEarned` INTEGER NOT NULL,
                        `completedAtMs` INTEGER NOT NULL,
                        PRIMARY KEY(`id`),
                        FOREIGN KEY(`childId`) REFERENCES `child_profiles`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE,
                        FOREIGN KEY(`chapterId`) REFERENCES `chapters`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_quiz_attempts_childId` ON `quiz_attempts` (`childId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_quiz_attempts_chapterId` ON `quiz_attempts` (`chapterId`)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `badge_definitions` (
                        `id` TEXT NOT NULL,
                        `title` TEXT NOT NULL,
                        `description` TEXT NOT NULL,
                        `iconKey` TEXT NOT NULL,
                        `colorHex` TEXT NOT NULL,
                        `orderIndex` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `child_badges` (
                        `id` TEXT NOT NULL,
                        `childId` TEXT NOT NULL,
                        `badgeId` TEXT NOT NULL,
                        `unlockedAtMs` INTEGER NOT NULL,
                        PRIMARY KEY(`id`),
                        FOREIGN KEY(`childId`) REFERENCES `child_profiles`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE,
                        FOREIGN KEY(`badgeId`) REFERENCES `badge_definitions`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_child_badges_childId_badgeId` ON `child_badges` (`childId`, `badgeId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_child_badges_childId` ON `child_badges` (`childId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_child_badges_badgeId` ON `child_badges` (`badgeId`)")
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Recreate bookings table to relax unique (sessionId, childId) index and add reschedule/refund columns
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `bookings_new` (
                        `id` TEXT NOT NULL,
                        `sessionId` TEXT NOT NULL,
                        `childId` TEXT NOT NULL,
                        `parentId` TEXT NOT NULL,
                        `status` TEXT NOT NULL,
                        `holdExpiresAtMs` INTEGER,
                        `recordingConsent` INTEGER NOT NULL,
                        `reminderH1Scheduled` INTEGER NOT NULL,
                        `reminder1hScheduled` INTEGER NOT NULL,
                        `createdAt` INTEGER NOT NULL,
                        `rescheduleCount` INTEGER NOT NULL DEFAULT 0,
                        `cancellationReason` TEXT,
                        `refundStatus` TEXT NOT NULL DEFAULT 'NONE',
                        PRIMARY KEY(`id`),
                        FOREIGN KEY(`sessionId`) REFERENCES `class_sessions`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE,
                        FOREIGN KEY(`childId`) REFERENCES `child_profiles`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE,
                        FOREIGN KEY(`parentId`) REFERENCES `users`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    INSERT INTO `bookings_new` (
                        `id`, `sessionId`, `childId`, `parentId`, `status`,
                        `holdExpiresAtMs`, `recordingConsent`, `reminderH1Scheduled`,
                        `reminder1hScheduled`, `createdAt`, `rescheduleCount`,
                        `cancellationReason`, `refundStatus`
                    )
                    SELECT `id`, `sessionId`, `childId`, `parentId`, `status`,
                           `holdExpiresAtMs`, `recordingConsent`, `reminderH1Scheduled`,
                           `reminder1hScheduled`, `createdAt`, 0, NULL, 'NONE'
                    FROM `bookings`
                    """.trimIndent()
                )
                db.execSQL("DROP TABLE `bookings`")
                db.execSQL("ALTER TABLE `bookings_new` RENAME TO `bookings`")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_bookings_sessionId_childId` ON `bookings` (`sessionId`, `childId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_bookings_childId` ON `bookings` (`childId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_bookings_parentId` ON `bookings` (`parentId`)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `payment_transactions` (
                        `id` TEXT NOT NULL,
                        `bookingId` TEXT NOT NULL,
                        `parentId` TEXT NOT NULL,
                        `gateway` TEXT NOT NULL,
                        `paymentMethod` TEXT NOT NULL,
                        `originalAmountIdr` INTEGER NOT NULL,
                        `discountAmountIdr` INTEGER NOT NULL,
                        `finalAmountIdr` INTEGER NOT NULL,
                        `voucherCode` TEXT,
                        `status` TEXT NOT NULL,
                        `createdAtMs` INTEGER NOT NULL,
                        `paidAtMs` INTEGER,
                        `refundedAtMs` INTEGER,
                        `refundReason` TEXT,
                        PRIMARY KEY(`id`),
                        FOREIGN KEY(`bookingId`) REFERENCES `bookings`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE,
                        FOREIGN KEY(`parentId`) REFERENCES `users`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_payment_transactions_bookingId` ON `payment_transactions` (`bookingId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_payment_transactions_parentId` ON `payment_transactions` (`parentId`)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `teacher_reviews` (
                        `id` TEXT NOT NULL,
                        `bookingId` TEXT NOT NULL,
                        `teacherId` TEXT NOT NULL,
                        `parentId` TEXT NOT NULL,
                        `rating` INTEGER NOT NULL,
                        `comment` TEXT NOT NULL,
                        `createdAtMs` INTEGER NOT NULL,
                        PRIMARY KEY(`id`),
                        FOREIGN KEY(`bookingId`) REFERENCES `bookings`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE,
                        FOREIGN KEY(`teacherId`) REFERENCES `teacher_profiles`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE,
                        FOREIGN KEY(`parentId`) REFERENCES `users`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_teacher_reviews_bookingId` ON `teacher_reviews` (`bookingId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_teacher_reviews_teacherId` ON `teacher_reviews` (`teacherId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_teacher_reviews_parentId` ON `teacher_reviews` (`parentId`)")
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `teacher_availability_slots` (
                        `id` TEXT NOT NULL,
                        `teacherId` TEXT NOT NULL,
                        `dayOfWeek` INTEGER NOT NULL,
                        `startTimeHHmm` TEXT NOT NULL,
                        `endTimeHHmm` TEXT NOT NULL,
                        `isActive` INTEGER NOT NULL,
                        PRIMARY KEY(`id`),
                        FOREIGN KEY(`teacherId`) REFERENCES `teacher_profiles`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_teacher_availability_slots_teacherId` ON `teacher_availability_slots` (`teacherId`)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `session_attendances` (
                        `id` TEXT NOT NULL,
                        `sessionId` TEXT NOT NULL,
                        `bookingId` TEXT NOT NULL,
                        `childId` TEXT NOT NULL,
                        `status` TEXT NOT NULL,
                        `recordedAtMs` INTEGER NOT NULL,
                        PRIMARY KEY(`id`),
                        FOREIGN KEY(`sessionId`) REFERENCES `class_sessions`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE,
                        FOREIGN KEY(`bookingId`) REFERENCES `bookings`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE,
                        FOREIGN KEY(`childId`) REFERENCES `child_profiles`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_session_attendances_sessionId_childId` ON `session_attendances` (`sessionId`, `childId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_session_attendances_bookingId` ON `session_attendances` (`bookingId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_session_attendances_childId` ON `session_attendances` (`childId`)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `teacher_student_notes` (
                        `id` TEXT NOT NULL,
                        `sessionId` TEXT NOT NULL,
                        `teacherId` TEXT NOT NULL,
                        `childId` TEXT NOT NULL,
                        `parentId` TEXT NOT NULL,
                        `summaryNote` TEXT NOT NULL,
                        `nextStepNote` TEXT NOT NULL,
                        `createdAtMs` INTEGER NOT NULL,
                        PRIMARY KEY(`id`),
                        FOREIGN KEY(`sessionId`) REFERENCES `class_sessions`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE,
                        FOREIGN KEY(`teacherId`) REFERENCES `teacher_profiles`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE,
                        FOREIGN KEY(`childId`) REFERENCES `child_profiles`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE,
                        FOREIGN KEY(`parentId`) REFERENCES `users`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_teacher_student_notes_sessionId_childId` ON `teacher_student_notes` (`sessionId`, `childId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_teacher_student_notes_teacherId` ON `teacher_student_notes` (`teacherId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_teacher_student_notes_childId` ON `teacher_student_notes` (`childId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_teacher_student_notes_parentId` ON `teacher_student_notes` (`parentId`)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `teacher_payouts` (
                        `id` TEXT NOT NULL,
                        `teacherId` TEXT NOT NULL,
                        `amountIdr` INTEGER NOT NULL,
                        `sessionsCount` INTEGER NOT NULL,
                        `bankChannel` TEXT NOT NULL,
                        `status` TEXT NOT NULL,
                        `requestedAtMs` INTEGER NOT NULL,
                        `processedAtMs` INTEGER,
                        `adminNote` TEXT,
                        PRIMARY KEY(`id`),
                        FOREIGN KEY(`teacherId`) REFERENCES `teacher_profiles`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_teacher_payouts_teacherId` ON `teacher_payouts` (`teacherId`)")
            }
        }

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `safety_reports` ADD COLUMN `ticketCode` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `safety_reports` ADD COLUMN `priority` TEXT NOT NULL DEFAULT 'NORMAL'")
                db.execSQL("ALTER TABLE `safety_reports` ADD COLUMN `targetReference` TEXT")
                db.execSQL("ALTER TABLE `safety_reports` ADD COLUMN `adminResponseNote` TEXT")
                db.execSQL("ALTER TABLE `safety_reports` ADD COLUMN `updatedAtMs` INTEGER NOT NULL DEFAULT 0")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `data_privacy_requests` (
                        `id` TEXT NOT NULL,
                        `parentId` TEXT NOT NULL,
                        `requestType` TEXT NOT NULL,
                        `targetChildId` TEXT,
                        `notes` TEXT NOT NULL,
                        `status` TEXT NOT NULL,
                        `responseNote` TEXT,
                        `createdAtMs` INTEGER NOT NULL,
                        `updatedAtMs` INTEGER NOT NULL,
                        PRIMARY KEY(`id`),
                        FOREIGN KEY(`parentId`) REFERENCES `users`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_data_privacy_requests_parentId` ON `data_privacy_requests` (`parentId`)")
            }
        }

        fun getInstance(context: Context): IcourseDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    IcourseDatabase::class.java,
                    "icourse_mvp.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5)
                    .build()
                    .also { INSTANCE = it }
            }
        }

        fun createInMemory(context: Context): IcourseDatabase {
            return Room.inMemoryDatabaseBuilder(
                context.applicationContext,
                IcourseDatabase::class.java
            ).allowMainThreadQueries().build()
        }
    }
}
