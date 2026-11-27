package com.example.ui.screens.games

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.material.icons.filled.Cake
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.GlossyAeroCard
import com.example.ui.theme.AeroBlue
import com.example.ui.theme.AeroSky
import com.example.ui.theme.CloverGreen
import com.example.ui.theme.CloverMint
import com.example.ui.theme.JuminoPink
import com.example.ui.theme.JuminoPinkBright
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

private data class CakeSlice(
    val leftFrac: Float, // 0f..1f across playfield
    val widthFrac: Float,
    val baseColor: Color,
    val frostingColor: Color,
    val flavorLabel: String
)

private data class FallingTrim(
    val leftFrac: Float,
    val widthFrac: Float,
    val yOffsetPx: Float,
    val color: Color,
    val velocityY: Float
)

private val cakeFlavors = listOf(
    Triple(JuminoPinkBright, Color(0xFFFFE4F2), "Stroberi Juminocore 🍓"),
    Triple(CloverMint, Color(0xFFE8FFF1), "Matcha Clover 🍵"),
    Triple(AeroSky, Color(0xFFE0F7FF), "Aero Blueberry 🫧"),
    Triple(Color(0xFFFDE047), Color(0xFFFFFBEB), "Madu Maduni 🍯"),
    Triple(Color(0xFFC084FC), Color(0xFFF3E8FF), "Taro Lyna 💜"),
    Triple(Color(0xFFFB923C), Color(0xFFFFEDD5), "Bakpia Sultan 🍥")
)

