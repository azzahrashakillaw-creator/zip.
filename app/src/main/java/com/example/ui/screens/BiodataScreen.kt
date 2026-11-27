package com.example.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.BiodataCategory
import com.example.data.BiodataItem
import com.example.data.LocalAppStrings
import com.example.data.ShakillaData
import com.example.data.UserProfile
import com.example.ui.BiodataSubTab
import com.example.ui.ShakillaUiState
import com.example.ui.components.GlossyAeroCard
import com.example.ui.components.KetuaCrownAvatar
import com.example.ui.components.LevelRoadmapDialog
import com.example.ui.components.ShakillaLevelCard
import com.example.ui.components.TentangHpShakillaDanIniCard
import com.example.ui.theme.AeroBlue
import com.example.ui.theme.AeroSky
import com.example.ui.theme.CloverGreen
import com.example.ui.theme.JuminoPink
import com.example.ui.theme.JuminoPinkBright
import com.example.ui.theme.JuminoPinkSoft

@Composable
fun BiodataScreen(
    uiState: ShakillaUiState,
    onSelectSubTab: (BiodataSubTab) -> Unit,
    onCategorySelected: (BiodataCategory) -> Unit,
    onSearchChanged: (String) -> Unit,
    onLoveClick: () -> Unit,
    onUpdateBiodata: (
        nickname: String,
        school: String,
        hobbies: String,
        favoriteColors: String,
        device: String,
        foodDrink: String,
        motto: String
    ) -> Unit,
    onSelectBrioRgb: (Int) -> Unit,
    onToggleSurah: (Int) -> Unit,
    onOpenSettings: () -> Unit,
    onFeedShakilla: (String) -> Unit,
    onVipFastLevelUp: (Int) -> Unit,
    customPhotoBitmap: ImageBitmap?,
    onAvatarClick: () -> Unit,
    onShowBanner: (String) -> Unit
) {
    val strings = LocalAppStrings.current
    var showEditDialog by remember { mutableStateOf(false) }
    var showLevelRoadmap by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        // Sub-tab switcher so Biodata, Garasi 6 Mobil, and 25 Surat are all 1 tap away
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BiodataSubTab.entries.forEach { subTab ->
                val selected = uiState.biodataSubTab == subTab
                val subTabLabel = when (subTab) {
                    BiodataSubTab.PROFIL -> strings.biodataSubProfil
                    BiodataSubTab.GARASI -> strings.biodataSubGarasi
                    BiodataSubTab.HAFALAN -> strings.biodataSubHafalan
                }
                FilterChip(
                    selected = selected,
                    onClick = { onSelectSubTab(subTab) },
                    label = {
                        Text(
                            text = subTabLabel,
                            style = MaterialTheme.typography.labelLarge
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = Color.White,
                        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)
                    ),
                    modifier = Modifier.testTag("biodata_subtab_${subTab.name.lowercase()}")
                )
            }
        }

        when (uiState.biodataSubTab) {
            BiodataSubTab.PROFIL -> {
                BiodataMainContent(
                    uiState = uiState,
                    onCategorySelected = onCategorySelected,
                    onSearchChanged = onSearchChanged,
                    onLoveClick = onLoveClick,
                    onEditClick = { showEditDialog = true },
                    onOpenSettings = onOpenSettings,
                    onFeedShakilla = onFeedShakilla,
                    onOpenLevelRoadmap = { showLevelRoadmap = true },
                    onVipFastLevelUp = onVipFastLevelUp,
                    customPhotoBitmap = customPhotoBitmap,
                    onAvatarClick = onAvatarClick,
                    onShowBanner = onShowBanner
                )
            }
            BiodataSubTab.GARASI -> {
                GarasiAsalScreen(
                    uiState = uiState,
                    onSelectBrioRgb = onSelectBrioRgb
                )
            }
            BiodataSubTab.HAFALAN -> {
                HafalanScreen(
                    uiState = uiState,
                    onToggleSurah = onToggleSurah
                )
            }
        }
    }

    if (showEditDialog) {
        EditBiodataDialog(
            profile = uiState.profile,
            isSignedIn = uiState.isSignedIn,
            onDismiss = { showEditDialog = false },
            onSave = { nick, school, hobbies, colors, device, food, motto ->
                showEditDialog = false
                onUpdateBiodata(nick, school, hobbies, colors, device, food, motto)
            }
        )
    }

    if (showLevelRoadmap) {
        LevelRoadmapDialog(
            currentLevelNumber = uiState.levelNumber,
            isVipMember = uiState.isVipMember,
            onVipFastLevelUp = onVipFastLevelUp,
            onDismiss = { showLevelRoadmap = false }
        )
    }
}

