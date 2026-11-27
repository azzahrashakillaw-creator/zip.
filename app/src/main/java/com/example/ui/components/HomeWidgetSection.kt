package com.example.ui.components

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.ui.theme.AeroBlue
import com.example.ui.theme.AeroDeep
import com.example.ui.theme.CloverDeep
import com.example.ui.theme.CloverGreen
import com.example.ui.theme.JuminoPink
import com.example.ui.theme.SyamsGold
import com.example.widget.ShakillaRichWidgetStore
import com.example.widget.ShakillaRichWidgetTheme
import com.example.widget.ShakillaWidgetPinHelper
import com.example.widget.ShakillaWidgetSize
import com.example.widget.ShakillaWidgetStyle
import kotlinx.coroutines.launch

@Composable
fun HomeWidgetSectionCard(
    onStatusMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var widgetPhotoVersion by remember {
        mutableLongStateOf(ShakillaRichWidgetStore.getCustomPhotoVersion(context))
    }
    var widgetPhotoBitmap by remember { mutableStateOf<ImageBitmap?>(null) }
    var widgetPhotoSource by remember {
        mutableStateOf(ShakillaRichWidgetStore.getCustomPhotoSource(context))
    }
    var refreshTrigger by remember { mutableIntStateOf(0) }

    LaunchedEffect(widgetPhotoVersion, refreshTrigger) {
        widgetPhotoBitmap = ShakillaRichWidgetStore.loadPreviewBitmapForCompose(context)?.asImageBitmap()
        widgetPhotoSource = ShakillaRichWidgetStore.getCustomPhotoSource(context)
    }

    val widgetGalleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                ShakillaRichWidgetStore.saveCustomPhotoFromUri(context, uri)
                    .onSuccess { msg ->
                        widgetPhotoVersion = ShakillaRichWidgetStore.getCustomPhotoVersion(context)
                        refreshTrigger++
                        onStatusMessage(msg)
                    }
                    .onFailure { err ->
                        onStatusMessage(err.localizedMessage ?: "Gagal memuat foto Galeri untuk widget.")
                    }
            }
        }
    }

    val widgetCameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bmp ->
        if (bmp != null) {
            scope.launch {
                ShakillaRichWidgetStore.saveCustomPhotoBitmap(context, bmp)
                    .onSuccess { msg ->
                        widgetPhotoVersion = ShakillaRichWidgetStore.getCustomPhotoVersion(context)
                        refreshTrigger++
                        onStatusMessage(msg)
                    }
                    .onFailure { err ->
                        onStatusMessage(err.localizedMessage ?: "Gagal menyimpan foto Kamera untuk widget.")
                    }
            }
        }
    }

    val widgetCameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            widgetCameraLauncher.launch(null)
        } else {
            onStatusMessage("Izin kamera ditolak. Kamu tetap bisa pilih foto widget dari Galeri!")
        }
    }

    GlossyAeroCard(
        accentColor = CloverGreen,
        modifier = modifier.testTag("home_widget_section_card")
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Filled.Widgets,
                contentDescription = "Widget Layar Utama Ketua Shakilla",
                tint = CloverGreen,
                modifier = Modifier.size(26.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "🧩 Widget Layar Utama Khusus",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.secondary
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Tekan tahan layar utama HP → pilih Widget → Ketua Shakilla! Tersedia 4 widget gambar (Smiski, Mahkota, Gelembung, Pelangi) dan 4 widget Medium (3×2) & Panjang (4×2):",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(10.dp))

        // 1. Widget Gambar 2x2 (Smiski, Mahkota, Gelembung, Pelangi)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            ShakillaWidgetStyle.entries.chunked(2).forEach { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    pair.forEach { style ->
                        val accent = when (style) {
                            ShakillaWidgetStyle.SMISKI -> CloverGreen
                            ShakillaWidgetStyle.MAHKOTA -> JuminoPink
                            ShakillaWidgetStyle.GELEMBUNG -> AeroBlue
                            ShakillaWidgetStyle.PELANGI -> MaterialTheme.colorScheme.primary
                        }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = style.artDrawableRes),
                                    contentDescription = "Preview Widget ${style.title}",
                                    modifier = Modifier.size(54.dp)
                                )
                                Text(
                                    text = "${style.emoji} ${style.title}",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Button(
                                    onClick = {
                                        val pinned = ShakillaWidgetPinHelper.requestPinWidget(context, style)
                                        if (pinned) {
                                            onStatusMessage("Widget ${style.title} ${style.emoji} siap dipasang di layar utama!")
                                        } else {
                                            onStatusMessage("Tekan tahan layar utama HP → pilih Widget → Ketua Shakilla → ${style.title} ${style.emoji}!")
                                        }
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = accent),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("pin_widget_${style.name.lowercase()}_button")
                                ) {
                                    Text(
                                        text = "Pasang 📌",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
        Spacer(modifier = Modifier.height(14.dp))

        // 2. Widget Medium (3x2) & Panjang (4x2): Drone Tikar, Mametchi, Hafalanku, Foto Kustom
        Text(
            text = "📏 Widget Medium (3×2) & Panjang (4×2)",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
            color = AeroDeep
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Pilih ukuran Medium (3×2) atau Panjang (4×2) untuk Drone Tikar, Mametchi, Hafalanku, dan Foto Kustom Kamera & Galeri:",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(10.dp))

        Column(
            modifier = Modifier.testTag("rich_widgets_medium_panjang_list"),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ShakillaRichWidgetTheme.entries.forEach { theme ->
                val accent = when (theme) {
                    ShakillaRichWidgetTheme.DRONE_TIKAR -> AeroBlue
                    ShakillaRichWidgetTheme.MAMETCHI -> SyamsGold
                    ShakillaRichWidgetTheme.HAFALANKU -> CloverGreen
                    ShakillaRichWidgetTheme.FOTO_KUSTOM -> JuminoPink
                }
                val isFotoKustom = theme == ShakillaRichWidgetTheme.FOTO_KUSTOM

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                    border = BorderStroke(1.2.dp, accent.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("rich_widget_card_${theme.name.lowercase()}")
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (isFotoKustom && widgetPhotoBitmap != null) {
                                Image(
                                    bitmap = widgetPhotoBitmap!!,
                                    contentDescription = "Preview Foto Kustom Widget",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(62.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .border(2.dp, JuminoPink, RoundedCornerShape(14.dp))
                                )
                            } else {
                                Image(
                                    painter = painterResource(id = theme.artDrawableRes),
                                    contentDescription = "Preview Widget ${theme.title}",
                                    modifier = Modifier
                                        .size(62.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${theme.emoji} ${theme.title}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (isFotoKustom && widgetPhotoSource.isNotBlank()) {
                                        "Foto aktif dari: $widgetPhotoSource • Siap dipasang!"
                                    } else {
                                        theme.shortDesc
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (isFotoKustom && widgetPhotoSource.isNotBlank()) {
                                        CloverDeep
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                            }
                        }

                        if (isFotoKustom) {
                            // Direct Kamera & Galeri photo controls for Foto Kustom widget
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = {
                                        widgetGalleryLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = AeroBlue),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("widget_foto_pick_gallery_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.PhotoLibrary,
                                        contentDescription = "Pilih Foto Widget dari Galeri",
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Di Galeri",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color.White
                                    )
                                }

                                Button(
                                    onClick = {
                                        val granted = ContextCompat.checkSelfPermission(
                                            context,
                                            Manifest.permission.CAMERA
                                        ) == PackageManager.PERMISSION_GRANTED
                                        if (granted) {
                                            widgetCameraLauncher.launch(null)
                                        } else {
                                            widgetCameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                                        }
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = CloverGreen),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("widget_foto_open_camera_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.CameraAlt,
                                        contentDescription = "Ambil Foto Widget dari Kamera",
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Kamera",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color.White
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        scope.launch {
                                            ShakillaRichWidgetStore.useProfileAvatarAsWidgetPhoto(context)
                                                .onSuccess { msg ->
                                                    widgetPhotoVersion = ShakillaRichWidgetStore.getCustomPhotoVersion(context)
                                                    refreshTrigger++
                                                    onStatusMessage(msg)
                                                }
                                                .onFailure { err ->
                                                    onStatusMessage(err.localizedMessage ?: "Belum ada foto profil tersimpan.")
                                                }
                                        }
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("widget_foto_use_profile_button")
                                ) {
                                    Text(
                                        text = "👑 Pakai Foto Profil",
                                        style = MaterialTheme.typography.labelMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                if (widgetPhotoBitmap != null) {
                                    OutlinedButton(
                                        onClick = {
                                            scope.launch {
                                                ShakillaRichWidgetStore.clearCustomPhoto(context)
                                                widgetPhotoVersion = ShakillaRichWidgetStore.getCustomPhotoVersion(context)
                                                refreshTrigger++
                                                onStatusMessage("Foto Kustom widget dikembalikan ke bingkai kamera default!")
                                            }
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("widget_foto_clear_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.DeleteOutline,
                                            contentDescription = "Hapus foto kustom widget",
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Reset", style = MaterialTheme.typography.labelMedium)
                                    }
                                }
                            }
                        }

                        // Pin buttons for BOTH Medium (3x2) and Panjang (4x2)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    val pinned = ShakillaRichWidgetStore.requestPinRichWidget(
                                        context,
                                        theme,
                                        ShakillaWidgetSize.MEDIUM
                                    )
                                    if (pinned) {
                                        onStatusMessage("Widget ${theme.title} (Medium 3×2) siap dipasang di layar utama!")
                                    } else {
                                        onStatusMessage("Tekan tahan layar utama HP → Widget → ${theme.title} (Medium) ${theme.emoji}!")
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = accent),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("pin_widget_${theme.name.lowercase()}_medium_button")
                            ) {
                                Text(
                                    text = "📌 Medium (3×2)",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (theme == ShakillaRichWidgetTheme.MAMETCHI) CloverDeep else Color.White,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Button(
                                onClick = {
                                    val pinned = ShakillaRichWidgetStore.requestPinRichWidget(
                                        context,
                                        theme,
                                        ShakillaWidgetSize.PANJANG
                                    )
                                    if (pinned) {
                                        onStatusMessage("Widget ${theme.title} (Panjang 4×2) siap dipasang di layar utama!")
                                    } else {
                                        onStatusMessage("Tekan tahan layar utama HP → Widget → ${theme.title} (Panjang) ${theme.emoji}!")
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = AeroDeep),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("pin_widget_${theme.name.lowercase()}_panjang_button")
                            ) {
                                Text(
                                    text = "📌 Panjang (4×2)",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
