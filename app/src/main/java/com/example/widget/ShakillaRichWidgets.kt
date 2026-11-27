package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.Rect
import android.graphics.RectF
import android.net.Uri
import android.os.Build
import android.widget.RemoteViews
import androidx.annotation.DrawableRes
import com.example.MainActivity
import com.example.R
import com.example.data.ShakillaData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

enum class ShakillaWidgetSize(val label: String, val cellTag: String) {
    MEDIUM("Medium", "Medium 3×2"),
    PANJANG("Panjang", "Panjang 4×2")
}

enum class ShakillaRichWidgetTheme(
    val title: String,
    val emoji: String,
    val shortDesc: String,
    @DrawableRes val artDrawableRes: Int,
    @DrawableRes val bgDrawableRes: Int,
    val mediumProviderClassName: String,
    val panjangProviderClassName: String
) {
    DRONE_TIKAR(
        title = "Drone Tikar",
        emoji = "🚁",
        shortDesc = "4 Tikar Terbang, Selam 11KM & Luar Angkasa",
        artDrawableRes = R.drawable.widget_art_drone_tikar,
        bgDrawableRes = R.drawable.widget_bg_drone_tikar,
        mediumProviderClassName = DroneTikarMediumWidgetProvider::class.java.name,
        panjangProviderClassName = DroneTikarPanjangWidgetProvider::class.java.name
    ),
    MAMETCHI(
        title = "Mametchi",
        emoji = "💛",
        shortDesc = "Tamagotchi Bandai Jepang Kesayangan Ketua",
        artDrawableRes = R.drawable.widget_art_mametchi,
        bgDrawableRes = R.drawable.widget_bg_mametchi,
        mediumProviderClassName = MametchiMediumWidgetProvider::class.java.name,
        panjangProviderClassName = MametchiPanjangWidgetProvider::class.java.name
    ),
    HAFALANKU(
        title = "Hafalanku",
        emoji = "📖",
        shortDesc = "25 Surat Fix! An-Nas → Asy-Syams → Al-Balad",
        artDrawableRes = R.drawable.widget_art_hafalanku,
        bgDrawableRes = R.drawable.widget_bg_hafalanku,
        mediumProviderClassName = HafalankuMediumWidgetProvider::class.java.name,
        panjangProviderClassName = HafalankuPanjangWidgetProvider::class.java.name
    ),
    FOTO_KUSTOM(
        title = "Foto Kustom",
        emoji = "📸",
        shortDesc = "Foto pilihan langsung dari Kamera & Galeri",
        artDrawableRes = R.drawable.widget_art_foto_kustom,
        bgDrawableRes = R.drawable.widget_bg_foto_kustom,
        mediumProviderClassName = FotoKustomMediumWidgetProvider::class.java.name,
        panjangProviderClassName = FotoKustomPanjangWidgetProvider::class.java.name
    );

    fun providerClassName(size: ShakillaWidgetSize): String = when (size) {
        ShakillaWidgetSize.MEDIUM -> mediumProviderClassName
        ShakillaWidgetSize.PANJANG -> panjangProviderClassName
    }
}

private const val RICH_WIDGET_PREFS = "ketua_shakilla_rich_widgets"
private const val KEY_DRONE_MODE_INDEX = "drone_mode_index"
private const val KEY_MASTERED_SURAH_COUNT = "mastered_surah_count"
private const val KEY_MAMETCHI_MOOD_INDEX = "mametchi_mood_index"
private const val KEY_HAFALAN_SPOTLIGHT_INDEX = "hafalan_spotlight_index"
private const val KEY_FOTO_SOURCE = "foto_kustom_source"
private const val KEY_FOTO_VERSION = "foto_kustom_version"
private const val KEY_FOTO_DISPLAY_MODE = "foto_kustom_display_mode" // 0 = custom widget photo, 1 = profile photo
private const val WIDGET_PHOTO_FILENAME = "widget_custom_photo.jpg"
private const val PROFILE_PHOTO_FILENAME = "custom_profile_avatar.jpg"

