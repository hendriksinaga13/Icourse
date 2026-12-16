package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.legal.LegalDocumentTab
import com.example.data.legal.LegalDocumentsContent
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
import com.example.data.repository.IcourseRepository
import com.example.data.repository.QuizSubmissionOutcome
import com.example.data.repository.TeacherHonorSummary
import com.example.data.repository.VoucherValidationResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class ParentTab {
    HOME,
    CLASSES,
    CHILDREN,
    SAFETY,
    ACCOUNT
}

enum class ChapterLearningTab {
    VIDEO,
    SUMMARY,
    QUIZ
}

sealed interface StudentRoute {
    data object Dashboard : StudentRoute
    data class SubjectChapters(val subjectId: String) : StudentRoute
    data class ChapterLearning(
        val chapterId: String,
        val initialTab: ChapterLearningTab = ChapterLearningTab.VIDEO
    ) : StudentRoute
    data class Quiz(val chapterId: String) : StudentRoute
}

sealed interface ParentSubScreen {
    data object None : ParentSubScreen
    data class ChildProgress(val childId: String) : ParentSubScreen
    data class SubscriptionCenter(val initialChildId: String? = null) : ParentSubScreen
    data class LiveCheckout(val bookingId: String) : ParentSubScreen
    data class TeacherDetail(val teacherId: String) : ParentSubScreen
    data class LegalDocuments(val initialTab: LegalDocumentTab = LegalDocumentTab.SUMMARY) : ParentSubScreen
}

sealed interface PendingPinAction {
    data class SwitchRole(val targetRole: UserRole) : PendingPinAction
    data class ResetChildLimit(val childId: String) : PendingPinAction
}

data class ChildEditorState(
    val existingId: String? = null,
    val nickname: String = "",
    val gradeId: String = "SD_4",
    val avatarKey: String = "roket",
    val dailyLimitMinutes: Int = 60,
    val allowPrivateRecording: Boolean = true,
    val errorMessage: String? = null
)

data class IcourseUiState(
    val isLoading: Boolean = true,
    val parent: UserEntity? = null,
    val consent: ParentConsentEntity? = null,
    val children: List<ChildProfileEntity> = emptyList(),
    val allActiveChildren: List<ChildProfileEntity> = emptyList(),
    val educationLevels: List<EducationLevelEntity> = emptyList(),
    val allGrades: List<GradeEntity> = emptyList(),
    val activeGrades: List<GradeEntity> = emptyList(),
    val subjects: List<SubjectEntity> = emptyList(),
    val chapters: List<ChapterEntity> = emptyList(),
    val allChapters: List<ChapterEntity> = emptyList(),
    val quizQuestions: List<QuizQuestionEntity> = emptyList(),
    val quizCount: Int = 0,
    val chapterProgress: List<ChapterProgressEntity> = emptyList(),
    val quizAttempts: List<QuizAttemptEntity> = emptyList(),
    val badgeDefinitions: List<BadgeDefinitionEntity> = emptyList(),
    val childBadges: List<ChildBadgeEntity> = emptyList(),
    val teachers: List<TeacherProfileEntity> = emptyList(),
    val teacherReviews: List<TeacherReviewEntity> = emptyList(),
    val availabilitySlots: List<TeacherAvailabilitySlotEntity> = emptyList(),
    val sessionAttendances: List<SessionAttendanceEntity> = emptyList(),
    val teacherStudentNotes: List<TeacherStudentNoteEntity> = emptyList(),
    val teacherPayouts: List<TeacherPayoutEntity> = emptyList(),
    val classTypes: List<ClassTypeEntity> = emptyList(),
    val sessions: List<ClassSessionEntity> = emptyList(),
    val bookings: List<BookingEntity> = emptyList(),
    val allBookings: List<BookingEntity> = emptyList(),
    val paymentTransactions: List<PaymentTransactionEntity> = emptyList(),
    val allPaymentTransactions: List<PaymentTransactionEntity> = emptyList(),
    val subscriptionPlans: List<SubscriptionPlanEntity> = emptyList(),
    val subscriptions: List<SubscriptionEntity> = emptyList(),
    val allSubscriptions: List<SubscriptionEntity> = emptyList(),
    val vouchers: List<VoucherEntity> = emptyList(),
    val allVouchers: List<VoucherEntity> = emptyList(),
    val faqs: List<FaqItemEntity> = emptyList(),
    val safetyReports: List<SafetyReportEntity> = emptyList(),
    val dataPrivacyRequests: List<DataPrivacyRequestEntity> = emptyList(),
    val allDataPrivacyRequests: List<DataPrivacyRequestEntity> = emptyList(),
    val activeRole: UserRole = UserRole.PARENT,
    val parentTab: ParentTab = ParentTab.HOME,
    val parentSubScreen: ParentSubScreen = ParentSubScreen.None,
    val studentRoute: StudentRoute = StudentRoute.Dashboard,
    val selectedChildId: String? = null,
    val selectedTeacherId: String = SampleDataSeeder.DEMO_TEACHER_DIMAS_ID,
    val childEditor: ChildEditorState? = null,
    val showRoleSwitcher: Boolean = false,
    val showLegalDialog: Boolean = false,
    val legalDialogInitialTab: LegalDocumentTab = LegalDocumentTab.SUMMARY,
    val exportedPdpSummary: String? = null,
    val pendingPinAction: PendingPinAction? = null,
    val pinError: String? = null,
    val newlyUnlockedBadges: List<BadgeDefinitionEntity> = emptyList(),
    val lastQuizOutcome: QuizSubmissionOutcome? = null,
    val voucherPreview: VoucherValidationResult? = null,
    val voucherError: String? = null,
    val snackbarMessage: String? = null
) {
    val selectedChild: ChildProfileEntity?
        get() = children.firstOrNull { it.id == selectedChildId } ?: children.firstOrNull()

    val selectedTeacher: TeacherProfileEntity?
        get() = teachers.firstOrNull { it.id == selectedTeacherId } ?: teachers.firstOrNull()

    val isConsentAccepted: Boolean
        get() = consent?.pdpAccepted == true

    val hasPendingLegalUpdate: Boolean
        get() = consent != null && (
            consent.termsVersion != LegalDocumentsContent.TERMS_VERSION ||
                consent.privacyVersion != LegalDocumentsContent.PRIVACY_VERSION
            )

    fun activeSubscriptionFor(childId: String): SubscriptionEntity? {
        val now = System.currentTimeMillis()
        return subscriptions.firstOrNull {
            it.childId == childId && it.status == "ACTIVE" && it.endEpochMs > now
        }
    }

    fun hasActiveSubscription(childId: String): Boolean = activeSubscriptionFor(childId) != null

    fun canAccessChapter(childId: String, chapter: ChapterEntity): Boolean =
        chapter.isFreePreview || hasActiveSubscription(childId)

    fun progressFor(childId: String, chapterId: String): ChapterProgressEntity? =
        chapterProgress.firstOrNull { it.childId == childId && it.chapterId == chapterId }

    fun unlockedBadgeIdsFor(childId: String): Set<String> =
        childBadges.filter { it.childId == childId }.map { it.badgeId }.toSet()

    fun paymentForBooking(bookingId: String): PaymentTransactionEntity? =
        paymentTransactions.firstOrNull { it.bookingId == bookingId }

    fun reviewForBooking(bookingId: String): TeacherReviewEntity? =
        teacherReviews.firstOrNull { it.bookingId == bookingId }

    fun notesForChild(childId: String): List<TeacherStudentNoteEntity> =
        teacherStudentNotes.filter { it.childId == childId }.sortedByDescending { it.createdAtMs }

    fun attendanceForBooking(bookingId: String): SessionAttendanceEntity? =
        sessionAttendances.firstOrNull { it.bookingId == bookingId }

    fun honorSummaryFor(teacherId: String): TeacherHonorSummary {
        val teacher = teachers.firstOrNull { it.id == teacherId }
        val rate = teacher?.hourlyRateIdr ?: 0
        val teacherSessions = sessions.filter { it.teacherId == teacherId }
        val completedSessions = teacherSessions.filter { it.status == "COMPLETED" && it.bookedCount > 0 }
        val upcomingSessions = teacherSessions.filter { it.status in listOf("OPEN", "FULL") && it.bookedCount > 0 }
        val totalEarned = completedSessions.size * rate
        val teacherPayouts = teacherPayouts.filter { it.teacherId == teacherId }
        val paidOut = teacherPayouts.filter { it.status == "PAID" }.sumOf { it.amountIdr }
        val pending = teacherPayouts.filter { it.status == "PENDING" }.sumOf { it.amountIdr }
        return TeacherHonorSummary(
            completedSessionsCount = completedSessions.size,
            totalEarnedIdr = totalEarned,
            paidOutIdr = paidOut,
            pendingPayoutIdr = pending,
            availableToWithdrawIdr = (totalEarned - paidOut - pending).coerceAtLeast(0),
            upcomingEstimatedIdr = upcomingSessions.size * rate
        )
    }
}

