package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.remote.BadgeMilestone
import com.example.data.remote.BookingDoc
import com.example.data.remote.ChapterDoc
import com.example.data.remote.ChapterProgressDoc
import com.example.data.remote.ChildProfileDoc
import com.example.data.remote.ClassSessionDoc
import com.example.data.remote.EducationLevelDoc
import com.example.data.remote.FaqItemDoc
import com.example.data.remote.FirestoreErrorHandler
import com.example.data.remote.GradeDoc
import com.example.data.remote.IcourseDomainRules
import com.example.data.remote.IcourseFirestoreRepository
import com.example.data.remote.InvoiceDoc
import com.example.data.remote.QuizAttemptDoc
import com.example.data.remote.QuizQuestionDoc
import com.example.data.remote.RefundRequestDoc
import com.example.data.remote.SafetyReportDoc
import com.example.data.remote.SubjectDoc
import com.example.data.remote.SubscriptionDoc
import com.example.data.remote.SubscriptionPlanOption
import com.example.data.remote.TeacherProfileDoc
import com.example.data.remote.UserProfileDoc
import com.example.data.remote.VoucherDoc
import com.example.data.remote.todayDateIso
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppMode {
    PARENT,
    STUDENT
}

enum class ParentTab {
    HOME,
    CLASSES,
    CHILDREN,
    SAFETY,
    ACCOUNT
}

data class IcourseUiState(
    val profileLoaded: Boolean = false,
    val userProfile: UserProfileDoc? = null,
    val children: List<ChildProfileDoc> = emptyList(),
    val selectedChildId: String? = null,
    val activeMode: AppMode = AppMode.PARENT,
    val activeParentTab: ParentTab = ParentTab.HOME,
    val educationLevels: List<EducationLevelDoc> = emptyList(),
    val grades: List<GradeDoc> = emptyList(),
    val subjects: List<SubjectDoc> = emptyList(),
    val chapters: List<ChapterDoc> = emptyList(),
    val quizQuestions: List<QuizQuestionDoc> = emptyList(),
    val progressList: List<ChapterProgressDoc> = emptyList(),
    val quizAttempts: List<QuizAttemptDoc> = emptyList(),
    val subscriptions: List<SubscriptionDoc> = emptyList(),
    val teachers: List<TeacherProfileDoc> = emptyList(),
    val openSessions: List<ClassSessionDoc> = emptyList(),
    val bookings: List<BookingDoc> = emptyList(),
    val vouchers: List<VoucherDoc> = emptyList(),
    val invoices: List<InvoiceDoc> = emptyList(),
    val refundRequests: List<RefundRequestDoc> = emptyList(),
    val faqs: List<FaqItemDoc> = emptyList(),
    val safetyReports: List<SafetyReportDoc> = emptyList(),
    val isBusy: Boolean = false,
    val snackbarMessage: String? = null,
    val newlyUnlockedBadges: List<BadgeMilestone> = emptyList()
) {
    val activeChild: ChildProfileDoc?
        get() = children.firstOrNull { it.id == selectedChildId } ?: children.firstOrNull()

    fun hasActiveSubscription(childId: String): Boolean {
        val now = System.currentTimeMillis()
        return subscriptions.any {
            it.childId == childId && it.status == "ACTIVE" && it.endEpochMs >= now
        }
    }

    fun progressForChild(childId: String): List<ChapterProgressDoc> =
        progressList.filter { it.childId == childId }

    fun dailyUsedToday(child: ChildProfileDoc): Int =
        if (child.lastStudyDateIso == todayDateIso()) child.dailyUsedMinutes else 0

    fun isDailyLimitReached(child: ChildProfileDoc): Boolean =
        dailyUsedToday(child) >= child.dailyLimitMinutes
}

private data class FamilyDataBundle(
    val profileLoaded: Boolean = false,
    val profile: UserProfileDoc? = null,
    val children: List<ChildProfileDoc> = emptyList(),
    val progress: List<ChapterProgressDoc> = emptyList(),
    val attempts: List<QuizAttemptDoc> = emptyList(),
    val subscriptions: List<SubscriptionDoc> = emptyList()
)

