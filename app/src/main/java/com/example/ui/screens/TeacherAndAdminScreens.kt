package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Discount
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.EventBusy
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.HourglassBottom
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.VerifiedUser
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.legal.LegalDocumentTab
import com.example.data.legal.LegalDocumentsContent
import com.example.data.local.ChapterEntity
import com.example.data.local.ClassTypeEntity
import com.example.data.local.GradeEntity
import com.example.data.local.SubjectEntity
import com.example.data.local.UserRole
import com.example.ui.IcourseUiState
import com.example.ui.components.MetricPill
import com.example.ui.components.formatEpochInTimezone
import com.example.ui.components.formatRupiahIdr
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
import java.util.concurrent.TimeUnit

private enum class TeacherSubTab {
    SCHEDULE,
    ATTENDANCE_NOTES,
    HONOR
}

private enum class AdminSubTab {
    OPERATIONS,
    CURRICULUM,
    VOUCHERS,
    SUPPORT
}

private fun dayOfWeekLabel(day: Int): String = when (day) {
    1 -> "Senin"
    2 -> "Selasa"
    3 -> "Rabu"
    4 -> "Kamis"
    5 -> "Jumat"
    6 -> "Sabtu"
    else -> "Minggu"
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TeacherPanelScreen(
    state: IcourseUiState,
    onSelectTeacher: (String) -> Unit,
    onSaveAvailabilitySlot: (
        existingId: String?,
        teacherId: String,
        dayOfWeek: Int,
        startHHmm: String,
        endHHmm: String,
        isActive: Boolean,
        onSuccess: () -> Unit
    ) -> Unit,
    onDeleteAvailabilitySlot: (String) -> Unit,
    onCreateSession: (
        teacherId: String,
        classTypeId: String,
        gradeId: String,
        subjectId: String,
        title: String,
        startEpochMs: Long,
        meetingProvider: String,
        meetingUrl: String,
        onSuccess: () -> Unit
    ) -> Unit,
    onMarkSessionUnavailable: (sessionId: String, teacherId: String) -> Unit,
    onRecordAttendance: (sessionId: String, bookingId: String, status: String) -> Unit,
    onCompleteSession: (sessionId: String, teacherId: String) -> Unit,
    onSaveStudentNote: (
        sessionId: String,
        teacherId: String,
        childId: String,
        summaryNote: String,
        nextStepNote: String,
        onSuccess: () -> Unit
    ) -> Unit,
    onRequestPayout: (teacherId: String, bankChannel: String, onSuccess: () -> Unit) -> Unit,
    onSubmitReport: (category: String, description: String, targetReference: String?, onSuccess: (String) -> Unit) -> Unit,
    onOpenLegalDialog: () -> Unit,
    onShowInfo: (String) -> Unit,
    onBackToParent: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackToParent() }

    val context = LocalContext.current
    val teacher = state.selectedTeacher
    var activeTab by remember { mutableStateOf(TeacherSubTab.SCHEDULE) }
    var showAddSlotDialog by remember { mutableStateOf(false) }
    var showCreateSessionDialog by remember { mutableStateOf(false) }
    var showPayoutDialog by remember { mutableStateOf(false) }
    var showTeacherReportDialog by remember { mutableStateOf(false) }
    var noteDialogTarget by remember { mutableStateOf<Triple<String, String, String>?>(null) } // sessionId, childId, childName

    val tzCode = state.parent?.timezone ?: "WIB"
    val teacherSessions = remember(state.sessions, teacher?.id) {
        state.sessions.filter { it.teacherId == teacher?.id }.sortedByDescending { it.startEpochMs }
    }
    val teacherSlots = remember(state.availabilitySlots, teacher?.id) {
        state.availabilitySlots.filter { it.teacherId == teacher?.id }
    }
    val teacherPayouts = remember(state.teacherPayouts, teacher?.id) {
        state.teacherPayouts.filter { it.teacherId == teacher?.id }
    }
    val childMap = remember(state.allActiveChildren) { state.allActiveChildren.associateBy { it.id } }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("Pilih Akun Guru Demo", style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(state.teachers, key = { it.id }) { itemTeacher ->
                    FilterChip(
                        selected = itemTeacher.id == teacher?.id,
                        onClick = { onSelectTeacher(itemTeacher.id) },
                        label = {
                            Text("${itemTeacher.displayName.substringBefore(",")} (${itemTeacher.verificationStatus})")
                        },
                        modifier = Modifier.testTag("select_teacher_chip_${itemTeacher.id}")
                    )
                }
            }
        }

        if (teacher != null) {
            val isVerified = teacher.verificationStatus == "VERIFIED"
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
                            color = if (isVerified) LeafGreenContainer else SunnyGoldContainer,
                            contentColor = if (isVerified) OnLeafGreenContainer else OnSunnyGoldContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = if (isVerified) Icons.Rounded.VerifiedUser else Icons.Rounded.HourglassBottom,
                                    contentDescription = null,
                                    tint = if (isVerified) LeafGreenSuccess else OnSunnyGoldContainer
                                )
                                Text(
                                    text = if (isVerified) "Identitas & Latar Belakang: TERVERIFIKASI"
                                    else "Status ${teacher.verificationStatus}: Menunggu verifikasi Admin sebelum buka kelas",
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
                                value = "${teacher.ratingAvg} ★ (${teacher.ratingCount})",
                                containerColor = SunnyGoldContainer,
                                contentColor = OnSunnyGoldContainer,
                                modifier = Modifier.weight(1f)
                            )
                            MetricPill(
                                label = "Honor / Sesi",
                                value = formatRupiahIdr(teacher.hourlyRateIdr),
                                containerColor = SkyBlueContainer,
                                contentColor = SkyBluePrimary,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TeacherSubTabPill(
                        label = "Jadwal & Jam",
                        selected = activeTab == TeacherSubTab.SCHEDULE,
                        onClick = { activeTab = TeacherSubTab.SCHEDULE },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("teacher_tab_schedule")
                    )
                    TeacherSubTabPill(
                        label = "Absensi & Catatan",
                        selected = activeTab == TeacherSubTab.ATTENDANCE_NOTES,
                        onClick = { activeTab = TeacherSubTab.ATTENDANCE_NOTES },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("teacher_tab_attendance")
                    )
                    TeacherSubTabPill(
                        label = "Rekap Honor",
                        selected = activeTab == TeacherSubTab.HONOR,
                        onClick = { activeTab = TeacherSubTab.HONOR },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("teacher_tab_honor")
                    )
                }
            }

            when (activeTab) {
                TeacherSubTab.SCHEDULE -> {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Ketersediaan Jam Mengajar", style = MaterialTheme.typography.titleLarge)
                            TextButton(
                                onClick = { showAddSlotDialog = true },
                                modifier = Modifier.testTag("teacher_add_slot_button")
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Tambah Slot")
                            }
                        }
                    }

                    if (teacherSlots.isEmpty()) {
                        item {
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                            ) {
                                Text(
                                    text = "Belum ada slot ketersediaan mingguan. Tambahkan hari dan jam mengajar Anda.",
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(14.dp)
                                )
                            }
                        }
                    } else {
                        items(teacherSlots, key = { it.id }) { slot ->
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(Icons.Rounded.Schedule, contentDescription = null, tint = SkyBluePrimary)
                                        Column {
                                            Text(dayOfWeekLabel(slot.dayOfWeek), style = MaterialTheme.typography.titleSmall)
                                            Text(
                                                text = "${slot.startTimeHHmm} – ${slot.endTimeHHmm} $tzCode",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Switch(
                                            checked = slot.isActive,
                                            onCheckedChange = { checked ->
                                                onSaveAvailabilitySlot(
                                                    slot.id,
                                                    slot.teacherId,
                                                    slot.dayOfWeek,
                                                    slot.startTimeHHmm,
                                                    slot.endTimeHHmm,
                                                    checked
                                                ) {}
                                            }
                                        )
                                        IconButton(onClick = { onDeleteAvailabilitySlot(slot.id) }) {
                                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Hapus slot", tint = DangerRed)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Button(
                            onClick = { showCreateSessionDialog = true },
                            enabled = isVerified,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("teacher_create_session_button")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(if (isVerified) "Buka Jadwal Kelas Live Baru" else "Verifikasi Admin Diperlukan")
                        }
                    }

                    item { Text("Daftar Sesi Mengajar", style = MaterialTheme.typography.titleLarge) }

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
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(session.title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                                    Surface(
                                        shape = RoundedCornerShape(99.dp),
                                        color = when (session.status) {
                                            "COMPLETED" -> LeafGreenContainer
                                            "TEACHER_UNAVAILABLE" -> DangerRedContainer
                                            else -> SkyBlueContainer
                                        }
                                    ) {
                                        Text(
                                            text = session.status,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = when (session.status) {
                                                "COMPLETED" -> OnLeafGreenContainer
                                                "TEACHER_UNAVAILABLE" -> DangerRed
                                                else -> SkyBluePrimary
                                            },
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = formatEpochInTimezone(session.startEpochMs, tzCode),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = SkyBluePrimary
                                )
                                Text(
                                    text = "Peserta: ${session.bookedCount}/${session.maxQuota} • ${session.meetingProvider.replace("_", " ")}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (session.status in listOf("OPEN", "FULL")) {
                                    OutlinedButton(
                                        onClick = { onMarkSessionUnavailable(session.id, teacher.id) },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.testTag("mark_unavailable_${session.id}")
                                    ) {
                                        Icon(Icons.Rounded.EventBusy, contentDescription = null, tint = DangerRed, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Tandai Guru Berhalangan", color = DangerRed)
                                    }
                                }
                            }
                        }
                    }
                }

                TeacherSubTab.ATTENDANCE_NOTES -> {
                    item {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = LeafGreenContainer.copy(alpha = 0.7f))
                        ) {
                            Text(
                                text = "Keamanan Anak (UU PDP): Catatan perkembangan siswa hanya dikirim ke Dasbor Orang Tua. Tidak ada fitur pesan pribadi (DM) ke akun anak.",
                                style = MaterialTheme.typography.bodySmall,
                                color = OnLeafGreenContainer,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }

                    val sessionsWithStudents = teacherSessions.filter { sess ->
                        state.allBookings.any { b ->
                            b.sessionId == sess.id && b.status in listOf("CONFIRMED", "RESCHEDULED", "COMPLETED")
                        }
                    }

                    if (sessionsWithStudents.isEmpty()) {
                        item {
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                            ) {
                                Text(
                                    text = "Belum ada peserta terdaftar pada sesi mengajar Anda.",
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(14.dp)
                                )
                            }
                        }
                    } else {
                        items(sessionsWithStudents, key = { it.id }) { session ->
                            val sessionBookings = state.allBookings.filter {
                                it.sessionId == session.id && it.status in listOf("CONFIRMED", "RESCHEDULED", "COMPLETED")
                            }
                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(session.title, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text = "${formatEpochInTimezone(session.startEpochMs, tzCode)} • Status: ${session.status}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SkyBluePrimary
                                    )

                                    sessionBookings.forEach { booking ->
                                        val child = childMap[booking.childId]
                                        val childName = child?.nickname ?: booking.childId
                                        val attendance = state.attendanceForBooking(booking.id)
                                        val existingNote = state.teacherStudentNotes.firstOrNull {
                                            it.sessionId == session.id && it.childId == booking.childId
                                        }

                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = MaterialTheme.colorScheme.surfaceVariant
                                        ) {
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(12.dp),
                                                verticalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(childName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                                    if (session.classTypeId == "PRIVAT") {
                                                        Text(
                                                            text = if (booking.recordingConsent) "Rekaman: Diizinkan" else "Rekaman: Tidak",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = if (booking.recordingConsent) LeafGreenSuccess else CoralOrangeSecondary
                                                        )
                                                    }
                                                }

                                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                    listOf("HADIR", "IZIN", "TIDAK_HADIR").forEach { attStatus ->
                                                        FilterChip(
                                                            selected = attendance?.status == attStatus,
                                                            onClick = { onRecordAttendance(session.id, booking.id, attStatus) },
                                                            label = { Text(attStatus.replace("_", " ")) },
                                                            modifier = Modifier.testTag("att_chip_${booking.id}_$attStatus")
                                                        )
                                                    }
                                                }

                                                if (existingNote != null) {
                                                    Text(
                                                        text = "Catatan terkirim: \"${existingNote.summaryNote}\"",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = OnLeafGreenContainer
                                                    )
                                                }

                                                OutlinedButton(
                                                    onClick = {
                                                        noteDialogTarget = Triple(session.id, booking.childId, childName)
                                                    },
                                                    shape = RoundedCornerShape(12.dp),
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .testTag("write_note_${booking.id}")
                                                ) {
                                                    Icon(Icons.Rounded.EditNote, contentDescription = null, modifier = Modifier.size(18.dp))
                                                    Spacer(Modifier.width(6.dp))
                                                    Text(if (existingNote != null) "Perbarui Catatan ke Orang Tua" else "Kirim Catatan ke Orang Tua")
                                                }
                                            }
                                        }
                                    }

                                    if (session.status != "COMPLETED" && session.status != "CANCELLED") {
                                        Button(
                                            onClick = { onCompleteSession(session.id, teacher.id) },
                                            shape = RoundedCornerShape(12.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = LeafGreenSuccess),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("complete_session_${session.id}")
                                        ) {
                                            Icon(Icons.Rounded.CheckCircle, contentDescription = null)
                                            Spacer(Modifier.width(6.dp))
                                            Text("Tandai Sesi Selesai & Hitung Honor")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                TeacherSubTab.HONOR -> {
                    val honor = state.honorSummaryFor(teacher.id)
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                MetricPill(
                                    label = "Total Honor Selesai",
                                    value = formatRupiahIdr(honor.totalEarnedIdr),
                                    containerColor = LeafGreenContainer,
                                    contentColor = OnLeafGreenContainer,
                                    modifier = Modifier.weight(1f)
                                )
                                MetricPill(
                                    label = "Saldo Siap Cair",
                                    value = formatRupiahIdr(honor.availableToWithdrawIdr),
                                    containerColor = SkyBlueContainer,
                                    contentColor = SkyBluePrimary,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                MetricPill(
                                    label = "Menunggu Admin",
                                    value = formatRupiahIdr(honor.pendingPayoutIdr),
                                    containerColor = SunnyGoldContainer,
                                    contentColor = OnSunnyGoldContainer,
                                    modifier = Modifier.weight(1f)
                                )
                                MetricPill(
                                    label = "Estimasi Mendatang",
                                    value = formatRupiahIdr(honor.upcomingEstimatedIdr),
                                    containerColor = CoralOrangeContainer,
                                    contentColor = OnCoralOrangeContainer,
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Button(
                                onClick = { showPayoutDialog = true },
                                enabled = isVerified && honor.availableToWithdrawIdr > 0,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("request_teacher_payout_button")
                            ) {
                                Icon(Icons.Rounded.Payments, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("Ajukan Pencairan Honor (${formatRupiahIdr(honor.availableToWithdrawIdr)})")
                            }
                        }
                    }

                    item { Text("Riwayat Pencairan Honor", style = MaterialTheme.typography.titleLarge) }

                    if (teacherPayouts.isEmpty()) {
                        item {
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                            ) {
                                Text(
                                    text = "Belum ada riwayat pengajuan pencairan honor.",
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(14.dp)
                                )
                            }
                        }
                    } else {
                        items(teacherPayouts, key = { it.id }) { payout ->
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(formatRupiahIdr(payout.amountIdr), style = MaterialTheme.typography.titleMedium)
                                        Text(
                                            text = payout.status,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = when (payout.status) {
                                                "PAID" -> LeafGreenSuccess
                                                "REJECTED" -> DangerRed
                                                else -> CoralOrangeSecondary
                                            }
                                        )
                                    }
                                    Text(
                                        text = "Tujuan: ${payout.bankChannel} • ${payout.sessionsCount} sesi selesai",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    payout.adminNote?.let { note ->
                                        Text(note, style = MaterialTheme.typography.labelSmall, color = SkyBluePrimary)
                                    }
                                }
                            }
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
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Pusat Bantuan Guru & Dokumen Legal", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "Laporkan kendala kelas/keamanan bertiket, hubungi tim Operasional via CS WhatsApp, atau tinjau Syarat Layanan & Kode Etik UU PDP.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { showTeacherReportDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = CoralOrangeSecondary),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("teacher_report_button")
                            ) {
                                Icon(Icons.Rounded.Flag, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Lapor Kendala")
                            }
                            OutlinedButton(
                                onClick = {
                                    openWhatsAppSupportOrNotify(
                                        context = context,
                                        topic = LegalDocumentsContent.supportTopics[1],
                                        userName = teacher.displayName,
                                        userRole = UserRole.TEACHER,
                                        timezone = tzCode,
                                        onShowInfo = onShowInfo
                                    )
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.SupportAgent, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("CS WhatsApp")
                            }
                        }
                        OutlinedButton(
                            onClick = onOpenLegalDialog,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.Gavel, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Baca Syarat Layanan & Privasi UU PDP")
                        }
                    }
                }
            }
        }
    }

    if (showAddSlotDialog && teacher != null) {
        AddAvailabilitySlotDialog(
            onSave = { day, start, end ->
                onSaveAvailabilitySlot(null, teacher.id, day, start, end, true) {
                    showAddSlotDialog = false
                }
            },
            onDismiss = { showAddSlotDialog = false }
        )
    }

    if (showCreateSessionDialog && teacher != null) {
        CreateLiveSessionDialog(
            classTypes = state.classTypes,
            activeGrades = state.activeGrades,
            subjects = state.subjects,
            onCreate = { classTypeId, gradeId, subjectId, title, daysAhead, provider, url ->
                val startMs = System.currentTimeMillis() + TimeUnit.DAYS.toMillis(daysAhead.toLong())
                onCreateSession(teacher.id, classTypeId, gradeId, subjectId, title, startMs, provider, url) {
                    showCreateSessionDialog = false
                }
            },
            onDismiss = { showCreateSessionDialog = false }
        )
    }

    if (showPayoutDialog && teacher != null) {
        RequestPayoutDialog(
            amountIdr = state.honorSummaryFor(teacher.id).availableToWithdrawIdr,
            onConfirm = { bankChannel ->
                onRequestPayout(teacher.id, bankChannel) {
                    showPayoutDialog = false
                }
            },
            onDismiss = { showPayoutDialog = false }
        )
    }

    noteDialogTarget?.let { (sessionId, childId, childName) ->
        if (teacher != null) {
            val existing = state.teacherStudentNotes.firstOrNull {
                it.sessionId == sessionId && it.childId == childId
            }
            TeacherStudentNoteDialog(
                childName = childName,
                initialSummary = existing?.summaryNote.orEmpty(),
                initialNextStep = existing?.nextStepNote.orEmpty(),
                onSave = { summary, nextStep ->
                    onSaveStudentNote(sessionId, teacher.id, childId, summary, nextStep) {
                        noteDialogTarget = null
                    }
                },
                onDismiss = { noteDialogTarget = null }
            )
        }
    }

    if (showTeacherReportDialog && teacher != null) {
        SafetyReportDialog(
            initialCategory = "TEKNIS",
            initialTargetReference = "Pengajar: ${teacher.displayName}",
            reporterLabel = "Guru",
            onSubmit = { category, desc, ref ->
                onSubmitReport(category, desc, ref) {
                    showTeacherReportDialog = false
                }
            },
            onDismiss = { showTeacherReportDialog = false }
        )
    }
}

