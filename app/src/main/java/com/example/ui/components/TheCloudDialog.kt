package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeveloperMode
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.data.LocalAppStrings
import com.example.data.ShakillaData
import com.example.ui.ShakillaUiState
import com.example.ui.theme.AeroBlue
import com.example.ui.theme.CloverGreen
import com.example.ui.theme.JuminoPink
import kotlinx.coroutines.launch

@Composable
fun TheCloudSectionCard(
    uiState: ShakillaUiState,
    onOpenTheCloudDialog: () -> Unit
) {
    GlossyAeroCard(accentColor = AeroBlue) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Filled.CloudDone,
                contentDescription = "The Cloud",
                tint = AeroBlue,
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "☁️ The Cloud — Pindah & Save Data",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.tertiary
                )
                Text(
                    text = if (uiState.isSignedIn) {
                        "Terhubung ke Firebase Cloud (${uiState.userDisplayName}) ✅"
                    } else {
                        "Mode Backup Lokal & Siap Pindah HP 📲"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = CloverGreen,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Button(
            onClick = onOpenTheCloudDialog,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = AeroBlue),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .testTag("open_the_cloud_button")
        ) {
            Icon(
                imageVector = Icons.Filled.CloudUpload,
                contentDescription = "Buka The Cloud",
                tint = Color.White
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "The Cloud (Save Data & Pindah Data) ☁️📲",
                style = MaterialTheme.typography.labelLarge,
                color = Color.White
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        AppDescriptionDevLocationBox()
    }
}

@Composable
fun AppDescriptionDevLocationBox(modifier: Modifier = Modifier) {
    val strings = LocalAppStrings.current
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.Top) {
                Icon(
                    imageVector = Icons.Filled.Info,
                    contentDescription = "Deskripsi Aplikasi",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "📝 Deskripsi",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "${strings.appName} App v ${BuildConfig.VERSION_NAME} (Juminocore × Frutiger Aero Edition) dengan fitur The Cloud untuk Save Data & Pindah Data antar HP (Biodata, 25 Surat Fix, 29 Teman 2A, Toko & AR 3D, Ketuapoins VIP, serta AI Drone Tikar).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Row(verticalAlignment = Alignment.Top) {
                Icon(
                    imageVector = Icons.Filled.DeveloperMode,
                    contentDescription = "Developer",
                    tint = CloverGreen,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "👩‍💻 Dev (Developer)",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = CloverGreen
                    )
                    Text(
                        text = "${ShakillaData.COMPANY_FULL}\nTim Inti: Ketua Shakilla (Admin 2), Memey (Admin 1), Mas Buni, Muna & Tim Drone Tikar.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Row(verticalAlignment = Alignment.Top) {
                Icon(
                    imageVector = Icons.Filled.LocationOn,
                    contentDescription = "Lokasi",
                    tint = AeroBlue,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "📍 Lokasi",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = AeroBlue
                    )
                    Text(
                        text = "🏡 Base: Jl. Cemara No 140, Indonesia 🇮🇩 (eks Jl. Gilingrejo No 10)\n" +
                            "🏫 Sekolah: Kelas 2A MI Nurul Islam (Gedung Juminocore)\n" +
                            "☁️ Server The Cloud: Firebase Cloud Firestore Global Sync",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
fun TheCloudDialog(
    uiState: ShakillaUiState,
    onSaveToCloud: suspend () -> Result<String>,
    onRestoreFromCloud: suspend () -> Result<String>,
    onExportTransferCode: suspend () -> String,
    onImportTransferCode: suspend (String) -> Result<String>,
    onDismiss: () -> Unit
) {
    val scope = rememberCoroutineScope()
    @Suppress("DEPRECATION")
    val clipboardManager = LocalClipboardManager.current

    var isBusy by remember { mutableStateOf(false) }
    var statusText by remember { mutableStateOf<String?>(null) }
    var statusIsError by remember { mutableStateOf(false) }
    var importCodeInput by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = { if (!isBusy) onDismiss() },
        title = {
            Text(
                text = "☁️ The Cloud — Pindah & Save Data",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (uiState.isSignedIn) {
                            "Akun Cloud Aktif: ${uiState.userDisplayName} (${uiState.userEmail.ifBlank { uiState.userId.take(10) }}). Save & Pindah Data langsung tersinkron ke Firestore!"
                        } else {
                            "Kamu sedang dalam Mode Lokal/Tamu (${uiState.userEmail.ifBlank { "Tanpa Login" }}). Kamu bisa Save Data ke paket pindahan JSON di bawah, atau Login Google/Apple di Setelan untuk sync otomatis!"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(10.dp)
                    )
                }

                // 1. Save Data ke The Cloud
                Button(
                    onClick = {
                        if (!isBusy) {
                            isBusy = true
                            statusText = null
                            scope.launch {
                                val res = onSaveToCloud()
                                isBusy = false
                                res.onSuccess { msg ->
                                    statusText = msg
                                    statusIsError = false
                                }.onFailure { err ->
                                    statusText = err.localizedMessage ?: "Gagal menyimpan data ke The Cloud."
                                    statusIsError = true
                                }
                            }
                        }
                    },
                    enabled = !isBusy,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CloverGreen),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("cloud_save_data_button")
                ) {
                    if (isBusy) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    } else {
                        Icon(
                            imageVector = Icons.Filled.CloudUpload,
                            contentDescription = "Save Data ke The Cloud",
                            tint = Color.White
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    Text("Save Data ke The Cloud ☁️⬆️", color = Color.White)
                }

                // 2. Pindah Data / Muat dari The Cloud
                Button(
                    onClick = {
                        if (!isBusy) {
                            isBusy = true
                            statusText = null
                            scope.launch {
                                val res = onRestoreFromCloud()
                                isBusy = false
                                res.onSuccess { msg ->
                                    statusText = msg
                                    statusIsError = false
                                }.onFailure { err ->
                                    statusText = err.localizedMessage ?: "Gagal memuat data dari The Cloud."
                                    statusIsError = true
                                }
                            }
                        }
                    },
                    enabled = !isBusy,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AeroBlue),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("cloud_restore_from_cloud_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.CloudDownload,
                        contentDescription = "Muat Data dari The Cloud",
                        tint = Color.White
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Muat Data dari The Cloud ☁️⬇️", color = Color.White)
                }

                // 3. Pindah Data Antar HP via Kode Backup
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "📲 Pindah Data Antar HP (Salin / Tempel Backup)",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )

                        OutlinedButton(
                            onClick = {
                                if (!isBusy) {
                                    isBusy = true
                                    scope.launch {
                                        val code = onExportTransferCode()
                                        clipboardManager.setText(AnnotatedString(code))
                                        isBusy = false
                                        statusText = "Kode Pindah Data The Cloud disalin ke Clipboard! Tempel di HP baru untuk pindah semua data ☁️📋"
                                        statusIsError = false
                                    }
                                }
                            },
                            enabled = !isBusy,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, JuminoPink),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("cloud_copy_transfer_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ContentCopy,
                                contentDescription = "Salin Kode Pindah Data",
                                tint = JuminoPink
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Salin Kode Pindah Data (Export) 📋", color = JuminoPink)
                        }

                        OutlinedTextField(
                            value = importCodeInput,
                            onValueChange = { importCodeInput = it },
                            label = { Text("Tempel Kode Pindahan dari HP Lama") },
                            placeholder = { Text("{\"app\":\"KetuaShakillaTheCloud\"...}") },
                            maxLines = 3,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("cloud_import_code_input")
                        )

                        Button(
                            onClick = {
                                if (!isBusy) {
                                    isBusy = true
                                    scope.launch {
                                        val res = onImportTransferCode(importCodeInput)
                                        isBusy = false
                                        res.onSuccess { msg ->
                                            importCodeInput = ""
                                            statusText = msg
                                            statusIsError = false
                                        }.onFailure { err ->
                                            statusText = err.localizedMessage ?: "Kode pindahan tidak valid."
                                            statusIsError = true
                                        }
                                    }
                                }
                            },
                            enabled = !isBusy && importCodeInput.isNotBlank(),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("cloud_apply_transfer_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Restore,
                                contentDescription = "Terapkan Data Pindahan"
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Pindah Data Masuk Sekarang 📥")
                        }
                    }
                }

                if (!statusText.isNullOrBlank()) {
                    Surface(
                        color = if (statusIsError) {
                            MaterialTheme.colorScheme.errorContainer
                        } else {
                            MaterialTheme.colorScheme.primaryContainer
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = statusText.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = if (statusIsError) {
                                MaterialTheme.colorScheme.onErrorContainer
                            } else {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            },
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                AppDescriptionDevLocationBox()
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isBusy,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("Tutup")
            }
        }
    )
}
