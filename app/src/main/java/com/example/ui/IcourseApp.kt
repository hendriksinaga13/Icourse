package com.example.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.ChildCare
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.VideoCameraFront
import androidx.compose.material.icons.rounded.ChildCare
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.VideoCameraFront
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.legal.LegalDocumentTab
import com.example.data.local.UserRole
import com.example.ui.components.BadgeUnlockedDialog
import com.example.ui.components.ParentPinDialog
import com.example.ui.components.PdpLegalDocumentDialog
import com.example.ui.components.RoleSwitcherButton
import com.example.ui.components.RoleSwitcherDialog
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.ChildProfileEditorDialog
import com.example.ui.screens.LegalDocumentsScreen
import com.example.ui.screens.OnboardingConsentScreen
import com.example.ui.screens.ParentAccountTab
import com.example.ui.screens.ParentChildProgressScreen
import com.example.ui.screens.ParentChildrenTab
import com.example.ui.screens.ParentHelpAndSafetyTab
import com.example.ui.screens.ParentHomeTab
import com.example.ui.screens.ParentLiveCheckoutScreen
import com.example.ui.screens.ParentLiveClassesTab
import com.example.ui.screens.ParentSubscriptionScreen
import com.example.ui.screens.ParentTeacherDetailScreen
import com.example.ui.screens.StudentChapterLearningScreen
import com.example.ui.screens.StudentModeScreen
import com.example.ui.screens.StudentQuizScreen
import com.example.ui.screens.StudentSubjectChaptersScreen
import com.example.ui.screens.TeacherPanelScreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IcourseApp(
    viewModel: IcourseViewModel,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.snackbarMessage) {
        val message = state.snackbarMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        viewModel.clearSnackbar()
    }

    if (state.isLoading) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        return
    }

    // Gerbang Persetujuan Orang Tua (UU PDP) sebelum masuk ke aplikasi
    if (!state.isConsentAccepted) {
        Scaffold(
            modifier = modifier.fillMaxSize(),
            snackbarHost = { SnackbarHost(snackbarHostState) }
        ) { innerPadding ->
            OnboardingConsentScreen(
                onAcceptConsent = { recordingAllowed ->
                    viewModel.acceptPdpConsent(recordingAllowed)
                },
                onOpenLegalDocument = viewModel::openLegalDialog,
                modifier = Modifier.padding(innerPadding)
            )
        }
        if (state.showLegalDialog) {
            PdpLegalDocumentDialog(
                initialTab = state.legalDialogInitialTab,
                onDismiss = viewModel::dismissLegalDialog
            )
        }
        return
    }

    val isParentSubScreenOpen = state.activeRole == UserRole.PARENT && state.parentSubScreen != ParentSubScreen.None
    val isStudentSubScreenOpen = state.activeRole == UserRole.STUDENT && state.studentRoute != StudentRoute.Dashboard

    val topTitle = when (state.activeRole) {
        UserRole.PARENT -> when (state.parentSubScreen) {
            is ParentSubScreen.ChildProgress -> "Progres Belajar Anak"
            is ParentSubScreen.SubscriptionCenter -> "Langganan Belajar Mandiri"
            is ParentSubScreen.LiveCheckout -> "Checkout Kelas Live"
            is ParentSubScreen.TeacherDetail -> "Profil & Ulasan Guru"
            is ParentSubScreen.LegalDocuments -> "Syarat Layanan & Privasi UU PDP"
            ParentSubScreen.None -> when (state.parentTab) {
                ParentTab.HOME -> "icourse"
                ParentTab.CLASSES -> "Kelas Live Online"
                ParentTab.CHILDREN -> "Profil Anak"
                ParentTab.SAFETY -> "Keamanan & Bantuan"
                ParentTab.ACCOUNT -> "Akun Orang Tua"
            }
        }
        UserRole.STUDENT -> when (state.studentRoute) {
            StudentRoute.Dashboard -> "icourse Siswa"
            is StudentRoute.SubjectChapters -> "Daftar Bab"
            is StudentRoute.ChapterLearning -> "Belajar Mandiri"
            is StudentRoute.Quiz -> "Kuis Berpembahasan"
        }
        UserRole.TEACHER -> "Panel Guru"
        UserRole.ADMIN -> "Panel Admin"
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val showParentChrome = state.activeRole == UserRole.PARENT && !isParentSubScreenOpen
        val useNavRail = maxWidth >= 700.dp && showParentChrome

        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = topTitle,
                            style = MaterialTheme.typography.titleLarge
                        )
                    },
                    navigationIcon = {
                        if (isParentSubScreenOpen) {
                            IconButton(
                                onClick = viewModel::closeParentSubScreen,
                                modifier = Modifier.testTag("top_bar_back_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = stringResource(R.string.cd_back)
                                )
                            }
                        } else if (isStudentSubScreenOpen) {
                            IconButton(
                                onClick = viewModel::navigateStudentBack,
                                modifier = Modifier.testTag("top_bar_back_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = stringResource(R.string.cd_back)
                                )
                            }
                        }
                    },
                    actions = {
                        RoleSwitcherButton(
                            activeRole = state.activeRole,
                            onClick = viewModel::openRoleSwitcher,
                            modifier = Modifier.padding(end = 12.dp)
                        )
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                        titleContentColor = MaterialTheme.colorScheme.onBackground
                    )
                )
            },
            bottomBar = {
                if (showParentChrome && !useNavRail) {
                    ParentBottomNavBar(
                        selectedTab = state.parentTab,
                        onSelectTab = viewModel::selectParentTab
                    )
                }
            },
            snackbarHost = { SnackbarHost(snackbarHostState) }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavRail) {
                    ParentNavRail(
                        selectedTab = state.parentTab,
                        onSelectTab = viewModel::selectParentTab
                    )
                }
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Box(
                        modifier = Modifier
                            .widthIn(max = 760.dp)
                            .fillMaxSize()
                    ) {
                        when (state.activeRole) {
                            UserRole.PARENT -> when (val sub = state.parentSubScreen) {
                                is ParentSubScreen.ChildProgress -> ParentChildProgressScreen(
                                    state = state,
                                    initialChildId = sub.childId,
                                    onSelectChild = viewModel::selectChild,
                                    onOpenSubscription = { cid -> viewModel.openSubscriptionCenter(cid) },
                                    onBack = viewModel::closeParentSubScreen
                                )
                                is ParentSubScreen.SubscriptionCenter -> ParentSubscriptionScreen(
                                    state = state,
                                    initialChildId = sub.initialChildId,
                                    onSelectChild = viewModel::selectChild,
                                    onValidateVoucher = viewModel::validateVoucherPreview,
                                    onClearVoucher = viewModel::clearVoucherPreview,
                                    onPurchaseSubscription = viewModel::purchaseSubscription,
                                    onCancelSubscription = viewModel::cancelSubscription,
                                    onBack = viewModel::closeParentSubScreen
                                )
                                is ParentSubScreen.LiveCheckout -> ParentLiveCheckoutScreen(
                                    state = state,
                                    bookingId = sub.bookingId,
                                    onValidateVoucher = viewModel::validateVoucherPreview,
                                    onClearVoucher = viewModel::clearVoucherPreview,
                                    onCompletePayment = viewModel::completeLivePayment,
                                    onReleaseHold = viewModel::releaseHeldSlot,
                                    onHoldExpired = viewModel::refreshExpiredHolds,
                                    onBack = viewModel::closeParentSubScreen
                                )
                                is ParentSubScreen.TeacherDetail -> ParentTeacherDetailScreen(
                                    state = state,
                                    teacherId = sub.teacherId,
                                    onHoldSlot = viewModel::holdSlotAndOpenCheckout,
                                    onSubmitReport = { category, description, ref, onSuccess ->
                                        viewModel.submitSafetyReport(category, description, ref, onSuccess)
                                    },
                                    onBack = viewModel::closeParentSubScreen
                                )
                                is ParentSubScreen.LegalDocuments -> LegalDocumentsScreen(
                                    initialTab = sub.initialTab,
                                    onBack = viewModel::closeParentSubScreen
                                )
                                ParentSubScreen.None -> when (state.parentTab) {
                                    ParentTab.HOME -> ParentHomeTab(
                                        state = state,
                                        onSelectChild = viewModel::selectChild,
                                        onAddChild = viewModel::openAddChildEditor,
                                        onEnterStudentMode = viewModel::enterStudentModeForChild,
                                        onOpenChildProgress = viewModel::openChildProgress,
                                        onOpenSubscription = { cid -> viewModel.openSubscriptionCenter(cid) },
                                        onOpenLiveClassesTab = { viewModel.selectParentTab(ParentTab.CLASSES) },
                                        onOpenTeacherDetail = viewModel::openTeacherDetail,
                                        onGoToChildrenTab = { viewModel.selectParentTab(ParentTab.CHILDREN) }
                                    )
                                    ParentTab.CLASSES -> ParentLiveClassesTab(
                                        state = state,
                                        onSelectChild = viewModel::selectChild,
                                        onHoldSlot = viewModel::holdSlotAndOpenCheckout,
                                        onOpenCheckout = viewModel::openLiveCheckout,
                                        onReleaseHold = viewModel::releaseHeldSlot,
                                        onToggleReminders = viewModel::toggleBookingReminders,
                                        onReschedule = viewModel::rescheduleBooking,
                                        onCancelWithRefund = viewModel::cancelBookingWithRefund,
                                        onCompleteDemo = viewModel::markBookingCompletedForDemo,
                                        onSubmitReview = viewModel::submitTeacherReview,
                                        onOpenTeacherDetail = viewModel::openTeacherDetail,
                                        onRefreshExpiredHolds = viewModel::refreshExpiredHolds
                                    )
                                    ParentTab.CHILDREN -> ParentChildrenTab(
                                        state = state,
                                        onAddChild = viewModel::openAddChildEditor,
                                        onEditChild = viewModel::openEditChildEditor,
                                        onDeleteChild = viewModel::deleteChild,
                                        onResetDailyLimit = viewModel::resetChildDailyLimitDirectly,
                                        onSimulateStudy = { childId -> viewModel.simulateStudySession(childId) },
                                        onEnterStudentMode = viewModel::enterStudentModeForChild,
                                        onOpenChildProgress = viewModel::openChildProgress,
                                        onOpenSubscription = { cid -> viewModel.openSubscriptionCenter(cid) }
                                    )
                                    ParentTab.SAFETY -> ParentHelpAndSafetyTab(
                                        state = state,
                                        onOpenLegalDocuments = viewModel::openLegalDocumentsScreen,
                                        onAcknowledgeLatestLegal = viewModel::acknowledgeLatestLegalVersion,
                                        onToggleDefaultRecording = viewModel::updateDefaultRecordingConsent,
                                        onSubmitReport = viewModel::submitSafetyReport,
                                        onRequestDataExport = viewModel::generateParentDataExportSummary,
                                        onDismissDataExport = viewModel::dismissParentDataExportSummary,
                                        onSubmitDataPrivacyRequest = viewModel::submitDataPrivacyRequest,
                                        onShowInfo = viewModel::showInfoMessage
                                    )
                                    ParentTab.ACCOUNT -> ParentAccountTab(
                                        state = state,
                                        onSaveAccount = viewModel::updateParentAccount,
                                        onUpdatePin = viewModel::updateParentPin,
                                        onOpenHelpCenter = { viewModel.selectParentTab(ParentTab.SAFETY) },
                                        onOpenLegalDocuments = { viewModel.openLegalDocumentsScreen(LegalDocumentTab.SUMMARY) },
                                        onOpenRoleSwitcher = viewModel::openRoleSwitcher
                                    )
                                }
                            }
                            UserRole.STUDENT -> when (val route = state.studentRoute) {
                                StudentRoute.Dashboard -> StudentModeScreen(
                                    state = state,
                                    onOpenSubject = viewModel::openStudentSubject,
                                    onRequestExitToParent = { viewModel.requestRoleSwitch(UserRole.PARENT) },
                                    onRequestUnlockLimit = viewModel::requestResetChildLimitWithPin
                                )
                                is StudentRoute.SubjectChapters -> StudentSubjectChaptersScreen(
                                    state = state,
                                    subjectId = route.subjectId,
                                    onOpenChapter = viewModel::openStudentChapter,
                                    onBack = viewModel::navigateStudentBack
                                )
                                is StudentRoute.ChapterLearning -> StudentChapterLearningScreen(
                                    state = state,
                                    chapterId = route.chapterId,
                                    initialTab = route.initialTab,
                                    onRecordVideoProgress = viewModel::recordVideoProgress,
                                    onMarkSummaryRead = viewModel::markSummaryRead,
                                    onStartQuiz = viewModel::openStudentQuiz,
                                    onBack = viewModel::navigateStudentBack
                                )
                                is StudentRoute.Quiz -> StudentQuizScreen(
                                    state = state,
                                    chapterId = route.chapterId,
                                    onSubmitQuiz = viewModel::submitQuizAttempt,
                                    onClearOutcome = viewModel::clearLastQuizOutcome,
                                    onBackToChapter = viewModel::navigateStudentBack
                                )
                            }
                            UserRole.TEACHER -> TeacherPanelScreen(
                                state = state,
                                onSelectTeacher = viewModel::selectTeacher,
                                onSaveAvailabilitySlot = viewModel::saveTeacherAvailabilitySlot,
                                onDeleteAvailabilitySlot = viewModel::deleteTeacherAvailabilitySlot,
                                onCreateSession = viewModel::createLiveClassSessionByTeacher,
                                onMarkSessionUnavailable = viewModel::markSessionTeacherUnavailable,
                                onRecordAttendance = viewModel::recordSessionAttendance,
                                onCompleteSession = viewModel::completeClassSessionByTeacher,
                                onSaveStudentNote = viewModel::saveTeacherStudentNote,
                                onRequestPayout = viewModel::requestTeacherPayout,
                                onSubmitReport = viewModel::submitSafetyReport,
                                onOpenLegalDialog = { viewModel.openLegalDialog(LegalDocumentTab.TERMS) },
                                onShowInfo = viewModel::showInfoMessage,
                                onBackToParent = { viewModel.requestRoleSwitch(UserRole.PARENT) }
                            )
                            UserRole.ADMIN -> AdminPanelScreen(
                                state = state,
                                onVerifyTeacher = viewModel::verifyTeacher,
                                onProcessPayout = viewModel::processTeacherPayoutByAdmin,
                                onUpdateReportStatus = viewModel::updateSafetyReportStatus,
                                onProcessDataPrivacyRequest = viewModel::processDataPrivacyRequestByAdmin,
                                onSaveFaqItem = viewModel::saveFaqItemByAdmin,
                                onDeleteFaqItem = viewModel::deleteFaqItemByAdmin,
                                onToggleEducationLevel = viewModel::toggleEducationLevel,
                                onToggleGradeStatus = viewModel::toggleGradeStatus,
                                onCreateChapter = viewModel::createCurriculumChapterByAdmin,
                                onToggleChapterPublished = viewModel::toggleChapterPublishedByAdmin,
                                onAddQuizQuestion = viewModel::addQuizQuestionByAdmin,
                                onCreateOrUpdateVoucher = viewModel::createOrUpdateVoucherByAdmin,
                                onToggleVoucherStatus = viewModel::toggleVoucherByAdmin,
                                onBackToParent = { viewModel.requestRoleSwitch(UserRole.PARENT) }
                            )
                        }
                    }
                }
            }
        }
    }

    if (state.showRoleSwitcher) {
        RoleSwitcherDialog(
            currentRole = state.activeRole,
            onSelectRole = viewModel::requestRoleSwitch,
            onDismiss = viewModel::dismissRoleSwitcher
        )
    }

    state.childEditor?.let { editor ->
        ChildProfileEditorDialog(
            editor = editor,
            activeGrades = state.activeGrades,
            onUpdate = viewModel::updateChildEditor,
            onSave = viewModel::saveChildFromEditor,
            onDismiss = viewModel::dismissChildEditor
        )
    }

    if (state.pendingPinAction != null) {
        val subtitle = when (state.pendingPinAction) {
            is PendingPinAction.SwitchRole ->
                "Masukkan 4 digit PIN Orang Tua untuk keluar dari Mode Siswa (PIN demo: 1234)."
            is PendingPinAction.ResetChildLimit ->
                "Masukkan 4 digit PIN Orang Tua untuk mereset batas waktu belajar harian anak (PIN demo: 1234)."
            null -> ""
        }
        ParentPinDialog(
            subtitle = subtitle,
            errorMessage = state.pinError,
            onConfirmPin = viewModel::confirmParentPin,
            onDismiss = viewModel::dismissPinDialog
        )
    }

    if (state.newlyUnlockedBadges.isNotEmpty()) {
        BadgeUnlockedDialog(
            badges = state.newlyUnlockedBadges,
            onDismiss = viewModel::dismissUnlockedBadgesDialog
        )
    }

    if (state.showLegalDialog) {
        PdpLegalDocumentDialog(
            initialTab = state.legalDialogInitialTab,
            onDismiss = viewModel::dismissLegalDialog
        )
    }
}

