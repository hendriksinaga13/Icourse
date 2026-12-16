package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AddComment
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.remote.CommunityPostDoc
import com.example.notifications.IcourseReminderScheduler
import com.example.ui.IcourseUiState
import com.example.ui.IcourseViewModel
import com.example.ui.components.formatEpochInTimezone
import com.example.ui.theme.CoralOrangeContainer
import com.example.ui.theme.CoralOrangeSecondary
import com.example.ui.theme.DangerRed
import com.example.ui.theme.LeafGreenContainer
import com.example.ui.theme.LeafGreenSuccess
import com.example.ui.theme.SkyBlueContainer
import com.example.ui.theme.SkyBluePrimary
import com.example.ui.theme.SunnyGoldContainer

@Composable
fun ParentCommunityTab(
    uiState: IcourseUiState,
    viewModel: IcourseViewModel
) {
    val context = LocalContext.current
    val tz = uiState.userProfile?.timezone ?: "WIB"
    var selectedCategory by remember { mutableStateOf("ALL") }
    var expandedPostId by remember { mutableStateOf<String?>(null) }
    var showCreatePostDialog by remember { mutableStateOf(false) }

    var hasNotifPermission by remember {
        mutableStateOf(IcourseReminderScheduler.hasNotificationPermission(context))
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotifPermission = granted || IcourseReminderScheduler.hasNotificationPermission(context)
        if (hasNotifPermission) {
            viewModel.syncLocalReminders(context)
            viewModel.showMessage("Pengingat notifikasi jadwal kelas & tugas aktif!")
        } else {
            viewModel.showMessage("Izin notifikasi belum diberikan. Anda tetap dapat melihat tugas di aplikasi.")
        }
    }

    LaunchedEffect(uiState.bookings, uiState.assignments, hasNotifPermission) {
        if (hasNotifPermission) {
            viewModel.syncLocalReminders(context)
        }
    }

    val filteredPosts = remember(uiState.communityPosts, selectedCategory) {
        if (selectedCategory == "ALL") uiState.communityPosts
        else uiState.communityPosts.filter { it.category == selectedCategory }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Community Header + Create Discussion Action
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = SkyBlueContainer.copy(alpha = 0.55f)),
                    border = BorderStroke(1.dp, SkyBluePrimary.copy(alpha = 0.25f))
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
                            Icon(Icons.Rounded.Forum, contentDescription = null, tint = SkyBluePrimary)
                            Text("Komunitas & Pengumuman iCourse", style = MaterialTheme.typography.titleMedium)
                        }
                        Text(
                            text = "Ruang aman khusus Orang Tua, Guru Terverifikasi, dan Admin iCourse untuk berdiskusi, info kelas tatap muka, dan tugas belajar anak.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { showCreatePostDialog = true },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("community_create_post_button")
                            ) {
                                Icon(Icons.Rounded.AddComment, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Buat Diskusi")
                            }
                            if (!hasNotifPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                OutlinedButton(
                                    onClick = { permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("enable_notifications_button")
                                ) {
                                    Icon(Icons.Rounded.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Aktifkan Notif")
                                }
                            }
                        }
                    }
                }
            }

            // Active Teacher Assignments & Reminders Overview
            if (uiState.assignments.isNotEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, CoralOrangeSecondary.copy(alpha = 0.4f))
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
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(Icons.Rounded.Assignment, contentDescription = null, tint = CoralOrangeSecondary)
                                    Text("Tugas Aktif dari Guru (${uiState.assignments.size})", style = MaterialTheme.typography.titleSmall)
                                }
                                if (hasNotifPermission) {
                                    Surface(shape = RoundedCornerShape(99.dp), color = LeafGreenContainer) {
                                        Text(
                                            text = "Pengingat Aktif",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = LeafGreenSuccess,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                            uiState.assignments.take(3).forEach { task ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = CoralOrangeContainer.copy(alpha = 0.35f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(task.title, style = MaterialTheme.typography.labelLarge)
                                        Text(
                                            text = "${task.teacherName} • Tenggat ${formatEpochInTimezone(task.dueEpochMs, tz)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = CoralOrangeSecondary
                                        )
                                        Text(task.description, style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Category Filter Chips
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(
                        listOf(
                            "ALL" to "Semua",
                            "PENGUMUMAN" to "Pengumuman Resmi",
                            "INFO_OFFLINE" to "Info Tatap Muka",
                            "DISKUSI" to "Forum Orang Tua"
                        )
                    ) { (catId, label) ->
                        FilterChip(
                            selected = selectedCategory == catId,
                            onClick = { selectedCategory = catId },
                            label = { Text(label) },
                            modifier = Modifier.testTag("community_filter_${catId.lowercase()}")
                        )
                    }
                }
            }

            // Community Posts Feed
            if (filteredPosts.isEmpty()) {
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
                            Text("Belum ada unggahan di kategori ini", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "Mulai diskusi ramah antar Orang Tua atau tunggu pengumuman terbaru dari Admin & Guru iCourse.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(filteredPosts, key = { it.id }) { post ->
                    CommunityPostCard(
                        post = post,
                        isOwnPost = post.authorId == viewModel.currentUid,
                        isExpanded = expandedPostId == post.id,
                        viewModel = viewModel,
                        onToggleComments = {
                            expandedPostId = if (expandedPostId == post.id) null else post.id
                        }
                    )
                }
            }
        }
    }

    if (showCreatePostDialog) {
        var title by remember { mutableStateOf("") }
        var content by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showCreatePostDialog = false },
            title = { Text("Buat Topik Diskusi Orang Tua") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Bagikan tips mendampingi belajar anak, pertanyaan seputar materi, atau pengalaman kelas iCourse.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Judul Topik (min. 3 huruf)") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("community_post_title_input")
                    )
                    OutlinedTextField(
                        value = content,
                        onValueChange = { content = it },
                        label = { Text("Isi Diskusi (min. 5 huruf)") },
                        minLines = 3,
                        maxLines = 6,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("community_post_content_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.createCommunityPost(title, content)
                        showCreatePostDialog = false
                    },
                    enabled = title.trim().length >= 3 && content.trim().length >= 5 && !uiState.isBusy,
                    modifier = Modifier.testTag("community_submit_post_button")
                ) {
                    Text("Terbitkan")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showCreatePostDialog = false }) { Text("Batal") }
            }
        )
    }
}

