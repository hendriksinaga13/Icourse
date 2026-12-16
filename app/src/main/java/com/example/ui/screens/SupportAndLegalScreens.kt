package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.GppGood
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.Update
import androidx.compose.material.icons.rounded.WarningAmber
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
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.legal.LegalDocumentTab
import com.example.data.legal.LegalDocumentsContent
import com.example.data.legal.SupportContactHelper
import com.example.data.legal.SupportTopic
import com.example.data.local.UserRole
import com.example.ui.IcourseUiState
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

private fun copyToClipboard(context: Context, label: String, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    clipboard?.setPrimaryClip(ClipData.newPlainText(label, text))
}

internal fun openWhatsAppSupportOrNotify(
    context: Context,
    topic: SupportTopic,
    userName: String,
    userRole: UserRole,
    timezone: String,
    referenceCode: String? = null,
    extraDetail: String? = null,
    onShowInfo: (String) -> Unit
) {
    val uriString = SupportContactHelper.buildWhatsAppSupportUri(
        topic = topic,
        userName = userName,
        userRole = userRole,
        timezone = timezone,
        referenceCode = referenceCode,
        extraDetail = extraDetail
    )
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(uriString))
    val launched = runCatching { context.startActivity(intent) }.isSuccess
    if (!launched) {
        copyToClipboard(context, "CS WhatsApp icourse", LegalDocumentsContent.CS_WHATSAPP_DISPLAY)
        onShowInfo(
            "Aplikasi WhatsApp tidak tersedia di perangkat. Nomor CS ${LegalDocumentsContent.CS_WHATSAPP_DISPLAY} disalin ke clipboard."
        )
    }
}

