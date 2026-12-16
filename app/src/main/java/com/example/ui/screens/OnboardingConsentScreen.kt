package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.legal.LegalDocumentTab
import com.example.ui.components.PdpLegalDocumentDialog
import com.example.ui.theme.LeafGreenContainer
import com.example.ui.theme.LeafGreenSuccess
import com.example.ui.theme.SkyBlueContainer
import com.example.ui.theme.SkyBluePrimary

@Composable
fun OnboardingConsentScreen(
    googleEmail: String,
    initialDisplayName: String,
    isBusy: Boolean,
    onSubmitRegistration: (
        fullName: String,
        phone: String,
        timezone: String,
        parentPin: String,
        allowPrivateRecording: Boolean
    ) -> Unit,
    onSwitchGoogleAccount: () -> Unit,
    modifier: Modifier = Modifier
) {
    var fullName by remember(initialDisplayName) { mutableStateOf(initialDisplayName) }
    var phone by remember { mutableStateOf("") }
    var timezone by remember { mutableStateOf("WIB") }
    var parentPin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }
    var pdpChecked by remember { mutableStateOf(false) }
    var recordingChecked by remember { mutableStateOf(false) }
    var legalDialogTab by remember { mutableStateOf<LegalDocumentTab?>(null) }

    val pinValid = parentPin.length == 4 && parentPin == confirmPin
    val phoneDigits = phone.filter { it.isDigit() || it == '+' }
    val formValid = fullName.trim().length >= 2 && phoneDigits.length >= 8 && pinValid && pdpChecked && !isBusy

    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier.widthIn(max = 560.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.onboarding_title),
                            style = MaterialTheme.typography.headlineSmall
                        )
                        Text(
                            text = stringResource(R.string.onboarding_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    OutlinedButton(
                        onClick = onSwitchGoogleAccount,
                        modifier = Modifier.testTag("onboarding_logout_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Keluar")
                    }
                }

                // Connected Gmail Card
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SkyBlueContainer.copy(alpha = 0.7f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Rounded.Email, contentDescription = null, tint = SkyBluePrimary)
                        Column {
                            Text("Akun Google Terhubung", style = MaterialTheme.typography.labelMedium, color = SkyBluePrimary)
                            Text(googleEmail.ifBlank { "Akun Google" }, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }

                // Form Card
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = fullName,
                            onValueChange = { fullName = it },
                            label = { Text("Nama Lengkap Orang Tua / Wali") },
                            leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("onboarding_fullname_input")
                        )

                        OutlinedTextField(
                            value = phone,
                            onValueChange = { phone = it },
                            label = { Text("Nomor WhatsApp Aktif (untuk pengingat kelas)") },
                            placeholder = { Text("Contoh: 081234567890") },
                            leadingIcon = { Icon(Icons.Rounded.Phone, contentDescription = null) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            supportingText = {
                                if (phone.isNotEmpty() && phoneDigits.length < 8) {
                                    Text("Masukkan minimal 8 digit nomor WhatsApp.")
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("onboarding_phone_input")
                        )

                        Text("Zona Waktu Keluarga", style = MaterialTheme.typography.labelLarge)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("WIB", "WITA", "WIT").forEach { tz ->
                                FilterChip(
                                    selected = timezone == tz,
                                    onClick = { timezone = tz },
                                    label = { Text(tz) },
                                    modifier = Modifier.testTag("onboarding_tz_$tz")
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = parentPin,
                                onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) parentPin = it },
                                label = { Text("PIN 4 Digit") },
                                leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
                                singleLine = true,
                                visualTransformation = PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("onboarding_pin_input")
                            )
                            OutlinedTextField(
                                value = confirmPin,
                                onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) confirmPin = it },
                                label = { Text("Ulangi PIN") },
                                singleLine = true,
                                visualTransformation = PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                isError = confirmPin.length == 4 && confirmPin != parentPin,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("onboarding_confirm_pin_input")
                            )
                        }
                        Text(
                            text = "PIN 4 digit melindungi jalan keluar dari Mode Siswa dan pengaturan waktu belajar anak.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // UU PDP Consent Card
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = LeafGreenContainer.copy(alpha = 0.45f)),
                    border = BorderStroke(1.dp, LeafGreenSuccess.copy(alpha = 0.35f))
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
                            Icon(Icons.Rounded.Shield, contentDescription = null, tint = LeafGreenSuccess)
                            Text(
                                text = stringResource(R.string.onboarding_pdp_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Row(verticalAlignment = Alignment.Top) {
                            Checkbox(
                                checked = pdpChecked,
                                onCheckedChange = { pdpChecked = it },
                                modifier = Modifier.testTag("onboarding_pdp_checkbox")
                            )
                            Text(
                                text = stringResource(R.string.onboarding_pdp_checkbox),
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(top = 10.dp)
                            )
                        }

                        Row(verticalAlignment = Alignment.Top) {
                            Checkbox(
                                checked = recordingChecked,
                                onCheckedChange = { recordingChecked = it },
                                modifier = Modifier.testTag("onboarding_recording_checkbox")
                            )
                            Text(
                                text = stringResource(R.string.onboarding_recording_checkbox),
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(top = 10.dp)
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TextButton(onClick = { legalDialogTab = LegalDocumentTab.TERMS }) {
                                Text("Baca Syarat Layanan")
                            }
                            TextButton(onClick = { legalDialogTab = LegalDocumentTab.PRIVACY }) {
                                Text("Baca Kebijakan Privasi")
                            }
                        }
                    }
                }

                Button(
                    onClick = {
                        onSubmitRegistration(
                            fullName.trim(),
                            phoneDigits,
                            timezone,
                            parentPin,
                            recordingChecked
                        )
                    },
                    enabled = formValid,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("onboarding_submit_button")
                ) {
                    if (isBusy) {
                        CircularProgressIndicator(
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                    }
                    Text(
                        text = stringResource(R.string.onboarding_start_button),
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
        }
    }

    legalDialogTab?.let { tab ->
        PdpLegalDocumentDialog(
            initialTab = tab,
            onDismiss = { legalDialogTab = null }
        )
    }
}
