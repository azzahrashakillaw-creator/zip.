package com.example.ui.screens.games

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.GlossyAeroCard
import com.example.ui.theme.AeroSky
import com.example.ui.theme.CloverGreen
import com.example.ui.theme.CloverMint
import com.example.ui.theme.JuminoPink
import com.example.ui.theme.JuminoPinkBright
import kotlin.math.max
import kotlin.random.Random

private enum class PlatformKind {
    CLOVER,
    PINK_SPRING,
    AERO_CLOUD
}

private data class ClimbPlatform(
    val xFrac: Float, // center 0.12..0.88
    val widthFrac: Float,
    val worldY: Float, // increases upward
    val kind: PlatformKind,
    val hasBonus: Boolean = false
)

@Composable
fun ClimbNadhiraGame(
    bestScore: Int,
    onScoreRecorded: (Int) -> Unit,
    onBack: () -> Unit
) {
    val platforms = remember { mutableStateListOf<ClimbPlatform>() }
    var playerX by remember { mutableFloatStateOf(0.5f) }
    var playerY by remember { mutableFloatStateOf(0.12f) } // world units (screen height ~ 1.0f)
    var velocityY by remember { mutableFloatStateOf(0.85f) }
    var cameraY by remember { mutableFloatStateOf(0f) }
    var maxWorldY by remember { mutableFloatStateOf(0f) }
    var bonusPoints by remember { mutableIntStateOf(0) }
    var isGameOver by remember { mutableStateOf(false) }
    var moveDirection by remember { mutableIntStateOf(0) } // -1 left, 0 idle, 1 right

    fun seedPlatforms() {
        platforms.clear()
        platforms.add(ClimbPlatform(xFrac = 0.5f, widthFrac = 0.34f, worldY = 0.06f, kind = PlatformKind.CLOVER))
        var y = 0.19f
        while (y < 3.0f) {
            val roll = Random.nextFloat()
            val kind = when {
                roll < 0.16f -> PlatformKind.PINK_SPRING
                roll < 0.34f -> PlatformKind.AERO_CLOUD
                else -> PlatformKind.CLOVER
            }
            platforms.add(
                ClimbPlatform(
                    xFrac = Random.nextFloat() * 0.72f + 0.14f,
                    widthFrac = 0.22f,
                    worldY = y,
                    kind = kind,
                    hasBonus = Random.nextFloat() < 0.22f
                )
            )
            y += Random.nextFloat() * 0.08f + 0.12f
        }
    }

    fun resetGame() {
        playerX = 0.5f
        playerY = 0.12f
        velocityY = 0.90f
        cameraY = 0f
        maxWorldY = 0f
        bonusPoints = 0
        moveDirection = 0
        isGameOver = false
        seedPlatforms()
    }

    LaunchedEffect(Unit) {
        if (platforms.isEmpty()) seedPlatforms()
    }

    val currentScore = (maxWorldY * 120).toInt() + bonusPoints

    LaunchedEffect(isGameOver) {
        if (isGameOver) return@LaunchedEffect
        var lastNanos = 0L
        while (!isGameOver) {
            withFrameNanos { now ->
                if (lastNanos == 0L) {
                    lastNanos = now
                    return@withFrameNanos
                }
                val dt = ((now - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.04f)
                lastNanos = now

                // Horizontal steering
                if (moveDirection != 0) {
                    playerX += moveDirection * 0.78f * dt
                }
                if (playerX < 0f) playerX += 1f
                if (playerX > 1f) playerX -= 1f

                // Gravity & vertical movement
                val prevY = playerY
                velocityY -= 1.65f * dt
                playerY += velocityY * dt

                if (playerY > maxWorldY) {
                    maxWorldY = playerY
                }
                if (playerY - cameraY > 0.56f) {
                    cameraY = playerY - 0.56f
                }

                // Collect bonuses and check landing when falling
                for (i in platforms.indices.reversed()) {
                    val p = platforms[i]
                    val nearX = kotlin.math.abs(playerX - p.xFrac) <= (p.widthFrac * 0.5f + 0.04f)
                    if (p.hasBonus && nearX && kotlin.math.abs(playerY - (p.worldY + 0.05f)) < 0.07f) {
                        platforms[i] = p.copy(hasBonus = false)
                        bonusPoints += 25
                    }
                    if (velocityY < 0f && nearX && prevY >= p.worldY && playerY <= p.worldY + 0.02f) {
                        playerY = p.worldY + 0.01f
                        velocityY = if (p.kind == PlatformKind.PINK_SPRING) 1.48f else 0.96f
                        if (p.kind == PlatformKind.AERO_CLOUD) {
                            platforms.removeAt(i)
                        }
                        break
                    }
                }

                // Spawn new platforms above camera
                val topExistingY = platforms.maxOfOrNull { it.worldY } ?: cameraY
                var spawnY = topExistingY + 0.13f
                while (spawnY < cameraY + 2.2f) {
                    val roll = Random.nextFloat()
                    val kind = when {
                        roll < 0.15f -> PlatformKind.PINK_SPRING
                        roll < 0.34f -> PlatformKind.AERO_CLOUD
                        else -> PlatformKind.CLOVER
                    }
                    platforms.add(
                        ClimbPlatform(
                            xFrac = Random.nextFloat() * 0.72f + 0.14f,
                            widthFrac = 0.22f,
                            worldY = spawnY,
                            kind = kind,
                            hasBonus = Random.nextFloat() < 0.22f
                        )
                    )
                    spawnY += Random.nextFloat() * 0.07f + 0.12f
                }

                // Prune old platforms below camera
                platforms.removeAll { it.worldY < cameraY - 0.3f }

                // Fall check
                if (playerY < cameraY - 0.10f) {
                    isGameOver = true
                    onScoreRecorded((maxWorldY * 120).toInt() + bonusPoints)
                }
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            GlossyAeroCard(accentColor = CloverGreen) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("climb_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali ke daftar games",
                            tint = MaterialTheme.colorScheme.secondary
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Climb with Nadhira 💚👂✨",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Text(
                            text = "Skor: $currentScore • Tinggi: ${(maxWorldY * 10).toInt()}m • Rekor: ${max(bestScore, currentScore)}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(
                        onClick = { resetGame() },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("climb_restart_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = "Ulangi Climb with Nadhira",
                            tint = MaterialTheme.colorScheme.tertiary
                        )
                    }
                }
                Text(
                    text = "Geser kiri/kanan di layar atau pakai tombol panah buat bantu Nadhira lompat tinggi! 🍀🌸",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color(0xFF8BE2FF),
                                Color(0xFFD8F6FF),
                                Color(0xFFE9FFF2)
                            )
                        )
                    )
                    .pointerInput(Unit) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            if (!isGameOver && size.width > 0) {
                                playerX = (playerX + dragAmount.x / size.width.toFloat())
                                    .let { if (it < 0f) it + 1f else if (it > 1f) it - 1f else it }
                            }
                        }
                    }
                    .testTag("climb_playfield")
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height

                    // Platforms
                    platforms.forEach { plat ->
                        val screenY = h * (1f - (plat.worldY - cameraY))
                        if (screenY in -40f..(h + 40f)) {
                            val platW = plat.widthFrac * w
                            val platH = 22f
                            val left = plat.xFrac * w - platW * 0.5f
                            val color = when (plat.kind) {
                                PlatformKind.CLOVER -> CloverGreen
                                PlatformKind.PINK_SPRING -> JuminoPinkBright
                                PlatformKind.AERO_CLOUD -> Color.White.copy(alpha = 0.92f)
                            }
                            drawRoundRect(
                                color = color,
                                topLeft = Offset(left, screenY),
                                size = Size(platW, platH),
                                cornerRadius = CornerRadius(12f, 12f)
                            )
                            if (plat.kind == PlatformKind.PINK_SPRING) {
                                drawRoundRect(
                                    color = Color(0xFFFDE047),
                                    topLeft = Offset(left + platW * 0.25f, screenY - 6f),
                                    size = Size(platW * 0.5f, 8f),
                                    cornerRadius = CornerRadius(6f, 6f)
                                )
                            }
                            if (plat.hasBonus) {
                                drawCircle(
                                    color = Color(0xFFFACC15),
                                    radius = 12f,
                                    center = Offset(plat.xFrac * w, screenY - 22f)
                                )
                            }
                        }
                    }

                    // Nadhira character with her signature earmuffs ("tutup kuping tapi aman")
                    val px = playerX * w
                    val py = h * (1f - (playerY - cameraY))
                    // Earmuff band
                    drawCircle(
                        color = JuminoPink,
                        radius = 28f,
                        center = Offset(px, py - 24f),
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 6f)
                    )
                    // Left & right earmuff pads
                    drawCircle(color = CloverMint, radius = 11f, center = Offset(px - 26f, py - 22f))
                    drawCircle(color = CloverMint, radius = 11f, center = Offset(px + 26f, py - 22f))
                    // Head
                    drawCircle(color = Color(0xFFFFE0BD), radius = 22f, center = Offset(px, py - 22f))
                    // Hair / bow
                    drawCircle(color = CloverGreen, radius = 10f, center = Offset(px, py - 42f))
                    // Eyes & smile
                    drawCircle(color = Color(0xFF1F2937), radius = 3.5f, center = Offset(px - 7f, py - 24f))
                    drawCircle(color = Color(0xFF1F2937), radius = 3.5f, center = Offset(px + 7f, py - 24f))
                }

                if (isGameOver) {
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
                                text = "💚 Nadhira Tutup Kuping Aman!",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Text(
                                text = "Skor Akhir: $currentScore • Ketinggian: ${(maxWorldY * 10).toInt()}m",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Button(
                                onClick = { resetGame() },
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.testTag("climb_play_again_button")
                            ) {
                                Icon(Icons.Filled.Refresh, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Lompat Lagi!")
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = {
                        if (!isGameOver) {
                            playerX = (playerX - 0.11f).let { if (it < 0f) it + 1f else it }
                        }
                    },
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AeroSky),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("climb_left_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = "Geser Kiri",
                        tint = Color(0xFF0A3D62)
                    )
                    Text("Kiri", color = Color(0xFF0A3D62), fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = {
                        if (!isGameOver) {
                            playerX = (playerX + 0.11f).let { if (it > 1f) it - 1f else it }
                        }
                    },
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CloverGreen),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("climb_right_button")
                ) {
                    Text("Kanan", color = Color.White, fontWeight = FontWeight.Bold)
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = "Geser Kanan",
                        tint = Color.White
                    )
                }
            }
        }
    }
}
