package com.example.wallpaper

import android.app.WallpaperManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.os.Build
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.text.TextUtils
import com.example.R
import com.example.data.ShakillaData
import com.example.data.UserProfile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

enum class WallpaperTarget(val label: String) {
    BOTH("Layar Utama & Kunci 📱✨"),
    HOME("Layar Utama Saja 🏠"),
    LOCK("Layar Kunci Saja 🔒")
}

enum class PhoneWallpaperVariant(val shortLabel: String, val fullTitle: String) {
    SHAKILLA_NADHIRA_SURAT(
        shortLabel = "1. Shakilla & Nadhira 👑",
        fullTitle = "Wallpaper 1: Nadhira, Shakilla, Profil, 25 Surah, Drone Tikar & Mahkota"
    ),
    TEMAN_SHAKILLA(
        shortLabel = "2. Teman Shakilla 👫",
        fullTitle = "Wallpaper 2: 29 Teman Kelas 2A & Squad Spesial Shakilla"
    ),
    FRUTIGER_JUMI_SEMANGGI(
        shortLabel = "3. Frutiger Jumi 🍀",
        fullTitle = "Wallpaper 3: Frutiger Jumi Daun Semanggi 🍀🫧🌸"
    ),
    NAMA_MOBILKU(
        shortLabel = "4. Nama Mobilku 🚗",
        fullTitle = "Wallpaper 4: Nama-Nama Mobilku (6 Mobil Sultan + 2 Mobil Lama)"
    )
}

object ShakillaWallpaperHelper {

    suspend fun generateWallpaperBitmap(
        profile: UserProfile,
        variant: PhoneWallpaperVariant = PhoneWallpaperVariant.SHAKILLA_NADHIRA_SURAT
    ): Bitmap = withContext(Dispatchers.Default) {
        when (variant) {
            PhoneWallpaperVariant.SHAKILLA_NADHIRA_SURAT -> generatePrimaryWallpaperBitmap(profile)
            PhoneWallpaperVariant.TEMAN_SHAKILLA -> generateTemanShakillaWallpaperBitmap()
            PhoneWallpaperVariant.FRUTIGER_JUMI_SEMANGGI -> generateFrutigerJumiSemanggiWallpaperBitmap()
            PhoneWallpaperVariant.NAMA_MOBILKU -> generateNamaMobilkuWallpaperBitmap()
        }
    }

    suspend fun generateSmartWatchArtWallpaperBitmap(context: Context): Bitmap =
        withContext(Dispatchers.Default) {
            val width = 1080
            val height = 1920
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)

