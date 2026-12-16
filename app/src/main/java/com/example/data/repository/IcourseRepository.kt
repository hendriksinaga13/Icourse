package com.example.data.repository

import com.example.data.legal.LegalDocumentsContent
import com.example.data.legal.SupportContactHelper
import com.example.data.local.BadgeDefinitionEntity
import com.example.data.local.BookingEntity
import com.example.data.local.ChapterEntity
import com.example.data.local.ChapterProgressEntity
import com.example.data.local.ChildBadgeEntity
import com.example.data.local.ChildProfileEntity
import com.example.data.local.ClassSessionEntity
import com.example.data.local.ClassTypeEntity
import com.example.data.local.DataPrivacyRequestEntity
import com.example.data.local.EducationLevelEntity
import com.example.data.local.FaqItemEntity
import com.example.data.local.GradeEntity
import com.example.data.local.IcourseDatabase
import com.example.data.local.ParentConsentEntity
import com.example.data.local.PaymentTransactionEntity
import com.example.data.local.QuizAttemptEntity
import com.example.data.local.QuizQuestionEntity
import com.example.data.local.SafetyReportEntity
import com.example.data.local.SampleDataSeeder
import com.example.data.local.SessionAttendanceEntity
import com.example.data.local.SubjectEntity
import com.example.data.local.SubscriptionEntity
import com.example.data.local.SubscriptionPlanEntity
import com.example.data.local.TeacherAvailabilitySlotEntity
import com.example.data.local.TeacherPayoutEntity
import com.example.data.local.TeacherProfileEntity
import com.example.data.local.TeacherReviewEntity
import com.example.data.local.TeacherStudentNoteEntity
import com.example.data.local.TimezoneId
import com.example.data.local.UserEntity
import com.example.data.local.UserRole
import com.example.data.local.VoucherEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.util.UUID
import java.util.concurrent.TimeUnit
import kotlin.math.roundToInt

data class LearningActionOutcome(
    val starsAwarded: Int,
    val minutesLogged: Int,
    val newlyUnlockedBadges: List<BadgeDefinitionEntity>
)

data class QuizSubmissionOutcome(
    val attempt: QuizAttemptEntity,
    val isNewBestScore: Boolean,
    val newlyUnlockedBadges: List<BadgeDefinitionEntity>
)

data class VoucherValidationResult(
    val voucher: VoucherEntity,
    val discountIdr: Int,
    val finalPriceIdr: Int
)

data class TeacherHonorSummary(
    val completedSessionsCount: Int,
    val totalEarnedIdr: Int,
    val paidOutIdr: Int,
    val pendingPayoutIdr: Int,
    val availableToWithdrawIdr: Int,
    val upcomingEstimatedIdr: Int
)

class IcourseRepository(private val database: IcourseDatabase) {

    private val userAndConsentDao = database.userAndConsentDao()
    private val childProfileDao = database.childProfileDao()
    private val curriculumDao = database.curriculumDao()
    private val learningProgressDao = database.learningProgressDao()
    private val scheduleAndBillingDao = database.scheduleAndBillingDao()
    private val teacherOperationsDao = database.teacherOperationsDao()
    private val supportDao = database.supportDao()

    companion object {
        val SLOT_HOLD_DURATION_MS: Long = TimeUnit.MINUTES.toMillis(15)
        val RESCHEDULE_REFUND_WINDOW_MS: Long = TimeUnit.HOURS.toMillis(24)
    }

    suspend fun ensureSeeded() {
        SampleDataSeeder.seedIfEmpty(database)
        SampleDataSeeder.seedStage2IfNeeded(database)
        SampleDataSeeder.seedStage3IfNeeded(database)
        SampleDataSeeder.seedStage4IfNeeded(database)
        SampleDataSeeder.seedStage5IfNeeded(database)
    }

    fun observeDemoParent(): Flow<UserEntity?> =
        userAndConsentDao.observeUser(SampleDataSeeder.DEMO_PARENT_ID)

    fun observeParentConsent(): Flow<ParentConsentEntity?> =
        userAndConsentDao.observeParentConsent(SampleDataSeeder.DEMO_PARENT_ID)

    fun observeChildren(): Flow<List<ChildProfileEntity>> =
        childProfileDao.observeChildrenForParent(SampleDataSeeder.DEMO_PARENT_ID)

    fun observeEducationLevels(): Flow<List<EducationLevelEntity>> =
        curriculumDao.observeEducationLevels()

    fun observeAllGrades(): Flow<List<GradeEntity>> =
        curriculumDao.observeAllGrades()

    fun observeActiveGrades(): Flow<List<GradeEntity>> =
        curriculumDao.observeActiveGrades()

    fun observeActiveSubjects(): Flow<List<SubjectEntity>> =
        curriculumDao.observeActiveSubjects()

    fun observePublishedChapters(): Flow<List<ChapterEntity>> =
        curriculumDao.observePublishedChapters()

    fun observeAllQuizQuestions(): Flow<List<QuizQuestionEntity>> =
        curriculumDao.observeAllQuizQuestions()

    fun observeQuizQuestionCount(): Flow<Int> =
        curriculumDao.observeQuizQuestionCount()

    fun observeAllChapterProgress(): Flow<List<ChapterProgressEntity>> =
        learningProgressDao.observeAllChapterProgress()

    fun observeAllQuizAttempts(): Flow<List<QuizAttemptEntity>> =
        learningProgressDao.observeAllQuizAttempts()

    fun observeBadgeDefinitions(): Flow<List<BadgeDefinitionEntity>> =
        learningProgressDao.observeBadgeDefinitions()

    fun observeAllChildBadges(): Flow<List<ChildBadgeEntity>> =
        learningProgressDao.observeAllChildBadges()

    fun observeAllTeachers(): Flow<List<TeacherProfileEntity>> =
        userAndConsentDao.observeAllTeachers()

    fun observeClassTypes(): Flow<List<ClassTypeEntity>> =
        scheduleAndBillingDao.observeClassTypes()

    fun observeAllSessions(): Flow<List<ClassSessionEntity>> =
        scheduleAndBillingDao.observeAllSessions()

    fun observeParentBookings(): Flow<List<BookingEntity>> =
        scheduleAndBillingDao.observeParentBookings(SampleDataSeeder.DEMO_PARENT_ID)

    fun observeParentPaymentTransactions(): Flow<List<PaymentTransactionEntity>> =
        scheduleAndBillingDao.observeParentPaymentTransactions(SampleDataSeeder.DEMO_PARENT_ID)

    fun observeAllTeacherReviews(): Flow<List<TeacherReviewEntity>> =
        scheduleAndBillingDao.observeAllTeacherReviews()

    fun observeSubscriptionPlans(): Flow<List<SubscriptionPlanEntity>> =
        scheduleAndBillingDao.observeSubscriptionPlans()

    fun observeParentSubscriptions(): Flow<List<SubscriptionEntity>> =
        scheduleAndBillingDao.observeParentSubscriptions(SampleDataSeeder.DEMO_PARENT_ID)

    fun observeActiveVouchers(): Flow<List<VoucherEntity>> =
        scheduleAndBillingDao.observeActiveVouchers()

    fun observeAllChapters(): Flow<List<ChapterEntity>> =
        curriculumDao.observeAllChapters()

    fun observeAllActiveChildren(): Flow<List<ChildProfileEntity>> =
        childProfileDao.observeAllActiveChildren()

    fun observeAllBookings(): Flow<List<BookingEntity>> =
        scheduleAndBillingDao.observeAllBookings()

    fun observeAllPaymentTransactions(): Flow<List<PaymentTransactionEntity>> =
        scheduleAndBillingDao.observeAllPaymentTransactions()

    fun observeAllSubscriptions(): Flow<List<SubscriptionEntity>> =
        scheduleAndBillingDao.observeAllSubscriptions()

    fun observeAllVouchers(): Flow<List<VoucherEntity>> =
        scheduleAndBillingDao.observeAllVouchers()

    fun observeAllAvailabilitySlots(): Flow<List<TeacherAvailabilitySlotEntity>> =
        teacherOperationsDao.observeAllAvailabilitySlots()

    fun observeAllAttendances(): Flow<List<SessionAttendanceEntity>> =
        teacherOperationsDao.observeAllAttendances()

    fun observeAllTeacherStudentNotes(): Flow<List<TeacherStudentNoteEntity>> =
        teacherOperationsDao.observeAllTeacherStudentNotes()

    fun observeAllTeacherPayouts(): Flow<List<TeacherPayoutEntity>> =
        teacherOperationsDao.observeAllTeacherPayouts()

    fun observeFaqItems(): Flow<List<FaqItemEntity>> =
        supportDao.observeFaqItems()

    fun observeSafetyReports(): Flow<List<SafetyReportEntity>> =
        supportDao.observeSafetyReports()

    fun observeParentDataPrivacyRequests(): Flow<List<DataPrivacyRequestEntity>> =
        supportDao.observeParentDataPrivacyRequests(SampleDataSeeder.DEMO_PARENT_ID)

    fun observeAllDataPrivacyRequests(): Flow<List<DataPrivacyRequestEntity>> =
        supportDao.observeAllDataPrivacyRequests()

