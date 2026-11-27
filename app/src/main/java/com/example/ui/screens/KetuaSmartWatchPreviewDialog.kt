package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Contactless
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material.icons.filled.Watch
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.ShakillaData
import com.example.data.TokoColorOption
import com.example.data.TokoColorOptions
import com.example.data.TokoItem
import com.example.ui.AppTab
import com.example.ui.CloudDataState
import com.example.ui.ShakillaUiState
import com.example.ui.components.KetuaCrownAvatar
import com.example.ui.theme.AeroAqua
import com.example.ui.theme.AeroBlue
import com.example.ui.theme.AeroDeep
import com.example.ui.theme.AeroSky
import com.example.ui.theme.CloverDeep
import com.example.ui.theme.CloverGreen
import com.example.ui.theme.CloverMint
import com.example.ui.theme.CloverSoft
import com.example.ui.theme.JuminoPink
import com.example.ui.theme.JuminoPinkBright
import com.example.ui.theme.JuminoPinkDeep
import com.example.ui.theme.JuminoPinkSoft
import com.example.ui.theme.SyamsGold
import com.example.ui.theme.SyamsSun
import com.example.wallpaper.PhoneWallpaperVariant
import com.example.wallpaper.ShakillaWallpaperHelper
import com.example.wallpaper.WallpaperTarget
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private enum class SmartWatchPreviewMenu(val label: String, val emoji: String) {
    WATCHFACE("Watchface", "⌚"),
    TEMAN("Teman Shakilla", "👫"),
    PROFIL("Profil Shakilla", "👑"),
    KAMERA_GALERI("Kamera & Galeri", "📸"),
    GAMES("Games", "🎮"),
    WALLPAPER("Wallpapernya", "📱")
}

private enum class WatchWallpaperChoice(val label: String) {
    SMARTWATCH_SULTAN_ART("Watchface Sultan Smiski 🍀"),
    HP_SHAKILLA_NADHIRA("1. Shakilla & Nadhira 👑"),
    HP_TEMAN_SHAKILLA("2. Teman Shakilla 👫"),
    HP_FRUTIGER_JUMI("3. Frutiger Jumi 🍀"),
    HP_NAMA_MOBILKU("4. Nama Mobilku 🚗")
}