private const val ACTION_RICH_WIDGET_CYCLE = "com.example.widget.ACTION_RICH_WIDGET_CYCLE"
private const val EXTRA_RICH_WIDGET_ID = "extra_rich_widget_id"
private const val EXTRA_RICH_THEME_NAME = "extra_rich_theme_name"

private val mametchiMoods = listOf(
    "Tamagotchi Bandai 🇯🇵 • Happy!" to "Main bareng Smiski 38 pcs & Memetchi 💖",
    "Lagi Minum Matcha 🍵✨" to "Semangat Juminocore x Frutiger Aero! 🌸",
    "Siap Naik Drone Tikar 🚁💨" to "Duduk manis bareng Shakilla & Muna 🍄",
    "Mode Belajar Hafalan 📖☀️" to "Asy-Syams = Matahari, Al-Balad = Negeri! ⛰️"
)

object ShakillaRichWidgetStore {

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(RICH_WIDGET_PREFS, Context.MODE_PRIVATE)

    fun customWidgetPhotoFile(context: Context): File =
        File(context.applicationContext.filesDir, WIDGET_PHOTO_FILENAME)

    private fun profilePhotoFile(context: Context): File =
        File(context.applicationContext.filesDir, PROFILE_PHOTO_FILENAME)

    fun getCustomPhotoSource(context: Context): String =
        prefs(context).getString(KEY_FOTO_SOURCE, "") ?: ""

    fun getCustomPhotoVersion(context: Context): Long =
        prefs(context).getLong(KEY_FOTO_VERSION, 0L)

    fun hasCustomWidgetPhoto(context: Context): Boolean {
        val file = customWidgetPhotoFile(context)
        return file.exists() && file.length() > 0L
    }

    fun syncDroneMode(context: Context, modeIndex: Int) {
        prefs(context).edit()
            .putInt(KEY_DRONE_MODE_INDEX, modeIndex.coerceIn(0, ShakillaData.droneModes.lastIndex))
            .apply()
        refreshThemeWidgets(context, ShakillaRichWidgetTheme.DRONE_TIKAR)
    }

    fun syncMasteredSurahs(context: Context, masteredCount: Int) {
        prefs(context).edit()
            .putInt(KEY_MASTERED_SURAH_COUNT, masteredCount.coerceIn(0, ShakillaData.surahList.size))
            .apply()
        refreshThemeWidgets(context, ShakillaRichWidgetTheme.HAFALANKU)
    }