    suspend fun acceptParentConsent(defaultRecordingConsent: Boolean) {
        userAndConsentDao.upsertParentConsent(
            ParentConsentEntity(
                parentId = SampleDataSeeder.DEMO_PARENT_ID,
                pdpAccepted = true,
                pdpAcceptedAt = System.currentTimeMillis(),
                termsVersion = LegalDocumentsContent.TERMS_VERSION,
                privacyVersion = LegalDocumentsContent.PRIVACY_VERSION,
                defaultPrivateRecordingConsent = defaultRecordingConsent
            )
        )
    }

    suspend fun updateDefaultRecordingConsent(allowed: Boolean) {
        val currentUser = userAndConsentDao.getUserById(SampleDataSeeder.DEMO_PARENT_ID) ?: return
        val existingConsent = userAndConsentDao.getParentConsent(currentUser.id)
        userAndConsentDao.upsertParentConsent(
            ParentConsentEntity(
                parentId = currentUser.id,
                pdpAccepted = existingConsent?.pdpAccepted ?: true,
                pdpAcceptedAt = existingConsent?.pdpAcceptedAt ?: System.currentTimeMillis(),
                termsVersion = existingConsent?.termsVersion ?: LegalDocumentsContent.TERMS_VERSION,
                privacyVersion = existingConsent?.privacyVersion ?: LegalDocumentsContent.PRIVACY_VERSION,
                defaultPrivateRecordingConsent = allowed
            )
        )
    }

    suspend fun acknowledgeLatestLegalVersion(): Result<ParentConsentEntity> {
        val existingConsent = userAndConsentDao.getParentConsent(SampleDataSeeder.DEMO_PARENT_ID)
        val updated = ParentConsentEntity(
            parentId = SampleDataSeeder.DEMO_PARENT_ID,
            pdpAccepted = true,
            pdpAcceptedAt = System.currentTimeMillis(),
            termsVersion = LegalDocumentsContent.TERMS_VERSION,
            privacyVersion = LegalDocumentsContent.PRIVACY_VERSION,
            defaultPrivateRecordingConsent = existingConsent?.defaultPrivateRecordingConsent ?: true
        )
        userAndConsentDao.upsertParentConsent(updated)
        return Result.success(updated)
    }

    suspend fun updateParentAccount(
        fullName: String,
        email: String,
        phone: String,
        timezone: TimezoneId
    ): Result<Unit> {
        val trimmedName = fullName.trim()
        val trimmedEmail = email.trim()
        val trimmedPhone = phone.trim()
        if (trimmedName.length < 3) {
            return Result.failure(IllegalArgumentException("Nama orang tua minimal 3 karakter."))
        }
        if (!trimmedEmail.contains("@")) {
            return Result.failure(IllegalArgumentException("Format email tidak valid."))
        }
        if (trimmedPhone.length < 9) {
            return Result.failure(IllegalArgumentException("Nomor WhatsApp/HP minimal 9 digit."))
        }
        val existing = userAndConsentDao.getUserById(SampleDataSeeder.DEMO_PARENT_ID)
            ?: return Result.failure(IllegalStateException("Akun orang tua tidak ditemukan."))
        userAndConsentDao.updateUser(
            existing.copy(
                fullName = trimmedName,
                email = trimmedEmail,
                phone = trimmedPhone,
                timezone = timezone.name
            )
        )
        return Result.success(Unit)
    }

    suspend fun updateParentPin(currentPin: String, newPin: String): Result<Unit> {
        val existing = userAndConsentDao.getUserById(SampleDataSeeder.DEMO_PARENT_ID)
            ?: return Result.failure(IllegalStateException("Akun tidak ditemukan."))
        if (existing.parentPin != currentPin) {
            return Result.failure(IllegalArgumentException("PIN saat ini tidak sesuai."))
        }
        if (newPin.length != 4 || !newPin.all { it.isDigit() }) {
            return Result.failure(IllegalArgumentException("PIN baru harus terdiri dari 4 angka."))
        }
        userAndConsentDao.updateUser(existing.copy(parentPin = newPin))
        return Result.success(Unit)
    }

    suspend fun verifyParentPin(inputPin: String): Boolean {
        val existing = userAndConsentDao.getUserById(SampleDataSeeder.DEMO_PARENT_ID) ?: return false
        return existing.parentPin == inputPin
    }

    suspend fun saveChildProfile(
        existingId: String?,
        nickname: String,
        gradeId: String,
        avatarKey: String,
        dailyLimitMinutes: Int,
        allowPrivateRecording: Boolean
    ): Result<ChildProfileEntity> {
        val cleanNickname = nickname.trim()
        if (cleanNickname.length < 2) {
            return Result.failure(IllegalArgumentException("Nama panggilan anak minimal 2 huruf."))
        }
        if (dailyLimitMinutes !in 15..180) {
            return Result.failure(IllegalArgumentException("Batas waktu belajar harus antara 15 hingga 180 menit."))
        }
        val previous = existingId?.let { childProfileDao.getChildById(it) }
        val entity = ChildProfileEntity(
            id = previous?.id ?: "child_${UUID.randomUUID().toString().take(8)}",
            parentId = SampleDataSeeder.DEMO_PARENT_ID,
            nickname = cleanNickname,
            gradeId = gradeId,
            avatarKey = avatarKey,
            dailyLimitMinutes = dailyLimitMinutes,
            dailyUsedMinutes = previous?.dailyUsedMinutes?.coerceAtMost(dailyLimitMinutes) ?: 0,
            lastStudyDateIso = previous?.lastStudyDateIso ?: "2026-12-15",
            allowPrivateRecording = allowPrivateRecording,
            totalStars = previous?.totalStars ?: 0,
            badgesCount = previous?.badgesCount ?: 0,
            isActive = true
        )
        childProfileDao.upsertChild(entity)
        return Result.success(entity)
    }

    suspend fun deleteChildProfile(childId: String) {
        childProfileDao.softDeleteChild(childId)
    }

    suspend fun recordChildStudySession(childId: String, minutes: Int, stars: Int) {
        childProfileDao.recordStudyProgress(childId, minutes, stars)
        evaluateAndUnlockBadges(childId)
    }

    suspend fun resetChildDailyLimit(childId: String) {
        childProfileDao.resetDailyUsage(childId)
    }

    // --- Tahap 2: Belajar Mandiri (Video, Rangkuman, Kuis Berpembahasan, Bintang & Lencana) ---

    suspend fun recordVideoProgress(
        childId: String,
        chapterId: String,
        watchedSec: Int,
        completed: Boolean
    ): LearningActionOutcome {
        val now = System.currentTimeMillis()
        val existing = learningProgressDao.getChapterProgress(childId, chapterId)
        val newlyCompleted = completed && existing?.videoCompleted != true
        val starsAwarded = if (newlyCompleted) 15 else 0
        val minutesLogged = if (newlyCompleted) 5 else 0

        val updated = ChapterProgressEntity(
            id = existing?.id ?: "${childId}_${chapterId}",
            childId = childId,
            chapterId = chapterId,
            videoWatchedSec = maxOf(existing?.videoWatchedSec ?: 0, watchedSec),
            videoCompleted = (existing?.videoCompleted == true) || completed,
            summaryRead = existing?.summaryRead ?: false,
            quizCompleted = existing?.quizCompleted ?: false,
            bestQuizScore = existing?.bestQuizScore ?: 0,
            quizAttemptsCount = existing?.quizAttemptsCount ?: 0,
            starsEarnedFromChapter = (existing?.starsEarnedFromChapter ?: 0) + starsAwarded,
            updatedAtMs = now
        )
        learningProgressDao.upsertChapterProgress(updated)

        if (starsAwarded > 0 || minutesLogged > 0) {
            childProfileDao.recordStudyProgress(childId, minutesLogged, starsAwarded)
        }
        val unlocked = evaluateAndUnlockBadges(childId)
        return LearningActionOutcome(
            starsAwarded = starsAwarded,
            minutesLogged = minutesLogged,
            newlyUnlockedBadges = unlocked
        )
    }

    suspend fun markSummaryRead(
        childId: String,
        chapterId: String
    ): LearningActionOutcome {
        val now = System.currentTimeMillis()
        val existing = learningProgressDao.getChapterProgress(childId, chapterId)
        val newlyRead = existing?.summaryRead != true
        val starsAwarded = if (newlyRead) 10 else 0
        val minutesLogged = if (newlyRead) 3 else 0

        val updated = ChapterProgressEntity(
            id = existing?.id ?: "${childId}_${chapterId}",
            childId = childId,
            chapterId = chapterId,
            videoWatchedSec = existing?.videoWatchedSec ?: 0,
            videoCompleted = existing?.videoCompleted ?: false,
            summaryRead = true,
            quizCompleted = existing?.quizCompleted ?: false,
            bestQuizScore = existing?.bestQuizScore ?: 0,
            quizAttemptsCount = existing?.quizAttemptsCount ?: 0,
            starsEarnedFromChapter = (existing?.starsEarnedFromChapter ?: 0) + starsAwarded,
            updatedAtMs = now
        )
        learningProgressDao.upsertChapterProgress(updated)

        if (starsAwarded > 0 || minutesLogged > 0) {
            childProfileDao.recordStudyProgress(childId, minutesLogged, starsAwarded)
        }
        val unlocked = evaluateAndUnlockBadges(childId)
        return LearningActionOutcome(
            starsAwarded = starsAwarded,
            minutesLogged = minutesLogged,
            newlyUnlockedBadges = unlocked
        )
    }

