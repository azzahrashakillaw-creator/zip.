package com.example.ui.components

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Build
import android.text.format.Formatter
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.data.LocalAppStrings
import com.example.ui.ShakillaUiState
import com.example.ui.theme.AeroBlue
import com.example.ui.theme.CloverGreen
import com.example.ui.theme.JuminoPink
import com.example.ui.theme.JuminoPinkSoft
import java.util.Locale

private data class CurrentPhoneInfo(
    val brandAndModel: String,
    val codeName: String,
    val androidVersionLabel: String,
    val screenResolutionLabel: String,
    val totalRamLabel: String,
    val batteryLabel: String,
    val isShakillaSamsungA05s: Boolean
)

private fun readCurrentPhoneInfo(context: Context): CurrentPhoneInfo {
    val rawManufacturer = Build.MANUFACTURER.orEmpty().trim()
    val manufacturer = rawManufacturer.replaceFirstChar {
        if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString()
    }.ifBlank { "Android" }
    val model = Build.MODEL.orEmpty().trim().ifBlank { "Perangkat Android" }
    val brand = Build.BRAND.orEmpty().trim().ifBlank { manufacturer }
    val device = Build.DEVICE.orEmpty().trim().ifBlank { "-" }

    val dm = context.resources.displayMetrics
    val screenLabel = "${dm.widthPixels} × ${dm.heightPixels} px (${dm.densityDpi} dpi)"

    val totalRam = try {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        if (am != null) {
            am.getMemoryInfo(memInfo)
            Formatter.formatShortFileSize(context, memInfo.totalMem)
        } else {
            "Tidak tersedia"
        }
    } catch (_: Exception) {
        "Tidak tersedia"
    }

    val batteryIntent = try {
        context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
    } catch (_: Exception) {
        null
    }
    val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
    val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
    val status = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
    val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
        status == BatteryManager.BATTERY_STATUS_FULL
    val batteryLabel = if (level >= 0 && scale > 0) {
        val pct = (level * 100) / scale
        if (isCharging) "$pct% ⚡ (Mengisi daya)" else "$pct% 🔋"
    } else {
        "Terhubung 🔋"
    }

    val isA05s = model.contains("A057", ignoreCase = true) ||
        model.contains("A05s", ignoreCase = true)

    return CurrentPhoneInfo(
        brandAndModel = "$manufacturer $model",
        codeName = "$brand • $device",
        androidVersionLabel = "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})",
        screenResolutionLabel = screenLabel,
        totalRamLabel = totalRam,
        batteryLabel = batteryLabel,
        isShakillaSamsungA05s = isA05s
    )
}

@Composable
fun TentangHpShakillaDanIniCard(
    uiState: ShakillaUiState,
    onCopyDeviceInfo: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    @Suppress("DEPRECATION")
    val clipboardManager = LocalClipboardManager.current
    val phoneInfo = remember(context) { readCurrentPhoneInfo(context) }

    GlossyAeroCard(
        accentColor = AeroBlue,
        modifier = modifier.testTag("tentang_hp_shakilla_ini_card")
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Filled.PhoneAndroid,
                contentDescription = "Tentang HP Shakilla dan HP Ini",
                tint = AeroBlue,
                modifier = Modifier.size(26.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "📱 Tentang HP Shakilla & HP Ini",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.tertiary
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Bagian 1: Tentang HP Shakilla
        Surface(
            color = JuminoPinkSoft.copy(alpha = 0.72f),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, JuminoPink.copy(alpha = 0.35f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "👑 Tentang HP Shakilla (Resmi Ketua)",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary
                )
                DeviceSpecRow(label = "HP Utama", value = "Samsung Galaxy A05s 📱✨ (Samsung Electronics 🇰🇷)")
                DeviceSpecRow(label = "Casing", value = "Semanggi 4 Pink & Ijo 🍀💚💗")
                DeviceSpecRow(label = "Keyboard", value = "SamKeyboard ANTI LEMOT ⌨️⚡🚀 (TIT TIT TIT!)")
                DeviceSpecRow(label = "Smartwatch", value = "Itel ISW-020 (IPS LCD 1.8\") ⌚✅")
                if (uiState.profile.bioDevice.isNotBlank()) {
                    DeviceSpecRow(label = "Di Biodata", value = uiState.profile.bioDevice)
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Bagian 2: Tentang HP Ini (Perangkat yang sedang dipakai)
        Surface(
            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.78f),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, CloverGreen.copy(alpha = 0.35f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Smartphone,
                        contentDescription = "Tentang HP Ini",
                        tint = CloverGreen,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "📲 Tentang HP Ini (Perangkat Sekarang)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = CloverGreen
                    )
                }
                DeviceSpecRow(label = "Model HP Ini", value = phoneInfo.brandAndModel)
                DeviceSpecRow(label = "Kode Board", value = phoneInfo.codeName)
                DeviceSpecRow(label = "Sistem OS", value = phoneInfo.androidVersionLabel)
                DeviceSpecRow(label = "Layar", value = phoneInfo.screenResolutionLabel)
                DeviceSpecRow(label = "Total RAM", value = phoneInfo.totalRamLabel)
                DeviceSpecRow(label = "Baterai", value = phoneInfo.batteryLabel)
                DeviceSpecRow(
                    label = "Versi App",
                    value = "${strings.appName} v ${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})"
                )
                Spacer(modifier = Modifier.height(4.dp))
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (phoneInfo.isShakillaSamsungA05s) {
                            "🎉 Keren! HP ini sama persis seperti Samsung A05s Ketua Shakilla!"
                        } else {
                            "✨ Berjalan mulus di ${phoneInfo.brandAndModel} — Mode Ketua Shakilla Siap!"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedButton(
            onClick = {
                val summary = buildString {
                    appendLine("📱 Tentang HP Shakilla:")
                    appendLine("- HP: Samsung Galaxy A05s (Samsung Electronics 🇰🇷)")
                    appendLine("- Casing: Semanggi 4 Pink & Ijo 🍀💚💗")
                    appendLine("- Keyboard: SamKeyboard ANTI LEMOT ⌨️⚡")
                    appendLine("- Jam: Itel ISW-020 (IPS LCD 1.8\") ⌚")
                    appendLine()
                    appendLine("📲 Tentang HP Ini:")
                    appendLine("- Model: ${phoneInfo.brandAndModel} (${phoneInfo.codeName})")
                    appendLine("- OS: ${phoneInfo.androidVersionLabel}")
                    appendLine("- Layar: ${phoneInfo.screenResolutionLabel}")
                    appendLine("- RAM: ${phoneInfo.totalRamLabel}")
                    appendLine("- Baterai: ${phoneInfo.batteryLabel}")
                    append("- App: ${strings.appName} v ${BuildConfig.VERSION_NAME}")
                }
                clipboardManager.setText(AnnotatedString(summary))
                onCopyDeviceInfo("Info HP Shakilla & HP Ini berhasil disalin! 📱📋")
            },
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, AeroBlue),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("copy_device_info_button")
        ) {
            Icon(
                imageVector = Icons.Filled.ContentCopy,
                contentDescription = "Salin Info HP Shakilla dan HP Ini",
                tint = AeroBlue
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Salin Info HP Shakilla & HP Ini 📋",
                color = AeroBlue,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun DeviceSpecRow(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = "$label:",
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(88.dp)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
    }
}
