package com.example.ui.screens

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.data.AppScreenTheme
import com.example.data.LocalAppStrings
import com.example.data.ScreenViewLimitOption
import com.example.data.ShakillaData
import com.example.data.UserProfile
import com.example.data.shakillaLevelForNumber
import com.example.ui.ShakillaUiState
import com.example.ui.components.GlossyAeroCard
import com.example.ui.components.HomeWidgetSectionCard
import com.example.ui.components.KeselamatanPribadiSectionCard
import com.example.ui.components.KetuaCrownAvatar
import com.example.ui.components.LoginProviderKind
import com.example.ui.components.LoginProvidersSection
import com.example.ui.components.SleepLimitSectionCard
import com.example.ui.components.TentangHpShakillaDanIniCard
import com.example.ui.components.TheCloudDialog
import com.example.ui.components.TheCloudSectionCard
import com.example.ui.theme.AeroBlue
import com.example.ui.theme.AeroDeep
import com.example.ui.theme.AeroSky
import com.example.ui.theme.CloverDeep
import com.example.ui.theme.CloverGreen
import com.example.ui.theme.CloverMint
import com.example.ui.theme.JuminoPink
import com.example.ui.theme.JuminoPinkBright
import com.example.ui.theme.JuminoPinkSoft
import com.example.ui.theme.SyamsGold
import com.example.ui.theme.SyamsSun
import com.example.wallpaper.PhoneWallpaperVariant
import com.example.wallpaper.ShakillaWallpaperHelper
import com.example.wallpaper.WallpaperTarget
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

