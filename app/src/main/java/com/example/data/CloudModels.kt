package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class AppScreenTheme(
    val label: String,
    val emoji: String,
    val subtitle: String
) {
    TERANG("Terang", "☀️", "Layar cerah bersih & jelas untuk siang hari"),
    GELAP("Gelap", "🌙", "Layar gelap adem di mata & hemat baterai"),
    FRUTIG_JUMINOCORE(
        "FrutigJuminocore",
        "🫧🍀💗",
        "Estetik Frutiger Aero x Juminocore glossy & gelembung!"
    ),
    WALLPAPER_25_SURAT(
        "Wallpaper Khusus 25 Surat & Squad",
        "📜👑🚁",
        "Wallpaper tulisan urutan 25 Surat, Ketua Shakilla, Drone Tikar, Nadhira & Zhou!"
    );

    companion object {
        fun fromStringOrDefault(raw: String?): AppScreenTheme {
            return entries.firstOrNull { it.name == raw } ?: FRUTIG_JUMINOCORE
        }
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    val userId: String = "",
    val displayName: String = "Ketua Shakilla",
    val email: String = "",
    val bioNickname: String = "Ketua Shakilla Azzahra William",
    val bioSchool: String = "Kelas 2A MI Nurul Islam (Gedung Juminocore)",
    val bioHobbies: String = "Aesthetic Juminocore & Frutiger Aero, Koleksi Smiski 38 pcs",
    val bioFavoriteColors: String = "Pink, Hijau Clover, Biru Aero",
    val bioDevice: String = "Samsung A05s casing semanggi 4 + Itel ISW-020",
    val bioFoodDrink: String = "Sushi, Sosis, Sayur, Apel, Matcha, Air Putih, Es Teh",
    val bioMotto: String = "Ketua 24 Surat! Sultan 6 Mobil! VALID 100%!",
    val screenTheme: String = AppScreenTheme.FRUTIG_JUMINOCORE.name,
    val brioRgbIndex: Long = 0L,
    val droneModeIndex: Long = 0L,
    val loveCounter: Long = 38L,
    val masteredSurahs: List<Long> = (1L..25L).toList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudFriend(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val emoji: String = "🌸",
    val roleTag: String = "",
    val note: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class DroneChatMessage(
    @DocumentId val id: String = "",
    val userId: String = "",
    val sender: String = "user",
    val text: String = "",
    val droneMode: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)