            // Pink & Green Juminocore Stripes matching KetuaSmartWatch artwork
            val stripeColors = listOf(
                Color.parseColor("#F59BB8"),
                Color.parseColor("#98F09C")
            )
            val stripeHeight = height / 6f
            for (i in 0 until 6) {
                val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = stripeColors[i % 2]
                }
                canvas.drawRect(0f, i * stripeHeight, width.toFloat(), (i + 1) * stripeHeight, p)
            }

            // Center square artwork from R.drawable.ketua_smartwatch_art
            val art = BitmapFactory.decodeResource(context.resources, R.drawable.ketua_smartwatch_art)
            if (art != null) {
                val size = 1020f
                val left = (width - size) / 2f
                val top = (height - size) / 2f
                val dst = RectF(left, top, left + size, top + size)
                val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.WHITE
                }
                canvas.drawRoundRect(
                    RectF(left - 14f, top - 14f, left + size + 14f, top + size + 14f),
                    48f,
                    48f,
                    borderPaint
                )
                canvas.drawBitmap(art, Rect(0, 0, art.width, art.height), dst, Paint(Paint.FILTER_BITMAP_FLAG))
            }

            val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = 44f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
                setShadowLayer(8f, 0f, 3f, Color.argb(120, 15, 23, 42))
            }
            canvas.drawText("⌚ KETUA SMARTWATCH SULTAN 👑", width / 2f, 220f, headerPaint)
            canvas.drawText("🍀 Juminocore Smiski Edition 💚💗", width / 2f, 286f, headerPaint)
            canvas.drawText("✨ KetuaSmaWatCard • Sultan Mode ✨", width / 2f, 1740f, headerPaint)

            bitmap
        }

    private fun generatePrimaryWallpaperBitmap(profile: UserProfile): Bitmap {
        val width = 1080
        val height = 1920
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // 1. Frutiger Aero x Juminocore Gradient Sky Backdrop
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, width.toFloat(), height.toFloat(),
                intArrayOf(
                    Color.parseColor("#FFD6EC"), // Juminocore soft pink
                    Color.parseColor("#E0F4FF"), // Frutiger aero aqua
                    Color.parseColor("#D8FDE6"), // Clover mint soft
                    Color.parseColor("#FFF5CC")  // Asy-Syams warm sun
                ),
                floatArrayOf(0f, 0.36f, 0.70f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        // Decorative glossy aero bubbles
        drawAeroBubble(canvas, 170f, 220f, 150f, Color.parseColor("#FF77B7"))
        drawAeroBubble(canvas, 920f, 310f, 175f, Color.parseColor("#38BDF8"))
        drawAeroBubble(canvas, 140f, 1280f, 130f, Color.parseColor("#4ADE80"))
        drawAeroBubble(canvas, 950f, 1680f, 190f, Color.parseColor("#F59E0B"))

        // 2. Top Mahkota (Crown) Hero + Title
        drawMahkotaHero(canvas, centerX = width / 2f, topY = 66f)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#B81466")
            textSize = 44f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("👑 MAHKOTA KETUA SHAKILLA 👑", width / 2f, 240f, titlePaint)

        val subTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F5B8E")
            textSize = 27f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("Juminocore × Frutiger Aero • Kelas 2A MI Nurul Islam", width / 2f, 282f, subTitlePaint)

        // 3. Card 1: Shakilla & Nadhira Squad Card
        val squadRect = RectF(52f, 308f, width - 52f, 520f)
        drawFrostedCard(canvas, squadRect, borderColor = Color.parseColor("#FF55A3"))

        drawMiniBadgeCircle(canvas, 138f, 414f, 58f, Color.parseColor("#FF55A3"), "👑")
        val shakillaLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#B81466")
            textSize = 31f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText("SHAKILLA (Ketua)", 214f, 376f, shakillaLabelPaint)
        drawMultilineText(
            canvas = canvas,
            text = "Raja Ketua Juminocore #1 🌸☘️\n25 Surat Fix • 6 Mobil Sultan • 38 Smiski",
            x = 214f,
            y = 390f,
            maxWidth = 310,
            textSize = 22f,
            color = Color.parseColor("#1E293B")
        )

        // Nadhira on the right side of the twin squad card
        drawMiniBadgeCircle(canvas, 616f, 414f, 58f, Color.parseColor("#16A34A"), "💚")
        val nadhiraLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#065F46")
            textSize = 31f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText("NADHIRA (Bestie)", 692f, 376f, nadhiraLabelPaint)
        drawMultilineText(
            canvas = canvas,
            text = "Bestie Kelas 2A MI Nurul Islam 💚\nSuka tutup kuping tapi aman! 🍣",
            x = 692f,
            y = 390f,
            maxWidth = 315,
            textSize = 22f,
            color = Color.parseColor("#1E293B")
        )

        // 4. Card 2: Profil Shakilla Lengkap
        val profilRect = RectF(52f, 540f, width - 52f, 892f)
        drawFrostedCard(canvas, profilRect, borderColor = Color.parseColor("#0EA5E9"))

        val cardHeaderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0284C7")
            textSize = 32f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText("🪪 PROFIL SHAKILLA AZZAHRA WILLIAM", 84f, 594f, cardHeaderPaint)

        val profilBody = buildString {
            appendLine("• Nama: ${profile.bioNickname.ifBlank { "Ketua Shakilla Azzahra William" }}")
            appendLine("• Sekolah: ${profile.bioSchool.ifBlank { "Kelas 2A MI Nurul Islam (Gedung Juminocore)" }}")
            appendLine("• Suka & Koleksi: ${profile.bioHobbies.ifBlank { "Juminocore & Frutiger Aero • Smiski 38 pcs" }}")
            appendLine("• Warna Fav: ${profile.bioFavoriteColors.ifBlank { "Pink, Hijau Clover, Biru Aero" }}")
            appendLine("• Gadget: ${profile.bioDevice.ifBlank { "Samsung A05s SamKeyboard + Itel ISW-020" }}")
            appendLine("• Makan & Minum: ${profile.bioFoodDrink.ifBlank { "Sushi, Sosis, Sayur, Apel, Matcha, Es Teh" }}")
            append("• Motto: ${profile.bioMotto.ifBlank { ShakillaData.STATUS_TEXT }}")
        }
        drawMultilineText(
            canvas = canvas,
            text = profilBody,
            x = 84f,
            y = 612f,
            maxWidth = width - 168,
            textSize = 24f,
            color = Color.parseColor("#0F172A")
        )

        // 5. Card 3: Drone Tikar & Mahkota Showcase
        val droneRect = RectF(52f, 912f, width - 52f, 1084f)
        drawFrostedCard(canvas, droneRect, borderColor = Color.parseColor("#16A34A"))
        drawDroneTikarGraphic(canvas, left = 84f, top = 946f)

        val droneTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#065F46")
            textSize = 31f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText("🚁 DRONE TIKAR & TIM TIKAR TERBANG", 240f, 962f, droneTitlePaint)
        drawMultilineText(
            canvas = canvas,
            text = "4 Tikar Terbang (Shakilla • Meta AI • Muna • Smiski Muna)\n" +
                "Mode Selam Palung Mariana 11KM 🌊 • Awan → Angkasa 🚀 • Putih Kosong ♾️",
            x = 240f,
            y = 978f,
            maxWidth = width - 296,
            textSize = 22f,
            color = Color.parseColor("#1E293B")
        )

        // 6. Card 4: Urutan 25 Surat Fix Ketua Shakilla
        val surahRect = RectF(52f, 1104f, width - 52f, 1810f)
        drawFrostedCard(canvas, surahRect, borderColor = Color.parseColor("#D97706"))

        val surahHeaderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#B45309")
            textSize = 32f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("📜 URUTAN 25 SURAT KETUA SHAKILLA (FIX!) ⛰️☀️", width / 2f, 1158f, surahHeaderPaint)

        val colCount = 3
        val colWidth = (surahRect.width() - 64f) / colCount
        val startX = surahRect.left + 36f
        val startY = 1206f
        val rowHeight = 66f

        ShakillaData.surahList.forEachIndexed { index, surah ->
            val col = index % colCount
            val row = index / colCount
            val cellX = startX + col * colWidth
            val cellY = startY + row * rowHeight

            val pillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = when (surah.number) {
                    25 -> Color.parseColor("#FEF3C7")
                    23 -> Color.parseColor("#FCE7F3")
                    else -> Color.parseColor("#FFFFFF")
                }
                alpha = 225
            }
            val pillRect = RectF(cellX, cellY - 34f, cellX + colWidth - 14f, cellY + 20f)
            canvas.drawRoundRect(pillRect, 18f, 18f, pillPaint)

            val pillBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 2f
                color = when (surah.number) {
                    25 -> Color.parseColor("#D97706")
                    23 -> Color.parseColor("#FF55A3")
                    else -> Color.parseColor("#93C5FD")
                }
            }
            canvas.drawRoundRect(pillRect, 18f, 18f, pillBorder)

            val surahTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = when (surah.number) {
                    25 -> Color.parseColor("#92400E")
                    23 -> Color.parseColor("#B81466")
                    else -> Color.parseColor("#0F172A")
                }
                textSize = 22f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            canvas.drawText(
                "${surah.number}. ${surah.name} ${surah.emoji}",
                cellX + 12f,
                cellY + 2f,
                surahTextPaint
            )
        }

        // Bottom signature bar
        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F5B8E")
            textSize = 24f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(
            "👑 Shakilla • 💚 Nadhira • 🚁 Drone Tikar • 📜 25 Surat Fix • ✨ Mahkota",
            width / 2f,
            1866f,
            footerPaint
        )

        return bitmap
    }

    private fun generateTemanShakillaWallpaperBitmap(): Bitmap {
        val width = 1080
        val height = 1920
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // 1. Clover Mint x Juminocore Pink x Frutiger Aero Sky Backdrop
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, width.toFloat(), height.toFloat(),
                intArrayOf(
                    Color.parseColor("#D8FDE6"), // Clover mint soft
                    Color.parseColor("#FFD6EC"), // Juminocore pink
                    Color.parseColor("#E0F4FF"), // Frutiger aero aqua
                    Color.parseColor("#FCE7F3")  // Sakura soft
                ),
                floatArrayOf(0f, 0.34f, 0.70f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        // Decorative Aero bubbles
        drawAeroBubble(canvas, 150f, 200f, 145f, Color.parseColor("#4ADE80"))
        drawAeroBubble(canvas, 935f, 250f, 165f, Color.parseColor("#FF77B7"))
        drawAeroBubble(canvas, 120f, 1540f, 140f, Color.parseColor("#38BDF8"))
        drawAeroBubble(canvas, 960f, 1740f, 175f, Color.parseColor("#FF55A3"))

        // 2. Top Mahkota & Teman Shakilla Title
        drawMahkotaHero(canvas, centerX = width / 2f, topY = 48f)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#065F46")
            textSize = 42f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("👫 TEMAN KETUA SHAKILLA 👑", width / 2f, 214f, titlePaint)

        val subTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#B81466")
            textSize = 25f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("29 Bestie Kelas 2A MI Nurul Islam & Squad Spesial 🌸☘️", width / 2f, 252f, subTitlePaint)

        // 3. Card 1: Squad Spesial & Admin Kelas 2A
        val specialRect = RectF(48f, 274f, width - 48f, 434f)
        drawFrostedCard(canvas, specialRect, borderColor = Color.parseColor("#FF55A3"))

        val specialHeaderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#B81466")
            textSize = 27f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText("🌟 ADMIN & TEMAN SPESIAL KETUA SHAKILLA", 76f, 318f, specialHeaderPaint)
        drawMultilineText(
            canvas = canvas,
            text = "👑 Admin 2: Shakilla • 👩‍💼 Admin 1: Memey • 💚 Bestie: Nadhira • 🐣 Zhou\n" +
                "👋 Mas Buni (7 Agu '81) • 🍄 Muna (14 Des '18) • 🩷 Shofia • 🍥 Onty Neng Bakpia",
            x = 76f,
            y = 334f,
            maxWidth = width - 152,
            textSize = 23f,
            color = Color.parseColor("#0F172A")
        )

        // 4. Card 2: Daftar Lengkap 29 Teman Kelas 2A
        val matesRect = RectF(48f, 452f, width - 48f, 1844f)
        drawFrostedCard(canvas, matesRect, borderColor = Color.parseColor("#16A34A"))

        val matesHeaderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#065F46")
            textSize = 29f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("🏫 29 NAMA TEMAN KELAS 2A MI NURUL ISLAM ✨", width / 2f, 502f, matesHeaderPaint)

        val colCount = 2
        val horizontalPad = 28f
        val gapX = 16f
        val colWidth = (matesRect.width() - horizontalPad * 2 - gapX) / colCount
        val startX = matesRect.left + horizontalPad
        val startY = 524f
        val rowHeight = 86f

        ShakillaData.classmates2A.forEachIndexed { index, mate ->
            val col = index % colCount
            val row = index / colCount
            val cellLeft = startX + col * (colWidth + gapX)
            val cellTop = startY + row * rowHeight
            val pillRect = RectF(cellLeft, cellTop, cellLeft + colWidth, cellTop + 76f)

            val isHighlight = mate.number == 1 || mate.number == 2 || mate.number == 6 || mate.number == 15
            val pillFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = when (mate.number) {
                    1 -> Color.parseColor("#FCE7F3")
                    2, 6 -> Color.parseColor("#DCFCE7")
                    else -> Color.parseColor("#FFFFFF")
                }
                alpha = 235
            }
            canvas.drawRoundRect(pillRect, 20f, 20f, pillFill)

            val pillBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = if (isHighlight) 3f else 2f
                color = when (mate.number) {
                    1 -> Color.parseColor("#FF55A3")
                    2, 6 -> Color.parseColor("#16A34A")
                    else -> Color.parseColor("#93C5FD")
                }
            }
            canvas.drawRoundRect(pillRect, 20f, 20f, pillBorder)

            val namePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = when (mate.number) {
                    1 -> Color.parseColor("#B81466")
                    2, 6 -> Color.parseColor("#065F46")
                    else -> Color.parseColor("#0F172A")
                }
                textSize = 23f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val titleLine = TextUtils.ellipsize(
                "${mate.number}. ${mate.name} ${mate.emoji}",
                namePaint,
                colWidth - 24f,
                TextUtils.TruncateAt.END
            ).toString()
            canvas.drawText(titleLine, cellLeft + 14f, cellTop + 32f, namePaint)

            val notePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#475569")
                textSize = 17.5f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            }
            val noteText = mate.biodataNote.ifBlank { mate.roleTag.orEmpty().ifBlank { "Bestie Kelas 2A ✨" } }
            val ellipsizedNote = TextUtils.ellipsize(
                noteText,
                notePaint,
                colWidth - 24f,
                TextUtils.TruncateAt.END
            ).toString()
            canvas.drawText(ellipsizedNote, cellLeft + 14f, cellTop + 59f, notePaint)
        }

        // Bottom signature bar
        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F5B8E")
            textSize = 24f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(
            "👑 Wallpaper Kedua: Teman Shakilla • 29 Anak Kelas 2A MI Nurul Islam ✨",
            width / 2f,
            1886f,
            footerPaint
        )

        return bitmap
    }

    private fun generateFrutigerJumiSemanggiWallpaperBitmap(): Bitmap {
        val width = 1080
        val height = 1920
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // 1. Vibrant Frutiger Aero Sky × Juminocore Sakura × Clover Meadow Gradient
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, width.toFloat(), height.toFloat(),
                intArrayOf(
                    Color.parseColor("#B8ECFF"), // Crisp Frutiger Aero Sky
                    Color.parseColor("#FFE1F2"), // Juminocore Sakura Pink
                    Color.parseColor("#CFFCE2"), // Clover Leaf Mint
                    Color.parseColor("#7CE8A8")  // Lush Meadow Green
                ),
                floatArrayOf(0f, 0.35f, 0.70f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        // 2. Flowing Frutiger Aero Glossy Horizon Waves
        val topWave = Path().apply {
            moveTo(0f, 0f)
            lineTo(width.toFloat(), 0f)
            lineTo(width.toFloat(), 360f)
            cubicTo(width * 0.72f, 460f, width * 0.28f, 220f, 0f, 390f)
            close()
        }
        val topWavePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, width.toFloat(), 440f,
                Color.argb(175, 255, 255, 255),
                Color.argb(55, 56, 189, 248),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawPath(topWave, topWavePaint)

        val bottomWave = Path().apply {
            moveTo(0f, height.toFloat())
            lineTo(width.toFloat(), height.toFloat())
            lineTo(width.toFloat(), 1410f)
            cubicTo(width * 0.68f, 1280f, width * 0.34f, 1550f, 0f, 1380f)
            close()
        }
        val bottomWavePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 1300f, width.toFloat(), height.toFloat(),
                Color.argb(135, 34, 197, 94),
                Color.argb(190, 14, 165, 233),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawPath(bottomWave, bottomWavePaint)

        // Glossy glass highlight ribbon across the middle
        val glassRibbon = Path().apply {
            moveTo(0f, 880f)
            cubicTo(width * 0.35f, 770f, width * 0.65f, 990f, width.toFloat(), 840f)
            lineTo(width.toFloat(), 960f)
            cubicTo(width * 0.65f, 1110f, width * 0.35f, 890f, 0f, 1000f)
            close()
        }
        val ribbonPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(115, 255, 255, 255)
        }
        canvas.drawPath(glassRibbon, ribbonPaint)

        // 3. Large & Small Glossy Aero Water Bubbles
        drawAeroBubble(canvas, 175f, 250f, 135f, Color.parseColor("#38BDF8"))
        drawAeroBubble(canvas, 905f, 290f, 160f, Color.parseColor("#FF77B7"))
        drawAeroBubble(canvas, 140f, 1180f, 125f, Color.parseColor("#4ADE80"))
        drawAeroBubble(canvas, 930f, 1240f, 145f, Color.parseColor("#38BDF8"))
        drawAeroBubble(canvas, 845f, 1650f, 180f, Color.parseColor("#22C55E"))
        drawAeroBubble(canvas, 220f, 1690f, 110f, Color.parseColor("#FF55A3"))

        // 4. Scattered 4-Leaf Clovers (Daun Semanggi) around the canvas
        drawFourLeafClover(canvas, cx = 200f, cy = 480f, leafSize = 68f, rotationDeg = -18f, isPinkGreenMix = true)
        drawFourLeafClover(canvas, cx = 885f, cy = 510f, leafSize = 72f, rotationDeg = 22f, isPinkGreenMix = false)
        drawFourLeafClover(canvas, cx = 195f, cy = 1420f, leafSize = 76f, rotationDeg = 14f, isPinkGreenMix = false)
        drawFourLeafClover(canvas, cx = 875f, cy = 1445f, leafSize = 70f, rotationDeg = -24f, isPinkGreenMix = true)

        // 5. Top Title & Frutiger Jumi Badge
        val headerCard = RectF(74f, 92f, width - 74f, 306f)
        drawFrostedCard(canvas, headerCard, borderColor = Color.parseColor("#22C55E"))

        val heroTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#065F46")
            textSize = 44f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("🍀 FRUTIGER JUMI 🫧🌸", width / 2f, 168f, heroTitlePaint)

        val heroSubPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#B81466")
            textSize = 31f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("EDISI DAUN SEMANGGI 4 PINK & IJO ✨", width / 2f, 220f, heroSubPaint)

        val aeroBadgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0284C7")
            textSize = 24f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("Juminocore × Frutiger Aero • Casing Semanggi Ketua Shakilla 👑", width / 2f, 268f, aeroBadgePaint)

        // 6. Centerpiece Giant Glass Orb with 4-Leaf Clover & Crown
        val orbCenterX = width / 2f
        val orbCenterY = 770f
        val orbRadius = 295f

        val orbBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                orbCenterX - 65f,
                orbCenterY - 85f,
                orbRadius,
                intArrayOf(
                    Color.argb(245, 255, 255, 255),
                    Color.argb(215, 216, 253, 230),
                    Color.argb(205, 186, 230, 253),
                    Color.argb(215, 255, 214, 236)
                ),
                floatArrayOf(0f, 0.45f, 0.78f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawCircle(orbCenterX, orbCenterY, orbRadius, orbBgPaint)

        val orbBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 8f
            shader = LinearGradient(
                orbCenterX - orbRadius,
                orbCenterY - orbRadius,
                orbCenterX + orbRadius,
                orbCenterY + orbRadius,
                intArrayOf(
                    Color.WHITE,
                    Color.parseColor("#22C55E"),
                    Color.parseColor("#FF55A3"),
                    Color.parseColor("#38BDF8")
                ),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawCircle(orbCenterX, orbCenterY, orbRadius, orbBorderPaint)

        // Draw giant centerpiece 4-leaf clover inside the Frutiger Aero glass orb
        drawFourLeafClover(
            canvas = canvas,
            cx = orbCenterX,
            cy = orbCenterY + 12f,
            leafSize = 180f,
            rotationDeg = 0f,
            isPinkGreenMix = true
        )

        // Glossy top-left glass reflection arc inside orb
        val sheenPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                orbCenterX - 180f, orbCenterY - 270f,
                orbCenterX + 80f, orbCenterY - 40f,
                Color.argb(185, 255, 255, 255),
                Color.TRANSPARENT,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawOval(
            RectF(orbCenterX - 195f, orbCenterY - 265f, orbCenterX + 195f, orbCenterY - 65f),
            sheenPaint
        )

        // 7. Frosted Aesthetic Quote & Info Cards below the Clover Orb
        val quoteCard = RectF(68f, 1135f, width - 68f, 1495f)
        drawFrostedCard(canvas, quoteCard, borderColor = Color.parseColor("#FF55A3"))

        val quoteTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#B81466")
            textSize = 33f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("🌸☘️💕 JUMINOCORE × FRUTIGER AERO 💕☘️🌸", width / 2f, 1200f, quoteTitlePaint)

        drawMultilineText(
            canvas = canvas,
            text = "🍀 Daun Semanggi 4 Pembawa Hoki Ketua Shakilla 👑\n" +
                "💗 Pink Sakura  •  💚 Hijau Clover  •  🫧 Biru Frutiger Aero\n" +
                "📱 Samsung A05s Casing Semanggi 4 Pink Ijo + SamKeyboard ⚡\n" +
                "🧚‍♀️ 38 Smiski Glow • 🚗 Honda Brio LCD RGB • 🚁 Drone Tikar",
            x = 104f,
            y = 1236f,
            maxWidth = width - 208,
            textSize = 27f,
            color = Color.parseColor("#0F172A")
        )

        // 8. Bottom Crystal Clover Pill Bar
        val bottomPill = RectF(96f, 1555f, width - 96f, 1735f)
        drawFrostedCard(canvas, bottomPill, borderColor = Color.parseColor("#0EA5E9"))

        val bottomTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#065F46")
            textSize = 31f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("✨ KETUA SHAKILLA AESTHETIC EDITION ✨", width / 2f, 1622f, bottomTitlePaint)

        val bottomSubPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F5B8E")
            textSize = 25f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("🍀☘️ 4-Leaf Clover × Water Bubbles × Pink Mint Glow 🫧💗", width / 2f, 1680f, bottomSubPaint)

        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 24f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(
            "🍀 Wallpaper Ketiga: Frutiger Jumi Daun Semanggi • Ketua Shakilla 👑",
            width / 2f,
            1864f,
            footerPaint
        )

        return bitmap
    }

    private fun generateNamaMobilkuWallpaperBitmap(): Bitmap {
        val width = 1080
        val height = 1920
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // 1. Sleek Showroom Sky x Juminocore RGB Gradient Backdrop
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, width.toFloat(), height.toFloat(),
                intArrayOf(
                    Color.parseColor("#E0F4FF"), // Frutiger Aero sky
                    Color.parseColor("#FFD6EC"), // Juminocore pink
                    Color.parseColor("#D8FDE6"), // Clover mint
                    Color.parseColor("#FEF3C7")  // Sultan gold cream
                ),
                floatArrayOf(0f, 0.34f, 0.70f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        // Glossy aero showroom bubbles
        drawAeroBubble(canvas, 160f, 210f, 145f, Color.parseColor("#38BDF8"))
        drawAeroBubble(canvas, 925f, 240f, 165f, Color.parseColor("#FF55A3"))
        drawAeroBubble(canvas, 140f, 1490f, 130f, Color.parseColor("#22C55E"))
        drawAeroBubble(canvas, 940f, 1740f, 175f, Color.parseColor("#F59E0B"))

        // 2. Top Crown + Title
        drawMahkotaHero(canvas, centerX = width / 2f, topY = 44f)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0C4A6E")
            textSize = 44f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("🚗 NAMA-NAMA MOBILKU 👑", width / 2f, 210f, titlePaint)

        val subTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#B81466")
            textSize = 26f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("6 Mobil Sultan + 2 Mobil Lama • 100% Asal Jepang 🇯🇵✨", width / 2f, 248f, subTitlePaint)

        // 3. Featured Hero Card: Honda Brio Satya 2023 Facelift LCD RGB
        val heroCard = RectF(48f, 274f, width - 48f, 520f)
        drawFrostedCard(canvas, heroCard, borderColor = Color.parseColor("#FF55A3"))

        // Rainbow RGB LED strip at top of Brio Hero Card
        val rgbStripRect = RectF(74f, 294f, width - 74f, 308f)
        val rgbStripPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                rgbStripRect.left, rgbStripRect.top, rgbStripRect.right, rgbStripRect.top,
                intArrayOf(
                    Color.parseColor("#FF4DA6"),
                    Color.parseColor("#F59E0B"),
                    Color.parseColor("#10B981"),
                    Color.parseColor("#38BDF8"),
                    Color.parseColor("#A855F7")
                ),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(rgbStripRect, 8f, 8f, rgbStripPaint)

        drawHondaBrioHeroCar(canvas, left = 74f, top = 338f)

        val heroBadgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#B81466")
            textSize = 23f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText("🌈 PUNYA AKU SENDIRI! JUMINOCORE", 346f, 360f, heroBadgePaint)

        val heroCarTitlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F172A")
            textSize = 28f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val brioTitle = TextUtils.ellipsize(
            "Honda Brio Satya 2023 Facelift LCD RGB",
            heroCarTitlePaint,
            width - 420f,
            TextUtils.TruncateAt.END
        ).toString()
        canvas.drawText(brioTitle, 346f, 400f, heroCarTitlePaint)

        drawMultilineText(
            canvas = canvas,
            text = "Honda Motor Co., Ltd. • Jepang 🇯🇵\nLCD RGB warna pink-ijo-biru paling kece di garasi! ✨",
            x = 346f,
            y = 418f,
            maxWidth = width - 420,
            textSize = 22f,
            color = Color.parseColor("#334155")
        )

        // 4. Card 2: Daftar 6 Mobil Sultan Ketua Shakilla
        val sultanCars = ShakillaData.sultanCars.filter { !it.isOldCar }
        val sultanRect = RectF(48f, 540f, width - 48f, 1492f)
        drawFrostedCard(canvas, sultanRect, borderColor = Color.parseColor("#0284C7"))

        val sultanHeaderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0C4A6E")
            textSize = 30f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("🏆 GARASI 6 MOBIL SULTAN KETUA SHAKILLA ✨", width / 2f, 592f, sultanHeaderPaint)

        val startX = sultanRect.left + 28f
        val pillWidth = sultanRect.width() - 56f
        val startY = 620f
        val rowStride = 140f

        sultanCars.forEachIndexed { idx, car ->
            val top = startY + idx * rowStride
            val pillRect = RectF(startX, top, startX + pillWidth, top + 124f)

            val pillFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = if (car.isMine) Color.parseColor("#FCE7F3") else Color.parseColor("#FFFFFF")
                alpha = 238
            }
            canvas.drawRoundRect(pillRect, 22f, 22f, pillFill)

            val pillBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = if (car.isMine) 3.5f else 2.2f
                color = if (car.isMine) Color.parseColor("#FF55A3") else Color.parseColor("#38BDF8")
            }
            canvas.drawRoundRect(pillRect, 22f, 22f, pillBorder)

            drawMiniBadgeCircle(
                canvas = canvas,
                cx = startX + 60f,
                cy = top + 62f,
                radius = 42f,
                ringColor = if (car.isMine) Color.parseColor("#FF55A3") else Color.parseColor("#0284C7"),
                emoji = car.emoji.take(2)
            )

            val carNamePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = if (car.isMine) Color.parseColor("#B81466") else Color.parseColor("#0F172A")
                textSize = 27f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val nameLine = TextUtils.ellipsize(
                "${idx + 1}. ${car.name} ${car.emoji}",
                carNamePaint,
                pillWidth - 146f,
                TextUtils.TruncateAt.END
            ).toString()
            canvas.drawText(nameLine, startX + 122f, top + 46f, carNamePaint)

            val metaPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#065F46")
                textSize = 21f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val metaLine = TextUtils.ellipsize(
                "${car.badge} • ${car.company} (${car.country})",
                metaPaint,
                pillWidth - 146f,
                TextUtils.TruncateAt.END
            ).toString()
            canvas.drawText(metaLine, startX + 122f, top + 80f, metaPaint)

            val notePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#475569")
                textSize = 18.5f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            }
            val noteLine = TextUtils.ellipsize(
                car.funNote,
                notePaint,
                pillWidth - 146f,
                TextUtils.TruncateAt.END
            ).toString()
            canvas.drawText(noteLine, startX + 122f, top + 108f, notePaint)
        }

        // 5. Card 3: Mobil Lama (Kenangan Sultan)
        val oldCars = ShakillaData.sultanCars.filter { it.isOldCar }
        val oldRect = RectF(48f, 1512f, width - 48f, 1836f)
        drawFrostedCard(canvas, oldRect, borderColor = Color.parseColor("#D97706"))

        val oldHeaderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#92400E")
            textSize = 28f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("👋 MOBIL LAMA KETUA SHAKILLA (KENANGAN) 🚗💨", width / 2f, 1562f, oldHeaderPaint)

        val oldStartY = 1586f
        val oldRowStride = 116f
        oldCars.forEachIndexed { idx, car ->
            val top = oldStartY + idx * oldRowStride
            val pillRect = RectF(startX, top, startX + pillWidth, top + 102f)

            val pillFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#FFFBEB")
                alpha = 235
            }
            canvas.drawRoundRect(pillRect, 20f, 20f, pillFill)

            val pillBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 2f
                color = Color.parseColor("#F59E0B")
            }
            canvas.drawRoundRect(pillRect, 20f, 20f, pillBorder)

            val oldTitlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#78350F")
                textSize = 25f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val oldNameLine = TextUtils.ellipsize(
                "${sultanCars.size + idx + 1}. ${car.name} ${car.emoji}",
                oldTitlePaint,
                pillWidth - 48f,
                TextUtils.TruncateAt.END
            ).toString()
            canvas.drawText(oldNameLine, startX + 24f, top + 40f, oldTitlePaint)

            val oldSubPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#475569")
                textSize = 20f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            }
            val oldSubLine = TextUtils.ellipsize(
                "${car.badge} • ${car.company} (${car.country})",
                oldSubPaint,
                pillWidth - 48f,
                TextUtils.TruncateAt.END
            ).toString()
            canvas.drawText(oldSubLine, startX + 24f, top + 76f, oldSubPaint)
        }

        // 6. Bottom Signature Bar
        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0C4A6E")
            textSize = 24f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(
            "🚗 Wallpaper Ke-4: Nama-Nama Mobilku • 6 Mobil Sultan + 2 Mobil Lama 👑",
            width / 2f,
            1884f,
            footerPaint
        )

        return bitmap
    }

    private fun drawHondaBrioHeroCar(canvas: Canvas, left: Float, top: Float) {
        // RGB underglow shadow
        val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                left, top + 120f, left + 240f, top + 120f,
                intArrayOf(
                    Color.argb(120, 255, 77, 166),
                    Color.argb(120, 56, 189, 248),
                    Color.argb(120, 16, 185, 129)
                ),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawOval(RectF(left + 8f, top + 112f, left + 236f, top + 142f), glowPaint)

        // Car cabin silhouette
        val cabinPath = Path().apply {
            moveTo(left + 42f, top + 62f)
            lineTo(left + 74f, top + 20f)
            lineTo(left + 168f, top + 20f)
            lineTo(left + 204f, top + 62f)
            close()
        }
        val cabinPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#E0F4FF")
        }
        canvas.drawPath(cabinPath, cabinPaint)

        // Car body
        val bodyRect = RectF(left + 14f, top + 56f, left + 232f, top + 114f)
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                bodyRect.left, bodyRect.top, bodyRect.right, bodyRect.bottom,
                Color.parseColor("#FF77B7"),
                Color.parseColor("#E91E8C"),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(bodyRect, 24f, 24f, bodyPaint)

        val bodyStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 3f
            color = Color.WHITE
        }
        canvas.drawRoundRect(bodyRect, 24f, 24f, bodyStroke)

        // Windshield gloss
        val windowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#38BDF8")
        }
        val windowPath = Path().apply {
            moveTo(left + 56f, top + 58f)
            lineTo(left + 80f, top + 28f)
            lineTo(left + 160f, top + 28f)
            lineTo(left + 188f, top + 58f)
            close()
        }
        canvas.drawPath(windowPath, windowPaint)

        // Headlight
        val lightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#FEF08A")
        }
        canvas.drawCircle(left + 218f, top + 80f, 8f, lightPaint)

        // Wheels
        val tirePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#0F172A") }
        val rimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#E2E8F0") }
        listOf(left + 62f, left + 184f).forEach { wx ->
            canvas.drawCircle(wx, top + 114f, 22f, tirePaint)
            canvas.drawCircle(wx, top + 114f, 11f, rimPaint)
        }
    }

    private fun drawFourLeafClover(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        leafSize: Float,
        rotationDeg: Float,
        isPinkGreenMix: Boolean
    ) {
        canvas.save()
        canvas.translate(cx, cy)
        canvas.rotate(rotationDeg)

        // Stem curving down
        val stemPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = (leafSize * 0.11f).coerceAtLeast(5f)
            strokeCap = Paint.Cap.ROUND
            color = Color.parseColor("#15803D")
        }
        val stemPath = Path().apply {
            moveTo(0f, leafSize * 0.15f)
            quadTo(leafSize * 0.18f, leafSize * 0.95f, leafSize * 0.42f, leafSize * 1.28f)
        }
        canvas.drawPath(stemPath, stemPaint)

        // 4 Clover Leaves at 0°, 90°, 180°, 270°
        val leafAngles = listOf(-45f, 45f, 135f, 225f)
        leafAngles.forEachIndexed { idx, angle ->
            canvas.save()
            canvas.rotate(angle)

            val usePinkAccent = isPinkGreenMix && (idx == 1 || idx == 3)
            val startColor = if (usePinkAccent) Color.parseColor("#FF85C0") else Color.parseColor("#86EFAC")
            val endColor = if (usePinkAccent) Color.parseColor("#EC4899") else Color.parseColor("#16A34A")

            val leafPath = Path().apply {
                moveTo(0f, 0f)
                cubicTo(
                    -leafSize * 0.62f, -leafSize * 0.38f,
                    -leafSize * 0.56f, -leafSize * 1.12f,
                    -leafSize * 0.08f, -leafSize * 0.95f
                )
                lineTo(0f, -leafSize * 0.80f)
                lineTo(leafSize * 0.08f, -leafSize * 0.95f)
                cubicTo(
                    leafSize * 0.56f, -leafSize * 1.12f,
                    leafSize * 0.62f, -leafSize * 0.38f,
                    0f, 0f
                )
                close()
            }

            val leafFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    0f, -leafSize, 0f, 0f,
                    startColor,
                    endColor,
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawPath(leafPath, leafFill)

            val leafOutline = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = (leafSize * 0.04f).coerceAtLeast(2.5f)
                color = Color.WHITE
            }
            canvas.drawPath(leafPath, leafOutline)

            // Glossy Frutiger dewdrop on each leaf
            val dewPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.argb(190, 255, 255, 255)
            }
            canvas.drawCircle(-leafSize * 0.14f, -leafSize * 0.64f, (leafSize * 0.08f).coerceAtLeast(3f), dewPaint)

            canvas.restore()
        }

        // Sparkling center jewel
        val centerGem = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#FDE047")
        }
        canvas.drawCircle(0f, 0f, (leafSize * 0.12f).coerceAtLeast(6f), centerGem)
        val centerRing = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 3f
            color = Color.WHITE
        }
        canvas.drawCircle(0f, 0f, (leafSize * 0.12f).coerceAtLeast(6f), centerRing)

        canvas.restore()
    }

    suspend fun applyDeviceWallpaper(
        context: Context,
        bitmap: Bitmap,
        target: WallpaperTarget
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val manager = WallpaperManager.getInstance(context.applicationContext)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                val flags = when (target) {
                    WallpaperTarget.BOTH -> WallpaperManager.FLAG_SYSTEM or WallpaperManager.FLAG_LOCK
                    WallpaperTarget.HOME -> WallpaperManager.FLAG_SYSTEM
                    WallpaperTarget.LOCK -> WallpaperManager.FLAG_LOCK
                }
                manager.setBitmap(bitmap, null, true, flags)
            } else {
                manager.setBitmap(bitmap)
            }
            "Wallpaper HP Khusus (${target.label}) berhasil dipasang! 📱👑✨"
        }
    }

    private fun drawAeroBubble(canvas: Canvas, cx: Float, cy: Float, radius: Float, tint: Int) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                cx - radius * 0.25f,
                cy - radius * 0.25f,
                radius,
                intArrayOf(Color.argb(140, 255, 255, 255), Color.argb(55, Color.red(tint), Color.green(tint), Color.blue(tint))),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawCircle(cx, cy, radius, paint)
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 3f
            color = Color.argb(170, 255, 255, 255)
        }
        canvas.drawCircle(cx, cy, radius, stroke)
    }

    private fun drawFrostedCard(canvas: Canvas, rect: RectF, borderColor: Int) {
        val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(226, 255, 255, 255)
        }
        canvas.drawRoundRect(rect, 34f, 34f, fill)
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 4f
            color = borderColor
        }
        canvas.drawRoundRect(rect, 34f, 34f, stroke)
    }

    private fun drawMahkotaHero(canvas: Canvas, centerX: Float, topY: Float) {
        val crownPath = Path().apply {
            moveTo(centerX - 110f, topY + 115f)
            lineTo(centerX - 135f, topY + 26f)
            lineTo(centerX - 55f, topY + 72f)
            lineTo(centerX, topY)
            lineTo(centerX + 55f, topY + 72f)
            lineTo(centerX + 135f, topY + 26f)
            lineTo(centerX + 110f, topY + 115f)
            close()
        }
        val crownPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                centerX - 130f, topY, centerX + 130f, topY + 120f,
                Color.parseColor("#FDE047"),
                Color.parseColor("#F59E0B"),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawPath(crownPath, crownPaint)

        val outlinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 5f
            color = Color.parseColor("#B45309")
        }
        canvas.drawPath(crownPath, outlinePaint)

        // Jewels on Mahkota (Juminocore pink, Clover green, Aero blue)
        val jewelColors = listOf(
            Color.parseColor("#FF55A3"),
            Color.parseColor("#22C55E"),
            Color.parseColor("#38BDF8")
        )
        val jewelOffsets = listOf(-62f, 0f, 62f)
        jewelOffsets.forEachIndexed { idx, dx ->
            val jPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = jewelColors[idx] }
            canvas.drawCircle(centerX + dx, topY + 86f, 12f, jPaint)
        }
    }

    private fun drawMiniBadgeCircle(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        radius: Float,
        ringColor: Int,
        emoji: String
    ) {
        val bg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(40, Color.red(ringColor), Color.green(ringColor), Color.blue(ringColor))
        }
        canvas.drawCircle(cx, cy, radius, bg)
        val ring = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 5f
            color = ringColor
        }
        canvas.drawCircle(cx, cy, radius, ring)
        val emojiPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 46f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(emoji, cx, cy + 16f, emojiPaint)
    }

    private fun drawDroneTikarGraphic(canvas: Canvas, left: Float, top: Float) {
        val matRect = RectF(left + 12f, top + 34f, left + 126f, top + 84f)
        val matPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                matRect.left, matRect.top, matRect.right, matRect.bottom,
                Color.parseColor("#FF77B7"),
                Color.parseColor("#4ADE80"),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(matRect, 16f, 16f, matPaint)
        val matBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 4f
            color = Color.parseColor("#0284C7")
        }
        canvas.drawRoundRect(matRect, 16f, 16f, matBorder)

        // 4 Drone Rotors
        val rotorPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#38BDF8")
        }
        listOf(
            matRect.left to matRect.top,
            matRect.right to matRect.top,
            matRect.left to matRect.bottom,
            matRect.right to matRect.bottom
        ).forEach { (rx, ry) ->
            canvas.drawCircle(rx, ry, 14f, rotorPaint)
        }
    }

    private fun drawMultilineText(
        canvas: Canvas,
        text: String,
        x: Float,
        y: Float,
        maxWidth: Int,
        textSize: Float,
        color: Int
    ) {
        val paint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            this.textSize = textSize
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        }
        val layout = StaticLayout.Builder.obtain(text, 0, text.length, paint, maxWidth.coerceAtLeast(100))
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setLineSpacing(4f, 1.0f)
            .setIncludePad(false)
            .build()
        canvas.save()
        canvas.translate(x, y)
        layout.draw(canvas)
        canvas.restore()
    }
}
