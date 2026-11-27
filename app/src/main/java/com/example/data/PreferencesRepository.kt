package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import com.example.widget.ShakillaRichWidgetStore
import com.example.widget.ShakillaRichWidgetTheme
import java.io.File
import java.io.FileOutputStream
import java.util.Calendar
import java.util.UUID

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "ketua_shakilla_prefs")

internal fun currentLocalDayIndex(): Long {
    val cal = Calendar.getInstance()
    val offsetMs = cal.timeZone.getOffset(cal.timeInMillis).toLong()
    return (cal.timeInMillis + offsetMs) / 86_400_000L
}

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val SCREEN_THEME = stringPreferencesKey("screen_theme")
        val BRIO_RGB_INDEX = intPreferencesKey("brio_rgb_index")
        val DRONE_MODE_INDEX = intPreferencesKey("drone_mode_index")
        val LOVE_COUNTER = intPreferencesKey("love_counter")
        val MASTERED_SURAHS = stringSetPreferencesKey("mastered_surahs")
        val LOCAL_PROFILE_JSON = stringPreferencesKey("local_profile_json")
        val LOCAL_FRIENDS_JSON = stringPreferencesKey("local_friends_json")
        val LOCAL_CHATS_JSON = stringPreferencesKey("local_chats_json")
        val BEST_LAYER_CAKE = intPreferencesKey("best_layer_cake")
        val BEST_CLIMB_NADHIRA = intPreferencesKey("best_climb_nadhira")
        val BEST_HIDE_SEEK = intPreferencesKey("best_hide_seek")
        val AUTO_FRIEND_NOTIFICATIONS = booleanPreferencesKey("auto_friend_notifications")
        val ZHOU_EGG_HATCHED = booleanPreferencesKey("zhou_egg_hatched")
        val NADHIRA_FEED_COUNT = intPreferencesKey("nadhira_feed_count")
        val SHAKILLA_FEED_COUNT = intPreferencesKey("shakilla_feed_count")
        val APP_LANGUAGE = stringPreferencesKey("app_language")
        val SULTAN_BALANCE = longPreferencesKey("sultan_balance")
        val TOKO_PURCHASE_COUNTS_JSON = stringPreferencesKey("toko_purchase_counts_json")
        val IS_INFINITY_KETUAPOINS = booleanPreferencesKey("is_infinity_ketuapoins")
        val IS_VIP_MEMBER = booleanPreferencesKey("is_vip_member")
        val VIP_PLAN_LABEL = stringPreferencesKey("vip_plan_label")
        val ANI_REQUEST_RESOLVED = booleanPreferencesKey("ani_request_resolved")
        val CUSTOM_EMAIL_ADDRESS = stringPreferencesKey("custom_email_address")
        val CUSTOM_EMAIL_DISPLAY_NAME = stringPreferencesKey("custom_email_display_name")
        val PENDING_EMAIL_LINK_ADDRESS = stringPreferencesKey("pending_email_link_address")
        val LEVEL_START_DAY = longPreferencesKey("level_start_day")
        val LEVEL_VIP_BOOST = intPreferencesKey("level_vip_boost")
        val PROFILE_AVATAR_PRESET = stringPreferencesKey("profile_avatar_preset")
        val PROFILE_PHOTO_VERSION = longPreferencesKey("profile_photo_version")
        val JUMINOCORE_VIP_TRICK_UNLOCKED = booleanPreferencesKey("juminocore_vip_trick_unlocked")
        val DRONE_PRIVACY_MASK_IDENTITY = booleanPreferencesKey("drone_privacy_mask_identity")
        val DRONE_PRIVACY_INCOGNITO_CHAT = booleanPreferencesKey("drone_privacy_incognito_chat")
        val DRONE_PRIVACY_SAFE_FORMATION = booleanPreferencesKey("drone_privacy_safe_formation")
        val DRONE_PRIVACY_EXCLUDE_CLOUD = booleanPreferencesKey("drone_privacy_exclude_cloud")
        val SLEEP_NIGHT_20_ENABLED = booleanPreferencesKey("sleep_night_20_enabled")
        val SLEEP_NOON_12_ENABLED = booleanPreferencesKey("sleep_noon_12_enabled")
        val SCREEN_VIEW_LIMIT_OPTION = stringPreferencesKey("screen_view_limit_option")
        val SCREEN_VIEW_LIMIT_STARTED_AT = longPreferencesKey("screen_view_limit_started_at")
        val SLEEP_DISMISSED_UNTIL_MS = longPreferencesKey("sleep_dismissed_until_ms")
        val CUSTOM_SONGS_JSON = stringPreferencesKey("custom_songs_json")
        val TOKO_CART_JSON = stringPreferencesKey("toko_cart_json")
        val KETUA_SMARTWATCH_STRAP_ID = stringPreferencesKey("ketua_smartwatch_strap_id")
    }

    data class SafetyPrivacyState(
        val juminocoreTrickUnlocked: Boolean = false,
        val droneMaskIdentity: Boolean = false,
        val droneIncognitoChat: Boolean = false,
        val droneSafeFormation: Boolean = true,
        val droneExcludeCloud: Boolean = false
    )

    data class KetuapoinsVipState(
        val balance: Long = 0L,
        val isInfinity: Boolean = false,
        val isVipMember: Boolean = false,
        val vipPlanLabel: String = ""
    )

    val screenTheme: Flow<AppScreenTheme> = context.dataStore.data.map { prefs ->
        AppScreenTheme.fromStringOrDefault(prefs[Keys.SCREEN_THEME])
    }

    val localUserProfile: Flow<UserProfile> = context.dataStore.data.map { prefs ->
        val raw = prefs[Keys.LOCAL_PROFILE_JSON]
        val theme = AppScreenTheme.fromStringOrDefault(prefs[Keys.SCREEN_THEME]).name
        val brio = (prefs[Keys.BRIO_RGB_INDEX] ?: 0).toLong()
        val drone = (prefs[Keys.DRONE_MODE_INDEX] ?: 0).toLong()
        val love = (prefs[Keys.LOVE_COUNTER] ?: 38).toLong()
        val surahs = prefs[Keys.MASTERED_SURAHS]
            ?.mapNotNull { it.toLongOrNull() }
            ?.sorted()
            ?: (1L..25L).toList()

        if (raw.isNullOrBlank()) {
            UserProfile(
                userId = "",
                displayName = "Ketua Shakilla",
                screenTheme = theme,
                brioRgbIndex = brio,
                droneModeIndex = drone,
                loveCounter = love,
                masteredSurahs = surahs
            )
        } else {
            try {
                val obj = JSONObject(raw)
                UserProfile(
                    userId = "",
                    displayName = obj.optString("bioNickname", "Ketua Shakilla").ifBlank { "Ketua Shakilla" },
                    bioNickname = obj.optString("bioNickname", "Ketua Shakilla Azzahra William"),
                    bioSchool = obj.optString("bioSchool", "Kelas 2A MI Nurul Islam (Gedung Juminocore)"),
                    bioHobbies = obj.optString("bioHobbies", "Aesthetic Juminocore & Frutiger Aero, Koleksi Smiski 38 pcs"),
                    bioFavoriteColors = obj.optString("bioFavoriteColors", "Pink, Hijau Clover, Biru Aero"),
                    bioDevice = obj.optString("bioDevice", "Samsung A05s casing semanggi 4 + Itel ISW-020"),
                    bioFoodDrink = obj.optString("bioFoodDrink", "Sushi, Sosis, Sayur, Apel, Matcha, Air Putih, Es Teh"),
                    bioMotto = obj.optString("bioMotto", "Ketua 24 Surat! Sultan 6 Mobil! VALID 100%!"),
                    screenTheme = theme,
                    brioRgbIndex = brio,
                    droneModeIndex = drone,
                    loveCounter = love,
                    masteredSurahs = surahs
                )
            } catch (_: Exception) {
                UserProfile(
                    screenTheme = theme,
                    brioRgbIndex = brio,
                    droneModeIndex = drone,
                    loveCounter = love,
                    masteredSurahs = surahs
                )
            }
        }
    }

    val localFriends: Flow<List<CloudFriend>> = context.dataStore.data.map { prefs ->
        val raw = prefs[Keys.LOCAL_FRIENDS_JSON] ?: return@map emptyList()
        try {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { idx ->
                val obj = arr.getJSONObject(idx)
                CloudFriend(
                    id = obj.optString("id"),
                    userId = "",
                    name = obj.optString("name"),
                    emoji = obj.optString("emoji", "🌸"),
                    roleTag = obj.optString("roleTag"),
                    note = obj.optString("note")
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    val localDroneChats: Flow<List<DroneChatMessage>> = context.dataStore.data.map { prefs ->
        val raw = prefs[Keys.LOCAL_CHATS_JSON] ?: return@map emptyList()
        try {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { idx ->
                val obj = arr.getJSONObject(idx)
                DroneChatMessage(
                    id = obj.optString("id"),
                    userId = "",
                    sender = obj.optString("sender", "user"),
                    text = obj.optString("text"),
                    droneMode = obj.optString("droneMode")
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    val gameBestScores: Flow<Triple<Int, Int, Int>> = context.dataStore.data.map { prefs ->
        Triple(
            prefs[Keys.BEST_LAYER_CAKE] ?: 0,
            prefs[Keys.BEST_CLIMB_NADHIRA] ?: 0,
            prefs[Keys.BEST_HIDE_SEEK] ?: 0
        )
    }

    val friendCareState: Flow<Triple<Boolean, Boolean, Int>> = context.dataStore.data.map { prefs ->
        Triple(
            prefs[Keys.AUTO_FRIEND_NOTIFICATIONS] ?: true,
            prefs[Keys.ZHOU_EGG_HATCHED] ?: false,
            prefs[Keys.NADHIRA_FEED_COUNT] ?: 0
        )
    }

    val shakillaFeedCount: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[Keys.SHAKILLA_FEED_COUNT] ?: 0
    }

    val appLanguage: Flow<AppLanguage> = context.dataStore.data.map { prefs ->
        AppLanguage.fromNameOrDefault(prefs[Keys.APP_LANGUAGE])
    }

    val aniRequestResolved: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.ANI_REQUEST_RESOLVED] ?: false
    }

    val customEmailProfile: Flow<Pair<String, String>> = context.dataStore.data.map { prefs ->
        val email = prefs[Keys.CUSTOM_EMAIL_ADDRESS] ?: ""
        val name = prefs[Keys.CUSTOM_EMAIL_DISPLAY_NAME] ?: ""
        email to name
    }

    val pendingEmailLinkAddress: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[Keys.PENDING_EMAIL_LINK_ADDRESS] ?: ""
    }

    val currentLevelNumber: Flow<Int> = context.dataStore.data.map { prefs ->
        val today = currentLocalDayIndex()
        val startDay = prefs[Keys.LEVEL_START_DAY] ?: today
        val daysElapsed = (today - startDay).coerceAtLeast(0L)
        val vipBoost = (prefs[Keys.LEVEL_VIP_BOOST] ?: 0).coerceAtLeast(0)
        (1L + daysElapsed + vipBoost).coerceIn(1L, 15L).toInt()
    }

    val profileAvatarState: Flow<Pair<String, Long>> = context.dataStore.data.map { prefs ->
        val presetName = prefs[Keys.PROFILE_AVATAR_PRESET] ?: ProfileAvatarPreset.DEFAULT_KETUA.name
        val photoVersion = prefs[Keys.PROFILE_PHOTO_VERSION] ?: 0L
        presetName to photoVersion
    }

    val tokoState: Flow<Pair<Long, Map<String, Int>>> = context.dataStore.data.map { prefs ->
        val balance = prefs[Keys.SULTAN_BALANCE] ?: 0L
        val raw = prefs[Keys.TOKO_PURCHASE_COUNTS_JSON]
        val counts = if (raw.isNullOrBlank()) {
            emptyMap()
        } else {
            try {
                val obj = JSONObject(raw)
                buildMap {
                    obj.keys().forEach { key ->
                        put(key, obj.optInt(key, 0))
                    }
                }
            } catch (_: Exception) {
                emptyMap()
            }
        }
        balance to counts
    }

    val ketuapoinsVipState: Flow<KetuapoinsVipState> = context.dataStore.data.map { prefs ->
        KetuapoinsVipState(
            balance = prefs[Keys.SULTAN_BALANCE] ?: 0L,
            isInfinity = prefs[Keys.IS_INFINITY_KETUAPOINS] ?: false,
            isVipMember = prefs[Keys.IS_VIP_MEMBER] ?: false,
            vipPlanLabel = prefs[Keys.VIP_PLAN_LABEL] ?: ""
        )
    }

    val safetyPrivacyState: Flow<SafetyPrivacyState> = context.dataStore.data.map { prefs ->
        SafetyPrivacyState(
            juminocoreTrickUnlocked = prefs[Keys.JUMINOCORE_VIP_TRICK_UNLOCKED] ?: false,
            droneMaskIdentity = prefs[Keys.DRONE_PRIVACY_MASK_IDENTITY] ?: false,
            droneIncognitoChat = prefs[Keys.DRONE_PRIVACY_INCOGNITO_CHAT] ?: false,
            droneSafeFormation = prefs[Keys.DRONE_PRIVACY_SAFE_FORMATION] ?: true,
            droneExcludeCloud = prefs[Keys.DRONE_PRIVACY_EXCLUDE_CLOUD] ?: false
        )
    }

    val sleepAndLimitSettings: Flow<SleepAndLimitSettings> = context.dataStore.data.map { prefs ->
        SleepAndLimitSettings(
            sleepNight20Enabled = prefs[Keys.SLEEP_NIGHT_20_ENABLED] ?: false,
            sleepNoon12Enabled = prefs[Keys.SLEEP_NOON_12_ENABLED] ?: false,
            viewLimitOption = ScreenViewLimitOption.fromNameOrDefault(prefs[Keys.SCREEN_VIEW_LIMIT_OPTION]),
            viewLimitStartedAtMs = prefs[Keys.SCREEN_VIEW_LIMIT_STARTED_AT] ?: 0L,
            sleepDismissedUntilMs = prefs[Keys.SLEEP_DISMISSED_UNTIL_MS] ?: 0L
        )
    }

    val customSongs: Flow<List<ShakillaSong>> = context.dataStore.data.map { prefs ->
        val raw = prefs[Keys.CUSTOM_SONGS_JSON] ?: return@map emptyList()
        try {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { idx ->
                val obj = arr.optJSONObject(idx) ?: return@mapNotNull null
                val title = obj.optString("title").trim()
                if (title.isBlank()) return@mapNotNull null
                val durationSeconds = obj.optInt("durationSeconds", 180).coerceAtLeast(15)
                val durationLabel = obj.optString("durationLabel")
                    .ifBlank { ShakillaMusicCatalog.formatDuration(durationSeconds) }
                ShakillaSong(
                    id = obj.optString("id").ifBlank { UUID.randomUUID().toString() },
                    title = title,
                    rawResId = null,
                    customCoverPath = obj.optString("customCoverPath").takeIf { it.isNotBlank() },
                    durationLabel = durationLabel,
                    durationSeconds = durationSeconds,
                    language = obj.optString("language", "Indonesia"),
                    category = obj.optString("category", "Juminocore Pop"),
                    agency = obj.optString("agency", ShakillaMusicCatalog.DEFAULT_MUSIC_AGENCY),
                    company = obj.optString("company", ShakillaMusicCatalog.DEFAULT_MUSIC_COMPANY),
                    lyrics = obj.optString("lyrics", ""),
                    isBuiltIn = false,
                    visualStyle = MusicVisualStyle.CUSTOM_USER,
                    paymentTier = MusicPaymentTier.fromNameOrDefault(obj.optString("paymentTier")),
                    paidAmount = obj.optLong("paidAmount", 0L).coerceAtLeast(0L),
                    createdAtMs = obj.optLong("createdAtMs", 0L)
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    val tokoCartEntries: Flow<List<TokoCartEntry>> = context.dataStore.data.map { prefs ->
        parseTokoCartJson(prefs[Keys.TOKO_CART_JSON])
    }

    val smartWatchStrapId: Flow<String> = context.dataStore.data.map { prefs ->
        val raw = prefs[Keys.KETUA_SMARTWATCH_STRAP_ID]
        if (raw == TokoColorOptions.GREEN_SMISKI.id) {
            TokoColorOptions.GREEN_SMISKI.id
        } else {
            TokoColorOptions.PINK_CORAL.id
        }
    }

    private fun parseTokoCartJson(raw: String?): List<TokoCartEntry> {
        if (raw.isNullOrBlank()) return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { idx ->
                val obj = arr.optJSONObject(idx) ?: return@mapNotNull null
                val itemId = obj.optString("itemId").trim()
                val colorId = obj.optString("colorId").trim()
                val qty = obj.optInt("quantity", 1)
                if (itemId.isBlank() || qty <= 0) return@mapNotNull null
                TokoCartEntry(
                    itemId = itemId,
                    colorId = colorId.ifBlank { TokoColorOptions.PINK_CORAL.id },
                    colorLabel = obj.optString("colorLabel", TokoColorOptions.PINK_CORAL.label),
                    colorHex = obj.optLong("colorHex", TokoColorOptions.PINK_CORAL.colorHex),
                    quantity = qty.coerceAtLeast(1)
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun encodeTokoCartJson(entries: List<TokoCartEntry>): String {
        val arr = JSONArray()
        entries.forEach { entry ->
            arr.put(
                JSONObject().apply {
                    put("itemId", entry.itemId)
                    put("colorId", entry.colorId)
                    put("colorLabel", entry.colorLabel)
                    put("colorHex", entry.colorHex)
                    put("quantity", entry.quantity)
                }
            )
        }
        return arr.toString()
    }

    suspend fun setScreenTheme(theme: AppScreenTheme) {
        context.dataStore.edit { prefs ->
            prefs[Keys.SCREEN_THEME] = theme.name
        }
    }

    suspend fun updateLocalBiodata(
        nickname: String,
        school: String,
        hobbies: String,
        favoriteColors: String,
        device: String,
        foodDrink: String,
        motto: String
    ) {
        context.dataStore.edit { prefs ->
            val obj = JSONObject().apply {
                put("bioNickname", nickname.trim().ifBlank { "Ketua Shakilla" }.take(80))
                put("bioSchool", school.trim().take(120))
                put("bioHobbies", hobbies.trim().take(240))
                put("bioFavoriteColors", favoriteColors.trim().take(120))
                put("bioDevice", device.trim().take(120))
                put("bioFoodDrink", foodDrink.trim().take(200))
                put("bioMotto", motto.trim().take(240))
            }
            prefs[Keys.LOCAL_PROFILE_JSON] = obj.toString()
        }
    }

    suspend fun setBrioRgbIndex(index: Int) {
        context.dataStore.edit { prefs ->
            prefs[Keys.BRIO_RGB_INDEX] = index.coerceIn(0, 10)
        }
    }

    suspend fun setDroneModeIndex(index: Int) {
        context.dataStore.edit { prefs ->
            prefs[Keys.DRONE_MODE_INDEX] = index.coerceIn(0, 10)
        }
        ShakillaRichWidgetStore.syncDroneMode(context, index)
    }

    suspend fun incrementLoveCounter() {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.LOVE_COUNTER] ?: 38
            prefs[Keys.LOVE_COUNTER] = current + 1
        }
    }

    suspend fun setMasteredSurahs(surahs: List<Long>) {
        val clean = surahs.distinct().sorted()
        context.dataStore.edit { prefs ->
            prefs[Keys.MASTERED_SURAHS] = clean.map { it.toString() }.toSet()
        }
        ShakillaRichWidgetStore.syncMasteredSurahs(context, clean.size)
    }

    suspend fun addLocalFriend(name: String, emoji: String, roleTag: String, note: String) {
        context.dataStore.edit { prefs ->
            val arr = try {
                JSONArray(prefs[Keys.LOCAL_FRIENDS_JSON] ?: "[]")
            } catch (_: Exception) {
                JSONArray()
            }
            val newObj = JSONObject().apply {
                put("id", UUID.randomUUID().toString())
                put("name", name.trim().take(60))
                put("emoji", emoji.trim().ifBlank { "🌸" }.take(24))
                put("roleTag", roleTag.trim().take(60))
                put("note", note.trim().take(200))
            }
            val updated = JSONArray().apply {
                put(newObj)
                for (i in 0 until arr.length()) put(arr.get(i))
            }
            prefs[Keys.LOCAL_FRIENDS_JSON] = updated.toString()
        }
    }

    suspend fun updateLocalFriend(
        friendId: String,
        name: String,
        emoji: String,
        roleTag: String,
        note: String
    ) {
        context.dataStore.edit { prefs ->
            val arr = try {
                JSONArray(prefs[Keys.LOCAL_FRIENDS_JSON] ?: "[]")
            } catch (_: Exception) {
                JSONArray()
            }
            val updated = JSONArray()
            for (i in 0 until arr.length()) {
                val item = arr.getJSONObject(i)
                if (item.optString("id") == friendId) {
                    item.put("name", name.trim().take(60))
                    item.put("emoji", emoji.trim().ifBlank { "🌸" }.take(24))
                    item.put("roleTag", roleTag.trim().take(60))
                    item.put("note", note.trim().take(200))
                }
                updated.put(item)
            }
            prefs[Keys.LOCAL_FRIENDS_JSON] = updated.toString()
        }
    }

    suspend fun deleteLocalFriend(friendId: String) {
        context.dataStore.edit { prefs ->
            val arr = try {
                JSONArray(prefs[Keys.LOCAL_FRIENDS_JSON] ?: "[]")
            } catch (_: Exception) {
                JSONArray()
            }
            val updated = JSONArray()
            for (i in 0 until arr.length()) {
                val item = arr.getJSONObject(i)
                if (item.optString("id") != friendId) {
                    updated.put(item)
                }
            }
            prefs[Keys.LOCAL_FRIENDS_JSON] = updated.toString()
        }
    }

    suspend fun addLocalDroneChat(sender: String, text: String, droneMode: String) {
        context.dataStore.edit { prefs ->
            val arr = try {
                JSONArray(prefs[Keys.LOCAL_CHATS_JSON] ?: "[]")
            } catch (_: Exception) {
                JSONArray()
            }
            val obj = JSONObject().apply {
                put("id", UUID.randomUUID().toString())
                put("sender", if (sender == "drone") "drone" else "user")
                put("text", text.trim().take(4000))
                put("droneMode", droneMode.trim().take(60))
            }
            arr.put(obj)
            prefs[Keys.LOCAL_CHATS_JSON] = arr.toString()
        }
    }

    suspend fun clearLocalDroneChats() {
        context.dataStore.edit { prefs ->
            prefs[Keys.LOCAL_CHATS_JSON] = "[]"
        }
    }

    suspend fun saveGameBestScore(gameKey: String, score: Int) {
        if (score <= 0) return
        context.dataStore.edit { prefs ->
            val key = when (gameKey) {
                "layer_cake" -> Keys.BEST_LAYER_CAKE
                "climb_nadhira" -> Keys.BEST_CLIMB_NADHIRA
                "hide_seek_ar" -> Keys.BEST_HIDE_SEEK
                else -> return@edit
            }
            val current = prefs[key] ?: 0
            if (score > current) {
                prefs[key] = score
            }
        }
    }

    suspend fun setAutoFriendNotifications(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.AUTO_FRIEND_NOTIFICATIONS] = enabled
        }
    }

    suspend fun setZhouEggHatched(hatched: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.ZHOU_EGG_HATCHED] = hatched
        }
    }

    suspend fun incrementNadhiraFeedCount() {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.NADHIRA_FEED_COUNT] ?: 0
            prefs[Keys.NADHIRA_FEED_COUNT] = current + 1
        }
    }

    suspend fun incrementShakillaFeedCount() {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.SHAKILLA_FEED_COUNT] ?: 0
            prefs[Keys.SHAKILLA_FEED_COUNT] = current + 1
        }
    }

    suspend fun setAppLanguage(language: AppLanguage) {
        context.dataStore.edit { prefs ->
            prefs[Keys.APP_LANGUAGE] = language.name
        }
    }

    suspend fun buyTokoItem(item: TokoItem, selectedColor: TokoColorOption? = null): Boolean {
        var success = false
        context.dataStore.edit { prefs ->
            val currentBalance = prefs[Keys.SULTAN_BALANCE] ?: 0L
            val isInfinity = prefs[Keys.IS_INFINITY_KETUAPOINS] ?: false
            val isVip = prefs[Keys.IS_VIP_MEMBER] ?: false
            if (isVip || isInfinity || currentBalance >= item.priceValue) {
                if (!isVip && !isInfinity) {
                    prefs[Keys.SULTAN_BALANCE] = currentBalance - item.priceValue
                }
                val obj = try {
                    JSONObject(prefs[Keys.TOKO_PURCHASE_COUNTS_JSON] ?: "{}")
                } catch (_: Exception) {
                    JSONObject()
                }
                obj.put(item.id, obj.optInt(item.id, 0) + 1)
                prefs[Keys.TOKO_PURCHASE_COUNTS_JSON] = obj.toString()
                if (item.id == "ketua_smartwatch" && selectedColor != null) {
                    prefs[Keys.KETUA_SMARTWATCH_STRAP_ID] = selectedColor.id
                }
                success = true
            }
        }
        return success
    }

    suspend fun addToTokoCart(item: TokoItem, color: TokoColorOption) {
        context.dataStore.edit { prefs ->
            val current = parseTokoCartJson(prefs[Keys.TOKO_CART_JSON]).toMutableList()
            val idx = current.indexOfFirst { it.itemId == item.id && it.colorId == color.id }
            if (idx >= 0) {
                val existing = current[idx]
                current[idx] = existing.copy(quantity = existing.quantity + 1)
            } else {
                current.add(
                    TokoCartEntry(
                        itemId = item.id,
                        colorId = color.id,
                        colorLabel = color.label,
                        colorHex = color.colorHex,
                        quantity = 1
                    )
                )
            }
            prefs[Keys.TOKO_CART_JSON] = encodeTokoCartJson(current)
        }
    }

    suspend fun updateTokoCartQuantity(itemId: String, colorId: String, delta: Int) {
        context.dataStore.edit { prefs ->
            val current = parseTokoCartJson(prefs[Keys.TOKO_CART_JSON]).toMutableList()
            val idx = current.indexOfFirst { it.itemId == itemId && it.colorId == colorId }
            if (idx >= 0) {
                val nextQty = current[idx].quantity + delta
                if (nextQty <= 0) {
                    current.removeAt(idx)
                } else {
                    current[idx] = current[idx].copy(quantity = nextQty)
                }
                prefs[Keys.TOKO_CART_JSON] = encodeTokoCartJson(current)
            }
        }
    }

    suspend fun removeFromTokoCart(itemId: String, colorId: String) {
        context.dataStore.edit { prefs ->
            val updated = parseTokoCartJson(prefs[Keys.TOKO_CART_JSON])
                .filterNot { it.itemId == itemId && it.colorId == colorId }
            prefs[Keys.TOKO_CART_JSON] = encodeTokoCartJson(updated)
        }
    }

    suspend fun clearTokoCart() {
        context.dataStore.edit { prefs ->
            prefs[Keys.TOKO_CART_JSON] = "[]"
        }
    }

    sealed interface TokoCheckoutResult {
        data class Success(
            val totalQuantity: Int,
            val totalPaid: Long,
            val leadItem: TokoItem,
            val colorSummary: String
        ) : TokoCheckoutResult
        data class Failure(val message: String) : TokoCheckoutResult
    }

    suspend fun checkoutTokoCart(catalog: List<TokoItem>): TokoCheckoutResult {
        val byId = catalog.associateBy { it.id }
        var result: TokoCheckoutResult = TokoCheckoutResult.Failure("Keranjang masih kosong! 🛒")
        context.dataStore.edit { prefs ->
            val entries = parseTokoCartJson(prefs[Keys.TOKO_CART_JSON])
            if (entries.isEmpty()) {
                result = TokoCheckoutResult.Failure("Keranjang masih kosong! Tambah produk dulu yuk 🛒")
                return@edit
            }
            val resolvedPairs = entries.mapNotNull { entry ->
                val item = byId[entry.itemId] ?: return@mapNotNull null
                entry to item
            }
            if (resolvedPairs.isEmpty()) {
                result = TokoCheckoutResult.Failure("Produk di keranjang tidak ditemukan.")
                return@edit
            }
            val totalCost = resolvedPairs.sumOf { (entry, item) ->
                item.priceValue * entry.quantity
            }
            val currentBalance = prefs[Keys.SULTAN_BALANCE] ?: 0L
            val isInfinity = prefs[Keys.IS_INFINITY_KETUAPOINS] ?: false
            val isVip = prefs[Keys.IS_VIP_MEMBER] ?: false

            if (!isVip && !isInfinity && currentBalance < totalCost) {
                result = TokoCheckoutResult.Failure(
                    "Saldo Ketuapoins kurang untuk checkout! Butuh ${ShakillaMusicCatalog.formatKetuapoins(totalCost)} Ketuapoins 💳"
                )
                return@edit
            }

            if (!isVip && !isInfinity) {
                prefs[Keys.SULTAN_BALANCE] = currentBalance - totalCost
            }

            val countsObj = try {
                JSONObject(prefs[Keys.TOKO_PURCHASE_COUNTS_JSON] ?: "{}")
            } catch (_: Exception) {
                JSONObject()
            }
            resolvedPairs.forEach { (entry, item) ->
                countsObj.put(item.id, countsObj.optInt(item.id, 0) + entry.quantity)
                if (item.id == "ketua_smartwatch") {
                    prefs[Keys.KETUA_SMARTWATCH_STRAP_ID] = entry.colorId
                }
            }
            prefs[Keys.TOKO_PURCHASE_COUNTS_JSON] = countsObj.toString()
            prefs[Keys.TOKO_CART_JSON] = "[]"

            val totalQty = resolvedPairs.sumOf { it.first.quantity }
            val leadItem = resolvedPairs.first().second
            val colorSummary = resolvedPairs.joinToString(", ") { (entry, item) ->
                "${item.emoji} ${entry.colorLabel} ×${entry.quantity}"
            }
            result = TokoCheckoutResult.Success(
                totalQuantity = totalQty,
                totalPaid = if (isVip || isInfinity) 0L else totalCost,
                leadItem = leadItem,
                colorSummary = colorSummary
            )
        }
        return result
    }

    suspend fun setSmartWatchStrapId(strapId: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.KETUA_SMARTWATCH_STRAP_ID] = strapId
        }
    }

    suspend fun addSultanBonus(bonusAmount: Long) {
        context.dataStore.edit { prefs ->
            val currentBalance = prefs[Keys.SULTAN_BALANCE] ?: 0L
            prefs[Keys.SULTAN_BALANCE] = (currentBalance + bonusAmount).coerceAtLeast(0L)
        }
    }

    suspend fun setInfinityKetuapoins(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.IS_INFINITY_KETUAPOINS] = enabled
        }
    }

    suspend fun setVipMember(isVip: Boolean, planLabel: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.IS_VIP_MEMBER] = isVip
            prefs[Keys.VIP_PLAN_LABEL] = planLabel
        }
    }

    suspend fun setAniRequestResolved(resolved: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.ANI_REQUEST_RESOLVED] = resolved
        }
    }

    suspend fun setJuminocoreTrickUnlocked(unlocked: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.JUMINOCORE_VIP_TRICK_UNLOCKED] = unlocked
        }
    }

    suspend fun setDronePrivacyMaskIdentity(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.DRONE_PRIVACY_MASK_IDENTITY] = enabled
        }
    }

    suspend fun setDronePrivacyIncognitoChat(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.DRONE_PRIVACY_INCOGNITO_CHAT] = enabled
        }
    }

    suspend fun setDronePrivacySafeFormation(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.DRONE_PRIVACY_SAFE_FORMATION] = enabled
        }
    }

    suspend fun setDronePrivacyExcludeCloud(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.DRONE_PRIVACY_EXCLUDE_CLOUD] = enabled
        }
    }

    suspend fun setSleepNight20Enabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.SLEEP_NIGHT_20_ENABLED] = enabled
            if (enabled) {
                prefs[Keys.SLEEP_DISMISSED_UNTIL_MS] = 0L
            }
        }
    }

    suspend fun setSleepNoon12Enabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.SLEEP_NOON_12_ENABLED] = enabled
            if (enabled) {
                prefs[Keys.SLEEP_DISMISSED_UNTIL_MS] = 0L
            }
        }
    }

    suspend fun setScreenViewLimit(
        option: ScreenViewLimitOption,
        startedAtMs: Long = System.currentTimeMillis()
    ) {
        context.dataStore.edit { prefs ->
            prefs[Keys.SCREEN_VIEW_LIMIT_OPTION] = option.name
            prefs[Keys.SCREEN_VIEW_LIMIT_STARTED_AT] = if (option == ScreenViewLimitOption.TANPA_WAKTU) {
                0L
            } else {
                startedAtMs
            }
        }
    }

    suspend fun restartScreenViewLimitTimer(startedAtMs: Long = System.currentTimeMillis()) {
        context.dataStore.edit { prefs ->
            prefs[Keys.SCREEN_VIEW_LIMIT_STARTED_AT] = startedAtMs
        }
    }

    suspend fun snoozeSleepReminder(untilEpochMs: Long) {
        context.dataStore.edit { prefs ->
            prefs[Keys.SLEEP_DISMISSED_UNTIL_MS] = untilEpochMs
        }
    }

    suspend fun setCustomEmailProfile(email: String, displayName: String) {
        val cleanEmail = email.trim().take(120)
        val cleanName = displayName.trim().ifBlank {
            cleanEmail.substringBefore("@").ifBlank { "Ketua Shakilla" }
        }.take(60)
        context.dataStore.edit { prefs ->
            prefs[Keys.CUSTOM_EMAIL_ADDRESS] = cleanEmail
            prefs[Keys.CUSTOM_EMAIL_DISPLAY_NAME] = cleanName
        }
    }

    suspend fun clearCustomEmailProfile() {
        context.dataStore.edit { prefs ->
            prefs.remove(Keys.CUSTOM_EMAIL_ADDRESS)
            prefs.remove(Keys.CUSTOM_EMAIL_DISPLAY_NAME)
        }
    }

    suspend fun setPendingEmailLinkAddress(email: String) {
        context.dataStore.edit { prefs ->
            if (email.isBlank()) {
                prefs.remove(Keys.PENDING_EMAIL_LINK_ADDRESS)
            } else {
                prefs[Keys.PENDING_EMAIL_LINK_ADDRESS] = email.trim().take(120)
            }
        }
    }

    private fun customAvatarFile(): File = File(context.filesDir, "custom_profile_avatar.jpg")

    suspend fun setProfileAvatarPreset(presetName: String) {
        val valid = ProfileAvatarPreset.fromNameOrDefault(presetName)
        context.dataStore.edit { prefs ->
            prefs[Keys.PROFILE_AVATAR_PRESET] = valid.name
        }
    }

    suspend fun saveCustomProfilePhotoFromUri(uri: Uri): Result<Long> {
        return withContext(Dispatchers.IO) {
            try {
                val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream, null, boundsOpts)
                }
                val maxSide = maxOf(boundsOpts.outWidth, boundsOpts.outHeight)
                var sampleSize = 1
                while (maxSide / sampleSize > 1024) {
                    sampleSize *= 2
                }
                val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
                val decoded = context.contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream, null, decodeOpts)
                } ?: return@withContext Result.failure(IllegalStateException("Foto dari galeri gagal dibaca."))
                saveBitmapToCustomAvatarFile(decoded)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    suspend fun saveCustomProfilePhotoBitmap(bitmap: Bitmap): Result<Long> {
        return withContext(Dispatchers.IO) {
            saveBitmapToCustomAvatarFile(bitmap)
        }
    }

    private suspend fun saveBitmapToCustomAvatarFile(source: Bitmap): Result<Long> {
        return try {
            val maxDim = 512
            val w = source.width.coerceAtLeast(1)
            val h = source.height.coerceAtLeast(1)
            val scaled = if (w > maxDim || h > maxDim) {
                val ratio = minOf(maxDim.toFloat() / w, maxDim.toFloat() / h)
                val targetW = (w * ratio).toInt().coerceAtLeast(1)
                val targetH = (h * ratio).toInt().coerceAtLeast(1)
                Bitmap.createScaledBitmap(source, targetW, targetH, true)
            } else {
                source
            }
            val file = customAvatarFile()
            FileOutputStream(file).use { out ->
                scaled.compress(Bitmap.CompressFormat.JPEG, 92, out)
            }
            if (scaled !== source && !scaled.isRecycled) {
                scaled.recycle()
            }
            val version = System.currentTimeMillis()
            context.dataStore.edit { prefs ->
                prefs[Keys.PROFILE_AVATAR_PRESET] = ProfileAvatarPreset.CUSTOM_PHOTO.name
                prefs[Keys.PROFILE_PHOTO_VERSION] = version
            }
            ShakillaRichWidgetStore.refreshThemeWidgets(context, ShakillaRichWidgetTheme.FOTO_KUSTOM)
            Result.success(version)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun loadCustomProfileBitmap(): Bitmap? {
        return withContext(Dispatchers.IO) {
            val file = customAvatarFile()
            if (!file.exists() || file.length() <= 0L) return@withContext null
            try {
                BitmapFactory.decodeFile(file.absolutePath)
            } catch (_: Exception) {
                null
            }
        }
    }

    private fun songCoversDir(): File = File(context.filesDir, "song_covers").apply {
        if (!exists()) mkdirs()
    }

    suspend fun saveSongCoverFromUri(uri: Uri): Result<String> {
        return withContext(Dispatchers.IO) {
            try {
                val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream, null, boundsOpts)
                }
                val maxSide = maxOf(boundsOpts.outWidth, boundsOpts.outHeight)
                var sampleSize = 1
                while (maxSide / sampleSize > 1024) {
                    sampleSize *= 2
                }
                val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
                val decoded = context.contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream, null, decodeOpts)
                } ?: return@withContext Result.failure(IllegalStateException("Cover dari galeri gagal dibaca."))
                saveSongCoverBitmap(decoded)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    suspend fun saveSongCoverBitmap(source: Bitmap): Result<String> {
        return withContext(Dispatchers.IO) {
            try {
                val maxDim = 640
                val w = source.width.coerceAtLeast(1)
                val h = source.height.coerceAtLeast(1)
                val scaled = if (w > maxDim || h > maxDim) {
                    val ratio = minOf(maxDim.toFloat() / w, maxDim.toFloat() / h)
                    val targetW = (w * ratio).toInt().coerceAtLeast(1)
                    val targetH = (h * ratio).toInt().coerceAtLeast(1)
                    Bitmap.createScaledBitmap(source, targetW, targetH, true)
                } else {
                    source
                }
                val outFile = File(songCoversDir(), "cover_${UUID.randomUUID()}.jpg")
                FileOutputStream(outFile).use { out ->
                    scaled.compress(Bitmap.CompressFormat.JPEG, 92, out)
                }
                if (scaled !== source && !scaled.isRecycled) {
                    scaled.recycle()
                }
                Result.success(outFile.absolutePath)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    sealed interface CreateSongResult {
        data class Success(val song: ShakillaSong) : CreateSongResult
        data class Failure(val message: String) : CreateSongResult
    }

    suspend fun createCustomSong(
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
    ): CreateSongResult {
        val cleanTitle = title.trim().take(80)
        if (cleanTitle.isBlank()) {
            return CreateSongResult.Failure("Judul lagu wajib diisi dulu ya! 🎵")
        }
        val cleanCover = coverPath?.trim()?.takeIf { it.isNotBlank() }
        if (cleanCover == null) {
            return CreateSongResult.Failure("Cover lagu wajib dipilih lewat Kamera (izin kamera) atau Galeri! 📸🖼️")
        }

        var outcome: CreateSongResult = CreateSongResult.Failure("Gagal membuat lagu.")
        context.dataStore.edit { prefs ->
            val currentBalance = prefs[Keys.SULTAN_BALANCE] ?: 0L
            val isInfinity = prefs[Keys.IS_INFINITY_KETUAPOINS] ?: false
            val isVip = prefs[Keys.IS_VIP_MEMBER] ?: false

            val actualPaid: Long
            when (paymentTier) {
                MusicPaymentTier.VIP_GRATIS -> {
                    if (!isVip && !isInfinity) {
                        outcome = CreateSongResult.Failure(
                            "Gratis khusus member KetuaShakillaVIP! Aktifkan VIP di Setelan atau pilih Biasa (900.000 Ketuapoins)."
                        )
                        return@edit
                    }
                    actualPaid = 0L
                }
                MusicPaymentTier.BIASA_900K -> {
                    if (isVip || isInfinity) {
                        actualPaid = 0L
                    } else if (currentBalance >= ShakillaMusicCatalog.CUSTOM_SONG_REGULAR_PRICE) {
                        prefs[Keys.SULTAN_BALANCE] = currentBalance - ShakillaMusicCatalog.CUSTOM_SONG_REGULAR_PRICE
                        actualPaid = ShakillaMusicCatalog.CUSTOM_SONG_REGULAR_PRICE
                    } else {
                        outcome = CreateSongResult.Failure(
                            "Saldo Ketuapoins kurang! Butuh 900.000 Ketuapoins (Saldo kamu: ${ShakillaMusicCatalog.formatKetuapoins(currentBalance)})."
                        )
                        return@edit
                    }
                }
            }

            val songId = "custom_${UUID.randomUUID()}"
            val cleanDurationSec = durationSeconds.coerceAtLeast(15)
            val cleanDurationLabel = durationLabel.trim().ifBlank {
                ShakillaMusicCatalog.formatDuration(cleanDurationSec)
            }
            val now = System.currentTimeMillis()
            val song = ShakillaSong(
                id = songId,
                title = cleanTitle,
                rawResId = null,
                customCoverPath = cleanCover,
                durationLabel = cleanDurationLabel,
                durationSeconds = cleanDurationSec,
                language = language.trim().ifBlank { "Indonesia" }.take(50),
                category = category.trim().ifBlank { "Juminocore Pop" }.take(50),
                agency = agency.trim().ifBlank { ShakillaMusicCatalog.DEFAULT_MUSIC_AGENCY }.take(100),
                company = company.trim().ifBlank { ShakillaMusicCatalog.DEFAULT_MUSIC_COMPANY }.take(160),
                lyrics = lyrics.trim().take(4000),
                isBuiltIn = false,
                visualStyle = MusicVisualStyle.CUSTOM_USER,
                paymentTier = paymentTier,
                paidAmount = actualPaid,
                createdAtMs = now
            )

            val existing = try {
                JSONArray(prefs[Keys.CUSTOM_SONGS_JSON] ?: "[]")
            } catch (_: Exception) {
                JSONArray()
            }
            val songObj = JSONObject().apply {
                put("id", song.id)
                put("title", song.title)
                put("customCoverPath", song.customCoverPath ?: "")
                put("durationLabel", song.durationLabel)
                put("durationSeconds", song.durationSeconds)
                put("language", song.language)
                put("category", song.category)
                put("agency", song.agency)
                put("company", song.company)
                put("lyrics", song.lyrics)
                put("paymentTier", song.paymentTier.name)
                put("paidAmount", song.paidAmount)
                put("createdAtMs", song.createdAtMs)
            }
            val updated = JSONArray().apply {
                put(songObj)
                for (i in 0 until existing.length()) {
                    put(existing.get(i))
                }
            }
            prefs[Keys.CUSTOM_SONGS_JSON] = updated.toString()
            outcome = CreateSongResult.Success(song)
        }
        return outcome
    }

    suspend fun deleteCustomSong(songId: String) {
        var coverToDelete: String? = null
        context.dataStore.edit { prefs ->
            val arr = try {
                JSONArray(prefs[Keys.CUSTOM_SONGS_JSON] ?: "[]")
            } catch (_: Exception) {
                JSONArray()
            }
            val updated = JSONArray()
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                if (obj.optString("id") == songId) {
                    coverToDelete = obj.optString("customCoverPath").takeIf { it.isNotBlank() }
                } else {
                    updated.put(obj)
                }
            }
            prefs[Keys.CUSTOM_SONGS_JSON] = updated.toString()
        }
        if (coverToDelete != null) {
            withContext(Dispatchers.IO) {
                try {
                    val file = File(coverToDelete!!)
                    if (file.exists() && file.parentFile?.name == "song_covers") {
                        file.delete()
                    }
                } catch (_: Exception) {
                }
            }
        }
    }

    suspend fun resetAllPreferences() {
        withContext(Dispatchers.IO) {
            val file = customAvatarFile()
            if (file.exists()) {
                file.delete()
            }
            val coversDir = File(context.filesDir, "song_covers")
            if (coversDir.exists()) {
                coversDir.deleteRecursively()
            }
        }
        context.dataStore.edit { prefs ->
            prefs.clear()
        }
        ShakillaRichWidgetStore.resetAll(context)
    }

    suspend fun ensureDailyLevelInitialized() {
        val today = currentLocalDayIndex()
        context.dataStore.edit { prefs ->
            if (prefs[Keys.LEVEL_START_DAY] == null) {
                prefs[Keys.LEVEL_START_DAY] = today
            }
        }
    }

    suspend fun boostVipLevel(steps: Int = 1): Int {
        var newLevel = 1
        val today = currentLocalDayIndex()
        context.dataStore.edit { prefs ->
            val startDay = prefs[Keys.LEVEL_START_DAY] ?: today.also {
                prefs[Keys.LEVEL_START_DAY] = it
            }
            val daysElapsed = (today - startDay).coerceAtLeast(0L).toInt()
            val currentBoost = (prefs[Keys.LEVEL_VIP_BOOST] ?: 0).coerceAtLeast(0)
            val currentLv = (1 + daysElapsed + currentBoost).coerceIn(1, 15)
            val targetLv = (currentLv + steps.coerceAtLeast(1)).coerceIn(1, 15)
            val neededBoost = (targetLv - 1 - daysElapsed).coerceAtLeast(0)
            prefs[Keys.LEVEL_VIP_BOOST] = neededBoost
            newLevel = targetLv
        }
        return newLevel
    }

    suspend fun exportAllToBackupJson(): String {
        val prefs = context.dataStore.data.first()
        val obj = JSONObject().apply {
            put("app", "KetuaShakillaTheCloud")
            put("version", 1)
            put("screenTheme", AppScreenTheme.fromStringOrDefault(prefs[Keys.SCREEN_THEME]).name)
            put("appLanguage", AppLanguage.fromNameOrDefault(prefs[Keys.APP_LANGUAGE]).name)
            put("brioRgbIndex", prefs[Keys.BRIO_RGB_INDEX] ?: 0)
            put("droneModeIndex", prefs[Keys.DRONE_MODE_INDEX] ?: 0)
            put("loveCounter", prefs[Keys.LOVE_COUNTER] ?: 38)
            put("masteredSurahs", JSONArray((prefs[Keys.MASTERED_SURAHS] ?: (1..25).map { it.toString() }.toSet()).toList()))
            put("localProfileJson", prefs[Keys.LOCAL_PROFILE_JSON] ?: "")
            put("localFriendsJson", prefs[Keys.LOCAL_FRIENDS_JSON] ?: "[]")
            val excludeDroneChats = prefs[Keys.DRONE_PRIVACY_EXCLUDE_CLOUD] ?: false
            put("localChatsJson", if (excludeDroneChats) "[]" else (prefs[Keys.LOCAL_CHATS_JSON] ?: "[]"))
            put("bestLayerCake", prefs[Keys.BEST_LAYER_CAKE] ?: 0)
            put("bestClimbNadhira", prefs[Keys.BEST_CLIMB_NADHIRA] ?: 0)
            put("bestHideSeek", prefs[Keys.BEST_HIDE_SEEK] ?: 0)
            put("autoFriendNotifications", prefs[Keys.AUTO_FRIEND_NOTIFICATIONS] ?: true)
            put("zhouEggHatched", prefs[Keys.ZHOU_EGG_HATCHED] ?: false)
            put("nadhiraFeedCount", prefs[Keys.NADHIRA_FEED_COUNT] ?: 0)
            put("shakillaFeedCount", prefs[Keys.SHAKILLA_FEED_COUNT] ?: 0)
            put("sultanBalance", prefs[Keys.SULTAN_BALANCE] ?: 0L)
            put("tokoPurchaseCountsJson", prefs[Keys.TOKO_PURCHASE_COUNTS_JSON] ?: "{}")
            put("isInfinityKetuapoins", prefs[Keys.IS_INFINITY_KETUAPOINS] ?: false)
            put("isVipMember", prefs[Keys.IS_VIP_MEMBER] ?: false)
            put("vipPlanLabel", prefs[Keys.VIP_PLAN_LABEL] ?: "")
            put("aniRequestResolved", prefs[Keys.ANI_REQUEST_RESOLVED] ?: false)
            put("customEmailAddress", prefs[Keys.CUSTOM_EMAIL_ADDRESS] ?: "")
            put("customEmailDisplayName", prefs[Keys.CUSTOM_EMAIL_DISPLAY_NAME] ?: "")
            prefs[Keys.LEVEL_START_DAY]?.let { put("levelStartDay", it) }
            put("levelVipBoost", prefs[Keys.LEVEL_VIP_BOOST] ?: 0)
            put("profileAvatarPreset", prefs[Keys.PROFILE_AVATAR_PRESET] ?: ProfileAvatarPreset.DEFAULT_KETUA.name)
            put("juminocoreTrickUnlocked", prefs[Keys.JUMINOCORE_VIP_TRICK_UNLOCKED] ?: false)
            put("droneMaskIdentity", prefs[Keys.DRONE_PRIVACY_MASK_IDENTITY] ?: false)
            put("droneIncognitoChat", prefs[Keys.DRONE_PRIVACY_INCOGNITO_CHAT] ?: false)
            put("droneSafeFormation", prefs[Keys.DRONE_PRIVACY_SAFE_FORMATION] ?: true)
            put("droneExcludeCloud", excludeDroneChats)
            put("sleepNight20Enabled", prefs[Keys.SLEEP_NIGHT_20_ENABLED] ?: false)
            put("sleepNoon12Enabled", prefs[Keys.SLEEP_NOON_12_ENABLED] ?: false)
            put("screenViewLimitOption", ScreenViewLimitOption.fromNameOrDefault(prefs[Keys.SCREEN_VIEW_LIMIT_OPTION]).name)
            put("customSongsJson", prefs[Keys.CUSTOM_SONGS_JSON] ?: "[]")
            put("tokoCartJson", prefs[Keys.TOKO_CART_JSON] ?: "[]")
            put("smartWatchStrapId", prefs[Keys.KETUA_SMARTWATCH_STRAP_ID] ?: TokoColorOptions.PINK_CORAL.id)
        }
        return obj.toString()
    }

    suspend fun importFromBackupJson(rawJson: String): Result<String> {
        return try {
            val obj = JSONObject(rawJson.trim())
            require(obj.optString("app") == "KetuaShakillaTheCloud") {
                "Format kode pindahan The Cloud tidak valid."
            }
            context.dataStore.edit { prefs ->
                obj.optString("screenTheme").takeIf { it.isNotBlank() }?.let {
                    prefs[Keys.SCREEN_THEME] = AppScreenTheme.fromStringOrDefault(it).name
                }
                obj.optString("appLanguage").takeIf { it.isNotBlank() }?.let {
                    prefs[Keys.APP_LANGUAGE] = AppLanguage.fromNameOrDefault(it).name
                }
                prefs[Keys.BRIO_RGB_INDEX] = obj.optInt("brioRgbIndex", 0).coerceIn(0, 10)
                prefs[Keys.DRONE_MODE_INDEX] = obj.optInt("droneModeIndex", 0).coerceIn(0, 10)
                prefs[Keys.LOVE_COUNTER] = obj.optInt("loveCounter", 38).coerceAtLeast(0)
                obj.optJSONArray("masteredSurahs")?.let { arr ->
                    val set = (0 until arr.length())
                        .mapNotNull { arr.optString(it).toIntOrNull()?.toString() }
                        .toSet()
                    if (set.isNotEmpty()) prefs[Keys.MASTERED_SURAHS] = set
                }
                obj.optString("localProfileJson").takeIf { it.isNotBlank() }?.let {
                    prefs[Keys.LOCAL_PROFILE_JSON] = it
                }
                obj.optString("localFriendsJson").takeIf { it.isNotBlank() }?.let {
                    prefs[Keys.LOCAL_FRIENDS_JSON] = it
                }
                obj.optString("localChatsJson").takeIf { it.isNotBlank() }?.let {
                    prefs[Keys.LOCAL_CHATS_JSON] = it
                }
                prefs[Keys.BEST_LAYER_CAKE] = obj.optInt("bestLayerCake", 0).coerceAtLeast(0)
                prefs[Keys.BEST_CLIMB_NADHIRA] = obj.optInt("bestClimbNadhira", 0).coerceAtLeast(0)
                prefs[Keys.BEST_HIDE_SEEK] = obj.optInt("bestHideSeek", 0).coerceAtLeast(0)
                prefs[Keys.AUTO_FRIEND_NOTIFICATIONS] = obj.optBoolean("autoFriendNotifications", true)
                prefs[Keys.ZHOU_EGG_HATCHED] = obj.optBoolean("zhouEggHatched", false)
                prefs[Keys.NADHIRA_FEED_COUNT] = obj.optInt("nadhiraFeedCount", 0).coerceAtLeast(0)
                prefs[Keys.SHAKILLA_FEED_COUNT] = obj.optInt("shakillaFeedCount", 0).coerceAtLeast(0)
                prefs[Keys.SULTAN_BALANCE] = obj.optLong("sultanBalance", 0L).coerceAtLeast(0L)
                obj.optString("tokoPurchaseCountsJson").takeIf { it.isNotBlank() }?.let {
                    prefs[Keys.TOKO_PURCHASE_COUNTS_JSON] = it
                }
                prefs[Keys.IS_INFINITY_KETUAPOINS] = obj.optBoolean("isInfinityKetuapoins", false)
                prefs[Keys.IS_VIP_MEMBER] = obj.optBoolean("isVipMember", false)
                prefs[Keys.VIP_PLAN_LABEL] = obj.optString("vipPlanLabel", "")
                prefs[Keys.ANI_REQUEST_RESOLVED] = obj.optBoolean("aniRequestResolved", false)
                prefs[Keys.JUMINOCORE_VIP_TRICK_UNLOCKED] = obj.optBoolean("juminocoreTrickUnlocked", false)
                prefs[Keys.DRONE_PRIVACY_MASK_IDENTITY] = obj.optBoolean("droneMaskIdentity", false)
                prefs[Keys.DRONE_PRIVACY_INCOGNITO_CHAT] = obj.optBoolean("droneIncognitoChat", false)
                prefs[Keys.DRONE_PRIVACY_SAFE_FORMATION] = obj.optBoolean("droneSafeFormation", true)
                prefs[Keys.DRONE_PRIVACY_EXCLUDE_CLOUD] = obj.optBoolean("droneExcludeCloud", false)
                prefs[Keys.SLEEP_NIGHT_20_ENABLED] = obj.optBoolean("sleepNight20Enabled", false)
                prefs[Keys.SLEEP_NOON_12_ENABLED] = obj.optBoolean("sleepNoon12Enabled", false)
                obj.optString("screenViewLimitOption").takeIf { it.isNotBlank() }?.let { rawOpt ->
                    val resolved = ScreenViewLimitOption.fromNameOrDefault(rawOpt)
                    prefs[Keys.SCREEN_VIEW_LIMIT_OPTION] = resolved.name
                    if (resolved != ScreenViewLimitOption.TANPA_WAKTU) {
                        prefs[Keys.SCREEN_VIEW_LIMIT_STARTED_AT] = System.currentTimeMillis()
                    }
                }
                obj.optString("customSongsJson").takeIf { it.isNotBlank() }?.let {
                    prefs[Keys.CUSTOM_SONGS_JSON] = it
                }
                obj.optString("tokoCartJson").takeIf { it.isNotBlank() }?.let {
                    prefs[Keys.TOKO_CART_JSON] = it
                }
                obj.optString("smartWatchStrapId").takeIf { it.isNotBlank() }?.let {
                    prefs[Keys.KETUA_SMARTWATCH_STRAP_ID] = it
                }
                if (obj.has("levelStartDay")) {
                    prefs[Keys.LEVEL_START_DAY] = obj.optLong("levelStartDay", currentLocalDayIndex())
                }
                prefs[Keys.LEVEL_VIP_BOOST] = obj.optInt("levelVipBoost", 0).coerceIn(0, 14)
                val avatarName = obj.optString("profileAvatarPreset", "")
                if (avatarName.isNotBlank()) {
                    val resolvedAvatar = ProfileAvatarPreset.fromNameOrDefault(avatarName)
                    if (resolvedAvatar != ProfileAvatarPreset.CUSTOM_PHOTO || customAvatarFile().exists()) {
                        prefs[Keys.PROFILE_AVATAR_PRESET] = resolvedAvatar.name
                    }
                }
                val email = obj.optString("customEmailAddress", "")
                val emailName = obj.optString("customEmailDisplayName", "")
                if (email.isNotBlank()) {
                    prefs[Keys.CUSTOM_EMAIL_ADDRESS] = email.take(120)
                    prefs[Keys.CUSTOM_EMAIL_DISPLAY_NAME] = emailName.take(60)
                }
            }
            Result.success("Data pindahan dari The Cloud berhasil dimuat ke HP ini! ☁️📲✨")
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