@Composable
private fun BiodataMainContent(
    uiState: ShakillaUiState,
    onCategorySelected: (BiodataCategory) -> Unit,
    onSearchChanged: (String) -> Unit,
    onLoveClick: () -> Unit,
    onEditClick: () -> Unit,
    onOpenSettings: () -> Unit,
    onFeedShakilla: (String) -> Unit,
    onOpenLevelRoadmap: () -> Unit,
    onVipFastLevelUp: (Int) -> Unit,
    customPhotoBitmap: ImageBitmap?,
    onAvatarClick: () -> Unit,
    onShowBanner: (String) -> Unit
) {
    val strings = LocalAppStrings.current
    val filteredItems = remember(uiState.selectedBiodataCategory, uiState.biodataSearchQuery) {
        val query = uiState.biodataSearchQuery.trim()
        ShakillaData.biodataList.filter { item ->
            val catMatch = uiState.selectedBiodataCategory == BiodataCategory.SEMUA ||
                item.category == uiState.selectedBiodataCategory
            val queryMatch = query.isEmpty() ||
                item.title.contains(query, ignoreCase = true) ||
                item.content.contains(query, ignoreCase = true) ||
                (item.extraNote?.contains(query, ignoreCase = true) == true)
            catMatch && queryMatch
        }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                ShakillaLevelCard(
                    levelNumber = uiState.levelNumber,
                    isVipMember = uiState.isVipMember,
                    onVipFastLevelUp = onVipFastLevelUp,
                    onOpenSettingsForVip = onOpenSettings,
                    onOpenRoadmap = onOpenLevelRoadmap
                )
            }

            item {
                GlossyAeroCard(accentColor = JuminoPinkBright) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        KetuaCrownAvatar(
                            size = 70.dp,
                            preset = uiState.profileAvatarPreset,
                            customPhotoBitmap = customPhotoBitmap,
                            onClick = onAvatarClick,
                            modifier = Modifier.testTag("biodata_profile_avatar_button")
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = uiState.profile.bioNickname.ifBlank { uiState.userDisplayName },
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = uiState.profile.bioSchool.ifBlank { "Kelas 2A MI Nurul Islam" },
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Surface(
                                color = MaterialTheme.colorScheme.tertiaryContainer,
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(
                                    text = if (uiState.isSignedIn) {
                                        "${strings.biodataSyncCloud} • ${uiState.screenTheme.label}"
                                    } else {
                                        "${strings.biodataSyncLocal} • ${uiState.screenTheme.label}"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                        IconButton(
                            onClick = onEditClick,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("edit_biodata_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Edit,
                                contentDescription = "Edit Biodata Saya",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        IconButton(
                            onClick = onOpenSettings,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("quick_settings_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Settings,
                                contentDescription = "Buka Setelan Layar & Akun",
                                tint = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = if (uiState.isSignedIn) {
                                    "📋 BIODATA CLOUD SAYA (Bisa di-Edit ✨)"
                                } else {
                                    "📋 BIODATA SAYA (Bisa di-Edit ✨)"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Text(
                                text = "🎨 Suka: ${uiState.profile.bioHobbies}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Text(
                                text = "🌈 Warna Fav: ${uiState.profile.bioFavoriteColors}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Text(
                                text = "📱 Gadget: ${uiState.profile.bioDevice}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Text(
                                text = "🍣 Makan & Minum: ${uiState.profile.bioFoodDrink}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Text(
                                text = "💬 Motto: ${uiState.profile.bioMotto}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = ShakillaData.PROUD_TEXT,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = JuminoPinkSoft,
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable(onClick = onLoveClick)
                                .minimumInteractiveComponentSize()
                                .testTag("love_reaction_button")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Favorite,
                                    contentDescription = "Kasih Love buat Ketua",
                                    tint = JuminoPink,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "${uiState.loveCounter} 💕",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = JuminoPink
                                )
                            }
                        }
                    }
                }
            }

            item {
                GlossyAeroCard(accentColor = CloverGreen) {
                    Text(
                        text = strings.biodataHungryTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Feed The Sushi Or Apple! 🍣🍎👑 • ${uiState.shakillaFeedCount}x",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { onFeedShakilla("Sushi 🍣") },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("feed_shakilla_sushi_button")
                        ) {
                            Text(strings.biodataFeedSushi)
                        }
                        Button(
                            onClick = { onFeedShakilla("Apple 🍎") },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("feed_shakilla_apple_button")
                        ) {
                            Text(strings.biodataFeedApple)
                        }
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = uiState.biodataSearchQuery,
                    onValueChange = onSearchChanged,
                    placeholder = { Text(strings.biodataSearchHint) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = "Cari Biodata",
                            tint = MaterialTheme.colorScheme.tertiary
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(20.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = AeroSky
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("biodata_search_input")
                )
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BiodataCategory.entries.forEach { category ->
                        val selected = uiState.selectedBiodataCategory == category
                        FilterChip(
                            selected = selected,
                            onClick = { onCategorySelected(category) },
                            label = {
                                Text(
                                    text = category.label,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = Color.White,
                                containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.90f)
                            ),
                            modifier = Modifier.testTag("biodata_filter_${category.name.lowercase()}")
                        )
                    }
                }
            }

            if (filteredItems.isEmpty()) {
                item {
                    GlossyAeroCard {
                        Text(
                            text = "Yah kosong nih bestie! 🙈✨ Coba cari kata lain ya kayak 'Smiski' atau 'Brio' 💚💗",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                items(filteredItems, key = { it.number }) { item ->
                    BiodataCard(item = item)
                }
            }

            item {
                TentangHpShakillaDanIniCard(
                    uiState = uiState,
                    onCopyDeviceInfo = onShowBanner
                )
            }
        }
    }
}

@Composable
private fun BiodataCard(item: BiodataItem) {
    val accent = when (item.number % 3) {
        0 -> AeroBlue
        1 -> JuminoPink
        else -> CloverGreen
    }

    GlossyAeroCard(accentColor = accent) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(accent, AeroSky))),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "${item.number}",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${item.emojiPrefix} ${item.title}",
                    style = MaterialTheme.typography.titleMedium,
                    color = accent
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = item.content,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
        if (!item.extraNote.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            Surface(
                color = MaterialTheme.colorScheme.tertiaryContainer,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "💡 Info Kece: ${item.extraNote}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(10.dp)
                )
            }
        }
    }
}

@Composable
private fun EditBiodataDialog(
    profile: UserProfile,
    isSignedIn: Boolean,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String, String, String) -> Unit
) {
    var nickname by remember { mutableStateOf(profile.bioNickname) }
    var school by remember { mutableStateOf(profile.bioSchool) }
    var hobbies by remember { mutableStateOf(profile.bioHobbies) }
    var colors by remember { mutableStateOf(profile.bioFavoriteColors) }
    var device by remember { mutableStateOf(profile.bioDevice) }
    var foodDrink by remember { mutableStateOf(profile.bioFoodDrink) }
    var motto by remember { mutableStateOf(profile.bioMotto) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isSignedIn) "Edit Biodata Cloud 👑☁️" else "Edit Biodata Saya 👑✨") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = nickname,
                    onValueChange = { nickname = it.take(80) },
                    label = { Text("Panggilan / Nama") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = school,
                    onValueChange = { school = it.take(120) },
                    label = { Text("Sekolah & Kelas") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = hobbies,
                    onValueChange = { hobbies = it.take(240) },
                    label = { Text("Suka / Hobi / Koleksi") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = colors,
                    onValueChange = { colors = it.take(120) },
                    label = { Text("Warna Favorit") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = device,
                    onValueChange = { device = it.take(120) },
                    label = { Text("HP & Jam / Gadget") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = foodDrink,
                    onValueChange = { foodDrink = it.take(200) },
                    label = { Text("Makanan & Minuman Favorit") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = motto,
                    onValueChange = { motto = it.take(240) },
                    label = { Text("Status / Motto") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(nickname, school, hobbies, colors, device, foodDrink, motto) },
                modifier = Modifier.testTag("save_biodata_button")
            ) {
                Text(if (isSignedIn) "Simpan ke Cloud" else "Simpan Biodata")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}
