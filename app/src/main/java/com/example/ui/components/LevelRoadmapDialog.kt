package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.shakillaLevelForNumber
import com.example.data.shakillaLevels1To15
import com.example.ui.theme.AeroBlue
import com.example.ui.theme.CloverGreen
import com.example.ui.theme.JuminoPink
import com.example.ui.theme.SyamsGold

@Composable
fun ShakillaLevelCard(
    levelNumber: Int,
    isVipMember: Boolean,
    onVipFastLevelUp: (Int) -> Unit,
    onOpenSettingsForVip: () -> Unit,
    onOpenRoadmap: () -> Unit,
    modifier: Modifier = Modifier
) {
    val current = shakillaLevelForNumber(levelNumber)
    val isMax = current.number >= 15
    val nextLevel = if (!isMax) shakillaLevelForNumber(current.number + 1) else null

    GlossyAeroCard(
        accentColor = if (isMax) SyamsGold else if (isVipMember) JuminoPink else CloverGreen,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(if (isMax) SyamsGold else if (isVipMember) JuminoPink else CloverGreen),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${current.number}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "🏆 Level ${current.number}/15: ${current.name} ${current.emoji}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = current.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        LinearProgressIndicator(
            progress = { (current.number / 15f).coerceIn(0f, 1f) },
            color = if (isMax) SyamsGold else JuminoPink,
            trackColor = AeroBlue.copy(alpha = 0.2f),
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(50))
        )

        Spacer(modifier = Modifier.height(8.dp))

        Surface(
            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = when {
                    isMax -> "🎉 Level 15 (Ketua) Tercapai! Puncak tertinggi 1–15 sudah aktif! 👑🏆"
                    isVipMember && nextLevel != null -> "⚡ MODE VIP CEPAT AKTIF! Ketuk tombol VIP di bawah buat naik level cepat (atau otomatis 1 hari +1): Next Lv.${nextLevel.number} (${nextLevel.name} ${nextLevel.emoji})"
                    nextLevel != null -> "⏳ Biasa: 1 Hari nambah +1 Level (1–15) • Besok: Lv.${nextLevel.number} (${nextLevel.name} ${nextLevel.emoji})"
                    else -> ""
                },
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (!isMax) {
            if (isVipMember) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { onVipFastLevelUp(1) },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = JuminoPink),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("vip_fast_level_up_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Bolt,
                            contentDescription = "VIP Naik Level Cepat",
                            tint = Color.White
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "VIP Naik Cepat (+1) 🚀",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White
                        )
                    }
                    Button(
                        onClick = { onVipFastLevelUp(15) },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SyamsGold),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("vip_max_level_button")
                    ) {
                        Text(
                            text = "Ke Lv.15 👑",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White
                        )
                    }
                }
            } else {
                OutlinedButton(
                    onClick = onOpenSettingsForVip,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("vip_level_promo_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Bolt,
                        contentDescription = "VIP Naik Cepat",
                        tint = JuminoPink
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Khusus VIP bisa Naik Level Cepat! Aktifkan VIP ⚡👑",
                        style = MaterialTheme.typography.labelMedium,
                        color = JuminoPink
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        Button(
            onClick = onOpenRoadmap,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isMax) SyamsGold else CloverGreen
            ),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("open_level_roadmap_button")
        ) {
            Icon(
                imageVector = Icons.Filled.EmojiEvents,
                contentDescription = "Lihat Level 1 sampai 15",
                tint = Color.White
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Lihat Semua Level (1–15) 🏆",
                style = MaterialTheme.typography.labelLarge,
                color = Color.White
            )
        }
    }
}

@Composable
fun LevelRoadmapDialog(
    currentLevelNumber: Int,
    isVipMember: Boolean,
    onVipFastLevelUp: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val clampedCurrent = currentLevelNumber.coerceIn(1, 15)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "🏆 Daftar Level 1–15 (1 Hari +1 Level)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.75f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (isVipMember) {
                            "👑 VIP AKTIF: Ketuk tombol Naik Cepat di bawah untuk langsung loncat naik level 1–15 kapan saja!"
                        } else {
                            "Setiap 1 hari bertambah +1 level dari Level 1 (Pemula) sampai Level 15 (Ketua)! Khusus VIP bisa naik level cepat ⚡"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(10.dp)
                    )
                }

                if (isVipMember && clampedCurrent < 15) {
                    Button(
                        onClick = { onVipFastLevelUp(1) },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = JuminoPink),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("dialog_vip_fast_level_up_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Bolt,
                            contentDescription = "VIP Naik Cepat",
                            tint = Color.White
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("⚡ VIP Naik Level Cepat (+1) 🚀", color = Color.White)
                    }
                }

                shakillaLevels1To15.forEach { lvl ->
                    val isCurrent = lvl.number == clampedCurrent
                    val isUnlocked = lvl.number <= clampedCurrent
                    val cardBg = when {
                        isCurrent -> MaterialTheme.colorScheme.primaryContainer
                        isUnlocked -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
                        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    }
                    val badgeColor = when {
                        isCurrent -> JuminoPink
                        isUnlocked -> CloverGreen
                        else -> MaterialTheme.colorScheme.outline
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(cardBg)
                            .then(
                                if (isCurrent) {
                                    Modifier.border(1.5.dp, JuminoPink, RoundedCornerShape(14.dp))
                                } else {
                                    Modifier
                                }
                            )
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                            .testTag("level_item_${lvl.number}"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(badgeColor),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${lvl.number}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${lvl.name} ${lvl.emoji}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = lvl.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            color = badgeColor,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = when {
                                    isCurrent -> "AKTIF"
                                    isUnlocked -> "✓"
                                    else -> "+${lvl.number - clampedCurrent}h"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("Tutup")
            }
        }
    )
}
