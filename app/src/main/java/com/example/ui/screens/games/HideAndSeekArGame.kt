package com.example.ui.screens.games

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.ui.components.GlossyAeroCard
import com.example.ui.theme.AeroBlue
import com.example.ui.theme.AeroSky
import com.example.ui.theme.CloverGreen
import com.example.ui.theme.JuminoPink
import com.example.ui.theme.JuminoPinkBright
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

private data class HiddenArFriend(
    val id: Int,
    val name: String,
    val emoji: String,
    val clue: String,
    val azimuthDeg: Float, // 0..360
    val pitchDeg: Float,   // -24..+24
    val found: Boolean = false
)

private val arFriendPool = listOf(
    Triple("Ketua Shakilla", "👑🍀", "Lagi ngumpet di balik semanggi 4!"),
    Triple("Memey Admin 1", "💚👩‍💼", "Lagi jagain markas Juminocore!"),
    Triple("Aina Jamur", "💗🍄", "Lagi nyari jamur rahasia!"),
    Triple("Nadhira Aman", "💚👂", "Pakai tutup kuping tapi siap ketemu!"),
    Triple("Drone Tikar", "🚁✨", "Melayang diam-diam di udara!")
)

private fun normalizeAngleDiff(targetDeg: Float, currentDeg: Float): Float {
    var diff = (targetDeg - currentDeg) % 360f
    if (diff > 180f) diff -= 360f
    if (diff < -180f) diff += 360f
    return diff
}