    suspend fun submitQuizAttempt(
        childId: String,
        chapterId: String,
        selectedAnswers: Map<String, Int>
    ): Result<QuizSubmissionOutcome> {
        val questions = curriculumDao.getQuizQuestionsForChapter(chapterId)
        if (questions.isEmpty()) {
            return Result.failure(IllegalStateException("Soal kuis untuk bab ini belum tersedia."))
        }
        val correctCount = questions.count { q -> selectedAnswers[q.id] == q.correctIndex }
        val total = questions.size
        val scorePercent = ((correctCount.toDouble() / total.toDouble()) * 100.0).toInt().coerceIn(0, 100)

        val now = System.currentTimeMillis()
        val existing = learningProgressDao.getChapterProgress(childId, chapterId)
        val isFirstCompletion = existing?.quizCompleted != true
        val previousBest = existing?.bestQuizScore ?: 0
        val isNewBest = scorePercent > previousBest

        val starsEarned = when {
            isFirstCompletion -> 10 + (correctCount * 5) // 10..25 bintang
            isNewBest -> 5 // bonus peningkatan skor pada percobaan ulang
            else -> 0
        }
        val minutesLogged = 5

        val attempt = QuizAttemptEntity(
            id = "qa_${UUID.randomUUID().toString().take(8)}",
            childId = childId,
            chapterId = chapterId,
            scorePercent = scorePercent,
            correctCount = correctCount,
            totalQuestions = total,
            starsEarned = starsEarned,
            completedAtMs = now
        )
        learningProgressDao.insertQuizAttempt(attempt)

        val updatedProgress = ChapterProgressEntity(
            id = existing?.id ?: "${childId}_${chapterId}",
            childId = childId,
            chapterId = chapterId,
            videoWatchedSec = existing?.videoWatchedSec ?: 0,
            videoCompleted = existing?.videoCompleted ?: false,
            summaryRead = existing?.summaryRead ?: false,
            quizCompleted = true,
            bestQuizScore = maxOf(previousBest, scorePercent),
            quizAttemptsCount = (existing?.quizAttemptsCount ?: 0) + 1,
            starsEarnedFromChapter = (existing?.starsEarnedFromChapter ?: 0) + starsEarned,
            updatedAtMs = now
        )
        learningProgressDao.upsertChapterProgress(updatedProgress)
        childProfileDao.recordStudyProgress(childId, minutesLogged, starsEarned)

        val unlocked = evaluateAndUnlockBadges(childId)
        return Result.success(
            QuizSubmissionOutcome(
                attempt = attempt,
                isNewBestScore = isNewBest,
                newlyUnlockedBadges = unlocked
            )
        )
    }

    suspend fun evaluateAndUnlockBadges(childId: String): List<BadgeDefinitionEntity> {
        val child = childProfileDao.getChildById(childId) ?: return emptyList()
        val definitions = learningProgressDao.getAllBadgeDefinitions()
        if (definitions.isEmpty()) return emptyList()

        val existingIds = learningProgressDao.getChildBadges(childId).map { it.badgeId }.toSet()
        val progressList = learningProgressDao.getChapterProgressForChild(childId)
        val attempts = learningProgressDao.getQuizAttemptsForChild(childId)

        val hasCompletedVideo = progressList.any { it.videoCompleted }
        val hasReadSummary = progressList.any { it.summaryRead }
        val hasCompletedQuiz = progressList.any { it.quizCompleted } || attempts.isNotEmpty()
        val hasPerfectScore = progressList.any { it.bestQuizScore >= 100 } || attempts.any { it.scorePercent >= 100 }
        val has150Stars = child.totalStars >= 150

        val studiedSubjectIds = mutableSetOf<String>()
        progressList.filter { it.videoCompleted || it.summaryRead || it.quizCompleted }.forEach { progress ->
            curriculumDao.getChapterById(progress.chapterId)?.let { chapter ->
                studiedSubjectIds.add(chapter.subjectId)
            }
        }
        val hasAllThreeSubjects = studiedSubjectIds.size >= 3

        val qualifyingIds = buildList {
            if (hasCompletedVideo) add("badge_first_video")
            if (hasReadSummary) add("badge_first_summary")
            if (hasCompletedQuiz) add("badge_first_quiz")
            if (hasPerfectScore) add("badge_perfect_score")
            if (has150Stars) add("badge_star_150")
            if (hasAllThreeSubjects) add("badge_all_subjects")
        }

        val now = System.currentTimeMillis()
        val newlyUnlocked = mutableListOf<BadgeDefinitionEntity>()
        for (badgeId in qualifyingIds) {
            if (badgeId !in existingIds) {
                val inserted = learningProgressDao.insertChildBadge(
                    ChildBadgeEntity(
                        id = "${childId}_${badgeId}",
                        childId = childId,
                        badgeId = badgeId,
                        unlockedAtMs = now
                    )
                )
                if (inserted != -1L) {
                    definitions.firstOrNull { it.id == badgeId }?.let { newlyUnlocked.add(it) }
                }
            }
        }

        val updatedTotalBadges = learningProgressDao.getChildBadges(childId).size
        if (updatedTotalBadges != child.badgesCount) {
            childProfileDao.updateBadgesCount(childId, updatedTotalBadges)
        }
        return newlyUnlocked
    }

    // --- Tahap 2: Langganan Bulanan / Semester & Voucher ---

    suspend fun validateVoucher(rawCode: String, planPriceIdr: Int): Result<VoucherValidationResult> {
        val code = rawCode.trim().uppercase()
        if (code.isEmpty()) {
            return Result.failure(IllegalArgumentException("Masukkan kode voucher terlebih dahulu."))
        }
        val voucher = scheduleAndBillingDao.getVoucherByCode(code)
            ?: return Result.failure(IllegalArgumentException("Kode voucher '$code' tidak ditemukan."))
        val now = System.currentTimeMillis()
        if (!voucher.isActive || now > voucher.validUntilMs) {
            return Result.failure(IllegalArgumentException("Voucher '$code' sudah tidak berlaku."))
        }
        if (voucher.usedCount >= voucher.quota) {
            return Result.failure(IllegalArgumentException("Kuota voucher '$code' sudah habis."))
        }
        if (planPriceIdr < voucher.minTransactionIdr) {
            return Result.failure(
                IllegalArgumentException("Minimal transaksi untuk voucher ini adalah Rp ${voucher.minTransactionIdr}.")
            )
        }
        val discount = when (voucher.discountType) {
            "PERCENT" -> (planPriceIdr * voucher.discountValue) / 100
            "FIXED" -> voucher.discountValue
            else -> 0
        }.coerceIn(0, planPriceIdr)

        return Result.success(
            VoucherValidationResult(
                voucher = voucher,
                discountIdr = discount,
                finalPriceIdr = (planPriceIdr - discount).coerceAtLeast(0)
            )
        )
    }

    suspend fun activateSubscription(
        childId: String,
        planId: String,
        voucherCode: String? = null
    ): Result<SubscriptionEntity> {
        val plan = scheduleAndBillingDao.getSubscriptionPlanById(planId)
            ?: return Result.failure(IllegalArgumentException("Paket langganan tidak ditemukan."))
        childProfileDao.getChildById(childId)
            ?: return Result.failure(IllegalArgumentException("Profil anak tidak ditemukan."))

        var validatedVoucher: VoucherEntity? = null
        if (!voucherCode.isNullOrBlank()) {
            val validation = validateVoucher(voucherCode, plan.priceIdr)
            if (validation.isFailure) {
                return Result.failure(validation.exceptionOrNull()!!)
            }
            validatedVoucher = validation.getOrNull()?.voucher
        }

        // Nonaktifkan langganan aktif sebelumnya untuk anak ini (misalnya saat upgrade Bulanan -> Semester)
        val existingActive = scheduleAndBillingDao.getActiveSubscriptionsForChild(childId)
        existingActive.forEach { oldSub ->
            scheduleAndBillingDao.updateSubscriptionStatus(oldSub.id, "CANCELLED")
        }

        val now = System.currentTimeMillis()
        val endMs = now + TimeUnit.DAYS.toMillis(plan.durationDays.toLong())
        val newSub = SubscriptionEntity(
            id = "sub_${UUID.randomUUID().toString().take(8)}",
            parentId = SampleDataSeeder.DEMO_PARENT_ID,
            childId = childId,
            planId = plan.id,
            status = "ACTIVE",
            startEpochMs = now,
            endEpochMs = endMs,
            paymentChannel = "PLAY_BILLING"
        )
        scheduleAndBillingDao.upsertSubscription(newSub)
        if (validatedVoucher != null) {
            scheduleAndBillingDao.incrementVoucherUsage(validatedVoucher.code)
        }
        return Result.success(newSub)
    }

    suspend fun cancelSubscription(subscriptionId: String) {
        scheduleAndBillingDao.updateSubscriptionStatus(subscriptionId, "CANCELLED")
    }

    // --- Tahap 3: Kelas Live Online (Hold 15 Menit, Midtrans/Xendit, Aturan 24 Jam, Ulasan Guru) ---