@Composable
fun KetuaSmartWatchPreviewDialog(
    item: TokoItem,
    selectedColor: TokoColorOption,
    uiState: ShakillaUiState,
    customPhotoBitmap: ImageBitmap?,
    onSelectStrap: (TokoColorOption) -> Unit,
    onAddToCart: () -> Unit,
    onOpenSmaWatCard: () -> Unit,
    onSaveProfilePhotoFromGallery: (Uri) -> Unit,
    onSaveProfilePhotoFromCamera: (Bitmap) -> Unit,
    onNavigateToTab: (AppTab) -> Unit,
    onShowBanner: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var activeMenu by rememberSaveable { mutableStateOf(SmartWatchPreviewMenu.WATCHFACE) }
    var temanSearchQuery by rememberSaveable { mutableStateOf("") }

    // Camera & Gallery local watch state
    var watchCapturedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var watchPickedUri by remember { mutableStateOf<Uri?>(null) }
    var watchGalleryPreview by remember { mutableStateOf<ImageBitmap?>(null) }
    var watchPhotoSourceLabel by remember { mutableStateOf<String?>(null) }
    var cameraFeedback by remember { mutableStateOf<String?>(null) }

    // Mini watch tap game state
    var miniWatchTapScore by rememberSaveable { mutableIntStateOf(0) }

    // Wallpaper preview state
    var selectedWallpaperChoice by rememberSaveable {
        mutableStateOf(WatchWallpaperChoice.SMARTWATCH_SULTAN_ART)
    }
    var selectedWallpaperTarget by rememberSaveable { mutableStateOf(WallpaperTarget.BOTH) }
    var generatedWallpaperBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var isApplyingWallpaper by remember { mutableStateOf(false) }
    var wallpaperResultMessage by remember { mutableStateOf<String?>(null) }

    val activeStrapColor = Color(selectedColor.colorHex)

    // Decode picked gallery Uri for immediate preview inside Smartwatch frame
    LaunchedEffect(watchPickedUri) {
        val uri = watchPickedUri ?: return@LaunchedEffect
        watchGalleryPreview = withContext(Dispatchers.IO) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream)?.asImageBitmap()
                }
            }.getOrNull()
        }
    }

    // Generate HP / Watch wallpaper bitmap whenever Wallpaper tab or variant changes
    LaunchedEffect(selectedWallpaperChoice, uiState.profile, activeMenu) {
        if (activeMenu == SmartWatchPreviewMenu.WALLPAPER) {
            generatedWallpaperBitmap = null
            generatedWallpaperBitmap = when (selectedWallpaperChoice) {
                WatchWallpaperChoice.SMARTWATCH_SULTAN_ART ->
                    ShakillaWallpaperHelper.generateSmartWatchArtWallpaperBitmap(context)
                WatchWallpaperChoice.HP_SHAKILLA_NADHIRA ->
                    ShakillaWallpaperHelper.generateWallpaperBitmap(
                        uiState.profile,
                        PhoneWallpaperVariant.SHAKILLA_NADHIRA_SURAT
                    )
                WatchWallpaperChoice.HP_TEMAN_SHAKILLA ->
                    ShakillaWallpaperHelper.generateWallpaperBitmap(
                        uiState.profile,
                        PhoneWallpaperVariant.TEMAN_SHAKILLA
                    )
                WatchWallpaperChoice.HP_FRUTIGER_JUMI ->
                    ShakillaWallpaperHelper.generateWallpaperBitmap(
                        uiState.profile,
                        PhoneWallpaperVariant.FRUTIGER_JUMI_SEMANGGI
                    )
                WatchWallpaperChoice.HP_NAMA_MOBILKU ->
                    ShakillaWallpaperHelper.generateWallpaperBitmap(
                        uiState.profile,
                        PhoneWallpaperVariant.NAMA_MOBILKU
                    )
            }
        }
    }

    val galleryPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            watchCapturedBitmap = null
            watchPickedUri = uri
            watchPhotoSourceLabel = "Galeri"
            cameraFeedback = "Foto dari Galeri tampil di layar KetuaSmartWatch! 🖼️⌚"
        }
    }

    val cameraPreviewLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            watchPickedUri = null
            watchGalleryPreview = null
            watchCapturedBitmap = bitmap
            watchPhotoSourceLabel = "Kamera"
            cameraFeedback = "Jepretan Kamera tampil di layar KetuaSmartWatch! 📷✨"
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            cameraFeedback = null
            cameraPreviewLauncher.launch(null)
        } else {
            cameraFeedback = "Izin kamera ditolak — kamu tetap bisa pilih foto dari Galeri! 🖼️"
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(
                    text = "⌚ KetuaSmartWatch Sultan Preview",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "${item.priceLabel} • Strap: ${selectedColor.emoji} ${selectedColor.label}",
                    style = MaterialTheme.typography.labelMedium,
                    color = CloverDeep,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Live Smartwatch Hardware Frame with user artwork or active photo/wallpaper
                SmartWatchLiveFrame(
                    strapColor = activeStrapColor,
                    strapLabel = "${selectedColor.emoji} ${selectedColor.label}",
                    activeMenu = activeMenu,
                    watchPhotoBitmap = watchCapturedBitmap?.asImageBitmap() ?: watchGalleryPreview,
                    generatedWallpaperPreview = if (activeMenu == SmartWatchPreviewMenu.WALLPAPER &&
                        selectedWallpaperChoice != WatchWallpaperChoice.SMARTWATCH_SULTAN_ART
                    ) {
                        generatedWallpaperBitmap?.asImageBitmap()
                    } else null,
                    onOpenSmaWatCard = onOpenSmaWatCard
                )

                // Quick Strap Switcher (Pink Coral & Green Smiski)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TokoColorOptions.smartWatchStraps.forEach { strap ->
                        val isSelected = strap.id == selectedColor.id
                        val chipColor = Color(strap.colorHex)
                        FilterChip(
                            selected = isSelected,
                            onClick = { onSelectStrap(strap) },
                            leadingIcon = {
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .clip(CircleShape)
                                        .background(chipColor)
                                )
                            },
                            label = {
                                Text(
                                    text = strap.label,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = chipColor.copy(alpha = 0.24f)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 44.dp)
                                .testTag("watch_preview_strap_${strap.id}")
                        )
                    }
                }

                // 6-Menu Smartwatch Feature Switcher
                Text(
                    text = "📱 Menu Di Dalam KetuaSmartWatch:",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = AeroDeep
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SmartWatchPreviewMenu.entries.forEach { menu ->
                        val selected = activeMenu == menu
                        FilterChip(
                            selected = selected,
                            onClick = { activeMenu = menu },
                            label = {
                                Text(
                                    text = "${menu.emoji} ${menu.label}",
                                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = activeStrapColor.copy(alpha = 0.22f)
                            ),
                            modifier = Modifier
                                .heightIn(min = 44.dp)
                                .testTag("watch_menu_${menu.name.lowercase()}")
                        )
                    }
                }

                // Active Smartwatch Section Content
                when (activeMenu) {
                    SmartWatchPreviewMenu.WATCHFACE -> {
                        WatchfaceMenuSection(
                            selectedColor = selectedColor,
                            onOpenSmaWatCard = onOpenSmaWatCard,
                            onJumpToMenu = { activeMenu = it }
                        )
                    }

                    SmartWatchPreviewMenu.TEMAN -> {
                        WatchTemanShakillaSection(
                            uiState = uiState,
                            searchQuery = temanSearchQuery,
                            onSearchQueryChange = { temanSearchQuery = it },
                            onOpenFullTemanTab = {
                                onDismiss()
                                onNavigateToTab(AppTab.TEMAN)
                            }
                        )
                    }

                    SmartWatchPreviewMenu.PROFIL -> {
                        WatchProfilShakillaSection(
                            uiState = uiState,
                            customPhotoBitmap = customPhotoBitmap,
                            onOpenFullProfilTab = {
                                onDismiss()
                                onNavigateToTab(AppTab.BIODATA)
                            }
                        )
                    }

                    SmartWatchPreviewMenu.KAMERA_GALERI -> {
                        WatchKameraGaleriSection(
                            hasCapturedOrPicked = watchCapturedBitmap != null || watchGalleryPreview != null,
                            sourceLabel = watchPhotoSourceLabel,
                            feedbackMessage = cameraFeedback,
                            onTakeCameraPhoto = {
                                val granted = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.CAMERA
                                ) == PackageManager.PERMISSION_GRANTED
                                if (granted) {
                                    cameraPreviewLauncher.launch(null)
                                } else {
                                    cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                                }
                            },
                            onPickFromGallery = {
                                galleryPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            onSaveAsProfilePhoto = {
                                val camBmp = watchCapturedBitmap
                                val galUri = watchPickedUri
                                when {
                                    camBmp != null -> {
                                        onSaveProfilePhotoFromCamera(camBmp)
                                        cameraFeedback = "✅ Foto Kamera dipasang jadi Foto Profil Shakilla!"
                                    }
                                    galUri != null -> {
                                        onSaveProfilePhotoFromGallery(galUri)
                                        cameraFeedback = "✅ Foto Galeri dipasang jadi Foto Profil Shakilla!"
                                    }
                                }
                            }
                        )
                    }

                    SmartWatchPreviewMenu.GAMES -> {
                        WatchGamesSection(
                            uiState = uiState,
                            miniWatchTapScore = miniWatchTapScore,
                            onTapMiniWatchGame = { miniWatchTapScore += 1 },
                            onResetMiniWatchGame = { miniWatchTapScore = 0 },
                            onOpenFullGamesTab = {
                                onDismiss()
                                onNavigateToTab(AppTab.GAMES)
                            }
                        )
                    }

                    SmartWatchPreviewMenu.WALLPAPER -> {
                        WatchWallpaperSection(
                            selectedChoice = selectedWallpaperChoice,
                            selectedTarget = selectedWallpaperTarget,
                            previewBitmap = generatedWallpaperBitmap,
                            isApplying = isApplyingWallpaper,
                            resultMessage = wallpaperResultMessage,
                            onSelectChoice = { selectedWallpaperChoice = it },
                            onSelectTarget = { selectedWallpaperTarget = it },
                            onApplyWallpaper = {
                                val bmp = generatedWallpaperBitmap ?: return@WatchWallpaperSection
                                if (!isApplyingWallpaper) {
                                    isApplyingWallpaper = true
                                    scope.launch {
                                        val res = ShakillaWallpaperHelper.applyDeviceWallpaper(
                                            context = context,
                                            bitmap = bmp,
                                            target = selectedWallpaperTarget
                                        )
                                        isApplyingWallpaper = false
                                        val msg = res.getOrElse { err ->
                                            "Gagal pasang wallpaper: ${err.localizedMessage ?: "izin ditolak"}"
                                        }
                                        wallpaperResultMessage = msg
                                        onShowBanner(msg)
                                    }
                                }
                            }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = {
                        onAddToCart()
                        onShowBanner("KetuaSmartWatch (${selectedColor.label}) masuk keranjang! 🛒")
                    },
                    modifier = Modifier.heightIn(min = 44.dp)
                ) {
                    Text("+ Keranjang")
                }
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = activeStrapColor),
                    modifier = Modifier.heightIn(min = 44.dp)
                ) {
                    Text("Tutup ✨", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    )
}

@Composable
private fun SmartWatchLiveFrame(
    strapColor: Color,
    strapLabel: String,
    activeMenu: SmartWatchPreviewMenu,
    watchPhotoBitmap: ImageBitmap?,
    generatedWallpaperPreview: ImageBitmap?,
    onOpenSmaWatCard: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top watch strap
        Box(
            modifier = Modifier
                .width(104.dp)
                .height(22.dp)
                .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
                .background(
                    Brush.verticalGradient(listOf(strapColor, strapColor.copy(alpha = 0.78f)))
                )
                .border(1.5.dp, Color.White, RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .width(34.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.7f))
            )
        }

        // Watch Aluminum + Glass Bezel
        Box(
            modifier = Modifier
                .size(182.dp)
                .clip(RoundedCornerShape(34.dp))
                .background(Color(0xFF0F172A))
                .border(4.dp, strapColor, RoundedCornerShape(34.dp))
                .padding(10.dp)
        ) {
            // Live watch display
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color.White)
            ) {
                when {
                    watchPhotoBitmap != null && activeMenu == SmartWatchPreviewMenu.KAMERA_GALERI -> {
                        Image(
                            bitmap = watchPhotoBitmap,
                            contentDescription = "Preview foto di KetuaSmartWatch",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    generatedWallpaperPreview != null && activeMenu == SmartWatchPreviewMenu.WALLPAPER -> {
                        Image(
                            bitmap = generatedWallpaperPreview,
                            contentDescription = "Preview wallpaper di KetuaSmartWatch",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    else -> {
                        Image(
                            painter = painterResource(id = R.drawable.ketua_smartwatch_art),
                            contentDescription = "Tampilan Watchface KetuaSmartWatch Smiski Sultan",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }

                // Top status strip inside watch screen
                Surface(
                    color = Color.Black.copy(alpha = 0.45f),
                    shape = RoundedCornerShape(bottomStart = 12.dp, bottomEnd = 12.dp),
                    modifier = Modifier.align(Alignment.TopCenter)
                ) {
                    Text(
                        text = "${activeMenu.emoji} ${activeMenu.label} • 100% ⚡",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }

                // Bottom KetuaSmaWatCard quick chip inside watch screen
                Surface(
                    color = strapColor.copy(alpha = 0.90f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 6.dp)
                        .clickable(onClick = onOpenSmaWatCard)
                ) {
                    Text(
                        text = "🪪 KetuaSmaWatCard • $strapLabel",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
        }

        // Bottom watch strap
        Box(
            modifier = Modifier
                .width(104.dp)
                .height(22.dp)
                .clip(RoundedCornerShape(bottomStart = 12.dp, bottomEnd = 12.dp))
                .background(
                    Brush.verticalGradient(listOf(strapColor.copy(alpha = 0.78f), strapColor))
                )
                .border(1.5.dp, Color.White, RoundedCornerShape(bottomStart = 12.dp, bottomEnd = 12.dp))
        )
    }
}

@Composable
private fun WatchfaceMenuSection(
    selectedColor: TokoColorOption,
    onOpenSmaWatCard: () -> Unit,
    onJumpToMenu: (SmartWatchPreviewMenu) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = JuminoPinkSoft,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "⌚ KetuaSmartWatch Edition: Smiski × Sultan 👑",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
                color = JuminoPinkDeep
            )
            Text(
                text = "• Watchface Kustom: Garis Pink & Hijau Juminocore, Jam Sultan + Smiski mengintip di angka 2 & Daun Semanggi 4! 🍀\n" +
                    "• Strap Aktif: ${selectedColor.emoji} ${selectedColor.label} (Pink Coral / Green Smiski)\n" +
                    "• Ada nama 29 Teman Shakilla, Profil Shakilla, Kamera & Galeri, Games, dan Wallpapernya langsung di jam!",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF1E293B)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onOpenSmaWatCard,
                    colors = ButtonDefaults.buttonColors(containerColor = AeroBlue),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 44.dp)
                ) {
                    Icon(Icons.Filled.Contactless, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("KetuaSmaWatCard", color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                OutlinedButton(
                    onClick = { onJumpToMenu(SmartWatchPreviewMenu.TEMAN) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 44.dp)
                ) {
                    Text("Lihat 29 Teman 👫", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@Composable
private fun WatchTemanShakillaSection(
    uiState: ShakillaUiState,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onOpenFullTemanTab: () -> Unit
) {
    val filteredClassmates = remember(searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) ShakillaData.classmates2A
        else ShakillaData.classmates2A.filter {
            it.name.contains(q, ignoreCase = true) ||
                it.biodataNote.contains(q, ignoreCase = true) ||
                it.number.toString() == q
        }
    }
    val extraFriends = remember(uiState.cloudFriendsState) {
        (uiState.cloudFriendsState as? CloudDataState.Success)?.data.orEmpty()
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = CloverSoft,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "✅ Ada! Nama-Nama Teman Shakilla di KetuaSmartWatch 👫",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = CloverDeep
                )
                Text(
                    text = "Squad Spesial: Memey (Admin 1) 💚 • Nadhira (Bestie) 💚 • Zhou 🐣 • Mas Buni 👋 • Muna 🍄 • Shofia 🩷👓 • Onty Neng 🍥 • Meta AI 🤍 • Smiski Muna ✨",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF065F46)
                )
            }
        }

        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            singleLine = true,
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            placeholder = { Text("Cari nama teman kelas 2A (misal Nadhira, Memey)...") },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("watch_teman_search_input")
        )

        if (extraFriends.isNotEmpty()) {
            Text(
                text = "🌟 Teman Tambahan (${extraFriends.size}):",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = JuminoPinkDeep
            )
            extraFriends.forEach { friend ->
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = JuminoPinkSoft,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "${friend.emoji} ${friend.name} (${friend.roleTag.ifBlank { "Teman" }}) — ${friend.note}",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(8.dp)
                    )
                }
            }
        }

        Text(
            text = "🏫 29 Teman Kelas 2A MI Nurul Islam (${filteredClassmates.size} tampil):",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.ExtraBold,
            color = AeroDeep
        )

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            filteredClassmates.forEach { mate ->
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = AeroAqua.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, Color.White),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${mate.number}. ${mate.emoji} ${mate.name}",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = AeroDeep,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = mate.biodataNote,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.End
                        )
                    }
                }
            }
        }

        Button(
            onClick = onOpenFullTemanTab,
            colors = ButtonDefaults.buttonColors(containerColor = CloverGreen),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
        ) {
            Icon(Icons.Filled.Group, contentDescription = null, tint = Color.White)
            Spacer(modifier = Modifier.width(6.dp))
            Text("Buka Tab Teman Lengkap ➡️", color = Color.White, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun WatchProfilShakillaSection(
    uiState: ShakillaUiState,
    customPhotoBitmap: ImageBitmap?,
    onOpenFullProfilTab: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = JuminoPinkSoft,
            border = BorderStroke(1.5.dp, JuminoPinkBright),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                KetuaCrownAvatar(
                    size = 56.dp,
                    preset = uiState.profileAvatarPreset,
                    customPhotoBitmap = customPhotoBitmap
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = uiState.profile.bioNickname,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = JuminoPinkDeep
                    )
                    Text(
                        text = uiState.profile.bioSchool,
                        style = MaterialTheme.typography.bodySmall,
                        color = CloverDeep
                    )
                    Text(
                        text = "Level ${uiState.levelNumber} • ${if (uiState.isVipMember) "👑 VIP Aktif" else "Sultan Mode"}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = AeroBlue
                    )
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(14.dp),
            color = AeroAqua.copy(alpha = 0.65f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "🪪 Ringkasan Profil Shakilla di Smartwatch:",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = AeroDeep
                )
                Text(
                    text = "• Suka: ${uiState.profile.bioHobbies}\n" +
                        "• Warna Fav: ${uiState.profile.bioFavoriteColors}\n" +
                        "• Gadget: ${uiState.profile.bioDevice} + KetuaSmartWatch\n" +
                        "• Makan/Minum: ${uiState.profile.bioFoodDrink}\n" +
                        "• Motto: ${uiState.profile.bioMotto}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF0F172A)
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = CloverSoft,
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Filled.MenuBook, contentDescription = null, tint = CloverGreen, modifier = Modifier.size(18.dp))
                    Text(
                        text = "Hafalan:\n${uiState.masteredSurahs.size}/25 Surah",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = CloverDeep
                    )
                }
            }
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = SyamsSun,
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Filled.DirectionsCar, contentDescription = null, tint = SyamsGold, modifier = Modifier.size(18.dp))
                    Text(
                        text = "Garasi:\n6 Mobil Sultan",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF92400E)
                    )
                }
            }
        }

        Button(
            onClick = onOpenFullProfilTab,
            colors = ButtonDefaults.buttonColors(containerColor = JuminoPink),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
        ) {
            Icon(Icons.Filled.Person, contentDescription = null, tint = Color.White)
            Spacer(modifier = Modifier.width(6.dp))
            Text("Buka Tab Biodata & Profil ➡️", color = Color.White, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun WatchKameraGaleriSection(
    hasCapturedOrPicked: Boolean,
    sourceLabel: String?,
    feedbackMessage: String?,
    onTakeCameraPhoto: () -> Unit,
    onPickFromGallery: () -> Unit,
    onSaveAsProfilePhoto: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = AeroAqua.copy(alpha = 0.65f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "📸 Kamera & Galeri KetuaSmartWatch",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = AeroDeep
                )
                Text(
                    text = "Ambil foto langsung lewat Kamera atau pilih dari Galeri HP buat dipreview di layar KetuaSmartWatch & dipasang ke Foto Profil Shakilla!",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF0F172A)
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onTakeCameraPhoto,
                colors = ButtonDefaults.buttonColors(containerColor = JuminoPink),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("watch_preview_camera_btn")
            ) {
                Icon(Icons.Filled.CameraAlt, contentDescription = "Kamera Smartwatch", tint = Color.White, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Kamera", color = Color.White, fontWeight = FontWeight.Bold)
            }
            Button(
                onClick = onPickFromGallery,
                colors = ButtonDefaults.buttonColors(containerColor = AeroBlue),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("watch_preview_gallery_btn")
            ) {
                Icon(Icons.Filled.PhotoLibrary, contentDescription = "Galeri Smartwatch", tint = Color.White, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Galeri", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }

        if (hasCapturedOrPicked) {
            Button(
                onClick = onSaveAsProfilePhoto,
                colors = ButtonDefaults.buttonColors(containerColor = CloverGreen),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
            ) {
                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = Color.White)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "👑 Simpan Foto (${sourceLabel ?: "Terpilih"}) ke Profil Shakilla",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        if (!feedbackMessage.isNullOrBlank()) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = CloverSoft,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = feedbackMessage,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = CloverDeep,
                    modifier = Modifier.padding(10.dp)
                )
            }
        }
    }
}

@Composable
private fun WatchGamesSection(
    uiState: ShakillaUiState,
    miniWatchTapScore: Int,
    onTapMiniWatchGame: () -> Unit,
    onResetMiniWatchGame: () -> Unit,
    onOpenFullGamesTab: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = SyamsSun,
            border = BorderStroke(1.dp, SyamsGold),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "🎮 Mini Game Di Smartwatch: Tap Smiski Sultan! ($miniWatchTapScore)",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF92400E)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onTapMiniWatchGame,
                        colors = ButtonDefaults.buttonColors(containerColor = JuminoPink),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 44.dp)
                    ) {
                        Text("⚡ Tap Sultan +1!", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = onResetMiniWatchGame,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.heightIn(min = 44.dp)
                    ) {
                        Text("Reset")
                    }
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(14.dp),
            color = AeroAqua.copy(alpha = 0.65f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "🏆 Rekor 3 Game Shakilla:",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = AeroDeep
                )
                Text(
                    text = "🎂 Kue Lapis Sultan: Skor Terbaik ${uiState.bestLayerCakeScore}\n" +
                        "🪜 Panjat Nadhira: Skor Terbaik ${uiState.bestClimbNadhiraScore}\n" +
                        "🔍 Petak Umpet AR: Skor Terbaik ${uiState.bestHideSeekScore}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF0F172A)
                )
            }
        }

        Button(
            onClick = onOpenFullGamesTab,
            colors = ButtonDefaults.buttonColors(containerColor = AeroBlue),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
        ) {
            Icon(Icons.Filled.SportsEsports, contentDescription = null, tint = Color.White)
            Spacer(modifier = Modifier.width(6.dp))
            Text("Mainkan Semua Games di Tab Games ➡️", color = Color.White, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun WatchWallpaperSection(
    selectedChoice: WatchWallpaperChoice,
    selectedTarget: WallpaperTarget,
    previewBitmap: Bitmap?,
    isApplying: Boolean,
    resultMessage: String?,
    onSelectChoice: (WatchWallpaperChoice) -> Unit,
    onSelectTarget: (WallpaperTarget) -> Unit,
    onApplyWallpaper: () -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "📱 Pilih Wallpaper Smartwatch & HP:",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.ExtraBold,
            color = AeroDeep,
            modifier = Modifier.fillMaxWidth()
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            WatchWallpaperChoice.entries.forEach { choice ->
                FilterChip(
                    selected = selectedChoice == choice,
                    onClick = { if (!isApplying) onSelectChoice(choice) },
                    label = { Text(choice.label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    modifier = Modifier.heightIn(min = 44.dp)
                )
            }
        }

        if (previewBitmap == null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.55f)
                    .aspectRatio(9f / 16f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            Image(
                bitmap = previewBitmap.asImageBitmap(),
                contentDescription = selectedChoice.label,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxWidth(0.55f)
                    .aspectRatio(9f / 16f)
                    .clip(RoundedCornerShape(16.dp))
                    .border(2.dp, JuminoPinkBright, RoundedCornerShape(16.dp))
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            WallpaperTarget.entries.forEach { target ->
                FilterChip(
                    selected = selectedTarget == target,
                    onClick = { onSelectTarget(target) },
                    label = { Text(target.label, maxLines = 1) },
                    modifier = Modifier.heightIn(min = 44.dp)
                )
            }
        }

        Button(
            onClick = onApplyWallpaper,
            enabled = previewBitmap != null && !isApplying,
            colors = ButtonDefaults.buttonColors(containerColor = CloverGreen),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("watch_apply_wallpaper_btn")
        ) {
            Icon(Icons.Filled.Wallpaper, contentDescription = null, tint = Color.White)
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = if (isApplying) "Memasang Wallpaper..." else "Pasang Jadi Wallpaper HP! 📱👑",
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        }

        if (!resultMessage.isNullOrBlank()) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = CloverSoft,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = resultMessage,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = CloverDeep,
                    modifier = Modifier.padding(10.dp)
                )
            }
        }
    }
}
