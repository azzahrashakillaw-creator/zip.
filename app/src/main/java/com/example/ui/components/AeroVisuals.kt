package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppScreenTheme
import com.example.data.ProfileAvatarPreset
import com.example.data.ShakillaData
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
import com.example.ui.theme.LocalAppScreenTheme
import com.example.ui.theme.SyamsGold
import com.example.ui.theme.SyamsSun

@Composable
fun JuminocoreAeroBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val activeTheme = LocalAppScreenTheme.current
    val infiniteTransition = rememberInfiniteTransition(label = "aero_bubbles")
    val floatOffset by infiniteTransition.animateFloat(
        initialValue = -14f,
        targetValue = 14f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bubble_float"
    )

    val bgGradient = when (activeTheme) {
        AppScreenTheme.TERANG -> listOf(
            Color(0xFFF8FAFC),
            Color(0xFFF0F9FF),
            Color(0xFFFFFFFF)
        )
        AppScreenTheme.GELAP -> listOf(
            Color(0xFF07111C),
            Color(0xFF0C1A2B),
            Color(0xFF102033)
        )
        AppScreenTheme.FRUTIG_JUMINOCORE -> listOf(
            JuminoPinkSoft.copy(alpha = 0.72f),
            AeroAqua,
            CloverSoft.copy(alpha = 0.85f),
            Color(0xFFEAF7FF)
        )
        AppScreenTheme.WALLPAPER_25_SURAT -> listOf(
            JuminoPinkSoft.copy(alpha = 0.82f),
            SyamsSun.copy(alpha = 0.78f),
            CloverSoft.copy(alpha = 0.85f),
            AeroAqua
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = bgGradient,
                    start = Offset(0f, 0f),
                    end = Offset(900f, 1800f)
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            when (activeTheme) {
                AppScreenTheme.FRUTIG_JUMINOCORE,
                AppScreenTheme.WALLPAPER_25_SURAT -> {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(JuminoPinkBright.copy(alpha = 0.24f), Color.Transparent),
                            center = Offset(w * 0.12f, h * 0.14f),
                            radius = w * 0.55f
                        ),
                        radius = w * 0.55f,
                        center = Offset(w * 0.12f, h * 0.14f)
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(AeroSky.copy(alpha = 0.28f), Color.Transparent),
                            center = Offset(w * 0.88f, h * 0.30f),
                            radius = w * 0.50f
                        ),
                        radius = w * 0.50f,
                        center = Offset(w * 0.88f, h * 0.30f)
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(CloverMint.copy(alpha = 0.24f), Color.Transparent),
                            center = Offset(w * 0.25f, h * 0.82f),
                            radius = w * 0.58f
                        ),
                        radius = w * 0.58f,
                        center = Offset(w * 0.25f, h * 0.82f)
                    )

                    val bubbles = listOf(
                        Triple(Offset(w * 0.85f, h * 0.12f + floatOffset), 38f, AeroSky),
                        Triple(Offset(w * 0.14f, h * 0.36f - floatOffset), 26f, JuminoPinkBright),
                        Triple(Offset(w * 0.90f, h * 0.65f + floatOffset * 0.8f), 46f, CloverMint),
                        Triple(Offset(w * 0.18f, h * 0.78f - floatOffset * 0.6f), 32f, AeroBlue)
                    )
                    bubbles.forEach { (center, radius, tint) ->
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color.White.copy(alpha = 0.65f), tint.copy(alpha = 0.22f)),
                                center = Offset(center.x - radius * 0.3f, center.y - radius * 0.3f),
                                radius = radius
                            ),
                            radius = radius,
                            center = center
                        )
                        drawCircle(
                            color = Color.White.copy(alpha = 0.75f),
                            radius = radius,
                            center = center,
                            style = Stroke(width = 2.2f)
                        )
                        drawCircle(
                            color = Color.White.copy(alpha = 0.85f),
                            radius = radius * 0.22f,
                            center = Offset(center.x - radius * 0.35f, center.y - radius * 0.35f)
                        )
                    }
                }
                AppScreenTheme.GELAP -> {
                    // Subtle midnight aura glows + starry dots
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(AeroSky.copy(alpha = 0.12f), Color.Transparent),
                            center = Offset(w * 0.82f, h * 0.16f),
                            radius = w * 0.45f
                        ),
                        radius = w * 0.45f,
                        center = Offset(w * 0.82f, h * 0.16f)
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(JuminoPinkBright.copy(alpha = 0.10f), Color.Transparent),
                            center = Offset(w * 0.16f, h * 0.72f),
                            radius = w * 0.48f
                        ),
                        radius = w * 0.48f,
                        center = Offset(w * 0.16f, h * 0.72f)
                    )
                    listOf(
                        Offset(w * 0.15f, h * 0.18f + floatOffset * 0.3f),
                        Offset(w * 0.78f, h * 0.28f - floatOffset * 0.3f),
                        Offset(w * 0.88f, h * 0.68f + floatOffset * 0.2f),
                        Offset(w * 0.25f, h * 0.84f)
                    ).forEach { star ->
                        drawCircle(color = AeroSky.copy(alpha = 0.35f), radius = 4f, center = star)
                    }
                }
                AppScreenTheme.TERANG -> {
                    // Crisp clean light tint
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(AeroSky.copy(alpha = 0.08f), Color.Transparent),
                            center = Offset(w * 0.88f, h * 0.12f),
                            radius = w * 0.42f
                        ),
                        radius = w * 0.42f,
                        center = Offset(w * 0.88f, h * 0.12f)
                    )
                }
            }
        }
        if (activeTheme == AppScreenTheme.WALLPAPER_25_SURAT) {
            Wallpaper25SuratLayer()
        }
        content()
    }
}

