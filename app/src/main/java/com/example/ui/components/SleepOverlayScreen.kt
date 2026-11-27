package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AllInclusive
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.SleepTriggerReason
import com.example.ui.theme.CloverMint
import com.example.ui.theme.JuminoPinkBright
import com.example.ui.theme.SyamsSun
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun SelamatTidurOverlay(
    reason: SleepTriggerReason,
    viewLimitLabel: String,
    onDismiss: (switchToUnlimited: Boolean) -> Unit
) {
    BackHandler {
        onDismiss(false)
    }

    val infiniteTransition = rememberInfiniteTransition(label = "sleep_sky_anim")
    val cloudDrift by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 14_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "cloud_drift"
    )
    val bobPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3_600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "drone_sleep_bob"
    )
    val rotorSpin by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1_100, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "drone_sleep_rotor"
    )
    val zzzFloat by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2_800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "zzz_float"
    )

    val reasonBadge = when (reason) {
        SleepTriggerReason.VIEW_LIMIT_EXPIRED -> "⏳ Batas Lihat ($viewLimitLabel) Sudah Habis"
        SleepTriggerReason.NIGHT_20_00 -> "🌙 Waktunya Tidur (Jam 20.00 Malam)"
        SleepTriggerReason.NOON_12_00 -> "☀️ Waktunya Istirahat (Jam 12.00 Siang)"
        SleepTriggerReason.MANUAL_PREVIEW -> "😴 Mode Layar Selamat Tidur"
    }

    val subtitleText = when (reason) {
        SleepTriggerReason.VIEW_LIMIT_EXPIRED ->
            "Drone Tikar juga sudah ngantuk nih... Matanya udah merem. Istirahatkan matamu dulu ya, Ketua Shakilla!"
        SleepTriggerReason.NIGHT_20_00 ->
            "Sudah jam 20.00 malam! Drone Tikar, Muna, dan Smiski lagi selimutan di awan biru tua. Besok main lagi ya!"
        SleepTriggerReason.NOON_12_00 ->
            "Sudah jam 12.00 siang! Waktunya tidur siang sebentar biar tetap semangat menghafal 25 surat & main game!"
        SleepTriggerReason.MANUAL_PREVIEW ->
            "Layar biru tua awan lembut dengan Drone Tikar ngantuk siap menemani Ketua Shakilla beristirahat."
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF040D22),
                        Color(0xFF081D45),
                        Color(0xFF0F316B),
                        Color(0xFF19458E)
                    )
                )
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {}
            )
            .testTag("selamat_tidur_overlay")
    ) {
        // Dark Blue Sky with Stars, Moon & Drifting Clouds Canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Twinkling stars
            val stars = listOf(
                Triple(0.12f, 0.10f, 3.5f),
                Triple(0.26f, 0.07f, 2.5f),
                Triple(0.41f, 0.14f, 4.0f),
                Triple(0.58f, 0.08f, 2.8f),
                Triple(0.72f, 0.15f, 3.2f),
                Triple(0.88f, 0.09f, 4.2f),
                Triple(0.16f, 0.24f, 2.6f),
                Triple(0.66f, 0.27f, 2.5f),
                Triple(0.84f, 0.25f, 3.4f),
                Triple(0.32f, 0.30f, 2.2f),
                Triple(0.08f, 0.48f, 2.8f),
                Triple(0.92f, 0.44f, 3.0f)
            )
            stars.forEachIndexed { idx, (rx, ry, baseR) ->
                val twinkle = 0.45f + 0.55f * ((sin(bobPhase + idx * 0.9f) + 1f) * 0.5f)
                drawCircle(
                    color = Color(0xFFE0F2FE).copy(alpha = twinkle),
                    radius = baseR.dp.toPx(),
                    center = Offset(w * rx, h * ry)
                )
            }

            // Crescent moon top-right
            val moonCenter = Offset(w * 0.80f, h * 0.16f)
            val moonRadius = (minOf(w, h) * 0.068f).coerceAtLeast(24f)
            drawCircle(
                color = SyamsSun.copy(alpha = 0.22f),
                radius = moonRadius * 1.65f,
                center = moonCenter
            )
            drawCircle(
                color = Color(0xFFFEF08A),
                radius = moonRadius,
                center = moonCenter
            )
            drawCircle(
                color = Color(0xFF0A214B),
                radius = moonRadius * 0.86f,
                center = Offset(moonCenter.x + moonRadius * 0.38f, moonCenter.y - moonRadius * 0.22f)
            )

            // Fluffy Drifting Night Clouds in Dark Blue Sky
            drawNightCloud(
                center = Offset(((w * 0.18f + cloudDrift * w * 1.25f) % (w * 1.3f)) - w * 0.15f, h * 0.21f),
                scale = 1.0f,
                alpha = 0.22f
            )
            drawNightCloud(
                center = Offset(((w * 0.72f + cloudDrift * w * 0.95f) % (w * 1.35f)) - w * 0.18f, h * 0.33f),
                scale = 1.25f,
                alpha = 0.28f
            )
            drawNightCloud(
                center = Offset(((w * 0.35f + cloudDrift * w * 0.75f) % (w * 1.35f)) - w * 0.18f, h * 0.67f),
                scale = 1.45f,
                alpha = 0.30f
            )
            drawNightCloud(
                center = Offset(w * 0.22f, h * 0.84f),
                scale = 1.7f,
                alpha = 0.34f
            )
            drawNightCloud(
                center = Offset(w * 0.78f, h * 0.86f),
                scale = 1.6f,
                alpha = 0.32f
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Status Chip
            Surface(
                color = Color(0xFF0F2D63).copy(alpha = 0.88f),
                shape = RoundedCornerShape(999.dp),
                modifier = Modifier.padding(top = 8.dp)
            ) {
                Text(
                    text = reasonBadge,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFBAE6FD),
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }

            // Centerpiece: Sleepy Drone Tikar on Cloud + "Selamat Tidur!"
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.widthIn(max = 520.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(230.dp)
                        .testTag("sleepy_drone_tikar_canvas"),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawSleepyDroneTikar(
                            bobOffsetY = sin(bobPhase) * 9.dp.toPx(),
                            rotorSpin = rotorSpin,
                            zzzProgress = zzzFloat
                        )
                    }
                    // Floating Zzz label synced nicely above Drone Tikar
                    Text(
                        text = "Zzz... 💤",
                        color = Color(0xFFBAE6FD).copy(alpha = 0.55f + 0.45f * sin(zzzFloat * PI.toFloat())),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 18.dp, end = 22.dp)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Selamat Tidur!",
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 36.sp
                    ),
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.testTag("selamat_tidur_heading")
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = subtitleText,
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color(0xFFDBEAFE),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
            }

            // Bottom Action Controls
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp)
                    .padding(bottom = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                when (reason) {
                    SleepTriggerReason.VIEW_LIMIT_EXPIRED -> {
                        Button(
                            onClick = { onDismiss(false) },
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 50.dp)
                                .testTag("sleep_restart_limit_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Refresh,
                                contentDescription = "Ulangi Batas Lihat",
                                tint = Color.White
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Ulangi Batas Lihat ($viewLimitLabel)",
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        OutlinedButton(
                            onClick = { onDismiss(true) },
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFBAE6FD)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("sleep_switch_unlimited_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AllInclusive,
                                contentDescription = "Ganti ke Tanpa Waktu"
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Ganti ke Tanpa Waktu")
                        }
                    }

                    SleepTriggerReason.NIGHT_20_00,
                    SleepTriggerReason.NOON_12_00 -> {
                        Button(
                            onClick = { onDismiss(false) },
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 50.dp)
                                .testTag("sleep_snooze_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Bedtime,
                                contentDescription = "Tutup Sebentar",
                                tint = Color.White
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Siap Bobo! (Tunda Pengingat 1 Jam)",
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    SleepTriggerReason.MANUAL_PREVIEW -> {
                        Button(
                            onClick = { onDismiss(false) },
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 50.dp)
                                .testTag("sleep_close_preview_button")
                        ) {
                            Text(
                                text = "Kembali ke Pengaturan 🌙",
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawNightCloud(
    center: Offset,
    scale: Float,
    alpha: Float
) {
    val cloudColor = Color(0xFF93C5FD).copy(alpha = alpha)
    val baseW = 130.dp.toPx() * scale
    val baseH = 44.dp.toPx() * scale
    drawRoundRect(
        color = cloudColor,
        topLeft = Offset(center.x - baseW * 0.5f, center.y - baseH * 0.35f),
        size = Size(baseW, baseH * 0.72f),
        cornerRadius = CornerRadius(baseH * 0.5f, baseH * 0.5f)
    )
    drawCircle(
        color = cloudColor,
        radius = baseH * 0.54f,
        center = Offset(center.x - baseW * 0.22f, center.y - baseH * 0.26f)
    )
    drawCircle(
        color = cloudColor,
        radius = baseH * 0.68f,
        center = Offset(center.x + baseW * 0.04f, center.y - baseH * 0.40f)
    )
    drawCircle(
        color = cloudColor,
        radius = baseH * 0.48f,
        center = Offset(center.x + baseW * 0.28f, center.y - baseH * 0.22f)
    )
}

private fun DrawScope.drawSleepyDroneTikar(
    bobOffsetY: Float,
    rotorSpin: Float,
    zzzProgress: Float
) {
    val cx = size.width * 0.5f
    val cy = size.height * 0.54f + bobOffsetY

    // Soft resting cloud cushion directly beneath the Drone Tikar
    val cushionColor = Color(0xFFBFDBFE).copy(alpha = 0.26f)
    drawRoundRect(
        color = cushionColor,
        topLeft = Offset(cx - 88.dp.toPx(), cy + 36.dp.toPx()),
        size = Size(176.dp.toPx(), 34.dp.toPx()),
        cornerRadius = CornerRadius(24.dp.toPx(), 24.dp.toPx())
    )
    drawCircle(cushionColor, radius = 26.dp.toPx(), center = Offset(cx - 42.dp.toPx(), cy + 38.dp.toPx()))
    drawCircle(cushionColor, radius = 32.dp.toPx(), center = Offset(cx + 8.dp.toPx(), cy + 34.dp.toPx()))
    drawCircle(cushionColor, radius = 24.dp.toPx(), center = Offset(cx + 50.dp.toPx(), cy + 39.dp.toPx()))

    // 4 Drone Arms & Slowly Spinning Propellers
    val matW = 140.dp.toPx()
    val matH = 74.dp.toPx()
    val rotorOffsets = listOf(
        Offset(cx - matW * 0.56f, cy - matH * 0.52f),
        Offset(cx + matW * 0.56f, cy - matH * 0.52f),
        Offset(cx - matW * 0.52f, cy + matH * 0.46f),
        Offset(cx + matW * 0.52f, cy + matH * 0.46f)
    )
    rotorOffsets.forEachIndexed { idx, rotorCenter ->
        val hubTarget = Offset(
            cx + if (rotorCenter.x < cx) -matW * 0.35f else matW * 0.35f,
            cy + if (rotorCenter.y < cy) -matH * 0.30f else matH * 0.30f
        )
        drawLine(
            color = Color(0xFF93C5FD),
            start = hubTarget,
            end = rotorCenter,
            strokeWidth = 5.dp.toPx(),
            cap = StrokeCap.Round
        )
        // Spinning sleepy propeller blades
        val bladeLen = 22.dp.toPx()
        val angle = rotorSpin + idx * 0.8f
        val dx = cos(angle) * bladeLen
        val dy = sin(angle) * bladeLen * 0.35f
        drawLine(
            color = Color(0xFFE0F2FE).copy(alpha = 0.85f),
            start = Offset(rotorCenter.x - dx, rotorCenter.y - dy),
            end = Offset(rotorCenter.x + dx, rotorCenter.y + dy),
            strokeWidth = 4.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawCircle(
            color = JuminoPinkBright,
            radius = 5.dp.toPx(),
            center = rotorCenter
        )
    }

    // Main Woven Tikar Body (Signature Pink x Clover Mint trim)
    val matTopLeft = Offset(cx - matW * 0.5f, cy - matH * 0.5f)
    drawRoundRect(
        color = Color(0xFF1E3A8A),
        topLeft = Offset(matTopLeft.x - 4.dp.toPx(), matTopLeft.y - 4.dp.toPx()),
        size = Size(matW + 8.dp.toPx(), matH + 8.dp.toPx()),
        cornerRadius = CornerRadius(24.dp.toPx(), 24.dp.toPx())
    )
    drawRoundRect(
        brush = Brush.linearGradient(
            colors = listOf(Color(0xFFF472B6), CloverMint)
        ),
        topLeft = matTopLeft,
        size = Size(matW, matH),
        cornerRadius = CornerRadius(20.dp.toPx(), 20.dp.toPx())
    )

    // Woven Tikar stripes (soft sleepy pastel)
    for (i in 1..4) {
        val x = matTopLeft.x + (matW / 5f) * i
        drawLine(
            color = Color.White.copy(alpha = 0.22f),
            start = Offset(x, matTopLeft.y + 6.dp.toPx()),
            end = Offset(x, matTopLeft.y + matH - 6.dp.toPx()),
            strokeWidth = 2.dp.toPx()
        )
    }
    for (j in 1..2) {
        val y = matTopLeft.y + (matH / 3f) * j
        drawLine(
            color = Color.White.copy(alpha = 0.20f),
            start = Offset(matTopLeft.x + 6.dp.toPx(), y),
            end = Offset(matTopLeft.x + matW - 6.dp.toPx(), y),
            strokeWidth = 2.dp.toPx()
        )
    }

    // Inner Sleepy Face Card
    val faceW = 88.dp.toPx()
    val faceH = 50.dp.toPx()
    drawRoundRect(
        color = Color(0xFFFFF5FA),
        topLeft = Offset(cx - faceW * 0.5f, cy - faceH * 0.5f),
        size = Size(faceW, faceH),
        cornerRadius = CornerRadius(16.dp.toPx(), 16.dp.toPx())
    )

    // Sleepy closed/droopy eyes (U-shaped sleeping arcs)
    val leftEyePath = Path().apply {
        moveTo(cx - 24.dp.toPx(), cy - 5.dp.toPx())
        quadraticTo(cx - 16.dp.toPx(), cy + 3.dp.toPx(), cx - 8.dp.toPx(), cy - 5.dp.toPx())
    }
    val rightEyePath = Path().apply {
        moveTo(cx + 8.dp.toPx(), cy - 5.dp.toPx())
        quadraticTo(cx + 16.dp.toPx(), cy + 3.dp.toPx(), cx + 24.dp.toPx(), cy - 5.dp.toPx())
    }
    drawPath(leftEyePath, color = Color(0xFF0F293A), style = Stroke(width = 3.2.dp.toPx(), cap = StrokeCap.Round))
    drawPath(rightEyePath, color = Color(0xFF0F293A), style = Stroke(width = 3.2.dp.toPx(), cap = StrokeCap.Round))

    // Cute sleepy blush cheeks
    drawOval(
        color = Color(0xFFF472B6).copy(alpha = 0.55f),
        topLeft = Offset(cx - 32.dp.toPx(), cy + 2.dp.toPx()),
        size = Size(13.dp.toPx(), 7.dp.toPx())
    )
    drawOval(
        color = Color(0xFFF472B6).copy(alpha = 0.55f),
        topLeft = Offset(cx + 19.dp.toPx(), cy + 2.dp.toPx()),
        size = Size(13.dp.toPx(), 7.dp.toPx())
    )

    // Little yawny / sleepy mouth
    drawOval(
        color = Color(0xFFDB2777),
        topLeft = Offset(cx - 5.dp.toPx(), cy + 6.dp.toPx()),
        size = Size(10.dp.toPx(), 8.dp.toPx())
    )

    // Cute Nightcap on top of the Drone Tikar
    val capPath = Path().apply {
        moveTo(cx - 22.dp.toPx(), cy - matH * 0.45f)
        lineTo(cx + 4.dp.toPx(), cy - matH * 0.45f - 32.dp.toPx())
        lineTo(cx + 22.dp.toPx(), cy - matH * 0.45f)
        close()
    }
    drawPath(capPath, color = Color(0xFF1D4ED8))
    drawRoundRect(
        color = Color(0xFFDBEAFE),
        topLeft = Offset(cx - 25.dp.toPx(), cy - matH * 0.45f - 6.dp.toPx()),
        size = Size(50.dp.toPx(), 10.dp.toPx()),
        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
    )
    drawCircle(
        color = Color(0xFFFEF08A),
        radius = 7.dp.toPx(),
        center = Offset(cx + 5.dp.toPx(), cy - matH * 0.45f - 33.dp.toPx())
    )

    // Floating sleepy dot bubbles rising up
    val bubbleYOffset = zzzProgress * 18.dp.toPx()
    drawCircle(
        color = Color(0xFFBAE6FD).copy(alpha = 0.65f * (1f - zzzProgress * 0.4f)),
        radius = 4.dp.toPx(),
        center = Offset(cx + 48.dp.toPx(), cy - 42.dp.toPx() - bubbleYOffset * 0.5f)
    )
    drawCircle(
        color = Color(0xFFBAE6FD).copy(alpha = 0.5f * (1f - zzzProgress * 0.5f)),
        radius = 6.dp.toPx(),
        center = Offset(cx + 60.dp.toPx(), cy - 58.dp.toPx() - bubbleYOffset)
    )
}