    suspend fun saveCustomPhotoFromUri(context: Context, uri: Uri): Result<String> =
        withContext(Dispatchers.IO) {
            runCatching {
                val appCtx = context.applicationContext
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                appCtx.contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream, null, bounds)
                }
                val maxSide = maxOf(bounds.outWidth, bounds.outHeight).coerceAtLeast(1)
                var sampleSize = 1
                while (maxSide / sampleSize > 720) {
                    sampleSize *= 2
                }
                val opts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
                val decoded = appCtx.contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream, null, opts)
                } ?: error("Foto dari Galeri gagal dibaca.")

                writeWidgetPhotoBitmap(appCtx, decoded, sourceLabel = "Galeri 🖼️")
                if (!decoded.isRecycled) decoded.recycle()
                refreshThemeWidgets(appCtx, ShakillaRichWidgetTheme.FOTO_KUSTOM)
                "Foto Galeri berhasil dipasang di Widget Foto Kustom! 🖼️📌"
            }
        }

    suspend fun saveCustomPhotoBitmap(context: Context, bitmap: Bitmap): Result<String> =
        withContext(Dispatchers.IO) {
            runCatching {
                val appCtx = context.applicationContext
                writeWidgetPhotoBitmap(appCtx, bitmap, sourceLabel = "Kamera 📷")
                refreshThemeWidgets(appCtx, ShakillaRichWidgetTheme.FOTO_KUSTOM)
                "Foto Kamera berhasil dipasang di Widget Foto Kustom! 📷📌"
            }
        }

    suspend fun useProfileAvatarAsWidgetPhoto(context: Context): Result<String> =
        withContext(Dispatchers.IO) {
            runCatching {
                val appCtx = context.applicationContext
                val profileFile = profilePhotoFile(appCtx)
                require(profileFile.exists() && profileFile.length() > 0L) {
                    "Belum ada foto profil dari Kamera/Galeri. Ambil foto dulu ya!"
                }
                val decoded = BitmapFactory.decodeFile(profileFile.absolutePath)
                    ?: error("Gagal membaca foto profil tersimpan.")
                writeWidgetPhotoBitmap(appCtx, decoded, sourceLabel = "Profil Ketua 👑")
                if (!decoded.isRecycled) decoded.recycle()
                refreshThemeWidgets(appCtx, ShakillaRichWidgetTheme.FOTO_KUSTOM)
                "Foto Profil berhasil disalin ke Widget Foto Kustom! 👑📌"
            }
        }

    suspend fun clearCustomPhoto(context: Context) = withContext(Dispatchers.IO) {
        val appCtx = context.applicationContext
        val file = customWidgetPhotoFile(appCtx)
        if (file.exists()) file.delete()
        prefs(appCtx).edit()
            .remove(KEY_FOTO_SOURCE)
            .putLong(KEY_FOTO_VERSION, System.currentTimeMillis())
            .putInt(KEY_FOTO_DISPLAY_MODE, 0)
            .apply()
        refreshThemeWidgets(appCtx, ShakillaRichWidgetTheme.FOTO_KUSTOM)
    }

    suspend fun loadPreviewBitmapForCompose(context: Context): Bitmap? = withContext(Dispatchers.IO) {
        val file = customWidgetPhotoFile(context)
        if (!file.exists() || file.length() <= 0L) return@withContext null
        try {
            BitmapFactory.decodeFile(file.absolutePath)
        } catch (_: Exception) {
            null
        }
    }

    fun resetAll(context: Context) {
        val appCtx = context.applicationContext
        val file = customWidgetPhotoFile(appCtx)
        if (file.exists()) file.delete()
        prefs(appCtx).edit().clear().apply()
        refreshAllRichWidgets(appCtx)
    }

    private fun writeWidgetPhotoBitmap(context: Context, source: Bitmap, sourceLabel: String) {
        val maxDim = 360
        val w = source.width.coerceAtLeast(1)
        val h = source.height.coerceAtLeast(1)
        val scaled = if (w > maxDim || h > maxDim) {
            val ratio = minOf(maxDim.toFloat() / w, maxDim.toFloat() / h)
            Bitmap.createScaledBitmap(
                source,
                (w * ratio).toInt().coerceAtLeast(1),
                (h * ratio).toInt().coerceAtLeast(1),
                true
            )
        } else {
            source
        }
        val targetFile = customWidgetPhotoFile(context)
        FileOutputStream(targetFile).use { out ->
            scaled.compress(Bitmap.CompressFormat.JPEG, 90, out)
        }
        if (scaled !== source && !scaled.isRecycled) {
            scaled.recycle()
        }
        prefs(context).edit()
            .putString(KEY_FOTO_SOURCE, sourceLabel)
            .putLong(KEY_FOTO_VERSION, System.currentTimeMillis())
            .putInt(KEY_FOTO_DISPLAY_MODE, 0)
            .apply()
    }

    internal fun loadRoundedWidgetBitmap(context: Context): Pair<Bitmap, String>? {
        val p = prefs(context)
        val mode = p.getInt(KEY_FOTO_DISPLAY_MODE, 0)
        val primaryFile = customWidgetPhotoFile(context)
        val fallbackProfile = profilePhotoFile(context)

        val chosenFile: File?
        val sourceLabel: String
        if (mode == 1 && fallbackProfile.exists() && fallbackProfile.length() > 0L) {
            chosenFile = fallbackProfile
            sourceLabel = "Profil Ketua 👑"
        } else if (primaryFile.exists() && primaryFile.length() > 0L) {
            chosenFile = primaryFile
            sourceLabel = p.getString(KEY_FOTO_SOURCE, "")?.ifBlank { "Kamera/Galeri" } ?: "Kamera/Galeri"
        } else if (fallbackProfile.exists() && fallbackProfile.length() > 0L) {
            chosenFile = fallbackProfile
            sourceLabel = "Profil Ketua 👑"
        } else {
            chosenFile = null
            sourceLabel = "Default Frame"
        }

        val file = chosenFile ?: return null
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.absolutePath, bounds)
        val maxSide = maxOf(bounds.outWidth, bounds.outHeight).coerceAtLeast(1)
        var sample = 1
        while (maxSide / sample > 300) sample *= 2
        val opts = BitmapFactory.Options().apply { inSampleSize = sample }
        val decoded = BitmapFactory.decodeFile(file.absolutePath, opts) ?: return null

        val targetSize = 240
        val sqSize = minOf(decoded.width, decoded.height).coerceAtLeast(1)
        val startX = ((decoded.width - sqSize) / 2).coerceAtLeast(0)
        val startY = ((decoded.height - sqSize) / 2).coerceAtLeast(0)
        val cropped = Bitmap.createBitmap(decoded, startX, startY, sqSize, sqSize)
        val scaled = Bitmap.createScaledBitmap(cropped, targetSize, targetSize, true)

        val output = Bitmap.createBitmap(targetSize, targetSize, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(output)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val rect = Rect(0, 0, targetSize, targetSize)
        val rectF = RectF(rect)
        canvas.drawRoundRect(rectF, 28f, 28f, paint)
        paint.xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_IN)
        canvas.drawBitmap(scaled, rect, rect, paint)

        if (scaled !== cropped && !scaled.isRecycled) scaled.recycle()
        if (cropped !== decoded && !cropped.isRecycled) cropped.recycle()
        if (!decoded.isRecycled) decoded.recycle()

        return output to sourceLabel
    }

    internal fun handleCycleAction(context: Context, theme: ShakillaRichWidgetTheme) {
        val p = prefs(context)
        when (theme) {
            ShakillaRichWidgetTheme.DRONE_TIKAR -> {
                val cur = p.getInt(KEY_DRONE_MODE_INDEX, 0)
                val next = (cur + 1) % ShakillaData.droneModes.size
                p.edit().putInt(KEY_DRONE_MODE_INDEX, next).apply()
            }
            ShakillaRichWidgetTheme.MAMETCHI -> {
                val cur = p.getInt(KEY_MAMETCHI_MOOD_INDEX, 0)
                val next = (cur + 1) % mametchiMoods.size
                p.edit().putInt(KEY_MAMETCHI_MOOD_INDEX, next).apply()
            }
            ShakillaRichWidgetTheme.HAFALANKU -> {
                val cur = p.getInt(KEY_HAFALAN_SPOTLIGHT_INDEX, 0)
                val next = (cur + 1) % 4
                p.edit().putInt(KEY_HAFALAN_SPOTLIGHT_INDEX, next).apply()
            }
            ShakillaRichWidgetTheme.FOTO_KUSTOM -> {
                val cur = p.getInt(KEY_FOTO_DISPLAY_MODE, 0)
                p.edit().putInt(KEY_FOTO_DISPLAY_MODE, if (cur == 0) 1 else 0).apply()
            }
        }
        refreshThemeWidgets(context, theme)
    }

    fun refreshThemeWidgets(context: Context, theme: ShakillaRichWidgetTheme) {
        val manager = AppWidgetManager.getInstance(context.applicationContext)
        listOf(
            ShakillaWidgetSize.MEDIUM to theme.mediumProviderClassName,
            ShakillaWidgetSize.PANJANG to theme.panjangProviderClassName
        ).forEach { (size, className) ->
            val component = ComponentName(context.applicationContext, className)
            val ids = manager.getAppWidgetIds(component)
            ids.forEach { id ->
                BaseShakillaRichWidgetProvider.updateRichWidget(
                    context = context.applicationContext,
                    appWidgetManager = manager,
                    appWidgetId = id,
                    theme = theme,
                    size = size
                )
            }
        }
    }

    fun refreshAllRichWidgets(context: Context) {
        ShakillaRichWidgetTheme.entries.forEach { theme ->
            refreshThemeWidgets(context, theme)
        }
    }

    fun requestPinRichWidget(
        context: Context,
        theme: ShakillaRichWidgetTheme,
        size: ShakillaWidgetSize
    ): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false
        val appWidgetManager = AppWidgetManager.getInstance(context)
        if (!appWidgetManager.isRequestPinAppWidgetSupported) return false
        val componentName = ComponentName(context, theme.providerClassName(size))
        return appWidgetManager.requestPinAppWidget(componentName, null, null)
    }
}

