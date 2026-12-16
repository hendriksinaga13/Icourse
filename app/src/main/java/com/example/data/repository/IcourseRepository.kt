package com.example.data.repository

import com.example.data.local.BookingEntity
import com.example.data.local.ChapterEntity
import com.example.data.local.ChildProfileEntity
import com.example.data.local.ClassSessionEntity
import com.example.data.local.ClassTypeEntity
import com.example.data.local.EducationLevelEntity
import com.example.data.local.FaqItemEntity
import com.example.data.local.GradeEntity
import com.example.data.local.IcourseDatabase
import com.example.data.local.ParentConsentEntity
import com.example.data.local.SafetyReportEntity
import com.example.data.local.SampleDataSeeder
import com.example.data.local.SubjectEntity
import com.example.data.local.SubscriptionEntity
import com.example.data.local.SubscriptionPlanEntity
import com.example.data.local.TeacherProfileEntity
import com.example.data.local.TimezoneId
import com.example.data.local.UserEntity
import com.example.data.local.UserRole
import com.example.data.local.VoucherEntity
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class IcourseRepository(private val database: IcourseDatabase) {

    private val userAndConsentDao = database.userAndConsentDao()
    private val childProfileDao = database.childProfileDao()
    private val curriculumDao = database.curriculumDao()
    private val scheduleAndBillingDao = database.scheduleAndBillingDao()
    private val supportDao = database.supportDao()

    suspend fun ensureSeeded() {
        SampleDataSeeder.seedIfEmpty(database)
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

    fun observeQuizQuestionCount(): Flow<Int> =
        curriculumDao.observeQuizQuestionCount()

    fun observeAllTeachers(): Flow<List<TeacherProfileEntity>> =
        userAndConsentDao.observeAllTeachers()

    fun observeClassTypes(): Flow<List<ClassTypeEntity>> =
        scheduleAndBillingDao.observeClassTypes()

    fun observeAllSessions(): Flow<List<ClassSessionEntity>> =
        scheduleAndBillingDao.observeAllSessions()

    fun observeParentBookings(): Flow<List<BookingEntity>> =
        scheduleAndBillingDao.observeParentBookings(SampleDataSeeder.DEMO_PARENT_ID)

    fun observeSubscriptionPlans(): Flow<List<SubscriptionPlanEntity>> =
        scheduleAndBillingDao.observeSubscriptionPlans()

    fun observeParentSubscriptions(): Flow<List<SubscriptionEntity>> =
        scheduleAndBillingDao.observeParentSubscriptions(SampleDataSeeder.DEMO_PARENT_ID)

    fun observeActiveVouchers(): Flow<List<VoucherEntity>> =
        scheduleAndBillingDao.observeActiveVouchers()

    fun observeFaqItems(): Flow<List<FaqItemEntity>> =
        supportDao.observeFaqItems()

    fun observeSafetyReports(): Flow<List<SafetyReportEntity>> =
        supportDao.observeSafetyReports()

    suspend fun acceptParentConsent(defaultRecordingConsent: Boolean) {
        userAndConsentDao.upsertParentConsent(
            ParentConsentEntity(
                parentId = SampleDataSeeder.DEMO_PARENT_ID,
                pdpAccepted = true,
                pdpAcceptedAt = System.currentTimeMillis(),
                termsVersion = "v1.0-2026",
                privacyVersion = "UU-PDP-v1.0",
                defaultPrivateRecordingConsent = defaultRecordingConsent
            )
        )
    }

    suspend fun updateDefaultRecordingConsent(allowed: Boolean) {
        val current = userAndConsentDao.getUserById(SampleDataSeeder.DEMO_PARENT_ID) ?: return
        userAndConsentDao.upsertParentConsent(
            ParentConsentEntity(
                parentId = current.id,
                pdpAccepted = true,
                pdpAcceptedAt = System.currentTimeMillis(),
                termsVersion = "v1.0-2026",
                privacyVersion = "UU-PDP-v1.0",
                defaultPrivateRecordingConsent = allowed
            )
        )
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
    }

    suspend fun resetChildDailyLimit(childId: String) {
        childProfileDao.resetDailyUsage(childId)
    }

    suspend fun submitSafetyReport(
        reporterRole: UserRole,
        category: String,
        description: String
    ): Result<Unit> {
        val trimmed = description.trim()
        if (trimmed.length < 10) {
            return Result.failure(IllegalArgumentException("Mohon jelaskan laporan minimal 10 karakter."))
        }
        supportDao.insertSafetyReport(
            SafetyReportEntity(
                id = "rep_${UUID.randomUUID().toString().take(8)}",
                reporterUserId = SampleDataSeeder.DEMO_PARENT_ID,
                reporterRole = reporterRole.name,
                category = category,
                description = trimmed,
                status = "BARU",
                createdAt = System.currentTimeMillis()
            )
        )
        return Result.success(Unit)
    }

    suspend fun verifyTeacherByAdmin(teacherId: String, approve: Boolean) {
        userAndConsentDao.updateTeacherVerification(
            teacherId = teacherId,
            status = if (approve) "VERIFIED" else "REJECTED",
            idVerified = approve,
            bgVerified = approve
        )
    }

    suspend fun updateSafetyReportStatus(reportId: String, newStatus: String) {
        supportDao.updateReportStatus(reportId, newStatus)
    }

    suspend fun toggleEducationLevel(levelId: String, isActive: Boolean) {
        curriculumDao.updateEducationLevelStatus(levelId, isActive)
    }
}
