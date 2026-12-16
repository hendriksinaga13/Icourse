package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.GppGood
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Videocam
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.ChildProfileEntity
import com.example.data.local.GradeEntity
import com.example.data.local.TimezoneId
import com.example.ui.ChildEditorState
import com.example.ui.IcourseUiState
import com.example.ui.components.ChildAvatarBadge
import com.example.ui.components.ChildAvatarOptions
import com.example.ui.components.MetricPill
import com.example.ui.components.StudyLimitProgressBar
import com.example.ui.components.formatEpochInTimezone
import com.example.ui.theme.CoralOrangeContainer
import com.example.ui.theme.CoralOrangeSecondary
import com.example.ui.theme.DangerRed
import com.example.ui.theme.LeafGreenContainer
import com.example.ui.theme.LeafGreenSuccess
import com.example.ui.theme.OnCoralOrangeContainer
import com.example.ui.theme.OnLeafGreenContainer
import com.example.ui.theme.OnSunnyGoldContainer
import com.example.ui.theme.SkyBlueContainer
import com.example.ui.theme.SkyBluePrimary
import com.example.ui.theme.SunnyGoldContainer
import com.example.ui.theme.SunnyGoldTertiary

@Composable
fun ParentHomeTab(
    state: IcourseUiState,
    onSelectChild: (String) -> Unit,
    onAddChild: () -> Unit,
    onEnterStudentMode: (String) -> Unit,
    onOpenChildProgress: (String) -> Unit,
    onOpenSubscription: (String) -> Unit,
    onOpenLiveClassesTab: () -> Unit,
    onOpenTeacherDetail: (String) -> Unit,
    onGoToChildrenTab: () -> Unit,
    modifier: Modifier = Modifier
) {
    val gradeMap = remember(state.allGrades) { state.allGrades.associateBy { it.id } }
    val selectedChild = state.selectedChild

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Box {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_learning_1797387040836),
                        contentDescription = stringResource(R.string.cd_hero_banner),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp)
                    )
                    Surface(
                        shape = RoundedCornerShape(99.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(12.dp)
                    ) {
                        Text(
                            text = "Tahap 4 Aktif: MVP Lengkap 4 Peran",
                            style = MaterialTheme.typography.labelMedium,
                            color = SkyBluePrimary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Halo, ${state.parent?.fullName ?: "Orang Tua"}!",
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Text(
                        text = "Zona waktu aktif: ${state.parent?.timezone ?: "WIB"} • ${state.children.size} profil anak terdaftar • Tanpa iklan & patuh UU PDP.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Pilih Profil Anak",
                    style = MaterialTheme.typography.titleLarge
                )
                TextButton(
                    onClick = onAddChild,
                    modifier = Modifier.testTag("home_add_child_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Tambah Anak")
                }
            }
            Spacer(Modifier.height(6.dp))
            if (state.children.isEmpty()) {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Belum ada profil anak", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Buat profil anak dengan data minimal (nama panggilan & kelas) agar anak bisa mulai belajar.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(onClick = onAddChild) {
                            Text("Buat Profil Anak")
                        }
                    }
                }
            } else {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(state.children, key = { it.id }) { child ->
                        val isSelected = child.id == selectedChild?.id
                        FilterChip(
                            selected = isSelected,
                            onClick = { onSelectChild(child.id) },
                            label = {
                                Text("${child.nickname} (${gradeMap[child.gradeId]?.name ?: child.gradeId})")
                            },
                            leadingIcon = {
                                ChildAvatarBadge(avatarKey = child.avatarKey, size = 26.dp)
                            },
                            modifier = Modifier.testTag("home_child_chip_${child.id}")
                        )
                    }
                }
            }
        }

        if (selectedChild != null) {
            item {
                val activeSub = state.activeSubscriptionFor(selectedChild.id)
                val subLabel = if (activeSub != null) {
                    val planName = state.subscriptionPlans.firstOrNull { it.id == activeSub.planId }?.name
                        ?: "Aktif"
                    "Langganan: $planName"
                } else {
                    "Belum berlangganan Belajar Mandiri"
                }
                val unlockedCount = state.unlockedBadgeIdsFor(selectedChild.id).size

                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            ChildAvatarBadge(avatarKey = selectedChild.avatarKey, size = 58.dp)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = selectedChild.nickname,
                                    style = MaterialTheme.typography.titleLarge
                                )
                                Text(
                                    text = gradeMap[selectedChild.gradeId]?.name ?: selectedChild.gradeId,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Surface(
                                    onClick = { onOpenSubscription(selectedChild.id) },
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (activeSub != null) LeafGreenContainer else SunnyGoldContainer,
                                    modifier = Modifier.padding(top = 4.dp)
                                ) {
                                    Text(
                                        text = subLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (activeSub != null) OnLeafGreenContainer else OnSunnyGoldContainer,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            MetricPill(
                                label = "Total Bintang",
                                value = "${selectedChild.totalStars} ★",
                                containerColor = SunnyGoldContainer,
                                contentColor = OnSunnyGoldContainer,
                                modifier = Modifier.weight(1f)
                            )
                            MetricPill(
                                label = "Lencana",
                                value = "$unlockedCount",
                                containerColor = SkyBlueContainer,
                                contentColor = SkyBluePrimary,
                                modifier = Modifier.weight(1f)
                            )
                            MetricPill(
                                label = "Rekaman Privat",
                                value = if (selectedChild.allowPrivateRecording) "Izinkan" else "Mati",
                                containerColor = CoralOrangeContainer,
                                contentColor = OnCoralOrangeContainer,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        StudyLimitProgressBar(
                            usedMinutes = selectedChild.dailyUsedMinutes,
                            limitMinutes = selectedChild.dailyLimitMinutes
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = { onEnterStudentMode(selectedChild.id) },
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(52.dp)
                                    .testTag("enter_student_mode_button")
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("Mode Siswa: ${selectedChild.nickname}")
                            }
                            OutlinedButton(
                                onClick = onGoToChildrenTab,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.height(52.dp)
                            ) {
                                Text("Atur")
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = { onOpenChildProgress(selectedChild.id) },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(46.dp)
                                    .testTag("home_open_progress_button")
                            ) {
                                Text("Progres Anak")
                            }
                            OutlinedButton(
                                onClick = { onOpenSubscription(selectedChild.id) },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(46.dp)
                                    .testTag("home_open_subscription_button")
                            ) {
                                Text("Langganan")
                            }
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Jadwal Kelas Online Mendatang",
                    style = MaterialTheme.typography.titleLarge
                )
                TextButton(
                    onClick = onOpenLiveClassesTab,
                    modifier = Modifier.testTag("home_open_live_classes_button")
                ) {
                    Text("Cari Kelas")
                }
            }
            Spacer(Modifier.height(6.dp))
            val childBookings = state.bookings.filter {
                (selectedChild == null || it.childId == selectedChild.id) &&
                    it.status in listOf("HELD", "CONFIRMED", "RESCHEDULED")
            }
            if (childBookings.isEmpty()) {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Belum ada jadwal kelas live aktif untuk anak ini. Pesan Kelas Privat, Kelompok Kecil, atau Reguler dengan tahan slot 15 menit & voucher.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(
                            onClick = onOpenLiveClassesTab,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Jelajahi Kelas Live")
                        }
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    childBookings.forEach { booking ->
                        val session = state.sessions.firstOrNull { it.id == booking.sessionId }
                        val teacher = state.teachers.firstOrNull { it.id == session?.teacherId }
                        if (session != null) {
                            Card(
                                onClick = onOpenLiveClassesTab,
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            Icons.Rounded.CalendarMonth,
                                            contentDescription = null,
                                            tint = CoralOrangeSecondary
                                        )
                                        Text(
                                            text = session.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    Text(
                                        text = "Pengajar: ${teacher?.displayName ?: "-"} • ${session.meetingProvider.replace("_", " ")} • Status: ${booking.status}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "Waktu: ${formatEpochInTimezone(session.startEpochMs, state.parent?.timezone ?: "WIB")}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = SkyBluePrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "Guru Terverifikasi icourse",
                style = MaterialTheme.typography.titleLarge
            )
            Spacer(Modifier.height(8.dp))
            val verifiedTeachers = state.teachers.filter { it.verificationStatus == "VERIFIED" }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(verifiedTeachers, key = { it.id }) { teacher ->
                    Card(
                        onClick = { onOpenTeacherDetail(teacher.id) },
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.width(240.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.VerifiedUser,
                                    contentDescription = stringResource(R.string.cd_verified_badge),
                                    tint = LeafGreenSuccess,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = teacher.specialtySubjects,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = LeafGreenSuccess
                                )
                            }
                            Text(teacher.displayName, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = teacher.educationSummary,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Rounded.Star,
                                    contentDescription = null,
                                    tint = SunnyGoldTertiary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "${teacher.ratingAvg} (${teacher.ratingCount} ulasan orang tua)",
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ParentChildrenTab(
    state: IcourseUiState,
    onAddChild: () -> Unit,
    onEditChild: (ChildProfileEntity) -> Unit,
    onDeleteChild: (ChildProfileEntity) -> Unit,
    onResetDailyLimit: (String) -> Unit,
    onSimulateStudy: (String) -> Unit,
    onEnterStudentMode: (String) -> Unit,
    onOpenChildProgress: (String) -> Unit,
    onOpenSubscription: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val gradeMap = remember(state.allGrades) { state.allGrades.associateBy { it.id } }
    var childPendingDelete by remember { mutableStateOf<ChildProfileEntity?>(null) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = LeafGreenContainer)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Rounded.GppGood,
                        contentDescription = null,
                        tint = LeafGreenSuccess
                    )
                    Text(
                        text = "Minimasi Data UU PDP: Profil anak hanya menyimpan nama panggilan, jenjang/kelas, avatar ilustrasi, batas waktu harian, dan izin rekaman kelas privat.",
                        style = MaterialTheme.typography.bodySmall,
                        color = OnLeafGreenContainer
                    )
                }
            }
        }

        item {
            Button(
                onClick = onAddChild,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("add_child_button")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Tambah Profil Anak Baru")
            }
        }

        items(state.children, key = { it.id }) { child ->
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.testTag("child_profile_card_${child.id}")
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ChildAvatarBadge(avatarKey = child.avatarKey, size = 54.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(child.nickname, style = MaterialTheme.typography.titleLarge)
                            Text(
                                text = "${gradeMap[child.gradeId]?.name ?: child.gradeId} • ${child.totalStars} ★ • ${child.badgesCount} Lencana",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = { onEditChild(child) },
                            modifier = Modifier.testTag("edit_child_${child.id}")
                        ) {
                            Icon(
                                Icons.Rounded.Edit,
                                contentDescription = stringResource(R.string.cd_edit_child),
                                tint = SkyBluePrimary
                            )
                        }
                        IconButton(
                            onClick = { childPendingDelete = child },
                            modifier = Modifier.testTag("delete_child_${child.id}")
                        ) {
                            Icon(
                                Icons.Rounded.DeleteOutline,
                                contentDescription = stringResource(R.string.cd_delete_child),
                                tint = DangerRed
                            )
                        }
                    }

                    StudyLimitProgressBar(
                        usedMinutes = child.dailyUsedMinutes,
                        limitMinutes = child.dailyLimitMinutes
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            Icons.Rounded.Videocam,
                            contentDescription = null,
                            tint = if (child.allowPrivateRecording) LeafGreenSuccess else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = if (child.allowPrivateRecording) {
                                "Pemantauan & rekaman kelas privat: Diizinkan Orang Tua"
                            } else {
                                "Pemantauan & rekaman kelas privat: Tidak diizinkan"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { onEnterStudentMode(child.id) },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Mode Siswa")
                        }
                        OutlinedButton(
                            onClick = { onSimulateStudy(child.id) },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.testTag("simulate_study_${child.id}")
                        ) {
                            Text("+15 mnt")
                        }
                        OutlinedButton(
                            onClick = { onResetDailyLimit(child.id) },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.testTag("reset_limit_${child.id}")
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = "Reset batas harian", modifier = Modifier.size(18.dp))
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { onOpenChildProgress(child.id) },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("child_progress_${child.id}")
                        ) {
                            Text("Progres Belajar")
                        }
                        OutlinedButton(
                            onClick = { onOpenSubscription(child.id) },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("child_subscription_${child.id}")
                        ) {
                            Text(if (state.hasActiveSubscription(child.id)) "Langganan Aktif" else "Langganan")
                        }
                    }
                }
            }
        }
    }

    childPendingDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { childPendingDelete = null },
            title = { Text("Nonaktifkan Profil ${target.nickname}?") },
            text = {
                Text("Profil anak akan disembunyikan dari daftar aktif. Anda dapat menambahkan profil baru kapan saja.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteChild(target)
                        childPendingDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DangerRed)
                ) {
                    Text("Ya, Hapus")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { childPendingDelete = null }) {
                    Text("Batal")
                }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ChildProfileEditorDialog(
    editor: ChildEditorState,
    activeGrades: List<GradeEntity>,
    onUpdate: ((ChildEditorState) -> ChildEditorState) -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit
) {
    val limitOptions = listOf(15, 30, 45, 60, 90, 120)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (editor.existingId == null) "Tambah Profil Anak" else "Ubah Profil Anak",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = editor.nickname,
                    onValueChange = { value -> onUpdate { it.copy(nickname = value) } },
                    label = { Text("Nama Panggilan Anak") },
                    placeholder = { Text("Contoh: Raka, Alya, Bima") },
                    singleLine = true,
                    isError = editor.errorMessage != null,
                    supportingText = {
                        Text(
                            editor.errorMessage
                                ?: "Gunakan nama panggilan saja sesuai prinsip minimasi data UU PDP."
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("child_nickname_input")
                )

                Text("Pilih Kelas (Tahap 1 Aktif: SD 4–6)", style = MaterialTheme.typography.labelLarge)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    activeGrades.forEach { grade ->
                        FilterChip(
                            selected = editor.gradeId == grade.id,
                            onClick = { onUpdate { it.copy(gradeId = grade.id) } },
                            label = { Text(grade.name) },
                            modifier = Modifier.testTag("grade_chip_${grade.id}")
                        )
                    }
                }
                Text(
                    text = "Jenjang TK, SD 1–3, SMP, & SMA sudah tersedia di skema database dan siap diaktifkan di tahap berikutnya.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Text("Pilih Avatar Ilustrasi", style = MaterialTheme.typography.labelLarge)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ChildAvatarOptions.forEach { option ->
                        FilterChip(
                            selected = editor.avatarKey == option.key,
                            onClick = { onUpdate { it.copy(avatarKey = option.key) } },
                            label = { Text(option.label) },
                            leadingIcon = {
                                ChildAvatarBadge(avatarKey = option.key, size = 24.dp)
                            }
                        )
                    }
                }

                Text("Batas Waktu Belajar Harian", style = MaterialTheme.typography.labelLarge)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    limitOptions.forEach { minutes ->
                        FilterChip(
                            selected = editor.dailyLimitMinutes == minutes,
                            onClick = { onUpdate { it.copy(dailyLimitMinutes = minutes) } },
                            label = { Text("$minutes mnt") },
                            modifier = Modifier.testTag("limit_chip_$minutes")
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Izinkan Rekaman Kelas Privat",
                            style = MaterialTheme.typography.labelLarge
                        )
                        Text(
                            text = "Untuk pemantauan keamanan anak oleh orang tua",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = editor.allowPrivateRecording,
                        onCheckedChange = { checked ->
                            onUpdate { it.copy(allowPrivateRecording = checked) }
                        },
                        modifier = Modifier.testTag("child_recording_switch")
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onSave,
                modifier = Modifier.testTag("save_child_button")
            ) {
                Text("Simpan Profil")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}

@Composable
fun ParentSafetyAndSupportTab(
    state: IcourseUiState,
    onOpenLegalDialog: () -> Unit,
    onToggleDefaultRecording: (Boolean) -> Unit,
    onSubmitReport: (category: String, description: String, onSuccess: () -> Unit) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var expandedFaqId by remember { mutableStateOf<String?>(state.faqs.firstOrNull()?.id) }
    var showReportDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.GppGood, contentDescription = null, tint = LeafGreenSuccess)
                        Text("Persetujuan UU PDP Aktif", style = MaterialTheme.typography.titleMedium)
                    }
                    Text(
                        text = "Versi: ${state.consent?.privacyVersion ?: "UU-PDP-v1.0"} • Syarat Layanan: ${state.consent?.termsVersion ?: "v1.0-2026"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Default izin rekaman kelas privat",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.weight(1f)
                        )
                        Switch(
                            checked = state.consent?.defaultPrivateRecordingConsent ?: true,
                            onCheckedChange = onToggleDefaultRecording
                        )
                    }
                    OutlinedButton(
                        onClick = onOpenLegalDialog,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Lihat Syarat Layanan & Kebijakan Privasi")
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = {
                        val waIntent = Intent(
                            Intent.ACTION_VIEW,
                            Uri.parse("https://wa.me/6281122009900?text=Halo%20CS%20icourse%2C%20saya%20membutuhkan%20bantuan.")
                        )
                        runCatching { context.startActivity(waIntent) }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = LeafGreenSuccess),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("cs_whatsapp_button")
                ) {
                    Icon(Icons.Rounded.SupportAgent, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("CS WhatsApp")
                }

                Button(
                    onClick = { showReportDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = CoralOrangeSecondary),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("open_report_dialog_button")
                ) {
                    Icon(Icons.Rounded.Flag, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Tombol Lapor")
                }
            }
        }

        item {
            Text("Pertanyaan Umum (FAQ)", style = MaterialTheme.typography.titleLarge)
        }

        items(state.faqs, key = { it.id }) { faq ->
            val expanded = expandedFaqId == faq.id
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable { expandedFaqId = if (expanded) null else faq.id }
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = faq.category,
                                style = MaterialTheme.typography.labelSmall,
                                color = SkyBluePrimary
                            )
                            Text(
                                text = faq.question,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Icon(
                            imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = null
                        )
                    }
                    if (expanded) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = faq.answer,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        if (state.safetyReports.isNotEmpty()) {
            item {
                Text("Riwayat Laporan Anda", style = MaterialTheme.typography.titleLarge)
            }
            items(state.safetyReports, key = { it.id }) { report ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(report.category, style = MaterialTheme.typography.labelLarge, color = SkyBluePrimary)
                            Text(report.status, style = MaterialTheme.typography.labelMedium, color = LeafGreenSuccess)
                        }
                        Text(report.description, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }

    if (showReportDialog) {
        SafetyReportDialog(
            onSubmit = { category, desc ->
                onSubmitReport(category, desc) {
                    showReportDialog = false
                }
            },
            onDismiss = { showReportDialog = false }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SafetyReportDialog(
    onSubmit: (category: String, description: String) -> Unit,
    onDismiss: () -> Unit
) {
    val categories = listOf("KEAMANAN_ANAK", "GURU", "MATERI", "PEMBAYARAN", "TEKNIS")
    var selectedCategory by remember { mutableStateOf(categories.first()) }
    var description by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Laporkan Kendala atau Keamanan") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Pilih kategori laporan:", style = MaterialTheme.typography.labelLarge)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    categories.forEach { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat.replace("_", " ")) }
                        )
                    }
                }
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Detail laporan (min. 10 karakter)") },
                    minLines = 3,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("safety_report_description_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(selectedCategory, description) },
                modifier = Modifier.testTag("submit_safety_report_button")
            ) {
                Text("Kirim Laporan")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}