abstract class BaseShakillaRichWidgetProvider(
    private val theme: ShakillaRichWidgetTheme,
    private val size: ShakillaWidgetSize
) : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateRichWidget(context, appWidgetManager, appWidgetId, theme, size)
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_RICH_WIDGET_CYCLE) {
            val targetThemeName = intent.getStringExtra(EXTRA_RICH_THEME_NAME)
            if (targetThemeName == theme.name) {
                ShakillaRichWidgetStore.handleCycleAction(context, theme)
            }
        }
    }

    companion object {
        internal fun updateRichWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int,
            theme: ShakillaRichWidgetTheme,
            size: ShakillaWidgetSize
        ) {
            val layoutId = when (size) {
                ShakillaWidgetSize.MEDIUM -> R.layout.widget_ketua_medium
                ShakillaWidgetSize.PANJANG -> R.layout.widget_ketua_panjang
            }
            val views = RemoteViews(context.packageName, layoutId)
            val p = context.applicationContext.getSharedPreferences(RICH_WIDGET_PREFS, Context.MODE_PRIVATE)

            views.setInt(R.id.widget_rich_root, "setBackgroundResource", theme.bgDrawableRes)

            val titleText: String
            val subtitleText: String
            val detailText: String
            val badgeText: String
            val actionButtonText: String
            var customBitmap: Bitmap? = null

            when (theme) {
                ShakillaRichWidgetTheme.DRONE_TIKAR -> {
                    val modeIdx = p.getInt(KEY_DRONE_MODE_INDEX, 0)
                    val activeMode = ShakillaData.droneModes.getOrElse(modeIdx) { ShakillaData.droneModes.first() }
                    titleText = "🚁 Drone Tikar • ${activeMode.title}"
                    subtitleText = "${activeMode.emoji} ${activeMode.altitudeOrDepth}"
                    detailText = "Tim: Shakilla • Meta AI • Muna • Smiski Muna"
                    badgeText = "${size.label} 🚁"
                    actionButtonText = "Mode 🔄"
                }
                ShakillaRichWidgetTheme.MAMETCHI -> {
                    val moodIdx = p.getInt(KEY_MAMETCHI_MOOD_INDEX, 0) % mametchiMoods.size
                    val (moodTitle, moodNote) = mametchiMoods[moodIdx]
                    titleText = "💛 Mametchi • Ketua Shakilla"
                    subtitleText = moodTitle
                    detailText = moodNote
                    badgeText = "${size.label} 🐣"
                    actionButtonText = "Mood ✨"
                }
                ShakillaRichWidgetTheme.HAFALANKU -> {
                    val masteredCount = p.getInt(KEY_MASTERED_SURAH_COUNT, ShakillaData.surahList.size)
                    val spotIdx = p.getInt(KEY_HAFALAN_SPOTLIGHT_INDEX, 0) % 4
                    val spotlightSurah = when (spotIdx) {
                        0 -> ShakillaData.surahList.last() // 25. Al-Balad
                        1 -> ShakillaData.surahList[22] // 23. Asy-Syams
                        2 -> ShakillaData.surahList[23] // 24. Al-Fatihah
                        else -> ShakillaData.surahList.first() // 1. An-Nas
                    }
                    titleText = "📖 Hafalanku • $masteredCount/25 Surat"
                    subtitleText = "${spotlightSurah.number}. ${spotlightSurah.name} ${spotlightSurah.emoji} — ${spotlightSurah.meaning}"
                    detailText = "An-Nas → Asy-Syams ☀️ → Al-Fatihah → Al-Balad ⛰️"
                    badgeText = "$masteredCount/25 📖"
                    actionButtonText = "Surah 🔄"
                }
                ShakillaRichWidgetTheme.FOTO_KUSTOM -> {
                    val loaded = ShakillaRichWidgetStore.loadRoundedWidgetBitmap(context)
                    if (loaded != null) {
                        customBitmap = loaded.first
                        titleText = "📸 Foto Kustom Ketua"
                        subtitleText = "Aktif dari ${loaded.second} • Ketuk buat buka app"
                        detailText = "Kamera 📷 & Galeri 🖼️ Ketua Shakilla"
                        badgeText = loaded.second
                    } else {
                        titleText = "📸 Foto Kustom (${size.label})"
                        subtitleText = "Pilih foto dari Kamera atau Galeri di Setelan!"
                        detailText = "Belum ada foto • Ketuk Setelan → Widget Foto Kustom"
                        badgeText = "Kamera/Galeri"
                    }
                    actionButtonText = "Foto 🔄"
                }
            }

            if (customBitmap != null) {
                views.setImageViewBitmap(R.id.widget_rich_image, customBitmap)
            } else {
                views.setImageViewResource(R.id.widget_rich_image, theme.artDrawableRes)
            }

            views.setTextViewText(R.id.widget_rich_title, titleText)
            views.setTextViewText(R.id.widget_rich_subtitle, subtitleText)
            views.setTextViewText(R.id.widget_rich_badge, badgeText)
            views.setTextViewText(R.id.widget_rich_action_button, actionButtonText)
            if (size == ShakillaWidgetSize.PANJANG) {
                views.setTextViewText(R.id.widget_rich_detail, detailText)
            }

            val launchIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val openAppPendingIntent = PendingIntent.getActivity(
                context,
                appWidgetId + 10_000,
                launchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_rich_root, openAppPendingIntent)

            val cycleIntent = Intent(context, Class.forName(theme.providerClassName(size))).apply {
                action = ACTION_RICH_WIDGET_CYCLE
                putExtra(EXTRA_RICH_WIDGET_ID, appWidgetId)
                putExtra(EXTRA_RICH_THEME_NAME, theme.name)
            }
            val cyclePendingIntent = PendingIntent.getBroadcast(
                context,
                appWidgetId + 80_000 + theme.ordinal * 1000 + size.ordinal * 100,
                cycleIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_rich_action_button, cyclePendingIntent)

            appWidgetManager.updateAppWidget(appWidgetId, views)
            customBitmap?.recycle()
        }
    }
}

