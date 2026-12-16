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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.remote.ChapterDoc
import com.example.data.remote.ChapterProgressDoc
import com.example.data.remote.ChildProfileDoc
import com.example.data.remote.QuizQuestionDoc
import com.example.data.remote.SubjectDoc
import com.example.ui.IcourseUiState
import com.example.ui.IcourseViewModel
import com.example.ui.components.BunnyVideoPlayer
import com.example.ui.components.formatDurationMmSs
import com.example.ui.theme.CoralOrangeContainer
import com.example.ui.theme.CoralOrangeSecondary
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DangerRedContainer
import com.example.ui.theme.LeafGreenContainer
import com.example.ui.theme.LeafGreenSuccess
import com.example.ui.theme.SkyBlueContainer
import com.example.ui.theme.SkyBluePrimary
import com.example.ui.theme.SunnyGoldContainer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentSubjectChaptersScreen(
    uiState: IcourseUiState,
    child: ChildProfileDoc,
    subject: SubjectDoc,
    snackbarHostState: SnackbarHostState,
    onOpenChapter: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val hasSubscription = uiState.hasActiveSubscription(child.id)
    val chapters = uiState.chapters
        .filter { it.subjectId == subject.id && it.gradeId == child.gradeId }
        .sortedBy { it.orderIndex }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(subject.name, style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("subject_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.cd_back))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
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
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 720.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (chapters.isEmpty()) {
                    item {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Text(
                                text = "Belum ada bab yang diterbitkan untuk ${subject.name} kelas ini.",
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(18.dp)
                            )
                        }
                    }
                } else {
                    items(chapters, key = { it.id }) { chapter ->
                        val progress = uiState.progressForChild(child.id).firstOrNull { it.chapterId == chapter.id }
                        val unlocked = chapter.freePreview || hasSubscription

                        Card(
                            onClick = {
                                if (unlocked) onOpenChapter(chapter.id)
                            },
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (unlocked) MaterialTheme.colorScheme.surface
                                else MaterialTheme.colorScheme.surfaceVariant
                            ),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("chapter_card_${chapter.id}")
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
                                    Surface(
                                        shape = RoundedCornerShape(99.dp),
                                        color = if (chapter.freePreview) LeafGreenContainer else SunnyGoldContainer
                                    ) {
                                        Text(
                                            text = if (chapter.freePreview) "Bab ${chapter.orderIndex} • Coba Gratis"
                                            else "Bab ${chapter.orderIndex} • Paket Langganan",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (chapter.freePreview) LeafGreenSuccess else Color(0xFF4A3200),
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                    if (!unlocked) {
                                        Icon(Icons.Rounded.Lock, contentDescription = "Terkunci", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                    } else if (progress?.videoCompleted == true && progress.quizCompleted) {
                                        Icon(Icons.Rounded.CheckCircle, contentDescription = "Selesai", tint = LeafGreenSuccess)
                                    }
                                }

                                Text(chapter.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(
                                    text = chapter.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Durasi video: ${formatDurationMmSs(chapter.videoDurationSec)}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = SkyBluePrimary
                                    )
                                    if (!unlocked) {
                                        Text(
                                            text = "Minta Orang Tua aktifkan langganan",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = CoralOrangeSecondary
                                        )
                                    } else if (progress != null) {
                                        Text(
                                            text = "Skor kuis terbaik: ${progress.bestQuizScore}%",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = LeafGreenSuccess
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
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentChapterDetailScreen(
    child: ChildProfileDoc,
    chapter: ChapterDoc,
    questions: List<QuizQuestionDoc>,
    progress: ChapterProgressDoc?,
    viewModel: IcourseViewModel,
    snackbarHostState: SnackbarHostState,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    var selectedTabIndex by remember { mutableIntStateOf(0) }
    val tabs = listOf(
        Triple(0, "Video", Icons.Rounded.PlayCircle),
        Triple(1, "Rangkuman", Icons.Rounded.MenuBook),
        Triple(2, "Kuis", Icons.Rounded.Quiz)
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(chapter.title, style = MaterialTheme.typography.titleMedium, maxLines = 1)
                        Text(
                            text = "Bab ${chapter.orderIndex} • ${child.nickname}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("chapter_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.cd_back))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            TabRow(selectedTabIndex = selectedTabIndex) {
                tabs.forEach { (idx, label, icon) ->
                    Tab(
                        selected = selectedTabIndex == idx,
                        onClick = { selectedTabIndex = idx },
                        text = { Text(label) },
                        icon = { Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp)) },
                        modifier = Modifier.testTag("chapter_tab_${label.lowercase()}")
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                contentAlignment = Alignment.TopCenter
            ) {
                when (selectedTabIndex) {
                    0 -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .widthIn(max = 760.dp)
                                .verticalScroll(rememberScrollState())
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            BunnyVideoPlayer(
                                videoUrl = chapter.videoUrl,
                                videoCompleted = progress?.videoCompleted == true,
                                onProgressUpdate = { watchedSec, completed ->
                                    viewModel.updateVideoProgress(child, chapter.id, watchedSec, completed)
                                }
                            )

                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(chapter.title, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text = chapter.description,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Button(
                                onClick = { selectedTabIndex = 1 },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                            ) {
                                Text("Lanjut ke Rangkuman Bab")
                            }
                        }
                    }

                    1 -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .widthIn(max = 760.dp)
                                .verticalScroll(rememberScrollState())
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Card(
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(18.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text("Rangkuman Materi", style = MaterialTheme.typography.titleLarge)
                                    Text(
                                        text = chapter.summaryContent,
                                        style = MaterialTheme.typography.bodyLarge
                                    )
                                }
                            }

                            if (progress?.summaryRead == true) {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = LeafGreenContainer,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = LeafGreenSuccess)
                                        Text("Rangkuman sudah dibaca!", style = MaterialTheme.typography.titleSmall, color = LeafGreenSuccess)
                                    }
                                }
                            } else {
                                Button(
                                    onClick = { viewModel.markSummaryRead(child, chapter.id) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(54.dp)
                                        .testTag("mark_summary_read_button")
                                ) {
                                    Text("Saya Sudah Paham (+15 Bintang)")
                                }
                            }

                            OutlinedButton(
                                onClick = { selectedTabIndex = 2 },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                            ) {
                                Text("Kerjakan Kuis Latihan")
                            }
                        }
                    }

                    2 -> {
                        StudentChapterQuizPane(
                            questions = questions.sortedBy { it.orderIndex },
                            onSubmitQuiz = { correctCount, total ->
                                viewModel.submitQuizResult(child, chapter.id, correctCount, total)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StudentChapterQuizPane(
    questions: List<QuizQuestionDoc>,
    onSubmitQuiz: (correctCount: Int, totalQuestions: Int) -> Unit
) {
    val selectedAnswers = remember(questions) { mutableStateMapOf<String, Int>() }
    var submitted by remember(questions) { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 760.dp)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (questions.isEmpty()) {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Text(
                    text = "Soal kuis untuk bab ini belum ditambahkan oleh Admin.",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(18.dp)
                )
            }
            return
        }

        if (submitted) {
            val correctCount = questions.count { q -> selectedAnswers[q.id] == q.correctIndex }
            val scorePercent = (correctCount * 100) / questions.size
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = SunnyGoldContainer)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Skor Kamu: $scorePercent% ($correctCount/${questions.size} benar)",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color(0xFF4A3200),
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Lihat pembahasan di setiap soal di bawah untuk belajar lebih mantap!",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF4A3200)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedButton(
                        onClick = {
                            selectedAnswers.clear()
                            submitted = false
                        }
                    ) {
                        Text("Ulangi Kuis")
                    }
                }
            }
        }

        questions.forEachIndexed { index, q ->
            val picked = selectedAnswers[q.id]
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Soal ${index + 1}. ${q.questionText}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )

                    q.options.forEachIndexed { optIdx, optText ->
                        val isPicked = picked == optIdx
                        val isCorrectOption = optIdx == q.correctIndex
                        val bgColor = when {
                            submitted && isCorrectOption -> LeafGreenContainer
                            submitted && isPicked && !isCorrectOption -> DangerRedContainer
                            isPicked -> SkyBlueContainer
                            else -> MaterialTheme.colorScheme.surfaceVariant
                        }
                        Surface(
                            onClick = { if (!submitted) selectedAnswers[q.id] = optIdx },
                            shape = RoundedCornerShape(14.dp),
                            color = bgColor,
                            border = if (isPicked) BorderStroke(2.dp, SkyBluePrimary) else null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("quiz_q${index}_opt$optIdx")
                        ) {
                            Text(
                                text = "${'A' + optIdx}. $optText",
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp)
                            )
                        }
                    }

                    if (submitted) {
                        val isRight = picked == q.correctIndex
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isRight) LeafGreenContainer else CoralOrangeContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = if (isRight) "Jawaban Benar!" else "Belum tepat — Pembahasan:",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (isRight) LeafGreenSuccess else DangerRed
                                )
                                Text(q.explanationText, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
        }

        if (!submitted) {
            Button(
                onClick = {
                    val correct = questions.count { q -> selectedAnswers[q.id] == q.correctIndex }
                    submitted = true
                    onSubmitQuiz(correct, questions.size)
                },
                enabled = selectedAnswers.size == questions.size,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("submit_quiz_button")
            ) {
                Text("Kirim Jawaban Kuis (${selectedAnswers.size}/${questions.size})")
            }
        }
    }
}
