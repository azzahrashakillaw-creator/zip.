package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.OriginAnswer
import com.example.data.ShakillaData
import com.example.data.SultanCar
import com.example.ui.ShakillaUiState
import com.example.ui.components.BrioRgbShowcaseVisual
import com.example.ui.components.GlossyAeroCard
import com.example.ui.theme.AeroAqua
import com.example.ui.theme.AeroBlue
import com.example.ui.theme.AeroSky
import com.example.ui.theme.CloverGreen
import com.example.ui.theme.CloverSoft
import com.example.ui.theme.JuminoPink
import com.example.ui.theme.JuminoPinkBright
import com.example.ui.theme.JuminoPinkSoft
import com.example.ui.theme.SyamsSun

@Composable
fun GarasiAsalScreen(
    uiState: ShakillaUiState,
    onSelectBrioRgb: (Int) -> Unit
) {
    val rgbOptions = listOf(
        "Pink 💗",
        "Green 💚",
        "Blue 💙",
        "Rainbow 🌈"
    )

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Section 1: Tanya Jawab Perusahaan & Negara Asal!
            item {
                GlossyAeroCard(accentColor = AeroBlue) {
                    Text(
                        text = "JAWABAN SULTAN: ASAL KOLEKSI, HP, NEGARA FAV & MOBIL! 🌍🏭✨",
                        style = MaterialTheme.typography.titleLarge,
                        color = AeroBlue
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Nih bocoran lengkap dari mana aja barang-barang kece punya Ketua Shakilla berasal! Cekidot! 👇☘️💕",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            items(ShakillaData.originAnswers, key = { it.id }) { answer ->
                OriginAnswerCard(answer = answer)
            }

            // Section 2: Spotlight Honda Brio LCD RGB!
            item {
                Spacer(modifier = Modifier.height(4.dp))
                GlossyAeroCard(accentColor = JuminoPinkBright) {
                    Text(
                        text = "🚗 GARASI 6 MOBIL SULTAN 👑💸✨",
                        style = MaterialTheme.typography.titleLarge,
                        color = JuminoPink
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    BrioRgbShowcaseVisual(rgbIndex = uiState.selectedBrioRgbIndex)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Pilih Warna Lampu LCD RGB Honda Brio Satya 2023 Punyaku! 👇✨",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rgbOptions.forEachIndexed { idx, label ->
                            val isSelected = uiState.selectedBrioRgbIndex == idx
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (isSelected) JuminoPink else AeroAqua)
                                    .border(
                                        1.dp,
                                        if (isSelected) Color.White else AeroSky,
                                        RoundedCornerShape(14.dp)
                                    )
                                    .clickable { onSelectBrioRgb(idx) }
                                    .minimumInteractiveComponentSize()
                                    .padding(vertical = 10.dp, horizontal = 4.dp)
                                    .testTag("brio_rgb_option_$idx"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isSelected) Color.White else AeroBlue
                                )
                            }
                        }
                    }
                }
            }

            items(ShakillaData.sultanCars, key = { it.id }) { car ->
                SultanCarCard(car = car)
            }
        }
    }
}

@Composable
private fun OriginAnswerCard(answer: OriginAnswer) {
    GlossyAeroCard(accentColor = CloverGreen) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${answer.emoji} ${answer.question}",
                style = MaterialTheme.typography.titleMedium,
                color = JuminoPink,
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Surface(color = CloverSoft, shape = RoundedCornerShape(10.dp)) {
                Text(
                    text = "🏢 ${answer.companyName}",
                    style = MaterialTheme.typography.labelMedium,
                    color = CloverGreen,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
            Surface(color = JuminoPinkSoft, shape = RoundedCornerShape(10.dp)) {
                Text(
                    text = answer.originCountryFlag,
                    style = MaterialTheme.typography.labelMedium,
                    color = JuminoPink,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = answer.shortAnswer,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = answer.detailAnswer,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun SultanCarCard(car: SultanCar) {
    val accent = when {
        car.isMine -> JuminoPink
        car.isOldCar -> AeroBlue
        else -> CloverGreen
    }
    GlossyAeroCard(accentColor = accent) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = car.emoji, style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = car.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = car.badge,
                    style = MaterialTheme.typography.labelMedium,
                    color = accent
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Surface(
                color = if (car.isMine) SyamsSun else AeroAqua,
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(
                    text = "🏭 ${car.company}",
                    style = MaterialTheme.typography.labelSmall,
                    color = AeroBlue,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
            Surface(
                color = CloverSoft,
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(
                    text = "Asal: ${car.country}",
                    style = MaterialTheme.typography.labelSmall,
                    color = CloverGreen,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = car.funNote,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
