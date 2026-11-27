package com.example.ui.components

import android.util.Patterns
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.PersonOutline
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AeroBlue
import com.example.ui.theme.CloverGreen
import com.example.ui.theme.JuminoPink

enum class LoginProviderKind {
    GOOGLE,
    APPLE,
    EMAIL
}

@Composable
fun LoginProvidersSection(
    isSigningIn: Boolean,
    activeProvider: LoginProviderKind?,
    signedInUserName: String? = null,
    customEmail: String = "",
    statusMessage: String? = null,
    isStatusError: Boolean = false,
    onContinueSignedInClick: (() -> Unit)? = null,
    onContinueCustomEmailClick: (() -> Unit)? = null,
    onGoogleClick: () -> Unit,
    onAppleClick: () -> Unit,
    onEmailClick: () -> Unit,
    onGuestModeClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (!signedInUserName.isNullOrBlank() && onContinueSignedInClick != null) {
            Button(
                onClick = onContinueSignedInClick,
                enabled = !isSigningIn,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CloverGreen),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .testTag("intro_continue_signed_in_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.AccountCircle,
                    contentDescription = "Masuk dengan akun yang sedang login",
                    tint = Color.White
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Masuk sebagai $signedInUserName 👑",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White
                )
            }
        } else if (customEmail.isNotBlank() && onContinueCustomEmailClick != null) {
            Button(
                onClick = onContinueCustomEmailClick,
                enabled = !isSigningIn,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CloverGreen),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .testTag("intro_continue_email_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.Email,
                    contentDescription = "Masuk dengan email tersimpan",
                    tint = Color.White
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Lanjut dengan $customEmail ✉️",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White
                )
            }
        }

        // 1. Lanjutkan dengan Google
        OutlinedButton(
            onClick = onGoogleClick,
            enabled = !isSigningIn,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = Color.White,
                contentColor = Color(0xFF1F1F1F)
            ),
            border = BorderStroke(1.2.dp, Color(0xFFDADCE0)),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .testTag("login_google_button")
        ) {
            if (isSigningIn && activeProvider == LoginProviderKind.GOOGLE) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = Color(0xFF4285F4)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Menghubungkan Google...",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF4285F4)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "G",
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Lanjutkan dengan Google",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // 2. Lanjutkan dengan Apple
        Button(
            onClick = onAppleClick,
            enabled = !isSigningIn,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF111318),
                contentColor = Color.White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .testTag("login_apple_button")
        ) {
            if (isSigningIn && activeProvider == LoginProviderKind.APPLE) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = Color.White
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Menghubungkan Apple...",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "",
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Lanjutkan dengan Apple",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // 3. Lanjutkan dengan Email sendiri
        Button(
            onClick = onEmailClick,
            enabled = !isSigningIn,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = JuminoPink,
                contentColor = Color.White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .testTag("login_email_button")
        ) {
            Icon(
                imageVector = Icons.Filled.Email,
                contentDescription = "Lanjutkan dengan Email sendiri",
                tint = Color.White,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = "Lanjutkan dengan Email sendiri",
                style = MaterialTheme.typography.labelLarge,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        }

        // 4. Mode Tamu (ditampilkan di Intro)
        if (onGuestModeClick != null) {
            OutlinedButton(
                onClick = onGuestModeClick,
                enabled = !isSigningIn,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .testTag("intro_guest_mode_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.PersonOutline,
                    contentDescription = "Mode Tamu"
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Mode Tamu (Tanpa Login) 👤",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }

        if (!statusMessage.isNullOrBlank()) {
            Surface(
                color = if (isStatusError) {
                    MaterialTheme.colorScheme.errorContainer
                } else {
                    MaterialTheme.colorScheme.secondaryContainer
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = statusMessage,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isStatusError) {
                        MaterialTheme.colorScheme.onErrorContainer
                    } else {
                        MaterialTheme.colorScheme.onSecondaryContainer
                    },
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(10.dp)
                )
            }
        }
    }
}

@Composable
fun CustomEmailLoginDialog(
    initialEmail: String = "",
    isSendingLink: Boolean,
    feedbackMessage: String?,
    feedbackIsError: Boolean,
    onContinueLocalEmail: (email: String, displayName: String) -> Unit,
    onSendFirebaseEmailLink: (email: String) -> Unit,
    onDismiss: () -> Unit
) {
    var email by rememberSaveable { mutableStateOf(initialEmail) }
    var displayName by rememberSaveable { mutableStateOf("") }
    var validationError by rememberSaveable { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = { if (!isSendingLink) onDismiss() },
        title = {
            Text(
                text = "Lanjutkan dengan Email Sendiri ✉️",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Ketik alamat email milikmu sendiri untuk masuk ke aplikasi Ketua Shakilla:",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = email,
                    onValueChange = {
                        email = it.take(120)
                        validationError = null
                    },
                    label = { Text("Alamat Email Sendiri *") },
                    placeholder = { Text("contoh: shakilla@gmail.com") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_email_input")
                )

                OutlinedTextField(
                    value = displayName,
                    onValueChange = { displayName = it.take(60) },
                    label = { Text("Nama Panggilan (opsional)") },
                    placeholder = { Text("Ketua Shakilla") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_email_name_input")
                )

                val errorToShow = validationError ?: feedbackMessage
                if (!errorToShow.isNullOrBlank()) {
                    val isErr = validationError != null || feedbackIsError
                    Surface(
                        color = if (isErr) {
                            MaterialTheme.colorScheme.errorContainer
                        } else {
                            MaterialTheme.colorScheme.secondaryContainer
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = errorToShow,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isErr) {
                                MaterialTheme.colorScheme.onErrorContainer
                            } else {
                                MaterialTheme.colorScheme.onSecondaryContainer
                            },
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                Button(
                    onClick = {
                        val clean = email.trim()
                        if (clean.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(clean).matches()) {
                            validationError = "Masukkan alamat email yang benar ya (misal: nama@gmail.com)."
                        } else {
                            validationError = null
                            onContinueLocalEmail(clean, displayName.trim())
                        }
                    },
                    enabled = !isSendingLink,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CloverGreen),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("email_local_continue_button")
                ) {
                    Text(
                        text = "Masuk dengan Email Ini ✉️👑",
                        color = Color.White,
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                OutlinedButton(
                    onClick = {
                        val clean = email.trim()
                        if (clean.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(clean).matches()) {
                            validationError = "Masukkan alamat email yang benar dulu ya."
                        } else {
                            validationError = null
                            onSendFirebaseEmailLink(clean)
                        }
                    },
                    enabled = !isSendingLink,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, AeroBlue),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("email_firebase_link_button")
                ) {
                    if (isSendingLink) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Mengirim Link Verifikasi...")
                    } else {
                        Text(
                            text = "Kirim Link Verifikasi Email (Cloud) ☁️",
                            color = AeroBlue,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isSendingLink,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("Tutup")
            }
        }
    )
}
