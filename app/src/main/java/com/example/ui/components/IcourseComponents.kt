package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.legal.LegalDocumentTab
import com.example.data.remote.BadgeMilestone
import com.example.ui.theme.CoralOrangeContainer
import com.example.ui.theme.CoralOrangeSecondary
import com.example.ui.theme.DangerRed
import com.example.ui.theme.LeafGreenContainer
import com.example.ui.theme.LeafGreenSuccess
import com.example.ui.theme.SkyBlueContainer
import com.example.ui.theme.SkyBluePrimary
import com.example.ui.theme.SunnyGoldContainer
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

data class AvatarOption(
    val key: String,
    val label: String,
    val icon: ImageVector,
    val containerColor: Color,
    val iconColor: Color
)

val ChildAvatarOptions = listOf(
    AvatarOption("roket", "Roket", Icons.Rounded.RocketLaunch, SkyBlueContainer, SkyBluePrimary),
    AvatarOption("bintang", "Bintang", Icons.Rounded.Star, SunnyGoldContainer, Color(0xFFC28100)),
    AvatarOption("kucing", "Kucing", Icons.Rounded.Pets, CoralOrangeContainer, CoralOrangeSecondary),
    AvatarOption("sains", "Peneliti", Icons.Rounded.Science, LeafGreenContainer, LeafGreenSuccess),
    AvatarOption("penjelajah", "Penjelajah", Icons.Rounded.Explore, Color(0xFFEDE9FE), Color(0xFF6D28D9)),
    AvatarOption("ajaib", "Ceria", Icons.Rounded.AutoAwesome, Color(0xFFFCE7F3), Color(0xFFBE185D))
)

fun avatarOptionForKey(key: String): AvatarOption =
    ChildAvatarOptions.firstOrNull { it.key == key } ?: ChildAvatarOptions.first()

@Composable
fun ChildAvatarBadge(
    avatarKey: String,
    size: Dp = 52.dp,
    modifier: Modifier = Modifier
) {
    val option = avatarOptionForKey(avatarKey)
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(option.containerColor),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = option.icon,
            contentDescription = stringResource(R.string.cd_child_avatar),
            tint = option.iconColor,
            modifier = Modifier.size(size * 0.56f)
        )
    }
}

@Composable
fun StudyLimitProgressBar(
    usedMinutes: Int,
    limitMinutes: Int,
    modifier: Modifier = Modifier
) {
    val safeLimit = limitMinutes.coerceAtLeast(1)
    val progress = (usedMinutes.toFloat() / safeLimit.toFloat()).coerceIn(0f, 1f)
    val isReached = usedMinutes >= safeLimit
    val barColor = when {
        isReached -> DangerRed
        progress >= 0.75f -> CoralOrangeSecondary
        else -> LeafGreenSuccess
    }
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (isReached) "Batas waktu hari ini tercapai" else "Waktu belajar hari ini",
                style = MaterialTheme.typography.labelMedium,
                color = if (isReached) DangerRed else MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "$usedMinutes / $safeLimit menit",
                style = MaterialTheme.typography.labelLarge,
                color = barColor
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(99.dp)),
            color = barColor,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )
    }
}

@Composable
fun ParentPinDialog(
    title: String = "Verifikasi PIN Orang Tua",
    subtitle: String = "Masukkan 4 digit PIN Orang Tua Anda untuk melanjutkan.",
    errorMessage: String?,
    onConfirmPin: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var pinText by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Rounded.Lock,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        },
        title = { Text(text = title, style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = pinText,
                    onValueChange = { input ->
                        if (input.length <= 4 && input.all { it.isDigit() }) {
                            pinText = input
                        }
                    },
                    label = { Text("PIN Orang Tua (4 angka)") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    isError = errorMessage != null,
                    supportingText = errorMessage?.let { msg -> { Text(msg) } },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("parent_pin_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirmPin(pinText) },
                enabled = pinText.length == 4,
                modifier = Modifier.testTag("parent_pin_confirm_button")
            ) {
                Text("Verifikasi")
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
fun PdpLegalDocumentDialog(
    initialTab: LegalDocumentTab = LegalDocumentTab.SUMMARY,
    onDismiss: () -> Unit
) {
    com.example.ui.screens.LegalDocumentsFullDialog(
        initialTab = initialTab,
        onDismiss = onDismiss
    )
}

@Composable
fun MetricPill(
    label: String,
    value: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = containerColor,
        contentColor = contentColor,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(text = value, style = MaterialTheme.typography.titleLarge)
            Text(text = label, style = MaterialTheme.typography.labelSmall)
        }
    }
}

fun formatRupiahIdr(amount: Int): String {
    val nf = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
    nf.maximumFractionDigits = 0
    return nf.format(amount)
}

fun formatDurationMmSs(totalSeconds: Int): String {
    val safe = totalSeconds.coerceAtLeast(0)
    val mins = safe / 60
    val secs = safe % 60
    return "%02d:%02d".format(mins, secs)
}

fun formatCountdownMmSs(remainingMs: Long): String {
    val totalSec = (remainingMs / 1000L).coerceAtLeast(0L).toInt()
    return formatDurationMmSs(totalSec)
}

fun formatEpochInTimezone(epochMs: Long, tzCode: String): String {
    val normalized = when (tzCode.uppercase()) {
        "WITA" -> "WITA"
        "WIT" -> "WIT"
        else -> "WIB"
    }
    val gmtId = when (normalized) {
        "WITA" -> "GMT+08:00"
        "WIT" -> "GMT+09:00"
        else -> "GMT+07:00"
    }
    val formatter = SimpleDateFormat("EEE, dd MMM yyyy • HH:mm", Locale("id", "ID"))
    formatter.timeZone = TimeZone.getTimeZone(gmtId)
    return "${formatter.format(Date(epochMs))} $normalized"
}

fun badgeVisualForKey(iconKey: String): Triple<ImageVector, Color, Color> = when (iconKey) {
    "video" -> Triple(Icons.Rounded.RocketLaunch, SkyBlueContainer, SkyBluePrimary)
    "summary" -> Triple(Icons.Rounded.AutoAwesome, LeafGreenContainer, LeafGreenSuccess)
    "quiz" -> Triple(Icons.Rounded.School, CoralOrangeContainer, CoralOrangeSecondary)
    "trophy" -> Triple(Icons.Rounded.Star, SunnyGoldContainer, Color(0xFFC28100))
    "star" -> Triple(Icons.Rounded.Star, Color(0xFFEDE9FE), Color(0xFF6D28D9))
    else -> Triple(Icons.Rounded.Explore, SkyBlueContainer, SkyBluePrimary)
}

@Composable
fun BadgeUnlockedDialog(
    badges: List<BadgeMilestone>,
    onDismiss: () -> Unit
) {
    if (badges.isEmpty()) return
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(SunnyGoldContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Star,
                    contentDescription = null,
                    tint = Color(0xFFC28100),
                    modifier = Modifier.size(34.dp)
                )
            }
        },
        title = {
            Text(
                text = if (badges.size == 1) "Hore! Lencana Baru Terbuka!" else "Hore! ${badges.size} Lencana Baru Terbuka!",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                badges.forEach { badge ->
                    val (icon, bg, tint) = badgeVisualForKey(badge.iconKey)
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = bg)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = tint,
                                modifier = Modifier.size(28.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = badge.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = badge.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                modifier = Modifier.testTag("dismiss_badge_unlocked_button")
            ) {
                Text("Keren, Lanjutkan!")
            }
        }
    )
}