@Composable
private fun Wallpaper25SuratLayer() {
    val surahRows = ShakillaData.surahList.chunked(3)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 10.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        WallpaperStanzaBlock(surahRows = surahRows, showExtraSquadQuotes = true)
        WallpaperStanzaBlock(surahRows = surahRows, showExtraSquadQuotes = false)
    }
}

@Composable
private fun WallpaperStanzaBlock(
    surahRows: List<List<com.example.data.SurahItem>>,
    showExtraSquadQuotes: Boolean
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Text(
            text = "👑 KETUA SHAKILLA  •  🚁 DRONE TIKAR  •  💚 NADHIRA  •  🐣 ZHOU",
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.6.sp
            ),
            color = JuminoPinkDeep.copy(alpha = 0.42f),
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Text(
            text = "📜 URUTAN 25 SURAT KETUA SHAKILLA FIX ⛰️☀️",
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = CloverDeep.copy(alpha = 0.40f),
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        surahRows.forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                rowItems.forEach { surah ->
                    val itemTint = when {
                        surah.number == 25 -> SyamsGold.copy(alpha = 0.50f)
                        surah.number == 23 -> JuminoPinkDeep.copy(alpha = 0.44f)
                        surah.number % 2 == 0 -> CloverDeep.copy(alpha = 0.36f)
                        else -> AeroDeep.copy(alpha = 0.36f)
                    }
                    Text(
                        text = "${surah.number}. ${surah.name} ${surah.emoji}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.5.sp
                        ),
                        color = itemTint,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }
                repeat(3 - rowItems.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
        if (showExtraSquadQuotes) {
            Text(
                text = "👑 Ketua Shakilla: Raja Juminocore #1  •  🚁 Drone Tikar: 4 Tikar Terbang & Palung Mariana 11KM",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = AeroDeep.copy(alpha = 0.38f),
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                text = "💚 Nadhira: Tutup Kuping Tapi Aman 🍣  •  🐣 Zhou: New Friend? Hatch The Egg Friends Its Zhou!",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = CloverDeep.copy(alpha = 0.38f),
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun GlossyAeroCard(
    modifier: Modifier = Modifier,
    accentColor: Color = AeroSky,
    containerColor: Color? = null,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val activeTheme = LocalAppScreenTheme.current
    val resolvedContainerColor = containerColor ?: when (activeTheme) {
        AppScreenTheme.GELAP -> MaterialTheme.colorScheme.surface.copy(alpha = 0.94f)
        AppScreenTheme.TERANG -> Color.White
        AppScreenTheme.FRUTIG_JUMINOCORE -> Color(0xECFFFFFF)
        AppScreenTheme.WALLPAPER_25_SURAT -> Color(0xBAFFFFFF)
    }

    val shape = RoundedCornerShape(24.dp)
    val border = when (activeTheme) {
        AppScreenTheme.GELAP -> BorderStroke(
            width = 1.2.dp,
            brush = Brush.linearGradient(
                colors = listOf(
                    accentColor.copy(alpha = 0.55f),
                    Color.White.copy(alpha = 0.16f),
                    JuminoPinkBright.copy(alpha = 0.35f)
                )
            )
        )
        AppScreenTheme.TERANG -> BorderStroke(
            width = 1.dp,
            color = accentColor.copy(alpha = 0.28f)
        )
        AppScreenTheme.FRUTIG_JUMINOCORE,
        AppScreenTheme.WALLPAPER_25_SURAT -> BorderStroke(
            width = 1.5.dp,
            brush = Brush.linearGradient(
                colors = listOf(
                    Color.White,
                    accentColor.copy(alpha = 0.45f),
                    JuminoPinkBright.copy(alpha = 0.35f)
                )
            )
        )
    }

    if (onClick != null) {
        Card(
            onClick = onClick,
            modifier = modifier.fillMaxWidth(),
            shape = shape,
            colors = CardDefaults.cardColors(containerColor = resolvedContainerColor),
            border = border,
            elevation = CardDefaults.cardElevation(defaultElevation = if (activeTheme == AppScreenTheme.GELAP) 2.dp else 3.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp), content = content)
        }
    } else {
        Card(
            modifier = modifier.fillMaxWidth(),
            shape = shape,
            colors = CardDefaults.cardColors(containerColor = resolvedContainerColor),
            border = border,
            elevation = CardDefaults.cardElevation(defaultElevation = if (activeTheme == AppScreenTheme.GELAP) 2.dp else 3.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp), content = content)
        }
    }
}

@Composable
fun KetuaCrownAvatar(
    size: Dp = 84.dp,
    preset: ProfileAvatarPreset = ProfileAvatarPreset.DEFAULT_KETUA,
    customPhotoBitmap: ImageBitmap? = null,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val activePreset = if (preset == ProfileAvatarPreset.CUSTOM_PHOTO && customPhotoBitmap == null) {
        ProfileAvatarPreset.DEFAULT_KETUA
    } else {
        preset
    }

    val backgroundBrush = when (activePreset) {
        ProfileAvatarPreset.DEFAULT_KETUA -> Brush.linearGradient(
            colors = listOf(JuminoPinkBright, CloverMint, AeroSky)
        )
        ProfileAvatarPreset.DRONE_TIKAR -> Brush.linearGradient(
            colors = listOf(AeroSky, AeroAqua, JuminoPinkSoft)
        )
        ProfileAvatarPreset.MAHKOTA -> Brush.linearGradient(
            colors = listOf(JuminoPinkBright, SyamsSun, Color(0xFFFFF7D6))
        )
        ProfileAvatarPreset.GELEMBUNG -> Brush.linearGradient(
            colors = listOf(AeroDeep, AeroBlue, AeroAqua)
        )
        ProfileAvatarPreset.DAUN_SEMANGGI -> Brush.linearGradient(
            colors = listOf(CloverGreen, CloverMint, JuminoPinkSoft)
        )
        ProfileAvatarPreset.SMISKI -> Brush.linearGradient(
            colors = listOf(Color(0xFF0E2C27), Color(0xFF1D4F44), Color(0xFF2B6B58))
        )
        ProfileAvatarPreset.CUSTOM_PHOTO -> Brush.linearGradient(
            colors = listOf(AeroSky, JuminoPinkSoft)
        )
    }

    Box(
        modifier = modifier
            .size(size)
            .let { base ->
                if (onClick != null) {
                    base.minimumInteractiveComponentSize()
                } else {
                    base
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .background(backgroundBrush)
                .border(3.dp, Color.White, CircleShape)
                .let { inner ->
                    if (onClick != null) {
                        inner.clickable(
                            onClickLabel = "Pilih Foto Profil Khusus",
                            onClick = onClick
                        )
                    } else {
                        inner
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            if (activePreset == ProfileAvatarPreset.CUSTOM_PHOTO && customPhotoBitmap != null) {
                Image(
                    bitmap = customPhotoBitmap,
                    contentDescription = "Foto Profil Khusus Ketua Shakilla",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = this.size.width
                val h = this.size.height

                when (activePreset) {
                    ProfileAvatarPreset.DRONE_TIKAR -> {
                        // Spinning top rotors
                        drawLine(
                            color = Color.White,
                            start = Offset(w * 0.14f, h * 0.25f),
                            end = Offset(w * 0.42f, h * 0.25f),
                            strokeWidth = w * 0.045f,
                            cap = StrokeCap.Round
                        )
                        drawLine(
                            color = Color.White,
                            start = Offset(w * 0.58f, h * 0.25f),
                            end = Offset(w * 0.86f, h * 0.25f),
                            strokeWidth = w * 0.045f,
                            cap = StrokeCap.Round
                        )
                        drawLine(
                            color = AeroDeep,
                            start = Offset(w * 0.28f, h * 0.25f),
                            end = Offset(w * 0.28f, h * 0.52f),
                            strokeWidth = w * 0.04f
                        )
                        drawLine(
                            color = AeroDeep,
                            start = Offset(w * 0.72f, h * 0.25f),
                            end = Offset(w * 0.72f, h * 0.52f),
                            strokeWidth = w * 0.04f
                        )
                        // Flying Tikar Mat body
                        drawRoundRect(
                            brush = Brush.horizontalGradient(
                                listOf(JuminoPink, JuminoPinkBright, CloverMint)
                            ),
                            topLeft = Offset(w * 0.16f, h * 0.52f),
                            size = Size(w * 0.68f, h * 0.22f),
                            cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
                        )
                        drawRoundRect(
                            color = Color.White.copy(alpha = 0.85f),
                            topLeft = Offset(w * 0.16f, h * 0.52f),
                            size = Size(w * 0.68f, h * 0.22f),
                            cornerRadius = CornerRadius(w * 0.08f, w * 0.08f),
                            style = Stroke(width = w * 0.03f)
                        )
                        // Woven mat lines & glow jets
                        for (i in 1..4) {
                            val lx = w * (0.20f + i * 0.12f)
                            drawLine(
                                color = Color.White.copy(alpha = 0.55f),
                                start = Offset(lx, h * 0.54f),
                                end = Offset(lx, h * 0.72f),
                                strokeWidth = w * 0.02f
                            )
                        }
                        drawCircle(color = SyamsSun, radius = w * 0.055f, center = Offset(w * 0.30f, h * 0.81f))
                        drawCircle(color = AeroAqua, radius = w * 0.055f, center = Offset(w * 0.70f, h * 0.81f))
                    }

                    ProfileAvatarPreset.MAHKOTA -> {
                        val crownPath = Path().apply {
                            moveTo(w * 0.20f, h * 0.70f)
                            lineTo(w * 0.16f, h * 0.36f)
                            lineTo(w * 0.34f, h * 0.50f)
                            lineTo(w * 0.50f, h * 0.24f)
                            lineTo(w * 0.66f, h * 0.50f)
                            lineTo(w * 0.84f, h * 0.36f)
                            lineTo(w * 0.80f, h * 0.70f)
                            close()
                        }
                        drawPath(
                            path = crownPath,
                            brush = Brush.verticalGradient(
                                colors = listOf(Color(0xFFFFF099), SyamsGold, Color(0xFFD97706))
                            )
                        )
                        drawPath(
                            path = crownPath,
                            color = Color.White.copy(alpha = 0.9f),
                            style = Stroke(
                                width = w * 0.035f,
                                join = StrokeJoin.Round
                            )
                        )
                        // Crown band & jewels
                        drawRoundRect(
                            color = Color(0xFFB45309),
                            topLeft = Offset(w * 0.20f, h * 0.65f),
                            size = Size(w * 0.60f, h * 0.09f),
                            cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
                        )
                        drawCircle(color = JuminoPink, radius = w * 0.055f, center = Offset(w * 0.50f, h * 0.57f))
                        drawCircle(color = AeroBlue, radius = w * 0.04f, center = Offset(w * 0.33f, h * 0.60f))
                        drawCircle(color = CloverGreen, radius = w * 0.04f, center = Offset(w * 0.67f, h * 0.60f))
                        // Top orbs
                        drawCircle(color = Color.White, radius = w * 0.045f, center = Offset(w * 0.50f, h * 0.22f))
                        drawCircle(color = Color.White, radius = w * 0.035f, center = Offset(w * 0.16f, h * 0.34f))
                        drawCircle(color = Color.White, radius = w * 0.035f, center = Offset(w * 0.84f, h * 0.34f))
                    }

                    ProfileAvatarPreset.GELEMBUNG -> {
                        val bubbles = listOf(
                            Triple(Offset(w * 0.42f, h * 0.44f), w * 0.26f, Color(0xFF93E5FF)),
                            Triple(Offset(w * 0.68f, h * 0.62f), w * 0.17f, JuminoPinkBright),
                            Triple(Offset(w * 0.28f, h * 0.72f), w * 0.13f, CloverMint),
                            Triple(Offset(w * 0.72f, h * 0.28f), w * 0.10f, Color.White)
                        )
                        bubbles.forEach { (center, radius, tint) ->
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        Color.White.copy(alpha = 0.20f),
                                        tint.copy(alpha = 0.35f),
                                        Color.White.copy(alpha = 0.72f)
                                    ),
                                    center = Offset(center.x - radius * 0.2f, center.y - radius * 0.2f),
                                    radius = radius
                                ),
                                radius = radius,
                                center = center
                            )
                            drawCircle(
                                color = Color.White.copy(alpha = 0.85f),
                                radius = radius,
                                center = center,
                                style = Stroke(width = w * 0.025f)
                            )
                            drawCircle(
                                color = Color.White.copy(alpha = 0.90f),
                                radius = radius * 0.24f,
                                center = Offset(center.x - radius * 0.35f, center.y - radius * 0.35f)
                            )
                        }
                    }

                    ProfileAvatarPreset.DAUN_SEMANGGI -> {
                        // Stem
                        drawLine(
                            color = CloverDeep,
                            start = Offset(w * 0.50f, h * 0.56f),
                            end = Offset(w * 0.56f, h * 0.84f),
                            strokeWidth = w * 0.055f,
                            cap = StrokeCap.Round
                        )
                        val leafOffsets = listOf(
                            Offset(w * 0.36f, h * 0.36f),
                            Offset(w * 0.64f, h * 0.36f),
                            Offset(w * 0.36f, h * 0.62f),
                            Offset(w * 0.64f, h * 0.62f)
                        )
                        leafOffsets.forEachIndexed { idx, c ->
                            val r = w * 0.175f
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = if (idx % 2 == 0) {
                                        listOf(CloverMint, CloverGreen, CloverDeep)
                                    } else {
                                        listOf(Color(0xFFB7FFD8), CloverGreen, CloverDeep)
                                    },
                                    center = Offset(c.x - r * 0.2f, c.y - r * 0.2f),
                                    radius = r * 1.15f
                                ),
                                radius = r,
                                center = c
                            )
                            drawCircle(
                                color = Color.White.copy(alpha = 0.72f),
                                radius = r,
                                center = c,
                                style = Stroke(width = w * 0.022f)
                            )
                        }
                        // Center lucky heart-sparkle dot
                        drawCircle(color = JuminoPinkBright, radius = w * 0.075f, center = Offset(w * 0.50f, h * 0.49f))
                        drawCircle(color = Color.White, radius = w * 0.035f, center = Offset(w * 0.49f, h * 0.48f))
                    }

                    ProfileAvatarPreset.SMISKI -> {
                        val smiskiGlow = Color(0xFFCCF96E)
                        val smiskiShade = Color(0xFFA2DF44)
                        val smiskiEye = Color(0xFF1A3A24)
                        // Outer glow aura
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    smiskiGlow.copy(alpha = 0.55f),
                                    Color.Transparent
                                ),
                                center = Offset(w * 0.50f, h * 0.55f),
                                radius = w * 0.44f
                            ),
                            radius = w * 0.44f,
                            center = Offset(w * 0.50f, h * 0.55f)
                        )
                        // Cute torso
                        drawOval(
                            brush = Brush.verticalGradient(listOf(smiskiGlow, smiskiShade)),
                            topLeft = Offset(w * 0.30f, h * 0.52f),
                            size = Size(w * 0.40f, h * 0.42f)
                        )
                        // Peeking little arms
                        drawOval(
                            color = smiskiGlow,
                            topLeft = Offset(w * 0.21f, h * 0.54f),
                            size = Size(w * 0.14f, h * 0.20f)
                        )
                        drawOval(
                            color = smiskiGlow,
                            topLeft = Offset(w * 0.65f, h * 0.54f),
                            size = Size(w * 0.14f, h * 0.20f)
                        )
                        // Cute round head
                        drawCircle(
                            brush = Brush.verticalGradient(listOf(Color(0xFFE4FF9E), smiskiGlow)),
                            radius = w * 0.21f,
                            center = Offset(w * 0.50f, h * 0.39f)
                        )
                        // Little sprout/top highlight
                        drawCircle(
                            color = Color.White.copy(alpha = 0.65f),
                            radius = w * 0.055f,
                            center = Offset(w * 0.42f, h * 0.29f)
                        )
                        // Dot eyes & sweet smile
                        drawCircle(color = smiskiEye, radius = w * 0.028f, center = Offset(w * 0.43f, h * 0.40f))
                        drawCircle(color = smiskiEye, radius = w * 0.028f, center = Offset(w * 0.57f, h * 0.40f))
                        drawCircle(
                            color = JuminoPinkBright.copy(alpha = 0.65f),
                            radius = w * 0.032f,
                            center = Offset(w * 0.37f, h * 0.44f)
                        )
                        drawCircle(
                            color = JuminoPinkBright.copy(alpha = 0.65f),
                            radius = w * 0.032f,
                            center = Offset(w * 0.63f, h * 0.44f)
                        )
                        // Starlight dots
                        drawCircle(color = Color.White, radius = w * 0.025f, center = Offset(w * 0.22f, h * 0.26f))
                        drawCircle(color = Color.White, radius = w * 0.02f, center = Offset(w * 0.78f, h * 0.30f))
                    }

                    ProfileAvatarPreset.DEFAULT_KETUA,
                    ProfileAvatarPreset.CUSTOM_PHOTO -> Unit
                }

                // Universal glossy Frutiger Aero dome highlight
                drawOval(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color.White.copy(alpha = 0.55f), Color.Transparent)
                    ),
                    topLeft = Offset(w * 0.14f, h * 0.05f),
                    size = Size(w * 0.72f, h * 0.34f)
                )
            }

            if (activePreset == ProfileAvatarPreset.DEFAULT_KETUA) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "👑", fontSize = (size.value * 0.34f).sp)
                    Text(text = "🍀💗", fontSize = (size.value * 0.22f).sp)
                }
            } else if (activePreset == ProfileAvatarPreset.DRONE_TIKAR) {
                Text(
                    text = "🚁",
                    fontSize = (size.value * 0.26f).sp,
                    modifier = Modifier.padding(bottom = (size.value * 0.20f).dp)
                )
            }
        }

        if (onClick != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size((size.value * 0.32f).coerceIn(20f, 28f).dp)
                    .clip(CircleShape)
                    .background(JuminoPink)
                    .border(2.dp, Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.PhotoCamera,
                    contentDescription = "Ganti Foto Profil Khusus",
                    tint = Color.White,
                    modifier = Modifier.size((size.value * 0.18f).coerceIn(12f, 16f).dp)
                )
            }
        }
    }
}

