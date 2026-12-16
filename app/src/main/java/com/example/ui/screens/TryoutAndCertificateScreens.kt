package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.remote.ChildProfileDoc
import com.example.data.remote.TryoutAttemptDoc
import com.example.data.remote.TryoutExamDoc
import com.example.data.remote.TryoutQuestionDoc
import com.example.ui.IcourseUiState
import com.example.ui.IcourseViewModel
import com.example.ui.components.ChildAvatarBadge
import com.example.ui.components.MetricPill
import com.example.ui.components.formatDurationMmSs
import com.example.ui.theme.CoralOrangeContainer
import com.example.ui.theme.CoralOrangeSecondary
import com.example.ui.theme.LeafGreenContainer
import com.example.ui.theme.LeafGreenSuccess
import com.example.ui.theme.SkyBlueContainer
import com.example.ui.theme.SkyBluePrimary
import com.example.ui.theme.SunnyGoldContainer
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentTryoutRunnerScreen(
    child: ChildProfileDoc,
    exam: TryoutExamDoc,
    questions: List<TryoutQuestionDoc>,
    viewModel: IcourseViewModel,
    onBack: () -> Unit
) {
    val selectedAnswers = remember(exam.id) { mutableStateMapOf<String, Int>() }
    var remainingSeconds by remember(exam.id) { mutableIntStateOf(exam.durationMinutes * 60) }
    var submittedAttempt by remember(exam.id) { mutableStateOf<TryoutAttemptDoc?>(null) }

    BackHandler { onBack() }

    fun finalizeAttempt() {
        if (submittedAttempt != null || questions.isEmpty()) return
        val correct = questions.count { q -> selectedAnswers[q.id] == q.correctIndex }
        viewModel.submitTryoutResult(
            child = child,
            exam = exam,
            correctCount = correct,
            totalQuestions = questions.size,
            onCompleted = { attempt -> submittedAttempt = attempt }
        )
    }

    LaunchedEffect(exam.id, submittedAttempt) {
        if (submittedAttempt == null && questions.isNotEmpty()) {
            while (remainingSeconds > 0) {
                delay(1_000L)
                remainingSeconds -= 1
            }
            if (remainingSeconds <= 0 && submittedAttempt == null) {
                finalizeAttempt()
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(exam.title, style = MaterialTheme.typography.titleMedium, maxLines = 1)
                        Text(
                            text = "${questions.size} Soal • KKM ${exam.passingScore}%",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("tryout_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.cd_back))
                    }
                },
                actions = {
                    if (submittedAttempt == null) {
                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = if (remainingSeconds <= 120) CoralOrangeContainer else SkyBlueContainer,
                            modifier = Modifier.padding(end = 10.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Timer,
                                    contentDescription = null,
                                    tint = if (remainingSeconds <= 120) CoralOrangeSecondary else SkyBluePrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = formatDurationMmSs(remainingSeconds),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (remainingSeconds <= 120) CoralOrangeSecondary else SkyBluePrimary
                                )
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 720.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                val result = submittedAttempt
                if (result != null) {
                    item {
                        Card(
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (result.passed) LeafGreenContainer else CoralOrangeContainer
                            )
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = if (result.passed) "Selamat, ${child.nickname}! Lulus Tryout!" else "Terus Semangat, ${child.nickname}!",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Skor Akhir: ${result.scorePercent}% (${result.correctCount}/${result.totalQuestions} benar) • +${result.starsEarned} Bintang",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    text = if (result.passed) {
                                        "Kamu berhasil melampaui standar KKM ${exam.passingScore}%! Pelajari pembahasan di bawah untuk memperkuat pemahaman."
                                    } else {
                                        "Nilai KKM ujian adalah ${exam.passingScore}%. Baca pembahasan di bawah lalu coba lagi ya!"
                                    },
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Button(
                                    onClick = onBack,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("tryout_finish_back_button")
                                ) {
                                    Text("Kembali ke Daftar Tryout")
                                }
                            }
                        }
                    }
                }

                if (questions.isEmpty()) {
                    item {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = SunnyGoldContainer.copy(alpha = 0.6f))
                        ) {
                            Text(
                                text = "Soal tryout sedang disiapkan oleh Admin iCourse.",
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                } else {
                    items(questions.indices.toList(), key = { idx -> questions[idx].id }) { idx ->
                        val q = questions[idx]
                        val chosen = selectedAnswers[q.id]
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
                                Text(
                                    text = "Soal ${idx + 1} dari ${questions.size}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = SkyBluePrimary
                                )
                                Text(q.questionText, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)

                                q.options.forEachIndexed { optIndex, optText ->
                                    val isSelected = chosen == optIndex
                                    val isCorrect = result != null && optIndex == q.correctIndex
                                    val isWrongChosen = result != null && isSelected && optIndex != q.correctIndex
                                    Surface(
                                        onClick = {
                                            if (result == null) {
                                                selectedAnswers[q.id] = optIndex
                                            }
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        color = when {
                                            isCorrect -> LeafGreenContainer
                                            isWrongChosen -> CoralOrangeContainer
                                            isSelected -> SkyBlueContainer
                                            else -> MaterialTheme.colorScheme.surfaceVariant
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 12.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            RadioButton(
                                                selected = isSelected,
                                                onClick = null
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(optText, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                                        }
                                    }
                                }

                                if (result != null) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = SkyBlueContainer.copy(alpha = 0.55f),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(10.dp)) {
                                            Text("Pembahasan:", style = MaterialTheme.typography.labelLarge, color = SkyBluePrimary)
                                            Text(q.explanationText, style = MaterialTheme.typography.bodySmall)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (result == null) {
                        item {
                            Button(
                                onClick = { finalizeAttempt() },
                                enabled = selectedAnswers.size == questions.size,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 54.dp)
                                    .testTag("tryout_submit_button")
                            ) {
                                Icon(Icons.Rounded.Quiz, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (selectedAnswers.size == questions.size) "Kumpulkan Jawaban Tryout"
                                    else "Jawab Semua Soal (${selectedAnswers.size}/${questions.size})"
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
fun ParentWeeklyReportAndCertificatesDialog(
    uiState: IcourseUiState,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var selectedChildId by remember(uiState.children) { mutableStateOf(uiState.activeChild?.id) }
    val child = uiState.children.firstOrNull { it.id == selectedChildId } ?: uiState.activeChild

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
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
                    Text("Rapor Mingguan & Sertifikat", style = MaterialTheme.typography.titleLarge)
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Tutup rapor")
                    }
                }

                if (child == null) {
                    Text(
                        text = "Tambahkan profil anak terlebih dahulu untuk melihat rapor mingguan dan sertifikat kelulusan.",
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

                    val report = uiState.weeklyReportFor(child)
                    val certificates = uiState.certificatesFor(child)

                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = SkyBlueContainer.copy(alpha = 0.55f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                ChildAvatarBadge(avatarKey = child.avatarKey, size = 48.dp)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(report.childNickname, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text(
                                        text = "Predikat: ${report.predicateLabel}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = SkyBluePrimary
                                    )
                                }
                            }
                            Text(
                                text = "Estimasi waktu belajar aktif: ${report.studyMinutesEstimate} menit • Kelas hadir: ${report.attendedClasses}",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MetricPill("Video", "${report.videosCompleted}", SkyBlueContainer, SkyBluePrimary, Modifier.weight(1f))
                        MetricPill("Avg Kuis", "${report.averageQuizScore}%", CoralOrangeContainer, CoralOrangeSecondary, Modifier.weight(1f))
                        MetricPill("Avg Tryout", "${report.averageTryoutScore}%", LeafGreenContainer, LeafGreenSuccess, Modifier.weight(1f))
                    }

                    OutlinedButton(
                        onClick = {
                            val summaryText = """
                                Rapor Belajar iCourse (${report.childNickname})
                                Predikat: ${report.predicateLabel}
                                Video Tuntas: ${report.videosCompleted} | Rangkuman: ${report.summariesRead}
                                Rata-rata Kuis: ${report.averageQuizScore}% | Tryout Lulus: ${report.tryoutsPassed} (${report.averageTryoutScore}%)
                                Total Bintang: ${report.totalStars} ★
                            """.trimIndent()
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, summaryText)
                            }
                            runCatching {
                                context.startActivity(Intent.createChooser(sendIntent, "Bagikan Rapor Mingguan"))
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("share_weekly_report_button")
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Bagikan Rapor Mingguan")
                    }

                    HorizontalDivider()

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, tint = Color(0xFFC28100))
                        Text("Sertifikat Kelulusan & Kompetensi", style = MaterialTheme.typography.titleMedium)
                    }

                    certificates.forEach { cert ->
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (cert.unlocked) SunnyGoldContainer.copy(alpha = 0.65f)
                                else MaterialTheme.colorScheme.surfaceVariant
                            ),
                            border = BorderStroke(
                                1.dp,
                                if (cert.unlocked) Color(0xFFC28100) else MaterialTheme.colorScheme.outline
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (cert.unlocked) Color(0xFFFFD54F) else MaterialTheme.colorScheme.surface),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (cert.unlocked) Icons.Rounded.EmojiEvents else Icons.Rounded.Lock,
                                        contentDescription = stringResource(R.string.cd_certificate),
                                        tint = if (cert.unlocked) Color(0xFF6B4500) else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(cert.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text(cert.subtitle, style = MaterialTheme.typography.bodySmall)
                                    Text(
                                        text = if (cert.unlocked) "No. ${cert.certificateNumber} • ${cert.scoreLabel}" else "Belum terbuka",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (cert.unlocked) LeafGreenSuccess else MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                if (cert.unlocked) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = LeafGreenSuccess)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