@Composable
fun LayerCakeGame(
    bestScore: Int,
    onScoreRecorded: (Int) -> Unit,
    onBack: () -> Unit
) {
    val stackedLayers = remember {
        mutableStateListOf(
            CakeSlice(
                leftFrac = 0.28f,
                widthFrac = 0.44f,
                baseColor = JuminoPinkBright,
                frostingColor = Color(0xFFFFE4F2),
                flavorLabel = "Base Ketua 👑"
            )
        )
    }
    val trims = remember { mutableStateListOf<FallingTrim>() }

    var score by remember { mutableIntStateOf(0) }
    var combo by remember { mutableIntStateOf(0) }
    var statusBanner by remember { mutableStateOf("Tap layar untuk menumpuk kue! 🎂") }
    var isGameOver by remember { mutableStateOf(false) }

    var activeXFrac by remember { mutableFloatStateOf(0.08f) }
    var activeWidthFrac by remember { mutableFloatStateOf(0.44f) }
    var movingRight by remember { mutableStateOf(true) }
    var flavorIdx by remember { mutableIntStateOf(1) }

    fun resetGame() {
        stackedLayers.clear()
        stackedLayers.add(
            CakeSlice(
                leftFrac = 0.28f,
                widthFrac = 0.44f,
                baseColor = JuminoPinkBright,
                frostingColor = Color(0xFFFFE4F2),
                flavorLabel = "Base Ketua 👑"
            )
        )
        trims.clear()
        score = 0
        combo = 0
        activeXFrac = 0.08f
        activeWidthFrac = 0.44f
        movingRight = true
        flavorIdx = 1
        isGameOver = false
        statusBanner = "Tap layar untuk menumpuk kue! 🎂"
    }

    fun dropLayer() {
        if (isGameOver) return
        val topLayer = stackedLayers.last()
        val activeLeft = activeXFrac
        val activeRight = activeXFrac + activeWidthFrac
        val topLeft = topLayer.leftFrac
        val topRight = topLayer.leftFrac + topLayer.widthFrac

        val overlapLeft = max(activeLeft, topLeft)
        val overlapRight = min(activeRight, topRight)
        val overlapWidth = overlapRight - overlapLeft

        if (overlapWidth <= 0.025f) {
            isGameOver = true
            statusBanner = "Yah kuenya jatuh! Skor akhir: $score 🎂✨"
            onScoreRecorded(score)
            return
        }

        val flavor = cakeFlavors[flavorIdx % cakeFlavors.size]
        val delta = abs(activeLeft - topLeft)
        val isPerfect = delta <= 0.025f

        val finalLeft: Float
        val finalWidth: Float
        if (isPerfect) {
            finalLeft = topLeft
            finalWidth = topLayer.widthFrac
            combo += 1
            score += 15 + (combo * 5)
            statusBanner = "PERFECT! Combo x$combo! 👑✨"
        } else {
            finalLeft = overlapLeft
            finalWidth = overlapWidth
            combo = 0
            score += 10
            statusBanner = "Mantap! Lanjut layer ${stackedLayers.size + 1}! 🍰"

            // Animate overhanging slice falling
            val trimLeft = if (activeLeft < topLeft) activeLeft else overlapRight
            val trimWidth = activeWidthFrac - overlapWidth
            if (trimWidth > 0.01f) {
                trims.add(
                    FallingTrim(
                        leftFrac = trimLeft,
                        widthFrac = trimWidth,
                        yOffsetPx = 0f,
                        color = flavor.first,
                        velocityY = 120f
                    )
                )
            }
        }

        stackedLayers.add(
            CakeSlice(
                leftFrac = finalLeft,
                widthFrac = finalWidth,
                baseColor = flavor.first,
                frostingColor = flavor.second,
                flavorLabel = flavor.third
            )
        )
        onScoreRecorded(score)

        activeWidthFrac = finalWidth
        flavorIdx += 1
        movingRight = flavorIdx % 2 == 0
        activeXFrac = if (movingRight) 0.02f else (0.98f - finalWidth)
    }

    LaunchedEffect(isGameOver) {
        if (isGameOver) return@LaunchedEffect
        var lastNanos = 0L
        while (!isGameOver) {
            withFrameNanos { now ->
                if (lastNanos == 0L) {
                    lastNanos = now
                    return@withFrameNanos
                }
                val dt = ((now - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                lastNanos = now

                val speed = (0.48f + stackedLayers.size * 0.032f).coerceAtMost(1.25f)
                if (movingRight) {
                    activeXFrac += speed * dt
                    if (activeXFrac + activeWidthFrac >= 0.98f) {
                        activeXFrac = 0.98f - activeWidthFrac
                        movingRight = false
                    }
                } else {
                    activeXFrac -= speed * dt
                    if (activeXFrac <= 0.02f) {
                        activeXFrac = 0.02f
                        movingRight = true
                    }
                }

                for (i in trims.indices.reversed()) {
                    val t = trims[i]
                    val nextY = t.yOffsetPx + t.velocityY * dt
                    if (nextY > 900f) {
                        trims.removeAt(i)
                    } else {
                        trims[i] = t.copy(yOffsetPx = nextY, velocityY = t.velocityY + 850f * dt)
                    }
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
            GlossyAeroCard(accentColor = JuminoPinkBright) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("layer_cake_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali ke daftar games",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Layer Cake with Ketua Shakilla 🎂👑",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Skor: $score • Tinggi: ${stackedLayers.size} kue • Rekor: ${max(bestScore, score)}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                    IconButton(
                        onClick = { resetGame() },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("layer_cake_restart_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = "Ulangi Game Kue",
                            tint = MaterialTheme.colorScheme.tertiary
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = statusBanner,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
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
                                Color(0xFFE0F7FF).copy(alpha = 0.85f),
                                Color(0xFFFFEAF5).copy(alpha = 0.90f),
                                Color(0xFFE9FFF2).copy(alpha = 0.92f)
                            )
                        )
                    )
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { dropLayer() }
                    .testTag("layer_cake_playfield")
            ) {
                val activeFlavor = cakeFlavors[flavorIdx % cakeFlavors.size]
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val layerHeight = (h / 16f).coerceIn(28f, 52f)
                    val baseFloorY = h - 36f
                    val visibleCount = stackedLayers.size
                    val cameraOffsetPx = max(0, visibleCount - 8) * layerHeight

                    // Cake plate
                    drawRoundRect(
                        color = Color.White,
                        topLeft = Offset(w * 0.14f, baseFloorY + cameraOffsetPx),
                        size = Size(w * 0.72f, 18f),
                        cornerRadius = CornerRadius(12f, 12f)
                    )

                    // Stacked cake layers
                    stackedLayers.forEachIndexed { idx, slice ->
                        val y = baseFloorY - ((idx + 1) * layerHeight) + cameraOffsetPx
                        if (y < h && y + layerHeight > -40f) {
                            val leftPx = slice.leftFrac * w
                            val widthPx = slice.widthFrac * w
                            drawRoundRect(
                                color = slice.baseColor,
                                topLeft = Offset(leftPx, y),
                                size = Size(widthPx, layerHeight - 4f),
                                cornerRadius = CornerRadius(14f, 14f)
                            )
                            // Frosting top strip
                            drawRoundRect(
                                color = slice.frostingColor,
                                topLeft = Offset(leftPx + 3f, y),
                                size = Size((widthPx - 6f).coerceAtLeast(4f), (layerHeight - 4f) * 0.36f),
                                cornerRadius = CornerRadius(10f, 10f)
                            )
                        }
                    }

                    // Moving active slice above top
                    if (!isGameOver) {
                        val activeY = baseFloorY - ((stackedLayers.size + 1) * layerHeight) + cameraOffsetPx - 12f
                        val leftPx = activeXFrac * w
                        val widthPx = activeWidthFrac * w
                        drawRoundRect(
                            color = activeFlavor.first,
                            topLeft = Offset(leftPx, activeY),
                            size = Size(widthPx, layerHeight - 4f),
                            cornerRadius = CornerRadius(14f, 14f)
                        )
                        drawRoundRect(
                            color = activeFlavor.second,
                            topLeft = Offset(leftPx + 3f, activeY),
                            size = Size((widthPx - 6f).coerceAtLeast(4f), (layerHeight - 4f) * 0.36f),
                            cornerRadius = CornerRadius(10f, 10f)
                        )
                    }

                    // Falling trimmed pieces
                    trims.forEach { trim ->
                        val startY = baseFloorY - (stackedLayers.size * layerHeight) + cameraOffsetPx
                        drawRoundRect(
                            color = trim.color.copy(alpha = 0.75f),
                            topLeft = Offset(trim.leftFrac * w, startY + trim.yOffsetPx),
                            size = Size(trim.widthFrac * w, layerHeight - 4f),
                            cornerRadius = CornerRadius(10f, 10f)
                        )
                    }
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
                                text = "🎂 Kue Ketua Selesai!",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Tinggi Menara: ${stackedLayers.size} Lapis • Skor: $score",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Button(
                                onClick = { resetGame() },
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.testTag("layer_cake_play_again_button")
                            ) {
                                Icon(Icons.Filled.Refresh, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Main Lagi!")
                            }
                        }
                    }
                }
            }

            Button(
                onClick = { if (isGameOver) resetGame() else dropLayer() },
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isGameOver) CloverGreen else JuminoPink
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("layer_cake_drop_button")
            ) {
                Icon(
                    imageVector = if (isGameOver) Icons.Filled.Refresh else Icons.Filled.Cake,
                    contentDescription = "Jatuhkan Lapisan Kue",
                    tint = Color.White
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isGameOver) "Main Lagi! 🎂" else "Tumpuk Kue Sekarang! 🍰✨",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White
                )
            }
        }
    }
}