@Composable
fun DroneTikarMascotAvatar(
    size: Dp = 56.dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(AeroSky, CloverMint, JuminoPinkBright)
                )
            )
            .border(2.5.dp, Color.White, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            // Glossy Frutiger Aero highlight
            drawOval(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.White.copy(alpha = 0.7f), Color.Transparent)
                ),
                topLeft = Offset(w * 0.14f, h * 0.08f),
                size = Size(w * 0.72f, h * 0.36f)
            )
            // Mini flying tikar body
            drawRoundRect(
                brush = Brush.horizontalGradient(listOf(JuminoPinkSoft, CloverSoft)),
                topLeft = Offset(w * 0.22f, h * 0.56f),
                size = Size(w * 0.56f, h * 0.22f),
                cornerRadius = CornerRadius(12f, 12f)
            )
            // Rotor glow dots
            drawCircle(color = Color.White, radius = w * 0.07f, center = Offset(w * 0.24f, h * 0.38f))
            drawCircle(color = Color.White, radius = w * 0.07f, center = Offset(w * 0.76f, h * 0.38f))
        }
        Text(text = "🚁", fontSize = (size.value * 0.42f).sp)
    }
}

@Composable
fun BrioRgbShowcaseVisual(
    rgbIndex: Int,
    modifier: Modifier = Modifier
) {
    val rgbGlow = when (rgbIndex) {
        0 -> listOf(JuminoPinkBright, JuminoPink)
        1 -> listOf(CloverMint, CloverGreen)
        2 -> listOf(AeroSky, AeroBlue)
        else -> listOf(JuminoPinkBright, SyamsGold, CloverMint, AeroSky)
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(126.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFF0F172A), Color(0xFF1E293B))
                )
            )
            .border(2.dp, Brush.horizontalGradient(rgbGlow), RoundedCornerShape(20.dp)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            drawOval(
                brush = Brush.horizontalGradient(rgbGlow.map { it.copy(alpha = 0.55f) }),
                topLeft = Offset(w * 0.16f, h * 0.72f),
                size = Size(w * 0.68f, h * 0.18f)
            )

            val carBody = Path().apply {
                moveTo(w * 0.22f, h * 0.70f)
                lineTo(w * 0.22f, h * 0.52f)
                lineTo(w * 0.34f, h * 0.32f)
                lineTo(w * 0.64f, h * 0.32f)
                lineTo(w * 0.77f, h * 0.50f)
                lineTo(w * 0.80f, h * 0.68f)
                close()
            }
            drawPath(
                path = carBody,
                brush = Brush.linearGradient(listOf(JuminoPinkSoft, Color.White, AeroAqua))
            )
            drawPath(
                path = carBody,
                brush = Brush.horizontalGradient(rgbGlow),
                style = Stroke(width = 3.5f)
            )

            drawRoundRect(
                color = AeroBlue.copy(alpha = 0.75f),
                topLeft = Offset(w * 0.36f, h * 0.36f),
                size = Size(w * 0.26f, h * 0.15f),
                cornerRadius = CornerRadius(10f, 10f)
            )

            drawCircle(
                brush = Brush.radialGradient(listOf(Color.White, rgbGlow.first())),
                radius = 12f,
                center = Offset(w * 0.76f, h * 0.58f)
            )

            listOf(w * 0.33f, w * 0.68f).forEach { cx ->
                drawCircle(color = Color(0xFF0F172A), radius = 19f, center = Offset(cx, h * 0.71f))
                drawCircle(
                    brush = Brush.linearGradient(rgbGlow),
                    radius = 10f,
                    center = Offset(cx, h * 0.71f)
                )
            }
        }
        Text(
            text = "🌈 LCD RGB JUMINOCORE 👑",
            style = MaterialTheme.typography.labelMedium,
            color = Color.White,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(10.dp)
        )
    }
}

