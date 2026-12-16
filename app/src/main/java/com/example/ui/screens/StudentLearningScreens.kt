package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Star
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
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.BadgeDefinitionEntity
import com.example.data.local.ChapterEntity
import com.example.data.local.ChapterProgressEntity
import com.example.data.local.QuizQuestionEntity
import com.example.ui.ChapterLearningTab
import com.example.ui.IcourseUiState
import com.example.ui.components.DefaultBunnyStreamResolver
import com.example.ui.components.badgeVisualForKey
import com.example.ui.components.formatDurationMmSs
import com.example.ui.theme.CoralOrangeContainer
import com.example.ui.theme.CoralOrangeSecondary
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DangerRedContainer
import com.example.ui.theme.LeafGreenContainer
import com.example.ui.theme.LeafGreenSuccess
import com.example.ui.theme.OnCoralOrangeContainer
import com.example.ui.theme.OnLeafGreenContainer
import com.example.ui.theme.OnSkyBlueContainer
import com.example.ui.theme.OnSunnyGoldContainer
import com.example.ui.theme.SkyBlueContainer
import com.example.ui.theme.SkyBlueDark
import com.example.ui.theme.SkyBluePrimary
import com.example.ui.theme.SunnyGoldContainer
import com.example.ui.theme.SunnyGoldTertiary
import kotlinx.coroutines.delay

