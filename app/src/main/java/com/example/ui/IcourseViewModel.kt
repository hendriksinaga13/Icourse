package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.BookingEntity
import com.example.data.local.ChapterEntity
import com.example.data.local.ChildProfileEntity
import com.example.data.local.ClassSessionEntity
import com.example.data.local.ClassTypeEntity
import com.example.data.local.EducationLevelEntity
import com.example.data.local.FaqItemEntity
import com.example.data.local.GradeEntity
import com.example.data.local.ParentConsentEntity
import com.example.data.local.SafetyReportEntity
import com.example.data.local.SubjectEntity
import com.example.data.local.SubscriptionEntity
import com.example.data.local.SubscriptionPlanEntity
import com.example.data.local.TeacherProfileEntity
import com.example.data.local.TimezoneId
import com.example.data.local.UserEntity
import com.example.data.local.UserRole
import com.example.data.local.VoucherEntity
import com.example.data.repository.IcourseRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class ParentTab {
    HOME,
    CHILDREN,
    SAFETY,
    ACCOUNT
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
    val educationLevels: List<EducationLevelEntity> = emptyList(),
    val allGrades: List<GradeEntity> = emptyList(),
    val activeGrades: List<GradeEntity> = emptyList(),
    val subjects: List<SubjectEntity> = emptyList(),
    val chapters: List<ChapterEntity> = emptyList(),
    val quizCount: Int = 0,
    val teachers: List<TeacherProfileEntity> = emptyList(),
    val classTypes: List<ClassTypeEntity> = emptyList(),
    val sessions: List<ClassSessionEntity> = emptyList(),
    val bookings: List<BookingEntity> = emptyList(),
    val subscriptionPlans: List<SubscriptionPlanEntity> = emptyList(),
    val subscriptions: List<SubscriptionEntity> = emptyList(),
    val vouchers: List<VoucherEntity> = emptyList(),
    val faqs: List<FaqItemEntity> = emptyList(),
    val safetyReports: List<SafetyReportEntity> = emptyList(),
    val activeRole: UserRole = UserRole.PARENT,
    val parentTab: ParentTab = ParentTab.HOME,
    val selectedChildId: String? = null,
    val childEditor: ChildEditorState? = null,
    val showRoleSwitcher: Boolean = false,
    val showLegalDialog: Boolean = false,
    val pendingPinAction: PendingPinAction? = null,
    val pinError: String? = null,
    val snackbarMessage: String? = null
) {
    val selectedChild: ChildProfileEntity?
        get() = children.firstOrNull { it.id == selectedChildId } ?: children.firstOrNull()

    val isConsentAccepted: Boolean
        get() = consent?.pdpAccepted == true
}

private data class SessionUiControl(
    val isReady: Boolean = false,
    val activeRole: UserRole = UserRole.PARENT,
    val parentTab: ParentTab = ParentTab.HOME,
    val selectedChildId: String? = null,
    val childEditor: ChildEditorState? = null,
    val showRoleSwitcher: Boolean = false,
    val showLegalDialog: Boolean = false,
    val pendingPinAction: PendingPinAction? = null,
    val pinError: String? = null,
    val snackbarMessage: String? = null
)

private data class CoreBundle(
    val parent: UserEntity?,
    val consent: ParentConsentEntity?,
    val children: List<ChildProfileEntity>,
    val teachers: List<TeacherProfileEntity>
)

private data class CurriculumBundle(
    val levels: List<EducationLevelEntity>,
    val allGrades: List<GradeEntity>,
    val activeGrades: List<GradeEntity>,
    val subjects: List<SubjectEntity>,
    val chapters: List<ChapterEntity>,
    val quizCount: Int
)

private data class OperationsBundle(
    val classTypes: List<ClassTypeEntity>,
    val sessions: List<ClassSessionEntity>,
    val bookings: List<BookingEntity>,
    val plans: List<SubscriptionPlanEntity>,
    val subscriptions: List<SubscriptionEntity>,
    val vouchers: List<VoucherEntity>
)

private data class SupportBundle(
    val faqs: List<FaqItemEntity>,
    val reports: List<SafetyReportEntity>
)