    suspend fun expireHeldBookings(nowMs: Long = System.currentTimeMillis()): Int {
        val expiredList = scheduleAndBillingDao.getExpiredHeldBookings(nowMs)
        for (booking in expiredList) {
            scheduleAndBillingDao.updateBooking(
                booking.copy(
                    status = "EXPIRED",
                    holdExpiresAtMs = null,
                    cancellationReason = "Waktu tahan slot 15 menit habis"
                )
            )
            releaseSessionSeat(booking.sessionId)
            val tx = scheduleAndBillingDao.getPaymentByBookingId(booking.id)
            if (tx != null && tx.status == "PENDING") {
                scheduleAndBillingDao.upsertPaymentTransaction(tx.copy(status = "EXPIRED"))
            }
        }
        return expiredList.size
    }

    suspend fun holdClassSlot(
        childId: String,
        sessionId: String,
        recordingConsent: Boolean,
        nowMs: Long = System.currentTimeMillis()
    ): Result<BookingEntity> {
        expireHeldBookings(nowMs)

        childProfileDao.getChildById(childId)
            ?: return Result.failure(IllegalArgumentException("Profil anak tidak ditemukan."))
        val session = scheduleAndBillingDao.getSessionById(sessionId)
            ?: return Result.failure(IllegalArgumentException("Jadwal kelas tidak ditemukan."))
        val teacher = userAndConsentDao.getTeacherById(session.teacherId)
            ?: return Result.failure(IllegalArgumentException("Data guru tidak ditemukan."))

        if (teacher.verificationStatus != "VERIFIED") {
            return Result.failure(IllegalStateException("Guru untuk sesi ini belum terverifikasi oleh Admin icourse."))
        }
        if (session.status != "OPEN" || session.bookedCount >= session.maxQuota) {
            return Result.failure(IllegalStateException("Maaf, kuota kursi untuk sesi ini sudah penuh atau tidak tersedia."))
        }
        val existingActive = scheduleAndBillingDao.getActiveBookingForChildInSession(sessionId, childId)
        if (existingActive != null) {
            return Result.failure(IllegalStateException("Anak ini sudah memiliki pesanan aktif pada jadwal sesi tersebut."))
        }

        val bookingId = "book_${UUID.randomUUID().toString().take(8)}"
        val booking = BookingEntity(
            id = bookingId,
            sessionId = sessionId,
            childId = childId,
            parentId = SampleDataSeeder.DEMO_PARENT_ID,
            status = "HELD",
            holdExpiresAtMs = nowMs + SLOT_HOLD_DURATION_MS,
            recordingConsent = if (session.classTypeId == "PRIVAT") recordingConsent else false,
            reminderH1Scheduled = true,
            reminder1hScheduled = true,
            createdAt = nowMs
        )
        scheduleAndBillingDao.upsertBooking(booking)
        reserveSessionSeat(session)

        val pendingTx = PaymentTransactionEntity(
            id = "tx_${UUID.randomUUID().toString().take(8)}",
            bookingId = bookingId,
            parentId = SampleDataSeeder.DEMO_PARENT_ID,
            gateway = "MIDTRANS",
            paymentMethod = "QRIS",
            originalAmountIdr = session.priceIdr,
            discountAmountIdr = 0,
            finalAmountIdr = session.priceIdr,
            voucherCode = null,
            status = "PENDING",
            createdAtMs = nowMs
        )
        scheduleAndBillingDao.upsertPaymentTransaction(pendingTx)
        return Result.success(booking)
    }

    suspend fun releaseHeldBooking(bookingId: String): Result<Unit> {
        val booking = scheduleAndBillingDao.getBookingById(bookingId)
            ?: return Result.failure(IllegalArgumentException("Pesanan tidak ditemukan."))
        if (booking.status != "HELD") {
            return Result.failure(IllegalStateException("Hanya pesanan yang sedang ditahan (HELD) yang dapat dilepas."))
        }
        scheduleAndBillingDao.updateBooking(
            booking.copy(
                status = "CANCELLED",
                holdExpiresAtMs = null,
                cancellationReason = "Dibatalkan sebelum pembayaran",
                refundStatus = "NONE"
            )
        )
        releaseSessionSeat(booking.sessionId)
        val tx = scheduleAndBillingDao.getPaymentByBookingId(booking.id)
        if (tx != null && tx.status == "PENDING") {
            scheduleAndBillingDao.upsertPaymentTransaction(tx.copy(status = "EXPIRED"))
        }
        return Result.success(Unit)
    }

    suspend fun confirmBookingPayment(
        bookingId: String,
        gateway: String,
        paymentMethod: String,
        voucherCode: String?,
        recordingConsent: Boolean,
        nowMs: Long = System.currentTimeMillis()
    ): Result<PaymentTransactionEntity> {
        val booking = scheduleAndBillingDao.getBookingById(bookingId)
            ?: return Result.failure(IllegalArgumentException("Pesanan tidak ditemukan."))
        if (booking.status != "HELD") {
            return Result.failure(IllegalStateException("Pesanan ini sudah tidak dalam status penahanan slot."))
        }
        val expiresAt = booking.holdExpiresAtMs
        if (expiresAt != null && nowMs > expiresAt) {
            expireHeldBookings(nowMs)
            return Result.failure(IllegalStateException("Waktu tahan slot 15 menit telah habis. Silakan pilih jadwal kembali."))
        }
        val session = scheduleAndBillingDao.getSessionById(booking.sessionId)
            ?: return Result.failure(IllegalStateException("Jadwal kelas tidak ditemukan."))

        var discountIdr = 0
        var appliedVoucherCode: String? = null
        if (!voucherCode.isNullOrBlank()) {
            val validation = validateVoucher(voucherCode, session.priceIdr)
            if (validation.isFailure) {
                return Result.failure(validation.exceptionOrNull()!!)
            }
            val valid = validation.getOrThrow()
            discountIdr = valid.discountIdr
            appliedVoucherCode = valid.voucher.code
            scheduleAndBillingDao.incrementVoucherUsage(valid.voucher.code)
        }

        val finalAmount = (session.priceIdr - discountIdr).coerceAtLeast(0)
        scheduleAndBillingDao.updateBooking(
            booking.copy(
                status = "CONFIRMED",
                holdExpiresAtMs = null,
                recordingConsent = if (session.classTypeId == "PRIVAT") recordingConsent else false,
                reminderH1Scheduled = true,
                reminder1hScheduled = true
            )
        )

        val existingTx = scheduleAndBillingDao.getPaymentByBookingId(booking.id)
        val paidTx = PaymentTransactionEntity(
            id = existingTx?.id ?: "tx_${UUID.randomUUID().toString().take(8)}",
            bookingId = booking.id,
            parentId = booking.parentId,
            gateway = gateway.uppercase(),
            paymentMethod = paymentMethod.uppercase(),
            originalAmountIdr = session.priceIdr,
            discountAmountIdr = discountIdr,
            finalAmountIdr = finalAmount,
            voucherCode = appliedVoucherCode,
            status = "PAID",
            createdAtMs = existingTx?.createdAtMs ?: nowMs,
            paidAtMs = nowMs
        )
        scheduleAndBillingDao.upsertPaymentTransaction(paidTx)
        return Result.success(paidTx)
    }

    suspend fun updateBookingReminders(
        bookingId: String,
        reminderH1: Boolean,
        reminder1h: Boolean
    ) {
        val booking = scheduleAndBillingDao.getBookingById(bookingId) ?: return
        scheduleAndBillingDao.updateBooking(
            booking.copy(
                reminderH1Scheduled = reminderH1,
                reminder1hScheduled = reminder1h
            )
        )
    }

    suspend fun rescheduleBooking(
        bookingId: String,
        newSessionId: String,
        nowMs: Long = System.currentTimeMillis()
    ): Result<BookingEntity> {
        expireHeldBookings(nowMs)

        val booking = scheduleAndBillingDao.getBookingById(bookingId)
            ?: return Result.failure(IllegalArgumentException("Pesanan tidak ditemukan."))
        if (booking.status !in listOf("CONFIRMED", "RESCHEDULED")) {
            return Result.failure(IllegalStateException("Hanya jadwal aktif yang dapat diubah."))
        }
        if (booking.sessionId == newSessionId) {
            return Result.failure(IllegalArgumentException("Pilih jadwal sesi yang berbeda dari jadwal saat ini."))
        }

        val oldSession = scheduleAndBillingDao.getSessionById(booking.sessionId)
            ?: return Result.failure(IllegalStateException("Jadwal lama tidak ditemukan."))
        val teacherUnavailable = oldSession.status == "TEACHER_UNAVAILABLE"
        val msUntilStart = oldSession.startEpochMs - nowMs
        if (!teacherUnavailable && msUntilStart < RESCHEDULE_REFUND_WINDOW_MS) {
            return Result.failure(
                IllegalStateException("Perubahan jadwal hanya dapat dilakukan maksimal 24 jam sebelum kelas dimulai.")
            )
        }

        val newSession = scheduleAndBillingDao.getSessionById(newSessionId)
            ?: return Result.failure(IllegalArgumentException("Jadwal pengganti tidak ditemukan."))
        val newTeacher = userAndConsentDao.getTeacherById(newSession.teacherId)
        if (newTeacher?.verificationStatus != "VERIFIED") {
            return Result.failure(IllegalStateException("Guru pada jadwal pengganti belum terverifikasi."))
        }
        if (newSession.status != "OPEN" || newSession.bookedCount >= newSession.maxQuota) {
            return Result.failure(IllegalStateException("Jadwal pengganti sudah penuh atau tidak terbuka."))
        }
        if (newSession.classTypeId != oldSession.classTypeId) {
            return Result.failure(IllegalArgumentException("Jadwal pengganti harus memiliki tipe kelas yang sama."))
        }
        val conflict = scheduleAndBillingDao.getActiveBookingForChildInSession(newSessionId, booking.childId)
        if (conflict != null) {
            return Result.failure(IllegalStateException("Anak sudah terdaftar pada jadwal pengganti tersebut."))
        }

        releaseSessionSeat(oldSession.id)
        reserveSessionSeat(newSession)

        val updatedBooking = booking.copy(
            sessionId = newSessionId,
            status = "RESCHEDULED",
            rescheduleCount = booking.rescheduleCount + 1
        )
        scheduleAndBillingDao.updateBooking(updatedBooking)
        return Result.success(updatedBooking)
    }

