package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.CardMembership
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.VideoCall
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.remote.ChildProfileDoc
import com.example.data.remote.GradeDoc
import com.example.ui.IcourseUiState
import com.example.ui.IcourseViewModel
import com.example.ui.ParentTab
import com.example.ui.components.ChildAvatarBadge
import com.example.ui.components.ChildAvatarOptions
import com.example.ui.components.MetricPill
import com.example.ui.components.ParentPinDialog
import com.example.ui.components.StudyLimitProgressBar
import com.example.ui.components.formatRupiahIdr
import com.example.ui.theme.CoralOrangeContainer
import com.example.ui.theme.CoralOrangeSecondary
import com.example.ui.theme.DangerRed
import com.example.ui.theme.LeafGreenContainer
import com.example.ui.theme.LeafGreenSuccess
import com.example.ui.theme.SkyBlueContainer
import com.example.ui.theme.SkyBluePrimary
import com.example.ui.theme.SunnyGoldContainer

private val DefaultFallbackGrades = listOf(
    GradeDoc(id = "SD_4", levelId = "SD", name = "SD Kelas 4", gradeNumber = 4, active = true),
    GradeDoc(id = "SD_5", levelId = "SD", name = "SD Kelas 5", gradeNumber = 5, active = true),
    GradeDoc(id = "SD_6", levelId = "SD", name = "SD Kelas 6", gradeNumber = 6, active = true)
)