private data class SessionUiControl(
    val isReady: Boolean = false,
    val activeRole: UserRole = UserRole.PARENT,
    val parentTab: ParentTab = ParentTab.HOME,
    val parentSubScreen: ParentSubScreen = ParentSubScreen.None,
    val studentRoute: StudentRoute = StudentRoute.Dashboard,
    val selectedChildId: String? = null,
    val selectedTeacherId: String = SampleDataSeeder.DEMO_TEACHER_DIMAS_ID,
    val childEditor: ChildEditorState? = null,
    val showRoleSwitcher: Boolean = false,
    val showLegalDialog: Boolean = false,
    val legalDialogInitialTab: LegalDocumentTab = LegalDocumentTab.SUMMARY,
    val exportedPdpSummary: String? = null,
    val pendingPinAction: PendingPinAction? = null,
    val pinError: String? = null,
    val newlyUnlockedBadges: List<BadgeDefinitionEntity> = emptyList(),
    val lastQuizOutcome: QuizSubmissionOutcome? = null,
    val voucherPreview: VoucherValidationResult? = null,
    val voucherError: String? = null,
    val snackbarMessage: String? = null
)

private data class CoreBundle(
    val parent: UserEntity?,
    val consent: ParentConsentEntity?,
    val children: List<ChildProfileEntity>,
    val allActiveChildren: List<ChildProfileEntity>,
    val teachers: List<TeacherProfileEntity>
)

private data class CurriculumBundle(
    val levels: List<EducationLevelEntity>,
    val allGrades: List<GradeEntity>,
    val activeGrades: List<GradeEntity>,
    val subjects: List<SubjectEntity>,
    val chapters: List<ChapterEntity>,
    val allChapters: List<ChapterEntity>,
    val quizQuestions: List<QuizQuestionEntity>,
    val quizCount: Int
)

private data class LearningProgressBundle(
    val chapterProgress: List<ChapterProgressEntity>,
    val quizAttempts: List<QuizAttemptEntity>,
    val badgeDefinitions: List<BadgeDefinitionEntity>,
    val childBadges: List<ChildBadgeEntity>
)

private data class OperationsBundle(
    val classTypes: List<ClassTypeEntity>,
    val sessions: List<ClassSessionEntity>,
    val bookings: List<BookingEntity>,
    val allBookings: List<BookingEntity>,
    val paymentTransactions: List<PaymentTransactionEntity>,
    val allPaymentTransactions: List<PaymentTransactionEntity>,
    val teacherReviews: List<TeacherReviewEntity>,
    val plans: List<SubscriptionPlanEntity>,
    val subscriptions: List<SubscriptionEntity>,
    val allSubscriptions: List<SubscriptionEntity>,
    val vouchers: List<VoucherEntity>,
    val allVouchers: List<VoucherEntity>
)

private data class TeacherOpsBundle(
    val availabilitySlots: List<TeacherAvailabilitySlotEntity>,
    val sessionAttendances: List<SessionAttendanceEntity>,
    val teacherStudentNotes: List<TeacherStudentNoteEntity>,
    val teacherPayouts: List<TeacherPayoutEntity>
)

private data class SupportBundle(
    val faqs: List<FaqItemEntity>,
    val reports: List<SafetyReportEntity>,
    val privacyRequests: List<DataPrivacyRequestEntity>,
    val allPrivacyRequests: List<DataPrivacyRequestEntity>
)

class IcourseViewModel(private val repository: IcourseRepository) : ViewModel() {

