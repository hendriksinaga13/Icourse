package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.VideoCall
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.legal.SupportContactHelper
import com.example.data.remote.BookingDoc
import com.example.data.remote.IcourseDomainRules
import com.example.ui.IcourseUiState
import com.example.ui.IcourseViewModel
import com.example.ui.components.formatCountdownMmSs
import com.example.ui.components.formatEpochInTimezone
import com.example.ui.components.formatRupiahIdr
import com.example.ui.theme.CoralOrangeContainer
import com.example.ui.theme.CoralOrangeSecondary
import com.example.ui.theme.DangerRed
import com.example.ui.theme.LeafGreenContainer
import com.example.ui.theme.LeafGreenSuccess
import com.example.ui.theme.SkyBlueContainer
import com.example.ui.theme.SkyBluePrimary
import com.example.ui.theme.SunnyGoldContainer
import kotlinx.coroutines.delay

@Composable
fun ParentLiveClassTab(
    uiState: IcourseUiState,
    viewModel: IcourseViewModel
) {
    val context = LocalContext.current
    val tz = uiState.userProfile?.timezone ?: "WIB"

    var viewSection by remember { mutableStateOf("BOOK") } // BOOK or MY_BOOKINGS
    var selectedChildId by remember(uiState.children) { mutableStateOf(uiState.activeChild?.id) }
    var selectedDeliveryMode by remember { mutableStateOf("ALL") } // ALL, ONLINE, OFFLINE
    var selectedClassType by remember { mutableStateOf("ALL") }
    var selectedSubjectId by remember { mutableStateOf("ALL") }
    var selectedTeacherId by remember { mutableStateOf("ANY") }

    var checkoutBookingId by remember { mutableStateOf<String?>(null) }
    var ratingBooking by remember { mutableStateOf<BookingDoc?>(null) }

    val selectedChild = uiState.children.firstOrNull { it.id == selectedChildId } ?: uiState.activeChild

    // Tick clock every second for 15-minute hold countdown
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1_000L)
            nowMs = System.currentTimeMillis()
        }
    }

    val filteredSessions = remember(
        uiState.openSessions,
        selectedChild,
        selectedDeliveryMode,
        selectedClassType,
        selectedSubjectId,
        selectedTeacherId
    ) {
        uiState.openSessions.filter { s ->
            val mode = s.deliveryMode.ifBlank { "ONLINE" }
            val matchMode = selectedDeliveryMode == "ALL" || mode == selectedDeliveryMode
            val matchType = selectedClassType == "ALL" || s.classTypeId == selectedClassType
            val matchSubject = selectedSubjectId == "ALL" || s.subjectId == selectedSubjectId
            val matchTeacher = selectedTeacherId == "ANY" || s.teacherId == selectedTeacherId
            val matchGrade = selectedChild == null || s.gradeId == selectedChild.gradeId
            val hasSeat = s.bookedCount < s.maxQuota
            matchMode && matchType && matchSubject && matchTeacher && matchGrade && hasSeat
        }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Section Switcher
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FilterChip(
                        selected = viewSection == "BOOK",
                        onClick = { viewSection = "BOOK" },
                        label = { Text("Pesan Kelas (${uiState.openSessions.size})") },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("live_tab_book")
                    )
                    FilterChip(
                        selected = viewSection == "MY_BOOKINGS",
                        onClick = { viewSection = "MY_BOOKINGS" },
                        label = { Text("Jadwal Saya (${uiState.bookings.size})") },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("live_tab_my_bookings")
                    )
                }
            }

            if (viewSection == "BOOK") {
                if (selectedChild == null) {
                    item {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = SunnyGoldContainer.copy(alpha = 0.6f))
                        ) {
                            Text(
                                text = "Buat profil anak di tab Profil Anak terlebih dahulu untuk memesan kelas live online.",
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                } else {
                    // Step Filters: Child -> Class Type -> Subject -> Teacher ("Guru mana saja")
                    item {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text("1. Pilih Anak", style = MaterialTheme.typography.labelLarge)
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(uiState.children, key = { it.id }) { child ->
                                        FilterChip(
                                            selected = child.id == selectedChild.id,
                                            onClick = { selectedChildId = child.id },
                                            label = { Text(child.nickname) }
                                        )
                                    }
                                }

                                Text("2. Mode Belajar", style = MaterialTheme.typography.labelLarge)
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(
                                        listOf(
                                            "ALL" to "Semua Mode",
                                            "ONLINE" to "Online (Zoom/Meet)",
                                            "OFFLINE" to "Tatap Muka (Offline)"
                                        )
                                    ) { (mode, label) ->
                                        FilterChip(
                                            selected = selectedDeliveryMode == mode,
                                            onClick = { selectedDeliveryMode = mode },
                                            label = { Text(label) },
                                            modifier = Modifier.testTag("filter_mode_${mode.lowercase()}")
                                        )
                                    }
                                }

                                Text("3. Jenis Kelas", style = MaterialTheme.typography.labelLarge)
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    item {
                                        FilterChip(
                                            selected = selectedClassType == "ALL",
                                            onClick = { selectedClassType = "ALL" },
                                            label = { Text("Semua") }
                                        )
                                    }
                                    items(listOf("PRIVAT", "KELOMPOK_KECIL", "REGULER")) { type ->
                                        FilterChip(
                                            selected = selectedClassType == type,
                                            onClick = { selectedClassType = type },
                                            label = { Text(IcourseDomainRules.classTypeLabels[type] ?: type) }
                                        )
                                    }
                                }

                                if (uiState.subjects.isNotEmpty()) {
                                    Text("3. Mata Pelajaran", style = MaterialTheme.typography.labelLarge)
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        item {
                                            FilterChip(
                                                selected = selectedSubjectId == "ALL",
                                                onClick = { selectedSubjectId = "ALL" },
                                                label = { Text("Semua Mapel") }
                                            )
                                        }
                                        items(uiState.subjects, key = { it.id }) { subj ->
                                            FilterChip(
                                                selected = selectedSubjectId == subj.id,
                                                onClick = { selectedSubjectId = subj.id },
                                                label = { Text(subj.name) }
                                            )
                                        }
                                    }
                                }

                                Text("4. Pilih Guru Terverifikasi", style = MaterialTheme.typography.labelLarge)
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    item {
                                        FilterChip(
                                            selected = selectedTeacherId == "ANY",
                                            onClick = { selectedTeacherId = "ANY" },
                                            label = { Text("Guru mana saja") }
                                        )
                                    }
                                    items(uiState.teachers, key = { it.id }) { teacher ->
                                        FilterChip(
                                            selected = selectedTeacherId == teacher.id,
                                            onClick = { selectedTeacherId = teacher.id },
                                            label = { Text(teacher.displayName) }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Available Slots
                    if (filteredSessions.isEmpty()) {
                        item {
                            Card(
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(18.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text("Belum ada jadwal kelas tersedia", style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text = "Guru terverifikasi dan Admin iCourse dapat membuka jadwal kelas live baru melalui Portal Web iCourse.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    } else {
                        items(filteredSessions, key = { it.id }) { session ->
                            val seatsLeft = (session.maxQuota - session.bookedCount).coerceAtLeast(0)
                            val typeLabel = IcourseDomainRules.classTypeLabels[session.classTypeId] ?: session.classTypeId
                            val isOffline = session.deliveryMode == "OFFLINE"
                            val matchedTeacher = uiState.teachers.firstOrNull { it.id == session.teacherId }

                            Card(
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Surface(
                                                shape = RoundedCornerShape(99.dp),
                                                color = if (isOffline) LeafGreenContainer else SkyBlueContainer
                                            ) {
                                                Text(
                                                    text = if (isOffline) "Tatap Muka (Offline)" else "Online",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = if (isOffline) LeafGreenSuccess else SkyBluePrimary,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                                )
                                            }
                                            Surface(
                                                shape = RoundedCornerShape(99.dp),
                                                color = MaterialTheme.colorScheme.surfaceVariant
                                            ) {
                                                Text(
                                                    text = typeLabel,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                        Text(
                                            text = "Sisa: $seatsLeft/${session.maxQuota}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (seatsLeft <= 1) CoralOrangeSecondary else LeafGreenSuccess
                                        )
                                    }

                                    Text(session.title, style = MaterialTheme.typography.titleMedium)

                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Icon(Icons.Rounded.Verified, contentDescription = null, tint = LeafGreenSuccess, modifier = Modifier.size(16.dp))
                                        Text(session.teacherName, style = MaterialTheme.typography.bodySmall)
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = SkyBluePrimary, modifier = Modifier.size(16.dp))
                                        Text(formatEpochInTimezone(session.startEpochMs, tz), style = MaterialTheme.typography.bodySmall)
                                    }

                                    if (isOffline && (session.locationName.isNotBlank() || session.locationAddress.isNotBlank())) {
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = LeafGreenContainer.copy(alpha = 0.45f),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(10.dp),
                                                verticalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                    Icon(
                                                        Icons.Rounded.LocationOn,
                                                        contentDescription = stringResource(R.string.cd_map_location),
                                                        tint = LeafGreenSuccess,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                    Text(
                                                        text = session.locationName.ifBlank { "Lokasi Tatap Muka iCourse" },
                                                        style = MaterialTheme.typography.labelLarge,
                                                        color = LeafGreenSuccess
                                                    )
                                                }
                                                if (session.locationAddress.isNotBlank()) {
                                                    Text(session.locationAddress, style = MaterialTheme.typography.bodySmall)
                                                }
                                            }
                                        }
                                    }

                                    if ((matchedTeacher?.phoneNumber?.isNotBlank() == true) || (isOffline && session.mapUrl.isNotBlank())) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            if (matchedTeacher != null && matchedTeacher.phoneNumber.isNotBlank()) {
                                                OutlinedButton(
                                                    onClick = {
                                                        val url = SupportContactHelper.buildDirectWhatsAppUri(
                                                            matchedTeacher.phoneNumber,
                                                            "Halo Kak ${session.teacherName}, saya Orang Tua dari ${selectedChild.nickname} ingin bertanya tentang kelas ${session.title} di iCourse."
                                                        )
                                                        runCatching {
                                                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                                                        }
                                                    },
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .heightIn(min = 48.dp)
                                                ) {
                                                    Icon(Icons.Rounded.Chat, contentDescription = stringResource(R.string.cd_whatsapp_contact), modifier = Modifier.size(16.dp))
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text("Chat Guru")
                                                }
                                            }
                                            if (isOffline && session.mapUrl.isNotBlank()) {
                                                OutlinedButton(
                                                    onClick = {
                                                        runCatching {
                                                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(session.mapUrl)))
                                                        }
                                                    },
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .heightIn(min = 48.dp)
                                                ) {
                                                    Icon(Icons.Rounded.Map, contentDescription = null, modifier = Modifier.size(16.dp))
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text("Buka Peta")
                                                }
                                            }
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = formatRupiahIdr(session.priceIdr),
                                            style = MaterialTheme.typography.titleMedium,
                                            color = SkyBluePrimary,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Button(
                                            onClick = {
                                                viewModel.holdLiveClassSlot(
                                                    child = selectedChild,
                                                    session = session,
                                                    recordingConsent = selectedChild.allowPrivateRecording,
                                                    onHeld = { bkId ->
                                                        checkoutBookingId = bkId
                                                        viewSection = "MY_BOOKINGS"
                                                    }
                                                )
                                            },
                                            enabled = !uiState.isBusy,
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .testTag("hold_session_${session.id}")
                                        ) {
                                            Text("Tahan Slot 15 Menit")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // My Bookings Tab
                if (uiState.bookings.isEmpty()) {
                    item {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text("Belum ada jadwal kelas live", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = "Pilih kelas di tab Pesan Kelas untuk menahan slot dan mendapatkan tautan Zoom/Google Meet.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else {
                    items(uiState.bookings, key = { it.id }) { booking ->
                        val isHeld = booking.status == "HELD"
                        val remainingMs = ((booking.holdExpiresAtMs ?: 0L) - nowMs).coerceAtLeast(0L)
                        val canCancel = isHeld || IcourseDomainRules.canRescheduleOrCancel(booking, nowMs)

                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(
                                1.dp,
                                if (isHeld) CoralOrangeSecondary else MaterialTheme.colorScheme.outline
                            )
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
                                    Surface(
                                        shape = RoundedCornerShape(99.dp),
                                        color = when (booking.status) {
                                            "HELD" -> CoralOrangeContainer
                                            "CONFIRMED", "COMPLETED" -> LeafGreenContainer
                                            else -> MaterialTheme.colorScheme.surfaceVariant
                                        }
                                    ) {
                                        Text(
                                            text = booking.status,
                                            style = MaterialTheme.typography.labelSmall,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                    Text(
                                        text = "Siswa: ${booking.childNickname}",
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }

                                Text(booking.sessionTitle, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = "${booking.teacherName} • ${formatEpochInTimezone(booking.startEpochMs, tz)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                if (isHeld) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = CoralOrangeContainer,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(Icons.Rounded.Timer, contentDescription = null, tint = CoralOrangeSecondary)
                                            Text(
                                                text = "Slot ditahan: sisa waktu ${formatCountdownMmSs(remainingMs)}",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = CoralOrangeSecondary
                                            )
                                        }
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(
                                            onClick = { checkoutBookingId = booking.id },
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("pay_booking_${booking.id}")
                                        ) {
                                            Text("Bayar Sekarang")
                                        }
                                        OutlinedButton(onClick = { viewModel.cancelBooking(booking) }) {
                                            Text("Lepas Slot")
                                        }
                                    }
                                }

                                if (booking.status == "CONFIRMED" || booking.status == "COMPLETED") {
                                    if (booking.deliveryMode == "OFFLINE") {
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = LeafGreenContainer.copy(alpha = 0.5f),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(12.dp),
                                                verticalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Text(
                                                    text = "Kelas Tatap Muka: ${booking.locationName.ifBlank { "Lokasi iCourse" }}",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = LeafGreenSuccess
                                                )
                                                if (booking.locationAddress.isNotBlank()) {
                                                    Text(booking.locationAddress, style = MaterialTheme.typography.bodySmall)
                                                }
                                                if (booking.mapUrl.isNotBlank()) {
                                                    OutlinedButton(
                                                        onClick = {
                                                            runCatching {
                                                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(booking.mapUrl)))
                                                            }
                                                        },
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .heightIn(min = 48.dp)
                                                            .testTag("open_map_${booking.id}")
                                                    ) {
                                                        Icon(Icons.Rounded.Map, contentDescription = null)
                                                        Spacer(modifier = Modifier.width(6.dp))
                                                        Text("Buka Lokasi di Peta")
                                                    }
                                                }
                                            }
                                        }
                                    } else {
                                        // Meeting Link & Reminders for Online Class
                                        Button(
                                            onClick = {
                                                runCatching {
                                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(booking.meetingUrl)))
                                                }.onFailure {
                                                    viewModel.showMessage("Tautan kelas: ${booking.meetingUrl}")
                                                }
                                            },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = 48.dp)
                                                .testTag("join_meeting_${booking.id}")
                                        ) {
                                            Icon(Icons.Rounded.VideoCall, contentDescription = null)
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text("Buka ${if (booking.meetingProvider == "ZOOM") "Zoom" else "Google Meet"}")
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Icon(Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = SkyBluePrimary, modifier = Modifier.size(18.dp))
                                            Text("Pengingat H-1 & 1 Jam", style = MaterialTheme.typography.labelMedium)
                                        }
                                        Switch(
                                            checked = booking.reminderH1Scheduled && booking.reminder1hScheduled,
                                            onCheckedChange = { enabled ->
                                                viewModel.toggleBookingReminders(booking.id, enabled, enabled)
                                            }
                                        )
                                    }

                                    if (!booking.teacherNoteForParent.isNullOrBlank()) {
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = SkyBlueContainer.copy(alpha = 0.6f),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(modifier = Modifier.padding(10.dp)) {
                                                Text("Catatan Guru:", style = MaterialTheme.typography.labelMedium, color = SkyBluePrimary)
                                                Text(booking.teacherNoteForParent, style = MaterialTheme.typography.bodySmall)
                                            }
                                        }
                                    }

                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        if (booking.parentRating == null) {
                                            OutlinedButton(
                                                onClick = { ratingBooking = booking },
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Icon(Icons.Rounded.Star, contentDescription = null, modifier = Modifier.size(18.dp))
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text("Beri Rating Guru")
                                            }
                                        } else {
                                            Surface(
                                                shape = RoundedCornerShape(12.dp),
                                                color = SunnyGoldContainer,
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text(
                                                    text = "Rating Anda: ${booking.parentRating}/5 ★",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                                )
                                            }
                                        }

                                        if (canCancel && booking.status == "CONFIRMED") {
                                            OutlinedButton(
                                                onClick = { viewModel.cancelBooking(booking) },
                                                border = BorderStroke(1.dp, DangerRed)
                                            ) {
                                                Text("Batalkan (H-24)", color = DangerRed)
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
    }

    // Checkout Dialog for HELD Booking
    val checkoutBooking = uiState.bookings.firstOrNull { it.id == checkoutBookingId && it.status == "HELD" }
    if (checkoutBooking != null) {
        var gateway by remember { mutableStateOf("MIDTRANS") }
        var voucherCode by remember { mutableStateOf("") }
        val matchedVoucher = uiState.vouchers.firstOrNull {
            voucherCode.isNotBlank() && it.code.equals(voucherCode.trim(), ignoreCase = true)
        }
        val discount = IcourseDomainRules.calculateVoucherDiscount(checkoutBooking.priceIdr, matchedVoucher)
        val total = (checkoutBooking.priceIdr - discount).coerceAtLeast(0)

        AlertDialog(
            onDismissRequest = { checkoutBookingId = null },
            title = { Text("Pembayaran Kelas Live") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(checkoutBooking.sessionTitle, style = MaterialTheme.typography.titleSmall)
                    Text(
                        text = "Guru: ${checkoutBooking.teacherName}\nJadwal: ${formatEpochInTimezone(checkoutBooking.startEpochMs, tz)}",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text("Pilih Kanal Pembayaran", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("MIDTRANS" to "Midtrans (QRIS/VA)", "XENDIT" to "Xendit (E-Wallet/VA)").forEach { (id, label) ->
                            FilterChip(
                                selected = gateway == id,
                                onClick = { gateway = id },
                                label = { Text(label) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = voucherCode,
                        onValueChange = { voucherCode = it.uppercase() },
                        label = { Text("Kode Voucher (Opsional)") },
                        leadingIcon = { Icon(Icons.Rounded.LocalOffer, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = "Total Bayar: ${formatRupiahIdr(total)}",
                        style = MaterialTheme.typography.titleMedium,
                        color = SkyBluePrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.confirmBookingPayment(checkoutBooking, gateway, matchedVoucher)
                        checkoutBookingId = null
                    },
                    enabled = !uiState.isBusy,
                    modifier = Modifier.testTag("confirm_live_payment_button")
                ) {
                    Text("Konfirmasi Pembayaran")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { checkoutBookingId = null }) { Text("Tutup") }
            }
        )
    }

    // Teacher Rating Dialog
    ratingBooking?.let { bk ->
        var stars by remember { mutableIntStateOf(5) }
        var review by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { ratingBooking = null },
            title = { Text("Beri Rating ${bk.teacherName}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.Center, modifier = Modifier.fillMaxWidth()) {
                        (1..5).forEach { value ->
                            IconButton(onClick = { stars = value }) {
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = "Bintang $value",
                                    tint = if (value <= stars) Color(0xFFFFB800) else MaterialTheme.colorScheme.outline,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = review,
                        onValueChange = { review = it },
                        label = { Text("Ulasan Orang Tua (Opsional)") },
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.rateTeacher(bk.id, stars, review)
                        ratingBooking = null
                    }
                ) {
                    Text("Kirim Rating")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { ratingBooking = null }) { Text("Batal") }
            }
        )
    }
}