@Composable
fun ParentHelpAndSafetyTab(
    state: IcourseUiState,
    onOpenLegalDocuments: (LegalDocumentTab) -> Unit,
    onAcknowledgeLatestLegal: () -> Unit,
    onToggleDefaultRecording: (Boolean) -> Unit,
    onSubmitReport: (category: String, description: String, targetReference: String?, onSuccess: (String) -> Unit) -> Unit,
    onRequestDataExport: () -> Unit,
    onDismissDataExport: () -> Unit,
    onSubmitDataPrivacyRequest: (requestType: String, targetChildId: String?, notes: String, onSuccess: () -> Unit) -> Unit,
    onShowInfo: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val tzCode = state.parent?.timezone ?: "WIB"
    val parentName = state.parent?.fullName ?: "Orang Tua"

    var selectedTopic by remember { mutableStateOf(LegalDocumentsContent.supportTopics.first()) }
    var faqQuery by remember { mutableStateOf("") }
    var selectedFaqCategory by remember { mutableStateOf("Semua") }
    var expandedFaqId by remember(state.faqs) { mutableStateOf(state.faqs.firstOrNull()?.id) }
    var showReportDialog by remember { mutableStateOf(false) }
    var showPrivacyRequestDialog by remember { mutableStateOf(false) }

    val faqCategories = remember(state.faqs) {
        listOf("Semua") + state.faqs.map { it.category }.distinct()
    }

    val filteredFaqs = remember(state.faqs, faqQuery, selectedFaqCategory) {
        val q = faqQuery.trim().lowercase()
        state.faqs.filter { faq ->
            val matchCat = selectedFaqCategory == "Semua" || faq.category == selectedFaqCategory
            val matchQuery = q.isEmpty() ||
                faq.question.lowercase().contains(q) ||
                faq.answer.lowercase().contains(q) ||
                faq.category.lowercase().contains(q)
            matchCat && matchQuery
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Status Persetujuan UU PDP & Dokumen Legal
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
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.GppGood, contentDescription = null, tint = LeafGreenSuccess)
                        Text("Persetujuan & Kepatuhan UU PDP", style = MaterialTheme.typography.titleMedium)
                    }
                    Text(
                        text = "Versi disetujui: ${state.consent?.privacyVersion ?: LegalDocumentsContent.PRIVACY_VERSION} • ${state.consent?.termsVersion ?: LegalDocumentsContent.TERMS_VERSION}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    state.consent?.pdpAcceptedAt?.let { acceptedAt ->
                        Text(
                            text = "Disetujui pada: ${formatEpochInTimezone(acceptedAt, tzCode)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = SkyBluePrimary
                        )
                    }

                    if (state.hasPendingLegalUpdate) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = SunnyGoldContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "Pembaruan Dokumen Resmi (${LegalDocumentsContent.TERMS_VERSION} & ${LegalDocumentsContent.PRIVACY_VERSION})",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = OnSunnyGoldContainer
                                )
                                Text(
                                    text = "Syarat Layanan & Kebijakan Privasi UU PDP telah diperbarui untuk melengkapi Portal Hak Subjek Data & SLA Pusat Bantuan.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OnSunnyGoldContainer
                                )
                                Button(
                                    onClick = onAcknowledgeLatestLegal,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("acknowledge_latest_legal_button")
                                ) {
                                    Icon(Icons.Rounded.Update, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Setujui Versi Terbaru")
                                }
                            }
                        }
                    }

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

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { onOpenLegalDocuments(LegalDocumentTab.TERMS) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("open_terms_screen_button")
                        ) {
                            Icon(Icons.Rounded.Gavel, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Syarat Layanan")
                        }
                        OutlinedButton(
                            onClick = { onOpenLegalDocuments(LegalDocumentTab.PRIVACY) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("open_privacy_screen_button")
                        ) {
                            Icon(Icons.Rounded.PrivacyTip, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Privasi UU PDP")
                        }
                    }
                }
            }
        }

        // 2. Layanan CS WhatsApp Resmi & Tombol Lapor Cepat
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
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.SupportAgent, contentDescription = null, tint = LeafGreenSuccess)
                        Column(modifier = Modifier.weight(1f)) {
                            Text("CS WhatsApp Resmi icourse", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "${LegalDocumentsContent.CS_WHATSAPP_DISPLAY} • ${LegalDocumentsContent.CS_OPERATING_HOURS}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Text("Pilih Topik Bantuan Cepat:", style = MaterialTheme.typography.labelLarge)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(LegalDocumentsContent.supportTopics, key = { it.id }) { topic ->
                            FilterChip(
                                selected = selectedTopic.id == topic.id,
                                onClick = { selectedTopic = topic },
                                label = { Text(topic.label) },
                                modifier = Modifier.testTag("cs_topic_chip_${topic.id}")
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SkyBlueContainer.copy(alpha = 0.5f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = selectedTopic.slaLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = SkyBluePrimary
                            )
                            Text(
                                text = selectedTopic.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                openWhatsAppSupportOrNotify(
                                    context = context,
                                    topic = selectedTopic,
                                    userName = parentName,
                                    userRole = UserRole.PARENT,
                                    timezone = tzCode,
                                    onShowInfo = onShowInfo
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = LeafGreenSuccess),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("cs_whatsapp_button")
                        ) {
                            Icon(Icons.Rounded.SupportAgent, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("CS WhatsApp")
                        }

                        OutlinedButton(
                            onClick = {
                                copyToClipboard(context, "Nomor CS icourse", LegalDocumentsContent.CS_WHATSAPP_DISPLAY)
                                onShowInfo("Nomor CS ${LegalDocumentsContent.CS_WHATSAPP_DISPLAY} disalin ke clipboard.")
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .height(50.dp)
                                .testTag("copy_cs_number_button")
                        ) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Salin No.")
                        }
                    }

                    Button(
                        onClick = { showReportDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = CoralOrangeSecondary),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("open_report_dialog_button")
                    ) {
                        Icon(Icons.Rounded.Flag, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Tombol Lapor Kendala & Keamanan (Bertiket)")
                    }
                }
            }
        }

        // 3. FAQ Interaktif (Pencarian & Filter Kategori)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Pertanyaan Umum (FAQ)", style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = "${filteredFaqs.size} topik",
                        style = MaterialTheme.typography.labelMedium,
                        color = SkyBluePrimary
                    )
                }

                OutlinedTextField(
                    value = faqQuery,
                    onValueChange = { faqQuery = it },
                    label = { Text("Cari kata kunci FAQ (mis. refund, UU PDP, PIN, voucher)") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    trailingIcon = {
                        if (faqQuery.isNotEmpty()) {
                            IconButton(onClick = { faqQuery = "" }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Bersihkan pencarian")
                            }
                        }
                    },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("faq_search_input")
                )

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(faqCategories, key = { it }) { cat ->
                        FilterChip(
                            selected = selectedFaqCategory == cat,
                            onClick = { selectedFaqCategory = cat },
                            label = { Text(cat) },
                            modifier = Modifier.testTag("faq_cat_chip_$cat")
                        )
                    }
                }
            }
        }

        if (filteredFaqs.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Tidak ditemukan FAQ untuk \"$faqQuery\".", style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = "Hubungi CS WhatsApp kami agar tim dapat membantu langsung.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedButton(
                            onClick = {
                                openWhatsAppSupportOrNotify(
                                    context = context,
                                    topic = selectedTopic,
                                    userName = parentName,
                                    userRole = UserRole.PARENT,
                                    timezone = tzCode,
                                    extraDetail = faqQuery,
                                    onShowInfo = onShowInfo
                                )
                            }
                        ) {
                            Text("Tanyakan ke CS WhatsApp")
                        }
                    }
                }
            }
        } else {
            items(filteredFaqs, key = { it.id }) { faq ->
                val expanded = expandedFaqId == faq.id
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .clickable { expandedFaqId = if (expanded) null else faq.id }
                        .testTag("faq_item_${faq.id}")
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
        }

        // 4. Portal Hak Subjek Data UU PDP (Pasal 5-13)
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = LeafGreenContainer.copy(alpha = 0.45f)),
                border = BorderStroke(1.dp, LeafGreenSuccess.copy(alpha = 0.4f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.Shield, contentDescription = null, tint = LeafGreenSuccess)
                        Text("Portal Hak Subjek Data UU PDP", style = MaterialTheme.typography.titleMedium)
                    }
                    Text(
                        text = "Sesuai Pasal 5–13 UU No. 27 Tahun 2022, Orang Tua dapat melihat salinan data keluarga, mencabut izin rekaman privat, atau mengajukan penghapusan profil anak. PPDP: ${LegalDocumentsContent.DPO_EMAIL}.",
                        style = MaterialTheme.typography.bodySmall,
                        color = OnLeafGreenContainer
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onRequestDataExport,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("pdp_export_data_button")
                        ) {
                            Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Salinan Data Saya")
                        }
                        Button(
                            onClick = { showPrivacyRequestDialog = true },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("pdp_submit_request_button")
                        ) {
                            Text("Ajukan Hak Data")
                        }
                    }
                }
            }
        }

        if (state.dataPrivacyRequests.isNotEmpty()) {
            item { Text("Riwayat Permintaan Hak Data UU PDP", style = MaterialTheme.typography.titleMedium) }
            items(state.dataPrivacyRequests, key = { it.id }) { req ->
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
                            Text(
                                text = req.requestType.replace("_", " "),
                                style = MaterialTheme.typography.labelLarge,
                                color = SkyBluePrimary
                            )
                            Text(
                                text = req.status,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (req.status == "SELESAI") LeafGreenSuccess else CoralOrangeSecondary
                            )
                        }
                        Text(req.notes, style = MaterialTheme.typography.bodySmall)
                        Text(
                            text = formatEpochInTimezone(req.createdAtMs, tzCode),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        req.responseNote?.let { note ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = LeafGreenContainer.copy(alpha = 0.6f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Tanggapan PPDP/Admin: $note",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OnLeafGreenContainer,
                                    modifier = Modifier.padding(8.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 5. Riwayat Laporan Keamanan & Pengaduan
        if (state.safetyReports.isNotEmpty()) {
            item { Text("Riwayat Tiket Laporan Keamanan & Pengaduan", style = MaterialTheme.typography.titleLarge) }
            items(state.safetyReports, key = { it.id }) { report ->
                val ticketLabel = report.ticketCode.ifBlank { report.id.uppercase() }
                val priorityColor = when (report.priority) {
                    "DARURAT" -> DangerRed
                    "TINGGI" -> CoralOrangeSecondary
                    else -> SkyBluePrimary
                }
                val priorityBg = when (report.priority) {
                    "DARURAT" -> DangerRedContainer
                    "TINGGI" -> CoralOrangeContainer
                    else -> SkyBlueContainer
                }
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
                            Text(
                                text = "$ticketLabel • ${report.category.replace("_", " ")}",
                                style = MaterialTheme.typography.labelLarge,
                                color = SkyBluePrimary,
                                modifier = Modifier.weight(1f)
                            )
                            Surface(
                                shape = RoundedCornerShape(99.dp),
                                color = priorityBg
                            ) {
                                Text(
                                    text = report.priority,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = priorityColor,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Pelapor: ${report.reporterRole} • ${formatEpochInTimezone(report.createdAt, tzCode)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = report.status,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (report.status == "SELESAI") LeafGreenSuccess else CoralOrangeSecondary
                            )
                        }

                        report.targetReference?.let { ref ->
                            Text(
                                text = "Referensi: $ref",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Text(report.description, style = MaterialTheme.typography.bodySmall)

                        report.adminResponseNote?.let { response ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = LeafGreenContainer.copy(alpha = 0.65f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Tanggapan Resmi Admin: $response",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OnLeafGreenContainer,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }

                        TextButton(
                            onClick = {
                                val topicForCat = LegalDocumentsContent.supportTopics.firstOrNull {
                                    it.id == report.category
                                } ?: LegalDocumentsContent.supportTopics.first()
                                openWhatsAppSupportOrNotify(
                                    context = context,
                                    topic = topicForCat,
                                    userName = parentName,
                                    userRole = UserRole.PARENT,
                                    timezone = tzCode,
                                    referenceCode = ticketLabel,
                                    extraDetail = "Tindak lanjut tiket $ticketLabel: ${report.description}",
                                    onShowInfo = onShowInfo
                                )
                            }
                        ) {
                            Icon(Icons.Rounded.SupportAgent, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Tindak Lanjuti via CS WhatsApp")
                        }
                    }
                }
            }
        }
    }

    if (showReportDialog) {
        SafetyReportDialog(
            reporterLabel = "Orang Tua",
            onSubmit = { category, desc, ref ->
                onSubmitReport(category, desc, ref) {
                    showReportDialog = false
                }
            },
            onDismiss = { showReportDialog = false }
        )
    }

    if (showPrivacyRequestDialog) {
        DataPrivacyRequestDialog(
            children = state.children,
            onSubmit = { type, childId, notes ->
                onSubmitDataPrivacyRequest(type, childId, notes) {
                    showPrivacyRequestDialog = false
                }
            },
            onDismiss = { showPrivacyRequestDialog = false }
        )
    }

    state.exportedPdpSummary?.let { summary ->
        AlertDialog(
            onDismissRequest = onDismissDataExport,
            title = { Text("Salinan Data Pribadi Keluarga (UU PDP)") },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = summary,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.testTag("pdp_export_summary_text")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        copyToClipboard(context, "Ekspor Data UU PDP icourse", summary)
                        onShowInfo("Salinan data keluarga disalin ke clipboard.")
                        onDismissDataExport()
                    },
                    modifier = Modifier.testTag("copy_pdp_export_button")
                ) {
                    Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Salin Data")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = onDismissDataExport) {
                    Text("Tutup")
                }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SafetyReportDialog(
    onSubmit: (category: String, description: String, targetReference: String?) -> Unit,
    onDismiss: () -> Unit,
    initialCategory: String = "KEAMANAN_ANAK",
    initialTargetReference: String = "",
    reporterLabel: String = "Orang Tua"
) {
    val categories = listOf("KEAMANAN_ANAK", "GURU", "MATERI", "PEMBAYARAN", "TEKNIS")
    var selectedCategory by remember(initialCategory) { mutableStateOf(initialCategory) }
    var targetReference by remember(initialTargetReference) { mutableStateOf(initialTargetReference) }
    var description by remember { mutableStateOf("") }

    val priority = SupportContactHelper.priorityForCategory(selectedCategory)
    val slaText = SupportContactHelper.slaForCategory(selectedCategory)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Laporkan Kendala atau Keamanan ($reporterLabel)") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (priority == "DARURAT") DangerRedContainer else SkyBlueContainer.copy(alpha = 0.6f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (priority == "DARURAT") Icons.Rounded.WarningAmber else Icons.AutoMirrored.Rounded.HelpOutline,
                            contentDescription = null,
                            tint = if (priority == "DARURAT") DangerRed else SkyBluePrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Prioritas $priority • $slaText",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (priority == "DARURAT") DangerRed else SkyBluePrimary
                        )
                    }
                }

                Text("Pilih kategori laporan:", style = MaterialTheme.typography.labelLarge)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    categories.forEach { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat.replace("_", " ")) },
                            modifier = Modifier.testTag("report_cat_chip_$cat")
                        )
                    }
                }

                OutlinedTextField(
                    value = targetReference,
                    onValueChange = { targetReference = it },
                    label = { Text("Referensi terkait (opsional: nama guru / bab / ID pesanan)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Detail laporan (min. 10 karakter)") },
                    supportingText = { Text("${description.trim().length}/10 karakter minimum") },
                    minLines = 3,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("safety_report_description_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(selectedCategory, description, targetReference.ifBlank { null }) },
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DataPrivacyRequestDialog(
    children: List<com.example.data.local.ChildProfileEntity>,
    onSubmit: (requestType: String, targetChildId: String?, notes: String) -> Unit,
    onDismiss: () -> Unit
) {
    val types = listOf(
        "EKSPOR_DATA" to "Ekspor Data",
        "PERBAIKAN_DATA" to "Perbaikan Data",
        "CABUT_PERSETUJUAN_REKAMAN" to "Cabut Izin Rekaman",
        "HAPUS_DATA_ANAK" to "Hapus Profil Anak"
    )
    var selectedType by remember { mutableStateOf(types.first().first) }
    var selectedChildId by remember(children) { mutableStateOf(children.firstOrNull()?.id) }
    var notes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Ajukan Hak Subjek Data UU PDP") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Jenis Hak UU PDP:", style = MaterialTheme.typography.labelLarge)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    types.forEach { (key, label) ->
                        FilterChip(
                            selected = selectedType == key,
                            onClick = { selectedType = key },
                            label = { Text(label) }
                        )
                    }
                }
                if (children.isNotEmpty() && selectedType in listOf("HAPUS_DATA_ANAK", "CABUT_PERSETUJUAN_REKAMAN", "PERBAIKAN_DATA")) {
                    Text("Terkait Profil Anak:", style = MaterialTheme.typography.labelLarge)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        children.forEach { child ->
                            FilterChip(
                                selected = selectedChildId == child.id,
                                onClick = { selectedChildId = child.id },
                                label = { Text(child.nickname) }
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Alasan atau detail permintaan (min. 5 karakter)") },
                    minLines = 2,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("pdp_request_notes_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(selectedType, selectedChildId, notes) },
                modifier = Modifier.testTag("pdp_confirm_request_button")
            ) {
                Text("Ajukan Sekarang")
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
fun LegalDocumentsScreen(
    initialTab: LegalDocumentTab = LegalDocumentTab.SUMMARY,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }
    LegalDocumentsContentBody(
        initialTab = initialTab,
        modifier = modifier.fillMaxSize()
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LegalDocumentsFullDialog(
    initialTab: LegalDocumentTab = LegalDocumentTab.SUMMARY,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Syarat Layanan & Privasi UU PDP") },
                    navigationIcon = {
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Tutup")
                        }
                    },
                    actions = {
                        TextButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("close_legal_dialog_button")
                        ) {
                            Text("Saya Mengerti")
                        }
                    }
                )
            }
        ) { innerPadding ->
            LegalDocumentsContentBody(
                initialTab = initialTab,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            )
        }
    }
}

@Composable
fun LegalDocumentsContentBody(
    initialTab: LegalDocumentTab = LegalDocumentTab.SUMMARY,
    modifier: Modifier = Modifier
) {
    var activeTab by remember(initialTab) { mutableStateOf(initialTab) }
    var searchQuery by remember { mutableStateOf("") }

    val cleanQuery = searchQuery.trim().lowercase()
    val filteredTerms = remember(cleanQuery) {
        if (cleanQuery.isEmpty()) LegalDocumentsContent.termsOfServiceArticles
        else LegalDocumentsContent.termsOfServiceArticles.filter { art ->
            art.title.lowercase().contains(cleanQuery) ||
                art.summary.lowercase().contains(cleanQuery) ||
                art.paragraphs.any { it.lowercase().contains(cleanQuery) }
        }
    }
    val filteredPrivacy = remember(cleanQuery) {
        if (cleanQuery.isEmpty()) LegalDocumentsContent.privacyPolicyPdpArticles
        else LegalDocumentsContent.privacyPolicyPdpArticles.filter { art ->
            art.title.lowercase().contains(cleanQuery) ||
                art.summary.lowercase().contains(cleanQuery) ||
                art.paragraphs.any { it.lowercase().contains(cleanQuery) }
        }
    }

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = SkyBlueContainer.copy(alpha = 0.55f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "${LegalDocumentsContent.COMPANY_NAME} (${LegalDocumentsContent.BRAND_NAME})",
                        style = MaterialTheme.typography.titleMedium,
                        color = SkyBluePrimary
                    )
                    Text(
                        text = "Syarat Layanan: ${LegalDocumentsContent.TERMS_VERSION} • Privasi: ${LegalDocumentsContent.PRIVACY_VERSION}",
                        style = MaterialTheme.typography.labelLarge
                    )
                    Text(
                        text = "Berlaku efektif: ${LegalDocumentsContent.EFFECTIVE_DATE_LABEL} • PPDP/DPO: ${LegalDocumentsContent.DPO_EMAIL}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LegalTabChip(
                    label = "Ringkasan",
                    selected = activeTab == LegalDocumentTab.SUMMARY,
                    onClick = { activeTab = LegalDocumentTab.SUMMARY },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("legal_tab_summary")
                )
                LegalTabChip(
                    label = "Syarat (9 Pasal)",
                    selected = activeTab == LegalDocumentTab.TERMS,
                    onClick = { activeTab = LegalDocumentTab.TERMS },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("legal_tab_terms")
                )
                LegalTabChip(
                    label = "Privasi UU PDP",
                    selected = activeTab == LegalDocumentTab.PRIVACY,
                    onClick = { activeTab = LegalDocumentTab.PRIVACY },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("legal_tab_privacy")
                )
            }
        }

        if (activeTab != LegalDocumentTab.SUMMARY) {
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = { Text("Cari pasal atau topik hukum...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("legal_search_input")
                )
            }
        }

        when (activeTab) {
            LegalDocumentTab.SUMMARY -> {
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("Ringkasan 1 Menit untuk Orang Tua", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "• Kepatuhan UU No. 27 Tahun 2022 (UU PDP): Data anak berstatus Data Pribadi Spesifik yang hanya diproses setelah persetujuan eksplisit Orang Tua.",
                                style = MaterialTheme.typography.bodySmall
                            )
                            Text(
                                text = "• Keamanan Mutlak Anak: 0 iklan pihak ketiga, 0 pesan pribadi (DM) dengan guru/pengguna lain, serta gerbang PIN Orang Tua.",
                                style = MaterialTheme.typography.bodySmall
                            )
                            Text(
                                text = "• Transparansi Layanan: 15 menit tahan slot kelas live, jadwal otomatis WIB/WITA/WIT, dan refund 100% bila pembatalan > 24 jam atau guru berhalangan.",
                                style = MaterialTheme.typography.bodySmall
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { activeTab = LegalDocumentTab.TERMS },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Baca 9 Pasal Syarat")
                                }
                                OutlinedButton(
                                    onClick = { activeTab = LegalDocumentTab.PRIVACY },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Baca 10 Pasal PDP")
                                }
                            }
                        }
                    }
                }

                item {
                    Text("Matriks Minimasi Data Anak (UU PDP)", style = MaterialTheme.typography.titleLarge)
                }

                items(LegalDocumentsContent.childDataMinimizationMatrix, key = { it.dataType }) { item ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (item.collected) LeafGreenContainer.copy(alpha = 0.55f)
                            else DangerRedContainer.copy(alpha = 0.45f)
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = if (item.collected) Icons.Rounded.CheckCircle else Icons.Rounded.Block,
                                contentDescription = null,
                                tint = if (item.collected) LeafGreenSuccess else DangerRed,
                                modifier = Modifier.size(20.dp)
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "${if (item.collected) "Dikumpulkan Minimal" else "TIDAK Dikumpulkan"}: ${item.dataType}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = item.purposeOrReason,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            LegalDocumentTab.TERMS -> {
                items(filteredTerms, key = { it.number }) { article ->
                    LegalArticleCard(article = article)
                }
            }

            LegalDocumentTab.PRIVACY -> {
                items(filteredPrivacy, key = { it.number }) { article ->
                    LegalArticleCard(article = article)
                }
            }
        }
    }
}

@Composable
private fun LegalTabChip(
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

@Composable
private fun LegalArticleCard(article: com.example.data.legal.LegalArticle) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = article.title,
                style = MaterialTheme.typography.titleMedium,
                color = SkyBluePrimary
            )
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = SkyBlueContainer.copy(alpha = 0.45f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = article.summary,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(10.dp)
                )
            }
            article.paragraphs.forEach { para ->
                Text(
                    text = para,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}