@Composable
private fun TeacherSubTabPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (selected) SkyBluePrimary else MaterialTheme.colorScheme.surfaceVariant,
        contentColor = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
        modifier = modifier.height(44.dp)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 6.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium, maxLines = 1)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminPanelScreen(
    state: IcourseUiState,
    onVerifyTeacher: (teacherId: String, approve: Boolean) -> Unit,
    onProcessPayout: (payoutId: String, approve: Boolean) -> Unit,
    onUpdateReportStatus: (reportId: String, status: String, adminResponseNote: String?) -> Unit,
    onProcessDataPrivacyRequest: (requestId: String, newStatus: String, responseNote: String?) -> Unit,
    onSaveFaqItem: (existingId: String?, category: String, question: String, answer: String, onSuccess: () -> Unit) -> Unit,
    onDeleteFaqItem: (faqId: String) -> Unit,
    onToggleEducationLevel: (levelId: String, active: Boolean) -> Unit,
    onToggleGradeStatus: (gradeId: String, active: Boolean) -> Unit,
    onCreateChapter: (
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
        onSuccess: () -> Unit
    ) -> Unit,
    onToggleChapterPublished: (chapterId: String, isPublished: Boolean) -> Unit,
    onAddQuizQuestion: (
        chapterId: String,
        questionText: String,
        optionA: String,
        optionB: String,
        optionC: String,
        optionD: String,
        correctIndex: Int,
        explanationText: String,
        onSuccess: () -> Unit
    ) -> Unit,
    onCreateOrUpdateVoucher: (
        code: String,
        discountType: String,
        discountValue: Int,
        minTransactionIdr: Int,
        quota: Int,
        validDays: Int,
        onSuccess: () -> Unit
    ) -> Unit,
    onToggleVoucherStatus: (code: String, isActive: Boolean) -> Unit,
    onBackToParent: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackToParent() }

    var activeTab by remember { mutableStateOf(AdminSubTab.OPERATIONS) }
    var showCreateChapterDialog by remember { mutableStateOf(false) }
    var showAddQuizDialog by remember { mutableStateOf(false) }
    var showCreateVoucherDialog by remember { mutableStateOf(false) }
    var showCreateFaqDialog by remember { mutableStateOf(false) }
    var reportResponseTarget by remember { mutableStateOf<com.example.data.local.SafetyReportEntity?>(null) }
    var privacyResponseTarget by remember { mutableStateOf<com.example.data.local.DataPrivacyRequestEntity?>(null) }

    val teacherMap = remember(state.teachers) { state.teachers.associateBy { it.id } }
    val paidLiveRevenue = remember(state.allPaymentTransactions) {
        state.allPaymentTransactions.filter { it.status == "PAID" }.sumOf { it.finalAmountIdr }
    }
    val activeSubsCount = remember(state.allSubscriptions) {
        val now = System.currentTimeMillis()
        state.allSubscriptions.count { it.status == "ACTIVE" && it.endEpochMs > now }
    }
    val pendingPayouts = remember(state.teacherPayouts) {
        state.teacherPayouts.filter { it.status == "PENDING" }
    }
    val activeReportsCount = remember(state.safetyReports) {
        state.safetyReports.count { it.status != "SELESAI" }
    }
    val pendingPrivacyCount = remember(state.allDataPrivacyRequests) {
        state.allDataPrivacyRequests.count { it.status != "SELESAI" }
    }
    val sortedReports = remember(state.safetyReports) {
        state.safetyReports.sortedWith(
            compareBy<com.example.data.local.SafetyReportEntity>(
                { it.status == "SELESAI" },
                { when (it.priority) { "DARURAT" -> 0; "TINGGI" -> 1; else -> 2 } },
                { -it.createdAt }
            )
        )
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                TeacherSubTabPill(
                    label = "Operasional",
                    selected = activeTab == AdminSubTab.OPERATIONS,
                    onClick = { activeTab = AdminSubTab.OPERATIONS },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("admin_tab_operations")
                )
                TeacherSubTabPill(
                    label = "Kurikulum",
                    selected = activeTab == AdminSubTab.CURRICULUM,
                    onClick = { activeTab = AdminSubTab.CURRICULUM },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("admin_tab_curriculum")
                )
                TeacherSubTabPill(
                    label = "Voucher",
                    selected = activeTab == AdminSubTab.VOUCHERS,
                    onClick = { activeTab = AdminSubTab.VOUCHERS },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("admin_tab_vouchers")
                )
                TeacherSubTabPill(
                    label = "Bantuan",
                    selected = activeTab == AdminSubTab.SUPPORT,
                    onClick = { activeTab = AdminSubTab.SUPPORT },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("admin_tab_support")
                )
            }
        }

        when (activeTab) {
            AdminSubTab.OPERATIONS -> {
                item {
                    Text("Analitik Platform icourse", style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(8.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            MetricPill(
                                label = "Pendapatan Kelas Live",
                                value = formatRupiahIdr(paidLiveRevenue),
                                containerColor = LeafGreenContainer,
                                contentColor = OnLeafGreenContainer,
                                modifier = Modifier.weight(1f)
                            )
                            MetricPill(
                                label = "Langganan Aktif",
                                value = "$activeSubsCount Anak",
                                containerColor = SkyBlueContainer,
                                contentColor = SkyBluePrimary,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            MetricPill(
                                label = "Kelas Aktif",
                                value = "${state.activeGrades.size}/${state.allGrades.size}",
                                containerColor = SunnyGoldContainer,
                                contentColor = OnSunnyGoldContainer,
                                modifier = Modifier.weight(1f)
                            )
                            MetricPill(
                                label = "Bab / Soal",
                                value = "${state.allChapters.size} / ${state.quizCount}",
                                containerColor = CoralOrangeContainer,
                                contentColor = OnCoralOrangeContainer,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Antrean Bantuan & UU PDP", style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        text = "$activeReportsCount laporan aktif • $pendingPrivacyCount permintaan hak data UU PDP",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                TextButton(onClick = { activeTab = AdminSubTab.SUPPORT }) {
                                    Text("Kelola")
                                }
                            }
                        }
                    }
                }

                item { Text("Persetujuan Pencairan Honor Guru", style = MaterialTheme.typography.titleLarge) }

                if (pendingPayouts.isEmpty()) {
                    item {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Text(
                                text = "Tidak ada pengajuan pencairan honor yang menunggu persetujuan.",
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }
                } else {
                    items(pendingPayouts, key = { it.id }) { payout ->
                        val tName = teacherMap[payout.teacherId]?.displayName ?: payout.teacherId
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text("$tName • ${formatRupiahIdr(payout.amountIdr)}", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = "Rekening: ${payout.bankChannel} • ${payout.sessionsCount} sesi selesai",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { onProcessPayout(payout.id, true) },
                                        colors = ButtonDefaults.buttonColors(containerColor = LeafGreenSuccess),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("admin_approve_payout_${payout.id}")
                                    ) {
                                        Text("Setujui & Bayar")
                                    }
                                    OutlinedButton(
                                        onClick = { onProcessPayout(payout.id, false) },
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
                    Text("Moderasi Laporan Keamanan & Pengaduan", style = MaterialTheme.typography.titleLarge)
                }

                items(sortedReports, key = { "op_${it.id}" }) { report ->
                    val ticketLabel = report.ticketCode.ifBlank { report.id.uppercase() }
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
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Rounded.Flag, contentDescription = null, tint = DangerRed, modifier = Modifier.size(18.dp))
                                    Text("$ticketLabel • ${report.category} (${report.priority})", style = MaterialTheme.typography.titleSmall)
                                }
                                Text(report.status, style = MaterialTheme.typography.labelMedium, color = SkyBluePrimary)
                            }
                            report.targetReference?.let { ref ->
                                Text("Referensi: $ref", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(report.description, style = MaterialTheme.typography.bodySmall)
                            report.adminResponseNote?.let { note ->
                                Text("Tanggapan: $note", style = MaterialTheme.typography.labelSmall, color = LeafGreenSuccess)
                            }
                            if (report.status != "SELESAI") {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    if (report.status == "BARU") {
                                        OutlinedButton(
                                            onClick = { onUpdateReportStatus(report.id, "DITINJAU", null) },
                                            shape = RoundedCornerShape(12.dp)
                                        ) {
                                            Text("Ditinjau")
                                        }
                                    }
                                    OutlinedButton(
                                        onClick = { reportResponseTarget = report },
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text("Balas")
                                    }
                                    Button(
                                        onClick = { onUpdateReportStatus(report.id, "SELESAI", null) },
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text("Selesai")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            AdminSubTab.CURRICULUM -> {
                item {
                    Text("Skalabilitas Jenjang & Kelas (TK–SMA)", style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(6.dp))
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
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
                                            text = if (level.isActive) "Jenjang aktif" else "Nonaktif (siap diaktifkan)",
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
                            Text("Aktifkan Kelas Spesifik:", style = MaterialTheme.typography.labelLarge)
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                state.allGrades.forEach { grade ->
                                    FilterChip(
                                        selected = grade.isActive,
                                        onClick = { onToggleGradeStatus(grade.id, !grade.isActive) },
                                        label = { Text(grade.name) },
                                        modifier = Modifier.testTag("admin_grade_chip_${grade.id}")
                                    )
                                }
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
                            onClick = { showCreateChapterDialog = true },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("admin_add_chapter_button")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Tambah Bab")
                        }
                        OutlinedButton(
                            onClick = { showAddQuizDialog = true },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("admin_add_quiz_button")
                        ) {
                            Icon(Icons.Rounded.Quiz, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Tambah Soal")
                        }
                    }
                }

                item { Text("Daftar Bab Belajar Mandiri (${state.allChapters.size})", style = MaterialTheme.typography.titleLarge) }

                items(state.allChapters, key = { it.id }) { chapter ->
                    val qCount = state.quizQuestions.count { it.chapterId == chapter.id }
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${chapter.gradeId} • Bab ${chapter.orderIndex}: ${chapter.title}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${if (chapter.isFreePreview) "Gratis" else "Langganan"} • $qCount soal kuis",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = chapter.isPublished,
                                onCheckedChange = { checked -> onToggleChapterPublished(chapter.id, checked) }
                            )
                        }
                    }
                }
            }

            AdminSubTab.VOUCHERS -> {
                item {
                    Button(
                        onClick = { showCreateVoucherDialog = true },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("admin_create_voucher_button")
                    ) {
                        Icon(Icons.Rounded.Discount, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Buat Kode Voucher Promo Baru")
                    }
                }

                items(state.allVouchers, key = { it.code }) { voucher ->
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(voucher.code, style = MaterialTheme.typography.titleMedium, color = SkyBluePrimary)
                                val discText = if (voucher.discountType == "PERCENT") {
                                    "Diskon ${voucher.discountValue}%"
                                } else {
                                    "Potongan ${formatRupiahIdr(voucher.discountValue)}"
                                }
                                Text(
                                    text = "$discText • Min. ${formatRupiahIdr(voucher.minTransactionIdr)} • Terpakai ${voucher.usedCount}/${voucher.quota}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = voucher.isActive,
                                onCheckedChange = { active -> onToggleVoucherStatus(voucher.code, active) }
                            )
                        }
                    }
                }
            }

            AdminSubTab.SUPPORT -> {
                item {
                    Text("Moderasi Laporan Keamanan (${sortedReports.size})", style = MaterialTheme.typography.titleLarge)
                }

                items(sortedReports, key = { "sup_${it.id}" }) { report ->
                    val ticketLabel = report.ticketCode.ifBlank { report.id.uppercase() }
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
                                Text(
                                    text = "$ticketLabel • ${report.category} (${report.priority})",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (report.priority == "DARURAT") DangerRed else SkyBluePrimary,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(report.status, style = MaterialTheme.typography.labelLarge)
                            }
                            Text(
                                text = "Pelapor: ${report.reporterRole} • ${report.targetReference ?: "Tanpa referensi"}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(report.description, style = MaterialTheme.typography.bodySmall)
                            report.adminResponseNote?.let { note ->
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = LeafGreenContainer.copy(alpha = 0.6f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "Catatan Balasan: $note",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = OnLeafGreenContainer,
                                        modifier = Modifier.padding(8.dp)
                                    )
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = { reportResponseTarget = report },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("admin_respond_report_${report.id}")
                                ) {
                                    Text("Tanggapi & Ubah Status")
                                }
                            }
                        }
                    }
                }

                item {
                    Text("Permintaan Hak Subjek Data UU PDP (${state.allDataPrivacyRequests.size})", style = MaterialTheme.typography.titleLarge)
                }

                if (state.allDataPrivacyRequests.isEmpty()) {
                    item {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Text(
                                text = "Belum ada permintaan hak subjek data UU PDP dari Orang Tua.",
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }
                } else {
                    items(state.allDataPrivacyRequests, key = { it.id }) { req ->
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
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(Icons.Rounded.Shield, contentDescription = null, tint = LeafGreenSuccess, modifier = Modifier.size(18.dp))
                                        Text(req.requestType.replace("_", " "), style = MaterialTheme.typography.titleSmall)
                                    }
                                    Text(req.status, style = MaterialTheme.typography.labelMedium, color = SkyBluePrimary)
                                }
                                Text(req.notes, style = MaterialTheme.typography.bodySmall)
                                req.targetChildId?.let { cid ->
                                    Text("ID Anak: $cid", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                req.responseNote?.let { note ->
                                    Text("Tanggapan: $note", style = MaterialTheme.typography.labelSmall, color = LeafGreenSuccess)
                                }
                                if (req.status != "SELESAI") {
                                    OutlinedButton(
                                        onClick = { privacyResponseTarget = req },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("admin_process_pdp_${req.id}")
                                    ) {
                                        Text("Proses Permintaan UU PDP")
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
                        Text("CMS FAQ Pusat Bantuan (${state.faqs.size})", style = MaterialTheme.typography.titleLarge)
                        TextButton(
                            onClick = { showCreateFaqDialog = true },
                            modifier = Modifier.testTag("admin_add_faq_button")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Tambah FAQ")
                        }
                    }
                }

                items(state.faqs, key = { "admin_faq_${it.id}" }) { faq ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(faq.category, style = MaterialTheme.typography.labelSmall, color = SkyBluePrimary)
                                Text(faq.question, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            }
                            IconButton(
                                onClick = { onDeleteFaqItem(faq.id) },
                                modifier = Modifier.testTag("admin_delete_faq_${faq.id}")
                            ) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Hapus FAQ", tint = DangerRed)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateChapterDialog) {
        AdminCreateChapterDialog(
            allGrades = state.allGrades,
            subjects = state.subjects,
            onCreate = { gradeId, subjectId, orderIdx, title, desc, summary, freePreview ->
                onCreateChapter(
                    gradeId,
                    subjectId,
                    orderIdx,
                    title,
                    desc,
                    "bunny_admin_${System.currentTimeMillis() % 1000}",
                    420,
                    summary,
                    freePreview,
                    true
                ) {
                    showCreateChapterDialog = false
                }
            },
            onDismiss = { showCreateChapterDialog = false }
        )
    }

    if (showAddQuizDialog) {
        AdminAddQuizQuestionDialog(
            chapters = state.allChapters,
            onAdd = { chapterId, qText, optA, optB, optC, optD, correctIdx, explanation ->
                onAddQuizQuestion(chapterId, qText, optA, optB, optC, optD, correctIdx, explanation) {
                    showAddQuizDialog = false
                }
            },
            onDismiss = { showAddQuizDialog = false }
        )
    }

    if (showCreateVoucherDialog) {
        AdminCreateVoucherDialog(
            onCreate = { code, type, value, minTx, quota ->
                onCreateOrUpdateVoucher(code, type, value, minTx, quota, 30) {
                    showCreateVoucherDialog = false
                }
            },
            onDismiss = { showCreateVoucherDialog = false }
        )
    }

    if (showCreateFaqDialog) {
        AdminCreateFaqDialog(
            onSave = { cat, q, a ->
                onSaveFaqItem(null, cat, q, a) {
                    showCreateFaqDialog = false
                }
            },
            onDismiss = { showCreateFaqDialog = false }
        )
    }

    reportResponseTarget?.let { target ->
        AdminRespondReportDialog(
            report = target,
            onSubmit = { newStatus, note ->
                onUpdateReportStatus(target.id, newStatus, note)
                reportResponseTarget = null
            },
            onDismiss = { reportResponseTarget = null }
        )
    }

    privacyResponseTarget?.let { target ->
        AdminRespondPrivacyDialog(
            request = target,
            onSubmit = { newStatus, note ->
                onProcessDataPrivacyRequest(target.id, newStatus, note)
                privacyResponseTarget = null
            },
            onDismiss = { privacyResponseTarget = null }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddAvailabilitySlotDialog(
    onSave: (dayOfWeek: Int, startHHmm: String, endHHmm: String) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedDay by remember { mutableIntStateOf(1) }
    var startTime by remember { mutableStateOf("16:00") }
    var endTime by remember { mutableStateOf("18:00") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Tambah Slot Ketersediaan") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Pilih Hari:", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    (1..7).forEach { day ->
                        FilterChip(
                            selected = selectedDay == day,
                            onClick = { selectedDay = day },
                            label = { Text(dayOfWeekLabel(day)) }
                        )
                    }
                }
                OutlinedTextField(
                    value = startTime,
                    onValueChange = { startTime = it },
                    label = { Text("Jam Mulai (HH:mm)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = endTime,
                    onValueChange = { endTime = it },
                    label = { Text("Jam Selesai (HH:mm)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = { onSave(selectedDay, startTime, endTime) }) { Text("Simpan") }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CreateLiveSessionDialog(
    classTypes: List<ClassTypeEntity>,
    activeGrades: List<GradeEntity>,
    subjects: List<SubjectEntity>,
    onCreate: (
        classTypeId: String,
        gradeId: String,
        subjectId: String,
        title: String,
        daysAhead: Int,
        meetingProvider: String,
        meetingUrl: String
    ) -> Unit,
    onDismiss: () -> Unit
) {
    var classTypeId by remember { mutableStateOf(classTypes.firstOrNull()?.id ?: "KELOMPOK_KECIL") }
    var gradeId by remember { mutableStateOf(activeGrades.firstOrNull()?.id ?: "SD_5") }
    var subjectId by remember { mutableStateOf(subjects.firstOrNull()?.id ?: "SUBJ_SD_MTK") }
    var title by remember { mutableStateOf("") }
    var daysAhead by remember { mutableIntStateOf(3) }
    var provider by remember { mutableStateOf("ZOOM") }
    var meetingUrl by remember { mutableStateOf("https://zoom.us/j/icourse-kelas-baru") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Buka Jadwal Kelas Live Baru") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Judul Kelas Live") },
                    placeholder = { Text("Contoh: Kelompok Kecil Pecahan SD 5") },
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Tipe Kelas:", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    classTypes.forEach { ct ->
                        FilterChip(selected = classTypeId == ct.id, onClick = { classTypeId = ct.id }, label = { Text(ct.name) })
                    }
                }
                Text("Kelas:", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    activeGrades.forEach { gr ->
                        FilterChip(selected = gradeId == gr.id, onClick = { gradeId = gr.id }, label = { Text(gr.name) })
                    }
                }
                Text("Mata Pelajaran:", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    subjects.forEach { subj ->
                        FilterChip(selected = subjectId == subj.id, onClick = { subjectId = subj.id }, label = { Text(subj.name) })
                    }
                }
                Text("Mulai dalam:", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(2, 3, 5, 7).forEach { d ->
                        FilterChip(selected = daysAhead == d, onClick = { daysAhead = d }, label = { Text("+$d Hari") })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("ZOOM", "GOOGLE_MEET").forEach { mp ->
                        FilterChip(selected = provider == mp, onClick = { provider = mp }, label = { Text(mp.replace("_", " ")) })
                    }
                }
                OutlinedTextField(
                    value = meetingUrl,
                    onValueChange = { meetingUrl = it },
                    label = { Text("Tautan Meeting (https://...)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = { onCreate(classTypeId, gradeId, subjectId, title, daysAhead, provider, meetingUrl) }) {
                Text("Terbitkan Jadwal")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}

@Composable
private fun RequestPayoutDialog(
    amountIdr: Int,
    onConfirm: (bankChannel: String) -> Unit,
    onDismiss: () -> Unit
) {
    var bankChannel by remember { mutableStateOf("BCA — 1234567890") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Ajukan Pencairan Honor") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Nominal siap cair: ${formatRupiahIdr(amountIdr)}", style = MaterialTheme.typography.titleMedium, color = SkyBluePrimary)
                OutlinedTextField(
                    value = bankChannel,
                    onValueChange = { bankChannel = it },
                    label = { Text("Bank / E-Wallet & No. Rekening") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = { onConfirm(bankChannel) }) { Text("Ajukan Sekarang") }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}

@Composable
private fun TeacherStudentNoteDialog(
    childName: String,
    initialSummary: String,
    initialNextStep: String,
    onSave: (summary: String, nextStep: String) -> Unit,
    onDismiss: () -> Unit
) {
    var summary by remember { mutableStateOf(initialSummary) }
    var nextStep by remember { mutableStateOf(initialNextStep) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Catatan Perkembangan: $childName") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Catatan ini dikirim khusus ke Dasbor Orang Tua (tidak dikirim ke Mode Siswa).",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = summary,
                    onValueChange = { summary = it },
                    label = { Text("Capaian Belajar Siswa (min. 5 karakter)") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = nextStep,
                    onValueChange = { nextStep = it },
                    label = { Text("Saran Latihan Berikutnya") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = { onSave(summary, nextStep) }, enabled = summary.trim().length >= 5) {
                Text("Kirim ke Orang Tua")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AdminCreateChapterDialog(
    allGrades: List<GradeEntity>,
    subjects: List<SubjectEntity>,
    onCreate: (
        gradeId: String,
        subjectId: String,
        orderIndex: Int,
        title: String,
        description: String,
        summaryContent: String,
        isFreePreview: Boolean
    ) -> Unit,
    onDismiss: () -> Unit
) {
    var gradeId by remember { mutableStateOf("SD_5") }
    var subjectId by remember { mutableStateOf(subjects.firstOrNull()?.id ?: "SUBJ_SD_MTK") }
    var orderText by remember { mutableStateOf("3") }
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var summary by remember { mutableStateOf("") }
    var isFree by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Tambah Bab Materi Baru") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Kelas:", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    allGrades.filter { it.isActive }.forEach { gr ->
                        FilterChip(selected = gradeId == gr.id, onClick = { gradeId = gr.id }, label = { Text(gr.name) })
                    }
                }
                Text("Mapel:", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    subjects.forEach { subj ->
                        FilterChip(selected = subjectId == subj.id, onClick = { subjectId = subj.id }, label = { Text(subj.name) })
                    }
                }
                OutlinedTextField(
                    value = orderText,
                    onValueChange = { if (it.all(Char::isDigit)) orderText = it },
                    label = { Text("Nomor Bab") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Judul Bab") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Deskripsi Singkat") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = summary, onValueChange = { summary = it }, label = { Text("Rangkuman Materi") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("Coba Gratis (Freemium)?", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = isFree, onCheckedChange = { isFree = it })
                }
            }
        },
        confirmButton = {
            Button(onClick = { onCreate(gradeId, subjectId, orderText.toIntOrNull() ?: 3, title, description, summary, isFree) }) {
                Text("Simpan Bab")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AdminAddQuizQuestionDialog(
    chapters: List<ChapterEntity>,
    onAdd: (
        chapterId: String,
        qText: String,
        optA: String,
        optB: String,
        optC: String,
        optD: String,
        correctIndex: Int,
        explanation: String
    ) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedChapterId by remember { mutableStateOf(chapters.firstOrNull()?.id ?: "") }
    var qText by remember { mutableStateOf("") }
    var optA by remember { mutableStateOf("") }
    var optB by remember { mutableStateOf("") }
    var optC by remember { mutableStateOf("") }
    var optD by remember { mutableStateOf("") }
    var correctIdx by remember { mutableIntStateOf(0) }
    var explanation by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Tambah Soal Kuis Berpembahasan") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Pilih Bab:", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    chapters.take(6).forEach { ch ->
                        FilterChip(
                            selected = selectedChapterId == ch.id,
                            onClick = { selectedChapterId = ch.id },
                            label = { Text("${ch.gradeId} B${ch.orderIndex}") }
                        )
                    }
                }
                OutlinedTextField(value = qText, onValueChange = { qText = it }, label = { Text("Pertanyaan") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = optA, onValueChange = { optA = it }, label = { Text("Pilihan A") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = optB, onValueChange = { optB = it }, label = { Text("Pilihan B") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = optC, onValueChange = { optC = it }, label = { Text("Pilihan C") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = optD, onValueChange = { optD = it }, label = { Text("Pilihan D") }, modifier = Modifier.fillMaxWidth())
                Text("Jawaban Benar:", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("A", "B", "C", "D").forEachIndexed { idx, letter ->
                        FilterChip(selected = correctIdx == idx, onClick = { correctIdx = idx }, label = { Text(letter) })
                    }
                }
                OutlinedTextField(value = explanation, onValueChange = { explanation = it }, label = { Text("Pembahasan") }, minLines = 2, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(onClick = { onAdd(selectedChapterId, qText, optA, optB, optC, optD, correctIdx, explanation) }) {
                Text("Tambah Soal")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}

@Composable
private fun AdminCreateVoucherDialog(
    onCreate: (code: String, discountType: String, discountValue: Int, minTxIdr: Int, quota: Int) -> Unit,
    onDismiss: () -> Unit
) {
    var code by remember { mutableStateOf("") }
    var discountType by remember { mutableStateOf("PERCENT") }
    var valueText by remember { mutableStateOf("15") }
    var minTxText by remember { mutableStateOf("50000") }
    var quotaText by remember { mutableStateOf("100") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Buat Voucher Promo") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = code,
                    onValueChange = { code = it.uppercase() },
                    label = { Text("Kode Voucher (tanpa spasi)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = discountType == "PERCENT", onClick = { discountType = "PERCENT" }, label = { Text("Persen (%)") })
                    FilterChip(selected = discountType == "FIXED", onClick = { discountType = "FIXED" }, label = { Text("Nominal (Rp)") })
                }
                OutlinedTextField(
                    value = valueText,
                    onValueChange = { if (it.all(Char::isDigit)) valueText = it },
                    label = { Text(if (discountType == "PERCENT") "Nilai Diskon (%)" else "Potongan (Rp)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = minTxText,
                    onValueChange = { if (it.all(Char::isDigit)) minTxText = it },
                    label = { Text("Minimal Transaksi (Rp)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = quotaText,
                    onValueChange = { if (it.all(Char::isDigit)) quotaText = it },
                    label = { Text("Kuota Pemakaian") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onCreate(
                        code,
                        discountType,
                        valueText.toIntOrNull() ?: 10,
                        minTxText.toIntOrNull() ?: 0,
                        quotaText.toIntOrNull() ?: 50
                    )
                }
            ) {
                Text("Simpan Voucher")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}

@Composable
private fun AdminRespondReportDialog(
    report: com.example.data.local.SafetyReportEntity,
    onSubmit: (status: String, note: String) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedStatus by remember(report.id) {
        mutableStateOf(if (report.status == "BARU") "DITINJAU" else report.status)
    }
    var responseNote by remember(report.id) { mutableStateOf(report.adminResponseNote.orEmpty()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Tanggapi Laporan ${report.ticketCode.ifBlank { report.id }}") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Kategori: ${report.category} (${report.priority})",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (report.priority == "DARURAT") DangerRed else SkyBluePrimary
                )
                Text(report.description, style = MaterialTheme.typography.bodySmall)
                Text("Pilih Status Baru:", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("DITINJAU", "SELESAI").forEach { statusOpt ->
                        FilterChip(
                            selected = selectedStatus == statusOpt,
                            onClick = { selectedStatus = statusOpt },
                            label = { Text(statusOpt) }
                        )
                    }
                }
                OutlinedTextField(
                    value = responseNote,
                    onValueChange = { responseNote = it },
                    label = { Text("Catatan Tanggapan Resmi Admin") },
                    minLines = 3,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_report_response_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(selectedStatus, responseNote) },
                modifier = Modifier.testTag("admin_report_response_submit")
            ) {
                Text("Simpan Tanggapan")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}

@Composable
private fun AdminRespondPrivacyDialog(
    request: com.example.data.local.DataPrivacyRequestEntity,
    onSubmit: (status: String, note: String) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedStatus by remember(request.id) { mutableStateOf("SELESAI") }
    var responseNote by remember(request.id) { mutableStateOf(request.responseNote.orEmpty()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Proses Hak Data UU PDP") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(request.requestType.replace("_", " "), style = MaterialTheme.typography.labelLarge, color = SkyBluePrimary)
                Text(request.notes, style = MaterialTheme.typography.bodySmall)
                if (request.requestType == "HAPUS_DATA_ANAK" && request.targetChildId != null) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = DangerRedContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Peringatan: Menandai SELESAI akan menonaktifkan profil anak (${request.targetChildId}) dari daftar aktif.",
                            style = MaterialTheme.typography.bodySmall,
                            color = DangerRed,
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("DIPROSES", "SELESAI").forEach { statusOpt ->
                        FilterChip(
                            selected = selectedStatus == statusOpt,
                            onClick = { selectedStatus = statusOpt },
                            label = { Text(statusOpt) }
                        )
                    }
                }
                OutlinedTextField(
                    value = responseNote,
                    onValueChange = { responseNote = it },
                    label = { Text("Catatan PPDP / Admin") },
                    minLines = 2,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_pdp_response_input")
                )
            }
        },
        confirmButton = {
            Button(onClick = { onSubmit(selectedStatus, responseNote) }) {
                Text("Simpan Status UU PDP")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AdminCreateFaqDialog(
    onSave: (category: String, question: String, answer: String) -> Unit,
    onDismiss: () -> Unit
) {
    val categories = listOf(
        "Privasi & UU PDP",
        "Keamanan Anak",
        "Belajar Mandiri",
        "Kelas Live & Jadwal",
        "Pembayaran & Langganan",
        "Batas Waktu Belajar"
    )
    var category by remember { mutableStateOf(categories.first()) }
    var question by remember { mutableStateOf("") }
    var answer by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Tambah FAQ Pusat Bantuan") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Kategori:", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    categories.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat) }
                        )
                    }
                }
                OutlinedTextField(
                    value = question,
                    onValueChange = { question = it },
                    label = { Text("Pertanyaan (min. 6 karakter)") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = answer,
                    onValueChange = { answer = it },
                    label = { Text("Jawaban Lengkap (min. 10 karakter)") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = { onSave(category, question, answer) }) {
                Text("Simpan FAQ")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}