@Composable
fun ParentAccountTab(
    state: IcourseUiState,
    onSaveAccount: (name: String, email: String, phone: String, timezone: TimezoneId) -> Unit,
    onUpdatePin: (currentPin: String, newPin: String, onSuccess: () -> Unit) -> Unit,
    onOpenRoleSwitcher: () -> Unit,
    modifier: Modifier = Modifier
) {
    val parent = state.parent
    var fullName by remember(parent?.fullName) { mutableStateOf(parent?.fullName.orEmpty()) }
    var email by remember(parent?.email) { mutableStateOf(parent?.email.orEmpty()) }
    var phone by remember(parent?.phone) { mutableStateOf(parent?.phone.orEmpty()) }
    var timezone by remember(parent?.timezone) {
        mutableStateOf(
            TimezoneId.entries.firstOrNull { it.name == parent?.timezone } ?: TimezoneId.WIB
        )
    }

    var currentPin by remember { mutableStateOf("") }
    var newPin by remember { mutableStateOf("") }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Data Akun Orang Tua", style = MaterialTheme.typography.titleLarge)
                    OutlinedTextField(
                        value = fullName,
                        onValueChange = { fullName = it },
                        label = { Text("Nama Lengkap Orang Tua") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("parent_name_input")
                    )
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text("No. HP / WhatsApp") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text("Zona Waktu Jadwal Kelas", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TimezoneId.entries.forEach { tz ->
                            FilterChip(
                                selected = timezone == tz,
                                onClick = { timezone = tz },
                                label = { Text(tz.name) },
                                modifier = Modifier.testTag("timezone_chip_${tz.name}")
                            )
                        }
                    }

                    Button(
                        onClick = { onSaveAccount(fullName, email, phone, timezone) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("save_parent_account_button")
                    ) {
                        Text("Simpan Data Akun")
                    }
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.Lock, contentDescription = null, tint = SkyBluePrimary)
                        Text("Ubah PIN Orang Tua", style = MaterialTheme.typography.titleLarge)
                    }
                    Text(
                        text = "PIN dipakai untuk keluar dari Mode Siswa atau mereset batas waktu belajar harian anak (PIN demo awal: 1234).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = currentPin,
                        onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) currentPin = it },
                        label = { Text("PIN Saat Ini (4 angka)") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newPin,
                        onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) newPin = it },
                        label = { Text("PIN Baru (4 angka)") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedButton(
                        onClick = {
                            onUpdatePin(currentPin, newPin) {
                                currentPin = ""
                                newPin = ""
                            }
                        },
                        enabled = currentPin.length == 4 && newPin.length == 4,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("save_parent_pin_button")
                    ) {
                        Text("Perbarui PIN Orang Tua")
                    }
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = SkyBlueContainer.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Pengalih Peran Demo (4 Peran)", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "Coba peran Mode Siswa, Panel Guru, dan Panel Admin langsung dengan data contoh yang tersimpan di Room Database.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = onOpenRoleSwitcher,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Buka Pengalih Peran")
                    }
                }
            }
        }
    }
}