    suspend fun cancelBookingWithRefund(
        bookingId: String,
        reason: String,
        nowMs: Long = System.currentTimeMillis()
    ): Result<BookingEntity> {
        val booking = scheduleAndBillingDao.getBookingById(bookingId)
            ?: return Result.failure(IllegalArgumentException("Pesanan tidak ditemukan."))
        if (booking.status == "HELD") {
            releaseHeldBooking(bookingId)
            return Result.success(scheduleAndBillingDao.getBookingById(bookingId) ?: booking)
        }
        if (booking.status !in listOf("CONFIRMED", "RESCHEDULED")) {
            return Result.failure(IllegalStateException("Pesanan ini tidak dapat dibatalkan."))
        }

        val session = scheduleAndBillingDao.getSessionById(booking.sessionId)
            ?: return Result.failure(IllegalStateException("Jadwal kelas tidak ditemukan."))
        val teacherUnavailable = session.status == "TEACHER_UNAVAILABLE"
        val msUntilStart = session.startEpochMs - nowMs
        if (!teacherUnavailable && msUntilStart < RESCHEDULE_REFUND_WINDOW_MS) {
            return Result.failure(
                IllegalStateException("Pembatalan & refund penuh hanya berlaku maksimal 24 jam sebelum kelas dimulai.")
            )
        }

        val cleanReason = reason.trim().ifEmpty { "Dibatalkan oleh Orang Tua (>= 24 jam sebelum kelas)" }
        val cancelled = booking.copy(
            status = "CANCELLED",
            holdExpiresAtMs = null,
            cancellationReason = cleanReason,
            refundStatus = "FULL_REFUND"
        )
        scheduleAndBillingDao.updateBooking(cancelled)
        releaseSessionSeat(session.id)

        val tx = scheduleAndBillingDao.getPaymentByBookingId(booking.id)
        if (tx != null && tx.status == "PAID") {
            scheduleAndBillingDao.upsertPaymentTransaction(
                tx.copy(
                    status = "REFUNDED",
                    refundedAtMs = nowMs,
                    refundReason = cleanReason
                )
            )
        }
        return Result.success(cancelled)
    }

    suspend fun markBookingCompletedForDemo(bookingId: String) {
        val booking = scheduleAndBillingDao.getBookingById(bookingId) ?: return
        if (booking.status in listOf("CONFIRMED", "RESCHEDULED")) {
            scheduleAndBillingDao.updateBooking(booking.copy(status = "COMPLETED"))
        }
    }

    suspend fun submitTeacherReview(
        bookingId: String,
        rating: Int,
        comment: String
    ): Result<TeacherReviewEntity> {
        if (rating !in 1..5) {
            return Result.failure(IllegalArgumentException("Rating harus antara 1 hingga 5 bintang."))
        }
        val cleanComment = comment.trim()
        if (cleanComment.length < 5) {
            return Result.failure(IllegalArgumentException("Mohon tulis ulasan singkat minimal 5 karakter."))
        }
        val booking = scheduleAndBillingDao.getBookingById(bookingId)
            ?: return Result.failure(IllegalArgumentException("Data pesanan tidak ditemukan."))
        if (booking.status != "COMPLETED") {
            return Result.failure(IllegalStateException("Ulasan hanya dapat dikirim untuk kelas yang sudah selesai."))
        }
        if (scheduleAndBillingDao.getReviewByBookingId(bookingId) != null) {
            return Result.failure(IllegalStateException("Ulasan untuk sesi kelas ini sudah pernah dikirim."))
        }
        val session = scheduleAndBillingDao.getSessionById(booking.sessionId)
            ?: return Result.failure(IllegalStateException("Sesi kelas tidak ditemukan."))
        val teacher = userAndConsentDao.getTeacherById(session.teacherId)
            ?: return Result.failure(IllegalStateException("Profil guru tidak ditemukan."))

        val review = TeacherReviewEntity(
            id = "rev_${UUID.randomUUID().toString().take(8)}",
            bookingId = bookingId,
            teacherId = teacher.id,
            parentId = booking.parentId,
            rating = rating,
            comment = cleanComment,
            createdAtMs = System.currentTimeMillis()
        )
        scheduleAndBillingDao.insertTeacherReview(review)

        // Hitung ulang rating rata-rata guru secara proporsional
        val totalScore = (teacher.ratingAvg * teacher.ratingCount) + rating.toDouble()
        val newCount = teacher.ratingCount + 1
        val newAvg = ((totalScore / newCount) * 10.0).roundToInt() / 10.0
        userAndConsentDao.updateTeacherRating(teacher.id, newAvg, newCount)

        return Result.success(review)
    }

    private suspend fun reserveSessionSeat(session: ClassSessionEntity) {
        val nextCount = (session.bookedCount + 1).coerceAtMost(session.maxQuota)
        val nextStatus = if (nextCount >= session.maxQuota) "FULL" else "OPEN"
        scheduleAndBillingDao.updateSession(session.copy(bookedCount = nextCount, status = nextStatus))
    }

    private suspend fun releaseSessionSeat(sessionId: String) {
        val session = scheduleAndBillingDao.getSessionById(sessionId) ?: return
        val nextCount = (session.bookedCount - 1).coerceAtLeast(0)
        val nextStatus = if (session.status == "FULL" && nextCount < session.maxQuota) "OPEN" else session.status
        scheduleAndBillingDao.updateSession(session.copy(bookedCount = nextCount, status = nextStatus))
    }

    // --- Tahap 4: Operasional Panel Guru (Ketersediaan, Sesi, Absensi, Catatan ke Orang Tua, Honor) ---

    suspend fun saveTeacherAvailabilitySlot(
        existingId: String?,
        teacherId: String,
        dayOfWeek: Int,
        startTimeHHmm: String,
        endTimeHHmm: String,
        isActive: Boolean
    ): Result<TeacherAvailabilitySlotEntity> {
        if (dayOfWeek !in 1..7) {
            return Result.failure(IllegalArgumentException("Hari mengajar harus antara Senin (1) hingga Minggu (7)."))
        }
        val cleanStart = startTimeHHmm.trim()
        val cleanEnd = endTimeHHmm.trim()
        if (cleanStart.length < 4 || cleanEnd.length < 4) {
            return Result.failure(IllegalArgumentException("Format jam mulai dan selesai tidak valid (contoh: 16:00)."))
        }
        val slot = TeacherAvailabilitySlotEntity(
            id = existingId ?: "slot_${UUID.randomUUID().toString().take(8)}",
            teacherId = teacherId,
            dayOfWeek = dayOfWeek,
            startTimeHHmm = cleanStart,
            endTimeHHmm = cleanEnd,
            isActive = isActive
        )
        teacherOperationsDao.upsertAvailabilitySlot(slot)
        return Result.success(slot)
    }

    suspend fun deleteTeacherAvailabilitySlot(slotId: String) {
        teacherOperationsDao.deleteAvailabilitySlot(slotId)
    }

    suspend fun createLiveClassSession(
        teacherId: String,
        classTypeId: String,
        gradeId: String,
        subjectId: String,
        title: String,
        startEpochMs: Long,
        meetingProvider: String,
        meetingUrl: String
    ): Result<ClassSessionEntity> {
        val teacher = userAndConsentDao.getTeacherById(teacherId)
            ?: return Result.failure(IllegalArgumentException("Profil guru tidak ditemukan."))
        if (teacher.verificationStatus != "VERIFIED") {
            return Result.failure(
                IllegalStateException("Akun guru belum terverifikasi. Menunggu persetujuan identitas & latar belakang dari Admin.")
            )
        }
        val cleanTitle = title.trim()
        if (cleanTitle.length < 5) {
            return Result.failure(IllegalArgumentException("Judul sesi kelas minimal 5 karakter."))
        }
        val cleanUrl = meetingUrl.trim()
        if (!cleanUrl.startsWith("https://")) {
            return Result.failure(IllegalArgumentException("Tautan meeting harus diawali https:// (Zoom atau Google Meet)."))
        }

        val (maxQuota, priceIdr, durationMin) = when (classTypeId) {
            "PRIVAT" -> Triple(1, 120000, 60)
            "KELOMPOK_KECIL" -> Triple(5, 65000, 60)
            else -> Triple(15, 35000, 60)
        }
        val session = ClassSessionEntity(
            id = "sess_${UUID.randomUUID().toString().take(8)}",
            classTypeId = classTypeId,
            gradeId = gradeId,
            subjectId = subjectId,
            teacherId = teacherId,
            title = cleanTitle,
            startEpochMs = startEpochMs,
            endEpochMs = startEpochMs + TimeUnit.MINUTES.toMillis(durationMin.toLong()),
            maxQuota = maxQuota,
            bookedCount = 0,
            priceIdr = priceIdr,
            meetingProvider = meetingProvider,
            meetingUrl = cleanUrl,
            status = "OPEN"
        )
        scheduleAndBillingDao.insertSessions(listOf(session))
        return Result.success(session)
    }

