package com.example.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.ShakillaData
import com.example.data.SurahItem
import com.example.ui.ShakillaUiState
import com.example.ui.components.GlossyAeroCard
import com.example.ui.theme.CloverGreen
import com.example.ui.theme.CloverMint
import com.example.ui.theme.CloverSoft
import com.example.ui.theme.JuminoPink
import com.example.ui.theme.JuminoPinkSoft
import com.example.ui.theme.SyamsGold
import com.example.ui.theme.SyamsSun

@Composable
fun HafalanScreen(
    uiState: ShakillaUiState,
    onToggleSurah: (Int) -> Unit
) {
    val totalCount = ShakillaData.surahList.size
    val masteredCount = uiState.masteredSurahs.size.coerceAtMost(totalCount)
    val progress = masteredCount.toFloat() / totalCount.toFloat()

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                GlossyAeroCard(accentColor = SyamsGold) {
                    Text(
                        text = "📖 HAFALAN KETUA: 25 SURAT FIX!!! 🎉🕌⛰️",
                        style = MaterialTheme.typography.titleLarge,
                        color = CloverGreen
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "An-Nas → Asy-Syams → Al-Fatihah → Al-Balad ⛰️ (25 Surat Fix! 💚👑)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    // Al-Balad 25 Surat Fix Spotlight
                    Surface(
                        color = SyamsSun,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "⛰️ UNLOCKED BARU!!! 25. Al-Balad (25 Surat Fix!) 🎉👑",
                                style = MaterialTheme.typography.titleMedium,
                                color = SyamsGold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "You Unlocked Al Balad!⛰️ 25 Surat Fix ✨📖",
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1E293B)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Plus Asy-Syams = MATAHARI! ☀️🌞✨ Bukan negeri! 🙅‍♀️❌🚫",
                                style = MaterialTheme.typography.labelLarge,
                                color = JuminoPink
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Checklist Murojaah Lancar ✨",
                            style = MaterialTheme.typography.labelLarge,
                            color = CloverGreen
                        )
                        Text(
                            text = "$masteredCount / $totalCount Surat ✅",
                            style = MaterialTheme.typography.labelLarge,
                            color = JuminoPink
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { progress },
                        color = CloverGreen,
                        trackColor = CloverSoft,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(50))
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Tap kartu surat di bawah buat tandain kalo abis murojaah ya! 🤲💚",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            items(ShakillaData.surahList, key = { it.number }) { surah ->
                val isMastered = uiState.masteredSurahs.contains(surah.number)
                SurahCard(
                    surah = surah,
                    isMastered = isMastered,
                    onClick = { onToggleSurah(surah.number) }
                )
            }
        }
    }
}

@Composable
private fun SurahCard(
    surah: SurahItem,
    isMastered: Boolean,
    onClick: () -> Unit
) {
    val accent = when {
        surah.isNew -> SyamsGold
        isMastered -> CloverGreen
        else -> JuminoPink
    }

    GlossyAeroCard(
        accentColor = accent,
        onClick = onClick,
        modifier = Modifier.testTag("surah_card_${surah.number}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            if (surah.isNew) listOf(SyamsGold, JuminoPink)
                            else listOf(CloverMint, CloverGreen)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "${surah.number}",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "${surah.name} ${surah.emoji}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (surah.isNew) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(color = JuminoPinkSoft, shape = RoundedCornerShape(8.dp)) {
                            Text(
                                text = "BARU! ✨",
                                style = MaterialTheme.typography.labelSmall,
                                color = JuminoPink,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Text(
                    text = surah.meaning,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (!surah.specialQuote.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = surah.specialQuote,
                        style = MaterialTheme.typography.labelMedium,
                        color = SyamsGold
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Icon(
                imageVector = if (isMastered) Icons.Filled.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                contentDescription = if (isMastered) "Udah lancar murojaah" else "Tandai udah murojaah",
                tint = if (isMastered) CloverGreen else JuminoPink,
                modifier = Modifier.size(28.dp)
            )
        }
    }
}
