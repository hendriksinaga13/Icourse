package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.remote.IcourseDomainRules
import com.example.ui.IcourseUiState
import com.example.ui.IcourseViewModel
import com.example.ui.components.ChildAvatarBadge
import com.example.ui.components.MetricPill
import com.example.ui.components.badgeVisualForKey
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

@Composable
fun ParentProgressReportDialog(
    uiState: IcourseUiState,
    onDismiss: () -> Unit
) {
    var selectedChildId by remember(uiState.children) {
        mutableStateOf(uiState.activeChild?.id)
    }
    val child = uiState.children.firstOrNull { it.id == selectedChildId } ?: uiState.activeChild

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(26.dp),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Laporan Progres Anak", style = MaterialTheme.typography.titleLarge)
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Tutup laporan")
                    }
                }

                if (child == null) {
                    Text(
                        text = "Tambahkan profil anak terlebih dahulu untuk melihat laporan perkembangan belajar.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    if (uiState.children.size > 1) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(uiState.children, key = { it.id }) { item ->
                                FilterChip(
                                    selected = item.id == child.id,
                                    onClick = { selectedChildId = item.id },
                                    label = { Text(item.nickname) }
                                )
                            }
                        }
                    }

                    val childProgress = uiState.progressForChild(child.id)
                    val videosDone = childProgress.count { it.videoCompleted }
                    val quizzesDone = childProgress.count { it.quizCompleted }
                    val avgQuiz = childProgress.filter { it.quizCompleted }
                        .takeIf { it.isNotEmpty() }
                        ?.map { it.bestQuizScore }
                        ?.average()
                        ?.toInt() ?: 0
                    val badges = IcourseDomainRules.evaluateBadges(childProgress, child.totalStars)
                    val teacherNotes = uiState.bookings.filter {
                        it.childId == child.id && !it.teacherNoteForParent.isNullOrBlank()
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ChildAvatarBadge(avatarKey = child.avatarKey, size = 50.dp)
                        Column {
                            Text(child.nickname, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "Total ${child.totalStars} bintang • ${badges.count { it.unlocked }}/${badges.size} lencana",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MetricPill("Video Selesai", "$videosDone", SkyBlueContainer, SkyBluePrimary, Modifier.weight(1f))
                        MetricPill("Kuis Selesai", "$quizzesDone", CoralOrangeContainer, CoralOrangeSecondary, Modifier.weight(1f))
                        MetricPill("Rata-rata Kuis", "$avgQuiz%", LeafGreenContainer, LeafGreenSuccess, Modifier.weight(1f))
                    }

                    Text("Lencana Pencapaian", style = MaterialTheme.typography.titleMedium)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        badges.forEach { badge ->
                            val (icon, bg, tint) = badgeVisualForKey(badge.iconKey)
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (badge.unlocked) bg else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = null,
                                        tint = if (badge.unlocked) tint else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(badge.title, style = MaterialTheme.typography.titleSmall)
                                        Text(
                                            text = badge.description,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    if (badge.unlocked) {
                                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = LeafGreenSuccess)
                                    }
                                }
                            }
                        }
                    }

                    if (teacherNotes.isNotEmpty()) {
                        Text("Catatan Guru untuk Orang Tua", style = MaterialTheme.typography.titleMedium)
                        teacherNotes.forEach { bk ->
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "${bk.sessionTitle} • ${bk.teacherName}",
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                    Text(
                                        text = bk.teacherNoteForParent.orEmpty(),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ParentSubscriptionAndBillingDialog(
    uiState: IcourseUiState,
    viewModel: IcourseViewModel,
    onDismiss: () -> Unit
) {
    var selectedChildId by remember(uiState.children) { mutableStateOf(uiState.activeChild?.id) }
    var voucherInput by remember { mutableStateOf("") }
    val child = uiState.children.firstOrNull { it.id == selectedChildId } ?: uiState.activeChild
    val tz = uiState.userProfile?.timezone ?: "WIB"

    val matchedVoucher = remember(voucherInput, uiState.vouchers) {
        val code = voucherInput.trim().uppercase()
        if (code.isEmpty()) null else uiState.vouchers.firstOrNull { it.code.uppercase() == code }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(26.dp),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Langganan & Invoice", style = MaterialTheme.typography.titleLarge)
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Tutup langganan")
                    }
                }

                if (child == null) {
                    Text(
                        text = "Tambahkan profil anak terlebih dahulu untuk mengaktifkan paket belajar mandiri.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                } else {
                    if (uiState.children.size > 1) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(uiState.children, key = { it.id }) { item ->
                                FilterChip(
                                    selected = item.id == child.id,
                                    onClick = { selectedChildId = item.id },
                                    label = { Text(item.nickname) }
                                )
                            }
                        }
                    }

                    val activeSub = uiState.subscriptions.firstOrNull {
                        it.childId == child.id && it.status == "ACTIVE" && it.endEpochMs >= System.currentTimeMillis()
                    }

                    if (activeSub != null) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = LeafGreenContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "Aktif: ${activeSub.planName}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = LeafGreenSuccess
                                )
                                Text(
                                    text = "Berlaku hingga ${formatEpochInTimezone(activeSub.endEpochMs, tz)}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                OutlinedButton(
                                    onClick = { viewModel.cancelSubscription(activeSub.id) },
                                    border = BorderStroke(1.dp, DangerRed)
                                ) {
                                    Text("Batalkan Perpanjangan", color = DangerRed)
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = voucherInput,
                        onValueChange = { voucherInput = it.uppercase() },
                        label = { Text("Kode Voucher Promo (Opsional)") },
                        leadingIcon = { Icon(Icons.Rounded.LocalOffer, contentDescription = null) },
                        singleLine = true,
                        supportingText = {
                            if (voucherInput.isNotBlank()) {
                                Text(
                                    if (matchedVoucher != null) "Voucher ${matchedVoucher.code} valid!"
                                    else "Voucher belum ditemukan atau tidak aktif."
                                )
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("subscription_voucher_input")
                    )

                    IcourseDomainRules.subscriptionPlans.forEach { plan ->
                        val discount = IcourseDomainRules.calculateVoucherDiscount(plan.priceIdr, matchedVoucher)
                        val finalPrice = (plan.priceIdr - discount).coerceAtLeast(0)
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(plan.planName, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                                    Surface(
                                        shape = RoundedCornerShape(99.dp),
                                        color = SunnyGoldContainer
                                    ) {
                                        Text(
                                            text = plan.badgeLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color(0xFF4A3200),
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = plan.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = formatRupiahIdr(finalPrice),
                                            style = MaterialTheme.typography.titleMedium,
                                            color = SkyBluePrimary,
                                            fontWeight = FontWeight.Bold
                                        )
                                        if (discount > 0) {
                                            Text(
                                                text = "Hemat ${formatRupiahIdr(discount)}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = LeafGreenSuccess
                                            )
                                        }
                                    }
                                    Button(
                                        onClick = { viewModel.subscribeChild(child, plan, matchedVoucher) },
                                        enabled = !uiState.isBusy,
                                        modifier = Modifier.testTag("subscribe_${plan.planId.lowercase()}")
                                    ) {
                                        Text("Aktifkan (Play Billing)")
                                    }
                                }
                            }
                        }
                    }

                    HorizontalDivider()

                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.ReceiptLong, contentDescription = null, tint = SkyBluePrimary)
                        Text("Riwayat Invoice & Refund", style = MaterialTheme.typography.titleMedium)
                    }

                    if (uiState.invoices.isEmpty()) {
                        Text(
                            text = "Belum ada invoice tercatat.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        uiState.invoices.forEach { inv ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(inv.itemTitle, style = MaterialTheme.typography.bodyMedium)
                                        Text(
                                            text = "${inv.invoiceNumber} • ${inv.paymentGateway} • ${inv.status}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Text(
                                        text = formatRupiahIdr(inv.totalIdr),
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    if (uiState.refundRequests.isNotEmpty()) {
                        Text("Status Permohonan Refund", style = MaterialTheme.typography.titleSmall)
                        uiState.refundRequests.forEach { ref ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = CoralOrangeContainer.copy(alpha = 0.55f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = "${ref.reasonType} • ${formatRupiahIdr(ref.refundAmountIdr)} • ${ref.status}",
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                    Text(ref.reasonDetail, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
