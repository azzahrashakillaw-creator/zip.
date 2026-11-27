package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.media.MediaPlayer
import android.net.Uri
import android.view.SurfaceHolder
import android.view.SurfaceView
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import com.example.data.MusicPaymentTier
import com.example.data.MusicVisualStyle
import com.example.data.PreferencesRepository
import com.example.data.ShakillaMusicCatalog
import com.example.data.ShakillaSong
import com.example.ui.ShakillaUiState
import com.example.ui.components.GlossyAeroCard
import com.example.ui.theme.AeroAqua
import com.example.ui.theme.AeroBlue
import com.example.ui.theme.AeroDeep
import com.example.ui.theme.AeroSky
import com.example.ui.theme.CloverGreen
import com.example.ui.theme.CloverMint
import com.example.ui.theme.CloverSoft
import com.example.ui.theme.JuminoPink
import com.example.ui.theme.JuminoPinkBright
import com.example.ui.theme.JuminoPinkDeep
import com.example.ui.theme.JuminoPinkSoft
import com.example.ui.theme.SyamsGold
import com.example.ui.theme.SyamsSun
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

@Composable
fun MusikScreen(
    uiState: ShakillaUiState,
    onSaveCoverFromGallery: suspend (Uri) -> Result<String>,
    onSaveCoverFromCamera: suspend (Bitmap) -> Result<String>,
    onCreateSong: suspend (
        title: String,
        coverPath: String?,
        durationLabel: String,
        durationSeconds: Int,
        language: String,
        category: String,
        agency: String,
        company: String,
        lyrics: String,
        paymentTier: MusicPaymentTier
    ) -> PreferencesRepository.CreateSongResult,
    onDeleteCustomSong: (String) -> Unit,
    onOpenSettingsForVip: () -> Unit,
    onShowBanner: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val allSongs = remember(uiState.customSongs) {
        uiState.customSongs + ShakillaMusicCatalog.builtInSongs
    }
    var selectedCategory by rememberSaveable { mutableStateOf("Semua") }
    val categories = remember(allSongs) {
        listOf("Semua") + allSongs.map { it.category }.distinct()
    }
    val filteredSongs = remember(allSongs, selectedCategory) {
        if (selectedCategory == "Semua") allSongs
        else allSongs.filter { it.category.equals(selectedCategory, ignoreCase = true) }
    }

    var currentSongId by rememberSaveable {
        mutableStateOf(ShakillaMusicCatalog.builtInSongs.first().id)
    }
    val currentSong = remember(allSongs, currentSongId) {
        allSongs.firstOrNull { it.id == currentSongId } ?: allSongs.first()
    }

    var isPlaying by remember { mutableStateOf(false) }
    var currentPositionSec by remember { mutableIntStateOf(0) }
    var totalDurationSec by remember(currentSong.id) {
        mutableIntStateOf(currentSong.durationSeconds.coerceAtLeast(15))
    }
    var showVideoSurface by rememberSaveable { mutableStateOf(false) }
    var showLyricsPanel by rememberSaveable { mutableStateOf(true) }
    var showCreateSongDialog by rememberSaveable { mutableStateOf(false) }

    var mediaPlayer by remember { mutableStateOf<MediaPlayer?>(null) }

    val playSongById: (ShakillaSong, Boolean) -> Unit = { target, startImmediately ->
        if (currentSongId != target.id) {
            currentSongId = target.id
            currentPositionSec = 0
            totalDurationSec = target.durationSeconds.coerceAtLeast(15)
        }
        isPlaying = startImmediately
    }

    val skipTrack: (Int) -> Unit = { step ->
        val list = filteredSongs.ifEmpty { allSongs }
        val idx = list.indexOfFirst { it.id == currentSong.id }.coerceAtLeast(0)
        val nextIdx = (idx + step + list.size) % list.size
        playSongById(list[nextIdx], true)
    }

    DisposableEffect(currentSong.id, currentSong.rawResId) {
        var createdPlayer: MediaPlayer? = null
        val rawId = currentSong.rawResId
        if (rawId != null) {
            createdPlayer = try {
                MediaPlayer.create(context, rawId)?.apply {
                    setOnCompletionListener {
                        skipTrack(1)
                    }
                    val actualSec = (duration / 1000).coerceAtLeast(1)
                    totalDurationSec = actualSec
                    if (isPlaying) {
                        start()
                    }
                }
            } catch (_: Exception) {
                null
            }
        } else {
            showVideoSurface = false
            totalDurationSec = currentSong.durationSeconds.coerceAtLeast(15)
        }
        mediaPlayer = createdPlayer

        onDispose {
            try {
                createdPlayer?.setDisplay(null)
            } catch (_: Exception) {
            }
            try {
                if (createdPlayer?.isPlaying == true) {
                    createdPlayer.stop()
                }
            } catch (_: Exception) {
            }
            try {
                createdPlayer?.release()
            } catch (_: Exception) {
            }
            if (mediaPlayer === createdPlayer) {
                mediaPlayer = null
            }
        }
    }

    LaunchedEffect(isPlaying, mediaPlayer, currentSong.id) {
        val player = mediaPlayer
        if (player != null) {
            try {
                if (isPlaying && !player.isPlaying) {
                    player.start()
                } else if (!isPlaying && player.isPlaying) {
                    player.pause()
                }
            } catch (_: Exception) {
            }
        }
        while (isPlaying) {
            val activePlayer = mediaPlayer
            if (activePlayer != null) {
                try {
                    currentPositionSec = (activePlayer.currentPosition / 1000)
                        .coerceIn(0, totalDurationSec.coerceAtLeast(1))
                    if (!activePlayer.isPlaying && currentPositionSec >= totalDurationSec - 1) {
                        skipTrack(1)
                        break
                    }
                } catch (_: Exception) {
                }
                delay(400L)
            } else {
                delay(1_000L)
                if (currentPositionSec + 1 >= totalDurationSec) {
                    skipTrack(1)
                    break
                } else {
                    currentPositionSec += 1
                }
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(start = 16.dp, top = 12.dp, end = 16.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                MusikHeaderBanner(
                    totalTracks = allSongs.size,
                    customCount = uiState.customSongs.size,
                    isVip = uiState.isVipMember || uiState.isInfinityKetuapoins,
                    sultanBalance = uiState.sultanBalance
                )
            }

            item {
                NowPlayingCard(
                    song = currentSong,
                    isPlaying = isPlaying,
                    currentPositionSec = currentPositionSec,
                    totalDurationSec = totalDurationSec,
                    showVideoSurface = showVideoSurface && currentSong.rawResId != null,
                    showLyricsPanel = showLyricsPanel,
                    mediaPlayer = mediaPlayer,
                    onTogglePlayPause = {
                        if (currentSong.rawResId == null && currentPositionSec >= totalDurationSec) {
                            currentPositionSec = 0
                        }
                        isPlaying = !isPlaying
                    },
                    onSeekSeconds = { targetSec ->
                        val clamped = targetSec.coerceIn(0, totalDurationSec.coerceAtLeast(1))
                        currentPositionSec = clamped
                        try {
                            mediaPlayer?.seekTo(clamped * 1000)
                        } catch (_: Exception) {
                        }
                    },
                    onPrevious = { skipTrack(-1) },
                    onNext = { skipTrack(1) },
                    onToggleVideoSurface = { showVideoSurface = !showVideoSurface },
                    onToggleLyricsPanel = { showLyricsPanel = !showLyricsPanel }
                )
            }

            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(categories, key = { it }) { cat ->
                        val selected = selectedCategory == cat
                        FilterChip(
                            selected = selected,
                            onClick = { selectedCategory = cat },
                            label = {
                                Text(
                                    text = cat,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = JuminoPinkSoft,
                                selectedLabelColor = JuminoPinkDeep
                            ),
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "🎵 Daftar Lagu (${filteredSongs.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Tekan + di bawah untuk buat lagu",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            items(filteredSongs, key = { it.id }) { song ->
                SongListRowCard(
                    song = song,
                    isCurrent = song.id == currentSong.id,
                    isPlaying = song.id == currentSong.id && isPlaying,
                    onClick = {
                        if (song.id == currentSong.id) {
                            isPlaying = !isPlaying
                        } else {
                            playSongById(song, true)
                        }
                    },
                    onDeleteCustomSong = if (!song.isBuiltIn) {
                        {
                            if (song.id == currentSong.id) {
                                isPlaying = false
                            }
                            onDeleteCustomSong(song.id)
                        }
                    } else null
                )
            }
        }

        ExtendedFloatingActionButton(
            onClick = { showCreateSongDialog = true },
            icon = {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = "Buat Lagu Baru"
                )
            },
            text = {
                Text(
                    text = "Buat Lagu",
                    fontWeight = FontWeight.ExtraBold
                )
            },
            containerColor = JuminoPink,
            contentColor = Color.White,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 16.dp, bottom = 16.dp)
                .heightIn(min = 56.dp)
                .testTag("add_music_fab")
        )
    }

    if (showCreateSongDialog) {
        CreateCustomSongDialog(
            isVipMember = uiState.isVipMember || uiState.isInfinityKetuapoins,
            isInfinity = uiState.isInfinityKetuapoins,
            sultanBalance = uiState.sultanBalance,
            onSaveCoverFromGallery = onSaveCoverFromGallery,
            onSaveCoverFromCamera = onSaveCoverFromCamera,
            onCreateSong = { title, coverPath, durLabel, durSec, lang, cat, agency, comp, lyrics, tier ->
                scope.launch {
                    when (
                        val res = onCreateSong(
                            title, coverPath, durLabel, durSec, lang, cat, agency, comp, lyrics, tier
                        )
                    ) {
                        is PreferencesRepository.CreateSongResult.Success -> {
                            showCreateSongDialog = false
                            selectedCategory = "Semua"
                            playSongById(res.song, true)
                        }
                        is PreferencesRepository.CreateSongResult.Failure -> {
                            onShowBanner(res.message)
                        }
                    }
                }
            },
            onOpenSettingsForVip = {
                showCreateSongDialog = false
                onOpenSettingsForVip()
            },
            onDismiss = { showCreateSongDialog = false }
        )
    }
}

@Composable
private fun MusikHeaderBanner(
    totalTracks: Int,
    customCount: Int,
    isVip: Boolean,
    sultanBalance: Long
) {
    GlossyAeroCard(
        modifier = Modifier.fillMaxWidth(),
        accentColor = JuminoPink
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.linearGradient(listOf(JuminoPink, AeroBlue, CloverMint))
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.LibraryMusic,
                    contentDescription = "Musik Ketua Shakilla",
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "🎵 Musik Ketua Shakilla ✨",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "$totalTracks Lagu ($customCount Kustom) • VIP: Gratis • Biasa: Rp 900.000",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isVip) SyamsSun else CloverSoft
                    ) {
                        Text(
                            text = if (isVip) "👑 VIP Gratis Lagu" else "🪙 Saldo: Rp ${ShakillaMusicCatalog.formatKetuapoins(sultanBalance)}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (isVip) SyamsGold else CloverGreen,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NowPlayingCard(
    song: ShakillaSong,
    isPlaying: Boolean,
    currentPositionSec: Int,
    totalDurationSec: Int,
    showVideoSurface: Boolean,
    showLyricsPanel: Boolean,
    mediaPlayer: MediaPlayer?,
    onTogglePlayPause: () -> Unit,
    onSeekSeconds: (Int) -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onToggleVideoSurface: () -> Unit,
    onToggleLyricsPanel: () -> Unit
) {
    GlossyAeroCard(
        modifier = Modifier.fillMaxWidth(),
        accentColor = if (isPlaying) CloverMint else AeroSky
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isPlaying) CloverSoft else JuminoPinkSoft
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Filled.GraphicEq else Icons.Filled.MusicNote,
                            contentDescription = null,
                            tint = if (isPlaying) CloverGreen else JuminoPinkDeep,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (isPlaying) "SEDANG DIPUTAR" else "SIAP DIPUTAR",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isPlaying) CloverGreen else JuminoPinkDeep
                        )
                    }
                }

                if (song.rawResId != null) {
                    OutlinedButton(
                        onClick = onToggleVideoSurface,
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier
                            .heightIn(min = 40.dp)
                            .testTag("toggle_music_video_btn")
                    ) {
                        Icon(
                            imageVector = if (showVideoSurface) Icons.Filled.MusicNote else Icons.Filled.Movie,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = AeroBlue
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (showVideoSurface) "Mode Cover" else "Tonton Video",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = AeroBlue
                        )
                    }
                }
            }

            if (showVideoSurface && song.rawResId != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color.Black)
                ) {
                    AndroidView(
                        factory = { ctx ->
                            SurfaceView(ctx).apply {
                                holder.addCallback(object : SurfaceHolder.Callback {
                                    override fun surfaceCreated(h: SurfaceHolder) {
                                        try {
                                            mediaPlayer?.setVideoScalingMode(
                                                MediaPlayer.VIDEO_SCALING_MODE_SCALE_TO_FIT
                                            )
                                            mediaPlayer?.setDisplay(h)
                                        } catch (_: Exception) {
                                        }
                                    }

                                    override fun surfaceChanged(
                                        h: SurfaceHolder,
                                        format: Int,
                                        width: Int,
                                        height: Int
                                    ) {
                                    }

                                    override fun surfaceDestroyed(h: SurfaceHolder) {
                                        try {
                                            mediaPlayer?.setDisplay(null)
                                        } catch (_: Exception) {
                                        }
                                    }
                                })
                            }
                        },
                        update = { sv ->
                            if (sv.holder.surface.isValid) {
                                try {
                                    mediaPlayer?.setDisplay(sv.holder)
                                } catch (_: Exception) {
                                }
                            }
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SongCoverArtwork(
                        song = song,
                        size = 96.dp,
                        isAnimated = isPlaying
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = song.title,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "🏷️ ${song.category} • 🌐 ${song.language}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "🏢 Agensi: ${song.agency}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "🏛️ ${song.company}",
                            style = MaterialTheme.typography.labelSmall,
                            color = AeroBlue,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            if (isPlaying) {
                AnimatedEqualizerStrip()
            }

            Column(modifier = Modifier.fillMaxWidth()) {
                Slider(
                    value = currentPositionSec.toFloat(),
                    onValueChange = { onSeekSeconds(it.toInt()) },
                    valueRange = 0f..totalDurationSec.coerceAtLeast(1).toFloat(),
                    colors = SliderDefaults.colors(
                        thumbColor = JuminoPink,
                        activeTrackColor = JuminoPink,
                        inactiveTrackColor = AeroAqua
                    )
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = ShakillaMusicCatalog.formatDuration(currentPositionSec),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = song.durationLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onPrevious,
                    modifier = Modifier
                        .size(52.dp)
                        .testTag("music_prev_btn")
                ) {
                    Icon(
                        imageVector = Icons.Filled.SkipPrevious,
                        contentDescription = "Lagu Sebelumnya",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(32.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Surface(
                    shape = CircleShape,
                    color = JuminoPink,
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .size(62.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onTogglePlayPause)
                        .testTag("music_play_pause_btn")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = if (isPlaying) "Jeda" else "Putar",
                            tint = Color.White,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                IconButton(
                    onClick = onNext,
                    modifier = Modifier
                        .size(52.dp)
                        .testTag("music_next_btn")
                ) {
                    Icon(
                        imageVector = Icons.Filled.SkipNext,
                        contentDescription = "Lagu Berikutnya",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }

            HorizontalDivider()

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onToggleLyricsPanel)
                    .padding(vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "📜 Lirik Khusus & Info Lengkap",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Icon(
                    imageVector = if (showLyricsPanel) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = "Tampilkan atau Sembunyikan Lirik",
                    tint = MaterialTheme.colorScheme.primary
                )
            }

            AnimatedVisibility(visible = showLyricsPanel) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.78f),
                    border = BorderStroke(1.dp, AeroSky.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Agensi: ${song.agency}\nPerusahaan: ${song.company}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = AeroDeep
                        )
                        HorizontalDivider()
                        Text(
                            text = song.lyrics.ifBlank { "♪ (Instrumental Juminocore × Frutiger Aero) ♪" },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            lineHeight = 20.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AnimatedEqualizerStrip() {
    val transition = rememberInfiniteTransition(label = "eq")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 6.283f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "eq_phase"
    )
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(20.dp)
    ) {
        val barCount = 24
        val gap = 5.dp.toPx()
        val barW = ((size.width - gap * (barCount - 1)) / barCount).coerceAtLeast(3f)
        for (i in 0 until barCount) {
            val wave = kotlin.math.abs(kotlin.math.sin(phase + i * 0.45f))
            val barH = (size.height * (0.22f + 0.78f * wave)).coerceAtLeast(4f)
            val x = i * (barW + gap)
            val color = when (i % 3) {
                0 -> JuminoPink
                1 -> CloverMint
                else -> AeroSky
            }
            drawRoundRect(
                color = color,
                topLeft = Offset(x, size.height - barH),
                size = Size(barW, barH),
                cornerRadius = CornerRadius(4f, 4f)
            )
        }
    }
}

@Composable
private fun SongListRowCard(
    song: ShakillaSong,
    isCurrent: Boolean,
    isPlaying: Boolean,
    onClick: () -> Unit,
    onDeleteCustomSong: (() -> Unit)?
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (isCurrent) {
            JuminoPinkSoft.copy(alpha = 0.85f)
        } else {
            MaterialTheme.colorScheme.surface.copy(alpha = 0.90f)
        },
        border = BorderStroke(
            width = if (isCurrent) 2.dp else 1.dp,
            color = if (isCurrent) JuminoPink else AeroSky.copy(alpha = 0.45f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("song_row_${song.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SongCoverArtwork(
                song = song,
                size = 58.dp,
                isAnimated = isPlaying
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = song.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (!song.isBuiltIn) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (song.paidAmount == 0L) SyamsSun else CloverSoft
                        ) {
                            Text(
                                text = if (song.paidAmount == 0L) "👑 VIP" else "🪙 900rb",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (song.paidAmount == 0L) SyamsGold else CloverGreen,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Text(
                    text = "${song.category} • ${song.language} • ${song.durationLabel}",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = song.agency,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (onDeleteCustomSong != null) {
                IconButton(
                    onClick = onDeleteCustomSong,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.DeleteOutline,
                        contentDescription = "Hapus Lagu Kustom",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }

            Surface(
                shape = CircleShape,
                color = if (isPlaying) CloverGreen else JuminoPink,
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = if (isPlaying) "Jeda ${song.title}" else "Putar ${song.title}",
                        tint = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun SongCoverArtwork(
    song: ShakillaSong,
    size: Dp,
    isAnimated: Boolean
) {
    val context = LocalContext.current
    var coverBitmap by remember(song.id, song.customCoverPath, song.rawResId) {
        mutableStateOf<ImageBitmap?>(null)
    }

    LaunchedEffect(song.id, song.customCoverPath, song.rawResId) {
        coverBitmap = withContext(Dispatchers.IO) {
            val customPath = song.customCoverPath
            if (!customPath.isNullOrBlank()) {
                val file = File(customPath)
                if (file.exists() && file.length() > 0L) {
                    BitmapFactory.decodeFile(file.absolutePath)?.asImageBitmap()
                } else null
            } else if (song.rawResId != null) {
                val retriever = MediaMetadataRetriever()
                try {
                    val uri = Uri.parse("android.resource://${context.packageName}/${song.rawResId}")
                    retriever.setDataSource(context, uri)
                    retriever.getFrameAtTime(500_000L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                        ?.asImageBitmap()
                } catch (_: Exception) {
                    null
                } finally {
                    try {
                        retriever.release()
                    } catch (_: Exception) {
                    }
                }
            } else null
        }
    }

    val palette = when (song.visualStyle) {
        MusicVisualStyle.CASING_SEMANGGI -> listOf(CloverMint, JuminoPinkBright)
        MusicVisualStyle.GASPOL_KELAS_2A -> listOf(JuminoPink, AeroBlue)
        MusicVisualStyle.GARASI_ENAM_SULTAN -> listOf(SyamsGold, JuminoPinkDeep)
        MusicVisualStyle.TERBANG_KE_AWAN -> listOf(AeroSky, CloverMint)
        MusicVisualStyle.AKU_SULTAN_ENAM_MOBIL -> listOf(JuminoPinkBright, SyamsGold)
        MusicVisualStyle.CUSTOM_USER -> listOf(JuminoPink, AeroSky)
    }
    val emoji = when (song.visualStyle) {
        MusicVisualStyle.CASING_SEMANGGI -> "🍀"
        MusicVisualStyle.GASPOL_KELAS_2A -> "🚀"
        MusicVisualStyle.GARASI_ENAM_SULTAN -> "🚗"
        MusicVisualStyle.TERBANG_KE_AWAN -> "🚁"
        MusicVisualStyle.AKU_SULTAN_ENAM_MOBIL -> "👑"
        MusicVisualStyle.CUSTOM_USER -> "🎵"
    }

    Box(
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(14.dp))
            .background(Brush.linearGradient(palette)),
        contentAlignment = Alignment.Center
    ) {
        val bmp = coverBitmap
        if (bmp != null) {
            Image(
                bitmap = bmp,
                contentDescription = "Cover ${song.title}",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(4.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color.Black.copy(alpha = 0.55f))
                    .padding(horizontal = 4.dp, vertical = 2.dp)
            ) {
                Text(text = if (isAnimated) "🎶" else emoji, fontSize = 11.sp)
            }
        } else {
            Text(
                text = if (isAnimated) "🎶" else emoji,
                fontSize = (size.value * 0.42f).sp
            )
        }
    }
}

@Composable
private fun CreateCustomSongDialog(
    isVipMember: Boolean,
    isInfinity: Boolean,
    sultanBalance: Long,
    onSaveCoverFromGallery: suspend (Uri) -> Result<String>,
    onSaveCoverFromCamera: suspend (Bitmap) -> Result<String>,
    onCreateSong: (
        title: String,
        coverPath: String?,
        durationLabel: String,
        durationSeconds: Int,
        language: String,
        category: String,
        agency: String,
        company: String,
        lyrics: String,
        paymentTier: MusicPaymentTier
    ) -> Unit,
    onOpenSettingsForVip: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var title by rememberSaveable { mutableStateOf("") }
    var coverPath by rememberSaveable { mutableStateOf<String?>(null) }
    var coverPreviewBitmap by remember { mutableStateOf<ImageBitmap?>(null) }
    var isSavingCover by remember { mutableStateOf(false) }

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }
    var permissionOrFormError by remember { mutableStateOf<String?>(null) }

    var durationLabel by rememberSaveable { mutableStateOf("03:00") }
    var selectedLanguage by rememberSaveable { mutableStateOf("Indonesia") }
    var selectedCategory by rememberSaveable { mutableStateOf("Juminocore Pop") }
    var agency by rememberSaveable { mutableStateOf(ShakillaMusicCatalog.DEFAULT_MUSIC_AGENCY) }
    var company by rememberSaveable { mutableStateOf(ShakillaMusicCatalog.DEFAULT_MUSIC_COMPANY) }
    var lyrics by rememberSaveable { mutableStateOf("") }
    var selectedPaymentTier by rememberSaveable {
        mutableStateOf(
            if (isVipMember || isInfinity) MusicPaymentTier.VIP_GRATIS
            else MusicPaymentTier.BIASA_900K
        )
    }

    LaunchedEffect(coverPath) {
        val path = coverPath
        if (!path.isNullOrBlank()) {
            coverPreviewBitmap = withContext(Dispatchers.IO) {
                BitmapFactory.decodeFile(path)?.asImageBitmap()
            }
        }
    }

    val galleryPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                isSavingCover = true
                permissionOrFormError = null
                onSaveCoverFromGallery(uri)
                    .onSuccess { path ->
                        coverPath = path
                    }
                    .onFailure { err ->
                        permissionOrFormError = err.localizedMessage ?: "Gagal memuat cover dari Galeri."
                    }
                isSavingCover = false
            }
        }
    }

    val cameraPreviewLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            scope.launch {
                isSavingCover = true
                permissionOrFormError = null
                onSaveCoverFromCamera(bitmap)
                    .onSuccess { path ->
                        coverPath = path
                    }
                    .onFailure { err ->
                        permissionOrFormError = err.localizedMessage ?: "Gagal menyimpan foto cover Kamera."
                    }
                isSavingCover = false
            }
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
        if (granted) {
            permissionOrFormError = null
            cameraPreviewLauncher.launch(null)
        } else {
            permissionOrFormError = "Izin kamera ditolak! Beri izin kamera atau pilih cover dari Galeri."
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp,
            border = BorderStroke(2.dp, JuminoPink.copy(alpha = 0.6f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 20.dp)
                .widthIn(max = 580.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "🎵 Buat Lagu Baru ➕",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary
                )

                // 1. Judul
                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        permissionOrFormError = null
                    },
                    label = { Text("Judul Lagu *") },
                    placeholder = { Text("Contoh: Petualangan Drone Tikar 2A") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("song_title_input")
                )

                // 2. Cover (Wajib Izin Kamera & Galeri)
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = JuminoPinkSoft.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, JuminoPink.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "📸 Cover Lagu (Izin Kamera & Galeri) *",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(76.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(AeroAqua),
                                contentAlignment = Alignment.Center
                            ) {
                                when {
                                    isSavingCover -> CircularProgressIndicator(modifier = Modifier.size(26.dp))
                                    coverPreviewBitmap != null -> Image(
                                        bitmap = coverPreviewBitmap!!,
                                        contentDescription = "Preview Cover Lagu",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    else -> Text(text = "🖼️", fontSize = 28.sp)
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (coverPath != null) "✅ Cover terpilih & siap!" else "Pilih cover lewat Kamera atau Galeri",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (coverPath != null) CloverGreen else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (hasCameraPermission) {
                                        "📷 Izin Kamera: Aktif • 🖼️ Galeri: Photo Picker"
                                    } else {
                                        "📷 Izin Kamera akan diminta saat klik Kamera • 🖼️ Galeri siap"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    val granted = ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.CAMERA
                                    ) == PackageManager.PERMISSION_GRANTED
                                    hasCameraPermission = granted
                                    if (granted) {
                                        cameraPreviewLauncher.launch(null)
                                    } else {
                                        cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = CloverGreen),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("song_cover_camera_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CameraAlt,
                                    contentDescription = "Izin Kamera",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Kamera", color = Color.White, fontWeight = FontWeight.Bold)
                            }

                            OutlinedButton(
                                onClick = {
                                    galleryPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("song_cover_gallery_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.PhotoLibrary,
                                    contentDescription = "Galeri",
                                    tint = AeroBlue,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Galeri", color = AeroBlue, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // 3. Durasi
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "⏱️ Durasi Lagu",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ShakillaMusicCatalog.durationPresets.forEach { (label, _) ->
                            FilterChip(
                                selected = durationLabel == label,
                                onClick = { durationLabel = label },
                                label = { Text(label) },
                                modifier = Modifier.heightIn(min = 40.dp)
                            )
                        }
                    }
                    OutlinedTextField(
                        value = durationLabel,
                        onValueChange = { durationLabel = it },
                        label = { Text("Durasi (MM:SS)") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("song_duration_input")
                    )
                }

                // 4. Bahasa
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "🌐 Bahasa Lagu",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ShakillaMusicCatalog.languageOptions.forEach { lang ->
                            FilterChip(
                                selected = selectedLanguage == lang,
                                onClick = { selectedLanguage = lang },
                                label = { Text(lang) },
                                modifier = Modifier.heightIn(min = 40.dp)
                            )
                        }
                    }
                    OutlinedTextField(
                        value = selectedLanguage,
                        onValueChange = { selectedLanguage = it },
                        label = { Text("Bahasa") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("song_language_input")
                    )
                }

                // 5. Kategori Lagu
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "🏷️ Kategori Lagu",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ShakillaMusicCatalog.categoryOptions.forEach { cat ->
                            FilterChip(
                                selected = selectedCategory == cat,
                                onClick = { selectedCategory = cat },
                                label = { Text(cat) },
                                modifier = Modifier.heightIn(min = 40.dp)
                            )
                        }
                    }
                    OutlinedTextField(
                        value = selectedCategory,
                        onValueChange = { selectedCategory = it },
                        label = { Text("Kategori Lagu") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("song_category_input")
                    )
                }

                // 6. Agensi & Perusahaan
                OutlinedTextField(
                    value = agency,
                    onValueChange = { agency = it },
                    label = { Text("Agensi Musik") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("song_agency_input")
                )

                OutlinedTextField(
                    value = company,
                    onValueChange = { company = it },
                    label = { Text("Perusahaan") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("song_company_input")
                )

                // 7. Lirik Khusus
                OutlinedTextField(
                    value = lyrics,
                    onValueChange = { lyrics = it },
                    label = { Text("📜 Lirik Khusus") },
                    placeholder = { Text("Tulis lirik khusus Ketua Shakilla di sini...") },
                    minLines = 4,
                    maxLines = 8,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("song_lyrics_input")
                )

                // 8. Bayar untuk Musik (VIP Gratis & Biasa 900.000)
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SyamsSun.copy(alpha = 0.65f),
                    border = BorderStroke(1.dp, SyamsGold.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "💳 Bayar untuk Musik",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = SyamsGold
                        )
                        Text(
                            text = if (isInfinity) {
                                "Saldo Ketuapoins: Infinity ♾️ • Status VIP Aktif"
                            } else {
                                "Saldo kamu: Rp ${ShakillaMusicCatalog.formatKetuapoins(sultanBalance)} • ${if (isVipMember) "VIP Aktif 👑" else "Mode Biasa"}"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        MusicPaymentTier.entries.forEach { tier ->
                            val isSelected = selectedPaymentTier == tier
                            val isVipTier = tier == MusicPaymentTier.VIP_GRATIS
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) Color.White else Color.White.copy(alpha = 0.6f),
                                border = BorderStroke(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) JuminoPink else Color.Gray.copy(alpha = 0.35f)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { selectedPaymentTier = tier }
                                    .testTag("payment_tier_${tier.name.lowercase()}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = isSelected,
                                        onClick = { selectedPaymentTier = tier }
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${tier.title} — ${tier.badge}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isVipTier) SyamsGold else AeroDeep
                                        )
                                        Text(
                                            text = if (isVipTier) {
                                                if (isVipMember || isInfinity) {
                                                    "VIP kamu aktif! Buat lagu langsung GRATIS Rp 0."
                                                } else {
                                                    "Khusus member KetuaShakillaVIP. Aktifkan VIP di Setelan agar Gratis!"
                                                }
                                            } else {
                                                "Harga reguler Rp 900.000 Ketuapoins per lagu."
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Filled.CheckCircle,
                                            contentDescription = "Dipilih",
                                            tint = JuminoPink
                                        )
                                    }
                                }
                            }
                        }

                        if (!isVipMember && !isInfinity) {
                            TextButton(
                                onClick = onOpenSettingsForVip,
                                modifier = Modifier.heightIn(min = 44.dp)
                            ) {
                                Text(
                                    text = "⚡ Buka Setelan untuk Aktifkan VIP Gratis / Isi Saldo →",
                                    fontWeight = FontWeight.Bold,
                                    color = AeroBlue
                                )
                            }
                        }
                    }
                }

                permissionOrFormError?.let { err ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.errorContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = err,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("cancel_create_song_btn")
                    ) {
                        Text("Batal", fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = {
                            if (title.trim().isBlank()) {
                                permissionOrFormError = "Judul lagu wajib diisi ya! 🎵"
                                return@Button
                            }
                            if (coverPath.isNullOrBlank()) {
                                permissionOrFormError = "Cover lagu wajib dipilih lewat Kamera (izin kamera) atau Galeri! 📸🖼️"
                                return@Button
                            }
                            val parsedSec = ShakillaMusicCatalog.parseDurationSeconds(durationLabel)
                            val normalizedDuration = ShakillaMusicCatalog.formatDuration(parsedSec)
                            permissionOrFormError = null
                            onCreateSong(
                                title.trim(),
                                coverPath,
                                normalizedDuration,
                                parsedSec,
                                selectedLanguage.ifBlank { "Indonesia" },
                                selectedCategory.ifBlank { "Juminocore Pop" },
                                agency.ifBlank { ShakillaMusicCatalog.DEFAULT_MUSIC_AGENCY },
                                company.ifBlank { ShakillaMusicCatalog.DEFAULT_MUSIC_COMPANY },
                                lyrics,
                                selectedPaymentTier
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = JuminoPink),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1.4f)
                            .heightIn(min = 48.dp)
                            .testTag("submit_create_song_btn")
                    ) {
                        val payLabel = if (selectedPaymentTier == MusicPaymentTier.VIP_GRATIS || isVipMember || isInfinity) {
                            "Buat (VIP Gratis)"
                        } else {
                            "Bayar 900rb & Buat"
                        }
                        Text(payLabel, color = Color.White, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
    }
}
