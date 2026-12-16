package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Discount
import androidx.compose.material.icons.rounded.EventRepeat
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.RateReview
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.VideoCall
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.BookingEntity
import com.example.data.local.ClassSessionEntity
import com.example.data.repository.IcourseRepository
import com.example.ui.IcourseUiState
import com.example.ui.components.ChildAvatarBadge
import com.example.ui.components.formatCountdownMmSs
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
import com.example.ui.theme.SunnyGoldTertiary
import kotlinx.coroutines.delay

private enum class LiveClassesSubTab {
    CATALOG,
    MY_BOOKINGS
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ParentLiveClassesTab(
    state: IcourseUiState,
    onSelectChild: (String) -> Unit,
    onHoldSlot: (childId: String, sessionId: String) -> Unit,
    onOpenCheckout: (bookingId: String) -> Unit,
    onReleaseHold: (bookingId: String) -> Unit,
    onToggleReminders: (bookingId: String, h1: Boolean, oneHour: Boolean) -> Unit,
    onReschedule: (bookingId: String, newSessionId: String, onSuccess: () -> Unit) -> Unit,
    onCancelWithRefund: (bookingId: String, reason: String, onSuccess: () -> Unit) -> Unit,
    onCompleteDemo: (bookingId: String) -> Unit,
    onSubmitReview: (bookingId: String, rating: Int, comment: String, onSuccess: () -> Unit) -> Unit,
    onOpenTeacherDetail: (teacherId: String) -> Unit,
    onRefreshExpiredHolds: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var subTab by remember { mutableStateOf(LiveClassesSubTab.CATALOG) }
    var selectedClassTypeId by remember { mutableStateOf<String?>(null) }
    var selectedSubjectId by remember { mutableStateOf<String?>(null) }

    var bookingForReschedule by remember { mutableStateOf<BookingEntity?>(null) }
    var bookingForCancel by remember { mutableStateOf<BookingEntity?>(null) }
    var bookingForReview by remember { mutableStateOf<BookingEntity?>(null) }

    LaunchedEffect(Unit) {
        onRefreshExpiredHolds()
    }

    val tzCode = state.parent?.timezone ?: "WIB"
    val selectedChild = state.selectedChild
    val teacherMap = remember(state.teachers) { state.teachers.associateBy { it.id } }
    val classTypeMap = remember(state.classTypes) { state.classTypes.associateBy { it.id } }
    val sessionMap = remember(state.sessions) { state.sessions.associateBy { it.id } }
    val childMap = remember(state.children) { state.children.associateBy { it.id } }
    val gradeMap = remember(state.allGrades) { state.allGrades.associateBy { it.id } }

    val heldCount = state.bookings.count { it.status == "HELD" }

    val openVerifiedSessions = remember(
        state.sessions,
        state.teachers,
        selectedChild?.gradeId,
        selectedClassTypeId,
        selectedSubjectId
    ) {
        state.sessions.filter { sess ->
            val teacher = teacherMap[sess.teacherId]
            val teacherVerified = teacher?.verificationStatus == "VERIFIED"
            val isOpen = sess.status == "OPEN" && sess.bookedCount < sess.maxQuota
            val matchesGrade = selectedChild == null || sess.gradeId == selectedChild.gradeId
            val matchesType = selectedClassTypeId == null || sess.classTypeId == selectedClassTypeId
            val matchesSubject = selectedSubjectId == null || sess.subjectId == selectedSubjectId
            teacherVerified && isOpen && matchesGrade && matchesType && matchesSubject
        }.sortedBy { it.startEpochMs }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    onClick = { subTab = LiveClassesSubTab.CATALOG },
                    shape = RoundedCornerShape(14.dp),
                    color = if (subTab == LiveClassesSubTab.CATALOG) SkyBluePrimary else MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = if (subTab == LiveClassesSubTab.CATALOG) Color.White else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp)
                        .testTag("live_subtab_catalog")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("Cari Kelas Live", style = MaterialTheme.typography.labelLarge)
                    }
                }
                Surface(
                    onClick = { subTab = LiveClassesSubTab.MY_BOOKINGS },
                    shape = RoundedCornerShape(14.dp),
                    color = if (subTab == LiveClassesSubTab.MY_BOOKINGS) SkyBluePrimary else MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = if (subTab == LiveClassesSubTab.MY_BOOKINGS) Color.White else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp)
                        .testTag("live_subtab_bookings")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = if (heldCount > 0) "Pesanan ($heldCount Hold)" else "Jadwal & Pesanan",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }

        if (subTab == LiveClassesSubTab.CATALOG) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = SkyBlueContainer.copy(alpha = 0.55f))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.Schedule, contentDescription = null, tint = SkyBluePrimary)
                            Text(
                                text = "Semua jadwal ditampilkan dalam zona waktu $tzCode",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = "Hanya menampilkan Guru Terverifikasi (KTP & Latar Belakang). Tahan slot 15 menit lalu bayar via Midtrans/Xendit.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (state.children.isNotEmpty()) {
                item {
                    Text("Jadwal untuk Profil Anak", style = MaterialTheme.typography.labelLarge)
                    Spacer(Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(state.children, key = { it.id }) { child ->
                            FilterChip(
                                selected = child.id == selectedChild?.id,
                                onClick = { onSelectChild(child.id) },
                                label = {
                                    Text("${child.nickname} (${gradeMap[child.gradeId]?.name ?: child.gradeId})")
                                },
                                leadingIcon = { ChildAvatarBadge(avatarKey = child.avatarKey, size = 24.dp) }
                            )
                        }
                    }
                }
            }

            item {
                Text("Tipe Kelas", style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = selectedClassTypeId == null,
                        onClick = { selectedClassTypeId = null },
                        label = { Text("Semua Tipe") }
                    )
                    state.classTypes.forEach { ct ->
                        FilterChip(
                            selected = selectedClassTypeId == ct.id,
                            onClick = { selectedClassTypeId = ct.id },
                            label = { Text(ct.name) },
                            modifier = Modifier.testTag("filter_classtype_${ct.id}")
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text("Mata Pelajaran", style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = selectedSubjectId == null,
                        onClick = { selectedSubjectId = null },
                        label = { Text("Semua Mapel") }
                    )
                    state.subjects.forEach { subj ->
                        FilterChip(
                            selected = selectedSubjectId == subj.id,
                            onClick = { selectedSubjectId = subj.id },
                            label = { Text(subj.name) }
                        )
                    }
                }
            }

            if (openVerifiedSessions.isEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Text(
                            text = "Belum ada jadwal kelas terbuka untuk filter ini. Coba ubah filter tipe kelas atau mata pelajaran.",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                items(openVerifiedSessions, key = { it.id }) { session ->
                    val teacher = teacherMap[session.teacherId]
                    val classType = classTypeMap[session.classTypeId]
                    val remainingSeats = (session.maxQuota - session.bookedCount).coerceAtLeast(0)

                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.testTag("live_session_card_${session.id}")
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(99.dp),
                                    color = when (session.classTypeId) {
                                        "PRIVAT" -> CoralOrangeContainer
                                        "KELOMPOK_KECIL" -> SkyBlueContainer
                                        else -> LeafGreenContainer
                                    }
                                ) {
                                    Text(
                                        text = classType?.name ?: session.classTypeId,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = when (session.classTypeId) {
                                            "PRIVAT" -> OnCoralOrangeContainer
                                            "KELOMPOK_KECIL" -> SkyBluePrimary
                                            else -> OnLeafGreenContainer
                                        },
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                                Text(
                                    text = formatRupiahIdr(session.priceIdr),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = SkyBluePrimary
                                )
                            }

                            Text(session.title, style = MaterialTheme.typography.titleMedium)

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { teacher?.let { onOpenTeacherDetail(it.id) } }
                                    .padding(vertical = 2.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.VerifiedUser,
                                    contentDescription = null,
                                    tint = LeafGreenSuccess,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "${teacher?.displayName ?: "-"} (${teacher?.ratingAvg ?: 0.0} ★) • Lihat Profil",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SkyBluePrimary
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.CalendarMonth,
                                    contentDescription = null,
                                    tint = CoralOrangeSecondary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = formatEpochInTimezone(session.startEpochMs, tzCode),
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Rounded.Groups, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Text(
                                        text = "Sisa $remainingSeats/${session.maxQuota} kursi",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Rounded.VideoCall, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Text(
                                        text = session.meetingProvider.replace("_", " "),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Button(
                                onClick = {
                                    selectedChild?.let { onHoldSlot(it.id, session.id) }
                                },
                                enabled = selectedChild != null,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("hold_slot_button_${session.id}")
                            ) {
                                Icon(Icons.Rounded.HourglassTop, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Tahan Slot 15 Menit & Bayar")
                            }
                        }
                    }
                }
            }
        } else {
            // Sub-tab Jadwal & Pesanan Saya
            if (state.bookings.isEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Text(
                            text = "Belum ada pesanan kelas live. Buka tab 'Cari Kelas Live' untuk memilih jadwal guru terverifikasi.",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                items(state.bookings, key = { it.id }) { booking ->
                    val session = sessionMap[booking.sessionId]
                    val teacher = session?.let { teacherMap[it.teacherId] }
                    val child = childMap[booking.childId]
                    val payment = state.paymentForBooking(booking.id)
                    val existingReview = state.reviewForBooking(booking.id)
                    val isWithin24h = session != null &&
                        session.status != "TEACHER_UNAVAILABLE" &&
                        (session.startEpochMs - System.currentTimeMillis()) < IcourseRepository.RESCHEDULE_REFUND_WINDOW_MS

                    val (statusBg, statusFg) = when (booking.status) {
                        "HELD" -> SunnyGoldContainer to OnSunnyGoldContainer
                        "CONFIRMED", "RESCHEDULED" -> LeafGreenContainer to OnLeafGreenContainer
                        "COMPLETED" -> SkyBlueContainer to SkyBluePrimary
                        else -> DangerRedContainer to DangerRed
                    }

                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.testTag("booking_card_${booking.id}")
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(shape = RoundedCornerShape(99.dp), color = statusBg) {
                                    Text(
                                        text = when (booking.status) {
                                            "HELD" -> "DITAHAN (15 MNT)"
                                            "CONFIRMED" -> "TERKONFIRMASI"
                                            "RESCHEDULED" -> "DIUBAH JADWAL"
                                            "COMPLETED" -> "SELESAI"
                                            "EXPIRED" -> "KADALUARSA"
                                            else -> "DIBATALKAN"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = statusFg,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                                Text(
                                    text = "Anak: ${child?.nickname ?: "-"}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Text(
                                text = session?.title ?: booking.sessionId,
                                style = MaterialTheme.typography.titleMedium
                            )

                            if (session != null) {
                                Text(
                                    text = "${formatEpochInTimezone(session.startEpochMs, tzCode)} • ${teacher?.displayName ?: "-"}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SkyBluePrimary
                                )
                            }

                            if (payment != null) {
                                Text(
                                    text = "Pembayaran: ${payment.gateway} (${payment.paymentMethod}) • ${formatRupiahIdr(payment.finalAmountIdr)} • Status: ${payment.status}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            if (session?.status == "TEACHER_UNAVAILABLE") {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = DangerRedContainer
                                ) {
                                    Text(
                                        text = "Guru berhalangan hadir — Anda berhak Ubah Jadwal gratis atau Batal & Refund Penuh 100%.",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = DangerRed,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }

                            val attendance = state.attendanceForBooking(booking.id)
                            val teacherNote = session?.let { s ->
                                state.teacherStudentNotes.firstOrNull {
                                    it.sessionId == s.id && it.childId == booking.childId
                                }
                            }
                            if (attendance != null) {
                                Text(
                                    text = "Kehadiran: ${attendance.status.replace("_", " ")}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (attendance.status == "HADIR") LeafGreenSuccess else CoralOrangeSecondary
                                )
                            }
                            if (teacherNote != null) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = SkyBlueContainer.copy(alpha = 0.55f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "Catatan Guru: ${teacherNote.summaryNote}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                            }

                            if (booking.refundStatus == "FULL_REFUND") {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = LeafGreenContainer
                                ) {
                                    Text(
                                        text = "Refund Penuh 100% telah diproses (${booking.cancellationReason ?: "Dibatalkan >= 24 jam"})",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = OnLeafGreenContainer,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }

                            when (booking.status) {
                                "HELD" -> {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Button(
                                            onClick = { onOpenCheckout(booking.id) },
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text("Lanjut Bayar")
                                        }
                                        OutlinedButton(
                                            onClick = { onReleaseHold(booking.id) },
                                            shape = RoundedCornerShape(12.dp)
                                        ) {
                                            Text("Lepas Slot", color = DangerRed)
                                        }
                                    }
                                }
                                "CONFIRMED", "RESCHEDULED" -> {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                Icons.Rounded.NotificationsActive,
                                                contentDescription = null,
                                                tint = SkyBluePrimary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Text(
                                                text = "Pengingat H-1 & 1 Jam",
                                                style = MaterialTheme.typography.bodySmall
                                            )
                                        }
                                        Switch(
                                            checked = booking.reminderH1Scheduled && booking.reminder1hScheduled,
                                            onCheckedChange = { enabled ->
                                                onToggleReminders(booking.id, enabled, enabled)
                                            }
                                        )
                                    }

                                    if (session != null) {
                                        Button(
                                            onClick = {
                                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(session.meetingUrl))
                                                runCatching { context.startActivity(intent) }
                                            },
                                            shape = RoundedCornerShape(12.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = LeafGreenSuccess),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Icon(Icons.Rounded.VideoCall, contentDescription = null)
                                            Spacer(Modifier.width(6.dp))
                                            Text("Gabung ${session.meetingProvider.replace("_", " ")}")
                                        }
                                    }

                                    if (isWithin24h) {
                                        Text(
                                            text = "Aturan 24 jam: Kelas dimulai < 24 jam lagi sehingga ubah jadwal & batal mandiri terkunci.",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = CoralOrangeSecondary
                                        )
                                    } else {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            OutlinedButton(
                                                onClick = { bookingForReschedule = booking },
                                                shape = RoundedCornerShape(12.dp),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .testTag("reschedule_booking_${booking.id}")
                                            ) {
                                                Icon(Icons.Rounded.EventRepeat, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.width(4.dp))
                                                Text("Ubah Jadwal")
                                            }
                                            OutlinedButton(
                                                onClick = { bookingForCancel = booking },
                                                shape = RoundedCornerShape(12.dp),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .testTag("cancel_booking_${booking.id}")
                                            ) {
                                                Text("Batal & Refund", color = DangerRed)
                                            }
                                        }
                                    }

                                    TextButton(
                                        onClick = { onCompleteDemo(booking.id) },
                                        modifier = Modifier.align(Alignment.End)
                                    ) {
                                        Text("Simulasi Selesai Kelas (Demo Ulasan)")
                                    }
                                }
                                "COMPLETED" -> {
                                    if (existingReview != null) {
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = SunnyGoldContainer,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(
                                                text = "Ulasan Anda (${existingReview.rating} ★): \"${existingReview.comment}\"",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = OnSunnyGoldContainer,
                                                modifier = Modifier.padding(10.dp)
                                            )
                                        }
                                    } else {
                                        Button(
                                            onClick = { bookingForReview = booking },
                                            shape = RoundedCornerShape(12.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = CoralOrangeSecondary),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("rate_teacher_button_${booking.id}")
                                        ) {
                                            Icon(Icons.Rounded.RateReview, contentDescription = null)
                                            Spacer(Modifier.width(6.dp))
                                            Text("Beri Rating & Ulasan Guru")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    bookingForReschedule?.let { targetBooking ->
        val oldSession = sessionMap[targetBooking.sessionId]
        val alternatives = state.sessions.filter { candidate ->
            val teacher = teacherMap[candidate.teacherId]
            candidate.id != targetBooking.sessionId &&
                candidate.status == "OPEN" &&
                candidate.bookedCount < candidate.maxQuota &&
                teacher?.verificationStatus == "VERIFIED" &&
                (oldSession == null || candidate.classTypeId == oldSession.classTypeId)
        }
        RescheduleBookingDialog(
            alternatives = alternatives,
            tzCode = tzCode,
            onSelectSession = { newSessionId ->
                onReschedule(targetBooking.id, newSessionId) {
                    bookingForReschedule = null
                }
            },
            onDismiss = { bookingForReschedule = null }
        )
    }

    bookingForCancel?.let { targetBooking ->
        CancelBookingDialog(
            onConfirmCancel = { reason ->
                onCancelWithRefund(targetBooking.id, reason) {
                    bookingForCancel = null
                }
            },
            onDismiss = { bookingForCancel = null }
        )
    }

    bookingForReview?.let { targetBooking ->
        val teacherName = sessionMap[targetBooking.sessionId]?.let { teacherMap[it.teacherId]?.displayName } ?: "Guru"
        TeacherReviewDialog(
            teacherName = teacherName,
            onSubmit = { rating, comment ->
                onSubmitReview(targetBooking.id, rating, comment) {
                    bookingForReview = null
                }
            },
            onDismiss = { bookingForReview = null }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ParentLiveCheckoutScreen(
    state: IcourseUiState,
    bookingId: String,
    onValidateVoucher: (code: String, priceIdr: Int) -> Unit,
    onClearVoucher: () -> Unit,
    onCompletePayment: (
        bookingId: String,
        gateway: String,
        paymentMethod: String,
        voucherCode: String?,
        recordingConsent: Boolean
    ) -> Unit,
    onReleaseHold: (bookingId: String) -> Unit,
    onHoldExpired: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    val booking = state.bookings.firstOrNull { it.id == bookingId }
    val session = booking?.let { b -> state.sessions.firstOrNull { it.id == b.sessionId } }
    val child = booking?.let { b -> state.children.firstOrNull { it.id == b.childId } }
    val teacher = session?.let { s -> state.teachers.firstOrNull { it.id == s.teacherId } }
    val tzCode = state.parent?.timezone ?: "WIB"

    if (booking == null || session == null) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Pesanan tidak ditemukan atau sudah berakhir.", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(12.dp))
            Button(onClick = onBack) { Text("Kembali") }
        }
        return
    }

    var remainingMs by remember(booking.id, booking.holdExpiresAtMs) {
        mutableLongStateOf(((booking.holdExpiresAtMs ?: 0L) - System.currentTimeMillis()).coerceAtLeast(0L))
    }
    LaunchedEffect(booking.id, booking.holdExpiresAtMs) {
        val expiresAt = booking.holdExpiresAtMs ?: return@LaunchedEffect
        while (true) {
            val left = (expiresAt - System.currentTimeMillis()).coerceAtLeast(0L)
            remainingMs = left
            if (left <= 0L) {
                onHoldExpired()
                break
            }
            delay(1000L)
        }
    }

    var selectedGateway by remember { mutableStateOf("MIDTRANS") }
    var selectedMethod by remember { mutableStateOf("QRIS") }
    var voucherInput by remember { mutableStateOf("") }
    var recordingConsent by remember(booking.id) { mutableStateOf(booking.recordingConsent) }

    val appliedVoucher = state.voucherPreview
    val finalPrice = appliedVoucher?.finalPriceIdr ?: session.priceIdr
    val paymentMethods = listOf(
        "QRIS" to "QRIS (Semua E-Wallet & Mobile Banking)",
        "VA_BCA" to "Virtual Account BCA",
        "VA_BRI" to "Virtual Account BRI",
        "VA_MANDIRI" to "Virtual Account Mandiri",
        "GOPAY" to "GoPay",
        "OVO" to "OVO",
        "DANA" to "DANA"
    )

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = SunnyGoldContainer),
                border = BorderStroke(1.5.dp, SunnyGoldTertiary),
                modifier = Modifier.testTag("checkout_hold_timer_card")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(Icons.Rounded.HourglassTop, contentDescription = null, tint = OnSunnyGoldContainer, modifier = Modifier.size(32.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Slot Kursi Ditahan (15 Menit)",
                            style = MaterialTheme.typography.titleMedium,
                            color = OnSunnyGoldContainer
                        )
                        Text(
                            text = "Selesaikan pembayaran sebelum waktu habis agar kursi tidak dilepas otomatis.",
                            style = MaterialTheme.typography.bodySmall,
                            color = OnSunnyGoldContainer
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surface
                    ) {
                        Text(
                            text = formatCountdownMmSs(remainingMs),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = CoralOrangeSecondary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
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
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("Ringkasan Kelas Live", style = MaterialTheme.typography.titleLarge)
                    Text(session.title, style = MaterialTheme.typography.titleMedium)
                    Text("Peserta: ${child?.nickname ?: "-"}", style = MaterialTheme.typography.bodyMedium)
                    Text("Guru Terverifikasi: ${teacher?.displayName ?: "-"}", style = MaterialTheme.typography.bodySmall)
                    Text(
                        text = "Jadwal: ${formatEpochInTimezone(session.startEpochMs, tzCode)}",
                        style = MaterialTheme.typography.labelLarge,
                        color = SkyBluePrimary
                    )
                    Text(
                        text = "Platform: ${session.meetingProvider.replace("_", " ")} • Pengingat H-1 & 1 Jam otomatis aktif",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        if (session.classTypeId == "PRIVAT") {
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = LeafGreenContainer.copy(alpha = 0.7f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(Icons.Rounded.Videocam, contentDescription = null, tint = LeafGreenSuccess)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Persetujuan Pemantauan & Rekaman Kelas Privat",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = OnLeafGreenContainer
                            )
                            Text(
                                text = "Sesuai kebijakan keamanan anak & UU PDP, kelas privat dapat dipantau atau direkam atas persetujuan Orang Tua.",
                                style = MaterialTheme.typography.bodySmall,
                                color = OnLeafGreenContainer
                            )
                        }
                        Switch(
                            checked = recordingConsent,
                            onCheckedChange = { recordingConsent = it },
                            modifier = Modifier.testTag("checkout_recording_consent_switch")
                        )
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
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.Discount, contentDescription = null, tint = CoralOrangeSecondary)
                        Text("Voucher Diskon (BELAJAR20 / HEMAT25K)", style = MaterialTheme.typography.titleMedium)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = voucherInput,
                            onValueChange = { voucherInput = it.uppercase() },
                            label = { Text("Kode Voucher") },
                            singleLine = true,
                            isError = state.voucherError != null,
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = { onValidateVoucher(voucherInput, session.priceIdr) },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.height(54.dp)
                        ) {
                            Text("Pakai")
                        }
                    }
                    state.voucherError?.let { err ->
                        Text(err, style = MaterialTheme.typography.bodySmall, color = DangerRed)
                    }
                    if (appliedVoucher != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Diskon ${appliedVoucher.voucher.code}: -${formatRupiahIdr(appliedVoucher.discountIdr)}",
                                style = MaterialTheme.typography.labelLarge,
                                color = LeafGreenSuccess
                            )
                            TextButton(onClick = {
                                voucherInput = ""
                                onClearVoucher()
                            }) {
                                Text("Hapus")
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
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.Payments, contentDescription = null, tint = SkyBluePrimary)
                        Text("Gateway Pembayaran Kelas Live", style = MaterialTheme.typography.titleMedium)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("MIDTRANS", "XENDIT").forEach { gw ->
                            FilterChip(
                                selected = selectedGateway == gw,
                                onClick = { selectedGateway = gw },
                                label = { Text(gw) },
                                modifier = Modifier.testTag("gateway_chip_$gw")
                            )
                        }
                    }
                    Text("Pilih Metode Pembayaran", style = MaterialTheme.typography.labelLarge)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        paymentMethods.forEach { (code, label) ->
                            FilterChip(
                                selected = selectedMethod == code,
                                onClick = { selectedMethod = code },
                                label = { Text(label) }
                            )
                        }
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
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Total Pembayaran", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = formatRupiahIdr(finalPrice),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = SkyBluePrimary
                        )
                    }
                    Button(
                        onClick = {
                            onCompletePayment(
                                booking.id,
                                selectedGateway,
                                selectedMethod,
                                appliedVoucher?.voucher?.code,
                                recordingConsent
                            )
                        },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("confirm_live_payment_button")
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Bayar via $selectedGateway ($selectedMethod)")
                    }
                    OutlinedButton(
                        onClick = { onReleaseHold(booking.id) },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text("Batalkan & Lepas Slot", color = DangerRed)
                    }
                }
            }
        }
    }
}

@Composable
fun ParentTeacherDetailScreen(
    state: IcourseUiState,
    teacherId: String,
    onHoldSlot: (childId: String, sessionId: String) -> Unit,
    onSubmitReport: (category: String, description: String, targetReference: String?, onSuccess: (String) -> Unit) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    val teacher = state.teachers.firstOrNull { it.id == teacherId } ?: return
    val tzCode = state.parent?.timezone ?: "WIB"
    val selectedChild = state.selectedChild
    var showReportTeacherDialog by remember { mutableStateOf(false) }
    val reviews = remember(state.teacherReviews, teacherId) {
        state.teacherReviews.filter { it.teacherId == teacherId }.sortedByDescending { it.createdAtMs }
    }
    val openSessions = remember(state.sessions, teacherId) {
        state.sessions.filter { it.teacherId == teacherId && it.status == "OPEN" && it.bookedCount < it.maxQuota }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = LeafGreenSuccess)
                        Text(
                            text = if (teacher.verificationStatus == "VERIFIED") "Guru Terverifikasi (KTP & Latar Belakang)" else teacher.verificationStatus,
                            style = MaterialTheme.typography.labelLarge,
                            color = LeafGreenSuccess
                        )
                    }
                    Text(teacher.displayName, style = MaterialTheme.typography.headlineSmall)
                    Text(teacher.educationSummary, style = MaterialTheme.typography.bodyMedium, color = SkyBluePrimary)
                    Text(teacher.bio, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Star, contentDescription = null, tint = SunnyGoldTertiary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "${teacher.ratingAvg} (${teacher.ratingCount} ulasan orang tua) • Mapel: ${teacher.specialtySubjects}",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                    OutlinedButton(
                        onClick = { showReportTeacherDialog = true },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("report_teacher_button")
                    ) {
                        Icon(Icons.Rounded.Flag, contentDescription = null, tint = CoralOrangeSecondary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Laporkan Pengajar ke Tim Keamanan", color = CoralOrangeSecondary)
                    }
                }
            }
        }

        if (openSessions.isNotEmpty() && teacher.verificationStatus == "VERIFIED") {
            item { Text("Jadwal Terbuka Guru Ini", style = MaterialTheme.typography.titleLarge) }
            items(openSessions, key = { it.id }) { session ->
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(session.title, style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "${formatEpochInTimezone(session.startEpochMs, tzCode)} • ${formatRupiahIdr(session.priceIdr)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = SkyBluePrimary
                        )
                        Button(
                            onClick = { selectedChild?.let { onHoldSlot(it.id, session.id) } },
                            enabled = selectedChild != null,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Tahan Slot 15 Menit (${selectedChild?.nickname ?: "Pilih Anak"})")
                        }
                    }
                }
            }
        }

        item { Text("Ulasan Orang Tua", style = MaterialTheme.typography.titleLarge) }

        if (reviews.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Text(
                        text = "Belum ada ulasan tertulis terbaru untuk pengajar ini.",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        } else {
            items(reviews, key = { it.id }) { rev ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            repeat(rev.rating) {
                                Icon(Icons.Rounded.Star, contentDescription = null, tint = SunnyGoldTertiary, modifier = Modifier.size(16.dp))
                            }
                            Spacer(Modifier.width(6.dp))
                            Text("${rev.rating}/5", style = MaterialTheme.typography.labelMedium)
                        }
                        Text(rev.comment, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }

    if (showReportTeacherDialog) {
        SafetyReportDialog(
            initialCategory = "GURU",
            initialTargetReference = "Guru: ${teacher.displayName}",
            reporterLabel = "Orang Tua",
            onSubmit = { category, desc, ref ->
                onSubmitReport(category, desc, ref) {
                    showReportTeacherDialog = false
                }
            },
            onDismiss = { showReportTeacherDialog = false }
        )
    }
}

@Composable
private fun RescheduleBookingDialog(
    alternatives: List<ClassSessionEntity>,
    tzCode: String,
    onSelectSession: (String) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Ubah Jadwal Kelas (Aturan ≥24 Jam)") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (alternatives.isEmpty()) {
                    Text(
                        "Belum ada jadwal pengganti terbuka dengan tipe kelas yang sama saat ini.",
                        style = MaterialTheme.typography.bodySmall
                    )
                } else {
                    Text("Pilih sesi pengganti yang tersedia:", style = MaterialTheme.typography.bodySmall)
                    alternatives.forEach { alt ->
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = SkyBlueContainer.copy(alpha = 0.5f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onSelectSession(alt.id) }
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(alt.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(
                                    text = formatEpochInTimezone(alt.startEpochMs, tzCode),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SkyBluePrimary
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Tutup") }
        }
    )
}

@Composable
private fun CancelBookingDialog(
    onConfirmCancel: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var reason by remember { mutableStateOf("Perubahan jadwal keluarga") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Batalkan Kelas & Refund Penuh?") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Pembatalan dilakukan minimal 24 jam sebelum kelas dimulai, sehingga Anda berhak atas refund penuh 100%.",
                    style = MaterialTheme.typography.bodySmall
                )
                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it },
                    label = { Text("Alasan pembatalan") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirmCancel(reason) },
                colors = ButtonDefaults.buttonColors(containerColor = DangerRed)
            ) {
                Text("Ya, Batalkan & Refund")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) { Text("Kembali") }
        }
    )
}

@Composable
private fun TeacherReviewDialog(
    teacherName: String,
    onSubmit: (rating: Int, comment: String) -> Unit,
    onDismiss: () -> Unit
) {
    var rating by remember { mutableIntStateOf(5) }
    var comment by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Beri Rating untuk $teacherName") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.Center, modifier = Modifier.fillMaxWidth()) {
                    (1..5).forEach { star ->
                        IconButton(onClick = { rating = star }) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = "$star bintang",
                                tint = if (star <= rating) SunnyGoldTertiary else MaterialTheme.colorScheme.outline,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = comment,
                    onValueChange = { comment = it },
                    label = { Text("Ulasan Orang Tua (min. 5 karakter)") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(rating, comment) },
                enabled = comment.trim().length >= 5
            ) {
                Text("Kirim Ulasan")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}