@Composable
fun HideAndSeekArGame(
    bestScore: Int,
    onScoreRecorded: (Int) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var useVirtualBackdrop by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
    }

    val targets = remember { mutableStateListOf<HiddenArFriend>() }
    var sensorAzimuth by remember { mutableFloatStateOf(0f) }
    var sensorPitch by remember { mutableFloatStateOf(0f) }
    var manualPanAzimuth by remember { mutableFloatStateOf(0f) }
    var manualPanPitch by remember { mutableFloatStateOf(0f) }
    var timeLeftSec by remember { mutableIntStateOf(60) }
    var score by remember { mutableIntStateOf(0) }
    var roundMessage by remember { mutableStateOf("Gerakkan HP atau geser layar untuk mencari teman AR! 🔍") }
    var isRoundOver by remember { mutableStateOf(false) }

    fun spawnRound() {
        targets.clear()
        arFriendPool.forEachIndexed { idx, (name, emoji, clue) ->
            val baseAngle = (idx * 72f + Random.nextFloat() * 44f) % 360f
            val pitch = Random.nextFloat() * 34f - 17f
            targets.add(
                HiddenArFriend(
                    id = idx,
                    name = name,
                    emoji = emoji,
                    clue = clue,
                    azimuthDeg = baseAngle,
                    pitchDeg = pitch
                )
            )
        }
        timeLeftSec = 60
        score = 0
        manualPanAzimuth = 0f
        manualPanPitch = 0f
        isRoundOver = false
        roundMessage = "Arahkan kamera ke titik di radar untuk menemukan 5 teman! 📸"
    }

    LaunchedEffect(Unit) {
        if (targets.isEmpty()) spawnRound()
    }

    // Real Android rotation sensor for live AR panning
    DisposableEffect(context) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val rotationSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_GAME_ROTATION_VECTOR)
            ?: sensorManager?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)

        val listener = object : SensorEventListener {
            private val rotationMatrix = FloatArray(9)
            private val orientation = FloatArray(3)
            override fun onSensorChanged(event: SensorEvent) {
                SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                SensorManager.getOrientation(rotationMatrix, orientation)
                val azDeg = Math.toDegrees(orientation[0].toDouble()).toFloat()
                val pitchDeg = Math.toDegrees(orientation[1].toDouble()).toFloat()
                sensorAzimuth = (azDeg + 360f) % 360f
                sensorPitch = pitchDeg.coerceIn(-35f, 35f)
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        if (sensorManager != null && rotationSensor != null) {
            sensorManager.registerListener(listener, rotationSensor, SensorManager.SENSOR_DELAY_GAME)
        }
        onDispose {
            sensorManager?.unregisterListener(listener)
        }
    }

    // Countdown timer
    LaunchedEffect(isRoundOver, hasCameraPermission, useVirtualBackdrop) {
        val playable = hasCameraPermission || useVirtualBackdrop
        while (!isRoundOver && playable && timeLeftSec > 0) {
            delay(1_000L)
            timeLeftSec -= 1
            if (timeLeftSec <= 0) {
                isRoundOver = true
                roundMessage = "Waktu habis! Kamu menemukan ${targets.count { it.found }}/${targets.size} teman!"
                onScoreRecorded(score)
            }
        }
    }

    val currentAzimuth = (sensorAzimuth + manualPanAzimuth + 360f) % 360f
    val currentPitch = (sensorPitch + manualPanPitch).coerceIn(-35f, 35f)
    val foundCount = targets.count { it.found }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            GlossyAeroCard(accentColor = AeroBlue) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("hide_seek_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali ke daftar games",
                            tint = MaterialTheme.colorScheme.tertiary
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Hide And Seek AR 📸🕵️‍♀️",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                        Text(
                            text = "Ketemu: $foundCount/${targets.size} • Waktu: ${timeLeftSec}d • Skor: $score • Rekor: ${max(bestScore, score)}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(
                        onClick = { spawnRound() },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("hide_seek_restart_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = "Mulai Ulang Hide And Seek AR",
                            tint = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
                Text(
                    text = roundMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (!hasCameraPermission && !useVirtualBackdrop) {
                GlossyAeroCard(accentColor = JuminoPink) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CameraAlt,
                            contentDescription = "Izin Kamera AR",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(44.dp)
                        )
                        Text(
                            text = "Aktifkan Kamera untuk Hide And Seek AR! 📸✨",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Kamera dipakai buat menampilkan teman yang ngumpet di dunia nyata sekitar kamu. Kamu juga bisa coba mode radar tanpa kamera!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(
                            onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("request_ar_camera_button")
                        ) {
                            Icon(Icons.Filled.CameraAlt, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Izinkan Kamera AR")
                        }
                        OutlinedButton(
                            onClick = { useVirtualBackdrop = true },
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("use_virtual_ar_button")
                        ) {
                            Icon(Icons.Filled.Explore, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Main Mode Radar Aero (Tanpa Kamera)")
                        }
                    }
                }
            } else {
                BoxWithConstraints(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(
                            Brush.radialGradient(
                                listOf(Color(0xFF1E3A5F), Color(0xFF0A1622))
                            )
                        )
                        .pointerInput(Unit) {
                            detectDragGestures { change, dragAmount ->
                                change.consume()
                                manualPanAzimuth = (manualPanAzimuth - dragAmount.x * 0.25f + 360f) % 360f
                                manualPanPitch = (manualPanPitch + dragAmount.y * 0.15f).coerceIn(-25f, 25f)
                            }
                        }
                        .testTag("hide_seek_ar_viewport")
                ) {
                    val density = LocalDensity.current
                    val boxWidthPx = with(density) { maxWidth.toPx() }
                    val boxHeightPx = with(density) { maxHeight.toPx() }

                    if (hasCameraPermission) {
                        ArCameraPreview(modifier = Modifier.fillMaxSize())
                    }

                    // AR Grid & Radar Overlay
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        // Subtle Frutiger Aero reticle
                        drawCircle(
                            color = Color.White.copy(alpha = 0.45f),
                            radius = 36f,
                            center = center,
                            style = Stroke(width = 3f)
                        )

                        // Top-right mini radar
                        val radarRadius = 74f
                        val radarCenter = Offset(size.width - radarRadius - 24f, radarRadius + 24f)
                        drawCircle(
                            color = Color(0xAA0A1622),
                            radius = radarRadius,
                            center = radarCenter
                        )
                        drawCircle(
                            color = AeroSky,
                            radius = radarRadius,
                            center = radarCenter,
                            style = Stroke(width = 3f)
                        )
                        targets.filter { !it.found }.forEach { friend ->
                            val relDeg = normalizeAngleDiff(friend.azimuthDeg, currentAzimuth)
                            val rad = Math.toRadians((relDeg - 90f).toDouble())
                            val dist = radarRadius * 0.68f
                            val dotOffset = Offset(
                                x = radarCenter.x + (cos(rad) * dist).toFloat(),
                                y = radarCenter.y + (sin(rad) * dist).toFloat()
                            )
                            drawCircle(color = JuminoPinkBright, radius = 8f, center = dotOffset)
                        }
                        // Center player dot
                        drawCircle(color = CloverGreen, radius = 6f, center = radarCenter)
                    }

                    // Render any unfound friends inside current camera field-of-view (+-38 deg horizontal)
                    targets.filter { !it.found }.forEach { friend ->
                        val azDiff = normalizeAngleDiff(friend.azimuthDeg, currentAzimuth)
                        val pitchDiff = friend.pitchDeg - currentPitch
                        if (kotlin.math.abs(azDiff) <= 38f && kotlin.math.abs(pitchDiff) <= 34f) {
                            val normX = 0.5f + (azDiff / 76f)
                            val normY = 0.5f + (pitchDiff / 68f)
                            val cardHalfW = with(density) { 64.dp.toPx() }
                            val cardHalfH = with(density) { 46.dp.toPx() }
                            val offsetX = (normX * boxWidthPx - cardHalfW).roundToInt()
                            val offsetY = (normY * boxHeightPx - cardHalfH).roundToInt()

                            Surface(
                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                                shape = RoundedCornerShape(18.dp),
                                tonalElevation = 6.dp,
                                modifier = Modifier
                                    .offset { IntOffset(offsetX, offsetY) }
                                    .border(2.dp, JuminoPinkBright, RoundedCornerShape(18.dp))
                                    .clip(RoundedCornerShape(18.dp))
                                    .clickable(enabled = !isRoundOver) {
                                        val idx = targets.indexOfFirst { it.id == friend.id }
                                        if (idx >= 0 && !targets[idx].found) {
                                            targets[idx] = targets[idx].copy(found = true)
                                            val pts = 100 + timeLeftSec * 2
                                            score += pts
                                            val remaining = targets.count { !it.found }
                                            if (remaining == 0) {
                                                isRoundOver = true
                                                roundMessage = "YEAY! Semua 5 teman ketemu! Skor: $score 🎉👑"
                                                onScoreRecorded(score)
                                            } else {
                                                roundMessage = "Ketemu ${friend.name}! (+$pts poin) Sisa $remaining teman! 🔍"
                                            }
                                        }
                                    }
                                    .testTag("ar_target_${friend.id}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(text = friend.emoji, style = MaterialTheme.typography.headlineSmall)
                                    Text(
                                        text = friend.name,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = "Tap Tangkap! 📸",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CloverGreen
                                    )
                                }
                            }
                        }
                    }

                    // Nearest direction hint pill at bottom of AR viewport
                    val nearest = targets.filter { !it.found }
                        .minByOrNull { kotlin.math.abs(normalizeAngleDiff(it.azimuthDeg, currentAzimuth)) }
                    androidx.compose.animation.AnimatedVisibility(
                        visible = nearest != null && !isRoundOver,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(12.dp)
                    ) {
                        nearest?.let { target ->
                            val diff = normalizeAngleDiff(target.azimuthDeg, currentAzimuth)
                            val hint = when {
                                kotlin.math.abs(diff) <= 22f -> "${target.emoji} ${target.name} ada di depanmu! Lihat kamera!"
                                diff > 0f -> "Geser ke Kanan ➡️ cari ${target.emoji} ${target.name}"
                                else -> "Geser ke Kiri ⬅️ cari ${target.emoji} ${target.name}"
                            }
                            Surface(
                                color = Color(0xCC0A1622),
                                shape = CircleShape
                            ) {
                                Text(
                                    text = hint,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }

                    if (isRoundOver) {
                        Surface(
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                            shape = RoundedCornerShape(22.dp),
                            tonalElevation = 6.dp,
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(20.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = if (foundCount == targets.size) "🏆 Semua Ketemu!" else "⏰ Ronde Selesai!",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "Teman Ditemukan: $foundCount/${targets.size} • Skor: $score",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                                Button(
                                    onClick = { spawnRound() },
                                    shape = RoundedCornerShape(16.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = CloverGreen),
                                    modifier = Modifier.testTag("hide_seek_play_again_button")
                                ) {
                                    Icon(Icons.Filled.Refresh, contentDescription = null)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Main Lagi!")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ArCameraPreview(modifier: Modifier = Modifier) {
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
                // Gracefully degrade to backdrop if device has no back camera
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