    private val sessionControl = MutableStateFlow(SessionUiControl())

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            repository.expireHeldBookings()
            sessionControl.update { it.copy(isReady = true) }
        }
    }

    private val coreFlow = combine(
        repository.observeDemoParent(),
        repository.observeParentConsent(),
        repository.observeChildren(),
        repository.observeAllActiveChildren(),
        repository.observeAllTeachers()
    ) { parent, consent, children, allActiveChildren, teachers ->
        CoreBundle(parent, consent, children, allActiveChildren, teachers)
    }

    private val curriculumFlow = combine(
        combine(
            repository.observeEducationLevels(),
            repository.observeAllGrades(),
            repository.observeActiveGrades()
        ) { levels, allGrades, activeGrades -> Triple(levels, allGrades, activeGrades) },
        combine(
            repository.observeActiveSubjects(),
            repository.observePublishedChapters(),
            repository.observeAllChapters(),
            repository.observeAllQuizQuestions(),
            repository.observeQuizQuestionCount()
        ) { subjects, chapters, allChapters, quizQuestions, quizCount ->
            CurriculumSecondPart(subjects, chapters, allChapters, quizQuestions, quizCount)
        }
    ) { first, second ->
        CurriculumBundle(
            levels = first.first,
            allGrades = first.second,
            activeGrades = first.third,
            subjects = second.subjects,
            chapters = second.chapters,
            allChapters = second.allChapters,
            quizQuestions = second.quizQuestions,
            quizCount = second.quizCount
        )
    }

    private data class CurriculumSecondPart(
        val subjects: List<SubjectEntity>,
        val chapters: List<ChapterEntity>,
        val allChapters: List<ChapterEntity>,
        val quizQuestions: List<QuizQuestionEntity>,
        val quizCount: Int
    )

    private val learningProgressFlow = combine(
        repository.observeAllChapterProgress(),
        repository.observeAllQuizAttempts(),
        repository.observeBadgeDefinitions(),
        repository.observeAllChildBadges()
    ) { progress, attempts, badges, childBadges ->
        LearningProgressBundle(progress, attempts, badges, childBadges)
    }

    private data class LiveOpsPart(
        val classTypes: List<ClassTypeEntity>,
        val sessions: List<ClassSessionEntity>,
        val bookings: List<BookingEntity>,
        val allBookings: List<BookingEntity>,
        val paymentTransactions: List<PaymentTransactionEntity>,
        val allPaymentTransactions: List<PaymentTransactionEntity>,
        val teacherReviews: List<TeacherReviewEntity>
    )

    private data class BillingPart(
        val plans: List<SubscriptionPlanEntity>,
        val subscriptions: List<SubscriptionEntity>,
        val allSubscriptions: List<SubscriptionEntity>,
        val vouchers: List<VoucherEntity>,
        val allVouchers: List<VoucherEntity>
    )

    private val operationsFlow = combine(
        combine(
            combine(
                repository.observeClassTypes(),
                repository.observeAllSessions(),
                repository.observeParentBookings(),
                repository.observeAllBookings()
            ) { types, sessions, bookings, allBookings ->
                listOf(types, sessions, bookings, allBookings)
            },
            combine(
                repository.observeParentPaymentTransactions(),
                repository.observeAllPaymentTransactions(),
                repository.observeAllTeacherReviews()
            ) { payments, allPayments, reviews ->
                Triple(payments, allPayments, reviews)
            }
        ) { left, right ->
            @Suppress("UNCHECKED_CAST")
            LiveOpsPart(
                classTypes = left[0] as List<ClassTypeEntity>,
                sessions = left[1] as List<ClassSessionEntity>,
                bookings = left[2] as List<BookingEntity>,
                allBookings = left[3] as List<BookingEntity>,
                paymentTransactions = right.first,
                allPaymentTransactions = right.second,
                teacherReviews = right.third
            )
        },
        combine(
            repository.observeSubscriptionPlans(),
            repository.observeParentSubscriptions(),
            repository.observeAllSubscriptions(),
            repository.observeActiveVouchers(),
            repository.observeAllVouchers()
        ) { plans, subs, allSubs, vouchers, allVouchers ->
            BillingPart(plans, subs, allSubs, vouchers, allVouchers)
        }
    ) { first, second ->
        OperationsBundle(
            classTypes = first.classTypes,
            sessions = first.sessions,
            bookings = first.bookings,
            allBookings = first.allBookings,
            paymentTransactions = first.paymentTransactions,
            allPaymentTransactions = first.allPaymentTransactions,
            teacherReviews = first.teacherReviews,
            plans = second.plans,
            subscriptions = second.subscriptions,
            allSubscriptions = second.allSubscriptions,
            vouchers = second.vouchers,
            allVouchers = second.allVouchers
        )
    }

    private val teacherOpsFlow = combine(
        repository.observeAllAvailabilitySlots(),
        repository.observeAllAttendances(),
        repository.observeAllTeacherStudentNotes(),
        repository.observeAllTeacherPayouts()
    ) { slots, attendances, notes, payouts ->
        TeacherOpsBundle(slots, attendances, notes, payouts)
    }

    private val supportFlow = combine(
        repository.observeFaqItems(),
        repository.observeSafetyReports(),
        repository.observeParentDataPrivacyRequests(),
        repository.observeAllDataPrivacyRequests()
    ) { faqs, reports, privacyRequests, allPrivacyRequests ->
        SupportBundle(faqs, reports, privacyRequests, allPrivacyRequests)
    }

    val uiState: StateFlow<IcourseUiState> = combine(
        combine(coreFlow, curriculumFlow, learningProgressFlow) { core, curriculum, learning ->
            Triple(core, curriculum, learning)
        },
        combine(operationsFlow, teacherOpsFlow, supportFlow, sessionControl) { ops, teacherOps, support, ctrl ->
            listOf(ops, teacherOps, support, ctrl)
        }
    ) { left, right ->
        val (core, curriculum, learning) = left
        val ops = right[0] as OperationsBundle
        val teacherOps = right[1] as TeacherOpsBundle
        val support = right[2] as SupportBundle
        val ctrl = right[3] as SessionUiControl
        IcourseUiState(
            isLoading = !ctrl.isReady || core.parent == null,
            parent = core.parent,
            consent = core.consent,
            children = core.children,
            allActiveChildren = core.allActiveChildren,
            educationLevels = curriculum.levels,
            allGrades = curriculum.allGrades,
            activeGrades = curriculum.activeGrades,
            subjects = curriculum.subjects,
            chapters = curriculum.chapters,
            allChapters = curriculum.allChapters,
            quizQuestions = curriculum.quizQuestions,
            quizCount = curriculum.quizCount,
            chapterProgress = learning.chapterProgress,
            quizAttempts = learning.quizAttempts,
            badgeDefinitions = learning.badgeDefinitions,
            childBadges = learning.childBadges,
            teachers = core.teachers,
            teacherReviews = ops.teacherReviews,
            availabilitySlots = teacherOps.availabilitySlots,
            sessionAttendances = teacherOps.sessionAttendances,
            teacherStudentNotes = teacherOps.teacherStudentNotes,
            teacherPayouts = teacherOps.teacherPayouts,
            classTypes = ops.classTypes,
            sessions = ops.sessions,
            bookings = ops.bookings,
            allBookings = ops.allBookings,
            paymentTransactions = ops.paymentTransactions,
            allPaymentTransactions = ops.allPaymentTransactions,
            subscriptionPlans = ops.plans,
            subscriptions = ops.subscriptions,
            allSubscriptions = ops.allSubscriptions,
            vouchers = ops.vouchers,
            allVouchers = ops.allVouchers,
            faqs = support.faqs,
            safetyReports = support.reports,
            dataPrivacyRequests = support.privacyRequests,
            allDataPrivacyRequests = support.allPrivacyRequests,
            activeRole = ctrl.activeRole,
            parentTab = ctrl.parentTab,
            parentSubScreen = ctrl.parentSubScreen,
            studentRoute = ctrl.studentRoute,
            selectedChildId = ctrl.selectedChildId ?: core.children.firstOrNull()?.id,
            selectedTeacherId = ctrl.selectedTeacherId,
            childEditor = ctrl.childEditor,
            showRoleSwitcher = ctrl.showRoleSwitcher,
            showLegalDialog = ctrl.showLegalDialog,
            legalDialogInitialTab = ctrl.legalDialogInitialTab,
            exportedPdpSummary = ctrl.exportedPdpSummary,
            pendingPinAction = ctrl.pendingPinAction,
            pinError = ctrl.pinError,
            newlyUnlockedBadges = ctrl.newlyUnlockedBadges,
            lastQuizOutcome = ctrl.lastQuizOutcome,
            voucherPreview = ctrl.voucherPreview,
            voucherError = ctrl.voucherError,
            snackbarMessage = ctrl.snackbarMessage
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = IcourseUiState()
    )

    fun acceptPdpConsent(defaultRecordingConsent: Boolean) {
        viewModelScope.launch {
            repository.acceptParentConsent(defaultRecordingConsent)
            showSnackbar("Persetujuan UU PDP tersimpan. Selamat datang di icourse!")
        }
    }

    fun updateDefaultRecordingConsent(allowed: Boolean) {
        viewModelScope.launch {
            repository.updateDefaultRecordingConsent(allowed)
            showSnackbar(
                if (allowed) "Izin rekaman kelas privat default diaktifkan."
                else "Izin rekaman kelas privat default dinonaktifkan."
            )
        }
    }

    fun selectParentTab(tab: ParentTab) {
        sessionControl.update { it.copy(parentTab = tab, parentSubScreen = ParentSubScreen.None) }
    }

    fun selectChild(childId: String) {
        sessionControl.update { it.copy(selectedChildId = childId) }
    }

    fun openChildProgress(childId: String) {
        sessionControl.update {
            it.copy(
                selectedChildId = childId,
                parentSubScreen = ParentSubScreen.ChildProgress(childId)
            )
        }
    }

    fun openSubscriptionCenter(childId: String? = null) {
        sessionControl.update {
            it.copy(
                selectedChildId = childId ?: it.selectedChildId,
                parentSubScreen = ParentSubScreen.SubscriptionCenter(childId),
                voucherPreview = null,
                voucherError = null
            )
        }
    }

    fun closeParentSubScreen() {
        sessionControl.update {
            it.copy(
                parentSubScreen = ParentSubScreen.None,
                voucherPreview = null,
                voucherError = null
            )
        }
    }

    fun openRoleSwitcher() {
        sessionControl.update { it.copy(showRoleSwitcher = true) }
    }

    fun dismissRoleSwitcher() {
        sessionControl.update { it.copy(showRoleSwitcher = false) }
    }

    fun requestRoleSwitch(targetRole: UserRole) {
        val current = sessionControl.value.activeRole
        sessionControl.update { it.copy(showRoleSwitcher = false) }
        if (current == targetRole) return
        if (current == UserRole.STUDENT && targetRole != UserRole.STUDENT) {
            sessionControl.update {
                it.copy(
                    pendingPinAction = PendingPinAction.SwitchRole(targetRole),
                    pinError = null
                )
            }
        } else {
            sessionControl.update {
                it.copy(
                    activeRole = targetRole,
                    studentRoute = StudentRoute.Dashboard,
                    parentSubScreen = ParentSubScreen.None,
                    lastQuizOutcome = null
                )
            }
        }
    }

    fun enterStudentModeForChild(childId: String) {
        sessionControl.update {
            it.copy(
                selectedChildId = childId,
                activeRole = UserRole.STUDENT,
                studentRoute = StudentRoute.Dashboard,
                parentSubScreen = ParentSubScreen.None,
                lastQuizOutcome = null,
                showRoleSwitcher = false
            )
        }
    }

    // --- Navigasi Belajar Mandiri Mode Siswa ---

    fun openStudentSubject(subjectId: String) {
        sessionControl.update {
            it.copy(studentRoute = StudentRoute.SubjectChapters(subjectId), lastQuizOutcome = null)
        }
    }

    fun openStudentChapter(chapterId: String, initialTab: ChapterLearningTab = ChapterLearningTab.VIDEO) {
        sessionControl.update {
            it.copy(
                studentRoute = StudentRoute.ChapterLearning(chapterId, initialTab),
                lastQuizOutcome = null
            )
        }
    }

    fun openStudentQuiz(chapterId: String) {
        sessionControl.update {
            it.copy(studentRoute = StudentRoute.Quiz(chapterId), lastQuizOutcome = null)
        }
    }

    fun navigateStudentBack() {
        val currentRoute = sessionControl.value.studentRoute
        val chapters = uiState.value.chapters
        val nextRoute = when (currentRoute) {
            is StudentRoute.Dashboard -> StudentRoute.Dashboard
            is StudentRoute.SubjectChapters -> StudentRoute.Dashboard
            is StudentRoute.ChapterLearning -> {
                val chapter = chapters.firstOrNull { it.id == currentRoute.chapterId }
                if (chapter != null) StudentRoute.SubjectChapters(chapter.subjectId)
                else StudentRoute.Dashboard
            }
            is StudentRoute.Quiz -> {
                StudentRoute.ChapterLearning(currentRoute.chapterId, ChapterLearningTab.QUIZ)
            }
        }
        sessionControl.update { it.copy(studentRoute = nextRoute, lastQuizOutcome = null) }
    }

    // --- Aksi Belajar Mandiri (Video, Rangkuman, Kuis Berpembahasan) ---

    fun recordVideoProgress(childId: String, chapterId: String, watchedSec: Int, completed: Boolean) {
        viewModelScope.launch {
            val outcome = repository.recordVideoProgress(childId, chapterId, watchedSec, completed)
            if (completed) {
                val msg = if (outcome.starsAwarded > 0) {
                    "Video selesai! Kamu dapat +${outcome.starsAwarded} bintang!"
                } else {
                    "Video ditonton ulang dengan baik!"
                }
                sessionControl.update {
                    it.copy(
                        newlyUnlockedBadges = if (outcome.newlyUnlockedBadges.isNotEmpty()) {
                            outcome.newlyUnlockedBadges
                        } else it.newlyUnlockedBadges,
                        snackbarMessage = msg
                    )
                }
            }
        }
    }

    fun markSummaryRead(childId: String, chapterId: String) {
        viewModelScope.launch {
            val outcome = repository.markSummaryRead(childId, chapterId)
            val msg = if (outcome.starsAwarded > 0) {
                "Rangkuman selesai dibaca! Kamu dapat +${outcome.starsAwarded} bintang!"
            } else {
                "Rangkuman sudah ditandai dibaca."
            }
            sessionControl.update {
                it.copy(
                    newlyUnlockedBadges = if (outcome.newlyUnlockedBadges.isNotEmpty()) {
                        outcome.newlyUnlockedBadges
                    } else it.newlyUnlockedBadges,
                    snackbarMessage = msg
                )
            }
        }
    }

    fun submitQuizAttempt(childId: String, chapterId: String, selectedAnswers: Map<String, Int>) {
        viewModelScope.launch {
            val result = repository.submitQuizAttempt(childId, chapterId, selectedAnswers)
            result.onSuccess { outcome ->
                sessionControl.update {
                    it.copy(
                        lastQuizOutcome = outcome,
                        newlyUnlockedBadges = if (outcome.newlyUnlockedBadges.isNotEmpty()) {
                            outcome.newlyUnlockedBadges
                        } else it.newlyUnlockedBadges,
                        snackbarMessage = if (outcome.attempt.starsEarned > 0) {
                            "Kuis selesai! Skor ${outcome.attempt.scorePercent}% (+${outcome.attempt.starsEarned} ★)"
                        } else {
                            "Kuis selesai! Skor ${outcome.attempt.scorePercent}%"
                        }
                    )
                }
            }.onFailure { err ->
                showSnackbar(err.message ?: "Gagal menyimpan hasil kuis.")
            }
        }
    }

    fun clearLastQuizOutcome() {
        sessionControl.update { it.copy(lastQuizOutcome = null) }
    }

    fun dismissUnlockedBadgesDialog() {
        sessionControl.update { it.copy(newlyUnlockedBadges = emptyList()) }
    }

    // --- Langganan Bulanan / Semester & Voucher (Khusus Orang Tua) ---

    fun validateVoucherPreview(rawCode: String, planPriceIdr: Int) {
        viewModelScope.launch {
            val result = repository.validateVoucher(rawCode, planPriceIdr)
            result.onSuccess { validated ->
                sessionControl.update {
                    it.copy(
                        voucherPreview = validated,
                        voucherError = null,
                        snackbarMessage = "Voucher ${validated.voucher.code} berhasil diterapkan!"
                    )
                }
            }.onFailure { err ->
                sessionControl.update {
                    it.copy(
                        voucherPreview = null,
                        voucherError = err.message ?: "Kode voucher tidak valid."
                    )
                }
            }
        }
    }

    fun clearVoucherPreview() {
        sessionControl.update { it.copy(voucherPreview = null, voucherError = null) }
    }

    fun purchaseSubscription(childId: String, planId: String, voucherCode: String?) {
        viewModelScope.launch {
            val result = repository.activateSubscription(childId, planId, voucherCode)
            result.onSuccess {
                val planName = uiState.value.subscriptionPlans.firstOrNull { it.id == planId }?.name ?: planId
                val childName = uiState.value.children.firstOrNull { it.id == childId }?.nickname ?: "Anak"
                sessionControl.update {
                    it.copy(
                        voucherPreview = null,
                        voucherError = null,
                        snackbarMessage = "Langganan $planName untuk $childName aktif via Google Play Billing!"
                    )
                }
            }.onFailure { err ->
                showSnackbar(err.message ?: "Gagal mengaktifkan langganan.")
            }
        }
    }

    fun cancelSubscription(subscriptionId: String) {
        viewModelScope.launch {
            repository.cancelSubscription(subscriptionId)
            showSnackbar("Langganan telah dibatalkan.")
        }
    }

    // --- Tahap 3: Kelas Live Online, Hold 15 Menit, Checkout Midtrans/Xendit, 24 Jam, Ulasan ---

    fun openTeacherDetail(teacherId: String) {
        sessionControl.update {
            it.copy(parentSubScreen = ParentSubScreen.TeacherDetail(teacherId))
        }
    }

    fun openLiveCheckout(bookingId: String) {
        sessionControl.update {
            it.copy(
                parentSubScreen = ParentSubScreen.LiveCheckout(bookingId),
                voucherPreview = null,
                voucherError = null
            )
        }
    }

    fun refreshExpiredHolds() {
        viewModelScope.launch {
            val expiredCount = repository.expireHeldBookings()
            if (expiredCount > 0) {
                val activeSub = sessionControl.value.parentSubScreen
                if (activeSub is ParentSubScreen.LiveCheckout) {
                    sessionControl.update {
                        it.copy(
                            parentSubScreen = ParentSubScreen.None,
                            voucherPreview = null,
                            voucherError = null,
                            snackbarMessage = "Waktu tahan slot 15 menit telah habis dan kursi dilepas kembali."
                        )
                    }
                }
            }
        }
    }

    fun holdSlotAndOpenCheckout(childId: String, sessionId: String) {
        val child = uiState.value.children.firstOrNull { it.id == childId }
        val defaultRecording = child?.allowPrivateRecording
            ?: uiState.value.consent?.defaultPrivateRecordingConsent
            ?: true
        viewModelScope.launch {
            val result = repository.holdClassSlot(childId, sessionId, defaultRecording)
            result.onSuccess { booking ->
                sessionControl.update {
                    it.copy(
                        parentSubScreen = ParentSubScreen.LiveCheckout(booking.id),
                        voucherPreview = null,
                        voucherError = null,
                        snackbarMessage = "Slot ditahan selama 15 menit! Selesaikan pembayaran sebelum waktu habis."
                    )
                }
            }.onFailure { err ->
                showSnackbar(err.message ?: "Gagal menahan slot kelas.")
            }
        }
    }

    fun releaseHeldSlot(bookingId: String) {
        viewModelScope.launch {
            val result = repository.releaseHeldBooking(bookingId)
            result.onSuccess {
                sessionControl.update {
                    it.copy(
                        parentSubScreen = ParentSubScreen.None,
                        voucherPreview = null,
                        voucherError = null,
                        snackbarMessage = "Slot kelas dilepas dan tersedia kembali."
                    )
                }
            }.onFailure { err ->
                showSnackbar(err.message ?: "Gagal melepas slot.")
            }
        }
    }

    fun completeLivePayment(
        bookingId: String,
        gateway: String,
        paymentMethod: String,
        voucherCode: String?,
        recordingConsent: Boolean
    ) {
        viewModelScope.launch {
            val result = repository.confirmBookingPayment(
                bookingId = bookingId,
                gateway = gateway,
                paymentMethod = paymentMethod,
                voucherCode = voucherCode,
                recordingConsent = recordingConsent
            )
            result.onSuccess { tx ->
                sessionControl.update {
                    it.copy(
                        parentTab = ParentTab.CLASSES,
                        parentSubScreen = ParentSubScreen.None,
                        voucherPreview = null,
                        voucherError = null,
                        snackbarMessage = "Pembayaran ${tx.gateway} (${tx.paymentMethod}) berhasil! Pengingat H-1 & 1 jam aktif."
                    )
                }
            }.onFailure { err ->
                showSnackbar(err.message ?: "Pembayaran gagal diproses.")
            }
        }
    }

    fun toggleBookingReminders(bookingId: String, reminderH1: Boolean, reminder1h: Boolean) {
        viewModelScope.launch {
            repository.updateBookingReminders(bookingId, reminderH1, reminder1h)
            showSnackbar("Pengaturan pengingat kelas diperbarui.")
        }
    }

    fun rescheduleBooking(bookingId: String, newSessionId: String, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            val result = repository.rescheduleBooking(bookingId, newSessionId)
            result.onSuccess {
                onSuccess()
                showSnackbar("Jadwal kelas berhasil diubah!")
            }.onFailure { err ->
                showSnackbar(err.message ?: "Gagal mengubah jadwal kelas.")
            }
        }
    }

    fun cancelBookingWithRefund(bookingId: String, reason: String, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            val result = repository.cancelBookingWithRefund(bookingId, reason)
            result.onSuccess {
                onSuccess()
                showSnackbar("Pesanan dibatalkan. Refund penuh 100% telah dicatat.")
            }.onFailure { err ->
                showSnackbar(err.message ?: "Gagal membatalkan pesanan.")
            }
        }
    }

    fun markBookingCompletedForDemo(bookingId: String) {
        viewModelScope.launch {
            repository.markBookingCompletedForDemo(bookingId)
            showSnackbar("Sesi ditandai selesai. Anda kini dapat memberi rating & ulasan guru.")
        }
    }

    fun submitTeacherReview(
        bookingId: String,
        rating: Int,
        comment: String,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            val result = repository.submitTeacherReview(bookingId, rating, comment)
            result.onSuccess {
                onSuccess()
                showSnackbar("Terima kasih! Ulasan dan rating guru telah tersimpan.")
            }.onFailure { err ->
                showSnackbar(err.message ?: "Gagal mengirim ulasan.")
            }
        }
    }

    fun requestResetChildLimitWithPin(childId: String) {
        sessionControl.update {
            it.copy(
                pendingPinAction = PendingPinAction.ResetChildLimit(childId),
                pinError = null
            )
        }
    }

    fun confirmParentPin(pin: String) {
        val action = sessionControl.value.pendingPinAction ?: return
        viewModelScope.launch {
            val isValid = repository.verifyParentPin(pin)
            if (!isValid) {
                sessionControl.update { it.copy(pinError = "PIN Orang Tua salah. Coba lagi (default: 1234).") }
                return@launch
            }
            when (action) {
                is PendingPinAction.SwitchRole -> {
                    sessionControl.update {
                        it.copy(
                            activeRole = action.targetRole,
                            studentRoute = StudentRoute.Dashboard,
                            lastQuizOutcome = null,
                            pendingPinAction = null,
                            pinError = null
                        )
                    }
                }
                is PendingPinAction.ResetChildLimit -> {
                    repository.resetChildDailyLimit(action.childId)
                    sessionControl.update {
                        it.copy(
                            pendingPinAction = null,
                            pinError = null,
                            snackbarMessage = "Waktu belajar harian anak berhasil direset."
                        )
                    }
                }
            }
        }
    }

    fun dismissPinDialog() {
        sessionControl.update { it.copy(pendingPinAction = null, pinError = null) }
    }

    fun openLegalDialog(tab: LegalDocumentTab = LegalDocumentTab.SUMMARY) {
        sessionControl.update { it.copy(showLegalDialog = true, legalDialogInitialTab = tab) }
    }

    fun dismissLegalDialog() {
        sessionControl.update { it.copy(showLegalDialog = false) }
    }

    fun openLegalDocumentsScreen(tab: LegalDocumentTab = LegalDocumentTab.SUMMARY) {
        sessionControl.update {
            it.copy(parentSubScreen = ParentSubScreen.LegalDocuments(tab))
        }
    }

    fun acknowledgeLatestLegalVersion() {
        viewModelScope.launch {
            repository.acknowledgeLatestLegalVersion()
            showSnackbar("Persetujuan versi terbaru (${LegalDocumentsContent.PRIVACY_VERSION}) tersimpan.")
        }
    }

    fun openAddChildEditor() {
        val defaultRecording = uiState.value.consent?.defaultPrivateRecordingConsent ?: true
        val defaultGrade = uiState.value.activeGrades.firstOrNull()?.id ?: "SD_4"
        sessionControl.update {
            it.copy(
                childEditor = ChildEditorState(
                    gradeId = defaultGrade,
                    allowPrivateRecording = defaultRecording
                )
            )
        }
    }

    fun openEditChildEditor(child: ChildProfileEntity) {
        sessionControl.update {
            it.copy(
                childEditor = ChildEditorState(
                    existingId = child.id,
                    nickname = child.nickname,
                    gradeId = child.gradeId,
                    avatarKey = child.avatarKey,
                    dailyLimitMinutes = child.dailyLimitMinutes,
                    allowPrivateRecording = child.allowPrivateRecording
                )
            )
        }
    }

    fun updateChildEditor(transform: (ChildEditorState) -> ChildEditorState) {
        sessionControl.update { current ->
            val editor = current.childEditor ?: return@update current
            current.copy(childEditor = transform(editor).copy(errorMessage = null))
        }
    }

    fun dismissChildEditor() {
        sessionControl.update { it.copy(childEditor = null) }
    }

    fun saveChildFromEditor() {
        val editor = sessionControl.value.childEditor ?: return
        viewModelScope.launch {
            val result = repository.saveChildProfile(
                existingId = editor.existingId,
                nickname = editor.nickname,
                gradeId = editor.gradeId,
                avatarKey = editor.avatarKey,
                dailyLimitMinutes = editor.dailyLimitMinutes,
                allowPrivateRecording = editor.allowPrivateRecording
            )
            result.onSuccess { saved ->
                sessionControl.update {
                    it.copy(
                        childEditor = null,
                        selectedChildId = saved.id,
                        snackbarMessage = "Profil anak ${saved.nickname} berhasil disimpan."
                    )
                }
            }.onFailure { err ->
                sessionControl.update { current ->
                    current.copy(childEditor = current.childEditor?.copy(errorMessage = err.message))
                }
            }
        }
    }

    fun deleteChild(child: ChildProfileEntity) {
        viewModelScope.launch {
            repository.deleteChildProfile(child.id)
            showSnackbar("Profil ${child.nickname} telah dinonaktifkan.")
        }
    }

    fun simulateStudySession(childId: String, minutes: Int = 15, stars: Int = 10) {
        viewModelScope.launch {
            repository.recordChildStudySession(childId, minutes, stars)
            showSnackbar("Progres belajar dicatat (+$minutes menit, +$stars bintang).")
        }
    }

    fun resetChildDailyLimitDirectly(childId: String) {
        viewModelScope.launch {
            repository.resetChildDailyLimit(childId)
            showSnackbar("Kuota waktu belajar harian direset ke 0 menit.")
        }
    }

    fun updateParentAccount(
        fullName: String,
        email: String,
        phone: String,
        timezone: TimezoneId
    ) {
        viewModelScope.launch {
            val result = repository.updateParentAccount(fullName, email, phone, timezone)
            result.onSuccess {
                showSnackbar("Data akun orang tua berhasil diperbarui.")
            }.onFailure { err ->
                showSnackbar(err.message ?: "Gagal memperbarui akun.")
            }
        }
    }

    fun updateParentPin(currentPin: String, newPin: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            val result = repository.updateParentPin(currentPin, newPin)
            result.onSuccess {
                onSuccess()
                showSnackbar("PIN Orang Tua berhasil diubah.")
            }.onFailure { err ->
                showSnackbar(err.message ?: "Gagal mengubah PIN.")
            }
        }
    }

    fun submitSafetyReport(
        category: String,
        description: String,
        targetReference: String? = null,
        onSuccess: (ticketCode: String) -> Unit = {}
    ) {
        val role = sessionControl.value.activeRole
        val teacherUserId = if (role == UserRole.TEACHER) uiState.value.selectedTeacher?.userId else null
        viewModelScope.launch {
            val result = repository.submitSafetyReport(
                reporterRole = role,
                category = category,
                description = description,
                targetReference = targetReference,
                reporterUserId = teacherUserId
            )
            result.onSuccess { report ->
                onSuccess(report.ticketCode)
                showSnackbar("Laporan terkirim (${report.ticketCode}) dengan prioritas ${report.priority}.")
            }.onFailure { err ->
                showSnackbar(err.message ?: "Gagal mengirim laporan.")
            }
        }
    }

    fun verifyTeacher(teacherId: String, approve: Boolean) {
        viewModelScope.launch {
            repository.verifyTeacherByAdmin(teacherId, approve)
            showSnackbar(
                if (approve) "Guru berhasil diverifikasi (Identitas & Latar Belakang)."
                else "Pengajuan verifikasi guru ditolak."
            )
        }
    }

    fun resolveSafetyReport(reportId: String) {
        viewModelScope.launch {
            repository.updateSafetyReportStatus(reportId, "SELESAI")
            showSnackbar("Status laporan diperbarui menjadi SELESAI.")
        }
    }

    fun toggleEducationLevel(levelId: String, active: Boolean) {
        viewModelScope.launch {
            repository.toggleEducationLevel(levelId, active)
            showSnackbar("Status jenjang $levelId diperbarui.")
        }
    }

    // --- Tahap 4: Aksi Panel Guru & Panel Admin ---

    fun selectTeacher(teacherId: String) {
        sessionControl.update { it.copy(selectedTeacherId = teacherId) }
    }

    fun saveTeacherAvailabilitySlot(
        existingId: String?,
        teacherId: String,
        dayOfWeek: Int,
        startTimeHHmm: String,
        endTimeHHmm: String,
        isActive: Boolean,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            val result = repository.saveTeacherAvailabilitySlot(
                existingId, teacherId, dayOfWeek, startTimeHHmm, endTimeHHmm, isActive
            )
            result.onSuccess {
                onSuccess()
                showSnackbar("Slot ketersediaan jam mengajar tersimpan.")
            }.onFailure { err ->
                showSnackbar(err.message ?: "Gagal menyimpan slot ketersediaan.")
            }
        }
    }

    fun deleteTeacherAvailabilitySlot(slotId: String) {
        viewModelScope.launch {
            repository.deleteTeacherAvailabilitySlot(slotId)
            showSnackbar("Slot ketersediaan dihapus.")
        }
    }

    fun createLiveClassSessionByTeacher(
        teacherId: String,
        classTypeId: String,
        gradeId: String,
        subjectId: String,
        title: String,
        startEpochMs: Long,
        meetingProvider: String,
        meetingUrl: String,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            val result = repository.createLiveClassSession(
                teacherId, classTypeId, gradeId, subjectId, title, startEpochMs, meetingProvider, meetingUrl
            )
            result.onSuccess { session ->
                onSuccess()
                showSnackbar("Jadwal '${session.title}' dibuka di katalog Orang Tua.")
            }.onFailure { err ->
                showSnackbar(err.message ?: "Gagal membuat sesi kelas.")
            }
        }
    }

    fun markSessionTeacherUnavailable(sessionId: String, teacherId: String) {
        viewModelScope.launch {
            val result = repository.markSessionTeacherUnavailable(sessionId, teacherId)
            result.onSuccess {
                showSnackbar("Sesi ditandai Guru Berhalangan. Orang tua dapat reschedule gratis / refund penuh.")
            }.onFailure { err ->
                showSnackbar(err.message ?: "Gagal mengubah status sesi.")
            }
        }
    }

    fun recordSessionAttendance(sessionId: String, bookingId: String, status: String) {
        viewModelScope.launch {
            val result = repository.recordSessionAttendance(sessionId, bookingId, status)
            result.onSuccess {
                showSnackbar("Kehadiran dicatat: $status")
            }.onFailure { err ->
                showSnackbar(err.message ?: "Gagal mencatat kehadiran.")
            }
        }
    }

    fun completeClassSessionByTeacher(sessionId: String, teacherId: String) {
        viewModelScope.launch {
            val result = repository.completeClassSessionByTeacher(sessionId, teacherId)
            result.onSuccess {
                showSnackbar("Sesi ditandai SELESAI. Honor guru telah ditambahkan ke rekap.")
            }.onFailure { err ->
                showSnackbar(err.message ?: "Gagal menyelesaikan sesi.")
            }
        }
    }

    fun saveTeacherStudentNote(
        sessionId: String,
        teacherId: String,
        childId: String,
        summaryNote: String,
        nextStepNote: String,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            val result = repository.saveTeacherStudentNote(sessionId, teacherId, childId, summaryNote, nextStepNote)
            result.onSuccess {
                onSuccess()
                showSnackbar("Catatan perkembangan terkirim khusus ke Dasbor Orang Tua.")
            }.onFailure { err ->
                showSnackbar(err.message ?: "Gagal menyimpan catatan.")
            }
        }
    }

    fun requestTeacherPayout(teacherId: String, bankChannel: String, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            val result = repository.requestTeacherPayout(teacherId, bankChannel)
            result.onSuccess { payout ->
                onSuccess()
                showSnackbar("Pengajuan pencairan honor Rp ${payout.amountIdr} dikirim ke Admin.")
            }.onFailure { err ->
                showSnackbar(err.message ?: "Gagal mengajukan pencairan honor.")
            }
        }
    }

    fun processTeacherPayoutByAdmin(payoutId: String, approve: Boolean) {
        viewModelScope.launch {
            val result = repository.processTeacherPayoutByAdmin(payoutId, approve)
            result.onSuccess {
                showSnackbar(
                    if (approve) "Pencairan honor disetujui & ditandai PAID."
                    else "Pengajuan pencairan honor ditolak."
                )
            }.onFailure { err ->
                showSnackbar(err.message ?: "Gagal memproses pencairan honor.")
            }
        }
    }

    fun updateSafetyReportStatus(
        reportId: String,
        newStatus: String,
        adminResponseNote: String? = null
    ) {
        viewModelScope.launch {
            val result = repository.updateSafetyReportStatus(reportId, newStatus, adminResponseNote)
            result.onSuccess { updated ->
                showSnackbar("Laporan ${updated.ticketCode.ifBlank { reportId }} diperbarui menjadi $newStatus.")
            }.onFailure { err ->
                showSnackbar(err.message ?: "Gagal memperbarui laporan.")
            }
        }
    }

    // --- Tahap 5: Pusat Bantuan, CMS FAQ Admin, & Portal Hak Subjek Data UU PDP ---

    fun saveFaqItemByAdmin(
        existingId: String?,
        category: String,
        question: String,
        answer: String,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            val result = repository.saveFaqItem(existingId, category, question, answer)
            result.onSuccess {
                onSuccess()
                showSnackbar("FAQ berhasil disimpan ke Pusat Bantuan.")
            }.onFailure { err ->
                showSnackbar(err.message ?: "Gagal menyimpan FAQ.")
            }
        }
    }

    fun deleteFaqItemByAdmin(faqId: String) {
        viewModelScope.launch {
            repository.deleteFaqItem(faqId)
            showSnackbar("FAQ dihapus dari Pusat Bantuan.")
        }
    }

    fun submitDataPrivacyRequest(
        requestType: String,
        targetChildId: String?,
        notes: String,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            val result = repository.submitDataPrivacyRequest(requestType, targetChildId, notes)
            result.onSuccess { req ->
                onSuccess()
                showSnackbar(
                    if (req.status == "SELESAI") "Permintaan UU PDP langsung diproses (${req.requestType})."
                    else "Permintaan hak subjek data UU PDP terkirim ke PPDP / Admin."
                )
            }.onFailure { err ->
                showSnackbar(err.message ?: "Gagal mengajukan hak subjek data.")
            }
        }
    }

    fun processDataPrivacyRequestByAdmin(
        requestId: String,
        newStatus: String,
        responseNote: String?
    ) {
        viewModelScope.launch {
            val result = repository.processDataPrivacyRequestByAdmin(requestId, newStatus, responseNote)
            result.onSuccess { updated ->
                showSnackbar("Permintaan UU PDP ${updated.requestType} diperbarui menjadi $newStatus.")
            }.onFailure { err ->
                showSnackbar(err.message ?: "Gagal memproses permintaan UU PDP.")
            }
        }
    }

    fun generateParentDataExportSummary() {
        viewModelScope.launch {
            val summary = repository.buildParentDataExportSummary()
            sessionControl.update { it.copy(exportedPdpSummary = summary) }
        }
    }

    fun dismissParentDataExportSummary() {
        sessionControl.update { it.copy(exportedPdpSummary = null) }
    }

    fun showInfoMessage(message: String) {
        showSnackbar(message)
    }

    fun toggleGradeStatus(gradeId: String, isActive: Boolean) {
        viewModelScope.launch {
            repository.toggleGradeStatus(gradeId, isActive)
            showSnackbar("Status kelas $gradeId diperbarui.")
        }
    }

    fun createCurriculumChapterByAdmin(
        gradeId: String,
        subjectId: String,
        orderIndex: Int,
        title: String,
        description: String,
        videoStreamId: String,
        videoDurationSec: Int,
        summaryContent: String,
        isFreePreview: Boolean,
        isPublished: Boolean,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            val result = repository.createCurriculumChapter(
                gradeId, subjectId, orderIndex, title, description, videoStreamId, videoDurationSec, summaryContent, isFreePreview, isPublished
            )
            result.onSuccess { ch ->
                onSuccess()
                showSnackbar("Bab '${ch.title}' berhasil ditambahkan ke kurikulum.")
            }.onFailure { err ->
                showSnackbar(err.message ?: "Gagal menambah bab.")
            }
        }
    }

    fun toggleChapterPublishedByAdmin(chapterId: String, isPublished: Boolean) {
        viewModelScope.launch {
            repository.toggleChapterPublished(chapterId, isPublished)
            showSnackbar(if (isPublished) "Bab dipublikasikan ke Mode Siswa." else "Bab disembunyikan dari Mode Siswa.")
        }
    }

    fun addQuizQuestionByAdmin(
        chapterId: String,
        questionText: String,
        optionA: String,
        optionB: String,
        optionC: String,
        optionD: String,
        correctIndex: Int,
        explanationText: String,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            val result = repository.addQuizQuestionToChapter(
                chapterId, questionText, optionA, optionB, optionC, optionD, correctIndex, explanationText
            )
            result.onSuccess {
                onSuccess()
                showSnackbar("Soal kuis berpembahasan berhasil ditambahkan.")
            }.onFailure { err ->
                showSnackbar(err.message ?: "Gagal menambah soal.")
            }
        }
    }

    fun createOrUpdateVoucherByAdmin(
        code: String,
        discountType: String,
        discountValue: Int,
        minTransactionIdr: Int,
        quota: Int,
        validDays: Int,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            val result = repository.createOrUpdateVoucher(
                code, discountType, discountValue, minTransactionIdr, quota, validDays, isActive = true
            )
            result.onSuccess { v ->
                onSuccess()
                showSnackbar("Voucher ${v.code} berhasil disimpan.")
            }.onFailure { err ->
                showSnackbar(err.message ?: "Gagal menyimpan voucher.")
            }
        }
    }

    fun toggleVoucherByAdmin(code: String, isActive: Boolean) {
        viewModelScope.launch {
            repository.toggleVoucherStatus(code, isActive)
            showSnackbar("Voucher $code ${if (isActive) "diaktifkan" else "dinonaktifkan"}.")
        }
    }

    fun clearSnackbar() {
        sessionControl.update { it.copy(snackbarMessage = null) }
    }

    private fun showSnackbar(message: String) {
        sessionControl.update { it.copy(snackbarMessage = message) }
    }

    class Factory(private val repository: IcourseRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return IcourseViewModel(repository) as T
        }
    }
}