private data class CatalogBundle(
    val levels: List<EducationLevelDoc> = emptyList(),
    val grades: List<GradeDoc> = emptyList(),
    val subjects: List<SubjectDoc> = emptyList(),
    val chapters: List<ChapterDoc> = emptyList(),
    val questions: List<QuizQuestionDoc> = emptyList()
)

private data class LiveAndBillingBundle(
    val teachers: List<TeacherProfileDoc> = emptyList(),
    val sessions: List<ClassSessionDoc> = emptyList(),
    val bookings: List<BookingDoc> = emptyList(),
    val vouchers: List<VoucherDoc> = emptyList(),
    val invoices: List<InvoiceDoc> = emptyList()
)

private data class SupportBundle(
    val refunds: List<RefundRequestDoc> = emptyList(),
    val faqs: List<FaqItemDoc> = emptyList(),
    val reports: List<SafetyReportDoc> = emptyList()
)

private data class LocalNavState(
    val selectedChildId: String? = null,
    val activeMode: AppMode = AppMode.PARENT,
    val activeParentTab: ParentTab = ParentTab.HOME,
    val isBusy: Boolean = false,
    val snackbarMessage: String? = null,
    val newlyUnlockedBadges: List<BadgeMilestone> = emptyList()
)

class IcourseViewModel(
    private val repository: IcourseFirestoreRepository,
    val currentUid: String,
    val currentEmail: String,
    val currentDisplayName: String
) : ViewModel() {

    private val localState = MutableStateFlow(LocalNavState())

    private val familyFlow = combine(
        repository.observeUserProfile(currentUid),
        repository.observeChildren(currentUid),
        repository.observeProgress(currentUid),
        repository.observeQuizAttempts(currentUid),
        repository.observeSubscriptions(currentUid)
    ) { profilePair, children, progress, attempts, subs ->
        FamilyDataBundle(
            profileLoaded = profilePair.first,
            profile = profilePair.second,
            children = children.sortedBy { it.nickname.lowercase() },
            progress = progress,
            attempts = attempts.sortedByDescending { it.completedAt?.seconds ?: 0L },
            subscriptions = subs.sortedByDescending { it.endEpochMs }
        )
    }

    private val catalogFlow = combine(
        repository.observeActiveEducationLevels(),
        repository.observeActiveGrades(),
        repository.observeActiveSubjects(),
        repository.observePublishedChapters(),
        repository.observePublishedQuizQuestions()
    ) { levels, grades, subjects, chapters, questions ->
        CatalogBundle(
            levels = levels.sortedBy { it.orderIndex },
            grades = grades.sortedBy { it.gradeNumber },
            subjects = subjects.sortedBy { it.name },
            chapters = chapters.sortedBy { it.orderIndex },
            questions = questions.sortedBy { it.orderIndex }
        )
    }

    private val liveAndBillingFlow = combine(
        repository.observeVerifiedTeachers(),
        repository.observeOpenClassSessions(),
        repository.observeParentBookings(currentUid),
        repository.observeActiveVouchers(),
        repository.observeParentInvoices(currentUid)
    ) { teachers, sessions, bookings, vouchers, invoices ->
        LiveAndBillingBundle(
            teachers = teachers.sortedByDescending { it.ratingAvg },
            sessions = sessions.sortedBy { it.startEpochMs },
            bookings = bookings.sortedByDescending { it.startEpochMs },
            vouchers = vouchers.sortedBy { it.code },
            invoices = invoices.sortedByDescending { it.createdAt?.seconds ?: 0L }
        )
    }

    private val supportFlow = combine(
        repository.observeParentRefundRequests(currentUid),
        repository.observeActiveFaqs(),
        repository.observeMySafetyReports(currentUid)
    ) { refunds, faqs, reports ->
        SupportBundle(
            refunds = refunds.sortedByDescending { it.createdAt?.seconds ?: 0L },
            faqs = faqs.sortedBy { it.orderIndex },
            reports = reports.sortedByDescending { it.createdAt?.seconds ?: 0L }
        )
    }

    val uiState: StateFlow<IcourseUiState> = combine(
        familyFlow,
        catalogFlow,
        liveAndBillingFlow,
        supportFlow,
        localState
    ) { family, catalog, live, support, nav ->
        val validChildId = nav.selectedChildId
            ?.takeIf { id -> family.children.any { it.id == id } }
            ?: family.children.firstOrNull()?.id

        IcourseUiState(
            profileLoaded = family.profileLoaded,
            userProfile = family.profile,
            children = family.children,
            selectedChildId = validChildId,
            activeMode = if (family.children.isEmpty()) AppMode.PARENT else nav.activeMode,
            activeParentTab = nav.activeParentTab,
            educationLevels = catalog.levels,
            grades = catalog.grades,
            subjects = catalog.subjects,
            chapters = catalog.chapters,
            quizQuestions = catalog.questions,
            progressList = family.progress,
            quizAttempts = family.attempts,
            subscriptions = family.subscriptions,
            teachers = live.teachers,
            openSessions = live.sessions,
            bookings = live.bookings,
            vouchers = live.vouchers,
            invoices = live.invoices,
            refundRequests = support.refunds,
            faqs = support.faqs,
            safetyReports = support.reports,
            isBusy = nav.isBusy,
            snackbarMessage = nav.snackbarMessage,
            newlyUnlockedBadges = nav.newlyUnlockedBadges
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = IcourseUiState()
    )

    fun clearSnackbar() {
        localState.update { it.copy(snackbarMessage = null) }
    }

    fun dismissUnlockedBadges() {
        localState.update { it.copy(newlyUnlockedBadges = emptyList()) }
    }

    fun showMessage(message: String) {
        localState.update { it.copy(snackbarMessage = message) }
    }

    fun selectParentTab(tab: ParentTab) {
        localState.update { it.copy(activeParentTab = tab) }
    }

    fun selectChild(childId: String) {
        localState.update { it.copy(selectedChildId = childId) }
    }

    fun enterStudentMode(childId: String) {
        localState.update { it.copy(selectedChildId = childId, activeMode = AppMode.STUDENT) }
    }

    fun verifyParentPin(pin: String): Boolean {
        val expected = uiState.value.userProfile?.parentPin ?: return false
        return pin == expected
    }

    fun exitStudentModeWithPin(pin: String): Boolean {
        if (!verifyParentPin(pin)) return false
        localState.update { it.copy(activeMode = AppMode.PARENT) }
        return true
    }

    // -------------------------------------------------------------------------
    // Parent Onboarding & Account
    // -------------------------------------------------------------------------
    fun completeParentRegistration(
        fullName: String,
        phone: String,
        timezone: String,
        parentPin: String,
        defaultPrivateRecordingConsent: Boolean
    ) {
        viewModelScope.launch {
            localState.update { it.copy(isBusy = true) }
            val result = repository.createParentProfile(
                uid = currentUid,
                email = currentEmail,
                fullName = fullName,
                phone = phone,
                timezone = timezone,
                parentPin = parentPin,
                defaultPrivateRecordingConsent = defaultPrivateRecordingConsent
            )
            localState.update {
                it.copy(
                    isBusy = false,
                    snackbarMessage = result.fold(
                        onSuccess = { "Profil Orang Tua iCourse berhasil disimpan!" },
                        onFailure = { err -> FirestoreErrorHandler.friendlyMessage(err) }
                    )
                )
            }
        }
    }

    fun saveParentSettings(
        fullName: String,
        phone: String,
        timezone: String,
        parentPin: String,
        defaultPrivateRecordingConsent: Boolean
    ) {
        viewModelScope.launch {
            localState.update { it.copy(isBusy = true) }
            val result = repository.updateParentSettings(
                uid = currentUid,
                fullName = fullName,
                phone = phone,
                timezone = timezone,
                parentPin = parentPin,
                defaultPrivateRecordingConsent = defaultPrivateRecordingConsent
            )
            localState.update {
                it.copy(
                    isBusy = false,
                    snackbarMessage = result.fold(
                        onSuccess = { "Pengaturan akun Orang Tua diperbarui." },
                        onFailure = { err -> FirestoreErrorHandler.friendlyMessage(err) }
                    )
                )
            }
        }
    }

    // -------------------------------------------------------------------------
    // Child Profiles & Study Limits
    // -------------------------------------------------------------------------
    fun addChild(
        nickname: String,
        gradeId: String,
        avatarKey: String,
        dailyLimitMinutes: Int,
        allowPrivateRecording: Boolean
    ) {
        viewModelScope.launch {
            localState.update { it.copy(isBusy = true) }
            val result = repository.createChildProfile(
                uid = currentUid,
                nickname = nickname,
                gradeId = gradeId,
                avatarKey = avatarKey,
                dailyLimitMinutes = dailyLimitMinutes,
                allowPrivateRecording = allowPrivateRecording
            )
            localState.update { state ->
                result.fold(
                    onSuccess = { newId ->
                        state.copy(
                            isBusy = false,
                            selectedChildId = newId,
                            snackbarMessage = "Profil anak $nickname berhasil ditambahkan."
                        )
                    },
                    onFailure = { err ->
                        state.copy(isBusy = false, snackbarMessage = FirestoreErrorHandler.friendlyMessage(err))
                    }
                )
            }
        }
    }

    fun updateChild(
        childId: String,
        nickname: String,
        gradeId: String,
        avatarKey: String,
        dailyLimitMinutes: Int,
        allowPrivateRecording: Boolean
    ) {
        viewModelScope.launch {
            localState.update { it.copy(isBusy = true) }
            val result = repository.updateChildProfile(
                uid = currentUid,
                childId = childId,
                nickname = nickname,
                gradeId = gradeId,
                avatarKey = avatarKey,
                dailyLimitMinutes = dailyLimitMinutes,
                allowPrivateRecording = allowPrivateRecording
            )
            localState.update {
                it.copy(
                    isBusy = false,
                    snackbarMessage = result.fold(
                        onSuccess = { "Profil $nickname diperbarui." },
                        onFailure = { err -> FirestoreErrorHandler.friendlyMessage(err) }
                    )
                )
            }
        }
    }

    fun deleteChild(childId: String) {
        viewModelScope.launch {
            localState.update { it.copy(isBusy = true) }
            val result = repository.deleteChildProfile(currentUid, childId)
            localState.update {
                it.copy(
                    isBusy = false,
                    snackbarMessage = result.fold(
                        onSuccess = { "Profil anak telah dihapus sesuai hak privasi UU PDP." },
                        onFailure = { err -> FirestoreErrorHandler.friendlyMessage(err) }
                    )
                )
            }
        }
    }

    fun revokeAllPrivateRecordingConsents() {
        val currentChildren = uiState.value.children
        viewModelScope.launch {
            localState.update { it.copy(isBusy = true) }
            val result = repository.revokeAllPrivateRecordingConsents(currentUid, currentChildren)
            localState.update {
                it.copy(
                    isBusy = false,
                    snackbarMessage = result.fold(
                        onSuccess = { "Izin rekaman kelas privat telah dicabut untuk semua profil anak." },
                        onFailure = { err -> FirestoreErrorHandler.friendlyMessage(err) }
                    )
                )
            }
        }
    }

    fun recordStudyMinute(child: ChildProfileDoc, minutes: Int = 1) {
        if (minutes <= 0) return
        viewModelScope.launch {
            repository.updateChildStudyUsage(currentUid, child, minutes)
        }
    }

    fun resetChildDailyUsageWithPin(childId: String, pin: String): Boolean {
        if (!verifyParentPin(pin)) return false
        viewModelScope.launch {
            val result = repository.resetChildDailyStudyUsage(currentUid, childId)
            localState.update {
                it.copy(
                    snackbarMessage = result.fold(
                        onSuccess = { "Kuota belajar harian anak berhasil direset." },
                        onFailure = { err -> FirestoreErrorHandler.friendlyMessage(err) }
                    )
                )
            }
        }
        return true
    }

    // -------------------------------------------------------------------------
    // Self-Paced Video, Summary & Quiz Progress
    // -------------------------------------------------------------------------
    fun updateVideoProgress(child: ChildProfileDoc, chapterId: String, watchedSec: Int, completed: Boolean) {
        val state = uiState.value
        val childProgress = state.progressForChild(child.id)
        val existing = childProgress.firstOrNull { it.chapterId == chapterId }
        val prevUnlocked = IcourseDomainRules.evaluateBadges(childProgress, child.totalStars)
            .filter { it.unlocked }.map { it.id }.toSet()

        viewModelScope.launch {
            val result = repository.saveChapterProgressAndStars(
                uid = currentUid,
                child = child,
                chapterId = chapterId,
                existingProgress = existing,
                allChildProgress = childProgress,
                videoWatchedSec = watchedSec,
                markVideoCompleted = completed
            )
            result.onSuccess { addedStars ->
                if (completed && addedStars > 0) {
                    val projected = childProgress.filterNot { it.chapterId == chapterId } +
                        (existing?.copy(videoCompleted = true, videoWatchedSec = watchedSec)
                            ?: ChapterProgressDoc(childId = child.id, chapterId = chapterId, videoCompleted = true, videoWatchedSec = watchedSec))
                    val newlyUnlocked = IcourseDomainRules.evaluateBadges(projected, child.totalStars + addedStars)
                        .filter { it.unlocked && it.id !in prevUnlocked }
                    localState.update {
                        it.copy(
                            snackbarMessage = "Hebat! +$addedStars bintang dari video tutorial!",
                            newlyUnlockedBadges = newlyUnlocked
                        )
                    }
                }
            }
        }
    }

    fun markSummaryRead(child: ChildProfileDoc, chapterId: String) {
        val state = uiState.value
        val childProgress = state.progressForChild(child.id)
        val existing = childProgress.firstOrNull { it.chapterId == chapterId }
        if (existing?.summaryRead == true) return
        val prevUnlocked = IcourseDomainRules.evaluateBadges(childProgress, child.totalStars)
            .filter { it.unlocked }.map { it.id }.toSet()

        viewModelScope.launch {
            val result = repository.saveChapterProgressAndStars(
                uid = currentUid,
                child = child,
                chapterId = chapterId,
                existingProgress = existing,
                allChildProgress = childProgress,
                markSummaryRead = true
            )
            result.onSuccess { addedStars ->
                val projected = childProgress.filterNot { it.chapterId == chapterId } +
                    (existing?.copy(summaryRead = true)
                        ?: ChapterProgressDoc(childId = child.id, chapterId = chapterId, summaryRead = true))
                val newlyUnlocked = IcourseDomainRules.evaluateBadges(projected, child.totalStars + addedStars)
                    .filter { it.unlocked && it.id !in prevUnlocked }
                localState.update {
                    it.copy(
                        snackbarMessage = if (addedStars > 0) "Rangkuman selesai dibaca! +$addedStars bintang!" else "Rangkuman ditandai selesai.",
                        newlyUnlockedBadges = newlyUnlocked
                    )
                }
            }.onFailure { err ->
                localState.update { it.copy(snackbarMessage = FirestoreErrorHandler.friendlyMessage(err)) }
            }
        }
    }

    fun submitQuizResult(
        child: ChildProfileDoc,
        chapterId: String,
        correctCount: Int,
        totalQuestions: Int
    ) {
        if (totalQuestions <= 0) return
        val scorePercent = ((correctCount * 100) / totalQuestions).coerceIn(0, 100)
        val state = uiState.value
        val childProgress = state.progressForChild(child.id)
        val existing = childProgress.firstOrNull { it.chapterId == chapterId }
        val prevUnlocked = IcourseDomainRules.evaluateBadges(childProgress, child.totalStars)
            .filter { it.unlocked }.map { it.id }.toSet()

        viewModelScope.launch {
            localState.update { it.copy(isBusy = true) }
            val result = repository.saveChapterProgressAndStars(
                uid = currentUid,
                child = child,
                chapterId = chapterId,
                existingProgress = existing,
                allChildProgress = childProgress,
                quizScorePercent = scorePercent,
                quizCorrectCount = correctCount,
                quizTotalQuestions = totalQuestions
            )
            localState.update { current ->
                result.fold(
                    onSuccess = { addedStars ->
                        val projected = childProgress.filterNot { it.chapterId == chapterId } +
                            (existing?.copy(quizCompleted = true, bestQuizScore = maxOf(existing.bestQuizScore, scorePercent))
                                ?: ChapterProgressDoc(childId = child.id, chapterId = chapterId, quizCompleted = true, bestQuizScore = scorePercent))
                        val newlyUnlocked = IcourseDomainRules.evaluateBadges(projected, child.totalStars + addedStars)
                            .filter { it.unlocked && it.id !in prevUnlocked }
                        current.copy(
                            isBusy = false,
                            snackbarMessage = "Kuis selesai! Skor $scorePercent% (+$addedStars bintang).",
                            newlyUnlockedBadges = newlyUnlocked
                        )
                    },
                    onFailure = { err ->
                        current.copy(isBusy = false, snackbarMessage = FirestoreErrorHandler.friendlyMessage(err))
                    }
                )
            }
        }
    }

    // -------------------------------------------------------------------------
    // Subscriptions & Live Class Bookings
    // -------------------------------------------------------------------------
    fun subscribeChild(child: ChildProfileDoc, plan: SubscriptionPlanOption, voucher: VoucherDoc?) {
        viewModelScope.launch {
            localState.update { it.copy(isBusy = true) }
            val result = repository.purchaseSubscription(currentUid, child, plan, voucher)
            localState.update {
                it.copy(
                    isBusy = false,
                    snackbarMessage = result.fold(
                        onSuccess = { inv -> "Langganan ${plan.planName} aktif! Invoice: $inv" },
                        onFailure = { err -> FirestoreErrorHandler.friendlyMessage(err) }
                    )
                )
            }
        }
    }

    fun cancelSubscription(subId: String) {
        viewModelScope.launch {
            localState.update { it.copy(isBusy = true) }
            val result = repository.cancelSubscription(currentUid, subId)
            localState.update {
                it.copy(
                    isBusy = false,
                    snackbarMessage = result.fold(
                        onSuccess = { "Perpanjangan langganan dibatalkan." },
                        onFailure = { err -> FirestoreErrorHandler.friendlyMessage(err) }
                    )
                )
            }
        }
    }

    fun holdLiveClassSlot(
        child: ChildProfileDoc,
        session: ClassSessionDoc,
        recordingConsent: Boolean,
        onHeld: (bookingId: String) -> Unit
    ) {
        val activeBookings = uiState.value.bookings.filter {
            it.childId == child.id && it.status in listOf("HELD", "CONFIRMED", "RESCHEDULED")
        }
        val duplicateSession = activeBookings.any { it.sessionId == session.id }
        if (duplicateSession) {
            showMessage("${child.nickname} sudah terdaftar pada sesi kelas ini.")
            return
        }
        val scheduleConflict = activeBookings.any { existing ->
            kotlin.math.abs(existing.startEpochMs - session.startEpochMs) < 60L * 60L * 1000L
        }
        if (scheduleConflict) {
            showMessage("Jadwal bentrok! ${child.nickname} sudah memiliki kelas lain di jam yang berdekatan.")
            return
        }

        viewModelScope.launch {
            localState.update { it.copy(isBusy = true) }
            val result = repository.holdLiveClassSlot(currentUid, child, session, recordingConsent)
            result.fold(
                onSuccess = { bookingId ->
                    localState.update {
                        it.copy(
                            isBusy = false,
                            snackbarMessage = "Slot ditahan 15 menit. Selesaikan pembayaran untuk konfirmasi kelas."
                        )
                    }
                    onHeld(bookingId)
                },
                onFailure = { err ->
                    localState.update {
                        it.copy(isBusy = false, snackbarMessage = FirestoreErrorHandler.friendlyMessage(err))
                    }
                }
            )
        }
    }

    fun confirmBookingPayment(booking: BookingDoc, paymentGateway: String, voucher: VoucherDoc?) {
        viewModelScope.launch {
            localState.update { it.copy(isBusy = true) }
            val result = repository.confirmHeldBookingPayment(currentUid, booking, paymentGateway, voucher)
            localState.update {
                it.copy(
                    isBusy = false,
                    snackbarMessage = result.fold(
                        onSuccess = { inv -> "Pembayaran berhasil! Kelas terkonfirmasi ($inv). Pengingat H-1 & 1 jam aktif." },
                        onFailure = { err -> FirestoreErrorHandler.friendlyMessage(err) }
                    )
                )
            }
        }
    }

    fun cancelBooking(booking: BookingDoc) {
        val isHeld = booking.status == "HELD"
        if (!isHeld && !IcourseDomainRules.canRescheduleOrCancel(booking)) {
            showMessage("Pembatalan hanya dapat dilakukan maksimal 24 jam sebelum kelas dimulai.")
            return
        }
        val matchingInvoice = uiState.value.invoices.firstOrNull {
            it.referenceType == "BOOKING" && it.referenceId == booking.id
        }
        viewModelScope.launch {
            localState.update { it.copy(isBusy = true) }
            val result = repository.releaseOrCancelBooking(
                uid = currentUid,
                booking = booking,
                requestRefund = !isHeld,
                matchingInvoiceId = matchingInvoice?.id
            )
            localState.update {
                it.copy(
                    isBusy = false,
                    snackbarMessage = result.fold(
                        onSuccess = {
                            if (isHeld) "Penahanan slot dibatalkan dan kuota dikembalikan."
                            else "Kelas dibatalkan dan permohonan refund telah diajukan ke Admin."
                        },
                        onFailure = { err -> FirestoreErrorHandler.friendlyMessage(err) }
                    )
                )
            }
        }
    }

    fun toggleBookingReminders(bookingId: String, h1: Boolean, oneHour: Boolean) {
        viewModelScope.launch {
            repository.updateBookingReminders(bookingId, h1, oneHour)
        }
    }

    fun rateTeacher(bookingId: String, rating: Int, review: String) {
        viewModelScope.launch {
            localState.update { it.copy(isBusy = true) }
            val result = repository.submitTeacherRating(bookingId, rating, review)
            localState.update {
                it.copy(
                    isBusy = false,
                    snackbarMessage = result.fold(
                        onSuccess = { "Terima kasih! Penilaian guru berhasil dikirim." },
                        onFailure = { err -> FirestoreErrorHandler.friendlyMessage(err) }
                    )
                )
            }
        }
    }

    fun submitSafetyReport(category: String, description: String) {
        if (description.trim().length < 10) {
            showMessage("Mohon jelaskan laporan minimal 10 karakter agar tim iCourse dapat membantu cepat.")
            return
        }
        viewModelScope.launch {
            localState.update { it.copy(isBusy = true) }
            val result = repository.submitSafetyReport(currentUid, currentEmail, category, description)
            localState.update {
                it.copy(
                    isBusy = false,
                    snackbarMessage = result.fold(
                        onSuccess = { "Laporan berhasil dikirim ke tim keamanan iCourse." },
                        onFailure = { err -> FirestoreErrorHandler.friendlyMessage(err) }
                    )
                )
            }
        }
    }
}
