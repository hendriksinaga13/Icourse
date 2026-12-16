package com.example.ui.screens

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
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.HourglassBottom
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.SampleDataSeeder
import com.example.ui.IcourseUiState
import com.example.ui.components.MetricPill
import com.example.ui.theme.CoralOrangeContainer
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
import java.text.NumberFormat
import java.util.Locale

@Composable
fun TeacherPanelScreen(
    state: IcourseUiState,
    onBackToParent: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackToParent() }

    val teacher = state.teachers.firstOrNull { it.id == SampleDataSeeder.DEMO_TEACHER_DIMAS_ID }
        ?: state.teachers.firstOrNull()
    val teacherSessions = state.sessions.filter { it.teacherId == teacher?.id }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (teacher != null) {
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Rounded.School, contentDescription = null, tint = SkyBluePrimary, modifier = Modifier.size(34.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(teacher.displayName, style = MaterialTheme.typography.titleLarge)
                                Text(
                                    text = "${teacher.specialtySubjects} • ${teacher.educationSummary}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = LeafGreenContainer,
                            contentColor = OnLeafGreenContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = LeafGreenSuccess)
                                Text(
                                    text = "Identitas & Pemeriksaan Latar Belakang: TERVERIFIKASI",
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            MetricPill(
                                label = "Rating Orang Tua",
                                value = "${teacher.ratingAvg} ★",
                                containerColor = SunnyGoldContainer,
                                contentColor = OnSunnyGoldContainer,
                                modifier = Modifier.weight(1f)
                            )
                            MetricPill(
                                label = "Honor / Sesi",
                                value = formatRupiah(teacher.hourlyRateIdr),
                                containerColor = SkyBlueContainer,
                                contentColor = SkyBluePrimary,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        item {
            Text("Jadwal Mengajar Mendatang", style = MaterialTheme.typography.titleLarge)
        }

        items(teacherSessions, key = { it.id }) { session ->
            Card(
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
                        Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = SkyBluePrimary)
                        Text(session.title, style = MaterialTheme.typography.titleMedium)
                    }
                    Text(
                        text = "Peserta terdaftar: ${session.bookedCount}/${session.maxQuota} • Platform: ${session.meetingProvider}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Catatan perkembangan dikirim khusus ke dasbor Orang Tua (tanpa chat pribadi ke anak).",
                        style = MaterialTheme.typography.labelSmall,
                        color = LeafGreenSuccess
                    )
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Payments, contentDescription = null, tint = SkyBluePrimary)
                    Text(
                        text = "Tahap 1 menampilkan kerangka Panel Guru terhubung Room. Pengaturan ketersediaan jam, daftar hadir, catatan siswa, & rekap honor penuh akan melengkapi Tahap 4.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}

@Composable
fun AdminPanelScreen(
    state: IcourseUiState,
    onVerifyTeacher: (teacherId: String, approve: Boolean) -> Unit,
    onResolveReport: (reportId: String) -> Unit,
    onToggleEducationLevel: (levelId: String, active: Boolean) -> Unit,
    onBackToParent: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackToParent() }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("Ringkasan Data Room (Siap TK–SMA)", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricPill(
                    label = "Profil Anak",
                    value = "${state.children.size}",
                    containerColor = SkyBlueContainer,
                    contentColor = SkyBluePrimary,
                    modifier = Modifier.weight(1f)
                )
                MetricPill(
                    label = "Kelas Aktif",
                    value = "${state.activeGrades.size}/${state.allGrades.size}",
                    containerColor = LeafGreenContainer,
                    contentColor = OnLeafGreenContainer,
                    modifier = Modifier.weight(1f)
                )
                MetricPill(
                    label = "Bab / Soal",
                    value = "${state.chapters.size} / ${state.quizCount}",
                    containerColor = CoralOrangeContainer,
                    contentColor = OnCoralOrangeContainer,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Text("Skalabilitas Jenjang (TK–SMA)", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(6.dp))
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    state.educationLevels.forEach { level ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(level.name, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = if (level.isActive) "Aktif di aplikasi" else "Siap di database (nonaktif Tahap 1)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = level.isActive,
                                onCheckedChange = { checked -> onToggleEducationLevel(level.id, checked) },
                                modifier = Modifier.testTag("admin_level_switch_${level.id}")
                            )
                        }
                    }
                }
            }
        }

        item {
            Text("Verifikasi Identitas & Latar Belakang Guru", style = MaterialTheme.typography.titleLarge)
        }

        items(state.teachers, key = { it.id }) { teacher ->
            val isVerified = teacher.verificationStatus == "VERIFIED"
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(teacher.displayName, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "${teacher.specialtySubjects} • ${teacher.educationSummary}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = if (isVerified) LeafGreenContainer else SunnyGoldContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = if (isVerified) Icons.Rounded.CheckCircle else Icons.Rounded.HourglassBottom,
                                    contentDescription = null,
                                    tint = if (isVerified) LeafGreenSuccess else OnSunnyGoldContainer,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = teacher.verificationStatus,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isVerified) OnLeafGreenContainer else OnSunnyGoldContainer
                                )
                            }
                        }
                    }
                    Text(
                        text = "KTP: ${if (teacher.idCardVerified) "Cocok" else "Belum"} • Cek Latar Belakang: ${if (teacher.backgroundCheckVerified) "Lulus" else "Menunggu"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (!isVerified) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { onVerifyTeacher(teacher.id, true) },
                                colors = ButtonDefaults.buttonColors(containerColor = LeafGreenSuccess),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("admin_verify_teacher_${teacher.id}")
                            ) {
                                Text("Setujui Verifikasi")
                            }
                            OutlinedButton(
                                onClick = { onVerifyTeacher(teacher.id, false) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Tolak", color = DangerRed)
                            }
                        }
                    }
                }
            }
        }

        item {
            Text("Laporan Keamanan & Pengaduan", style = MaterialTheme.typography.titleLarge)
        }

        items(state.safetyReports, key = { it.id }) { report ->
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Rounded.Flag, contentDescription = null, tint = DangerRed, modifier = Modifier.size(18.dp))
                            Text(report.category, style = MaterialTheme.typography.titleSmall)
                        }
                        Text(report.status, style = MaterialTheme.typography.labelMedium, color = SkyBluePrimary)
                    }
                    Text(report.description, style = MaterialTheme.typography.bodySmall)
                    if (report.status != "SELESAI") {
                        OutlinedButton(
                            onClick = { onResolveReport(report.id) },
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Tandai Selesai")
                        }
                    }
                }
            }
        }
    }
}

private fun formatRupiah(amount: Int): String {
    val nf = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
    nf.maximumFractionDigits = 0
    return nf.format(amount)
}