@Composable
fun SetelanScreen(
    uiState: ShakillaUiState,
    isSigningIn: Boolean,
    activeAuthProvider: LoginProviderKind?,
    hasNotificationPermission: Boolean,
    onRequestNotificationPermission: () -> Unit,
    onToggleAutoNotifications: (Boolean) -> Unit,
    onSendZhouNotification: () -> Unit,
    onSendFeedNadhiraNotification: () -> Unit,
    onSendAlBaladNotification: () -> Unit,
    onSendFeedShakillaNotification: () -> Unit,
    onSelectTheme: (AppScreenTheme) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onTopUpKetuapoins: (amount: Long, label: String) -> Unit,
    onActivateInfinityKetuapoins: () -> Unit,
    onActivateVip: (planLabel: String) -> Unit,
    onDeactivateVip: () -> Unit,
    onShowBanner: (String) -> Unit,
    onSignInWithGoogleClick: () -> Unit,
    onSignInWithAppleClick: () -> Unit,
    onSignInWithEmailClick: () -> Unit,
    onClearCustomEmailClick: () -> Unit,
    onLogoutClick: () -> Unit,
    onResetAppClick: () -> Unit,
    onSaveToCloud: suspend () -> Result<String>,
    onRestoreFromCloud: suspend () -> Result<String>,
    onExportTransferCode: suspend () -> String,
    onImportTransferCode: suspend (String) -> Result<String>,
    onUnlockJuminocoreTricks: () -> Unit,
    onActivateVipAndUnlockTricks: () -> Unit,
    onLockJuminocoreTricks: () -> Unit,
    onBoostVipLevelNow: () -> Unit,
    onClaimVipTrickBonus: () -> Unit,
    onOpenSurahTabFromTrick: () -> Unit,
    onOpenDroneTabFromTrick: () -> Unit,
    onToggleDroneMaskIdentity: (Boolean) -> Unit,
    onToggleDroneIncognitoChat: (Boolean) -> Unit,
    onToggleDroneSafeFormation: (Boolean) -> Unit,
    onToggleDroneExcludeCloud: (Boolean) -> Unit,
    onWipeAllDroneTraces: () -> Unit,
    sleepLimitNowMs: Long,
    onToggleSleepNight20: (Boolean) -> Unit,
    onToggleSleepNoon12: (Boolean) -> Unit,
    onSelectScreenViewLimit: (ScreenViewLimitOption) -> Unit,
    onRestartViewLimitTimer: () -> Unit,
    onPreviewSleepScreen: () -> Unit,
    customPhotoBitmap: ImageBitmap?,
    onAvatarClick: () -> Unit
) {
    val strings = LocalAppStrings.current
    var showLogoutDialog by remember { mutableStateOf(false) }
    var showResetAppDialog by remember { mutableStateOf(false) }
    var showTheCloudDialog by remember { mutableStateOf(false) }
    var showVipDialog by remember { mutableStateOf(false) }
    var activeWallpaperVariant by remember { mutableStateOf<PhoneWallpaperVariant?>(null) }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Section 1: Saldo Anda & ShakillaKetuapoins & KetuaShakillaVIP
            item {
                SaldoKetuapoinsCard(
                    uiState = uiState,
                    onTopUpKetuapoins = onTopUpKetuapoins,
                    onActivateInfinity = onActivateInfinityKetuapoins,
                    onOpenVipDialog = { showVipDialog = true }
                )
            }

            // Section 2: Login & Akun untuk Sinkronisasi / Pindah HP
            item {
                GlossyAeroCard(accentColor = CloverGreen) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        KetuaCrownAvatar(
                            size = 56.dp,
                            preset = uiState.profileAvatarPreset,
                            customPhotoBitmap = customPhotoBitmap,
                            onClick = onAvatarClick,
                            modifier = Modifier.testTag("setelan_profile_avatar_button")
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.settingsAccountTitle,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Text(
                                text = when {
                                    uiState.isSignedIn -> uiState.userDisplayName.ifBlank { "Ketua Shakilla" }
                                    uiState.userEmail.isNotBlank() -> "${uiState.userDisplayName} (Email Sendiri ✉️)"
                                    else -> strings.settingsGuestStatus
                                },
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (uiState.userEmail.isNotBlank()) {
                                Text(
                                    text = uiState.userEmail,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            val currentLevel = shakillaLevelForNumber(uiState.levelNumber)
                            Spacer(modifier = Modifier.height(4.dp))
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(
                                    text = "🏆 Lv.${currentLevel.number}/15: ${currentLevel.name} ${currentLevel.emoji}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    if (!uiState.isSignedIn) {
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.PhoneAndroid,
                                    contentDescription = "Mode Lokal / Email Sendiri",
                                    tint = MaterialTheme.colorScheme.secondary
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = if (uiState.userEmail.isNotBlank()) {
                                        "Aktif dengan Email Sendiri (${uiState.userEmail}). Kamu juga bisa lanjutkan dengan Google atau Apple untuk Cloud Sync!"
                                    } else {
                                        strings.settingsGuestDesc
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }

                        if (uiState.userEmail.isNotBlank()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            OutlinedButton(
                                onClick = onClearCustomEmailClick,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("clear_custom_email_button")
                            ) {
                                Text("Keluar dari Email Sendiri (${uiState.userEmail})")
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        LoginProvidersSection(
                            isSigningIn = isSigningIn,
                            activeProvider = activeAuthProvider,
                            onGoogleClick = onSignInWithGoogleClick,
                            onAppleClick = onSignInWithAppleClick,
                            onEmailClick = onSignInWithEmailClick
                        )
                    } else {
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CloudDone,
                                    contentDescription = "Cloud Sync Aktif",
                                    tint = MaterialTheme.colorScheme.secondary
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = strings.settingsCloudDesc,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Surface(
                            color = MaterialTheme.colorScheme.tertiaryContainer,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.PhoneAndroid,
                                    contentDescription = "Pindah HP",
                                    tint = MaterialTheme.colorScheme.tertiary
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "ID Akun: ${uiState.userId.take(12)}...",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Button(
                            onClick = { showLogoutDialog = true },
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.error
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("logout_account_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Logout,
                                contentDescription = "Logout Akun",
                                tint = Color.White
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = strings.settingsLogout,
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White
                            )
                        }
                    }
                }
            }

            // Section 2B: The Cloud (Pindah Data, Save Data, Deskripsi, Dev & Lokasi)
            item {
                TheCloudSectionCard(
                    uiState = uiState,
                    onOpenTheCloudDialog = { showTheCloudDialog = true }
                )
            }

            // Section 3: Ubah Bahasa (9 Bahasa)
            item {
                GlossyAeroCard(accentColor = AeroBlue) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Language,
                            contentDescription = strings.settingsLanguageTitle,
                            tint = MaterialTheme.colorScheme.tertiary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = strings.settingsLanguageTitle,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = strings.settingsLanguageDesc,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_localized_app_name_badge")
                    ) {
                        Text(
                            text = "👑 ${strings.appName} (${uiState.appLanguage.labelIndo})",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        AppLanguage.entries.chunked(2).forEach { rowLanguages ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                rowLanguages.forEach { lang ->
                                    LanguageOptionChip(
                                        language = lang,
                                        selected = uiState.appLanguage == lang,
                                        onClick = { onSelectLanguage(lang) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                if (rowLanguages.size == 1) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }

            // Section 3: Theme Switcher (Terang, Gelap, FrutigJuminocore)
            item {
                GlossyAeroCard(accentColor = JuminoPinkBright) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Palette,
                            contentDescription = strings.settingsThemeTitle,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = strings.settingsThemeTitle,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (uiState.isSignedIn) {
                            strings.settingsThemeDescCloud
                        } else {
                            strings.settingsThemeDescLocal
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        AppScreenTheme.entries.forEach { theme ->
                            val selected = uiState.screenTheme == theme
                            ThemeOptionRow(
                                theme = theme,
                                selected = selected,
                                onClick = { onSelectTheme(theme) }
                            )
                        }
                    }

                    if (uiState.screenTheme == AppScreenTheme.WALLPAPER_25_SURAT) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.92f),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("wallpaper_25_surat_preview_card")
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "📜 Wallpaper Aktif: 25 Surat & Squad 👑🚁💚🐣",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                Text(
                                    text = "👑 Ketua Shakilla • 🚁 Drone Tikar • 💚 Nadhira • 🐣 Zhou",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = ShakillaData.surahList.joinToString(" • ") {
                                        "${it.number}. ${it.name}"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = { activeWallpaperVariant = PhoneWallpaperVariant.SHAKILLA_NADHIRA_SURAT },
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AeroBlue),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                            .testTag("open_custom_phone_wallpaper_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Wallpaper,
                            contentDescription = "Wallpaper HP 1 Khusus",
                            tint = Color.White
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "📱 Wallpaper HP 1: Nadhira, Shakilla, Profil, 25 Surah, Drone Tikar & Mahkota 👑",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Button(
                        onClick = { activeWallpaperVariant = PhoneWallpaperVariant.TEMAN_SHAKILLA },
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CloverGreen),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                            .testTag("open_custom_phone_wallpaper_2_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Wallpaper,
                            contentDescription = "Wallpaper HP Kedua: Teman Shakilla",
                            tint = Color.White
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "📱 Wallpaper HP Kedua: Teman Shakilla (29 Kelas 2A & Squad) 👫✨",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))

                    Button(
                        onClick = { activeWallpaperVariant = PhoneWallpaperVariant.FRUTIGER_JUMI_SEMANGGI },
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = JuminoPink),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                            .testTag("open_custom_phone_wallpaper_3_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Wallpaper,
                            contentDescription = "Wallpaper HP Ke-3: Frutiger Jumi Daun Semanggi",
                            tint = Color.White
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "📱 Wallpaper HP Ke-3: Frutiger Jumi Daun Semanggi 🍀🫧🌸",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))

                    Button(
                        onClick = { activeWallpaperVariant = PhoneWallpaperVariant.NAMA_MOBILKU },
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AeroDeep),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                            .testTag("open_custom_phone_wallpaper_4_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Wallpaper,
                            contentDescription = "Wallpaper HP Ke-4: Nama-Nama Mobilku",
                            tint = Color.White
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "📱 Wallpaper HP Ke-4: Nama-Nama Mobilku (6 Sultan & 2 Mobil Lama) 🚗🌈",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White
                        )
                    }
                }
            }

            // Section 4: Notifikasi HP (Telur Zhou & Kasih Makan Nadhira)
            item {
                GlossyAeroCard(accentColor = JuminoPinkBright) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.NotificationsActive,
                            contentDescription = strings.settingsNotifTitle,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = strings.settingsNotifTitle,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = strings.settingsNotifDesc,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = strings.settingsNotifAutoLabel,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        Switch(
                            checked = uiState.autoFriendNotificationsEnabled,
                            onCheckedChange = onToggleAutoNotifications,
                            modifier = Modifier.testTag("toggle_auto_notifications_switch")
                        )
                    }

                    if (!hasNotificationPermission) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = onRequestNotificationPermission,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("request_notification_permission_button")
                        ) {
                            Text(strings.settingsNotifPermBtn)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = onSendZhouNotification,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("send_zhou_notif_button")
                    ) {
                        Text("🥚 Kirim Notif Telur Zhou!")
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = onSendFeedNadhiraNotification,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("send_nadhira_notif_button")
                    ) {
                        Text("🍣 Kirim Notif Kasih Makan Nadhira!")
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = onSendAlBaladNotification,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("send_al_balad_notif_button")
                    ) {
                        Text("⛰️ Kirim Notif Al Balad 25 Surat Fix!")
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = onSendFeedShakillaNotification,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("send_shakilla_hungry_notif_button")
                    ) {
                        Text("🍣🍎 Kirim Notif Ketua Shakilla Lapar!")
                    }
                }
            }

            // Section 5: Ranking AI & Perusahaan Sultan
            item {
                GlossyAeroCard(accentColor = AeroBlue) {
                    Text(
                        text = strings.settingsRankingTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.tertiary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    ShakillaData.aiRanking.forEach { rank ->
                        Text(
                            text = rank,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(vertical = 2.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "🏢 ${ShakillaData.COMPANY_FULL}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Quote FIX: ${ShakillaData.QUOTE_FIX}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }

            // Section 5B: Keselamatan dan Pribadi (Password Juminocore VIP Trik & Pecahan Privasi Drone Tikar)
            item {
                KeselamatanPribadiSectionCard(
                    uiState = uiState,
                    onUnlockJuminocoreTricks = onUnlockJuminocoreTricks,
                    onActivateVipAndUnlockTricks = onActivateVipAndUnlockTricks,
                    onLockJuminocoreTricks = onLockJuminocoreTricks,
                    onBoostVipLevelNow = onBoostVipLevelNow,
                    onClaimVipTrickBonus = onClaimVipTrickBonus,
                    onOpenSurahTab = onOpenSurahTabFromTrick,
                    onOpenDroneTab = onOpenDroneTabFromTrick,
                    onToggleDroneMaskIdentity = onToggleDroneMaskIdentity,
                    onToggleDroneIncognitoChat = onToggleDroneIncognitoChat,
                    onToggleDroneSafeFormation = onToggleDroneSafeFormation,
                    onToggleDroneExcludeCloud = onToggleDroneExcludeCloud,
                    onWipeAllDroneTraces = onWipeAllDroneTraces
                )
            }

            // Section 5C: Batas Waktu Tidur (20.00 Malam & 12.00 Siang) & Batas Lihat Layar
            item {
                SleepLimitSectionCard(
                    settings = uiState.sleepAndLimitSettings,
                    nowMs = sleepLimitNowMs,
                    onToggleNight20 = onToggleSleepNight20,
                    onToggleNoon12 = onToggleSleepNoon12,
                    onSelectViewLimit = onSelectScreenViewLimit,
                    onRestartViewLimitTimer = onRestartViewLimitTimer,
                    onPreviewSleepScreen = onPreviewSleepScreen
                )
            }

            // Section 6: Reset Ulang Aplikasi
            item {
                GlossyAeroCard(accentColor = MaterialTheme.colorScheme.error) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.RestartAlt,
                            contentDescription = "Reset Ulang Aplikasi",
                            tint = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "🔄 Reset Ulang Aplikasi",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Kembalikan semua setelan tema, bahasa, saldo Ketuapoins, VIP, pesanan toko, skor game, pesan teman Ani, dan sesi akun di HP ini seperti baru dibuka.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { showResetAppDialog = true },
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .testTag("reset_app_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.RestartAlt,
                            contentDescription = "Reset Ulang Aplikasi",
                            tint = Color.White
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Reset Ulang Aplikasi 🔄",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White
                        )
                    }
                }
            }

            // Section 6B: Widget Layar Utama Khusus (Smiski, Mahkota, Gelembung, Pelangi)
            item {
                HomeWidgetSectionCard(onStatusMessage = onShowBanner)
            }

            // Section 7 (Bawah): Tentang HP Shakilla & HP Ini
            item {
                TentangHpShakillaDanIniCard(
                    uiState = uiState,
                    onCopyDeviceInfo = onShowBanner
                )
            }
        }
    }

    if (showResetAppDialog) {
        AlertDialog(
            onDismissRequest = { showResetAppDialog = false },
            title = { Text("Reset Ulang Aplikasi? 🔄") },
            text = {
                Text(
                    "Semua data lokal (tema, bahasa, saldo Ketuapoins, status VIP, belanja toko, skor game, permintaan teman Ani, dan sesi login) akan direset ke awal dan kamu akan kembali ke layar Intro."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showResetAppDialog = false
                        onResetAppClick()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("confirm_reset_app_button")
                ) {
                    Text("Ya, Reset Ulang", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showResetAppDialog = false },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Batal")
                }
            }
        )
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Logout dari Akun? 🚪") },
            text = {
                Text("Datamu tetap aman di Cloud dan bisa dibuka lagi di HP mana pun dengan akun ini. Setelah logout, aplikasi kembali ke Mode Tanpa Login.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutDialog = false
                        onLogoutClick()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.testTag("confirm_logout_button")
                ) {
                    Text("Ya, Logout", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }

    if (showTheCloudDialog) {
        TheCloudDialog(
            uiState = uiState,
            onSaveToCloud = onSaveToCloud,
            onRestoreFromCloud = onRestoreFromCloud,
            onExportTransferCode = onExportTransferCode,
            onImportTransferCode = onImportTransferCode,
            onDismiss = { showTheCloudDialog = false }
        )
    }

    if (showVipDialog) {
        KetuaShakillaVipComparisonDialog(
            isAlreadyVip = uiState.isVipMember,
            activePlanLabel = uiState.vipPlanLabel,
            onJoinVip = { chosenPlan ->
                showVipDialog = false
                onActivateVip(chosenPlan)
            },
            onCancelVip = {
                showVipDialog = false
                onDeactivateVip()
            },
            onDismiss = { showVipDialog = false }
        )
    }

    activeWallpaperVariant?.let { initialVariant ->
        CustomPhoneWallpaperDialog(
            profile = uiState.profile,
            initialVariant = initialVariant,
            onApplyThemeToo = {
                onSelectTheme(AppScreenTheme.WALLPAPER_25_SURAT)
            },
            onWallpaperResult = { message ->
                activeWallpaperVariant = null
                onShowBanner(message)
            },
            onDismiss = { activeWallpaperVariant = null }
        )
    }
}

@Composable
private fun CustomPhoneWallpaperDialog(
    profile: UserProfile,
    initialVariant: PhoneWallpaperVariant,
    onApplyThemeToo: () -> Unit,
    onWallpaperResult: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var selectedVariant by remember(initialVariant) { mutableStateOf(initialVariant) }
    var previewBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var selectedTarget by remember { mutableStateOf(WallpaperTarget.BOTH) }
    var isApplying by remember { mutableStateOf(false) }

    LaunchedEffect(profile, selectedVariant) {
        previewBitmap = null
        previewBitmap = ShakillaWallpaperHelper.generateWallpaperBitmap(profile, selectedVariant)
    }

    AlertDialog(
        onDismissRequest = { if (!isApplying) onDismiss() },
        title = {
            Text(
                text = when (selectedVariant) {
                    PhoneWallpaperVariant.SHAKILLA_NADHIRA_SURAT -> "📱 Wallpaper HP Khusus Ketua Shakilla 👑"
                    PhoneWallpaperVariant.TEMAN_SHAKILLA -> "👫 Wallpaper Kedua: Teman Shakilla 👑"
                    PhoneWallpaperVariant.FRUTIGER_JUMI_SEMANGGI -> "🍀 Wallpaper Ke-3: Frutiger Jumi Daun Semanggi 🫧🌸"
                    PhoneWallpaperVariant.NAMA_MOBILKU -> "🚗 Wallpaper Ke-4: Nama-Nama Mobilku 👑🌈"
                },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PhoneWallpaperVariant.entries.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            pair.forEach { variant ->
                                FilterChip(
                                    selected = selectedVariant == variant,
                                    onClick = { if (!isApplying) selectedVariant = variant },
                                    label = {
                                        Text(
                                            text = variant.shortLabel,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("wallpaper_variant_${variant.name.lowercase()}")
                                )
                            }
                            if (pair.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }

                Surface(
                    color = JuminoPinkSoft,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = when (selectedVariant) {
                            PhoneWallpaperVariant.SHAKILLA_NADHIRA_SURAT -> "Isi Wallpaper Pertama:\n" +
                                "👑 Mahkota Ketua Shakilla • 💚 Nadhira & Shakilla\n" +
                                "🪪 Profil Shakilla • 🚁 Drone Tikar • 📜 Urutan 25 Surah Fix!"
                            PhoneWallpaperVariant.TEMAN_SHAKILLA -> "Isi Wallpaper Kedua (Teman Shakilla):\n" +
                                "👑 Mahkota & Admin Shakilla × Memey • 💚 Nadhira • 🐣 Zhou\n" +
                                "👫 Lengkap 29 Teman Kelas 2A MI Nurul Islam + Mas Buni, Muna, Shofia & Onty Neng!"
                            PhoneWallpaperVariant.FRUTIGER_JUMI_SEMANGGI -> "Isi Wallpaper Ketiga (Frutiger Jumi Daun Semanggi):\n" +
                                "🍀 Daun Semanggi 4 Pink & Ijo pembawa hoki • 🫧 Bola Kaca Frutiger Aero\n" +
                                "🌸 Gelombang Sakura Juminocore • 📱 Samsung A05s Casing Semanggi 4!"
                            PhoneWallpaperVariant.NAMA_MOBILKU -> "Isi Wallpaper Ke-4 (Nama-Nama Mobilku):\n" +
                                "🌈 1. Honda Brio Satya 2023 Facelift LCD RGB (Punya Aku Sendiri!)\n" +
                                "🚗 2. Toyota Alphard • 3. Toyota NAV1 • 4. Mazda Biante • 5. Toyota Voxy • 6. Mitsubishi Pajero\n" +
                                "👋 Mobil Lama: Daihatsu Xenia SXL & Honda Mobilio Gen 2 (100% Jepang 🇯🇵)!"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = CloverDeep,
                        modifier = Modifier.padding(10.dp)
                    )
                }

                val bmp = previewBitmap
                if (bmp == null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.68f)
                            .aspectRatio(9f / 16f)
                            .clip(RoundedCornerShape(18.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                } else {
                    Image(
                        bitmap = bmp.asImageBitmap(),
                        contentDescription = selectedVariant.fullTitle,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth(0.72f)
                            .aspectRatio(9f / 16f)
                            .clip(RoundedCornerShape(18.dp))
                            .border(2.dp, JuminoPinkBright, RoundedCornerShape(18.dp))
                            .testTag("custom_wallpaper_preview_image")
                    )
                }

                Text(
                    text = "Pasang Wallpaper Di:",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.fillMaxWidth()
                )

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    WallpaperTarget.entries.forEach { target ->
                        FilterChip(
                            selected = selectedTarget == target,
                            onClick = { selectedTarget = target },
                            label = { Text(target.label) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("wallpaper_target_${target.name.lowercase()}")
                        )
                    }
                }

                OutlinedButton(
                    onClick = {
                        onApplyThemeToo()
                        onWallpaperResult("Tema Wallpaper 25 Surat & Squad juga diaktifkan di aplikasi! 📜👑")
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("apply_wallpaper_app_theme_button")
                ) {
                    Text("Pakai Juga Sebagai Tema Aplikasi ✨")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val bmp = previewBitmap ?: return@Button
                    if (!isApplying) {
                        isApplying = true
                        scope.launch {
                            val result = ShakillaWallpaperHelper.applyDeviceWallpaper(
                                context = context,
                                bitmap = bmp,
                                target = selectedTarget
                            )
                            isApplying = false
                            val msg = result.getOrElse { err ->
                                "Gagal pasang wallpaper HP: ${err.localizedMessage ?: "izin diblokir perangkat"}"
                            }
                            onWallpaperResult(msg)
                        }
                    }
                },
                enabled = previewBitmap != null && !isApplying,
                colors = ButtonDefaults.buttonColors(containerColor = CloverGreen),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("confirm_set_phone_wallpaper_button")
            ) {
                if (isApplying) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Memasang...", color = Color.White)
                } else {
                    Text("Pasang Jadi Wallpaper HP! 📱👑", color = Color.White)
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isApplying
            ) {
                Text("Tutup")
            }
        }
    )
}

@Composable
private fun SaldoKetuapoinsCard(
    uiState: ShakillaUiState,
    onTopUpKetuapoins: (amount: Long, label: String) -> Unit,
    onActivateInfinity: () -> Unit,
    onOpenVipDialog: () -> Unit
) {
    val balanceLabel = when {
        uiState.isInfinityKetuapoins -> "∞ Ketuapoins Infinity ♾️"
        uiState.sultanBalance == 0L -> "0"
        else -> NumberFormat.getNumberInstance(Locale("id", "ID")).format(uiState.sultanBalance) + " Ketuapoins"
    }
    val topUpOptions = listOf(
        "50 Ketuapoins" to 50L,
        "10rb Ketuapoins" to 10_000L,
        "900rb Ketuapoins" to 900_000L,
        "900jt Ketuapoins" to 900_000_000L
    )

    GlossyAeroCard(accentColor = SyamsGold) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(SyamsGold, JuminoPinkBright))),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.AccountBalanceWallet,
                    contentDescription = "Saldo Anda",
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Saldo Anda: $balanceLabel",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.testTag("settings_saldo_anda_text")
                )
                Text(
                    text = if (uiState.sultanBalance == 0L && !uiState.isInfinityKetuapoins) {
                        "Saldo Anda 0 • Isi lagi? 🪙✨"
                    } else {
                        "Isi lagi ShakillaKetuapoins kapan saja! 🪙✨"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "🪙 ShakillaKetuapoins — Pilih Isi Saldo:",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = CloverGreen
        )
        Spacer(modifier = Modifier.height(8.dp))

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            topUpOptions.chunked(2).forEach { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    pair.forEach { (label, amount) ->
                        OutlinedButton(
                            onClick = { onTopUpKetuapoins(amount, label) },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("topup_${amount}")
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = onActivateInfinity,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = AeroBlue),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("topup_ketuapoins_infinity")
        ) {
            Text(
                text = if (uiState.isInfinityKetuapoins) {
                    "♾️ Ketuapoins Infinity (SUDAH AKTIF!)"
                } else {
                    "♾️ Ketuapoins Infinity"
                },
                style = MaterialTheme.typography.labelLarge,
                color = Color.White
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (uiState.isVipMember) {
            Surface(
                color = SyamsSun,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
            ) {
                Text(
                    text = "✨ VIP AKTIF: ${uiState.vipPlanLabel} • Tanpa Habis Sehari-hari • Toko Gratis Beli!",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = CloverDeep,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
        }

        Button(
            onClick = onOpenVipDialog,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = JuminoPink),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("coba_ketua_shakilla_vip_button")
        ) {
            Icon(
                imageVector = Icons.Filled.WorkspacePremium,
                contentDescription = "KetuaShakillaVIP",
                tint = Color.White
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (uiState.isVipMember) {
                    "👑 KetuaShakillaVIP (${uiState.vipPlanLabel}) • Update Paket"
                } else {
                    "Mau gratis? Coba KetuaShakillaVIP sekarang! 👑"
                },
                style = MaterialTheme.typography.labelLarge,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private data class VipPlanOption(
    val id: String,
    val chipLabel: String,
    val planTitle: String
)

private val vipPlanOptions = listOf(
    VipPlanOption("trial_1_month", "1 Bulan (0rb)", "Uji Coba 0rb • 1 Bulan"),
    VipPlanOption("1_year_90rb", "1 Tahun (90rb)", "1 Tahun • Harga 90rb"),
    VipPlanOption("daily_100rb", "Sehari-hari 100rb", "Sehari-hari • 100rb"),
    VipPlanOption("vip_500rb", "VIP 500rb", "VIP Super • 500rb"),
    VipPlanOption("vip_700rb", "VIP 700rb", "VIP Sultan • 700rb"),
    VipPlanOption("vip_tanpa_habis", "Tanpa Habis ♾️", "VIP Tanpa Habis ♾️ • Sehari-hari")
)

@Composable
private fun KetuaShakillaVipComparisonDialog(
    isAlreadyVip: Boolean,
    activePlanLabel: String,
    onJoinVip: (planLabel: String) -> Unit,
    onCancelVip: () -> Unit,
    onDismiss: () -> Unit
) {
    var selectedPlan by remember {
        mutableStateOf(
            vipPlanOptions.firstOrNull { it.planTitle == activePlanLabel }?.planTitle
                ?: "VIP Tanpa Habis ♾️ • Sehari-hari"
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "👑 Bandingan Gratis vs KetuaShakillaVIP ✨",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Gratis Card
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "🆓 GRATIS (Biasa)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text("• Toko: Agak mahal", style = MaterialTheme.typography.bodyMedium)
                        Text("• Keyboard: Biasa", style = MaterialTheme.typography.bodyMedium)
                        Text("• Member: Belum member", style = MaterialTheme.typography.bodyMedium)
                        Text("• Harga: Gratis", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                    }
                }

                // VIP Card
                Surface(
                    color = JuminoPinkSoft,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(2.dp, JuminoPinkBright, RoundedCornerShape(16.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "👑 VIP — KetuaShakillaVIP (Update Tanpa Habis!) ✨",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = JuminoPink
                        )
                        Text("• Toko: Gratis beli (Tanpa Habis) 🛍️✨", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = CloverDeep)
                        Text("• Keyboard: SamKeyboard ⌨️⚡", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = CloverDeep)
                        Text("• Level 1–15: Khusus VIP bisa Naik Level CEPAT! ⚡🚀", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = CloverDeep)
                        Text("• Member: Gratis • Sehari-hari 👑", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = CloverDeep)
                        Text(
                            text = "• Harga: Uji coba 0rb mulai 1 bulan • 1 tahun (90rb) • Sehari-hari (100rb) • 500rb • 700rb • VIP Tanpa Habis ♾️!",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = JuminoPink
                        )
                    }
                }

                Text(
                    text = "Pilih Paket VIP (Sehari-hari / Tanpa Habis):",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    vipPlanOptions.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            pair.forEach { option ->
                                FilterChip(
                                    selected = selectedPlan == option.planTitle,
                                    onClick = { selectedPlan = option.planTitle },
                                    label = {
                                        Text(
                                            text = option.chipLabel,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("vip_plan_${option.id}")
                                )
                            }
                        }
                    }
                }

                if (isAlreadyVip) {
                    OutlinedButton(
                        onClick = onCancelVip,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                    ) {
                        Text("Kembali ke Mode Gratis")
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onJoinVip(selectedPlan) },
                colors = ButtonDefaults.buttonColors(containerColor = CloverGreen),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("join_vip_now_button")
            ) {
                Text("Join Sekarang ($selectedPlan) 👑", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Tutup")
            }
        }
    )
}

@Composable
private fun ThemeOptionRow(
    theme: AppScreenTheme,
    selected: Boolean,
    onClick: () -> Unit
) {
    val previewColors = when (theme) {
        AppScreenTheme.TERANG -> listOf(Color(0xFFFFFFFF), Color(0xFF38BDF8))
        AppScreenTheme.GELAP -> listOf(Color(0xFF0A1622), Color(0xFF1E3A5F))
        AppScreenTheme.FRUTIG_JUMINOCORE -> listOf(JuminoPinkBright, CloverMint, AeroSky)
        AppScreenTheme.WALLPAPER_25_SURAT -> listOf(JuminoPinkBright, SyamsGold, CloverMint, AeroSky)
    }
    val icon = when (theme) {
        AppScreenTheme.TERANG -> Icons.Filled.LightMode
        AppScreenTheme.GELAP -> Icons.Filled.DarkMode
        AppScreenTheme.FRUTIG_JUMINOCORE -> Icons.Filled.AutoAwesome
        AppScreenTheme.WALLPAPER_25_SURAT -> Icons.Filled.AutoStories
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                shape = RoundedCornerShape(18.dp)
            )
            .clickable(onClick = onClick)
            .minimumInteractiveComponentSize()
            .testTag("theme_option_${theme.name.lowercase()}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(previewColors))
                    .border(2.dp, Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = theme.label,
                    tint = if (theme == AppScreenTheme.TERANG) AeroBlue else Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${theme.label} ${theme.emoji}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = theme.subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (selected) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = "Tema aktif",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun LanguageOptionChip(
    language: AppLanguage,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (selected) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
        },
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.outline.copy(alpha = 0.38f)
                },
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onClick)
            .minimumInteractiveComponentSize()
            .testTag("language_option_${language.name.lowercase()}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = language.flag,
                style = MaterialTheme.typography.titleLarge
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = language.labelIndo,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = language.nativeLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (selected) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = "${language.labelIndo} aktif",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
