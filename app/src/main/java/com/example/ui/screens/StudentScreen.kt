package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.VideoCall
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.IcourseUiState
import com.example.ui.components.ChildAvatarBadge
import com.example.ui.components.StudyLimitProgressBar
import com.example.ui.components.formatEpochInTimezone
import com.example.ui.theme.CoralOrangeContainer
import com.example.ui.theme.CoralOrangeSecondary
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DangerRedContainer
import com.example.ui.theme.LeafGreenContainer
import com.example.ui.theme.LeafGreenSuccess
import com.example.ui.theme.OnCoralOrangeContainer
import com.example.ui.theme.OnLeafGreenContainer
import com.example.ui.theme.OnSunnyGoldContainer
import com.example.ui.theme.SkyBlueContainer
import com.example.ui.theme.SkyBluePrimary
import com.example.ui.theme.SunnyGoldContainer

@Composable
fun StudentModeScreen(
    state: IcourseUiState,
    onOpenSubject: (String) -> Unit,
    onRequestExitToParent: () -> Unit,
    onRequestUnlockLimit: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    // Mencegah anak keluar dari Mode Siswa tanpa verifikasi PIN Orang Tua
    BackHandler {
        onRequestExitToParent()
    }

    val context = LocalContext.current
    val child = state.selectedChild
    val gradeMap = remember(state.allGrades) { state.allGrades.associateBy { it.id } }

    if (child == null) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Belum ada profil anak aktif", style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(12.dp))
            Button(onClick = onRequestExitToParent) {
                Text("Kembali ke Orang Tua (PIN)")
            }
        }
        return
    }

    val isLimitReached = child.dailyUsedMinutes >= child.dailyLimitMinutes
    val childGradeName = gradeMap[child.gradeId]?.name ?: child.gradeId
    val childChapters = remember(state.chapters, child.gradeId) {
        state.chapters.filter { it.gradeId == child.gradeId }
    }
    val unlockedBadgeIds = remember(state.childBadges, child.id) {
        state.unlockedBadgeIdsFor(child.id)
    }
    val hasActiveSub = state.hasActiveSubscription(child.id)
    val upcomingLiveBookings = remember(state.bookings, state.sessions, child.id) {
        val sessionMap = state.sessions.associateBy { it.id }
        state.bookings
            .filter { it.childId == child.id && it.status in listOf("CONFIRMED", "RESCHEDULED") }
            .mapNotNull { b -> sessionMap[b.sessionId]?.let { s -> b to s } }
            .sortedBy { it.second.startEpochMs }
    }
    val tzCode = state.parent?.timezone ?: "WIB"

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = SkyBlueContainer.copy(alpha = 0.65f))
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ChildAvatarBadge(avatarKey = child.avatarKey, size = 62.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Halo, ${child.nickname}!",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "$childGradeName • ${if (hasActiveSub) "Langganan Aktif" else "Mode Coba Gratis"}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = SunnyGoldContainer,
                            contentColor = OnSunnyGoldContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Rounded.Star, contentDescription = null, modifier = Modifier.size(18.dp))
                                Text("${child.totalStars} Bintang", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = MaterialTheme.colorScheme.surface,
                            contentColor = SkyBluePrimary
                        ) {
                            Text(
                                text = "${unlockedBadgeIds.size} Lencana",
                                style = MaterialTheme.typography.labelLarge,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }

                    StudyLimitProgressBar(
                        usedMinutes = child.dailyUsedMinutes,
                        limitMinutes = child.dailyLimitMinutes
                    )
                }
            }
        }

        if (isLimitReached) {
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = DangerRedContainer),
                    border = BorderStroke(2.dp, DangerRed),
                    modifier = Modifier.testTag("student_limit_reached_card")
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.HourglassTop,
                            contentDescription = null,
                            tint = DangerRed,
                            modifier = Modifier.size(44.dp)
                        )
                        Text(
                            text = "Waktunya Istirahat, ${child.nickname}!",
                            style = MaterialTheme.typography.headlineSmall,
                            color = DangerRed
                        )
                        Text(
                            text = "Kuota belajar harian ${child.dailyLimitMinutes} menit sudah tercapai. Istirahatkan mata dulu ya, atau minta Orang Tua membuka tambahan waktu dengan PIN.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Button(
                            onClick = { onRequestUnlockLimit(child.id) },
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = DangerRed),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .testTag("student_unlock_limit_button")
                        ) {
                            Icon(Icons.Rounded.Lock, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Minta Orang Tua Reset Waktu (PIN)")
                        }
                    }
                }
            }
        } else {
            item {
                Text(
                    text = "Belajar Mandiri — $childGradeName",
                    style = MaterialTheme.typography.titleLarge
                )
            }

            items(state.subjects, key = { it.id }) { subject ->
                val subjectChapters = childChapters.filter { it.subjectId == subject.id }.sortedBy { it.orderIndex }
                val completedChapters = subjectChapters.count { ch ->
                    val p = state.progressFor(child.id, ch.id)
                    p?.videoCompleted == true && p.summaryRead && p.quizCompleted
                }
                val firstChapter = subjectChapters.firstOrNull()
                val (icon, containerColor, accentColor) = when (subject.iconKey) {
                    "math" -> Triple(Icons.Rounded.Calculate, SkyBlueContainer, SkyBluePrimary)
                    "science" -> Triple(Icons.Rounded.Science, LeafGreenContainer, LeafGreenSuccess)
                    else -> Triple(Icons.Rounded.AutoStories, CoralOrangeContainer, CoralOrangeSecondary)
                }

                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.5.dp, accentColor.copy(alpha = 0.35f)),
                    modifier = Modifier.testTag("student_subject_card_${subject.id}")
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = containerColor,
                                contentColor = accentColor,
                                modifier = Modifier.size(54.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(icon, contentDescription = null, modifier = Modifier.size(30.dp))
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(subject.name, style = MaterialTheme.typography.titleLarge)
                                Text(
                                    text = "$completedChapters/${subjectChapters.size} Bab Tuntas • Video, Rangkuman & Kuis",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        if (firstChapter != null) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Text(
                                    text = "Bab 1: ${firstChapter.title}",
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }

                        Button(
                            onClick = { onOpenSubject(subject.id) },
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .testTag("student_start_study_${subject.id}")
                        ) {
                            Icon(Icons.Rounded.PlayCircle, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Buka Materi ${subject.name}")
                        }
                    }
                }
            }
        }

        if (upcomingLiveBookings.isNotEmpty()) {
            item {
                Text(
                    text = "Jadwal Kelas Live Terdekat",
                    style = MaterialTheme.typography.titleLarge
                )
            }
            items(upcomingLiveBookings, key = { it.first.id }) { (_, session) ->
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.5.dp, LeafGreenSuccess.copy(alpha = 0.5f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(session.title, style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = formatEpochInTimezone(session.startEpochMs, tzCode),
                            style = MaterialTheme.typography.labelLarge,
                            color = SkyBluePrimary
                        )
                        Button(
                            onClick = {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(session.meetingUrl))
                                runCatching { context.startActivity(intent) }
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = LeafGreenSuccess),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Icon(Icons.Rounded.VideoCall, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Masuk Kelas ${session.meetingProvider.replace("_", " ")}")
                        }
                    }
                }
            }
        }

        if (state.badgeDefinitions.isNotEmpty()) {
            item {
                StudentBadgesShowcase(
                    badgeDefinitions = state.badgeDefinitions,
                    unlockedIds = unlockedBadgeIds
                )
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = LeafGreenContainer.copy(alpha = 0.75f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Rounded.Shield, contentDescription = null, tint = LeafGreenSuccess)
                    Text(
                        text = "Ruang belajar aman: bebas iklan, tanpa tombol bayar, & tanpa pesan pribadi.",
                        style = MaterialTheme.typography.bodySmall,
                        color = OnLeafGreenContainer
                    )
                }
            }
        }

        item {
            OutlinedButton(
                onClick = onRequestExitToParent,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("student_exit_pin_button")
            ) {
                Icon(Icons.Rounded.Lock, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Keluar ke Mode Orang Tua (PIN)")
            }
        }
    }
}