    suspend fun markSessionTeacherUnavailable(
        sessionId: String,
        teacherId: String
    ): Result<ClassSessionEntity> {
        val session = scheduleAndBillingDao.getSessionById(sessionId)
            ?: return Result.failure(IllegalArgumentException("Sesi kelas tidak ditemukan."))
        if (session.teacherId != teacherId) {
            return Result.failure(IllegalStateException("Anda hanya dapat mengubah jadwal milik Anda sendiri."))
        }
        if (session.status in listOf("COMPLETED", "CANCELLED")) {
            return Result.failure(IllegalStateException("Sesi yang sudah selesai atau dibatalkan tidak dapat diubah."))
        }
        val updated = session.copy(status = "TEACHER_UNAVAILABLE")
        scheduleAndBillingDao.updateSession(updated)
        return Result.success(updated)
    }

    suspend fun recordSessionAttendance(
        sessionId: String,
        bookingId: String,
        status: String
    ): Result<SessionAttendanceEntity> {
        if (status !in listOf("HADIR", "IZIN", "TIDAK_HADIR")) {
            return Result.failure(IllegalArgumentException("Status kehadiran tidak valid."))
        }
        val booking = scheduleAndBillingDao.getBookingById(bookingId)
            ?: return Result.failure(IllegalArgumentException("Data pesanan siswa tidak ditemukan."))
        val attendance = SessionAttendanceEntity(
            id = "${sessionId}_${booking.childId}",
            sessionId = sessionId,
            bookingId = bookingId,
            childId = booking.childId,
            status = status,
            recordedAtMs = System.currentTimeMillis()
        )
        teacherOperationsDao.upsertAttendance(attendance)
        return Result.success(attendance)
    }

    suspend fun completeClassSessionByTeacher(
        sessionId: String,
        teacherId: String
    ): Result<Unit> {
        val session = scheduleAndBillingDao.getSessionById(sessionId)
            ?: return Result.failure(IllegalArgumentException("Sesi kelas tidak ditemukan."))
        if (session.teacherId != teacherId) {
            return Result.failure(IllegalStateException("Anda tidak memiliki akses ke sesi ini."))
        }
        if (session.status == "COMPLETED") {
            return Result.success(Unit)
        }
        scheduleAndBillingDao.updateSession(session.copy(status = "COMPLETED"))

        val activeBookings = scheduleAndBillingDao.getBookingsForSession(sessionId)
            .filter { it.status in listOf("CONFIRMED", "RESCHEDULED") }
        val existingAttendances = teacherOperationsDao.getAttendancesForSession(sessionId)
            .associateBy { it.childId }
        val now = System.currentTimeMillis()

        for (booking in activeBookings) {
            scheduleAndBillingDao.updateBooking(booking.copy(status = "COMPLETED"))
            if (booking.childId !in existingAttendances) {
                teacherOperationsDao.upsertAttendance(
                    SessionAttendanceEntity(
                        id = "${sessionId}_${booking.childId}",
                        sessionId = sessionId,
                        bookingId = booking.id,
                        childId = booking.childId,
                        status = "HADIR",
                        recordedAtMs = now
                    )
                )
            }
        }
        return Result.success(Unit)
    }

    suspend fun saveTeacherStudentNote(
        sessionId: String,
        teacherId: String,
        childId: String,
        summaryNote: String,
        nextStepNote: String
    ): Result<TeacherStudentNoteEntity> {
        val cleanSummary = summaryNote.trim()
        val cleanNext = nextStepNote.trim()
        if (cleanSummary.length < 5) {
            return Result.failure(IllegalArgumentException("Catatan capaian siswa minimal 5 karakter."))
        }
        val child = childProfileDao.getChildById(childId)
            ?: return Result.failure(IllegalArgumentException("Profil anak tidak ditemukan."))
        val session = scheduleAndBillingDao.getSessionById(sessionId)
            ?: return Result.failure(IllegalArgumentException("Sesi kelas tidak ditemukan."))
        if (session.teacherId != teacherId) {
            return Result.failure(IllegalStateException("Sesi ini bukan milik guru terkait."))
        }
        val note = TeacherStudentNoteEntity(
            id = "note_${sessionId}_${childId}",
            sessionId = sessionId,
            teacherId = teacherId,
            childId = childId,
            parentId = child.parentId,
            summaryNote = cleanSummary,
            nextStepNote = cleanNext.ifEmpty { "Teruskan latihan mandiri sesuai bab kelas." },
            createdAtMs = System.currentTimeMillis()
        )
        teacherOperationsDao.upsertTeacherStudentNote(note)
        return Result.success(note)
    }

    suspend fun calculateTeacherHonorSummary(teacherId: String): TeacherHonorSummary {
        val teacher = userAndConsentDao.getTeacherById(teacherId)
        val rate = teacher?.hourlyRateIdr ?: 0
        val allSessions = database.scheduleAndBillingDao().let { dao ->
            // Query via existing sessions & bookings
            teacherId
        }
        // Compute directly from DAOs
        val sessions = mutableListOf<ClassSessionEntity>()
        // Use helper queries
        val payouts = teacherOperationsDao.getPayoutsForTeacher(teacherId)
        val paidOutIdr = payouts.filter { it.status == "PAID" }.sumOf { it.amountIdr }
        val pendingIdr = payouts.filter { it.status == "PENDING" }.sumOf { it.amountIdr }

        // Read all sessions for teacher by scanning session list via Raw/existing DAO
        return computeHonorSummaryFromLists(
            teacherId = teacherId,
            hourlyRateIdr = rate,
            sessions = getSessionsListSnapshot(),
            payouts = payouts
        )
    }

    private suspend fun getSessionsListSnapshot(): List<ClassSessionEntity> {
        // Simple snapshot helper via support of Room query
        val list = mutableListOf<ClassSessionEntity>()
        database.query("SELECT * FROM class_sessions", null).use { cursor ->
            val idIdx = cursor.getColumnIndexOrThrow("id")
            val ctIdx = cursor.getColumnIndexOrThrow("classTypeId")
            val gIdx = cursor.getColumnIndexOrThrow("gradeId")
            val sIdx = cursor.getColumnIndexOrThrow("subjectId")
            val tIdx = cursor.getColumnIndexOrThrow("teacherId")
            val titleIdx = cursor.getColumnIndexOrThrow("title")
            val startIdx = cursor.getColumnIndexOrThrow("startEpochMs")
            val endIdx = cursor.getColumnIndexOrThrow("endEpochMs")
            val maxIdx = cursor.getColumnIndexOrThrow("maxQuota")
            val bookedIdx = cursor.getColumnIndexOrThrow("bookedCount")
            val priceIdx = cursor.getColumnIndexOrThrow("priceIdr")
            val mpIdx = cursor.getColumnIndexOrThrow("meetingProvider")
            val muIdx = cursor.getColumnIndexOrThrow("meetingUrl")
            val stIdx = cursor.getColumnIndexOrThrow("status")
            while (cursor.moveToNext()) {
                list.add(
                    ClassSessionEntity(
                        id = cursor.getString(idIdx),
                        classTypeId = cursor.getString(ctIdx),
                        gradeId = cursor.getString(gIdx),
                        subjectId = cursor.getString(sIdx),
                        teacherId = cursor.getString(tIdx),
                        title = cursor.getString(titleIdx),
                        startEpochMs = cursor.getLong(startIdx),
                        endEpochMs = cursor.getLong(endIdx),
                        maxQuota = cursor.getInt(maxIdx),
                        bookedCount = cursor.getInt(bookedIdx),
                        priceIdr = cursor.getInt(priceIdx),
                        meetingProvider = cursor.getString(mpIdx),
                        meetingUrl = cursor.getString(muIdx),
                        status = cursor.getString(stIdx)
                    )
                )
            }
        }
        return list
    }

    fun computeHonorSummaryFromLists(
        teacherId: String,
        hourlyRateIdr: Int,
        sessions: List<ClassSessionEntity>,
        payouts: List<TeacherPayoutEntity>
    ): TeacherHonorSummary {
        val teacherSessions = sessions.filter { it.teacherId == teacherId }
        val completedSessions = teacherSessions.filter { it.status == "COMPLETED" && it.bookedCount > 0 }
        val upcomingSessions = teacherSessions.filter { it.status in listOf("OPEN", "FULL") && it.bookedCount > 0 }

        val totalEarned = completedSessions.size * hourlyRateIdr
        val teacherPayouts = payouts.filter { it.teacherId == teacherId }
        val paidOut = teacherPayouts.filter { it.status == "PAID" }.sumOf { it.amountIdr }
        val pending = teacherPayouts.filter { it.status == "PENDING" }.sumOf { it.amountIdr }
        val available = (totalEarned - paidOut - pending).coerceAtLeast(0)
        val upcoming = upcomingSessions.size * hourlyRateIdr

        return TeacherHonorSummary(
            completedSessionsCount = completedSessions.size,
            totalEarnedIdr = totalEarned,
            paidOutIdr = paidOut,
            pendingPayoutIdr = pending,
            availableToWithdrawIdr = available,
            upcomingEstimatedIdr = upcoming
        )
    }