@Composable
fun DroneTikarRadarVisual(
    modeIndex: Int,
    modifier: Modifier = Modifier
) {
    val bgColors = when (modeIndex) {
        0 -> listOf(AeroSky, CloverSoft)
        1 -> listOf(Color(0xFF0369A1), Color(0xFF082F49))
        2 -> listOf(Color(0xFF1E1B4B), Color(0xFF312E81))
        else -> listOf(Color(0xFFFFFFFF), Color(0xFFF3E8FF))
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(110.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(Brush.linearGradient(bgColors))
            .border(1.5.dp, Color.White, RoundedCornerShape(20.dp)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            when (modeIndex) {
                0 -> {
                    listOf(0.20f, 0.40f, 0.60f, 0.80f).forEachIndexed { i, xFrac ->
                        val yPos = if (i % 2 == 0) h * 0.38f else h * 0.55f
                        drawRoundRect(
                            color = if (i % 2 == 0) JuminoPinkBright else CloverMint,
                            topLeft = Offset(w * xFrac - 24f, yPos),
                            size = Size(48f, 18f),
                            cornerRadius = CornerRadius(8f, 8f)
                        )
                    }
                }
                1 -> {
                    listOf(0.2f to 0.3f, 0.45f to 0.65f, 0.7f to 0.25f, 0.82f to 0.7f).forEach { (xf, yf) ->
                        drawCircle(
                            color = Color.White.copy(alpha = 0.45f),
                            radius = 14f,
                            center = Offset(w * xf, h * yf),
                            style = Stroke(width = 2.5f)
                        )
                    }
                }
                2 -> {
                    listOf(0.15f to 0.25f, 0.3f to 0.7f, 0.55f to 0.2f, 0.8f to 0.4f, 0.9f to 0.75f).forEach { (xf, yf) ->
                        drawCircle(color = Color(0xFFFDE047), radius = 4.5f, center = Offset(w * xf, h * yf))
                    }
                }
                else -> {
                    drawCircle(
                        brush = Brush.sweepGradient(listOf(JuminoPinkBright, CloverMint, AeroSky, JuminoPinkBright)),
                        radius = 34f,
                        center = Offset(w * 0.5f, h * 0.5f),
                        style = Stroke(width = 4f)
                    )
                }
            }
        }
        val centerEmoji = when (modeIndex) {
            0 -> "🚁🚁🚁🚁"
            1 -> "🌊🐠🫧 11 KM"
            2 -> "☁️ → 🌍 → 🚀🌌"
            else -> "🤍♾️✨"
        }
        Text(
            text = centerEmoji,
            style = MaterialTheme.typography.headlineSmall,
            color = if (modeIndex == 1 || modeIndex == 2) Color.White else AeroDeep
        )
    }
}