@Composable
private fun CommunityPostCard(
    post: CommunityPostDoc,
    isOwnPost: Boolean,
    isExpanded: Boolean,
    viewModel: IcourseViewModel,
    onToggleComments: () -> Unit
) {
    val (catLabel, catBg, catTint) = when (post.category) {
        "PENGUMUMAN" -> Triple("Pengumuman Resmi", SunnyGoldContainer, Color(0xFF7A4E00))
        "INFO_OFFLINE" -> Triple("Info Tatap Muka", LeafGreenContainer, LeafGreenSuccess)
        else -> Triple("Forum Orang Tua", SkyBlueContainer, SkyBluePrimary)
    }
    val roleLabel = when (post.authorRole) {
        "ADMIN" -> "Admin iCourse"
        "TEACHER" -> "Guru Terverifikasi"
        else -> "Orang Tua"
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, if (post.pinned) SkyBluePrimary else MaterialTheme.colorScheme.outline)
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
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(shape = RoundedCornerShape(99.dp), color = catBg) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = when (post.category) {
                                    "PENGUMUMAN" -> Icons.Rounded.Campaign
                                    "INFO_OFFLINE" -> Icons.Rounded.LocationOn
                                    else -> Icons.Rounded.Forum
                                },
                                contentDescription = stringResource(R.string.cd_community_post),
                                tint = catTint,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(catLabel, style = MaterialTheme.typography.labelSmall, color = catTint)
                        }
                    }
                    if (post.pinned) {
                        Icon(
                            imageVector = Icons.Rounded.PushPin,
                            contentDescription = "Disematkan",
                            tint = SkyBluePrimary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                if (isOwnPost) {
                    IconButton(
                        onClick = { viewModel.deleteCommunityPost(post.id) },
                        modifier = Modifier.testTag("delete_post_${post.id}")
                    ) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Hapus diskusi", tint = DangerRed)
                    }
                }
            }

            Text(post.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(
                text = "${post.authorName} • $roleLabel",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(post.content, style = MaterialTheme.typography.bodyMedium)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = { viewModel.likeCommunityPost(post.id) },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("like_post_${post.id}")
                ) {
                    Icon(Icons.Rounded.FavoriteBorder, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Apresiasi (${post.likesCount})")
                }
                TextButton(
                    onClick = onToggleComments,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("toggle_comments_${post.id}")
                ) {
                    Icon(Icons.Rounded.ChatBubbleOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Komentar (${post.commentsCount})")
                }
            }

            if (isExpanded) {
                val comments by viewModel.observePostComments(post.id).collectAsStateWithLifecycle(initialValue = emptyList())
                var commentDraft by remember(post.id) { mutableStateOf("") }

                HorizontalDivider()
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (comments.isEmpty()) {
                        Text(
                            text = "Belum ada komentar. Jadilah yang pertama menanggapi!",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        comments.sortedBy { it.createdAt?.seconds ?: 0L }.forEach { cmt ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = "${cmt.authorName} (${cmt.authorRole})",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = SkyBluePrimary
                                    )
                                    Text(cmt.body, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = commentDraft,
                            onValueChange = { commentDraft = it },
                            placeholder = { Text("Tulis balasan sopan...") },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("comment_input_${post.id}")
                        )
                        IconButton(
                            onClick = {
                                viewModel.addCommunityComment(post.id, commentDraft)
                                commentDraft = ""
                            },
                            enabled = commentDraft.trim().length >= 2,
                            modifier = Modifier.testTag("send_comment_${post.id}")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Send,
                                contentDescription = "Kirim komentar",
                                tint = SkyBluePrimary
                            )
                        }
                    }
                }
            }
        }
    }
}
