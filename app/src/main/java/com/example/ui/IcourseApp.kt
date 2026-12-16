package com.example.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChildCare
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.rounded.ChildCare
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.UserRole
import com.example.ui.components.ParentPinDialog
import com.example.ui.components.PdpLegalDocumentDialog
import com.example.ui.components.RoleSwitcherButton
import com.example.ui.components.RoleSwitcherDialog
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.ChildProfileEditorDialog
import com.example.ui.screens.OnboardingConsentScreen
import com.example.ui.screens.ParentAccountTab
import com.example.ui.screens.ParentChildrenTab
import com.example.ui.screens.ParentHomeTab
import com.example.ui.screens.ParentSafetyAndSupportTab
import com.example.ui.screens.StudentModeScreen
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
            PdpLegalDocumentDialog(onDismiss = viewModel::dismissLegalDialog)
        }
        return
    }

    val topTitle = when (state.activeRole) {
        UserRole.PARENT -> when (state.parentTab) {
            ParentTab.HOME -> "icourse"
            ParentTab.CHILDREN -> "Profil Anak"
            ParentTab.SAFETY -> "Keamanan & Bantuan"
            ParentTab.ACCOUNT -> "Akun Orang Tua"
        }
        UserRole.STUDENT -> "icourse Siswa"
        UserRole.TEACHER -> "Panel Guru"
        UserRole.ADMIN -> "Panel Admin"
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 700.dp && state.activeRole == UserRole.PARENT

        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = topTitle,
                            style = MaterialTheme.typography.titleLarge
                        )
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
                if (state.activeRole == UserRole.PARENT && !useNavRail) {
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
                            UserRole.PARENT -> when (state.parentTab) {
                                ParentTab.HOME -> ParentHomeTab(
                                    state = state,
                                    onSelectChild = viewModel::selectChild,
                                    onAddChild = viewModel::openAddChildEditor,
                                    onEnterStudentMode = viewModel::enterStudentModeForChild,
                                    onGoToChildrenTab = { viewModel.selectParentTab(ParentTab.CHILDREN) }
                                )
                                ParentTab.CHILDREN -> ParentChildrenTab(
                                    state = state,
                                    onAddChild = viewModel::openAddChildEditor,
                                    onEditChild = viewModel::openEditChildEditor,
                                    onDeleteChild = viewModel::deleteChild,
                                    onResetDailyLimit = viewModel::resetChildDailyLimitDirectly,
                                    onSimulateStudy = { childId -> viewModel.simulateStudySession(childId) },
                                    onEnterStudentMode = viewModel::enterStudentModeForChild
                                )
                                ParentTab.SAFETY -> ParentSafetyAndSupportTab(
                                    state = state,
                                    onOpenLegalDialog = viewModel::openLegalDialog,
                                    onToggleDefaultRecording = viewModel::updateDefaultRecordingConsent,
                                    onSubmitReport = viewModel::submitSafetyReport
                                )
                                ParentTab.ACCOUNT -> ParentAccountTab(
                                    state = state,
                                    onSaveAccount = viewModel::updateParentAccount,
                                    onUpdatePin = viewModel::updateParentPin,
                                    onOpenRoleSwitcher = viewModel::openRoleSwitcher
                                )
                            }
                            UserRole.STUDENT -> StudentModeScreen(
                                state = state,
                                onRequestExitToParent = { viewModel.requestRoleSwitch(UserRole.PARENT) },
                                onRequestUnlockLimit = viewModel::requestResetChildLimitWithPin,
                                onSimulateStudy = { childId -> viewModel.simulateStudySession(childId) }
                            )
                            UserRole.TEACHER -> TeacherPanelScreen(
                                state = state,
                                onBackToParent = { viewModel.requestRoleSwitch(UserRole.PARENT) }
                            )
                            UserRole.ADMIN -> AdminPanelScreen(
                                state = state,
                                onVerifyTeacher = viewModel::verifyTeacher,
                                onResolveReport = viewModel::resolveSafetyReport,
                                onToggleEducationLevel = viewModel::toggleEducationLevel,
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

    if (state.showLegalDialog) {
        PdpLegalDocumentDialog(onDismiss = viewModel::dismissLegalDialog)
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