class DroneTikarMediumWidgetProvider : BaseShakillaRichWidgetProvider(
    ShakillaRichWidgetTheme.DRONE_TIKAR,
    ShakillaWidgetSize.MEDIUM
)

class DroneTikarPanjangWidgetProvider : BaseShakillaRichWidgetProvider(
    ShakillaRichWidgetTheme.DRONE_TIKAR,
    ShakillaWidgetSize.PANJANG
)

class MametchiMediumWidgetProvider : BaseShakillaRichWidgetProvider(
    ShakillaRichWidgetTheme.MAMETCHI,
    ShakillaWidgetSize.MEDIUM
)

class MametchiPanjangWidgetProvider : BaseShakillaRichWidgetProvider(
    ShakillaRichWidgetTheme.MAMETCHI,
    ShakillaWidgetSize.PANJANG
)

class HafalankuMediumWidgetProvider : BaseShakillaRichWidgetProvider(
    ShakillaRichWidgetTheme.HAFALANKU,
    ShakillaWidgetSize.MEDIUM
)

class HafalankuPanjangWidgetProvider : BaseShakillaRichWidgetProvider(
    ShakillaRichWidgetTheme.HAFALANKU,
    ShakillaWidgetSize.PANJANG
)

class FotoKustomMediumWidgetProvider : BaseShakillaRichWidgetProvider(
    ShakillaRichWidgetTheme.FOTO_KUSTOM,
    ShakillaWidgetSize.MEDIUM
)

class FotoKustomPanjangWidgetProvider : BaseShakillaRichWidgetProvider(
    ShakillaRichWidgetTheme.FOTO_KUSTOM,
    ShakillaWidgetSize.PANJANG
)