@Composable
fun StudentSubjectChaptersScreen(
    state: IcourseUiState,
    subjectId: String,
    onOpenChapter: (String, ChapterLearningTab) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    val child = state.selectedChild ?: return
    val subject = state.subjects.firstOrNull { it.id == subjectId }
    val gradeName = state.allGrades.firstOrNull { it.id == child.gradeId }?.name ?: child.gradeId
    val subjectChapters = remember(state.chapters, child.gradeId, subjectId) {
        state.chapters
            .filter { it.gradeId == child.gradeId && it.subjectId == subjectId }
            .sortedBy { it.orderIndex }
    }
    val hasActiveSub = state.hasActiveSubscription(child.id)
    var lockedChapterForNotice by remember { mutableStateOf<ChapterEntity?>(null) }

    val (icon, containerColor, accentColor) = when (subject?.iconKey) {
        "math" -> Triple(Icons.Rounded.Calculate, SkyBlueContainer, SkyBluePrimary)
        "science" -> Triple(Icons.Rounded.Science, LeafGreenContainer, LeafGreenSuccess)
        else -> Triple(Icons.Rounded.AutoStories, CoralOrangeContainer, CoralOrangeSecondary)
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = containerColor)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        contentColor = accentColor,
                        modifier = Modifier.size(56.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(icon, contentDescription = null, modifier = Modifier.size(32.dp))
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = subject?.name ?: "Mata Pelajaran",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "$gradeName • ${subjectChapters.size} Bab Belajar Mandiri",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        if (!hasActiveSub) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SunnyGoldContainer,
                    contentColor = OnSunnyGoldContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Rounded.Lock, contentDescription = null)
                        Text(
                            text = "Bab 1 tersedia gratis untuk dicoba! Untuk membuka Bab 2 dan seterusnya, minta Orang Tua mengaktifkan Langganan Belajar Mandiri.",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }

        items(subjectChapters, key = { it.id }) { chapter ->
            val unlocked = state.canAccessChapter(child.id, chapter)
            val progress = state.progressFor(child.id, chapter.id)
            val stepsDone = listOf(
                progress?.videoCompleted == true,
                progress?.summaryRead == true,
                progress?.quizCompleted == true
            ).count { it }

            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (unlocked) MaterialTheme.colorScheme.surface
                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.75f)
                ),
                border = BorderStroke(
                    width = 1.5.dp,
                    color = if (unlocked) accentColor.copy(alpha = 0.4f) else MaterialTheme.colorScheme.outline
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("chapter_card_${chapter.id}")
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
                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = if (chapter.isFreePreview) LeafGreenContainer else SunnyGoldContainer
                        ) {
                            Text(
                                text = if (chapter.isFreePreview) "Bab ${chapter.orderIndex} • Coba Gratis"
                                else if (unlocked) "Bab ${chapter.orderIndex} • Langganan Aktif"
                                else "Bab ${chapter.orderIndex} • Terkunci",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (chapter.isFreePreview) OnLeafGreenContainer else OnSunnyGoldContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Text(
                            text = "$stepsDone/3 Selesai",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (stepsDone == 3) LeafGreenSuccess else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Text(
                        text = chapter.title,
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = chapter.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ChapterStepChip(
                            label = "Video ${formatDurationMmSs(chapter.videoDurationSec)}",
                            done = progress?.videoCompleted == true,
                            modifier = Modifier.weight(1f)
                        )
                        ChapterStepChip(
                            label = "Rangkuman",
                            done = progress?.summaryRead == true,
                            modifier = Modifier.weight(1f)
                        )
                        ChapterStepChip(
                            label = if (progress?.quizCompleted == true) "Kuis ${progress.bestQuizScore}%" else "Kuis",
                            done = progress?.quizCompleted == true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    if (unlocked) {
                        Button(
                            onClick = { onOpenChapter(chapter.id, ChapterLearningTab.VIDEO) },
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("open_chapter_${chapter.id}")
                        ) {
                            Icon(Icons.Rounded.PlayCircle, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(if (stepsDone == 0) "Mulai Bab Ini" else "Lanjutkan Belajar")
                        }
                    } else {
                        OutlinedButton(
                            onClick = { lockedChapterForNotice = chapter },
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("locked_chapter_${chapter.id}")
                        ) {
                            Icon(Icons.Rounded.Lock, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Bab Terkunci (Butuh Langganan)")
                        }
                    }
                }
            }
        }
    }

    lockedChapterForNotice?.let { lockedChapter ->
        AlertDialog(
            onDismissRequest = { lockedChapterForNotice = null },
            icon = {
                Icon(Icons.Rounded.Lock, contentDescription = null, tint = CoralOrangeSecondary)
            },
            title = { Text("Minta Bantuan Orang Tua") },
            text = {
                Text(
                    "Bab \"${lockedChapter.title}\" adalah materi lanjutan Belajar Mandiri. " +
                        "Minta Orang Tua membuka menu Langganan (Bulanan / Semester) di Mode Orang Tua untuk membukanya ya!"
                )
            },
            confirmButton = {
                Button(onClick = { lockedChapterForNotice = null }) {
                    Text("Oke, Mengerti")
                }
            }
        )
    }
}

@Composable
private fun ChapterStepChip(
    label: String,
    done: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (done) LeafGreenContainer else MaterialTheme.colorScheme.surfaceVariant,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (done) {
                Icon(
                    Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = LeafGreenSuccess,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(Modifier.width(4.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (done) OnLeafGreenContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
fun StudentChapterLearningScreen(
    state: IcourseUiState,
    chapterId: String,
    initialTab: ChapterLearningTab,
    onRecordVideoProgress: (childId: String, chapterId: String, watchedSec: Int, completed: Boolean) -> Unit,
    onMarkSummaryRead: (childId: String, chapterId: String) -> Unit,
    onStartQuiz: (chapterId: String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    val child = state.selectedChild ?: return
    val chapter = state.chapters.firstOrNull { it.id == chapterId } ?: return
    val progress = state.progressFor(child.id, chapter.id)
    val chapterQuestions = remember(state.quizQuestions, chapterId) {
        state.quizQuestions.filter { it.chapterId == chapterId }.sortedBy { it.orderIndex }
    }
    val chapterAttempts = remember(state.quizAttempts, child.id, chapterId) {
        state.quizAttempts.filter { it.childId == child.id && it.chapterId == chapterId }
    }

    var selectedTab by remember(chapterId, initialTab) { mutableStateOf(initialTab) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Bab ${chapter.orderIndex}",
                    style = MaterialTheme.typography.labelLarge,
                    color = SkyBluePrimary
                )
                Text(
                    text = chapter.title,
                    style = MaterialTheme.typography.headlineSmall
                )
                Text(
                    text = chapter.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LearningTabPill(
                    label = "Video",
                    done = progress?.videoCompleted == true,
                    selected = selectedTab == ChapterLearningTab.VIDEO,
                    onClick = { selectedTab = ChapterLearningTab.VIDEO },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("tab_chapter_video")
                )
                LearningTabPill(
                    label = "Rangkuman",
                    done = progress?.summaryRead == true,
                    selected = selectedTab == ChapterLearningTab.SUMMARY,
                    onClick = { selectedTab = ChapterLearningTab.SUMMARY },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("tab_chapter_summary")
                )
                LearningTabPill(
                    label = "Kuis",
                    done = progress?.quizCompleted == true,
                    selected = selectedTab == ChapterLearningTab.QUIZ,
                    onClick = { selectedTab = ChapterLearningTab.QUIZ },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("tab_chapter_quiz")
                )
            }
        }

        when (selectedTab) {
            ChapterLearningTab.VIDEO -> {
                item {
                    InteractiveLessonVideoPlayer(
                        chapter = chapter,
                        progress = progress,
                        onSaveWatchPosition = { sec, completed ->
                            onRecordVideoProgress(child.id, chapter.id, sec, completed)
                        }
                    )
                }
            }
            ChapterLearningTab.SUMMARY -> {
                item {
                    ChapterSummarySection(
                        chapter = chapter,
                        isRead = progress?.summaryRead == true,
                        onMarkRead = { onMarkSummaryRead(child.id, chapter.id) },
                        onGoToQuiz = { selectedTab = ChapterLearningTab.QUIZ }
                    )
                }
            }
            ChapterLearningTab.QUIZ -> {
                item {
                    ChapterQuizIntroSection(
                        questionCount = chapterQuestions.size,
                        progress = progress,
                        recentAttempts = chapterAttempts,
                        onStartQuiz = { onStartQuiz(chapter.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun LearningTabPill(
    label: String,
    done: Boolean,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) SkyBluePrimary else MaterialTheme.colorScheme.surfaceVariant,
        contentColor = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
        modifier = modifier.height(46.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 8.dp)
        ) {
            if (done) {
                Icon(
                    Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = if (selected) Color.White else LeafGreenSuccess,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(4.dp))
            }
            Text(text = label, style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun InteractiveLessonVideoPlayer(
    chapter: ChapterEntity,
    progress: ChapterProgressEntity?,
    onSaveWatchPosition: (watchedSec: Int, completed: Boolean) -> Unit
) {
    val duration = chapter.videoDurationSec.coerceAtLeast(60)
    var currentSec by remember(chapter.id) {
        mutableIntStateOf((progress?.videoWatchedSec ?: 0).coerceIn(0, duration))
    }
    var isPlaying by remember(chapter.id) { mutableStateOf(false) }
    var playbackSpeed by remember(chapter.id) { mutableFloatStateOf(1f) }
    var autoCompletedTriggered by remember(chapter.id) {
        mutableStateOf(progress?.videoCompleted == true)
    }

    val hlsUrl = remember(chapter.videoStreamId) {
        DefaultBunnyStreamResolver.resolveHlsUrl(chapter.videoStreamId)
    }

    LaunchedEffect(isPlaying, playbackSpeed) {
        while (isPlaying && currentSec < duration) {
            delay((1000L / playbackSpeed).toLong().coerceAtLeast(250L))
            currentSec = (currentSec + 5).coerceAtMost(duration)
            val pct = currentSec.toFloat() / duration.toFloat()
            if (pct >= 0.8f && !autoCompletedTriggered) {
                autoCompletedTriggered = true
                onSaveWatchPosition(currentSec, true)
            }
            if (currentSec >= duration) {
                isPlaying = false
            }
        }
    }

    val checkpoints = remember(chapter.id, duration) {
        listOf(
            0 to "Pengenalan Konsep",
            (duration * 0.35f).toInt() to "Contoh Visual & Ilustrasi",
            (duration * 0.70f).toInt() to "Latihan Cepat & Tips"
        )
    }

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(SkyBlueDark, SkyBluePrimary, Color(0xFF38BDF8))
                        )
                    )
                    .padding(18.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = Color.White.copy(alpha = 0.2f),
                    modifier = Modifier.align(Alignment.TopStart)
                ) {
                    Text(
                        text = if (progress?.videoCompleted == true) "Video Selesai ✓" else "Video Pembelajaran",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = Color.Black.copy(alpha = 0.3f),
                    modifier = Modifier.align(Alignment.TopEnd)
                ) {
                    Text(
                        text = "${formatDurationMmSs(currentSec)} / ${formatDurationMmSs(duration)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }

                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        onClick = {
                            if (currentSec >= duration) currentSec = 0
                            isPlaying = !isPlaying
                        },
                        shape = CircleShape,
                        color = Color.White,
                        contentColor = SkyBluePrimary,
                        modifier = Modifier
                            .size(64.dp)
                            .testTag("video_play_pause_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = if (isPlaying) "Jeda video" else "Putar video",
                                modifier = Modifier.size(38.dp)
                            )
                        }
                    }
                    Text(
                        text = if (isPlaying) "Sedang memutar materi..." else chapter.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.White
                    )
                }

                Text(
                    text = "Stream siap Bunny CDN: ${chapter.videoStreamId}",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.8f),
                    modifier = Modifier.align(Alignment.BottomStart)
                )
            }

            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Slider(
                    value = currentSec.toFloat(),
                    onValueChange = { currentSec = it.toInt() },
                    onValueChangeFinished = {
                        val isDone = (currentSec.toFloat() / duration.toFloat()) >= 0.8f
                        onSaveWatchPosition(currentSec, isDone)
                    },
                    valueRange = 0f..duration.toFloat(),
                    colors = SliderDefaults.colors(
                        thumbColor = SkyBluePrimary,
                        activeTrackColor = SkyBluePrimary
                    )
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Kecepatan Putar:",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(1f, 1.25f).forEach { speed ->
                            FilterChip(
                                selected = playbackSpeed == speed,
                                onClick = { playbackSpeed = speed },
                                label = { Text("${speed}x") }
                            )
                        }
                    }
                }

                Text(
                    text = "Penanda Topik Video",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                checkpoints.forEach { (sec, label) ->
                    Surface(
                        onClick = {
                            currentSec = sec
                            isPlaying = true
                        },
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(label, style = MaterialTheme.typography.bodySmall)
                            Text(
                                text = formatDurationMmSs(sec),
                                style = MaterialTheme.typography.labelMedium,
                                color = SkyBluePrimary
                            )
                        }
                    }
                }

                Button(
                    onClick = {
                        isPlaying = false
                        currentSec = duration
                        autoCompletedTriggered = true
                        onSaveWatchPosition(duration, true)
                    },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (progress?.videoCompleted == true) LeafGreenSuccess else SkyBluePrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("complete_video_button")
                ) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        if (progress?.videoCompleted == true) "Video Sudah Selesai ✓"
                        else "Tandai Video Selesai (+15 ★)"
                    )
                }

                Text(
                    text = "Endpoint HLS: $hlsUrl",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
            }
        }
    }
}

@Composable
private fun ChapterSummarySection(
    chapter: ChapterEntity,
    isRead: Boolean,
    onMarkRead: () -> Unit,
    onGoToQuiz: () -> Unit
) {
    val bulletLines = remember(chapter.summaryContent) {
        chapter.summaryContent.split("\n").map { it.trim() }.filter { it.isNotEmpty() }
    }

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = LeafGreenContainer,
                    contentColor = LeafGreenSuccess,
                    modifier = Modifier.size(42.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.MenuBook, contentDescription = null)
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("Rangkuman Poin Inti", style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = if (isRead) "Sudah dibaca & dicatat" else "Baca perlahan lalu tandai selesai",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isRead) LeafGreenSuccess else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            bulletLines.forEach { line ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = line,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }

            Button(
                onClick = onMarkRead,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isRead) LeafGreenSuccess else SkyBluePrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("mark_summary_read_button")
            ) {
                Icon(Icons.Rounded.CheckCircle, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(if (isRead) "Rangkuman Sudah Dibaca ✓" else "Saya Sudah Paham (+10 ★)")
            }

            OutlinedButton(
                onClick = onGoToQuiz,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Icon(Icons.Rounded.Quiz, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Lanjut ke Kuis Berpembahasan")
            }
        }
    }
}

@Composable
private fun ChapterQuizIntroSection(
    questionCount: Int,
    progress: ChapterProgressEntity?,
    recentAttempts: List<com.example.data.local.QuizAttemptEntity>,
    onStartQuiz: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = CoralOrangeContainer,
                    contentColor = CoralOrangeSecondary,
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Quiz, contentDescription = null, modifier = Modifier.size(28.dp))
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("Kuis Berpembahasan", style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = "$questionCount soal pilihan ganda • Pembahasan muncul di setiap soal",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (progress?.quizCompleted == true) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SunnyGoldContainer,
                    contentColor = OnSunnyGoldContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Skor Terbaikmu", style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = "${progress.bestQuizScore}% (${progress.quizAttemptsCount}x percobaan)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Button(
                onClick = onStartQuiz,
                enabled = questionCount > 0,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CoralOrangeSecondary),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("start_quiz_button")
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(if (progress?.quizCompleted == true) "Ulangi Kuis Berpembahasan" else "Mulai Kuis Sekarang")
            }

            if (recentAttempts.isNotEmpty()) {
                Text("Riwayat Percobaan Bab Ini", style = MaterialTheme.typography.titleSmall)
                recentAttempts.take(3).forEach { attempt ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Benar ${attempt.correctCount}/${attempt.totalQuestions}",
                                style = MaterialTheme.typography.bodySmall
                            )
                            Text(
                                text = "Skor ${attempt.scorePercent}% • +${attempt.starsEarned} ★",
                                style = MaterialTheme.typography.labelLarge,
                                color = SkyBluePrimary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StudentQuizScreen(
    state: IcourseUiState,
    chapterId: String,
    onSubmitQuiz: (childId: String, chapterId: String, answers: Map<String, Int>) -> Unit,
    onClearOutcome: () -> Unit,
    onBackToChapter: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackToChapter() }

    val child = state.selectedChild ?: return
    val chapter = state.chapters.firstOrNull { it.id == chapterId }
    val questions = remember(state.quizQuestions, chapterId) {
        state.quizQuestions.filter { it.chapterId == chapterId }.sortedBy { it.orderIndex }
    }

    if (questions.isEmpty()) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Soal kuis belum tersedia.", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(12.dp))
            Button(onClick = onBackToChapter) { Text("Kembali") }
        }
        return
    }

    var currentIndex by remember(chapterId) { mutableIntStateOf(0) }
    val selectedAnswers = remember(chapterId) { mutableStateMapOf<String, Int>() }
    val outcome = state.lastQuizOutcome?.takeIf { it.attempt.chapterId == chapterId }

    if (outcome != null) {
        QuizResultAndReviewView(
            chapterTitle = chapter?.title ?: "Kuis Bab",
            questions = questions,
            selectedAnswers = selectedAnswers,
            scorePercent = outcome.attempt.scorePercent,
            correctCount = outcome.attempt.correctCount,
            starsEarned = outcome.attempt.starsEarned,
            onRetry = {
                selectedAnswers.clear()
                currentIndex = 0
                onClearOutcome()
            },
            onBackToChapter = onBackToChapter,
            modifier = modifier
        )
        return
    }

    val currentQuestion = questions[currentIndex.coerceIn(0, questions.lastIndex)]
    val chosenOption = selectedAnswers[currentQuestion.id]
    val hasAnsweredCurrent = chosenOption != null
    val isCurrentCorrect = chosenOption == currentQuestion.correctIndex

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Soal ${currentIndex + 1} dari ${questions.size}",
                        style = MaterialTheme.typography.titleMedium,
                        color = SkyBluePrimary
                    )
                    Text(
                        text = chapter?.title.orEmpty(),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                LinearProgressIndicator(
                    progress = { (currentIndex + 1).toFloat() / questions.size.toFloat() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(99.dp)),
                    color = CoralOrangeSecondary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Text(
                    text = currentQuestion.questionText,
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(20.dp)
                )
            }
        }

        val options = listOf(
            "A" to currentQuestion.optionA,
            "B" to currentQuestion.optionB,
            "C" to currentQuestion.optionC,
            "D" to currentQuestion.optionD
        )

        items(options.size) { index ->
            val (letter, optionText) = options[index]
            val isChosen = chosenOption == index
            val isCorrectOption = index == currentQuestion.correctIndex

            val containerColor = when {
                !hasAnsweredCurrent -> MaterialTheme.colorScheme.surface
                isCorrectOption -> LeafGreenContainer
                isChosen && !isCorrectOption -> DangerRedContainer
                else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            }
            val borderColor = when {
                !hasAnsweredCurrent -> MaterialTheme.colorScheme.outline
                isCorrectOption -> LeafGreenSuccess
                isChosen && !isCorrectOption -> DangerRed
                else -> MaterialTheme.colorScheme.outline
            }

            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = containerColor),
                border = BorderStroke(if (isChosen || (hasAnsweredCurrent && isCorrectOption)) 2.dp else 1.dp, borderColor),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable(enabled = !hasAnsweredCurrent) {
                        selectedAnswers[currentQuestion.id] = index
                    }
                    .testTag("quiz_option_$index")
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = when {
                            hasAnsweredCurrent && isCorrectOption -> LeafGreenSuccess
                            hasAnsweredCurrent && isChosen -> DangerRed
                            else -> SkyBlueContainer
                        },
                        contentColor = when {
                            hasAnsweredCurrent && (isCorrectOption || isChosen) -> Color.White
                            else -> SkyBluePrimary
                        },
                        modifier = Modifier.size(34.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(letter, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        }
                    }
                    Text(
                        text = optionText,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.weight(1f)
                    )
                    if (hasAnsweredCurrent && isCorrectOption) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = "Benar", tint = LeafGreenSuccess)
                    } else if (hasAnsweredCurrent && isChosen) {
                        Icon(Icons.Rounded.Cancel, contentDescription = "Salah", tint = DangerRed)
                    }
                }
            }
        }

        if (hasAnsweredCurrent) {
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isCurrentCorrect) LeafGreenContainer else SunnyGoldContainer
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("quiz_explanation_card")
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lightbulb,
                                contentDescription = null,
                                tint = if (isCurrentCorrect) LeafGreenSuccess else OnSunnyGoldContainer
                            )
                            Text(
                                text = if (isCurrentCorrect) "Hebat! Jawabanmu Benar!" else "Yuk Lihat Pembahasannya!",
                                style = MaterialTheme.typography.titleMedium,
                                color = if (isCurrentCorrect) OnLeafGreenContainer else OnSunnyGoldContainer
                            )
                        }
                        Text(
                            text = currentQuestion.explanationText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            item {
                val isLast = currentIndex == questions.lastIndex
                Button(
                    onClick = {
                        if (isLast) {
                            onSubmitQuiz(child.id, chapterId, selectedAnswers.toMap())
                        } else {
                            currentIndex++
                        }
                    },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag(if (isLast) "quiz_finish_button" else "quiz_next_button")
                ) {
                    Text(if (isLast) "Selesai & Lihat Skor" else "Soal Berikutnya")
                }
            }
        }
    }
}

