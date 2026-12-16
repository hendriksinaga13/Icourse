package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface UserAndConsentDao {
    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    fun observeUser(userId: String): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    suspend fun getUserById(userId: String): UserEntity?

    @Query("SELECT COUNT(*) FROM users")
    suspend fun countUsers(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUsers(users: List<UserEntity>)

    @Update
    suspend fun updateUser(user: UserEntity)

    @Query("SELECT * FROM parent_consents WHERE parentId = :parentId LIMIT 1")
    fun observeParentConsent(parentId: String): Flow<ParentConsentEntity?>

    @Query("SELECT * FROM parent_consents WHERE parentId = :parentId LIMIT 1")
    suspend fun getParentConsent(parentId: String): ParentConsentEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertParentConsent(consent: ParentConsentEntity)

    @Query("SELECT * FROM teacher_profiles ORDER BY verificationStatus DESC, ratingAvg DESC")
    fun observeAllTeachers(): Flow<List<TeacherProfileEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTeachers(teachers: List<TeacherProfileEntity>)

    @Query("SELECT * FROM teacher_profiles WHERE id = :teacherId LIMIT 1")
    suspend fun getTeacherById(teacherId: String): TeacherProfileEntity?

    @Query(
        """
        UPDATE teacher_profiles
        SET ratingAvg = :ratingAvg,
            ratingCount = :ratingCount
        WHERE id = :teacherId
        """
    )
    suspend fun updateTeacherRating(teacherId: String, ratingAvg: Double, ratingCount: Int)

    @Query(
        """
        UPDATE teacher_profiles
        SET verificationStatus = :status,
            idCardVerified = :idVerified,
            backgroundCheckVerified = :bgVerified
        WHERE id = :teacherId
        """
    )
    suspend fun updateTeacherVerification(
        teacherId: String,
        status: String,
        idVerified: Boolean,
        bgVerified: Boolean
    )
}

@Dao
interface ChildProfileDao {
    @Query("SELECT * FROM child_profiles WHERE parentId = :parentId AND isActive = 1 ORDER BY nickname ASC")
    fun observeChildrenForParent(parentId: String): Flow<List<ChildProfileEntity>>

    @Query("SELECT * FROM child_profiles WHERE parentId = :parentId AND isActive = 1 ORDER BY nickname ASC")
    suspend fun getActiveChildrenForParent(parentId: String): List<ChildProfileEntity>

    @Query("SELECT * FROM child_profiles WHERE isActive = 1")
    fun observeAllActiveChildren(): Flow<List<ChildProfileEntity>>

    @Query("SELECT * FROM child_profiles WHERE id = :childId LIMIT 1")
    suspend fun getChildById(childId: String): ChildProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChildren(children: List<ChildProfileEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertChild(child: ChildProfileEntity)

    @Query("UPDATE child_profiles SET isActive = 0 WHERE id = :childId")
    suspend fun softDeleteChild(childId: String)

    @Query("UPDATE child_profiles SET allowPrivateRecording = :allowed WHERE id = :childId")
    suspend fun updateChildRecordingConsent(childId: String, allowed: Boolean)

    @Query("UPDATE child_profiles SET allowPrivateRecording = :allowed WHERE parentId = :parentId AND isActive = 1")
    suspend fun updateAllChildrenRecordingConsent(parentId: String, allowed: Boolean)

    @Query(
        """
        UPDATE child_profiles
        SET dailyUsedMinutes = CASE
            WHEN dailyUsedMinutes + :minutesToAdd > dailyLimitMinutes THEN dailyLimitMinutes
            ELSE dailyUsedMinutes + :minutesToAdd
        END,
        totalStars = totalStars + :starsToAdd
        WHERE id = :childId
        """
    )
    suspend fun recordStudyProgress(childId: String, minutesToAdd: Int, starsToAdd: Int)

    @Query("UPDATE child_profiles SET badgesCount = :badgesCount WHERE id = :childId")
    suspend fun updateBadgesCount(childId: String, badgesCount: Int)

    @Query("UPDATE child_profiles SET dailyUsedMinutes = 0 WHERE id = :childId")
    suspend fun resetDailyUsage(childId: String)
}

@Dao
interface CurriculumDao {
    @Query("SELECT * FROM education_levels ORDER BY orderIndex ASC")
    fun observeEducationLevels(): Flow<List<EducationLevelEntity>>

    @Query("SELECT * FROM grades ORDER BY gradeNumber ASC")
    fun observeAllGrades(): Flow<List<GradeEntity>>

    @Query("SELECT * FROM grades WHERE isActive = 1 ORDER BY gradeNumber ASC")
    fun observeActiveGrades(): Flow<List<GradeEntity>>

    @Query("SELECT * FROM subjects WHERE isActive = 1 ORDER BY name ASC")
    fun observeActiveSubjects(): Flow<List<SubjectEntity>>

    @Query("SELECT * FROM chapters WHERE isPublished = 1 ORDER BY gradeId ASC, subjectId ASC, orderIndex ASC")
    fun observePublishedChapters(): Flow<List<ChapterEntity>>

    @Query("SELECT * FROM chapters ORDER BY gradeId ASC, subjectId ASC, orderIndex ASC")
    fun observeAllChapters(): Flow<List<ChapterEntity>>

    @Query("SELECT * FROM chapters WHERE id = :chapterId LIMIT 1")
    suspend fun getChapterById(chapterId: String): ChapterEntity?

    @Query("SELECT COUNT(*) FROM chapters")
    suspend fun countChapters(): Int

    @Query("SELECT * FROM quiz_questions ORDER BY chapterId ASC, orderIndex ASC")
    fun observeAllQuizQuestions(): Flow<List<QuizQuestionEntity>>

    @Query("SELECT * FROM quiz_questions WHERE chapterId = :chapterId ORDER BY orderIndex ASC")
    suspend fun getQuizQuestionsForChapter(chapterId: String): List<QuizQuestionEntity>

    @Query("SELECT COUNT(*) FROM quiz_questions")
    fun observeQuizQuestionCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM quiz_questions")
    suspend fun countQuizQuestions(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEducationLevels(levels: List<EducationLevelEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGrades(grades: List<GradeEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubjects(subjects: List<SubjectEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChapters(chapters: List<ChapterEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuizQuestions(questions: List<QuizQuestionEntity>)

    @Query("UPDATE education_levels SET isActive = :isActive WHERE id = :levelId")
    suspend fun updateEducationLevelStatus(levelId: String, isActive: Boolean)

    @Query("UPDATE grades SET isActive = :isActive WHERE id = :gradeId")
    suspend fun updateGradeStatus(gradeId: String, isActive: Boolean)

    @Query("UPDATE chapters SET isPublished = :isPublished WHERE id = :chapterId")
    suspend fun updateChapterPublishStatus(chapterId: String, isPublished: Boolean)

    @Query("UPDATE chapters SET isFreePreview = :isFreePreview WHERE id = :chapterId")
    suspend fun updateChapterFreePreview(chapterId: String, isFreePreview: Boolean)
}

@Dao
interface LearningProgressDao {
    @Query("SELECT * FROM chapter_progress ORDER BY updatedAtMs DESC")
    fun observeAllChapterProgress(): Flow<List<ChapterProgressEntity>>

    @Query("SELECT * FROM chapter_progress WHERE childId = :childId AND chapterId = :chapterId LIMIT 1")
    suspend fun getChapterProgress(childId: String, chapterId: String): ChapterProgressEntity?

    @Query("SELECT * FROM chapter_progress WHERE childId = :childId")
    suspend fun getChapterProgressForChild(childId: String): List<ChapterProgressEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertChapterProgress(progress: ChapterProgressEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChapterProgressList(items: List<ChapterProgressEntity>)

    @Query("SELECT * FROM quiz_attempts ORDER BY completedAtMs DESC")
    fun observeAllQuizAttempts(): Flow<List<QuizAttemptEntity>>

    @Query("SELECT * FROM quiz_attempts WHERE childId = :childId ORDER BY completedAtMs DESC")
    suspend fun getQuizAttemptsForChild(childId: String): List<QuizAttemptEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuizAttempt(attempt: QuizAttemptEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuizAttempts(attempts: List<QuizAttemptEntity>)

    @Query("SELECT * FROM badge_definitions ORDER BY orderIndex ASC")
    fun observeBadgeDefinitions(): Flow<List<BadgeDefinitionEntity>>

    @Query("SELECT * FROM badge_definitions ORDER BY orderIndex ASC")
    suspend fun getAllBadgeDefinitions(): List<BadgeDefinitionEntity>

    @Query("SELECT COUNT(*) FROM badge_definitions")
    suspend fun countBadgeDefinitions(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBadgeDefinitions(badges: List<BadgeDefinitionEntity>)

    @Query("SELECT * FROM child_badges ORDER BY unlockedAtMs DESC")
    fun observeAllChildBadges(): Flow<List<ChildBadgeEntity>>

    @Query("SELECT * FROM child_badges WHERE childId = :childId")
    suspend fun getChildBadges(childId: String): List<ChildBadgeEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertChildBadge(badge: ChildBadgeEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertChildBadges(badges: List<ChildBadgeEntity>)
}

@Dao
interface ScheduleAndBillingDao {
    @Query("SELECT * FROM class_types ORDER BY basePriceIdr ASC")
    fun observeClassTypes(): Flow<List<ClassTypeEntity>>

    @Query("SELECT * FROM class_sessions ORDER BY startEpochMs ASC")
    fun observeAllSessions(): Flow<List<ClassSessionEntity>>

    @Query("SELECT * FROM class_sessions WHERE id = :sessionId LIMIT 1")
    suspend fun getSessionById(sessionId: String): ClassSessionEntity?

    @Query("SELECT COUNT(*) FROM class_sessions")
    suspend fun countSessions(): Int

    @Update
    suspend fun updateSession(session: ClassSessionEntity)

    @Query("SELECT * FROM bookings ORDER BY createdAt DESC")
    fun observeAllBookings(): Flow<List<BookingEntity>>

    @Query("SELECT * FROM bookings WHERE parentId = :parentId ORDER BY createdAt DESC")
    fun observeParentBookings(parentId: String): Flow<List<BookingEntity>>

    @Query("SELECT * FROM bookings WHERE sessionId = :sessionId")
    suspend fun getBookingsForSession(sessionId: String): List<BookingEntity>

    @Query("SELECT * FROM bookings WHERE id = :bookingId LIMIT 1")
    suspend fun getBookingById(bookingId: String): BookingEntity?

    @Query(
        """
        SELECT * FROM bookings
        WHERE sessionId = :sessionId
          AND childId = :childId
          AND status IN ('HELD', 'CONFIRMED', 'RESCHEDULED')
        LIMIT 1
        """
    )
    suspend fun getActiveBookingForChildInSession(sessionId: String, childId: String): BookingEntity?

    @Query(
        """
        SELECT * FROM bookings
        WHERE status = 'HELD'
          AND holdExpiresAtMs IS NOT NULL
          AND holdExpiresAtMs <= :nowMs
        """
    )
    suspend fun getExpiredHeldBookings(nowMs: Long): List<BookingEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBooking(booking: BookingEntity)

    @Update
    suspend fun updateBooking(booking: BookingEntity)

    @Query("SELECT * FROM payment_transactions ORDER BY createdAtMs DESC")
    fun observeAllPaymentTransactions(): Flow<List<PaymentTransactionEntity>>

    @Query("SELECT * FROM payment_transactions WHERE parentId = :parentId ORDER BY createdAtMs DESC")
    fun observeParentPaymentTransactions(parentId: String): Flow<List<PaymentTransactionEntity>>

    @Query("SELECT * FROM payment_transactions WHERE bookingId = :bookingId LIMIT 1")
    suspend fun getPaymentByBookingId(bookingId: String): PaymentTransactionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPaymentTransaction(tx: PaymentTransactionEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertPaymentTransactions(txs: List<PaymentTransactionEntity>)

    @Query("SELECT * FROM teacher_reviews ORDER BY createdAtMs DESC")
    fun observeAllTeacherReviews(): Flow<List<TeacherReviewEntity>>

    @Query("SELECT * FROM teacher_reviews WHERE teacherId = :teacherId ORDER BY createdAtMs DESC")
    suspend fun getReviewsForTeacher(teacherId: String): List<TeacherReviewEntity>

    @Query("SELECT * FROM teacher_reviews WHERE bookingId = :bookingId LIMIT 1")
    suspend fun getReviewByBookingId(bookingId: String): TeacherReviewEntity?

    @Query("SELECT COUNT(*) FROM teacher_reviews")
    suspend fun countTeacherReviews(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTeacherReview(review: TeacherReviewEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertTeacherReviews(reviews: List<TeacherReviewEntity>)

    @Query("SELECT * FROM subscription_plans ORDER BY priceIdr ASC")
    fun observeSubscriptionPlans(): Flow<List<SubscriptionPlanEntity>>

    @Query("SELECT * FROM subscription_plans WHERE id = :planId LIMIT 1")
    suspend fun getSubscriptionPlanById(planId: String): SubscriptionPlanEntity?

    @Query("SELECT * FROM subscriptions ORDER BY startEpochMs DESC")
    fun observeAllSubscriptions(): Flow<List<SubscriptionEntity>>

    @Query("SELECT * FROM subscriptions WHERE parentId = :parentId ORDER BY startEpochMs DESC")
    fun observeParentSubscriptions(parentId: String): Flow<List<SubscriptionEntity>>

    @Query("SELECT * FROM subscriptions WHERE childId = :childId AND status = 'ACTIVE'")
    suspend fun getActiveSubscriptionsForChild(childId: String): List<SubscriptionEntity>

    @Query("SELECT * FROM vouchers WHERE isActive = 1")
    fun observeActiveVouchers(): Flow<List<VoucherEntity>>

    @Query("SELECT * FROM vouchers ORDER BY code ASC")
    fun observeAllVouchers(): Flow<List<VoucherEntity>>

    @Query("SELECT * FROM vouchers WHERE UPPER(code) = UPPER(:code) LIMIT 1")
    suspend fun getVoucherByCode(code: String): VoucherEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertVoucher(voucher: VoucherEntity)

    @Query("UPDATE vouchers SET isActive = :isActive WHERE code = :code")
    suspend fun updateVoucherActiveStatus(code: String, isActive: Boolean)

    @Query("UPDATE vouchers SET usedCount = usedCount + 1 WHERE code = :code")
    suspend fun incrementVoucherUsage(code: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClassTypes(types: List<ClassTypeEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSessions(sessions: List<ClassSessionEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookings(bookings: List<BookingEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubscriptionPlans(plans: List<SubscriptionPlanEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubscriptions(subscriptions: List<SubscriptionEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSubscription(subscription: SubscriptionEntity)

    @Query("UPDATE subscriptions SET status = :status WHERE id = :subscriptionId")
    suspend fun updateSubscriptionStatus(subscriptionId: String, status: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVouchers(vouchers: List<VoucherEntity>)
}

@Dao
interface TeacherOperationsDao {
    @Query("SELECT * FROM teacher_availability_slots ORDER BY dayOfWeek ASC, startTimeHHmm ASC")
    fun observeAllAvailabilitySlots(): Flow<List<TeacherAvailabilitySlotEntity>>

    @Query("SELECT COUNT(*) FROM teacher_availability_slots")
    suspend fun countAvailabilitySlots(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAvailabilitySlot(slot: TeacherAvailabilitySlotEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAvailabilitySlots(slots: List<TeacherAvailabilitySlotEntity>)

    @Query("DELETE FROM teacher_availability_slots WHERE id = :slotId")
    suspend fun deleteAvailabilitySlot(slotId: String)

    @Query("SELECT * FROM session_attendances ORDER BY recordedAtMs DESC")
    fun observeAllAttendances(): Flow<List<SessionAttendanceEntity>>

    @Query("SELECT * FROM session_attendances WHERE sessionId = :sessionId")
    suspend fun getAttendancesForSession(sessionId: String): List<SessionAttendanceEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAttendance(attendance: SessionAttendanceEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAttendances(attendances: List<SessionAttendanceEntity>)

    @Query("SELECT * FROM teacher_student_notes ORDER BY createdAtMs DESC")
    fun observeAllTeacherStudentNotes(): Flow<List<TeacherStudentNoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTeacherStudentNote(note: TeacherStudentNoteEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertTeacherStudentNotes(notes: List<TeacherStudentNoteEntity>)

    @Query("SELECT * FROM teacher_payouts ORDER BY requestedAtMs DESC")
    fun observeAllTeacherPayouts(): Flow<List<TeacherPayoutEntity>>

    @Query("SELECT * FROM teacher_payouts WHERE teacherId = :teacherId ORDER BY requestedAtMs DESC")
    suspend fun getPayoutsForTeacher(teacherId: String): List<TeacherPayoutEntity>

    @Query("SELECT * FROM teacher_payouts WHERE id = :payoutId LIMIT 1")
    suspend fun getPayoutById(payoutId: String): TeacherPayoutEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTeacherPayout(payout: TeacherPayoutEntity)

    @Update
    suspend fun updateTeacherPayout(payout: TeacherPayoutEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertTeacherPayouts(payouts: List<TeacherPayoutEntity>)
}

@Dao
interface SupportDao {
    @Query("SELECT * FROM faq_items ORDER BY orderIndex ASC")
    fun observeFaqItems(): Flow<List<FaqItemEntity>>

    @Query("SELECT COUNT(*) FROM faq_items")
    suspend fun countFaqItems(): Int

    @Query("SELECT * FROM safety_reports ORDER BY createdAt DESC")
    fun observeSafetyReports(): Flow<List<SafetyReportEntity>>

    @Query("SELECT * FROM safety_reports WHERE id = :reportId LIMIT 1")
    suspend fun getSafetyReportById(reportId: String): SafetyReportEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFaqItems(items: List<FaqItemEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFaqItem(item: FaqItemEntity)

    @Query("DELETE FROM faq_items WHERE id = :faqId")
    suspend fun deleteFaqItem(faqId: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSafetyReport(report: SafetyReportEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSafetyReports(reports: List<SafetyReportEntity>)

    @Update
    suspend fun updateSafetyReport(report: SafetyReportEntity)

    @Query("UPDATE safety_reports SET status = :status WHERE id = :reportId")
    suspend fun updateReportStatus(reportId: String, status: String)

    @Query("SELECT * FROM data_privacy_requests ORDER BY createdAtMs DESC")
    fun observeAllDataPrivacyRequests(): Flow<List<DataPrivacyRequestEntity>>

    @Query("SELECT * FROM data_privacy_requests WHERE parentId = :parentId ORDER BY createdAtMs DESC")
    fun observeParentDataPrivacyRequests(parentId: String): Flow<List<DataPrivacyRequestEntity>>

    @Query("SELECT * FROM data_privacy_requests WHERE id = :requestId LIMIT 1")
    suspend fun getDataPrivacyRequestById(requestId: String): DataPrivacyRequestEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDataPrivacyRequest(request: DataPrivacyRequestEntity)

    @Update
    suspend fun updateDataPrivacyRequest(request: DataPrivacyRequestEntity)
}
