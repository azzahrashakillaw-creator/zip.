package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.data.DroneChatMessage
import com.example.data.LocalAppStrings
import com.example.data.ShakillaData
import com.example.ui.CloudDataState
import com.example.ui.ShakillaUiState
import com.example.ui.components.DroneTikarMascotAvatar
import com.example.ui.components.DroneTikarRadarVisual
import com.example.ui.components.GlossyAeroCard
import com.example.ui.theme.AeroAqua
import com.example.ui.theme.AeroBlue
import com.example.ui.theme.AeroSky
import com.example.ui.theme.CloverGreen
import com.example.ui.theme.JuminoPink
import com.example.ui.theme.JuminoPinkBright

@Composable
fun DroneChatScreen(
    uiState: ShakillaUiState,
    onSelectDroneMode: (Int) -> Unit,
    onSendMessage: (String) -> Unit,
    onClearChat: () -> Unit,
    onDismissError: () -> Unit
) {
    val strings = LocalAppStrings.current
    var messageInput by rememberSaveable { mutableStateOf("") }
    var showModePanel by rememberSaveable { mutableStateOf(false) }
    var showClearDialog by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()

    val activeMode = ShakillaData.droneModes.getOrElse(uiState.selectedDroneModeIndex) {
        ShakillaData.droneModes.first()
    }
    val chatMessages = (uiState.droneChatsState as? CloudDataState.Success)?.data ?: emptyList()

    LaunchedEffect(chatMessages.size, uiState.droneStreamingReply) {
        val total = chatMessages.size + if (uiState.droneStreamingReply != null) 1 else 0
        if (total > 0) {
            listState.animateScrollToItem(total - 1)
        }
    }

    val quickPrompts = listOf(
        "Status Drone Tikar sekarang gimana? 🚁",
        "Ceritain selam Palung Mariana 11KM! 🌊",
        "Tes aku hafalan surat Asy-Syams! ☀️",
        "Cek garasi Honda Brio LCD RGB 🚗🌈"
    )

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            // Drone Tikar Header + Mode Switcher
            GlossyAeroCard(accentColor = AeroBlue) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DroneTikarMascotAvatar(size = 50.dp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.droneChatTitle,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Mode: ${activeMode.title} ${activeMode.emoji}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                    IconButton(
                        onClick = { showModePanel = !showModePanel },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("toggle_drone_mode_panel")
                    ) {
                        Icon(
                            imageVector = if (showModePanel) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                            contentDescription = if (showModePanel) "Tutup panel mode" else "Pilih mode Drone Tikar",
                            tint = MaterialTheme.colorScheme.tertiary
                        )
                    }
                    IconButton(
                        onClick = { showClearDialog = true },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("clear_drone_chat_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DeleteSweep,
                            contentDescription = "Hapus riwayat chat",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }

                val activePrivacyLabels = buildList {
                    if (uiState.dronePrivacyMaskIdentity) add("Samarkan ID")
                    if (uiState.dronePrivacyIncognitoChat) add("Chat Rahasia")
                    if (uiState.dronePrivacySafeFormation) add("Formasi Aman 4x")
                    if (uiState.dronePrivacyExcludeCloud) add("Pisah Cloud")
                }
                if (activePrivacyLabels.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Surface(
                        color = AeroBlue.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("drone_chat_privacy_status_banner")
                    ) {
                        Text(
                            text = "🛡️ Privasi Drone Tikar (${activePrivacyLabels.size}/4): ${activePrivacyLabels.joinToString(" • ")}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = AeroBlue,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }

                AnimatedVisibility(visible = showModePanel) {
                    Column(modifier = Modifier.padding(top = 10.dp)) {
                        DroneTikarRadarVisual(modeIndex = uiState.selectedDroneModeIndex)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = activeMode.funMessage,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ShakillaData.droneModes.forEach { mode ->
                                val selected = uiState.selectedDroneModeIndex == mode.id
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(if (selected) CloverGreen else AeroAqua)
                                        .border(
                                            1.dp,
                                            if (selected) Color.White else AeroSky,
                                            RoundedCornerShape(14.dp)
                                        )
                                        .clickable { onSelectDroneMode(mode.id) }
                                        .minimumInteractiveComponentSize()
                                        .padding(horizontal = 12.dp, vertical = 8.dp)
                                        .testTag("drone_mode_${mode.id}"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${mode.emoji} ${mode.title}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (selected) Color.White else AeroBlue
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Error banner if AI or Firestore reports an error
            AnimatedVisibility(visible = uiState.droneChatError != null) {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = uiState.droneChatError.orEmpty(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = onDismissError) {
                            Text("Tutup")
                        }
                    }
                }
            }

            // Messages list
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {
                when (val chatState = uiState.droneChatsState) {
                    is CloudDataState.Loading -> {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    }
                    is CloudDataState.Error -> {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            GlossyAeroCard {
                                Text(
                                    text = chatState.message,
                                    color = MaterialTheme.colorScheme.error,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                    is CloudDataState.Success -> {
                        if (chatState.data.isEmpty() && !uiState.isDroneTyping) {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(vertical = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                item {
                                    GlossyAeroCard(accentColor = CloverGreen) {
                                        Text(
                                            text = "TIT TIT TIT! Halo ${uiState.profile.bioNickname.ifBlank { uiState.userDisplayName }}! 🚁💚💗",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = if (uiState.isSignedIn) {
                                                "Aku Drone Tikar AI ranking #1! Semua obrolan kita otomatis tersimpan di Cloud biar bisa dilanjut di HP lain. Mau ngobrol apa hari ini? 👇✨"
                                            } else {
                                                "Aku Drone Tikar AI ranking #1! Bisa langsung ngobrol tanpa login dan riwayat tersimpan di HP ini. Mau ngobrol apa hari ini? 👇✨"
                                            },
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        } else {
                            LazyColumn(
                                state = listState,
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(vertical = 6.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(chatState.data, key = { it.id.ifBlank { "${it.sender}_${it.text.hashCode()}" } }) { msg ->
                                    DroneChatBubble(message = msg)
                                }
                                if (uiState.isDroneTyping) {
                                    item(key = "streaming_drone_bubble") {
                                        val streamingText = uiState.droneStreamingReply.orEmpty()
                                        DroneChatBubble(
                                            message = DroneChatMessage(
                                                sender = "drone",
                                                text = if (streamingText.isBlank()) "Drone Tikar lagi mikir & ngebut... 🚁✨" else streamingText,
                                                droneMode = activeMode.title
                                            ),
                                            isStreaming = true
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Quick prompts
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(bottom = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                quickPrompts.forEach { prompt ->
                    AssistChip(
                        onClick = { if (!uiState.isDroneTyping) onSendMessage(prompt) },
                        label = {
                            Text(
                                text = prompt,
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    )
                }
            }

            // Chat Input Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 4.dp),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = messageInput,
                    onValueChange = { messageInput = it.take(1000) },
                    placeholder = { Text(strings.droneChatInputHint) },
                    maxLines = 4,
                    shape = RoundedCornerShape(22.dp),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(
                        onSend = {
                            if (messageInput.isNotBlank() && !uiState.isDroneTyping) {
                                val textToSend = messageInput
                                messageInput = ""
                                onSendMessage(textToSend)
                            }
                        }
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.90f),
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = AeroSky
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("drone_chat_input")
                )

                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                if (messageInput.isNotBlank() && !uiState.isDroneTyping) {
                                    listOf(JuminoPinkBright, CloverGreen)
                                } else {
                                    listOf(Color.Gray.copy(alpha = 0.4f), Color.Gray.copy(alpha = 0.5f))
                                }
                            )
                        )
                        .clickable(enabled = messageInput.isNotBlank() && !uiState.isDroneTyping) {
                            val textToSend = messageInput
                            messageInput = ""
                            onSendMessage(textToSend)
                        }
                        .testTag("drone_chat_send_button"),
                    contentAlignment = Alignment.Center
                ) {
                    if (uiState.isDroneTyping) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Kirim pesan ke Drone Tikar",
                            tint = Color.White
                        )
                    }
                }
            }
        }
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text("Hapus Riwayat Chat? 🧹") },
            text = {
                Text(
                    if (uiState.isSignedIn) {
                        "Semua obrolan dengan Drone Tikar di akun ini akan dihapus dari Cloud."
                    } else {
                        "Semua obrolan dengan Drone Tikar di HP ini akan dihapus."
                    }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showClearDialog = false
                        onClearChat()
                    }
                ) {
                    Text("Hapus")
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
private fun DroneChatBubble(
    message: DroneChatMessage,
    isStreaming: Boolean = false
) {
    val isUser = message.sender == "user"
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Bottom
    ) {
        if (!isUser) {
            DroneTikarMascotAvatar(size = 34.dp)
            Spacer(modifier = Modifier.width(6.dp))
        }

        Surface(
            shape = RoundedCornerShape(
                topStart = 20.dp,
                topEnd = 20.dp,
                bottomStart = if (isUser) 20.dp else 6.dp,
                bottomEnd = if (isUser) 6.dp else 20.dp
            ),
            color = if (isUser) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
            tonalElevation = 2.dp,
            modifier = Modifier.widthIn(max = 310.dp)
        ) {
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                if (!isUser) {
                    Text(
                        text = if (isStreaming) "Drone Tikar (Mengetik...)" else "Drone Tikar 🚁",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                }
                Text(
                    text = message.text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isUser) Color.White else MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}