@Composable
private fun QuizResultAndReviewView(
    chapterTitle: String,
    questions: List<QuizQuestionEntity>,
    selectedAnswers: Map<String, Int>,
    scorePercent: Int,
    correctCount: Int,
    starsEarned: Int,
    onRetry: () -> Unit,
    onBackToChapter: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = SunnyGoldContainer),
                modifier = Modifier.testTag("quiz_result_card")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        Icons.Rounded.EmojiEvents,
                        contentDescription = null,
                        tint = Color(0xFFC28100),
                        modifier = Modifier.size(52.dp)
                    )
                    Text(
                        text = if (scorePercent >= 80) "Luar Biasa!" else "Bagus, Terus Berlatih!",
                        style = MaterialTheme.typography.headlineSmall,
                        color = OnSunnyGoldContainer
                    )
                    Text(
                        text = "$scorePercent%",
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Bold,
                        color = SkyBluePrimary
                    )
                    Text(
                        text = "Benar $correctCount dari ${questions.size} soal • +$starsEarned Bintang",
                        style = MaterialTheme.typography.titleSmall,
                        color = OnSunnyGoldContainer
                    )
                    Text(
                        text = chapterTitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onRetry,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                ) {
                    Icon(Icons.Rounded.Replay, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Coba Lagi")
                }
                Button(
                    onClick = onBackToChapter,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("quiz_back_to_chapter_button")
                ) {
                    Text("Kembali ke Bab")
                }
            }
        }

        item {
            Text("Ulasan Lengkap & Pembahasan", style = MaterialTheme.typography.titleLarge)
        }

        items(questions.size) { index ->
            val q = questions[index]
            val userChoice = selectedAnswers[q.id]
            val optionList = listOf(q.optionA, q.optionB, q.optionC, q.optionD)
            val isCorrect = userChoice == q.correctIndex

            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, if (isCorrect) LeafGreenSuccess else CoralOrangeSecondary)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "${index + 1}. ${q.questionText}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Jawabanmu: ${userChoice?.let { optionList.getOrNull(it) } ?: "-"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isCorrect) LeafGreenSuccess else DangerRed
                    )
                    if (!isCorrect) {
                        Text(
                            text = "Jawaban Benar: ${optionList.getOrNull(q.correctIndex) ?: "-"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = LeafGreenSuccess,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SkyBlueContainer.copy(alpha = 0.6f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Pembahasan: ${q.explanationText}",
                            style = MaterialTheme.typography.bodySmall,
                            color = OnSkyBlueContainer,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StudentBadgesShowcase(
    badgeDefinitions: List<BadgeDefinitionEntity>,
    unlockedIds: Set<String>,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Koleksi Lencana", style = MaterialTheme.typography.titleLarge)
            Text(
                text = "${unlockedIds.size}/${badgeDefinitions.size} Terbuka",
                style = MaterialTheme.typography.labelLarge,
                color = SkyBluePrimary
            )
        }
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(badgeDefinitions, key = { it.id }) { badge ->
                val isUnlocked = badge.id in unlockedIds
                val (icon, bg, tint) = badgeVisualForKey(badge.iconKey)
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isUnlocked) bg else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                    ),
                    border = if (isUnlocked) BorderStroke(1.5.dp, tint.copy(alpha = 0.4f)) else null,
                    modifier = Modifier.width(156.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = if (isUnlocked) icon else Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = if (isUnlocked) tint else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(26.dp)
                            )
                            if (isUnlocked) {
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = null,
                                    tint = SunnyGoldTertiary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Text(
                            text = badge.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (isUnlocked) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = badge.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2
                        )
                    }
                }
            }
        }
    }
}