class IcourseViewModel(private val repository: IcourseRepository) : ViewModel() {

    private val sessionControl = MutableStateFlow(SessionUiControl())

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            sessionControl.update { it.copy(isReady = true) }
        }
    }

    private val coreFlow = combine(
        repository.observeDemoParent(),
        repository.observeParentConsent(),
        repository.observeChildren(),
        repository.observeAllTeachers()
    ) { parent, consent, children, teachers ->
        CoreBundle(parent, consent, children, teachers)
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
            repository.observeQuizQuestionCount()
        ) { subjects, chapters, quizCount -> Triple(subjects, chapters, quizCount) }
    ) { first, second ->
        CurriculumBundle(
            levels = first.first,
            allGrades = first.second,
            activeGrades = first.third,
            subjects = second.first,
            chapters = second.second,
            quizCount = second.third
        )
    }

    private val operationsFlow = combine(
        combine(
            repository.observeClassTypes(),
            repository.observeAllSessions(),
            repository.observeParentBookings()
        ) { types, sessions, bookings -> Triple(types, sessions, bookings) },
        combine(
            repository.observeSubscriptionPlans(),
            repository.observeParentSubscriptions(),
            repository.observeActiveVouchers()
        ) { plans, subs, vouchers -> Triple(plans, subs, vouchers) }
    ) { first, second ->
        OperationsBundle(
            classTypes = first.first,
            sessions = first.second,
            bookings = first.third,
            plans = second.first,
            subscriptions = second.second,
            vouchers = second.third
        )
    }

    private val supportFlow = combine(
        repository.observeFaqItems(),
        repository.observeSafetyReports()
    ) { faqs, reports ->
        SupportBundle(faqs, reports)
    }

    val uiState: StateFlow<IcourseUiState> = combine(
        coreFlow,
        curriculumFlow,
        operationsFlow,
        supportFlow,
        sessionControl
    ) { core, curriculum, ops, support, ctrl ->
        IcourseUiState(
            isLoading = !ctrl.isReady || core.parent == null,
            parent = core.parent,
            consent = core.consent,
            children = core.children,
            educationLevels = curriculum.levels,
            allGrades = curriculum.allGrades,
            activeGrades = curriculum.activeGrades,
            subjects = curriculum.subjects,
            chapters = curriculum.chapters,
            quizCount = curriculum.quizCount,
            teachers = core.teachers,
            classTypes = ops.classTypes,
            sessions = ops.sessions,
            bookings = ops.bookings,
            subscriptionPlans = ops.plans,
            subscriptions = ops.subscriptions,
            vouchers = ops.vouchers,
            faqs = support.faqs,
            safetyReports = support.reports,
            activeRole = ctrl.activeRole,
            parentTab = ctrl.parentTab,
            selectedChildId = ctrl.selectedChildId ?: core.children.firstOrNull()?.id,
            childEditor = ctrl.childEditor,
            showRoleSwitcher = ctrl.showRoleSwitcher,
            showLegalDialog = ctrl.showLegalDialog,
            pendingPinAction = ctrl.pendingPinAction,
            pinError = ctrl.pinError,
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
        sessionControl.update { it.copy(parentTab = tab) }
    }

    fun selectChild(childId: String) {
        sessionControl.update { it.copy(selectedChildId = childId) }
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
            sessionControl.update { it.copy(activeRole = targetRole) }
        }
    }

    fun enterStudentModeForChild(childId: String) {
        sessionControl.update {
            it.copy(
                selectedChildId = childId,
                activeRole = UserRole.STUDENT,
                showRoleSwitcher = false
            )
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

    fun openLegalDialog() {
        sessionControl.update { it.copy(showLegalDialog = true) }
    }

    fun dismissLegalDialog() {
        sessionControl.update { it.copy(showLegalDialog = false) }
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

    fun submitSafetyReport(category: String, description: String, onSuccess: () -> Unit) {
        val role = sessionControl.value.activeRole
        viewModelScope.launch {
            val result = repository.submitSafetyReport(role, category, description)
            result.onSuccess {
                onSuccess()
                showSnackbar("Laporan keamanan terkirim ke tim Admin icourse.")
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
