package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.ChildCare
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.VideoCall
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
import com.example.ui.components.BadgeUnlockedDialog
import com.example.ui.screens.OnboardingConsentScreen
import com.example.ui.screens.ParentAccountTab
import com.example.ui.screens.ParentChildrenTab
import com.example.ui.screens.ParentCommunityTab
import com.example.ui.screens.ParentHomeTab
import com.example.ui.screens.ParentLiveClassTab
import com.example.ui.screens.ParentSafetyAndSupportTab
import com.example.ui.screens.StudentModeScreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IcourseApp(
    viewModel: IcourseViewModel,
    onSignOut: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.snackbarMessage) {
        uiState.snackbarMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    if (uiState.newlyUnlockedBadges.isNotEmpty()) {
        BadgeUnlockedDialog(
            badges = uiState.newlyUnlockedBadges,
            onDismiss = viewModel::dismissUnlockedBadges
        )
    }

    if (!uiState.profileLoaded) {
        com.example.ui.components.IcourseSplashScreen(
            statusMessage = "Menyinkronkan data keluarga iCourse..."
        )
        return
    }

    val profile = uiState.userProfile
    if (profile == null || !profile.pdpAccepted) {
        OnboardingConsentScreen(
            googleEmail = viewModel.currentEmail,
            initialDisplayName = viewModel.currentDisplayName,
            isBusy = uiState.isBusy,
            onSubmitRegistration = { fullName, phone, tz, pin, recording ->
                viewModel.completeParentRegistration(fullName, phone, tz, pin, recording)
            },
            onSwitchGoogleAccount = onSignOut
        )
        return
    }

    // Kid-safe Student Mode (PIN-protected exit back to Parent Mode)
    val activeChild = uiState.activeChild
    if (uiState.activeMode == AppMode.STUDENT && activeChild != null) {
        StudentModeScreen(
            uiState = uiState,
            child = activeChild,
            viewModel = viewModel,
            snackbarHostState = snackbarHostState
        )
        return
    }

    BackHandler(enabled = uiState.activeParentTab == ParentTab.ACCOUNT) {
        viewModel.selectParentTab(ParentTab.HOME)
    }

    // Parent Shell (5 concise bottom tabs + TopAppBar Account button; NavigationRail on wide screens)
    val navItems = listOf(
        Triple(ParentTab.HOME, stringResource(R.string.nav_home), Icons.Rounded.Home),
        Triple(ParentTab.CLASSES, stringResource(R.string.nav_classes), Icons.Rounded.VideoCall),
        Triple(ParentTab.COMMUNITY, stringResource(R.string.nav_community), Icons.Rounded.Forum),
        Triple(ParentTab.CHILDREN, stringResource(R.string.nav_children), Icons.Rounded.ChildCare),
        Triple(ParentTab.SAFETY, stringResource(R.string.nav_safety), Icons.Rounded.Shield)
    )

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 840.dp

        val tabTitle = when (uiState.activeParentTab) {
            ParentTab.HOME -> "iCourse • Ika Course"
            ParentTab.CLASSES -> "Kelas Online & Tatap Muka"
            ParentTab.COMMUNITY -> "Komunitas & Pengumuman"
            ParentTab.CHILDREN -> "Profil Anak"
            ParentTab.SAFETY -> "Keamanan & Bantuan"
            ParentTab.ACCOUNT -> "Akun Orang Tua"
        }

        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        if (uiState.activeParentTab == ParentTab.HOME) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                com.example.ui.components.IcourseHorizontalLogo(height = 34.dp)
                                Text(
                                    text = "• ${profile.fullName}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                            }
                        } else {
                            Text(text = tabTitle, style = MaterialTheme.typography.titleLarge)
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = { viewModel.selectParentTab(ParentTab.ACCOUNT) },
                            modifier = Modifier.testTag("topbar_account_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AccountCircle,
                                contentDescription = stringResource(R.string.nav_account),
                                tint = if (uiState.activeParentTab == ParentTab.ACCOUNT) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    )
                )
            },
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useRail) {
                    NavigationBar {
                        navItems.forEach { (tab, label, icon) ->
                            NavigationBarItem(
                                selected = uiState.activeParentTab == tab,
                                onClick = { viewModel.selectParentTab(tab) },
                                icon = { Icon(icon, contentDescription = label) },
                                label = { Text(label, maxLines = 1) },
                                modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail {
                        (navItems + Triple(ParentTab.ACCOUNT, stringResource(R.string.nav_account), Icons.Rounded.AccountCircle)).forEach { (tab, label, icon) ->
                            NavigationRailItem(
                                selected = uiState.activeParentTab == tab,
                                onClick = { viewModel.selectParentTab(tab) },
                                icon = { Icon(icon, contentDescription = label) },
                                label = { Text(label) },
                                modifier = Modifier.testTag("nav_rail_${tab.name.lowercase()}")
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    when (uiState.activeParentTab) {
                        ParentTab.HOME -> ParentHomeTab(
                            uiState = uiState,
                            viewModel = viewModel
                        )
                        ParentTab.CLASSES -> ParentLiveClassTab(
                            uiState = uiState,
                            viewModel = viewModel
                        )
                        ParentTab.COMMUNITY -> ParentCommunityTab(
                            uiState = uiState,
                            viewModel = viewModel
                        )
                        ParentTab.CHILDREN -> ParentChildrenTab(
                            uiState = uiState,
                            viewModel = viewModel
                        )
                        ParentTab.SAFETY -> ParentSafetyAndSupportTab(
                            uiState = uiState,
                            viewModel = viewModel
                        )
                        ParentTab.ACCOUNT -> ParentAccountTab(
                            uiState = uiState,
                            viewModel = viewModel,
                            onSignOut = onSignOut
                        )
                    }
                }
            }
        }
    }
}
