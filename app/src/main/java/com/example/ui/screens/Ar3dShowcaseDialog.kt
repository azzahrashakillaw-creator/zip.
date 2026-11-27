package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.ShakillaData
import com.example.data.TokoItem
import com.example.data.TokoVisualType
import com.example.ui.ShakillaUiState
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
import kotlinx.coroutines.delay

@Composable
fun Ar3dShowcaseDialog(
    initialItem: TokoItem,
    uiState: ShakillaUiState,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var selectedItem by remember(initialItem) { mutableStateOf(initialItem) }
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var useStudioBackdrop by remember { mutableStateOf(false) }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
        if (!granted) {
            useStudioBackdrop = true
        }
    }

    var rotationXDeg by remember { mutableFloatStateOf(-8f) }
    var rotationYDeg by remember { mutableFloatStateOf(16f) }
    var zoomScale by remember { mutableFloatStateOf(1.0f) }
    var autoSpin by remember { mutableStateOf(true) }

    LaunchedEffect(autoSpin) {
        while (autoSpin) {
            delay(16L)
            rotationYDeg = (rotationYDeg + 0.9f) % 360f
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        BackHandler(onBack = onDismiss)

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF07111C))
                .testTag("ar_3d_showcase_dialog")
        ) {
            // Background: Live CameraX feed or Frutiger Aero 3D Studio Backdrop
            if (hasCameraPermission && !useStudioBackdrop) {
                Ar3dCameraPreview(modifier = Modifier.fillMaxSize())
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.radialGradient(
                                listOf(Color(0xFF1D4ED8), Color(0xFF0F172A), Color(0xFF06101B))
                            )
                        )
                )
            }

            // AR Tracking Grid Floor Overlay
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val gridColor = AeroSky.copy(alpha = 0.24f)
                // Perspective AR floor grid at bottom half
                for (i in 0..6) {
                    val y = h * 0.56f + i * (h * 0.06f)
                    drawLine(gridColor, Offset(w * 0.08f, y), Offset(w * 0.92f, y), strokeWidth = 2f)
                }
                for (j in -3..3) {
                    val topX = w * 0.5f + j * (w * 0.08f)
                    val bottomX = w * 0.5f + j * (w * 0.17f)
                    drawLine(gridColor, Offset(topX, h * 0.56f), Offset(bottomX, h * 0.92f), strokeWidth = 2f)
                }
                // Center AR placement ring
                drawOval(
                    color = JuminoPinkBright.copy(alpha = 0.45f),
                    topLeft = Offset(w * 0.22f, h * 0.62f),
                    size = Size(w * 0.56f, h * 0.10f),
                    style = Stroke(width = 4f)
                )
            }

            // Interactive 3D Object Viewport (Drag to rotate 3D freely!)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 84.dp, bottom = 190.dp)
                    .pointerInput(Unit) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            autoSpin = false
                            rotationYDeg = (rotationYDeg + dragAmount.x * 0.45f) % 360f
                            rotationXDeg = (rotationXDeg - dragAmount.y * 0.35f).coerceIn(-48f, 48f)
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Ar3dObjectModel(
                    item = selectedItem,
                    uiState = uiState,
                    rotationXDeg = rotationXDeg,
                    rotationYDeg = rotationYDeg,
                    zoomScale = zoomScale
                )
            }

            // Top Bar: Back + Title + Camera Toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .padding(horizontal = 12.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    color = Color(0xBB0A1622),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("ar_3d_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Tutup AR 3D",
                                tint = Color.White
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "🧊 AR 3D: ${selectedItem.name}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Geser objek untuk putar 3D 360°! ✨",
                                style = MaterialTheme.typography.labelSmall,
                                color = AeroSky
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    color = Color(0xBB0A1622),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    IconButton(
                        onClick = {
                            if (!hasCameraPermission) {
                                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                            } else {
                                useStudioBackdrop = !useStudioBackdrop
                            }
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("ar_3d_toggle_camera_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CameraAlt,
                            contentDescription = "Ganti Kamera AR / Studio 3D",
                            tint = if (hasCameraPermission && !useStudioBackdrop) CloverMint else Color.White
                        )
                    }
                }
            }

            // Camera Permission Prompt Pill (if camera isn't enabled yet)
            if (!hasCameraPermission && !useStudioBackdrop) {
                Surface(
                    color = Color(0xDD0F172A),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 86.dp, start = 16.dp, end = 16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Aktifkan kamera untuk mode AR nyata!",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = { cameraPermissionLauncher.launch(Manifest.permission.CAMERA) },
                            colors = ButtonDefaults.buttonColors(containerColor = CloverGreen),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("ar_3d_request_camera_button")
                        ) {
                            Text("Kamera 📸", color = Color.White)
                        }
                    }
                }
            }

            // Bottom Control Dock: 3D Controls + Item Switcher
            Surface(
                color = Color(0xD90A1622),
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // 3D Control Buttons (Zoom -, Auto Spin, Reset, Zoom +)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = { zoomScale = (zoomScale - 0.15f).coerceAtLeast(0.7f) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("ar_3d_zoom_out_button")
                        ) {
                            Icon(Icons.Filled.ZoomOut, contentDescription = "Perkecil 3D", tint = Color.White)
                        }

                        Button(
                            onClick = { autoSpin = !autoSpin },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (autoSpin) JuminoPink else AeroBlue
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("ar_3d_spin_toggle_button")
                        ) {
                            Icon(Icons.Filled.Autorenew, contentDescription = "Putar Otomatis", tint = Color.White)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (autoSpin) "Putar 3D: ON" else "Putar 3D: OFF",
                                color = Color.White,
                                maxLines = 1
                            )
                        }

                        OutlinedButton(
                            onClick = {
                                rotationXDeg = -8f
                                rotationYDeg = 16f
                                zoomScale = 1.0f
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("ar_3d_reset_button")
                        ) {
                            Icon(Icons.Filled.CenterFocusStrong, contentDescription = "Reset Posisi 3D", tint = Color.White)
                        }

                        OutlinedButton(
                            onClick = { zoomScale = (zoomScale + 0.15f).coerceAtMost(1.55f) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("ar_3d_zoom_in_button")
                        ) {
                            Icon(Icons.Filled.ZoomIn, contentDescription = "Perbesar 3D", tint = Color.White)
                        }
                    }

                    // Horizontal AR 3D Item Picker (Wadah Mahkota, Poster 25 Surah Fix, Drone Tikar, dll)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ShakillaData.tokoItems.forEach { item ->
                            val isSelected = selectedItem.id == item.id
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedItem = item },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Filled.ViewInAr,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                label = {
                                    Text(
                                        text = "${item.emoji} ${shortArLabel(item)}",
                                        maxLines = 1
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = Color(0xFF1E293B),
                                    labelColor = Color.White,
                                    iconColor = AeroSky,
                                    selectedContainerColor = CloverGreen,
                                    selectedLabelColor = Color.White,
                                    selectedLeadingIconColor = Color.White
                                ),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("ar_3d_item_chip_${item.id}")
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun shortArLabel(item: TokoItem): String = when (item.visualType) {
    TokoVisualType.KETUA_SMARTWATCH -> "KetuaSmartWatch ⌚"
    TokoVisualType.MAKHOTA_SULTAN_CONTAINER -> "Makhota Sultan Container"
    TokoVisualType.TRANSPARENT_CROWN_CASE -> "Wadah Mahkota 8th"
    TokoVisualType.POSTER_25_SURAT -> "Poster 25 Surah Fix"
    TokoVisualType.TRANSPARENT_DRONE_CASE -> "Wadah Drone Tikar"
    TokoVisualType.DRONE_MINI -> "Drone Tikar"
    TokoVisualType.POSTER_PROFIL -> "Poster Profil Shakilla"
    TokoVisualType.POSTER_TEMAN -> "Poster 29 Teman 2A"
}

@Composable
private fun Ar3dObjectModel(
    item: TokoItem,
    uiState: ShakillaUiState,
    rotationXDeg: Float,
    rotationYDeg: Float,
    zoomScale: Float
) {
    val density = LocalDensity.current.density
    val infinite = rememberInfiniteTransition(label = "ar_float")
    val bobOffset by infinite.animateFloat(
        initialValue = -10f,
        targetValue = 10f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ar_3d_bob"
    )

    // Side thickness visual shift based on Y angle for 3D extrusion feel
    val normalizedYaw = ((rotationYDeg % 360f) + 360f) % 360f
    val showingBack = normalizedYaw in 90f..270f

    Box(
        modifier = Modifier
            .size(270.dp, 310.dp)
            .graphicsLayer {
                rotationX = rotationXDeg
                rotationY = rotationYDeg
                scaleX = zoomScale
                scaleY = zoomScale
                translationY = bobOffset
                cameraDistance = 14f * density
            }
            .testTag("ar_3d_object_stage"),
        contentAlignment = Alignment.Center
    ) {
        when (item.visualType) {
            TokoVisualType.KETUA_SMARTWATCH -> {
                val isGreenStrap = uiState.smartWatchStrapId == com.example.data.TokoColorOptions.GREEN_SMISKI.id
                val strapColor = Color(
                    if (isGreenStrap) com.example.data.TokoColorOptions.GREEN_SMISKI.colorHex
                    else com.example.data.TokoColorOptions.PINK_CORAL.colorHex
                )
                val strapLabel = if (isGreenStrap) "Strap Green Smiski 💚🧚‍♀️" else "Strap Pink Coral 🩷🌸"
                Ar3dTransparentCaseBox(
                    title = "KETUA SMARTWATCH + KetuaSmaWatCard ⌚🪪",
                    subtitle = if (showingBack) "Sensor NFC KetuaSmaWatCard Aktif ✨" else strapLabel,
                    centerEmoji = "⌚",
                    accentColor = strapColor
                )
            }
            TokoVisualType.MAKHOTA_SULTAN_CONTAINER -> {
                Ar3dTransparentCaseBox(
                    title = "MAKHOTA SULTAN CONTAINER 👑📦",
                    subtitle = if (showingBack) "Kunci Emas Sultan Anti-Debu 💎" else "Peti Sultan Emas & Kaca Aero ✨",
                    centerEmoji = "👑",
                    accentColor = SyamsGold
                )
            }
            TokoVisualType.TRANSPARENT_CROWN_CASE -> {
                Ar3dTransparentCaseBox(
                    title = "WADAH MAHKOTA ULTAH KE-8 🎂",
                    subtitle = if (showingBack) "Sisi Belakang Akrilik Bening 🫧" else "Mahkota Ketua Shakilla 👑✨",
                    centerEmoji = "👑",
                    accentColor = JuminoPinkBright
                )
            }
            TokoVisualType.TRANSPARENT_DRONE_CASE -> {
                Ar3dTransparentCaseBox(
                    title = "WADAH DRONE TIKAR 3D 🫧",
                    subtitle = if (showingBack) "Pelindung Kubah Aero Anti Badai ⚡" else "4 Tikar Terbang • Palung 11KM 🚁",
                    centerEmoji = "🚁",
                    accentColor = AeroSky
                )
            }
            TokoVisualType.DRONE_MINI -> {
                Ar3dDroneTikarModel(showingBack = showingBack)
            }
            TokoVisualType.POSTER_25_SURAT -> {
                Ar3dHologramPosterCard(
                    title = "📜 POSTER 25 SURAT FIX ⛰️",
                    borderColor = SyamsGold,
                    bgColors = listOf(SyamsSun, Color.White, CloverSoft),
                    lines = ShakillaData.surahList.chunked(2).take(9).map { pair ->
                        pair.joinToString("  •  ") { "${it.number}. ${it.name}" }
                    } + listOf("... + 23. Asy-Syams ☀️ • 24. Al-Fatihah • 25. Al-Balad ⛰️ FIX!")
                )
            }
            TokoVisualType.POSTER_PROFIL -> {
                Ar3dHologramPosterCard(
                    title = "🖼️ PROFIL KETUA SHAKILLA 👑",
                    borderColor = JuminoPinkBright,
                    bgColors = listOf(JuminoPinkSoft, Color.White, AeroAqua),
                    lines = listOf(
                        "👑 ${uiState.profile.bioNickname}",
                        "🏫 ${uiState.profile.bioSchool}",
                        "🧚‍♀️ ${uiState.profile.bioHobbies}",
                        "🎨 ${uiState.profile.bioFavoriteColors}",
                        "📱 ${uiState.profile.bioDevice}",
                        "🍣 ${uiState.profile.bioFoodDrink}"
                    )
                )
            }
            TokoVisualType.POSTER_TEMAN -> {
                Ar3dHologramPosterCard(
                    title = "👫 POSTER 29 TEMAN KELAS 2A ✨",
                    borderColor = CloverGreen,
                    bgColors = listOf(CloverSoft, Color.White, JuminoPinkSoft),
                    lines = ShakillaData.classmates2A.chunked(3).map { trio ->
                        trio.joinToString(" • ") { "${it.number}.${it.name}" }
                    }
                )
            }
        }
    }
}

@Composable
private fun Ar3dTransparentCaseBox(
    title: String,
    subtitle: String,
    centerEmoji: String,
    accentColor: Color
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(28.dp))
            .background(
                Brush.linearGradient(
                    listOf(
                        Color.White.copy(alpha = 0.34f),
                        accentColor.copy(alpha = 0.22f),
                        Color.White.copy(alpha = 0.45f)
                    )
                )
            )
            .border(3.dp, Color.White.copy(alpha = 0.9f), RoundedCornerShape(28.dp)),
        contentAlignment = Alignment.Center
    ) {
        // 3D wireframe acrylic cube perspective lines
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val inset = 28f
            drawRoundRect(
                color = Color.White.copy(alpha = 0.72f),
                topLeft = Offset(inset, inset),
                size = Size(w - inset * 2, h - inset * 2),
                cornerRadius = CornerRadius(24f, 24f),
                style = Stroke(width = 3f)
            )
            // Corner 3D depth struts
            val outer = listOf(
                Offset(0f, 0f) to Offset(inset, inset),
                Offset(w, 0f) to Offset(w - inset, inset),
                Offset(0f, h) to Offset(inset, h - inset),
                Offset(w, h) to Offset(w - inset, h - inset)
            )
            outer.forEach { (p1, p2) ->
                drawLine(Color.White.copy(alpha = 0.7f), p1, p2, strokeWidth = 3f)
            }
            // Glossy acrylic sheen
            drawLine(
                color = Color.White.copy(alpha = 0.55f),
                start = Offset(w * 0.14f, h * 0.16f),
                end = Offset(w * 0.36f, h * 0.84f),
                strokeWidth = 10f
            )
        }

        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                color = Color.White.copy(alpha = 0.88f),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = AeroDeep,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
            Text(text = centerEmoji, fontSize = 86.sp)
            Surface(
                color = accentColor.copy(alpha = 0.90f),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
private fun Ar3dDroneTikarModel(showingBack: Boolean) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(28.dp))
            .background(
                Brush.radialGradient(
                    listOf(AeroAqua.copy(alpha = 0.88f), CloverSoft.copy(alpha = 0.85f), Color.Transparent)
                )
            )
            .border(2.5.dp, Color.White, RoundedCornerShape(28.dp)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            // 4 Drone arms
            val center = Offset(w / 2f, h / 2f)
            val rotors = listOf(
                Offset(w * 0.22f, h * 0.28f),
                Offset(w * 0.78f, h * 0.28f),
                Offset(w * 0.22f, h * 0.72f),
                Offset(w * 0.78f, h * 0.72f)
            )
            rotors.forEach { pt ->
                drawLine(AeroDeep, center, pt, strokeWidth = 10f)
                drawCircle(AeroSky.copy(alpha = 0.45f), radius = 44f, center = pt)
                drawCircle(Color.White, radius = 44f, center = pt, style = Stroke(width = 4f))
            }
            // Central flying tikar mat
            val matPath = Path().apply {
                addRoundRect(
                    androidx.compose.ui.geometry.RoundRect(
                        left = w * 0.24f,
                        top = h * 0.36f,
                        right = w * 0.76f,
                        bottom = h * 0.64f,
                        cornerRadius = CornerRadius(26f, 26f)
                    )
                )
            }
            drawPath(
                path = matPath,
                brush = Brush.horizontalGradient(listOf(JuminoPinkBright, CloverMint, AeroSky))
            )
            drawPath(path = matPath, color = Color.White, style = Stroke(width = 5f))
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = "🚁", fontSize = 56.sp)
            Surface(
                color = Color.White.copy(alpha = 0.92f),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(
                    text = if (showingBack) "Thruster Putih Kosong ♾️" else "DRONE TIKAR 3D • Rp 10",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = AeroDeep,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun Ar3dHologramPosterCard(
    title: String,
    borderColor: Color,
    bgColors: List<Color>,
    lines: List<String>
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(24.dp))
            .background(Brush.linearGradient(bgColors))
            .border(4.dp, borderColor, RoundedCornerShape(24.dp))
            .padding(14.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(5.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                color = borderColor,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            lines.forEach { line ->
                Text(
                    text = line,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                    fontWeight = FontWeight.SemiBold,
                    color = AeroDeep,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun Ar3dCameraPreview(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val previewView = remember { PreviewView(context) }

    DisposableEffect(lifecycleOwner, previewView) {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
        val executor = ContextCompat.getMainExecutor(context)
        var boundProvider: ProcessCameraProvider? = null

        val listener = Runnable {
            try {
                val provider = cameraProviderFuture.get()
                boundProvider = provider
                val preview = Preview.Builder().build().also {
                    it.surfaceProvider = previewView.surfaceProvider
                }
                provider.unbindAll()
                provider.bindToLifecycle(
                    lifecycleOwner,
                    CameraSelector.DEFAULT_BACK_CAMERA,
                    preview
                )
            } catch (_: Exception) {
                // Gracefully keep 3D studio backdrop if no camera is available
            }
        }

        cameraProviderFuture.addListener(listener, executor)

        onDispose {
            try {
                boundProvider?.unbindAll()
            } catch (_: Exception) {
            }
        }
    }

    AndroidView(
        factory = { previewView },
        modifier = modifier
    )
}
