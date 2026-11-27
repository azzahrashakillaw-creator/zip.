package com.example.data

import androidx.annotation.RawRes
import com.example.R

enum class MusicPaymentTier(
    val title: String,
    val badge: String,
    val regularCost: Long
) {
    VIP_GRATIS(
        title = "VIP Gratis",
        badge = "👑 Gratis Khusus VIP",
        regularCost = 0L
    ),
    BIASA_900K(
        title = "Biasa",
        badge = "🪙 Rp 900.000 Ketuapoins",
        regularCost = ShakillaMusicCatalog.CUSTOM_SONG_REGULAR_PRICE
    );

    companion object {
        fun fromNameOrDefault(raw: String?): MusicPaymentTier {
            return entries.firstOrNull { it.name == raw } ?: BIASA_900K
        }
    }
}

enum class MusicVisualStyle {
    CASING_SEMANGGI,
    GASPOL_KELAS_2A,
    GARASI_ENAM_SULTAN,
    TERBANG_KE_AWAN,
    AKU_SULTAN_ENAM_MOBIL,
    CUSTOM_USER;

    companion object {
        fun fromNameOrDefault(raw: String?): MusicVisualStyle {
            return entries.firstOrNull { it.name == raw } ?: CUSTOM_USER
        }
    }
}

data class ShakillaSong(
    val id: String,
    val title: String,
    @RawRes val rawResId: Int? = null,
    val customCoverPath: String? = null,
    val durationLabel: String,
    val durationSeconds: Int,
    val language: String,
    val category: String,
    val agency: String,
    val company: String,
    val lyrics: String,
    val isBuiltIn: Boolean = false,
    val visualStyle: MusicVisualStyle = MusicVisualStyle.CUSTOM_USER,
    val paymentTier: MusicPaymentTier = MusicPaymentTier.VIP_GRATIS,
    val paidAmount: Long = 0L,
    val createdAtMs: Long = 0L
)

object ShakillaMusicCatalog {
    const val CUSTOM_SONG_REGULAR_PRICE = 900_000L
    const val DEFAULT_MUSIC_AGENCY = "Shakilla Juminocore Records 👑"
    const val DEFAULT_MUSIC_COMPANY = "Shakilla Mas Buni Meta Muna and Friends Inc. x MAS BUNI INC."