@Composable
fun ParentHomeTab(
    uiState: IcourseUiState,
    viewModel: IcourseViewModel
) {
    var showProgressModal by remember { mutableStateOf(false) }
    var showWeeklyReportModal by remember { mutableStateOf(false) }
    var showSubscriptionModal by remember { mutableStateOf(false) }
    var showAddChildDialog by remember { mutableStateOf(false) }

    val availableGrades = uiState.grades.ifEmpty { DefaultFallbackGrades }
    val activeChild = uiState.activeChild

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Hero Learning Banner
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column {
                        Image(
                            painter = painterResource(id = R.drawable.img_hero_learning_1797387040836),
                            contentDescription = stringResource(R.string.cd_hero_banner),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                        )
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Belajar Mandiri & Kelas Live iCourse",
                                style = MaterialTheme.typography.titleLarge
                            )
                            Text(
                                text = "Pantau perkembangan anak, atur waktu layar harian, dan mulai sesi belajar yang cerah tanpa iklan.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Active Child Selector & Launch Student Mode
            item {
                if (activeChild == null) {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = SkyBlueContainer.copy(alpha = 0.6f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Tambahkan Profil Anak Pertama",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "Cukup masukkan nama panggilan, kelas, dan batas waktu belajar harian sesuai prinsip minimasi data UU PDP.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Button(
                                onClick = { showAddChildDialog = true },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("home_add_first_child_button")
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Buat Profil Anak")
                            }
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        if (uiState.children.size > 1) {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(uiState.children, key = { it.id }) { child ->
                                    FilterChip(
                                        selected = child.id == activeChild.id,
                                        onClick = { viewModel.selectChild(child.id) },
                                        label = { Text(child.nickname) },
                                        modifier = Modifier.testTag("home_select_child_${child.id}")
                                    )
                                }
                            }
                        }

                        val gradeLabel = availableGrades.firstOrNull { it.id == activeChild.gradeId }?.name
                            ?: activeChild.gradeId.replace("_", " ")
                        val isSubscribed = uiState.hasActiveSubscription(activeChild.id)

                        Card(
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    ChildAvatarBadge(avatarKey = activeChild.avatarKey, size = 56.dp)
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(activeChild.nickname, style = MaterialTheme.typography.titleLarge)
                                        Text(
                                            text = "$gradeLabel • ${if (isSubscribed) "Langganan Aktif" else "Coba Gratis Bab 1"}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (isSubscribed) LeafGreenSuccess else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    MetricPill(
                                        label = "Bintang",
                                        value = "${activeChild.totalStars}",
                                        containerColor = SunnyGoldContainer,
                                        contentColor = Color(0xFF5A3D00),
                                        modifier = Modifier.weight(1f)
                                    )
                                    MetricPill(
                                        label = "Lencana",
                                        value = "${activeChild.badgesCount}",
                                        containerColor = LeafGreenContainer,
                                        contentColor = LeafGreenSuccess,
                                        modifier = Modifier.weight(1f)
                                    )
                                }

                                StudyLimitProgressBar(
                                    usedMinutes = uiState.dailyUsedToday(activeChild),
                                    limitMinutes = activeChild.dailyLimitMinutes
                                )

                                Button(
                                    onClick = { viewModel.enterStudentMode(activeChild.id) },
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(54.dp)
                                        .testTag("enter_student_mode_button")
                                ) {
                                    Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Masuk Mode Siswa (${activeChild.nickname})",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Quick Actions Grid
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    QuickActionCard(
                        icon = Icons.Rounded.Assessment,
                        title = "Laporan Belajar",
                        subtitle = "Progres video & kuis",
                        containerColor = SkyBlueContainer,
                        tint = SkyBluePrimary,
                        onClick = { showProgressModal = true },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_action_progress")
                    )
                    QuickActionCard(
                        icon = Icons.Rounded.CardMembership,
                        title = "Langganan",
                        subtitle = "Bulanan & Semester",
                        containerColor = CoralOrangeContainer,
                        tint = CoralOrangeSecondary,
                        onClick = { showSubscriptionModal = true },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_action_subscription")
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    QuickActionCard(
                        icon = Icons.Rounded.EmojiEvents,
                        title = "Rapor & Sertifikat",
                        subtitle = "Rapor mingguan & lulus",
                        containerColor = SunnyGoldContainer,
                        tint = Color(0xFF8A5A00),
                        onClick = { showWeeklyReportModal = true },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_action_weekly_report")
                    )
                    QuickActionCard(
                        icon = Icons.Rounded.Forum,
                        title = "Komunitas",
                        subtitle = "${uiState.communityPosts.size} info & diskusi",
                        containerColor = LeafGreenContainer,
                        tint = LeafGreenSuccess,
                        onClick = { viewModel.selectParentTab(ParentTab.COMMUNITY) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_action_community")
                    )
                }
            }

            item {
                QuickActionCard(
                    icon = Icons.Rounded.VideoCall,
                    title = "Kelas Online & Tatap Muka",
                    subtitle = "${uiState.bookings.count { it.status == "CONFIRMED" }} kelas terkonfirmasi • ${uiState.openSessions.size} slot tersedia",
                    containerColor = LeafGreenContainer,
                    tint = LeafGreenSuccess,
                    onClick = { viewModel.selectParentTab(ParentTab.CLASSES) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("quick_action_live_classes")
                )
            }

            // Catalog Readiness Note
            if (uiState.chapters.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = SunnyGoldContainer.copy(alpha = 0.6f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Menunggu Materi dari Portal Admin iCourse",
                                style = MaterialTheme.typography.titleSmall,
                                color = Color(0xFF4A3200)
                            )
                            Text(
                                text = "Admin dapat menambahkan bab, video Bunny Stream / MP4, dan soal kuis melalui Portal Web Admin iCourse agar langsung muncul di aplikasi anak.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF4A3200)
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddChildDialog) {
        ChildProfileFormDialog(
            initialChild = null,
            grades = availableGrades,
            defaultAllowRecording = uiState.userProfile?.defaultPrivateRecordingConsent ?: false,
            onSave = { nickname, gradeId, avatarKey, dailyLimit, allowRec ->
                viewModel.addChild(nickname, gradeId, avatarKey, dailyLimit, allowRec)
                showAddChildDialog = false
            },
            onDismiss = { showAddChildDialog = false }
        )
    }

    if (showProgressModal) {
        ParentProgressReportDialog(
            uiState = uiState,
            onDismiss = { showProgressModal = false }
        )
    }

    if (showWeeklyReportModal) {
        ParentWeeklyReportAndCertificatesDialog(
            uiState = uiState,
            onDismiss = { showWeeklyReportModal = false }
        )
    }

    if (showSubscriptionModal) {
        ParentSubscriptionAndBillingDialog(
            uiState = uiState,
            viewModel = viewModel,
            onDismiss = { showSubscriptionModal = false }
        )
    }
}

@Composable
private fun QuickActionCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    containerColor: Color,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(containerColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = tint)
            }
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun ParentChildrenTab(
    uiState: IcourseUiState,
    viewModel: IcourseViewModel
) {
    var editingChild by remember { mutableStateOf<ChildProfileDoc?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var deletingChild by remember { mutableStateOf<ChildProfileDoc?>(null) }
    var resetPinTargetChild by remember { mutableStateOf<ChildProfileDoc?>(null) }
    var pinError by remember { mutableStateOf<String?>(null) }

    val grades = uiState.grades.ifEmpty { DefaultFallbackGrades }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Button(
                    onClick = { showCreateDialog = true },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("add_child_profile_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = stringResource(R.string.cd_add_child))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Tambah Profil Anak")
                }
            }

            if (uiState.children.isEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text("Belum ada profil anak", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "Buat profil untuk setiap anak agar progres video, bintang, lencana, dan batas waktu belajar tercatat terpisah.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(uiState.children, key = { it.id }) { child ->
                    val gradeName = grades.firstOrNull { it.id == child.gradeId }?.name ?: child.gradeId.replace("_", " ")
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                ChildAvatarBadge(avatarKey = child.avatarKey, size = 54.dp)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(child.nickname, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text = "$gradeName • ${child.totalStars} bintang • ${child.badgesCount} lencana",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = if (child.allowPrivateRecording) "Izin rekaman privat: Aktif" else "Izin rekaman privat: Nonaktif",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (child.allowPrivateRecording) LeafGreenSuccess else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(
                                    onClick = { editingChild = child },
                                    modifier = Modifier.testTag("edit_child_${child.id}")
                                ) {
                                    Icon(Icons.Rounded.Edit, contentDescription = stringResource(R.string.cd_edit_child))
                                }
                                IconButton(
                                    onClick = { deletingChild = child },
                                    modifier = Modifier.testTag("delete_child_${child.id}")
                                ) {
                                    Icon(Icons.Rounded.Delete, contentDescription = stringResource(R.string.cd_delete_child), tint = DangerRed)
                                }
                            }

                            StudyLimitProgressBar(
                                usedMinutes = uiState.dailyUsedToday(child),
                                limitMinutes = child.dailyLimitMinutes
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { viewModel.enterStudentMode(child.id) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("launch_student_${child.id}")
                                ) {
                                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Mode Siswa")
                                }
                                OutlinedButton(
                                    onClick = {
                                        pinError = null
                                        resetPinTargetChild = child
                                    },
                                    modifier = Modifier.testTag("reset_timer_${child.id}")
                                ) {
                                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Reset Waktu")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        ChildProfileFormDialog(
            initialChild = null,
            grades = grades,
            defaultAllowRecording = uiState.userProfile?.defaultPrivateRecordingConsent ?: false,
            onSave = { nick, grade, avatar, limit, rec ->
                viewModel.addChild(nick, grade, avatar, limit, rec)
                showCreateDialog = false
            },
            onDismiss = { showCreateDialog = false }
        )
    }

    editingChild?.let { child ->
        ChildProfileFormDialog(
            initialChild = child,
            grades = grades,
            defaultAllowRecording = child.allowPrivateRecording,
            onSave = { nick, grade, avatar, limit, rec ->
                viewModel.updateChild(child.id, nick, grade, avatar, limit, rec)
                editingChild = null
            },
            onDismiss = { editingChild = null }
        )
    }

    deletingChild?.let { child ->
        AlertDialog(
            onDismissRequest = { deletingChild = null },
            title = { Text("Hapus Profil ${child.nickname}?") },
            text = {
                Text("Profil anak akan dihapus dari daftar keluarga Anda sesuai hak penghapusan data UU PDP.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteChild(child.id)
                        deletingChild = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DangerRed)
                ) {
                    Text("Hapus")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { deletingChild = null }) { Text("Batal") }
            }
        )
    }

    resetPinTargetChild?.let { child ->
        ParentPinDialog(
            title = "Reset Waktu Belajar ${child.nickname}",
            subtitle = "Masukkan PIN Orang Tua 4 digit untuk mereset kuota belajar harian menjadi 0 menit.",
            errorMessage = pinError,
            onConfirmPin = { pin ->
                if (viewModel.resetChildDailyUsageWithPin(child.id, pin)) {
                    resetPinTargetChild = null
                    pinError = null
                } else {
                    pinError = "PIN Orang Tua tidak sesuai."
                }
            },
            onDismiss = {
                resetPinTargetChild = null
                pinError = null
            }
        )
    }
}

@Composable
fun ChildProfileFormDialog(
    initialChild: ChildProfileDoc?,
    grades: List<GradeDoc>,
    defaultAllowRecording: Boolean,
    onSave: (nickname: String, gradeId: String, avatarKey: String, dailyLimit: Int, allowRecording: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    var nickname by remember(initialChild) { mutableStateOf(initialChild?.nickname ?: "") }
    var selectedGradeId by remember(initialChild) {
        mutableStateOf(initialChild?.gradeId ?: grades.firstOrNull()?.id ?: "SD_4")
    }
    var selectedAvatar by remember(initialChild) { mutableStateOf(initialChild?.avatarKey ?: "roket") }
    var dailyLimit by remember(initialChild) {
        mutableFloatStateOf((initialChild?.dailyLimitMinutes ?: 60).toFloat())
    }
    var allowRecording by remember(initialChild) {
        mutableStateOf(initialChild?.allowPrivateRecording ?: defaultAllowRecording)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (initialChild == null) "Tambah Profil Anak" else "Ubah Profil Anak")
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = nickname,
                    onValueChange = { nickname = it },
                    label = { Text("Nama Panggilan Anak") },
                    placeholder = { Text("Cukup nama panggilan (UU PDP)") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("child_nickname_input")
                )

                Text("Pilih Kelas", style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(grades, key = { it.id }) { grade ->
                        FilterChip(
                            selected = selectedGradeId == grade.id,
                            onClick = { selectedGradeId = grade.id },
                            label = { Text(grade.name) }
                        )
                    }
                }

                Text("Pilih Avatar Ilustrasi", style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(ChildAvatarOptions, key = { it.key }) { option ->
                        val isSelected = selectedAvatar == option.key
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (isSelected) MaterialTheme.colorScheme.primaryContainer
                                    else Color.Transparent
                                )
                                .clickable { selectedAvatar = option.key }
                                .padding(8.dp)
                        ) {
                            ChildAvatarBadge(avatarKey = option.key, size = 44.dp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(option.label, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }

                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Batas Waktu Belajar Harian", style = MaterialTheme.typography.labelLarge)
                        Text("${dailyLimit.toInt()} menit", style = MaterialTheme.typography.labelLarge, color = SkyBluePrimary)
                    }
                    Slider(
                        value = dailyLimit,
                        onValueChange = { dailyLimit = it },
                        valueRange = 15f..180f,
                        steps = 10
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Izin Rekaman Kelas Privat", style = MaterialTheme.typography.labelLarge)
                        Text(
                            text = "Opsional untuk keamanan sesi 1-on-1",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(checked = allowRecording, onCheckedChange = { allowRecording = it })
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        nickname.trim(),
                        selectedGradeId,
                        selectedAvatar,
                        dailyLimit.toInt(),
                        allowRecording
                    )
                },
                enabled = nickname.trim().length >= 2,
                modifier = Modifier.testTag("save_child_profile_button")
            ) {
                Text("Simpan")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}

@Composable
fun ParentAccountTab(
    uiState: IcourseUiState,
    viewModel: IcourseViewModel,
    onSignOut: () -> Unit
) {
    val profile = uiState.userProfile ?: return
    var fullName by remember(profile) { mutableStateOf(profile.fullName) }
    var phone by remember(profile) { mutableStateOf(profile.phone) }
    var timezone by remember(profile) { mutableStateOf(profile.timezone) }
    var parentPin by remember(profile) { mutableStateOf(profile.parentPin) }
    var defaultRecording by remember(profile) { mutableStateOf(profile.defaultPrivateRecordingConsent) }
    var showLogoutDialog by remember { mutableStateOf(false) }
    var showBillingDialog by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Connected Google Account Header
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = SkyBlueContainer.copy(alpha = 0.65f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(SkyBluePrimary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Email, contentDescription = null, tint = Color.White)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(profile.fullName, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = profile.email,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "Akun Orang Tua Terverifikasi Google",
                                style = MaterialTheme.typography.labelSmall,
                                color = SkyBluePrimary
                            )
                        }
                    }
                }
            }

            // Editable Parent Settings
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("Pengaturan Orang Tua & PIN", style = MaterialTheme.typography.titleMedium)

                        OutlinedTextField(
                            value = fullName,
                            onValueChange = { fullName = it },
                            label = { Text("Nama Lengkap") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = phone,
                            onValueChange = { phone = it },
                            label = { Text("Nomor WhatsApp") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Text("Zona Waktu Tampilan Jadwal", style = MaterialTheme.typography.labelLarge)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("WIB", "WITA", "WIT").forEach { tz ->
                                FilterChip(
                                    selected = timezone == tz,
                                    onClick = { timezone = tz },
                                    label = { Text(tz) }
                                )
                            }
                        }

                        OutlinedTextField(
                            value = parentPin,
                            onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) parentPin = it },
                            label = { Text("PIN Keamanan Orang Tua (4 Angka)") },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Default Izin Rekaman Privat", style = MaterialTheme.typography.labelLarge)
                                Text(
                                    text = "Berlaku saat membuat profil anak baru",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(checked = defaultRecording, onCheckedChange = { defaultRecording = it })
                        }

                        Button(
                            onClick = {
                                viewModel.saveParentSettings(
                                    fullName = fullName.trim(),
                                    phone = phone.filter { it.isDigit() || it == '+' },
                                    timezone = timezone,
                                    parentPin = parentPin,
                                    defaultPrivateRecordingConsent = defaultRecording
                                )
                            },
                            enabled = fullName.trim().length >= 2 &&
                                phone.filter { it.isDigit() || it == '+' }.length >= 8 &&
                                parentPin.length == 4 &&
                                !uiState.isBusy,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("save_parent_settings_button")
                        ) {
                            Text("Simpan Pengaturan")
                        }
                    }
                }
            }

            // Subscriptions & Invoices Summary
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, tint = CoralOrangeSecondary)
                                Text("Langganan & Riwayat Invoice", style = MaterialTheme.typography.titleMedium)
                            }
                            TextButton(onClick = { showBillingDialog = true }) {
                                Text("Kelola")
                            }
                        }

                        if (uiState.invoices.isEmpty()) {
                            Text(
                                text = "Belum ada transaksi langganan atau kelas live.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            uiState.invoices.take(3).forEach { inv ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(inv.itemTitle, style = MaterialTheme.typography.bodyMedium)
                                        Text(
                                            text = "${inv.invoiceNumber} • ${inv.paymentGateway}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Text(
                                        text = formatRupiahIdr(inv.totalIdr),
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = LeafGreenSuccess
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Logout Card
            item {
                OutlinedButton(
                    onClick = { showLogoutDialog = true },
                    border = BorderStroke(1.dp, DangerRed),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = DangerRed),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("logout_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = stringResource(R.string.cd_logout))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.auth_logout), style = MaterialTheme.typography.titleSmall)
                }
            }
        }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Keluar dari Akun iCourse?") },
            text = {
                Text("Anda akan keluar dari sesi Google (${profile.email}) di perangkat ini. Semua data profil anak dan progres belajar tetap aman di cloud iCourse.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutDialog = false
                        onSignOut()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DangerRed),
                    modifier = Modifier.testTag("confirm_logout_button")
                ) {
                    Text("Ya, Keluar")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showLogoutDialog = false }) { Text("Batal") }
            }
        )
    }

    if (showBillingDialog) {
        ParentSubscriptionAndBillingDialog(
            uiState = uiState,
            viewModel = viewModel,
            onDismiss = { showBillingDialog = false }
        )
    }
}