    suspend fun requestTeacherPayout(
        teacherId: String,
        bankChannel: String
    ): Result<TeacherPayoutEntity> {
        val teacher = userAndConsentDao.getTeacherById(teacherId)
            ?: return Result.failure(IllegalArgumentException("Profil guru tidak ditemukan."))
        if (teacher.verificationStatus != "VERIFIED") {
            return Result.failure(IllegalStateException("Hanya guru terverifikasi yang dapat mengajukan pencairan honor."))
        }
        val cleanBank = bankChannel.trim()
        if (cleanBank.length < 4) {
            return Result.failure(IllegalArgumentException("Mohon isi nama bank/e-wallet dan nomor rekening tujuan."))
        }

        val summary = calculateTeacherHonorSummary(teacherId)
        if (summary.availableToWithdrawIdr <= 0) {
            return Result.failure(IllegalStateException("Belum ada saldo honor siap cair dari sesi yang selesai."))
        }

        val payout = TeacherPayoutEntity(
            id = "pay_${UUID.randomUUID().toString().take(8)}",
            teacherId = teacherId,
            amountIdr = summary.availableToWithdrawIdr,
            sessionsCount = summary.completedSessionsCount,
            bankChannel = cleanBank,
            status = "PENDING",
            requestedAtMs = System.currentTimeMillis()
        )
        teacherOperationsDao.upsertTeacherPayout(payout)
        return Result.success(payout)
    }

    // --- Tahap 4: Operasional Panel Admin (Payout Approval, CMS Kurikulum TK–SMA, Voucher) ---

    suspend fun processTeacherPayoutByAdmin(
        payoutId: String,
        approve: Boolean,
        adminNote: String? = null
    ): Result<TeacherPayoutEntity> {
        val payout = teacherOperationsDao.getPayoutById(payoutId)
            ?: return Result.failure(IllegalArgumentException("Data pengajuan pencairan tidak ditemukan."))
        if (payout.status != "PENDING") {
            return Result.failure(IllegalStateException("Pengajuan pencairan ini sudah diproses sebelumnya."))
        }
        val updated = payout.copy(
            status = if (approve) "PAID" else "REJECTED",
            processedAtMs = System.currentTimeMillis(),
            adminNote = adminNote?.trim()?.ifEmpty { null }
                ?: if (approve) "Disetujui & ditransfer oleh Admin icourse" else "Ditolak oleh Admin icourse"
        )
        teacherOperationsDao.updateTeacherPayout(updated)
        return Result.success(updated)
    }

    suspend fun toggleGradeStatus(gradeId: String, isActive: Boolean) {
        curriculumDao.updateGradeStatus(gradeId, isActive)
    }

    suspend fun createCurriculumChapter(
        gradeId: String,
        subjectId: String,
        orderIndex: Int,
        title: String,
        description: String,
        videoStreamId: String,
        videoDurationSec: Int,
        summaryContent: String,
        isFreePreview: Boolean,
        isPublished: Boolean
    ): Result<ChapterEntity> {
        val cleanTitle = title.trim()
        val cleanSummary = summaryContent.trim()
        if (cleanTitle.length < 4) {
            return Result.failure(IllegalArgumentException("Judul bab minimal 4 karakter."))
        }
        if (cleanSummary.length < 10) {
            return Result.failure(IllegalArgumentException("Isi rangkuman minimal 10 karakter."))
        }
        val chapter = ChapterEntity(
            id = "ch_${UUID.randomUUID().toString().take(8)}",
            gradeId = gradeId,
            subjectId = subjectId,
            orderIndex = orderIndex.coerceAtLeast(1),
            title = cleanTitle,
            description = description.trim().ifEmpty { cleanTitle },
            videoStreamId = videoStreamId.trim().ifEmpty { "bunny_custom_${System.currentTimeMillis() % 10000}" },
            videoDurationSec = videoDurationSec.coerceIn(60, 3600),
            summaryContent = cleanSummary,
            isPublished = isPublished,
            isFreePreview = isFreePreview
        )
        curriculumDao.insertChapters(listOf(chapter))
        return Result.success(chapter)
    }

    suspend fun toggleChapterPublished(chapterId: String, isPublished: Boolean) {
        curriculumDao.updateChapterPublishStatus(chapterId, isPublished)
    }

    suspend fun addQuizQuestionToChapter(
        chapterId: String,
        questionText: String,
        optionA: String,
        optionB: String,
        optionC: String,
        optionD: String,
        correctIndex: Int,
        explanationText: String
    ): Result<QuizQuestionEntity> {
        curriculumDao.getChapterById(chapterId)
            ?: return Result.failure(IllegalArgumentException("Bab materi tidak ditemukan."))
        if (questionText.trim().length < 5 || explanationText.trim().length < 5) {
            return Result.failure(IllegalArgumentException("Pertanyaan dan pembahasan minimal 5 karakter."))
        }
        if (listOf(optionA, optionB, optionC, optionD).any { it.trim().isEmpty() }) {
            return Result.failure(IllegalArgumentException("Semua pilihan jawaban A–D wajib diisi."))
        }
        val existingCount = curriculumDao.getQuizQuestionsForChapter(chapterId).size
        val question = QuizQuestionEntity(
            id = "q_${UUID.randomUUID().toString().take(8)}",
            chapterId = chapterId,
            orderIndex = existingCount + 1,
            questionText = questionText.trim(),
            optionA = optionA.trim(),
            optionB = optionB.trim(),
            optionC = optionC.trim(),
            optionD = optionD.trim(),
            correctIndex = correctIndex.coerceIn(0, 3),
            explanationText = explanationText.trim()
        )
        curriculumDao.insertQuizQuestions(listOf(question))
        return Result.success(question)
    }

    suspend fun createOrUpdateVoucher(
        code: String,
        discountType: String,
        discountValue: Int,
        minTransactionIdr: Int,
        quota: Int,
        validDays: Int,
        isActive: Boolean = true
    ): Result<VoucherEntity> {
        val cleanCode = code.trim().uppercase()
        if (cleanCode.length < 4 || cleanCode.contains(" ")) {
            return Result.failure(IllegalArgumentException("Kode voucher minimal 4 karakter tanpa spasi."))
        }
        if (discountValue <= 0) {
            return Result.failure(IllegalArgumentException("Nilai diskon harus lebih dari 0."))
        }
        if (discountType == "PERCENT" && discountValue > 90) {
            return Result.failure(IllegalArgumentException("Diskon persentase maksimal 90%."))
        }
        val existing = scheduleAndBillingDao.getVoucherByCode(cleanCode)
        val voucher = VoucherEntity(
            code = cleanCode,
            discountType = discountType,
            discountValue = discountValue,
            minTransactionIdr = minTransactionIdr.coerceAtLeast(0),
            quota = quota.coerceAtLeast(1),
            usedCount = existing?.usedCount ?: 0,
            validUntilMs = System.currentTimeMillis() + TimeUnit.DAYS.toMillis(validDays.coerceAtLeast(1).toLong()),
            isActive = isActive
        )
        scheduleAndBillingDao.upsertVoucher(voucher)
        return Result.success(voucher)
    }

    suspend fun toggleVoucherStatus(code: String, isActive: Boolean) {
        scheduleAndBillingDao.updateVoucherActiveStatus(code, isActive)
    }

    suspend fun submitSafetyReport(
        reporterRole: UserRole,
        category: String,
        description: String,
        targetReference: String? = null,
        reporterUserId: String? = null
    ): Result<SafetyReportEntity> {
        val trimmed = description.trim()
        if (trimmed.length < 10) {
            return Result.failure(IllegalArgumentException("Mohon jelaskan laporan minimal 10 karakter."))
        }
        val cleanRef = targetReference?.trim()?.ifEmpty { null }
        val resolvedReporterId = reporterUserId?.trim()?.takeIf { it.isNotEmpty() }
            ?: when (reporterRole) {
                UserRole.ADMIN -> SampleDataSeeder.DEMO_ADMIN_ID
                else -> SampleDataSeeder.DEMO_PARENT_ID
            }
        val now = System.currentTimeMillis()
        val shortToken = UUID.randomUUID().toString().take(8)
        val report = SafetyReportEntity(
            id = "rep_$shortToken",
            reporterUserId = resolvedReporterId,
            reporterRole = reporterRole.name,
            category = category,
            description = trimmed,
            status = "BARU",
            createdAt = now,
            ticketCode = SupportContactHelper.generateTicketCode(shortToken),
            priority = SupportContactHelper.priorityForCategory(category),
            targetReference = cleanRef,
            adminResponseNote = null,
            updatedAtMs = now
        )
        supportDao.insertSafetyReport(report)
        return Result.success(report)
    }

