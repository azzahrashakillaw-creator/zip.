package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.VerticalAlignTop
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.LocalAppStrings
import com.example.data.ShakillaData
import com.example.ui.ShakillaUiState
import com.example.ui.components.GlossyAeroCard
import com.example.ui.screens.games.ClimbNadhiraGame
import com.example.ui.screens.games.HideAndSeekArGame
import com.example.ui.screens.games.LayerCakeGame
import com.example.ui.theme.AeroBlue
import com.example.ui.theme.AeroSky
import com.example.ui.theme.CloverGreen
import com.example.ui.theme.CloverMint
import com.example.ui.theme.JuminoPink
import com.example.ui.theme.JuminoPinkBright

enum class MiniGameSelection {
    HUB,
    LAYER_CAKE,
    CLIMB_NADHIRA,
    HIDE_AND_SEEK_AR
}

@Composable
fun GamesScreen(
    uiState: ShakillaUiState,
    onRecordGameScore: (gameKey: String, score: Int) -> Unit
) {
    var activeGame by rememberSaveable { mutableStateOf(MiniGameSelection.HUB) }
    var showAr3dShowcase by remember { mutableStateOf(false) }

    if (activeGame != MiniGameSelection.HUB) {
        BackHandler {
            activeGame = MiniGameSelection.HUB
        }
    }

    when (activeGame) {
        MiniGameSelection.HUB -> {
            GamesHubContent(
                uiState = uiState,
                onSelectGame = { activeGame = it },
                onOpenAr3d = { showAr3dShowcase = true }
            )
        }
        MiniGameSelection.LAYER_CAKE -> {
            LayerCakeGame(
                bestScore = uiState.bestLayerCakeScore,
                onScoreRecorded = { score -> onRecordGameScore("layer_cake", score) },
                onBack = { activeGame = MiniGameSelection.HUB }
            )
        }
        MiniGameSelection.CLIMB_NADHIRA -> {
            ClimbNadhiraGame(
                bestScore = uiState.bestClimbNadhiraScore,
                onScoreRecorded = { score -> onRecordGameScore("climb_nadhira", score) },
                onBack = { activeGame = MiniGameSelection.HUB }
            )
        }
        MiniGameSelection.HIDE_AND_SEEK_AR -> {
            HideAndSeekArGame(
                bestScore = uiState.bestHideSeekScore,
                onScoreRecorded = { score -> onRecordGameScore("hide_seek_ar", score) },
                onBack = { activeGame = MiniGameSelection.HUB }
            )
        }
    }

    if (showAr3dShowcase) {
        val defaultItem = ShakillaData.tokoItems.firstOrNull {
            it.id == "wadah_mahkota_8th"
        } ?: ShakillaData.tokoItems.first()
        Ar3dShowcaseDialog(
            initialItem = defaultItem,
            uiState = uiState,
            onDismiss = { showAr3dShowcase = false }
        )
    }
}

@Composable
private fun GamesHubContent(
    uiState: ShakillaUiState,
    onSelectGame: (MiniGameSelection) -> Unit,
    onOpenAr3d: () -> Unit
) {
    val strings = LocalAppStrings.current
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                GlossyAeroCard(accentColor = JuminoPinkBright) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(JuminoPinkBright, AeroSky))),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.SportsEsports,
                                contentDescription = strings.gamesZoneTitle,
                                tint = Color.White,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.gamesZoneTitle,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = strings.gamesZoneSubtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            item {
                GameShowcaseCard(
                    title = "Layer Cake with Ketua Shakilla 🎂👑",
                    subtitle = "Tumpuk kue lapis rasa Matcha Clover, Stroberi Pink, & Bakpia setinggi langit! Jangan sampai jatuh!",
                    bestScore = uiState.bestLayerCakeScore,
                    icon = Icons.Filled.Cake,
                    gradientColors = listOf(JuminoPinkBright, JuminoPink),
                    accentColor = JuminoPink,
                    testTag = "play_layer_cake_button",
                    onPlay = { onSelectGame(MiniGameSelection.LAYER_CAKE) }
                )
            }

            item {
                GameShowcaseCard(
                    title = "Climb with Nadhira 💚👂✨",
                    subtitle = "Bantu Nadhira si tutup kuping tapi aman lompat memanjat platform semanggi & awan Frutiger Aero!",
                    bestScore = uiState.bestClimbNadhiraScore,
                    icon = Icons.Filled.VerticalAlignTop,
                    gradientColors = listOf(CloverMint, CloverGreen),
                    accentColor = CloverGreen,
                    testTag = "play_climb_nadhira_button",
                    onPlay = { onSelectGame(MiniGameSelection.CLIMB_NADHIRA) }
                )
            }

            item {
                GameShowcaseCard(
                    title = "Hide And Seek AR 📸🕵️‍♀️",
                    subtitle = "Pakai kamera & radar AR buat cari Ketua Shakilla, Memey, Aina, Nadhira, & Drone Tikar yang ngumpet di sekitarmu!",
                    bestScore = uiState.bestHideSeekScore,
                    icon = Icons.Filled.CameraAlt,
                    gradientColors = listOf(AeroSky, AeroBlue),
                    accentColor = AeroBlue,
                    testTag = "play_hide_seek_ar_button",
                    onPlay = { onSelectGame(MiniGameSelection.HIDE_AND_SEEK_AR) }
                )
            }

            item {
                GlossyAeroCard(accentColor = JuminoPink) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(Brush.linearGradient(listOf(JuminoPinkBright, CloverMint))),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ViewInAr,
                                contentDescription = "AR 3D Koleksi",
                                tint = Color.White,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "AR 3D Koleksi Shakilla 🧊👑",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = JuminoPink
                            )
                            Text(
                                text = "Putar 360° Wadah Mahkota 8th, Poster 25 Surah Fix, Wadah Drone Tikar, & Poster Teman lewat kamera AR!",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = onOpenAr3d,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = JuminoPink),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("games_open_ar_3d_button")
                    ) {
                        Icon(Icons.Filled.ViewInAr, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Buka AR 3D Sekarang! 🧊📸", color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
private fun GameShowcaseCard(
    title: String,
    subtitle: String,
    bestScore: Int,
    icon: ImageVector,
    gradientColors: List<Color>,
    accentColor: Color,
    testTag: String,
    onPlay: () -> Unit
) {
    val strings = LocalAppStrings.current
    GlossyAeroCard(accentColor = accentColor) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Brush.linearGradient(gradientColors)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = Color.White,
                    modifier = Modifier.size(30.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = accentColor
                )
                Spacer(modifier = Modifier.height(4.dp))
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.EmojiEvents,
                            contentDescription = strings.gamesBestScorePrefix,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${strings.gamesBestScorePrefix} $bestScore",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = onPlay,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = accentColor),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag(testTag)
        ) {
            Icon(
                imageVector = Icons.Filled.PlayArrow,
                contentDescription = "${strings.gamesPlayNow} $title",
                tint = Color.White
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = strings.gamesPlayNow,
                style = MaterialTheme.typography.labelLarge,
                color = Color.White
            )
        }
    }
}
