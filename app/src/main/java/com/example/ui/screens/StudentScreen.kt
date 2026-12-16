package com.example.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.remote.ChildProfileDoc
import com.example.data.remote.SubjectDoc
import com.example.ui.IcourseUiState
import com.example.ui.IcourseViewModel
import com.example.ui.components.ChildAvatarBadge
import com.example.ui.components.ParentPinDialog
import com.example.ui.components.StudyLimitProgressBar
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
fun StudentModeScreen(
    uiState: IcourseUiState,
    child: ChildProfileDoc,
    viewModel: IcourseViewModel,
    snackbarHostState: SnackbarHostState
) {
    var selectedSubjectId by remember { mutableStateOf<String?>(null) }
    var selectedChapterId by remember { mutableStateOf<String?>(null) }
    var selectedTryoutExamId by remember { mutableStateOf<String?>(null) }
    var showExitPinDialog by remember { mutableStateOf(false) }
    var showResetPinDialog by remember { mutableStateOf(false) }
    var pinError by remember { mutableStateOf<String?>(null) }

    val isLimitReached = uiState.isDailyLimitReached(child)

    // Automatic 1-minute study timer while child is actively learning
    LaunchedEffect(child.id, isLimitReached) {
        if (!isLimitReached) {
            while (true) {
                delay(60_000L)
                viewModel.recordStudyMinute(child, 1)
            }
        }
    }

    // Intercept system back press cleanly
    BackHandler {
        when {
            selectedTryoutExamId != null -> selectedTryoutExamId = null
            selectedChapterId != null -> selectedChapterId = null
            selectedSubjectId != null -> selectedSubjectId = null
            else -> {
                pinError = null
                showExitPinDialog = true
            }
        }
    }

    if (selectedTryoutExamId != null) {
        val exam = uiState.tryoutExams.firstOrNull { it.id == selectedTryoutExamId }
        if (exam != null && !isLimitReached) {
            StudentTryoutRunnerScreen(
                child = child,
                exam = exam,
                questions = uiState.tryoutQuestions.filter { it.examId == exam.id }.sortedBy { it.orderIndex },
                viewModel = viewModel,
                onBack = { selectedTryoutExamId = null }
            )
            return
        } else {
            selectedTryoutExamId = null
        }
    }

    if (selectedChapterId != null) {
        val chapter = uiState.chapters.firstOrNull { it.id == selectedChapterId }
        if (chapter != null && !isLimitReached) {
            StudentChapterDetailScreen(
                child = child,
                chapter = chapter,
                questions = uiState.quizQuestions.filter { it.chapterId == chapter.id },
                progress = uiState.progressForChild(child.id).firstOrNull { it.chapterId == chapter.id },
                viewModel = viewModel,
                snackbarHostState = snackbarHostState,
                onBack = { selectedChapterId = null }
            )
            return
        } else {
            selectedChapterId = null
        }
    }

    if (selectedSubjectId != null && !isLimitReached) {
        val subject = uiState.subjects.firstOrNull { it.id == selectedSubjectId }
        if (subject != null) {
            StudentSubjectChaptersScreen(
                uiState = uiState,
                child = child,
                subject = subject,
                snackbarHostState = snackbarHostState,
                onOpenChapter = { chId -> selectedChapterId = chId },
                onBack = { selectedSubjectId = null }
            )
            return
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ChildAvatarBadge(avatarKey = child.avatarKey, size = 40.dp)
                        Column {
                            Text("Halo, ${child.nickname}!", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "${child.totalStars} ★ Bintang • ${child.badgesCount} Lencana",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color(0xFFC28100)
                            )
                        }
                    }
                },
                actions = {
                    OutlinedButton(
                        onClick = {
                            pinError = null
                            showExitPinDialog = true
                        },
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .testTag("student_exit_pin_button")
                    ) {
                        Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Orang Tua")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            if (isLimitReached) {
                // Friendly Daily Study Limit Rest Screen
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 520.dp)
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(88.dp)
                            .clip(CircleShape)
                            .background(SunnyGoldContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Bedtime,
                            contentDescription = null,
                            tint = Color(0xFFC28100),
                            modifier = Modifier.size(48.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(18.dp))
                    Text(
                        text = "Hebat, ${child.nickname}! Waktunya Istirahat",
                        style = MaterialTheme.typography.headlineSmall,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Batas waktu belajar harian (${child.dailyLimitMinutes} menit) sudah tercapai. Istirahatkan matamu dulu ya! Orang Tua dapat membuka atau mereset waktu menggunakan PIN.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Button(
                        onClick = {
                            pinError = null
                            showResetPinDialog = true
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("student_reset_limit_button")
                    ) {
                        Text("Reset Waktu (PIN Orang Tua)")
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = {
                            pinError = null
                            showExitPinDialog = true
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    ) {
                        Text("Kembali ke Dasbor Orang Tua")
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 720.dp),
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
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                StudyLimitProgressBar(
                                    usedMinutes = uiState.dailyUsedToday(child),
                                    limitMinutes = child.dailyLimitMinutes
                                )
                                Text(
                                    text = "Pilih mata pelajaran di bawah ini untuk menonton video tutorial, membaca rangkuman, dan mengerjakan kuis seru!",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    item {
                        Text(
                            text = "Mata Pelajaran Kamu",
                            style = MaterialTheme.typography.titleLarge
                        )
                    }

                    if (uiState.subjects.isEmpty()) {
                        item {
                            Card(
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = SunnyGoldContainer.copy(alpha = 0.6f))
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(18.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text("Materi sedang disiapkan", style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text = "Belum ada mata pelajaran aktif di server iCourse. Admin dapat mengisi kurikulum SD 4–6 melalui Portal Web Admin iCourse.",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                        }
                    } else {
                        items(uiState.subjects, key = { it.id }) { subject ->
                            val chaptersInGrade = uiState.chapters.filter {
                                it.subjectId == subject.id && it.gradeId == child.gradeId
                            }
                            val completedCount = chaptersInGrade.count { ch ->
                                uiState.progressForChild(child.id).any {
                                    it.chapterId == ch.id && (it.videoCompleted || it.quizCompleted)
                                }
                            }
                            StudentSubjectCard(
                                subject = subject,
                                chapterCount = chaptersInGrade.size,
                                completedCount = completedCount,
                                onClick = { selectedSubjectId = subject.id }
                            )
                        }
                    }

                    // Bank Soal Tryout Ujian Sekolah
                    val relevantTryouts = uiState.tryoutExams.filter {
                        it.gradeId == child.gradeId
                    }.ifEmpty { uiState.tryoutExams }
                    if (relevantTryouts.isNotEmpty()) {
                        item {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("Bank Soal Tryout Ujian Sekolah", style = MaterialTheme.typography.titleLarge)
                        }
                        items(relevantTryouts, key = { it.id }) { exam ->
                            val qCount = uiState.tryoutQuestions.count { it.examId == exam.id }
                            val bestAttempt = uiState.tryoutsForChild(child.id)
                                .filter { it.examId == exam.id }
                                .maxByOrNull { it.scorePercent }
                            Card(
                                onClick = { selectedTryoutExamId = exam.id },
                                shape = RoundedCornerShape(22.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, SkyBluePrimary.copy(alpha = 0.45f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("student_tryout_${exam.id}")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(50.dp)
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(SkyBlueContainer),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Rounded.Quiz, contentDescription = null, tint = SkyBluePrimary)
                                    }
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(exam.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        Text(
                                            text = "$qCount soal • ${exam.durationMinutes} menit • KKM ${exam.passingScore}%",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        if (bestAttempt != null) {
                                            Text(
                                                text = "Nilai terbaik: ${bestAttempt.scorePercent}% (${if (bestAttempt.passed) "Lulus" else "Ulangi lagi"})",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (bestAttempt.passed) LeafGreenSuccess else CoralOrangeSecondary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Active Assignments from Teachers
                    val childTasks = uiState.assignments.filter {
                        it.gradeId == child.gradeId
                    }.ifEmpty { uiState.assignments }
                    if (childTasks.isNotEmpty()) {
                        item {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("Tugas dari Guru", style = MaterialTheme.typography.titleLarge)
                        }
                        items(childTasks, key = { it.id }) { task ->
                            Card(
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = CoralOrangeContainer.copy(alpha = 0.35f)),
                                border = BorderStroke(1.dp, CoralOrangeSecondary.copy(alpha = 0.35f))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Icon(Icons.Rounded.Assignment, contentDescription = null, tint = CoralOrangeSecondary)
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(task.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        Text("Guru: ${task.teacherName}", style = MaterialTheme.typography.labelSmall, color = CoralOrangeSecondary)
                                        Text(task.description, style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showExitPinDialog) {
        ParentPinDialog(
            title = "Keluar dari Mode Siswa",
            subtitle = "Masukkan PIN Orang Tua 4 digit untuk kembali ke Dasbor Orang Tua.",
            errorMessage = pinError,
            onConfirmPin = { pin ->
                if (viewModel.exitStudentModeWithPin(pin)) {
                    showExitPinDialog = false
                    pinError = null
                } else {
                    pinError = "PIN Orang Tua tidak sesuai."
                }
            },
            onDismiss = {
                showExitPinDialog = false
                pinError = null
            }
        )
    }

    if (showResetPinDialog) {
        ParentPinDialog(
            title = "Reset Batas Waktu Harian",
            subtitle = "Masukkan PIN Orang Tua 4 digit untuk membuka kembali sesi belajar ${child.nickname} hari ini.",
            errorMessage = pinError,
            onConfirmPin = { pin ->
                if (viewModel.resetChildDailyUsageWithPin(child.id, pin)) {
                    showResetPinDialog = false
                    pinError = null
                } else {
                    pinError = "PIN Orang Tua tidak sesuai."
                }
            },
            onDismiss = {
                showResetPinDialog = false
                pinError = null
            }
        )
    }
}

@Composable
private fun StudentSubjectCard(
    subject: SubjectDoc,
    chapterCount: Int,
    completedCount: Int,
    onClick: () -> Unit
) {
    val (icon, bg, tint) = when (subject.iconKey.lowercase()) {
        "math" -> Triple(Icons.Rounded.Calculate, SkyBlueContainer, SkyBluePrimary)
        "science" -> Triple(Icons.Rounded.Science, LeafGreenContainer, LeafGreenSuccess)
        "language" -> Triple(Icons.Rounded.AutoStories, CoralOrangeContainer, CoralOrangeSecondary)
        else -> Triple(Icons.Rounded.MenuBook, SunnyGoldContainer, Color(0xFFC28100))
    }

    Card(
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("student_subject_${subject.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(bg),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(32.dp))
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(subject.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(
                    text = if (chapterCount == 0) "Segera hadir untuk kelas ini"
                    else "$chapterCount bab tersedia • $completedCount selesai",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Surface(
                shape = CircleShape,
                color = bg
            ) {
                Icon(
                    imageVector = Icons.Rounded.Star,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.padding(10.dp)
                )
            }
        }
    }
}