    suspend fun verifyTeacherByAdmin(teacherId: String, approve: Boolean) {
        userAndConsentDao.updateTeacherVerification(
            teacherId = teacherId,
            status = if (approve) "VERIFIED" else "REJECTED",
            idVerified = approve,
            bgVerified = approve
        )
    }

    suspend fun updateSafetyReportStatus(
        reportId: String,
        newStatus: String,
        adminResponseNote: String? = null
    ): Result<SafetyReportEntity> {
        val existing = supportDao.getSafetyReportById(reportId)
            ?: return Result.failure(IllegalArgumentException("Laporan keamanan tidak ditemukan."))
        if (newStatus !in listOf("BARU", "DITINJAU", "SELESAI")) {
            return Result.failure(IllegalArgumentException("Status laporan tidak valid."))
        }
        val updated = existing.copy(
            status = newStatus,
            adminResponseNote = adminResponseNote?.trim()?.ifEmpty { null } ?: existing.adminResponseNote,
            updatedAtMs = System.currentTimeMillis()
        )
        supportDao.updateSafetyReport(updated)
        return Result.success(updated)
    }

    suspend fun saveFaqItem(
        existingId: String?,
        category: String,
        question: String,
        answer: String
    ): Result<FaqItemEntity> {
        val cleanCategory = category.trim()
        val cleanQuestion = question.trim()
        val cleanAnswer = answer.trim()
        if (cleanCategory.isEmpty()) {
            return Result.failure(IllegalArgumentException("Kategori FAQ wajib diisi."))
        }
        if (cleanQuestion.length < 6) {
            return Result.failure(IllegalArgumentException("Pertanyaan FAQ minimal 6 karakter."))
        }
        if (cleanAnswer.length < 10) {
            return Result.failure(IllegalArgumentException("Jawaban FAQ minimal 10 karakter."))
        }
        val nextOrder = supportDao.countFaqItems() + 1
        val item = FaqItemEntity(
            id = existingId ?: "faq_${UUID.randomUUID().toString().take(8)}",
            category = cleanCategory,
            question = cleanQuestion,
            answer = cleanAnswer,
            orderIndex = nextOrder
        )
        supportDao.upsertFaqItem(item)
        return Result.success(item)
    }

    suspend fun deleteFaqItem(faqId: String) {
        supportDao.deleteFaqItem(faqId)
    }

    suspend fun submitDataPrivacyRequest(
        requestType: String,
        targetChildId: String?,
        notes: String
    ): Result<DataPrivacyRequestEntity> {
        val allowedTypes = listOf(
            "EKSPOR_DATA",
            "PERBAIKAN_DATA",
            "HAPUS_DATA_ANAK",
            "CABUT_PERSETUJUAN_REKAMAN"
        )
        if (requestType !in allowedTypes) {
            return Result.failure(IllegalArgumentException("Jenis permintaan hak subjek data UU PDP tidak dikenal."))
        }
        val cleanNotes = notes.trim()
        if (cleanNotes.length < 5) {
            return Result.failure(IllegalArgumentException("Mohon isi catatan permintaan minimal 5 karakter."))
        }
        val cleanChildId = targetChildId?.trim()?.ifEmpty { null }
        val now = System.currentTimeMillis()

        val (initialStatus, autoResponse) = if (requestType == "CABUT_PERSETUJUAN_REKAMAN") {
            if (cleanChildId != null) {
                childProfileDao.updateChildRecordingConsent(cleanChildId, false)
            } else {
                childProfileDao.updateAllChildrenRecordingConsent(SampleDataSeeder.DEMO_PARENT_ID, false)
                updateDefaultRecordingConsent(false)
            }
            "SELESAI" to "Persetujuan pemantauan & rekaman kelas privat langsung dicabut sesuai hak UU PDP."
        } else {
            "DIAJUKAN" to null
        }

        val entity = DataPrivacyRequestEntity(
            id = "pdp_${UUID.randomUUID().toString().take(8)}",
            parentId = SampleDataSeeder.DEMO_PARENT_ID,
            requestType = requestType,
            targetChildId = cleanChildId,
            notes = cleanNotes,
            status = initialStatus,
            responseNote = autoResponse,
            createdAtMs = now,
            updatedAtMs = now
        )
        supportDao.insertDataPrivacyRequest(entity)
        return Result.success(entity)
    }

    suspend fun processDataPrivacyRequestByAdmin(
        requestId: String,
        newStatus: String,
        responseNote: String? = null
    ): Result<DataPrivacyRequestEntity> {
        val existing = supportDao.getDataPrivacyRequestById(requestId)
            ?: return Result.failure(IllegalArgumentException("Permintaan hak subjek data tidak ditemukan."))
        if (newStatus !in listOf("DIAJUKAN", "DIPROSES", "SELESAI")) {
            return Result.failure(IllegalArgumentException("Status pemrosesan UU PDP tidak valid."))
        }
        if (newStatus == "SELESAI" && existing.requestType == "HAPUS_DATA_ANAK" && existing.targetChildId != null) {
            childProfileDao.softDeleteChild(existing.targetChildId)
        }
        val defaultNote = if (newStatus == "SELESAI" && existing.requestType == "HAPUS_DATA_ANAK") {
            "Profil anak telah dinonaktifkan & dijadwalkan untuk pemusnahan permanen oleh PPDP."
        } else if (newStatus == "SELESAI") {
            "Permintaan hak subjek data UU PDP telah selesai diproses."
        } else {
            "Sedang ditinjau oleh PPDP / DPO icourse (${LegalDocumentsContent.DPO_EMAIL})."
        }
        val updated = existing.copy(
            status = newStatus,
            responseNote = responseNote?.trim()?.ifEmpty { null } ?: defaultNote,
            updatedAtMs = System.currentTimeMillis()
        )
        supportDao.updateDataPrivacyRequest(updated)
        return Result.success(updated)
    }

    suspend fun buildParentDataExportSummary(): String {
        val parent = userAndConsentDao.getUserById(SampleDataSeeder.DEMO_PARENT_ID)
        val consent = userAndConsentDao.getParentConsent(SampleDataSeeder.DEMO_PARENT_ID)
        val children = childProfileDao.getActiveChildrenForParent(SampleDataSeeder.DEMO_PARENT_ID)
        val subscriptions = scheduleAndBillingDao.observeParentSubscriptions(SampleDataSeeder.DEMO_PARENT_ID).first()
        val bookings = scheduleAndBillingDao.observeParentBookings(SampleDataSeeder.DEMO_PARENT_ID).first()
        val reports = supportDao.observeSafetyReports().first()
        val privacyRequests = supportDao.observeParentDataPrivacyRequests(SampleDataSeeder.DEMO_PARENT_ID).first()

        return buildString {
            appendLine("=== EKSPOR SALINAN DATA PRIBADI KELUARGA (PASAL 6 UU PDP) ===")
            appendLine("Penyelenggara / PPDP: ${LegalDocumentsContent.COMPANY_NAME} (${LegalDocumentsContent.DPO_EMAIL})")
            appendLine("")
            appendLine("[1] Akun Orang Tua / Wali")
            appendLine("- Nama: ${parent?.fullName ?: "-"}")
            appendLine("- Email: ${parent?.email ?: "-"}")
            appendLine("- No. HP / WhatsApp: ${parent?.phone ?: "-"}")
            appendLine("- Zona Waktu: ${parent?.timezone ?: "WIB"}")
            appendLine("")
            appendLine("[2] Status Persetujuan UU PDP")
            appendLine("- Disetujui: ${if (consent?.pdpAccepted == true) "Ya" else "Belum"}")
            appendLine("- Versi Syarat Layanan: ${consent?.termsVersion ?: LegalDocumentsContent.TERMS_VERSION}")
            appendLine("- Versi Kebijakan Privasi: ${consent?.privacyVersion ?: LegalDocumentsContent.PRIVACY_VERSION}")
            appendLine("- Default Rekaman Kelas Privat: ${if (consent?.defaultPrivateRecordingConsent == true) "Diizinkan" else "Tidak Diizinkan"}")
            appendLine("")
            appendLine("[3] Profil Anak (Prinsip Minimasi Data — Tanpa NIK, Alamat, Foto Wajah, GPS, atau Iklan)")
            if (children.isEmpty()) {
                appendLine("- Tidak ada profil anak aktif.")
            } else {
                children.forEachIndexed { idx, child ->
                    appendLine("${idx + 1}. Nama Panggilan: ${child.nickname} | Kelas: ${child.gradeId} | Avatar: ${child.avatarKey} | Batas: ${child.dailyLimitMinutes} mnt/hari | Izin Rekaman: ${if (child.allowPrivateRecording) "Ya" else "Tidak"} | Bintang: ${child.totalStars} ★ | Lencana: ${child.badgesCount}")
                }
            }
            appendLine("")
            appendLine("[4] Ringkasan Aktivitas Layanan")
            appendLine("- Jumlah Langganan Tercatat: ${subscriptions.size}")
            appendLine("- Jumlah Pemesanan Kelas Live: ${bookings.size}")
            appendLine("- Jumlah Laporan Keamanan & Pengaduan: ${reports.size}")
            appendLine("- Jumlah Permintaan Hak Data UU PDP: ${privacyRequests.size}")
        }.trim()
    }

    suspend fun toggleEducationLevel(levelId: String, isActive: Boolean) {
        curriculumDao.updateEducationLevelStatus(levelId, isActive)
    }
}
