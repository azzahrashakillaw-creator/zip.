package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Password
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.ShakillaData
import com.example.ui.ShakillaUiState
import com.example.ui.theme.AeroBlue
import com.example.ui.theme.CloverDeep
import com.example.ui.theme.CloverGreen
import com.example.ui.theme.JuminoPink
import com.example.ui.theme.JuminoPinkBright
import com.example.ui.theme.JuminoPinkSoft
import com.example.ui.theme.SyamsGold
import com.example.ui.theme.SyamsSun

@Composable
fun KeselamatanPribadiSectionCard(
    uiState: ShakillaUiState,
    onUnlockJuminocoreTricks: () -> Unit,
    onActivateVipAndUnlockTricks: () -> Unit,
    onLockJuminocoreTricks: () -> Unit,
    onBoostVipLevelNow: () -> Unit,
    onClaimVipTrickBonus: () -> Unit,
    onOpenSurahTab: () -> Unit,
    onOpenDroneTab: () -> Unit,
    onToggleDroneMaskIdentity: (Boolean) -> Unit,
    onToggleDroneIncognitoChat: (Boolean) -> Unit,
    onToggleDroneSafeFormation: (Boolean) -> Unit,
    onToggleDroneExcludeCloud: (Boolean) -> Unit,
    onWipeAllDroneTraces: () -> Unit
) {
    var passwordInput by rememberSaveable { mutableStateOf("") }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    var passwordFeedback by rememberSaveable { mutableStateOf<String?>(null) }
    var pendingVipActivationForTricks by rememberSaveable { mutableStateOf(false) }
    var showWipeConfirmDialog by rememberSaveable { mutableStateOf(false) }

    val isVaultUnlocked = uiState.juminocoreTrickUnlocked && uiState.isVipMember
    val activePrivacyShards = listOf(
        uiState.dronePrivacyMaskIdentity,
        uiState.dronePrivacyIncognitoChat,
        uiState.dronePrivacySafeFormation,
        uiState.dronePrivacyExcludeCloud
    ).count { it }

    val submitPassword = {
        val clean = passwordInput.trim()
        if (clean.equals(ShakillaData.PASSWORD_SECRET, ignoreCase = true)) {
            passwordFeedback = null
            if (uiState.isVipMember) {
                pendingVipActivationForTricks = false
                passwordInput = ""
                onUnlockJuminocoreTricks()
            } else {
                pendingVipActivationForTricks = true
            }
        } else {
            pendingVipActivationForTricks = false
            passwordFeedback = "Password salah! Masukkan password rahasia 'juminocore' untuk VIP."
        }
    }

    GlossyAeroCard(accentColor = JuminoPink) {
        // Header
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(JuminoPink, AeroBlue))),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Security,
                    contentDescription = "Keselamatan dan Pribadi",
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "🛡️ Keselamatan dan Pribadi",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Password rahasia Juminocore VIP (buka trik) & 4 Pecahan Privasi Drone Tikar.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Bagian 1: Password Juminocore VIP Khusus Bisa Liat Trik
        Surface(
            color = if (isVaultUnlocked) JuminoPinkSoft else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(
                width = 1.5.dp,
                color = if (isVaultUnlocked) JuminoPinkBright else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("keselamatan_juminocore_vip_box")
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = if (isVaultUnlocked) Icons.Filled.LockOpen else Icons.Filled.Lock,
                            contentDescription = "Status Brankas Trik VIP",
                            tint = if (isVaultUnlocked) JuminoPink else MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "🔐 Password Juminocore VIP",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "VIP Khusus Bisa Liat Trik Rahasia Ketua!",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Surface(
                        color = if (uiState.isVipMember) SyamsSun else MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = if (uiState.isVipMember) "👑 VIP" else "🔒 Non-VIP",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = CloverDeep,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                if (!isVaultUnlocked) {
                    OutlinedTextField(
                        value = passwordInput,
                        onValueChange = {
                            passwordInput = it
                            passwordFeedback = null
                        },
                        label = { Text("Masukkan Password Juminocore VIP") },
                        placeholder = { Text("Ketik: juminocore") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Filled.Password,
                                contentDescription = "Input Password Juminocore"
                            )
                        },
                        trailingIcon = {
                            IconButton(
                                onClick = { passwordVisible = !passwordVisible },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("keselamatan_toggle_password_visibility")
                            ) {
                                Icon(
                                    imageVector = if (passwordVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                    contentDescription = if (passwordVisible) "Sembunyikan password" else "Lihat password"
                                )
                            }
                        },
                        singleLine = true,
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(onDone = { submitPassword() }),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("keselamatan_password_input")
                    )

                    if (passwordFeedback != null) {
                        Text(
                            text = passwordFeedback.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.testTag("keselamatan_password_error")
                        )
                    }

                    Button(
                        onClick = submitPassword,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = JuminoPink),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("keselamatan_unlock_trick_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LockOpen,
                            contentDescription = "Buka Trik VIP",
                            tint = Color.White
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Buka Trik Khusus Juminocore VIP 🔓",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White
                        )
                    }

                    AnimatedVisibility(visible = pendingVipActivationForTricks && !uiState.isVipMember) {
                        Surface(
                            color = SyamsSun,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.5.dp, SyamsGold),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("keselamatan_vip_gate_card")
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "✅ Password 'juminocore' benar! Karena ini khusus member KetuaShakillaVIP, aktifkan VIP dulu biar bisa langsung lihat semua Trik Rahasia:",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold,
                                    color = CloverDeep
                                )
                                Button(
                                    onClick = {
                                        pendingVipActivationForTricks = false
                                        passwordInput = ""
                                        onActivateVipAndUnlockTricks()
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = CloverGreen),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("keselamatan_activate_vip_unlock_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.WorkspacePremium,
                                        contentDescription = "Aktifkan VIP dan Buka Trik",
                                        tint = Color.White
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "👑 Aktifkan VIP Tanpa Habis & Lihat Trik!",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                } else {
                    // Vault Trik Rahasia Terbuka (VIP Khusus + Password "juminocore")
                    Surface(
                        color = Color.White.copy(alpha = 0.88f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("keselamatan_vip_tricks_unlocked_panel")
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = "Trik VIP Terbuka",
                                    tint = JuminoPink
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "✨ Kumpulan Trik Khusus Juminocore VIP:",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = JuminoPink
                                )
                            }

                            VipTrickItemCard(
                                badge = "TRIK 1 • LEVEL TURBO ⚡",
                                title = "Trik Naik Level 1–15 Cepat (Tanpa Tunggu 15 Hari)",
                                description = "Member VIP bisa langsung naik Level 1 (Pemula) → 15 (Ketua) kapan saja pakai tombol boost VIP!",
                                actionLabel = if (uiState.levelNumber >= 15) {
                                    "🏆 Level Maksimal 15/15 (Ketua)!"
                                } else {
                                    "⚡ Naik +1 Level Sekarang (Lv.${uiState.levelNumber})"
                                },
                                enabled = uiState.levelNumber < 15,
                                tag = "trick_fast_level_up_button",
                                onClick = onBoostVipLevelNow
                            )

                            VipTrickItemCard(
                                badge = "TRIK 2 • SULTAN INFINITY ♾️",
                                title = "Trik Toko Gratis & Bonus Ketuapoins Rahasia",
                                description = "Aktifkan Ketuapoins Infinity & VIP Tanpa Habis buat borong Drone Tikar + 25 Surat gratis, plus klaim bonus rahasia +500rb!",
                                actionLabel = "🎁 Klaim Bonus Trik +500rb Ketuapoins!",
                                enabled = true,
                                tag = "trick_claim_bonus_button",
                                onClick = onClaimVipTrickBonus
                            )

                            VipTrickItemCard(
                                badge = "TRIK 3 • HAFALAN 25 SURAT 📖",
                                title = "Trik Kode Hafalan Asy-Syams vs Al-Balad",
                                description = "Ingat selalu: Surat #23 Asy-Syams = Matahari ☀️ ('Wasy-syamsi wa duhaahaa'), sedangkan #25 Al-Balad = Negeri ⛰️!",
                                actionLabel = "📖 Cek 25 Surat & Wallpaper di Biodata",
                                enabled = true,
                                tag = "trick_open_surah_button",
                                onClick = onOpenSurahTab
                            )

                            VipTrickItemCard(
                                badge = "TRIK 4 • 4 PORTAL DRONE TIKAR 🚁",
                                title = "Trik Pecah 4 Tikar & Portal Putih Kosong",
                                description = "Di tab Drone Tikar, buka panel mode buat pindah ke 4 Tikar Terbang, Selam Palung Mariana -11 KM, Luar Angkasa 400+ KM, & Putih Kosong 🤍♾️✨!",
                                actionLabel = "🚁 Terbang ke Tab Drone Tikar",
                                enabled = true,
                                tag = "trick_open_drone_button",
                                onClick = onOpenDroneTab
                            )

                            VipTrickItemCard(
                                badge = "TRIK 5 • WALLPAPER & WIDGET RAHASIA 🌈",
                                title = "Trik Tahan Layar Utama + Wallpaper Semanggi & Mobilku",
                                description = "Tekan tahan layar utama HP untuk pasang widget gambar (Smiski, Mahkota, Gelembung, Pelangi), widget Medium & Panjang (Drone Tikar, Mametchi, Hafalanku, Foto Kustom Kamera & Galeri), serta 4 wallpaper HP custom di Setelan!",
                                actionLabel = null,
                                enabled = false,
                                tag = "trick_wallpaper_widget_info",
                                onClick = {}
                            )

                            OutlinedButton(
                                onClick = onLockJuminocoreTricks,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("keselamatan_lock_trick_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Lock,
                                    contentDescription = "Kunci Kembali Trik VIP"
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("🔒 Kunci Kembali Brankas Trik VIP")
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
        Spacer(modifier = Modifier.height(14.dp))

        // Bagian 2: Pecahan Privasi Drone Tikar (4 Pecahan Tikar)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("pecahan_privasi_drone_tikar_section"),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Filled.PrivacyTip,
                        contentDescription = "Pecahan Privasi Drone Tikar",
                        tint = AeroBlue
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "🚁 Pecahan Privasi Drone Tikar",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = AeroBlue
                        )
                        Text(
                            text = "Pecah perlindungan jadi 4 kontrol privasi Drone Tikar (Shakilla, Meta AI, Muna, Smiski Muna):",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Surface(
                    color = AeroBlue.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.testTag("drone_privacy_shards_count_badge")
                ) {
                    Text(
                        text = "🛡️ $activePrivacyShards/4 Aktif",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = AeroBlue,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            // Visual 4 Pecahan Tikar Status Strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                DronePrivacyChipIndicator(
                    label = "1. Samarkan",
                    active = uiState.dronePrivacyMaskIdentity,
                    modifier = Modifier.weight(1f)
                )
                DronePrivacyChipIndicator(
                    label = "2. Rahasia",
                    active = uiState.dronePrivacyIncognitoChat,
                    modifier = Modifier.weight(1f)
                )
                DronePrivacyChipIndicator(
                    label = "3. Aman 4x",
                    active = uiState.dronePrivacySafeFormation,
                    modifier = Modifier.weight(1f)
                )
                DronePrivacyChipIndicator(
                    label = "4. Pisah Cloud",
                    active = uiState.dronePrivacyExcludeCloud,
                    modifier = Modifier.weight(1f)
                )
            }

            DronePrivacyShardSwitchRow(
                icon = Icons.Filled.VisibilityOff,
                title = "Pecahan 1: Samarkan Nama & Alamat Base",
                subtitle = "Gunakan alias Kapten Juminocore dan sembunyikan alamat Jl. Cemara No 140 saat chat dengan AI Drone Tikar.",
                checked = uiState.dronePrivacyMaskIdentity,
                onCheckedChange = onToggleDroneMaskIdentity,
                accentColor = AeroBlue,
                testTag = "privacy_shard_mask_switch"
            )

            DronePrivacyShardSwitchRow(
                icon = Icons.Filled.Shield,
                title = "Pecahan 2: Mode Chat Rahasia (Tanpa Simpan)",
                subtitle = "Obrolan baru di tab Drone Tikar hanya tampil sementara di sesi ini dan tidak disimpan ke memori HP / Cloud.",
                checked = uiState.dronePrivacyIncognitoChat,
                onCheckedChange = onToggleDroneIncognitoChat,
                accentColor = JuminoPink,
                testTag = "privacy_shard_incognito_switch"
            )

            DronePrivacyShardSwitchRow(
                icon = Icons.Filled.Flight,
                title = "Pecahan 3: Kunci Formasi Aman 4 Tikar Terbang",
                subtitle = "Aktifkan filter ramah anak & lindungi data kru Drone Tikar (Shakilla, Meta AI, Muna, Smiski Muna).",
                checked = uiState.dronePrivacySafeFormation,
                onCheckedChange = onToggleDroneSafeFormation,
                accentColor = CloverGreen,
                testTag = "privacy_shard_safe_formation_switch"
            )

            DronePrivacyShardSwitchRow(
                icon = Icons.Filled.CloudOff,
                title = "Pecahan 4: Isolasi Chat dari Backup The Cloud",
                subtitle = "Saat aktif, riwayat chat Drone Tikar tidak akan ikut terekspor ke dalam Kode Pindahan The Cloud.",
                checked = uiState.dronePrivacyExcludeCloud,
                onCheckedChange = onToggleDroneExcludeCloud,
                accentColor = SyamsGold,
                testTag = "privacy_shard_exclude_cloud_switch"
            )

            OutlinedButton(
                onClick = { showWipeConfirmDialog = true },
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.65f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("privacy_wipe_drone_chats_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.CleaningServices,
                    contentDescription = "Hapus semua jejak chat Drone Tikar",
                    tint = MaterialTheme.colorScheme.error
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "🧹 Hapus Semua Jejak Chat Drone Tikar",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }

    if (showWipeConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showWipeConfirmDialog = false },
            title = { Text("Hapus Semua Jejak Drone Tikar? 🧹") },
            text = {
                Text("Semua riwayat obrolan Drone Tikar di HP ini (dan sesi chat rahasia) akan dihapus permanen demi privasimu.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showWipeConfirmDialog = false
                        onWipeAllDroneTraces()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("confirm_wipe_drone_chats_button")
                ) {
                    Text("Ya, Bersihkan", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showWipeConfirmDialog = false },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
private fun VipTrickItemCard(
    badge: String,
    title: String,
    description: String,
    actionLabel: String?,
    enabled: Boolean,
    tag: String,
    onClick: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, JuminoPinkBright.copy(alpha = 0.55f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Text(
                text = badge,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.ExtraBold,
                color = JuminoPink
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (actionLabel != null) {
                Button(
                    onClick = onClick,
                    enabled = enabled,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CloverGreen),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag(tag)
                ) {
                    Text(
                        text = actionLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun DronePrivacyChipIndicator(
    label: String,
    active: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        color = if (active) CloverGreen.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(
            width = 1.dp,
            color = if (active) CloverGreen else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
        ),
        modifier = modifier
    ) {
        Text(
            text = if (active) "✅ $label" else "⚪ $label",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = if (active) CloverDeep else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp)
        )
    }
}

@Composable
private fun DronePrivacyShardSwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    accentColor: Color,
    testTag: String
) {
    Surface(
        color = if (checked) accentColor.copy(alpha = 0.1f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(
            width = 1.dp,
            color = if (checked) accentColor.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = if (checked) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag(testTag)
            )
        }
    }
}
