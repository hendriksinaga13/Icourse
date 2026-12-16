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

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertParentConsent(consent: ParentConsentEntity)

    @Query("SELECT * FROM teacher_profiles ORDER BY verificationStatus DESC, ratingAvg DESC")
    fun observeAllTeachers(): Flow<List<TeacherProfileEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTeachers(teachers: List<TeacherProfileEntity>)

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

    @Query("SELECT COUNT(*) FROM quiz_questions")
    fun observeQuizQuestionCount(): Flow<Int>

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
}

@Dao
interface ScheduleAndBillingDao {
    @Query("SELECT * FROM class_types ORDER BY basePriceIdr ASC")
    fun observeClassTypes(): Flow<List<ClassTypeEntity>>

    @Query("SELECT * FROM class_sessions ORDER BY startEpochMs ASC")
    fun observeAllSessions(): Flow<List<ClassSessionEntity>>

    @Query("SELECT * FROM bookings WHERE parentId = :parentId ORDER BY createdAt DESC")
    fun observeParentBookings(parentId: String): Flow<List<BookingEntity>>

    @Query("SELECT * FROM subscription_plans ORDER BY priceIdr ASC")
    fun observeSubscriptionPlans(): Flow<List<SubscriptionPlanEntity>>

    @Query("SELECT * FROM subscriptions WHERE parentId = :parentId")
    fun observeParentSubscriptions(parentId: String): Flow<List<SubscriptionEntity>>

    @Query("SELECT * FROM vouchers WHERE isActive = 1")
    fun observeActiveVouchers(): Flow<List<VoucherEntity>>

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
    suspend fun insertVouchers(vouchers: List<VoucherEntity>)
}

@Dao
interface SupportDao {
    @Query("SELECT * FROM faq_items ORDER BY orderIndex ASC")
    fun observeFaqItems(): Flow<List<FaqItemEntity>>

    @Query("SELECT * FROM safety_reports ORDER BY createdAt DESC")
    fun observeSafetyReports(): Flow<List<SafetyReportEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFaqItems(items: List<FaqItemEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSafetyReport(report: SafetyReportEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSafetyReports(reports: List<SafetyReportEntity>)

    @Query("UPDATE safety_reports SET status = :status WHERE id = :reportId")
    suspend fun updateReportStatus(reportId: String, status: String)
}
