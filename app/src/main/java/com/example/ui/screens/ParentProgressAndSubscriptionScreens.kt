package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CardMembership
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Discount
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.SubscriptionPlanEntity
import com.example.ui.IcourseUiState
import com.example.ui.components.ChildAvatarBadge
import com.example.ui.components.MetricPill
import com.example.ui.components.StudyLimitProgressBar
import com.example.ui.components.formatRupiahIdr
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

@Composable
fun ParentChildProgressScreen(
    state: IcourseUiState,
    initialChildId: String,
    onSelectChild: (String) -> Unit,
    onOpenSubscription: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    val activeChildId = state.selectedChildId ?: initialChildId
    val child = state.children.firstOrNull { it.id == activeChildId } ?: state.children.firstOrNull()
    val gradeMap = remember(state.allGrades) { state.allGrades.associateBy { it.id } }

    if (child == null) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Belum ada profil anak.", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(12.dp))
            Button(onClick = onBack) { Text("Kembali") }
        }
        return
    }

    val childChapters = remember(state.chapters, child.gradeId) {
        state.chapters.filter { it.gradeId == child.gradeId }
    }
    val childAttempts = remember(state.quizAttempts, child.id) {
        state.quizAttempts.filter { it.childId == child.id }.sortedByDescending { it.completedAtMs }
    }
    val unlockedBadgeIds = remember(state.childBadges, child.id) {
        state.unlockedBadgeIdsFor(child.id)
    }
    val completedChaptersCount = childChapters.count { ch ->
        val p = state.progressFor(child.id, ch.id)
        p?.videoCompleted == true && p.summaryRead && p.quizCompleted
    }
    val avgQuizScore = if (childAttempts.isEmpty()) 0 else childAttempts.map { it.scorePercent }.average().toInt()
    val chapterMap = remember(state.chapters) { state.chapters.associateBy { it.id } }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(state.children, key = { it.id }) { itemChild ->
                    FilterChip(
                        selected = itemChild.id == child.id,
                        onClick = { onSelectChild(itemChild.id) },
                        label = { Text(itemChild.nickname) },
                        leadingIcon = { ChildAvatarBadge(avatarKey = itemChild.avatarKey, size = 24.dp) }
                    )
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ChildAvatarBadge(avatarKey = child.avatarKey, size = 56.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(child.nickname, style = MaterialTheme.typography.titleLarge)
                            Text(
                                text = gradeMap[child.gradeId]?.name ?: child.gradeId,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        OutlinedButton(
                            onClick = { onOpenSubscription(child.id) },
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(if (state.hasActiveSubscription(child.id)) "Langganan Aktif" else "Aktifkan Paket")
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MetricPill(
                            label = "Bintang",
                            value = "${child.totalStars} ★",
                            containerColor = SunnyGoldContainer,
                            contentColor = OnSunnyGoldContainer,
                            modifier = Modifier.weight(1f)
                        )
                        MetricPill(
                            label = "Bab Tuntas",
                            value = "$completedChaptersCount/${childChapters.size}",
                            containerColor = LeafGreenContainer,
                            contentColor = OnLeafGreenContainer,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MetricPill(
                            label = "Lencana",
                            value = "${unlockedBadgeIds.size}/${state.badgeDefinitions.size}",
                            containerColor = SkyBlueContainer,
                            contentColor = SkyBluePrimary,
                            modifier = Modifier.weight(1f)
                        )
                        MetricPill(
                            label = "Rata-rata Kuis",
                            value = if (childAttempts.isEmpty()) "-" else "$avgQuizScore%",
                            containerColor = CoralOrangeContainer,
                            contentColor = OnCoralOrangeContainer,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    StudyLimitProgressBar(
                        usedMinutes = child.dailyUsedMinutes,
                        limitMinutes = child.dailyLimitMinutes
                    )
                }
            }
        }

        item {
            Text("Progres per Mata Pelajaran", style = MaterialTheme.typography.titleLarge)
        }

        items(state.subjects, key = { it.id }) { subject ->
            val subChapters = childChapters.filter { it.subjectId == subject.id }.sortedBy { it.orderIndex }
            val totalSteps = (subChapters.size * 3).coerceAtLeast(1)
            val doneSteps = subChapters.sumOf { ch ->
                val p = state.progressFor(child.id, ch.id)
                listOf(p?.videoCompleted == true, p?.summaryRead == true, p?.quizCompleted == true).count { it }
            }
            val pct = (doneSteps.toFloat() / totalSteps.toFloat()).coerceIn(0f, 1f)
            val (icon, bg, accent) = when (subject.iconKey) {
                "math" -> Triple(Icons.Rounded.Calculate, SkyBlueContainer, SkyBluePrimary)
                "science" -> Triple(Icons.Rounded.Science, LeafGreenContainer, LeafGreenSuccess)
                else -> Triple(Icons.Rounded.AutoStories, CoralOrangeContainer, CoralOrangeSecondary)
            }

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
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = bg,
                            contentColor = accent,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(icon, contentDescription = null)
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(subject.name, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "$doneSteps dari $totalSteps aktivitas selesai (${(pct * 100).toInt()}%)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    LinearProgressIndicator(
                        progress = { pct },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(99.dp)),
                        color = accent,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )

                    subChapters.forEach { ch ->
                        val p = state.progressFor(child.id, ch.id)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Bab ${ch.orderIndex}: ${ch.title}",
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = buildString {
                                    append(if (p?.videoCompleted == true) "V✓ " else "V- ")
                                    append(if (p?.summaryRead == true) "R✓ " else "R- ")
                                    append(if (p?.quizCompleted == true) "K:${p.bestQuizScore}%" else "K-")
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = SkyBluePrimary
                            )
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
            Text("Riwayat Kuis Berpembahasan", style = MaterialTheme.typography.titleLarge)
        }

        if (childAttempts.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Text(
                        text = "${child.nickname} belum mengerjakan kuis. Ajak anak mencoba Kuis Berpembahasan di Mode Siswa!",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(childAttempts.take(8), key = { it.id }) { attempt ->
                val chTitle = chapterMap[attempt.chapterId]?.title ?: attempt.chapterId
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
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(Icons.Rounded.Quiz, contentDescription = null, tint = CoralOrangeSecondary)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(chTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(
                                text = "Benar ${attempt.correctCount}/${attempt.totalQuestions} • ${formatShortDate(attempt.completedAtMs)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "${attempt.scorePercent}%",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (attempt.scorePercent >= 80) LeafGreenSuccess else SkyBluePrimary
                            )
                            Text(
                                text = "+${attempt.starsEarned} ★",
                                style = MaterialTheme.typography.labelSmall,
                                color = OnSunnyGoldContainer
                            )
                        }
                    }
                }
            }
        }

        val childNotes = state.notesForChild(child.id)
        item {
            Text("Catatan Perkembangan dari Guru", style = MaterialTheme.typography.titleLarge)
        }
        if (childNotes.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Text(
                        text = "Belum ada catatan perkembangan dari guru kelas live untuk ${child.nickname}. Catatan guru hanya dikirim ke dasbor Orang Tua (tanpa pesan pribadi ke anak).",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            val teacherMap = state.teachers.associateBy { it.id }
            val sessionMap = state.sessions.associateBy { it.id }
            items(childNotes, key = { it.id }) { note ->
                val tName = teacherMap[note.teacherId]?.displayName ?: note.teacherId
                val sTitle = sessionMap[note.sessionId]?.title ?: "Kelas Live"
                val attendance = state.sessionAttendances.firstOrNull {
                    it.sessionId == note.sessionId && it.childId == child.id
                }
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.testTag("parent_teacher_note_${note.id}")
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
                            Text(tName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = SkyBluePrimary)
                            if (attendance != null) {
                                Surface(
                                    shape = RoundedCornerShape(99.dp),
                                    color = if (attendance.status == "HADIR") LeafGreenContainer else SunnyGoldContainer
                                ) {
                                    Text(
                                        text = attendance.status.replace("_", " "),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (attendance.status == "HADIR") OnLeafGreenContainer else OnSunnyGoldContainer,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }
                        Text(sTitle, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(note.summaryNote, style = MaterialTheme.typography.bodySmall)
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = SkyBlueContainer.copy(alpha = 0.5f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Saran Latihan: ${note.nextStepNote}",
                                style = MaterialTheme.typography.labelSmall,
                                color = SkyBluePrimary,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ParentSubscriptionScreen(
    state: IcourseUiState,
    initialChildId: String?,
    onSelectChild: (String) -> Unit,
    onValidateVoucher: (code: String, planPriceIdr: Int) -> Unit,
    onClearVoucher: () -> Unit,
    onPurchaseSubscription: (childId: String, planId: String, voucherCode: String?) -> Unit,
    onCancelSubscription: (subscriptionId: String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    val activeChildId = state.selectedChildId ?: initialChildId ?: state.children.firstOrNull()?.id
    val child = state.children.firstOrNull { it.id == activeChildId } ?: state.children.firstOrNull()
    val plans = state.subscriptionPlans
    var selectedPlanId by remember(plans) {
        mutableStateOf(plans.firstOrNull { it.id == "SEMESTER" }?.id ?: plans.firstOrNull()?.id ?: "BULANAN")
    }
    var voucherInput by remember { mutableStateOf("") }
    var showBillingConfirmDialog by remember { mutableStateOf(false) }
    var showCancelConfirmDialog by remember { mutableStateOf(false) }

    if (child == null) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Tambahkan profil anak terlebih dahulu.", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(12.dp))
            Button(onClick = onBack) { Text("Kembali") }
        }
        return
    }

    val activeSub = state.activeSubscriptionFor(child.id)
    val selectedPlan: SubscriptionPlanEntity? = plans.firstOrNull { it.id == selectedPlanId }
    val appliedVoucher = state.voucherPreview
    val basePrice = selectedPlan?.priceIdr ?: 0
    val finalPrice = appliedVoucher?.finalPriceIdr ?: basePrice

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("Pilih Anak untuk Langganan", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(state.children, key = { it.id }) { itemChild ->
                    FilterChip(
                        selected = itemChild.id == child.id,
                        onClick = {
                            onSelectChild(itemChild.id)
                            onClearVoucher()
                        },
                        label = { Text(itemChild.nickname) },
                        leadingIcon = { ChildAvatarBadge(avatarKey = itemChild.avatarKey, size = 24.dp) },
                        modifier = Modifier.testTag("sub_child_chip_${itemChild.id}")
                    )
                }
            }
        }

        item {
            val activePlanName = activeSub?.let { sub ->
                plans.firstOrNull { it.id == sub.planId }?.name ?: sub.planId
            }
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (activeSub != null) LeafGreenContainer else SunnyGoldContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (activeSub != null) Icons.Rounded.Verified else Icons.Rounded.CardMembership,
                            contentDescription = null,
                            tint = if (activeSub != null) LeafGreenSuccess else OnSunnyGoldContainer
                        )
                        Text(
                            text = if (activeSub != null) "Langganan Aktif — ${child.nickname}"
                            else "${child.nickname} Belum Berlangganan",
                            style = MaterialTheme.typography.titleMedium,
                            color = if (activeSub != null) OnLeafGreenContainer else OnSunnyGoldContainer
                        )
                    }
                    if (activeSub != null) {
                        val remainingDays = TimeUnit.MILLISECONDS
                            .toDays((activeSub.endEpochMs - System.currentTimeMillis()).coerceAtLeast(0L))
                        Text(
                            text = "Paket: $activePlanName • Berlaku hingga ${formatShortDate(activeSub.endEpochMs)} (sisa $remainingDays hari) • Kanal: ${activeSub.paymentChannel}",
                            style = MaterialTheme.typography.bodySmall,
                            color = OnLeafGreenContainer
                        )
                        TextButton(
                            onClick = { showCancelConfirmDialog = true },
                            modifier = Modifier.testTag("cancel_subscription_button")
                        ) {
                            Text("Batalkan Langganan", color = DangerRed)
                        }
                    } else {
                        Text(
                            text = "Saat ini ${child.nickname} dapat mencoba Bab 1 secara gratis di setiap mapel. Aktifkan paket Bulanan atau Semester untuk membuka semua bab, video, rangkuman, dan kuis berpembahasan.",
                            style = MaterialTheme.typography.bodySmall,
                            color = OnSunnyGoldContainer
                        )
                    }
                }
            }
        }

        item {
            Text("Pilih Paket Belajar Mandiri", style = MaterialTheme.typography.titleLarge)
        }

        items(plans, key = { it.id }) { plan ->
            val isSelected = plan.id == selectedPlanId
            val isSemester = plan.id == "SEMESTER"
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isSelected) SkyBlueContainer.copy(alpha = 0.65f)
                    else MaterialTheme.colorScheme.surface
                ),
                border = BorderStroke(
                    width = if (isSelected) 2.dp else 1.dp,
                    color = if (isSelected) SkyBluePrimary else MaterialTheme.colorScheme.outline
                ),
                onClick = {
                    selectedPlanId = plan.id
                    onClearVoucher()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("plan_card_${plan.id}")
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(plan.name, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                        if (isSemester) {
                            Surface(
                                shape = RoundedCornerShape(99.dp),
                                color = CoralOrangeSecondary
                            ) {
                                Text(
                                    text = "Hemat 16%",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = "${formatRupiahIdr(plan.priceIdr)} / ${plan.durationDays} hari",
                        style = MaterialTheme.typography.headlineSmall,
                        color = SkyBluePrimary
                    )
                    Text(
                        text = "Akses penuh seluruh video, rangkuman, kuis berpembahasan, bintang & lencana • Product ID: ${plan.storeProductId}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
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
                        Text("Kode Voucher Promo (Opsional)", style = MaterialTheme.typography.titleMedium)
                    }
                    Text(
                        text = "Contoh voucher aktif: BELAJAR20 (diskon 20%) atau HEMAT25K (potongan Rp 25.000, min. Rp 100.000).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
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
                            modifier = Modifier
                                .weight(1f)
                                .testTag("voucher_input")
                        )
                        Button(
                            onClick = { onValidateVoucher(voucherInput, basePrice) },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .height(54.dp)
                                .testTag("apply_voucher_button")
                        ) {
                            Text("Pakai")
                        }
                    }
                    state.voucherError?.let { err ->
                        Text(err, style = MaterialTheme.typography.bodySmall, color = DangerRed)
                    }
                    if (appliedVoucher != null) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = LeafGreenContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Voucher ${appliedVoucher.voucher.code} aktif",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = OnLeafGreenContainer
                                )
                                Text(
                                    text = "-${formatRupiahIdr(appliedVoucher.discountIdr)}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = LeafGreenSuccess
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = SkyBlueContainer.copy(alpha = 0.45f))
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
                            color = SkyBluePrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "Khusus Orang Tua • Transaksi langganan digital menggunakan Google Play Billing sesuai kebijakan Play Store & UU PDP.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = { showBillingConfirmDialog = true },
                        enabled = selectedPlan != null,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("checkout_subscription_button")
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            if (activeSub != null) "Perpanjang / Ubah Paket via Play Billing"
                            else "Aktifkan Langganan via Play Billing"
                        )
                    }
                }
            }
        }
    }

    if (showBillingConfirmDialog && selectedPlan != null) {
        AlertDialog(
            onDismissRequest = { showBillingConfirmDialog = false },
            title = { Text("Konfirmasi Google Play Billing (Simulasi)") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Anak: ${child.nickname}", style = MaterialTheme.typography.bodyMedium)
                    Text("Paket: ${selectedPlan.name}", style = MaterialTheme.typography.bodyMedium)
                    Text("ID Produk Store: ${selectedPlan.storeProductId}", style = MaterialTheme.typography.bodySmall)
                    if (appliedVoucher != null) {
                        Text(
                            "Diskon Voucher (${appliedVoucher.voucher.code}): -${formatRupiahIdr(appliedVoucher.discountIdr)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = LeafGreenSuccess
                        )
                    }
                    Text(
                        "Total Bayar: ${formatRupiahIdr(finalPrice)}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = SkyBluePrimary
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onPurchaseSubscription(child.id, selectedPlan.id, appliedVoucher?.voucher?.code)
                        voucherInput = ""
                        showBillingConfirmDialog = false
                    },
                    modifier = Modifier.testTag("confirm_play_billing_button")
                ) {
                    Text("Konfirmasi & Aktifkan")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showBillingConfirmDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }

    if (showCancelConfirmDialog && activeSub != null) {
        AlertDialog(
            onDismissRequest = { showCancelConfirmDialog = false },
            title = { Text("Batalkan Langganan ${child.nickname}?") },
            text = {
                Text("Setelah dibatalkan, akses Bab 2 dan seterusnya akan kembali terkunci hingga Anda berlangganan lagi. Progres & bintang anak tetap tersimpan aman.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        onCancelSubscription(activeSub.id)
                        showCancelConfirmDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DangerRed)
                ) {
                    Text("Ya, Batalkan")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showCancelConfirmDialog = false }) {
                    Text("Tidak")
                }
            }
        )
    }
}

private fun formatShortDate(epochMs: Long): String {
    val formatter = SimpleDateFormat("dd MMM yyyy", Locale("id", "ID"))
    return formatter.format(Date(epochMs))
}