@Composable
private fun ParentBottomNavBar(
    selectedTab: ParentTab,
    onSelectTab: (ParentTab) -> Unit
) {
    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
        val items = listOf(
            Triple(ParentTab.HOME, "Beranda", Icons.Rounded.Home to Icons.Outlined.Home),
            Triple(ParentTab.CLASSES, "Kelas", Icons.Rounded.VideoCameraFront to Icons.Outlined.VideoCameraFront),
            Triple(ParentTab.CHILDREN, "Anak", Icons.Rounded.ChildCare to Icons.Outlined.ChildCare),
            Triple(ParentTab.SAFETY, "Keamanan", Icons.Rounded.Shield to Icons.Outlined.Shield),
            Triple(ParentTab.ACCOUNT, "Akun", Icons.Rounded.Person to Icons.Outlined.Person)
        )
        items.forEach { (tab, label, icons) ->
            val selected = selectedTab == tab
            NavigationBarItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                icon = {
                    Icon(
                        imageVector = if (selected) icons.first else icons.second,
                        contentDescription = label
                    )
                },
                label = { Text(label) },
                modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
            )
        }
    }
}

@Composable
private fun ParentNavRail(
    selectedTab: ParentTab,
    onSelectTab: (ParentTab) -> Unit
) {
    NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
        val items = listOf(
            Triple(ParentTab.HOME, "Beranda", Icons.Rounded.Home to Icons.Outlined.Home),
            Triple(ParentTab.CLASSES, "Kelas", Icons.Rounded.VideoCameraFront to Icons.Outlined.VideoCameraFront),
            Triple(ParentTab.CHILDREN, "Anak", Icons.Rounded.ChildCare to Icons.Outlined.ChildCare),
            Triple(ParentTab.SAFETY, "Keamanan", Icons.Rounded.Shield to Icons.Outlined.Shield),
            Triple(ParentTab.ACCOUNT, "Akun", Icons.Rounded.Person to Icons.Outlined.Person)
        )
        items.forEach { (tab, label, icons) ->
            val selected = selectedTab == tab
            NavigationRailItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                icon = {
                    Icon(
                        imageVector = if (selected) icons.first else icons.second,
                        contentDescription = label
                    )
                },
                label = { Text(label) },
                modifier = Modifier.testTag("rail_tab_${tab.name.lowercase()}")
            )
        }
    }
}
