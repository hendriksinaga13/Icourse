package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.ReportProblem
import androidx.compose.material.icons.rounded.Shield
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
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.example.data.remote.FaqItemDoc
import com.example.ui.IcourseUiState
import com.example.ui.IcourseViewModel
import com.example.ui.theme.CoralOrangeContainer
import com.example.ui.theme.CoralOrangeSecondary
import com.example.ui.theme.DangerRed
import com.example.ui.theme.LeafGreenContainer
import com.example.ui.theme.LeafGreenSuccess
import com.example.ui.theme.SkyBlueContainer
import com.example.ui.theme.SkyBluePrimary

private val FallbackFaqItems = listOf(
    FaqItemDoc(
        id = "fallback_1",
        category = "Keamanan",
        question = "Apakah Mode Siswa iCourse bebas iklan dan pesan pribadi?",
        answer = "Ya. Mode Siswa 100% bebas iklan pihak ketiga dan tanpa pesan pribadi (DM) ke anak. Jalan keluar dari Mode Siswa juga dikunci dengan PIN Orang Tua 4 digit.",
        orderIndex = 1,
        active = true
    ),
    FaqItemDoc(
        id = "fallback_2",
        category = "Pembayaran",
        question = "Bagaimana aturan pembatalan atau perubahan jadwal kelas live?",
        answer = "Orang tua dapat membatalkan atau mengubah jadwal maksimal 24 jam sebelum kelas dimulai. Jika guru berhalangan, batas 24 jam ditiadakan dan tersedia pengembalian dana 100%.",
        orderIndex = 2,
        active = true
    ),
    FaqItemDoc(
        id = "fallback_3",
        category = "Belajar Mandiri",
        question = "Bagaimana cara mengakses semua bab video tutorial dan kuis?",
        answer = "Bab 1 pada setiap mata pelajaran tersedia gratis sebagai Coba Gratis. Untuk membuka seluruh bab, Orang Tua dapat mengaktifkan langganan Bulanan atau Semester per profil anak.",
        orderIndex = 3,
        active = true
    )
)