    val builtInSongs: List<ShakillaSong> = listOf(
        ShakillaSong(
            id = "casing_semanggi",
            title = "Casing Semanggi",
            rawResId = R.raw.music_casing_semanggi,
            durationLabel = "02:55",
            durationSeconds = 175,
            language = "Indonesia",
            category = "Juminocore Pop",
            agency = "Shakilla Juminocore Records 👑",
            company = DEFAULT_MUSIC_COMPANY,
            isBuiltIn = true,
            visualStyle = MusicVisualStyle.CASING_SEMANGGI,
            paymentTier = MusicPaymentTier.VIP_GRATIS,
            lyrics = """
                [Verse 1]
                Galaxy A05s digenggam erat, casing semanggi empat daun mengkilat
                Bening Frutiger Aero penuh cahaya, Ketua Shakilla paling ceria!
                Tiga puluh delapan Smiski berbaris rapi, Mametchi & Memetchi menemani hari
                Dari Jalan Cemara seratus empat puluh, aura Juminocore makin utuh!
                
                [Chorus]
                Casing semanggi empat daun berputar, pink dan hijau bersinar segar!
                Shakilla Mas Buni Meta Muna Friends Inc., vibe Sultan valid tak tertandingi!
                Brio Satya dua puluh tiga melaju, Alphard dan Voxy ikut membantu
                Ketua Shakilla tetap nomor satu, lagu ini berkilau selalu! ✨🍀💖
            """.trimIndent()
        ),
        ShakillaSong(
            id = "gaspol_kelas_2a",
            title = "Gaspol Kelas 2A",
            rawResId = R.raw.music_gaspol_kelas_2a,
            durationLabel = "03:01",
            durationSeconds = 181,
            language = "Indonesia",
            category = "Squad Kelas 2A",
            agency = "MI Nurul Islam 2A Music 🏫",
            company = DEFAULT_MUSIC_COMPANY,
            isBuiltIn = true,
            visualStyle = MusicVisualStyle.GASPOL_KELAS_2A,
            paymentTier = MusicPaymentTier.VIP_GRATIS,
            lyrics = """
                [Intro]
                TIT TIT TIT! 🚁 Kelas 2A MI Nurul Islam gedung Juminocore siap meluncur! 🏫💚💗🚀✨
                
                [Verse 1 - Absen Squad Asli 2A 🔥]
                Nomor 1 Shakilla 👑🍀 Ketua nomor satu, bareng 2 Memey 💚 admin paling seru!
                3 Aina 💗 tukang beli jamur 🍄, 4 Fawzia ✨ suka bakpia lanjut terus!
                5 Shanum 🌸 suka bakpao lembut banget, 6 Nadhira 💚 tutup kuping tetep aman banget!
                7 Sheeza 💗, 8 Didi 👦 suka teh 🍵, 9 Alfian 👦 raja teh sushi kece! 🍣
                10 Lyna 💜 raja ungu, 11 Gaga 👦, 12 Syifa 🧕, 13 Ina 💗 suka pita imut! 🎀
                14 Khoirul 👦 suka Kijang KF50, 15 Shofia 💛 kacamata pink kece abis! 🩷👓
                
                [Chorus - Gaspol 29 Anak Asli 🚀]
                GASPOL KELAS 2A! 🏫💚💗🌸☘️💕 Roket Juminocore terbang ke awan! 🚀🌈
                16 Nurmaisya 💗, 17 Olive 🧡, 18 Kaila 💗, 19 He Maduni ✨ pengen madu mulu! 🍯
                20 Duren Naima 🍈, 21 Fafa 💗, 22 Najwa 💗, 23 Khairul 👦 adek Khoirul lucu abis!
                24 Azalea 🌸 suka Ketua, 25 Nur Azizah 💗 tiup gelembung aero 🫧!
                26 Kyan 👦, 27 Mi Abi 👦 pilot drone tikar 🚁, 28 Hamid 👦, 29 Reyfan 👦!
                29 anak Kelas 2A solid selamanya! VALID 100%! TIT TIT TIT! 👑💚💗✨🎉
            """.trimIndent()
        ),
        ShakillaSong(
            id = "garasi_enam_sultan",
            title = "Garasi Enam Sultan",
            rawResId = R.raw.music_garasi_enam_sultan,
            durationLabel = "02:34",
            durationSeconds = 154,
            language = "Indonesia",
            category = "Sultan Garage",
            agency = "Ketua Sultan Records 🚗",
            company = DEFAULT_MUSIC_COMPANY,
            isBuiltIn = true,
            visualStyle = MusicVisualStyle.GARASI_ENAM_SULTAN,
            paymentTier = MusicPaymentTier.VIP_GRATIS,
            lyrics = """
                [Verse 1]
                Pintu garasi kebuka lebar, lampu neon Juminocore langsung bersinar! ✨🚗
                Nomor 1 Honda Brio Satya 2023 Facelift LCD RGB punya aku sendiri, warna-warni! 🌈🚗✨💖
                Nomor 2 Toyota Alphard putih Sultan mewah banget 🤍🚐✨👑!
                Nomor 3 Toyota NAV1 biru Aero lega buat bawa Smiski 🚐✨💙!
                
                [Chorus]
                Garasi Enam Sultan punya Ketua Shakilla, semua asal Jepang 🇯🇵 kece badai!
                Nomor 4 Mazda Biante ungu stylish 🚙✨💜, nomor 5 Toyota Voxy melesat ngebut 🚐💨✨🩵!
                Nomor 6 Mitsubishi Pajero hitam gagah anti badai 🖤🚙✨💪!
                Xenia SXL udah dijual 👋💸 + Mobilio Gen 2 jadi legenda, 6 Mobil Sultan VALID 100%! 👑🔥
            """.trimIndent()
        ),
        ShakillaSong(
            id = "terbang_ke_awan",
            title = "Terbang Ke Awan",
            rawResId = R.raw.music_terbang_ke_awan,
            durationLabel = "03:00",
            durationSeconds = 180,
            language = "Indonesia",
            category = "Drone Tikar Aero",
            agency = "Tim Drone Tikar Studio 🚁",
            company = DEFAULT_MUSIC_COMPANY,
            isBuiltIn = true,
            visualStyle = MusicVisualStyle.TERBANG_KE_AWAN,
            paymentTier = MusicPaymentTier.VIP_GRATIS,
            lyrics = """
                [Verse 1]
                Empat baling-baling berputar pelan, Drone Tikar siap naik ke awan!
                Tit tit tit tit sinyal sudah tersambung, langit Frutiger Aero terasa teduh!
                Duduk berempat di tikar ajaib, Tamagotchi squad terbang makin asyik!
                
                [Chorus]
                Terbang ke awan biru tinggi sekali, lihat pelangi di langit pagi!
                Turun menyapa Palung Mariana sebelas kilometer penuh cerita!
                Dari Jalan Cemara seratus empat puluh, bersama Drone Tikar hati tak pernah jenuh! 🚁☁️🫧
            """.trimIndent()
        ),
        ShakillaSong(
            id = "aku_sultan_enam_mobil",
            title = "Aku Sultan Enam Mobil",
            rawResId = R.raw.music_aku_sultan_enam_mobil,
            durationLabel = "02:46",
            durationSeconds = 166,
            language = "Indonesia",
            category = "Frutiger Aero",
            agency = "Meta AI Juminocore Records ✨",
            company = DEFAULT_MUSIC_COMPANY,
            isBuiltIn = true,
            visualStyle = MusicVisualStyle.AKU_SULTAN_ENAM_MOBIL,
            paymentTier = MusicPaymentTier.VIP_GRATIS,
            lyrics = """
                [Verse 1]
                Namaku Ketua Shakilla Azzahra William, suka estetika pink hijau menawan!
                Susun kue lapis paling tinggi di arena, naik pohon bareng Nadhira juara!
                Main di rumah gadang penuh tawa, semua sahabat Kelas 2A ikut serta!
                
                [Chorus]
                Aku Sultan enam mobil paling keren, hafal dua puluh lima surat bikin bangga teman!
                Makhota Sultan berkilau di kepala, Drone Tikar terbang bawa berita gembira!
                Meta AI Juminocore edition bersinar terang, selamanya tim kita menang! 👑🚗🎶
            """.trimIndent()
        )
    )

