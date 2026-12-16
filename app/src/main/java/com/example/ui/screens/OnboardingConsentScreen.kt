package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.GppGood
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.LeafGreenContainer
import com.example.ui.theme.LeafGreenSuccess
import com.example.ui.theme.SkyBlueContainer
import com.example.ui.theme.SkyBluePrimary

@Composable
fun OnboardingConsentScreen(
    onAcceptConsent: (defaultRecordingConsent: Boolean) -> Unit,
    onOpenLegalDocument: (com.example.data.legal.LegalDocumentTab) -> Unit,
    modifier: Modifier = Modifier
) {
    var pdpChecked by remember { mutableStateOf(false) }
    var recordingChecked by remember { mutableStateOf(true) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        SkyBlueContainer.copy(alpha = 0.55f),
                        MaterialTheme.colorScheme.background
                    )
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SkyBluePrimary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Text(
                        text = "icourse",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = LeafGreenContainer,
                    contentColor = LeafGreenSuccess
                ) {
                    Text(
                        text = "TK–SMA • Aktif Awal SD 4–6",
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            Image(
                painter = painterResource(id = R.drawable.img_family_onboarding_1797387039378),
                contentDescription = stringResource(R.string.cd_onboarding_art),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .clip(RoundedCornerShape(24.dp))
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = stringResource(R.string.onboarding_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = stringResource(R.string.onboarding_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Komitmen Keamanan Anak & UU PDP",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    SafetyHighlightRow(
                        icon = Icons.Rounded.GppGood,
                        text = "Data anak seminimal mungkin (hanya nama panggilan, kelas, & avatar)."
                    )
                    SafetyHighlightRow(
                        icon = Icons.Rounded.Block,
                        text = "100% bebas iklan dan tanpa fitur pesan pribadi (DM) dengan anak."
                    )
                    SafetyHighlightRow(
                        icon = Icons.Rounded.VerifiedUser,
                        text = "Seluruh guru melewati verifikasi identitas dan latar belakang."
                    )
                    SafetyHighlightRow(
                        icon = Icons.Rounded.Shield,
                        text = "Batas waktu belajar harian & akses keluar Mode Siswa dilindungi PIN Orang Tua."
                    )
                }
            }

            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = stringResource(R.string.onboarding_pdp_title),
                        style = MaterialTheme.typography.titleMedium
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { pdpChecked = !pdpChecked }
                            .padding(vertical = 4.dp)
                            .testTag("pdp_consent_checkbox_row"),
                        verticalAlignment = Alignment.Top
                    ) {
                        Checkbox(
                            checked = pdpChecked,
                            onCheckedChange = { pdpChecked = it },
                            modifier = Modifier.testTag("pdp_consent_checkbox")
                        )
                        Text(
                            text = stringResource(R.string.onboarding_pdp_checkbox),
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(top = 10.dp, end = 8.dp)
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { recordingChecked = !recordingChecked }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Checkbox(
                            checked = recordingChecked,
                            onCheckedChange = { recordingChecked = it },
                            modifier = Modifier.testTag("recording_consent_checkbox")
                        )
                        Text(
                            text = stringResource(R.string.onboarding_recording_checkbox),
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(top = 10.dp, end = 8.dp)
                        )
                    }

                    TextButton(
                        onClick = { onOpenLegalDocument(com.example.data.legal.LegalDocumentTab.SUMMARY) },
                        modifier = Modifier.testTag("open_legal_doc_button")
                    ) {
                        Text("Baca Syarat Layanan & Kebijakan Privasi UU PDP")
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TextButton(
                            onClick = { onOpenLegalDocument(com.example.data.legal.LegalDocumentTab.TERMS) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Syarat (9 Pasal)")
                        }
                        TextButton(
                            onClick = { onOpenLegalDocument(com.example.data.legal.LegalDocumentTab.PRIVACY) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Privasi UU PDP (10 Pasal)")
                        }
                    }
                }
            }

            Button(
                onClick = { onAcceptConsent(recordingChecked) },
                enabled = pdpChecked,
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("onboarding_accept_button")
            ) {
                Text(
                    text = stringResource(R.string.onboarding_start_button),
                    style = MaterialTheme.typography.titleMedium
                )
            }

            Text(
                text = "Akun demo siap pakai: Ibu Nadia Pratama (PIN Orang Tua: 1234)",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun SafetyHighlightRow(icon: ImageVector, text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = LeafGreenSuccess,
            modifier = Modifier.size(22.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