@Composable
fun ParentSafetyAndSupportTab(
    uiState: IcourseUiState,
    viewModel: IcourseViewModel
) {
    val context = LocalContext.current
    val profile = uiState.userProfile
    val faqItems = uiState.faqs.ifEmpty { FallbackFaqItems }

    var expandedFaqId by remember { mutableStateOf<String?>(null) }
    var legalDialogTab by remember { mutableStateOf<LegalDocumentTab?>(null) }
    var showReportDialog by remember { mutableStateOf(false) }
    var showDataExportDialog by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Child Safety & UU PDP Commitments
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = LeafGreenContainer.copy(alpha = 0.5f)),
                    border = BorderStroke(1.dp, LeafGreenSuccess.copy(alpha = 0.35f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = LeafGreenSuccess)
                            Text("Standar Keamanan Anak & UU PDP", style = MaterialTheme.typography.titleMedium)
                        }
                        Text(
                            text = "• Tanpa iklan pihak ketiga & tanpa pesan pribadi (DM) dengan anak.\n" +
                                "• Minimasi data: anak cukup memakai nama panggilan & avatar ilustrasi.\n" +
                                "• Hanya guru terverifikasi KTP & latar belakang yang boleh mengajar.\n" +
                                "• Rekaman kelas privat bersifat opsional (opt-in) atas persetujuan Orang Tua.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { legalDialogTab = LegalDocumentTab.PRIVACY },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("open_privacy_policy_button")
                            ) {
                                Text("Kebijakan UU PDP")
                            }
                            OutlinedButton(
                                onClick = { legalDialogTab = LegalDocumentTab.TERMS },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("open_terms_button")
                            ) {
                                Text("Syarat Layanan")
                            }
                        }
                    }
                }
            }

            // UU PDP Data Subject Rights Actions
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
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.Gavel, contentDescription = null, tint = SkyBluePrimary)
                            Text("Hak Subjek Data (UU PDP)", style = MaterialTheme.typography.titleMedium)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { showDataExportDialog = true },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Salinan Data Keluarga")
                            }
                            OutlinedButton(
                                onClick = { viewModel.revokeAllPrivateRecordingConsents() },
                                enabled = !uiState.isBusy,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Cabut Izin Rekaman")
                            }
                        }
                    }
                }
            }

            // Support CS WhatsApp & Emergency Safety Report (synced dynamically from Web Admin)
            item {
                val contacts = uiState.supportContacts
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
                        Text("Bantuan & Layanan Pengaduan Resmi", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "WhatsApp Pengaduan Resmi: ${contacts.complaintWhatsappDisplay}\nEmail: ${contacts.complaintEmail} • Jam layanan: ${contacts.operatingHours}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = {
                                    val topic = LegalDocumentsContent.supportTopics.first()
                                    val url = SupportContactHelper.buildWhatsAppSupportUri(
                                        topic = topic,
                                        userName = profile?.fullName ?: "Orang Tua",
                                        roleLabel = "Orang Tua",
                                        timezone = profile?.timezone ?: "WIB",
                                        overridePhoneNumber = contacts.complaintWhatsappNumber
                                    )
                                    runCatching {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                                    }.onFailure {
                                        viewModel.showMessage("WhatsApp Pengaduan: ${contacts.complaintWhatsappDisplay}")
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = LeafGreenSuccess),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .testTag("whatsapp_cs_button")
                            ) {
                                Icon(Icons.Rounded.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("WA Pengaduan")
                            }

                            Button(
                                onClick = { showReportDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = DangerRed),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .testTag("open_safety_report_button")
                            ) {
                                Icon(Icons.Rounded.ReportProblem, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Tombol Lapor")
                            }
                        }
                    }
                }
            }

            // Direct Contact List for Verified Teachers with phoneNumber
            val teachersWithPhone = uiState.teachers.filter { it.phoneNumber.isNotBlank() }
            if (teachersWithPhone.isNotEmpty()) {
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
                            Text("Kontak Guru Terverifikasi", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "Hubungi guru untuk koordinasi jadwal kelas Online maupun Tatap Muka.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            teachersWithPhone.forEach { teacher ->
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = SkyBlueContainer.copy(alpha = 0.45f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(teacher.displayName, style = MaterialTheme.typography.titleSmall)
                                            Text(
                                                text = teacher.phoneNumber,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = SkyBluePrimary
                                            )
                                        }
                                        OutlinedButton(
                                            onClick = {
                                                val url = SupportContactHelper.buildDirectWhatsAppUri(
                                                    teacher.phoneNumber,
                                                    "Halo ${teacher.displayName}, saya ${profile?.fullName ?: "Orang Tua"} dari aplikasi iCourse ingin berkonsultasi mengenai kelas belajar."
                                                )
                                                runCatching {
                                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                                                }
                                            },
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .testTag("whatsapp_teacher_${teacher.id}")
                                        ) {
                                            Icon(Icons.Rounded.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("WhatsApp")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // My Submitted Reports
            if (uiState.safetyReports.isNotEmpty()) {
                item {
                    Text("Riwayat Laporan Saya", style = MaterialTheme.typography.titleMedium)
                }
                items(uiState.safetyReports, key = { it.id }) { report ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = CoralOrangeContainer.copy(alpha = 0.45f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(report.category, style = MaterialTheme.typography.labelLarge, color = CoralOrangeSecondary)
                                Text(report.status, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            }
                            Text(report.description, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }

            // FAQ Section
            item {
                Text("Pertanyaan Umum (FAQ)", style = MaterialTheme.typography.titleMedium)
            }
            items(faqItems, key = { it.id }) { faq ->
                val expanded = expandedFaqId == faq.id
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { expandedFaqId = if (expanded) null else faq.id }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = faq.question,
                                style = MaterialTheme.typography.titleSmall,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                contentDescription = null
                            )
                        }
                        if (expanded) {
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
    }

    if (showReportDialog) {
        var selectedCategory by remember { mutableStateOf("KEAMANAN_ANAK") }
        var description by remember { mutableStateOf("") }
        val categories = listOf(
            "KEAMANAN_ANAK" to "Keamanan Anak",
            "GURU" to "Guru",
            "MATERI" to "Materi",
            "PEMBAYARAN" to "Pembayaran",
            "TEKNIS" to "Teknis"
        )
        AlertDialog(
            onDismissRequest = { showReportDialog = false },
            icon = { Icon(Icons.Rounded.ReportProblem, contentDescription = null, tint = DangerRed) },
            title = { Text("Kirim Laporan ke Tim iCourse") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(categories) { (id, label) ->
                            FilterChip(
                                selected = selectedCategory == id,
                                onClick = { selectedCategory = id },
                                label = { Text(label) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Detail laporan (minimal 10 karakter)") },
                        minLines = 3,
                        maxLines = 5,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("safety_report_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.submitSafetyReport(selectedCategory, description)
                        showReportDialog = false
                    },
                    enabled = description.trim().length >= 10 && !uiState.isBusy,
                    colors = ButtonDefaults.buttonColors(containerColor = DangerRed),
                    modifier = Modifier.testTag("submit_safety_report_button")
                ) {
                    Text("Kirim Laporan")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showReportDialog = false }) { Text("Batal") }
            }
        )
    }

    if (showDataExportDialog) {
        AlertDialog(
            onDismissRequest = { showDataExportDialog = false },
            icon = { Icon(Icons.Rounded.Shield, contentDescription = null, tint = SkyBluePrimary) },
            title = { Text("Ringkasan Salinan Data UU PDP") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("Orang Tua: ${profile?.fullName ?: "-"} (${profile?.email ?: "-"})", style = MaterialTheme.typography.bodySmall)
                    Text("WhatsApp: ${profile?.phone ?: "-"} • Zona: ${profile?.timezone ?: "WIB"}", style = MaterialTheme.typography.bodySmall)
                    Text("Persetujuan UU PDP: ${profile?.privacyVersion ?: "-"}", style = MaterialTheme.typography.bodySmall)
                    Text("Jumlah Profil Anak: ${uiState.children.size}", style = MaterialTheme.typography.bodySmall)
                    uiState.children.forEach { ch ->
                        Text("• ${ch.nickname} (${ch.gradeId}) — ${ch.totalStars} bintang", style = MaterialTheme.typography.bodySmall)
                    }
                    Text("Total Invoice: ${uiState.invoices.size} • Total Laporan: ${uiState.safetyReports.size}", style = MaterialTheme.typography.bodySmall)
                }
            },
            confirmButton = {
                Button(onClick = { showDataExportDialog = false }) { Text("Tutup") }
            }
        )
    }

    legalDialogTab?.let { tab ->
        LegalDocumentsFullDialog(
            initialTab = tab,
            onDismiss = { legalDialogTab = null }
        )
    }
}

@Composable
fun LegalDocumentsFullDialog(
    initialTab: LegalDocumentTab,
    onDismiss: () -> Unit
) {
    var selectedTab by remember(initialTab) { mutableStateOf(initialTab) }
    val tabs = listOf(
        LegalDocumentTab.SUMMARY to "Ringkasan",
        LegalDocumentTab.TERMS to "Syarat Layanan",
        LegalDocumentTab.PRIVACY to "Privasi UU PDP"
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Dokumen Hukum ${LegalDocumentsContent.BRAND_NAME}", style = MaterialTheme.typography.titleMedium)
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Tutup dokumen")
                    }
                }

                TabRow(selectedTabIndex = tabs.indexOfFirst { it.first == selectedTab }.coerceAtLeast(0)) {
                    tabs.forEach { (tab, label) ->
                        Tab(
                            selected = selectedTab == tab,
                            onClick = { selectedTab = tab },
                            text = { Text(label, maxLines = 1) }
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    when (selectedTab) {
                        LegalDocumentTab.SUMMARY -> {
                            Text(
                                text = "Matriks Minimasi Data Anak (${LegalDocumentsContent.PRIVACY_VERSION})",
                                style = MaterialTheme.typography.titleSmall
                            )
                            LegalDocumentsContent.childDataMinimizationMatrix.forEach { item ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (item.collected) SkyBlueContainer.copy(alpha = 0.5f) else LeafGreenContainer.copy(alpha = 0.5f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = null,
                                            tint = if (item.collected) SkyBluePrimary else LeafGreenSuccess,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Column {
                                            Text(
                                                text = "${item.dataType} (${if (item.collected) "Dikumpulkan seperlunya" else "TIDAK dikumpulkan"})",
                                                style = MaterialTheme.typography.labelLarge
                                            )
                                            Text(item.purposeOrReason, style = MaterialTheme.typography.bodySmall)
                                        }
                                    }
                                }
                            }
                        }

                        LegalDocumentTab.TERMS -> {
                            LegalDocumentsContent.termsOfServiceArticles.forEach { art ->
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(art.title, style = MaterialTheme.typography.titleSmall, color = SkyBluePrimary)
                                    art.paragraphs.forEach { p ->
                                        Text(p, style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                        }

                        LegalDocumentTab.PRIVACY -> {
                            LegalDocumentsContent.privacyPolicyPdpArticles.forEach { art ->
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(art.title, style = MaterialTheme.typography.titleSmall, color = LeafGreenSuccess)
                                    art.paragraphs.forEach { p ->
                                        Text(p, style = MaterialTheme.typography.bodySmall)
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