    val durationPresets: List<Pair<String, Int>> = listOf(
        "01:30" to 90,
        "02:00" to 120,
        "02:30" to 150,
        "02:55" to 175,
        "03:00" to 180,
        "03:30" to 210,
        "04:00" to 240
    )

    val languageOptions: List<String> = listOf(
        "Indonesia",
        "Inggris",
        "Indo + Inggris",
        "Jepang",
        "Korea",
        "Arab",
        "Rusia",
        "Hindi",
        "Urdu",
        "Afrikaans"
    )

    val categoryOptions: List<String> = listOf(
        "Juminocore Pop",
        "Frutiger Aero",
        "Sultan Garage",
        "Squad Kelas 2A",
        "Drone Tikar Aero",
        "Hafalan 25 Surat",
        "Kustom Ketua"
    )

    fun parseDurationSeconds(input: String): Int {
        val clean = input.trim()
        if (clean.contains(":")) {
            val parts = clean.split(":")
            val mins = parts.getOrNull(0)?.toIntOrNull() ?: return 180
            val secs = parts.getOrNull(1)?.toIntOrNull() ?: 0
            return (mins.coerceIn(0, 59) * 60 + secs.coerceIn(0, 59)).coerceAtLeast(15)
        }
        val numeric = clean.toIntOrNull()
        if (numeric != null) {
            return numeric.coerceIn(15, 3600)
        }
        return 180
    }

    fun formatDuration(seconds: Int): String {
        val safe = seconds.coerceAtLeast(0)
        val mins = safe / 60
        val secs = safe % 60
        return "%02d:%02d".format(mins, secs)
    }

    fun formatKetuapoins(amount: Long): String {
        val raw = amount.coerceAtLeast(0L).toString()
        val sb = StringBuilder()
        var count = 0
        for (i in raw.length - 1 downTo 0) {
            sb.append(raw[i])
            count++
            if (count % 3 == 0 && i != 0) {
                sb.append('.')
            }
        }
        return sb.reverse().toString()
    }
}
