package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.unit.dp
import com.example.data.Classmate2A
import com.example.data.CloudFriend
import com.example.data.LocalAppStrings
import com.example.data.ShakillaData
import com.example.ui.ClassmateFilter
import com.example.ui.CloudDataState
import com.example.ui.ShakillaUiState
import com.example.ui.components.GlossyAeroCard
import com.example.ui.theme.AeroBlue
import com.example.ui.theme.AeroSky
import com.example.ui.theme.CloverGreen
import com.example.ui.theme.CloverSoft
import com.example.ui.theme.JuminoPink
import com.example.ui.theme.JuminoPinkSoft

@Composable
fun TemanScreen(
    uiState: ShakillaUiState,
    onAddFriend: (name: String, emoji: String, roleTag: String, note: String) -> Unit,
    onUpdateFriend: (friendId: String, name: String, emoji: String, roleTag: String, note: String) -> Unit,
    onDeleteFriend: (friendId: String) -> Unit,
    onRespondAniRequest: (accepted: Boolean) -> Unit,
    onClassmateSearchChanged: (String) -> Unit,
    onClassmateFilterSelected: (ClassmateFilter) -> Unit,
    onHatchZhouEgg: () -> Unit,
    onFeedNadhira: () -> Unit
) {
    val strings = LocalAppStrings.current
    var showAddDialog by remember { mutableStateOf(false) }
    var editingFriend by remember { mutableStateOf<CloudFriend?>(null) }
    var isAniRequestExpanded by remember { mutableStateOf(false) }

    val filteredClassmates = remember(uiState.classmateSearchQuery, uiState.classmateFilter) {
        val q = uiState.classmateSearchQuery.trim()
        ShakillaData.classmates2A.filter { mate ->
            val filterMatch = when (uiState.classmateFilter) {
                ClassmateFilter.SEMUA -> true
                ClassmateFilter.ADMIN -> mate.roleTag != null
                ClassmateFilter.CEWEK -> !mate.isBoy
                ClassmateFilter.COWOK -> mate.isBoy
            }
            val queryMatch = q.isEmpty() ||
                mate.name.contains(q, ignoreCase = true) ||
                mate.biodataNote.contains(q, ignoreCase = true) ||
                (mate.roleTag?.contains(q, ignoreCase = true) == true)
            filterMatch && queryMatch
        }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Permintaan berteman dari Ani (hilang total setelah tombol diklik)
            if (!uiState.aniRequestResolved) {
                item(key = "ani_friend_request") {
                    GlossyAeroCard(accentColor = JuminoPink) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { isAniRequestExpanded = !isAniRequestExpanded }
                                .padding(vertical = 4.dp)
                                .testTag("ani_friend_request_card"),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "🌸 Ani Ingin Berteman Boleh izin?",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            if (!isAniRequestExpanded) {
                                Text(
                                    text = "Ketuk tulisan di atas untuk pilih jawaban 👇",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        AnimatedVisibility(
                            visible = isAniRequestExpanded,
                            enter = fadeIn() + expandVertically(),
                            exit = fadeOut() + shrinkVertically()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 10.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { onRespondAniRequest(false) },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("ani_reject_button")
                                ) {
                                    Text(
                                        text = "Tidak, Terima kasih",
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                                Button(
                                    onClick = { onRespondAniRequest(true) },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = CloverGreen),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("ani_accept_button")
                                ) {
                                    Text(
                                        text = "Iya Boleh",
                                        color = Color.White,
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Cloud-synced Friends header
            item {
                GlossyAeroCard(accentColor = JuminoPink) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (uiState.isSignedIn) {
                                    strings.temanMyFriendsCloud
                                } else {
                                    strings.temanMyFriendsLocal
                                },
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = if (uiState.isSignedIn) {
                                    "Tambah teman baru di sini — otomatis ikut muncul kalau kamu login di HP lain!"
                                } else {
                                    "Tambah & catat teman barumu di sini — tersimpan aman di HP ini!"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = { showAddDialog = true },
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("add_friend_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PersonAdd,
                                contentDescription = strings.temanAddButton,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.temanAddButton)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    when (val state = uiState.cloudFriendsState) {
                        is CloudDataState.Loading -> {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.padding(vertical = 8.dp)
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                                Text("Memuat daftar teman dari Cloud...")
                            }
                        }
                        is CloudDataState.Error -> {
                            Surface(
                                color = MaterialTheme.colorScheme.errorContainer,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = state.message,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                        is CloudDataState.Success -> {
                            if (state.data.isEmpty()) {
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "Belum ada teman tambahan yang disimpan. Tekan 'Tambah' untuk mencatat bestie baru! 🌸✨",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    state.data.forEach { friend ->
                                        CloudFriendCard(
                                            friend = friend,
                                            onEdit = { editingFriend = friend },
                                            onDelete = { onDeleteFriend(friend.id) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Telur Teman Baru Zhou & Kasih Makan Nadhira
            item {
                GlossyAeroCard(accentColor = AeroBlue) {
                    Text(
                        text = strings.temanZhouNadhiraTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.tertiary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (uiState.zhouEggHatched) {
                            "🐣 Zhou sudah menetas jadi teman baru! • Nadhira sudah makan ${uiState.nadhiraFeedCount}x 💚"
                        } else {
                            "🥚 New Friend? Hatch The Egg Friends Its Zhou! • Nadhira makan ${uiState.nadhiraFeedCount}x 💚"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onHatchZhouEgg,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("hatch_zhou_egg_button")
                        ) {
                            Text(if (uiState.zhouEggHatched) "🐣 Zhou!" else "🥚 Tetaskan Zhou")
                        }
                        Button(
                            onClick = onFeedNadhira,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("feed_nadhira_button")
                        ) {
                            Text(strings.temanFeedNadhiraBtn)
                        }
                    }
                }
            }

            // Tim Drone Tikar (4 orang)
            item {
                GlossyAeroCard(accentColor = CloverGreen) {
                    Text(
                        text = "🚁 Tim Drone Tikar (4 Orang) 💚🍄✨🤍",
                        style = MaterialTheme.typography.titleMedium,
                        color = CloverGreen
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    ShakillaData.droneCrew.forEach { member ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = member.emoji, style = MaterialTheme.typography.titleLarge)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = member.name,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = member.detail,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Teman Spesial Ketua
            item {
                GlossyAeroCard(accentColor = JuminoPink) {
                    Text(
                        text = "👋 Teman Spesial Ketua 🩺🍄🩷👓🍥",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    ShakillaData.specialFriends.forEach { friend ->
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = friend.emoji, style = MaterialTheme.typography.titleLarge)
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = friend.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = friend.detail,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 29 Teman Kelas 2A MI Nurul Islam
            item {
                GlossyAeroCard(accentColor = CloverGreen) {
                    Text(
                        text = strings.temanClassmatesTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Bu Maryam 👩‍🏫💚✨ & Bu Yuni 👩‍🏫💗📢🌸 — Memey (Admin 1) 👩‍💼 & Ketua Shakilla (Admin 2) 👑💚!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = uiState.classmateSearchQuery,
                        onValueChange = onClassmateSearchChanged,
                        placeholder = { Text(strings.temanSearchHint) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Filled.Search,
                                contentDescription = "Cari Teman Kelas 2A",
                                tint = MaterialTheme.colorScheme.secondary
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.secondary,
                            unfocusedBorderColor = AeroSky
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("classmate_search_input")
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ClassmateFilter.entries.forEach { filter ->
                            val selected = uiState.classmateFilter == filter
                            FilterChip(
                                selected = selected,
                                onClick = { onClassmateFilterSelected(filter) },
                                label = {
                                    Text(
                                        text = filter.label,
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.secondary,
                                    selectedLabelColor = Color.White
                                ),
                                modifier = Modifier.testTag("classmate_filter_${filter.name.lowercase()}")
                            )
                        }
                    }
                }
            }

            if (filteredClassmates.isEmpty()) {
                item {
                    GlossyAeroCard {
                        Text(
                            text = "Nggak ketemu namanya bestie! 🙈✨ Coba ketik nama lain ya! 🌸",
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            } else {
                items(filteredClassmates, key = { it.number }) { mate ->
                    ClassmateCard(mate = mate)
                }
            }
        }
    }

    if (showAddDialog) {
        FriendEditorDialog(
            title = "Tambah Teman Baru 🤝✨",
            initialName = "",
            initialEmoji = "🌸",
            initialRole = "",
            initialNote = "",
            onDismiss = { showAddDialog = false },
            onConfirm = { name, emoji, role, note ->
                showAddDialog = false
                onAddFriend(name, emoji, role, note)
            }
        )
    }

    editingFriend?.let { friend ->
        FriendEditorDialog(
            title = "Edit Info Teman ✏️",
            initialName = friend.name,
            initialEmoji = friend.emoji,
            initialRole = friend.roleTag,
            initialNote = friend.note,
            onDismiss = { editingFriend = null },
            onConfirm = { name, emoji, role, note ->
                editingFriend = null
                onUpdateFriend(friend.id, name, emoji, role, note)
            }
        )
    }
}

@Composable
private fun CloudFriendCard(
    friend: CloudFriend,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = friend.emoji.ifBlank { "🌸" }, style = MaterialTheme.typography.headlineSmall)
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = friend.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (friend.roleTag.isNotBlank()) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = friend.roleTag,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                if (friend.note.isNotBlank()) {
                    Text(
                        text = friend.note,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            IconButton(
                onClick = onEdit,
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Icon(
                    imageVector = Icons.Filled.Edit,
                    contentDescription = "Edit Teman",
                    tint = MaterialTheme.colorScheme.tertiary
                )
            }
            IconButton(
                onClick = onDelete,
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Icon(
                    imageVector = Icons.Filled.Delete,
                    contentDescription = "Hapus Teman",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
private fun ClassmateCard(mate: Classmate2A) {
    val accent = when {
        mate.number == 1 -> JuminoPink
        mate.number == 2 -> CloverGreen
        mate.isBoy -> AeroBlue
        else -> JuminoPink
    }
    GlossyAeroCard(accentColor = accent) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(accent),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "${mate.number}",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${mate.name} ${mate.emoji}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (mate.biodataNote.isNotBlank()) {
                    Text(
                        text = mate.biodataNote,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (mate.roleTag != null) {
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    color = if (mate.number == 1) JuminoPinkSoft else CloverSoft,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = mate.roleTag,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (mate.number == 1) JuminoPink else CloverGreen,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun FriendEditorDialog(
    title: String,
    initialName: String,
    initialEmoji: String,
    initialRole: String,
    initialNote: String,
    onDismiss: () -> Unit,
    onConfirm: (name: String, emoji: String, roleTag: String, note: String) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var emoji by remember { mutableStateOf(initialEmoji) }
    var roleTag by remember { mutableStateOf(initialRole) }
    var note by remember { mutableStateOf(initialNote) }
    val emojiPresets = listOf("🌸", "🍀", "💗", "👑", "🍄", "🧚‍♀️", "😎", "🚀")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(60) },
                    label = { Text("Nama Teman *") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("friend_name_input")
                )
                Text(
                    text = "Pilih Emoji:",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    emojiPresets.forEach { preset ->
                        FilterChip(
                            selected = emoji == preset,
                            onClick = { emoji = preset },
                            label = { Text(preset) }
                        )
                    }
                }
                OutlinedTextField(
                    value = roleTag,
                    onValueChange = { roleTag = it.take(60) },
                    label = { Text("Julukan / Peran (opsional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it.take(200) },
                    label = { Text("Catatan Seru (opsional)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(name, emoji, roleTag, note) },
                enabled = name.trim().isNotEmpty(),
                modifier = Modifier.testTag("save_friend_button")
            ) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}
