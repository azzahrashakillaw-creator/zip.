package com.example.ui

import android.graphics.Bitmap
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppLanguage
import com.example.data.AppScreenTheme
import com.example.data.BiodataCategory
import com.example.data.CloudFriend
import com.example.data.CloudSyncRepository
import com.example.data.DroneChatMessage
import com.example.data.DroneTikarAiService
import com.example.data.MusicPaymentTier
import com.example.data.PreferencesRepository
import com.example.data.ProfileAvatarPreset
import com.example.data.ScreenViewLimitOption
import com.example.data.ShakillaData
import com.example.data.ShakillaSong
import com.example.data.SleepAndLimitSettings
import com.example.data.SleepTriggerReason
import com.example.data.TokoCartEntry
import com.example.data.TokoColorOption
import com.example.data.TokoColorOptions
import com.example.data.TokoItem
import com.example.data.UserProfile
import com.example.data.shakillaLevelForNumber
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import java.util.UUID

enum class AppTab {
    BIODATA,
    TEMAN,
    GAMES,
    TOKO,
    MUSIK,
    DRONE_CHAT,
    SETELAN
}

enum class BiodataSubTab(val label: String) {
    PROFIL("Biodata 👑"),
    GARASI("Garasi 6 Mobil 🚗"),
    HAFALAN("25 Surat 📖")
}

enum class ClassmateFilter(val label: String) {
    SEMUA("Semua 29 👫"),
    ADMIN("Admin 👑"),
    CEWEK("Cewek 🌸"),
    COWOK("Cowok 👦")
}

sealed interface CloudDataState<out T> {
    data object Loading : CloudDataState<Nothing>
    data class Success<T>(val data: T) : CloudDataState<T>
    data class Error(val message: String) : CloudDataState<Nothing>
}

data class ShakillaUiState(
    val userId: String = "",
    val isSignedIn: Boolean = false,
    val userDisplayName: String = "Ketua Shakilla",
    val userEmail: String = "",
    val profile: UserProfile = UserProfile(),
    val isProfileLoading: Boolean = false,
    val profileError: String? = null,
    val actionBannerMessage: String? = null,
    val activeTab: AppTab = AppTab.BIODATA,
    val biodataSubTab: BiodataSubTab = BiodataSubTab.PROFIL,
    val selectedBiodataCategory: BiodataCategory = BiodataCategory.SEMUA,
    val biodataSearchQuery: String = "",
    val screenTheme: AppScreenTheme = AppScreenTheme.FRUTIG_JUMINOCORE,
    val selectedBrioRgbIndex: Int = 0,
    val selectedDroneModeIndex: Int = 0,
    val masteredSurahs: Set<Int> = (1..25).toSet(),
    val loveCounter: Int = 38,
    val cloudFriendsState: CloudDataState<List<CloudFriend>> = CloudDataState.Success(emptyList()),
    val classmateSearchQuery: String = "",
    val classmateFilter: ClassmateFilter = ClassmateFilter.SEMUA,
    val droneChatsState: CloudDataState<List<DroneChatMessage>> = CloudDataState.Success(emptyList()),
    val droneStreamingReply: String? = null,
    val isDroneTyping: Boolean = false,
    val droneChatError: String? = null,
    val bestLayerCakeScore: Int = 0,
    val bestClimbNadhiraScore: Int = 0,
    val bestHideSeekScore: Int = 0,
    val autoFriendNotificationsEnabled: Boolean = true,
    val zhouEggHatched: Boolean = false,
    val nadhiraFeedCount: Int = 0,
    val shakillaFeedCount: Int = 0,
    val appLanguage: AppLanguage = AppLanguage.INDO_ASLI,
    val sultanBalance: Long = 0L,
    val purchasedTokoCounts: Map<String, Int> = emptyMap(),
    val isInfinityKetuapoins: Boolean = false,
    val isVipMember: Boolean = false,
    val vipPlanLabel: String = "",
    val activeTokoOrder: TokoOrderTracking? = null,
    val aniRequestResolved: Boolean = false,
    val levelNumber: Int = 1,
    val profileAvatarPreset: ProfileAvatarPreset = ProfileAvatarPreset.DEFAULT_KETUA,
    val profilePhotoVersion: Long = 0L,
    val juminocoreTrickUnlocked: Boolean = false,
    val dronePrivacyMaskIdentity: Boolean = false,
    val dronePrivacyIncognitoChat: Boolean = false,
    val dronePrivacySafeFormation: Boolean = true,
    val dronePrivacyExcludeCloud: Boolean = false,
    val sleepAndLimitSettings: SleepAndLimitSettings = SleepAndLimitSettings(),
    val showSleepPreview: Boolean = false,
    val customSongs: List<ShakillaSong> = emptyList(),
    val tokoCart: List<TokoCartEntry> = emptyList(),
    val smartWatchStrapId: String = TokoColorOptions.PINK_CORAL.id
)

enum class TokoOrderStep(
    val label: String,
    val emoji: String,
    val description: String,
    val routeProgress: Float
) {
    SEDANG_DIPESAN(
        label = "Sedang Dipesan",
        emoji = "📝",
        description = "Pesanan masuk ke Toko Ketua Shakilla!",
        routeProgress = 0.14f
    ),
    SEDANG_DIKEMAS(
        label = "Sedang Dikemas",
        emoji = "📦",
        description = "Sedang dikemas rapi pakai wadah glossy & pita pink-ijo!",
        routeProgress = 0.44f
    ),
    DIKIRIM(
        label = "Dikirim",
        emoji = "🚁",
        description = "Kurir Drone Tikar lagi terbang kirim ke Jl. Cemara No 140!",
        routeProgress = 0.78f
    ),
    SELESAI(
        label = "Selesai",
        emoji = "✅",
        description = "Pesanan sudah sampai di Base Ketua Shakilla! Yeay!",
        routeProgress = 1.0f
    )
}

data class TokoOrderTracking(
    val orderId: String,
    val item: TokoItem,
    val step: TokoOrderStep,
    val showMapModal: Boolean = true,
    val colorNote: String = ""
)

private const val TAG = "ShakillaVM"
private const val AI_TIMEOUT_MS = 60_000L

class ShakillaViewModel(
    private val cloudRepo: CloudSyncRepository?,
    private val aiService: DroneTikarAiService,
    private val prefsRepo: PreferencesRepository,
    private val currentUserId: String?,
    private val currentUserDisplayName: String,
    private val currentUserEmail: String
) : ViewModel() {

    private val signedInUid: String? = currentUserId?.takeIf { it.isNotBlank() }

    private val _activeTab = MutableStateFlow(AppTab.BIODATA)
    private val _biodataSubTab = MutableStateFlow(BiodataSubTab.PROFIL)
    private val _selectedBiodataCategory = MutableStateFlow(BiodataCategory.SEMUA)
    private val _biodataSearchQuery = MutableStateFlow("")
    private val _classmateSearchQuery = MutableStateFlow("")
    private val _classmateFilter = MutableStateFlow(ClassmateFilter.SEMUA)
    private val _actionBanner = MutableStateFlow<String?>(null)

    private val _droneStreamingReply = MutableStateFlow<String?>(null)
    private val _isDroneTyping = MutableStateFlow(false)
    private val _droneChatError = MutableStateFlow<String?>(null)
    private val _incognitoDroneMessages = MutableStateFlow<List<DroneChatMessage>>(emptyList())
    private val _activeTokoOrder = MutableStateFlow<TokoOrderTracking?>(null)
    private val _showSleepPreview = MutableStateFlow(false)
    private var orderProgressionJob: Job? = null

    private data class NavUiState(
        val activeTab: AppTab,
        val biodataSubTab: BiodataSubTab,
        val bioCat: BiodataCategory,
        val bioQuery: String,
        val mateQuery: String,
        val mateFilter: ClassmateFilter,
        val banner: String?,
        val tokoOrder: TokoOrderTracking?,
        val showSleepPreview: Boolean
    )

    private data class ChatUiState(
        val chats: CloudDataState<List<DroneChatMessage>>,
        val streamingReply: String?,
        val isTyping: Boolean,
        val error: String?
    )

    private val profileStateFlow = if (signedInUid != null && cloudRepo != null) {
        cloudRepo.observeUserProfile(signedInUid)
            .map<UserProfile?, CloudDataState<UserProfile?>> { CloudDataState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val root = firestoreError ?: error
                Log.w(TAG, "Error observing user profile", root)
                emit(CloudDataState.Error(root.message ?: "Gagal memuat profil cloud."))
            }
    } else {
        prefsRepo.localUserProfile.map<UserProfile, CloudDataState<UserProfile?>> {
            CloudDataState.Success(it)
        }
    }

    private val friendsStateFlow = if (signedInUid != null && cloudRepo != null) {
        cloudRepo.observeFriends(signedInUid)
            .map<List<CloudFriend>, CloudDataState<List<CloudFriend>>> { CloudDataState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val root = firestoreError ?: error
                Log.w(TAG, "Error observing friends", root)
                emit(CloudDataState.Error(root.message ?: "Gagal memuat daftar teman."))
            }
    } else {
        prefsRepo.localFriends.map<List<CloudFriend>, CloudDataState<List<CloudFriend>>> {
            CloudDataState.Success(it)
        }
    }

    private val chatsStateFlow = if (signedInUid != null && cloudRepo != null) {
        cloudRepo.observeDroneChats(signedInUid)
            .map<List<DroneChatMessage>, CloudDataState<List<DroneChatMessage>>> {
                CloudDataState.Success(it)
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val root = firestoreError ?: error
                Log.w(TAG, "Error observing drone chats", root)
                emit(CloudDataState.Error(root.message ?: "Gagal memuat riwayat chat Drone Tikar."))
            }
    } else {
        prefsRepo.localDroneChats.map<List<DroneChatMessage>, CloudDataState<List<DroneChatMessage>>> {
            CloudDataState.Success(it)
        }
    }

    private val navFlow = combine(
        combine(_activeTab, _biodataSubTab, _selectedBiodataCategory, _biodataSearchQuery) { tab, sub, cat, q ->
            listOf(tab, sub, cat, q)
        },
        _classmateSearchQuery,
        _classmateFilter,
        combine(_actionBanner, _activeTokoOrder, _showSleepPreview) { banner, tokoOrder, sleepPreview ->
            Triple(banner, tokoOrder, sleepPreview)
        }
    ) { bioPart, mateQ, mateFilter, overlayPart ->
        NavUiState(
            activeTab = bioPart[0] as AppTab,
            biodataSubTab = bioPart[1] as BiodataSubTab,
            bioCat = bioPart[2] as BiodataCategory,
            bioQuery = bioPart[3] as String,
            mateQuery = mateQ,
            mateFilter = mateFilter,
            banner = overlayPart.first,
            tokoOrder = overlayPart.second,
            showSleepPreview = overlayPart.third
        )
    }

    private val effectiveChatsFlow = combine(
        chatsStateFlow,
        prefsRepo.safetyPrivacyState,
        _incognitoDroneMessages
    ) { persistedChats, safetyPrivacy, incognitoMsgs ->
        if (safetyPrivacy.droneIncognitoChat) {
            CloudDataState.Success(incognitoMsgs)
        } else {
            persistedChats
        }
    }

    private val chatCombineFlow = combine(
        effectiveChatsFlow,
        _droneStreamingReply,
        _isDroneTyping,
        _droneChatError
    ) { chats, streaming, typing, err ->
        ChatUiState(chats, streaming, typing, err)
    }

    private data class LocalPrefsBundle(
        val theme: AppScreenTheme,
        val scores: Triple<Int, Int, Int>,
        val care: Triple<Boolean, Boolean, Int>,
        val shakillaFeedCount: Int,
        val language: AppLanguage,
        val tokoCounts: Map<String, Int>,
        val vipState: PreferencesRepository.KetuapoinsVipState,
        val aniRequestResolved: Boolean,
        val customEmailProfile: Pair<String, String>,
        val levelNumber: Int,
        val avatarState: Pair<String, Long>,
        val safetyPrivacy: PreferencesRepository.SafetyPrivacyState,
        val sleepAndLimitSettings: SleepAndLimitSettings,
        val customSongs: List<ShakillaSong>,
        val tokoCart: List<TokoCartEntry>,
        val smartWatchStrapId: String
    )

    private val localPrefsBundle = combine(
        prefsRepo.screenTheme,
        prefsRepo.gameBestScores,
        prefsRepo.friendCareState,
        combine(
            prefsRepo.shakillaFeedCount,
            prefsRepo.appLanguage,
            prefsRepo.tokoState,
            prefsRepo.ketuapoinsVipState,
            prefsRepo.aniRequestResolved
        ) { shakillaFeed, lang, toko, vip, aniResolved ->
            listOf(shakillaFeed, lang, toko.second, vip, aniResolved)
        },
        combine(
            prefsRepo.customEmailProfile,
            prefsRepo.currentLevelNumber,
            prefsRepo.profileAvatarState,
            prefsRepo.safetyPrivacyState,
            combine(
                prefsRepo.sleepAndLimitSettings,
                prefsRepo.customSongs,
                prefsRepo.tokoCartEntries,
                prefsRepo.smartWatchStrapId
            ) { sleepSettings, songs, cart, strapId ->
                listOf(sleepSettings, songs, cart, strapId)
            }
        ) { customEmail, levelNum, avatarState, safetyPrivacy, musicAndToko ->
            listOf(
                customEmail,
                levelNum,
                avatarState,
                safetyPrivacy,
                musicAndToko[0],
                musicAndToko[1],
                musicAndToko[2],
                musicAndToko[3]
            )
        }
    ) { theme, scores, care, extra, accountLevel ->
        @Suppress("UNCHECKED_CAST")
        LocalPrefsBundle(
            theme = theme,
            scores = scores,
            care = care,
            shakillaFeedCount = extra[0] as Int,
            language = extra[1] as AppLanguage,
            tokoCounts = extra[2] as Map<String, Int>,
            vipState = extra[3] as PreferencesRepository.KetuapoinsVipState,
            aniRequestResolved = extra[4] as Boolean,
            customEmailProfile = accountLevel[0] as Pair<String, String>,
            levelNumber = accountLevel[1] as Int,
            avatarState = accountLevel[2] as Pair<String, Long>,
            safetyPrivacy = accountLevel[3] as PreferencesRepository.SafetyPrivacyState,
            sleepAndLimitSettings = accountLevel[4] as SleepAndLimitSettings,
            customSongs = accountLevel[5] as List<ShakillaSong>,
            tokoCart = accountLevel[6] as List<TokoCartEntry>,
            smartWatchStrapId = accountLevel[7] as String
        )
    }

    val uiState: StateFlow<ShakillaUiState> = combine(
        profileStateFlow,
        friendsStateFlow,
        chatCombineFlow,
        localPrefsBundle,
        navFlow
    ) { profState, friendsState, chatState, localBundle, nav ->
        val localTheme = localBundle.theme
        val gameScores = localBundle.scores
        val careState = localBundle.care
        val profile = (profState as? CloudDataState.Success)?.data ?: UserProfile(
            userId = signedInUid.orEmpty(),
            displayName = currentUserDisplayName.ifBlank { "Ketua Shakilla" },
            email = currentUserEmail
        )
        val effectiveTheme = if (signedInUid != null) {
            (profState as? CloudDataState.Success)?.data?.let {
                AppScreenTheme.fromStringOrDefault(it.screenTheme)
            } ?: localTheme
        } else {
            localTheme
        }

        val resolvedEmail = if (signedInUid != null) {
            profile.email.ifBlank { currentUserEmail }
        } else {
            localBundle.customEmailProfile.first.ifBlank { profile.email.ifBlank { currentUserEmail } }
        }
        val resolvedDisplayName = if (signedInUid != null) {
            profile.displayName.ifBlank { currentUserDisplayName }
        } else {
            localBundle.customEmailProfile.second.ifBlank {
                profile.displayName.ifBlank { currentUserDisplayName }
            }
        }

        ShakillaUiState(
            userId = signedInUid.orEmpty(),
            isSignedIn = signedInUid != null,
            userDisplayName = resolvedDisplayName,
            userEmail = resolvedEmail,
            profile = profile,
            isProfileLoading = profState is CloudDataState.Loading,
            profileError = (profState as? CloudDataState.Error)?.message,
            actionBannerMessage = nav.banner,
            activeTab = nav.activeTab,
            biodataSubTab = nav.biodataSubTab,
            selectedBiodataCategory = nav.bioCat,
            biodataSearchQuery = nav.bioQuery,
            screenTheme = effectiveTheme,
            selectedBrioRgbIndex = profile.brioRgbIndex.toInt(),
            selectedDroneModeIndex = profile.droneModeIndex.toInt(),
            masteredSurahs = profile.masteredSurahs.map { it.toInt() }.toSet(),
            loveCounter = profile.loveCounter.toInt(),
            cloudFriendsState = friendsState,
            classmateSearchQuery = nav.mateQuery,
            classmateFilter = nav.mateFilter,
            droneChatsState = chatState.chats,
            droneStreamingReply = chatState.streamingReply,
            isDroneTyping = chatState.isTyping,
            droneChatError = chatState.error,
            bestLayerCakeScore = gameScores.first,
            bestClimbNadhiraScore = gameScores.second,
            bestHideSeekScore = gameScores.third,
            autoFriendNotificationsEnabled = careState.first,
            zhouEggHatched = careState.second,
            nadhiraFeedCount = careState.third,
            shakillaFeedCount = localBundle.shakillaFeedCount,
            appLanguage = localBundle.language,
            sultanBalance = localBundle.vipState.balance,
            purchasedTokoCounts = localBundle.tokoCounts,
            isInfinityKetuapoins = localBundle.vipState.isInfinity,
            isVipMember = localBundle.vipState.isVipMember,
            vipPlanLabel = localBundle.vipState.vipPlanLabel,
            activeTokoOrder = nav.tokoOrder,
            aniRequestResolved = localBundle.aniRequestResolved,
            levelNumber = localBundle.levelNumber,
            profileAvatarPreset = ProfileAvatarPreset.fromNameOrDefault(localBundle.avatarState.first),
            profilePhotoVersion = localBundle.avatarState.second,
            juminocoreTrickUnlocked = localBundle.safetyPrivacy.juminocoreTrickUnlocked,
            dronePrivacyMaskIdentity = localBundle.safetyPrivacy.droneMaskIdentity,
            dronePrivacyIncognitoChat = localBundle.safetyPrivacy.droneIncognitoChat,
            dronePrivacySafeFormation = localBundle.safetyPrivacy.droneSafeFormation,
            dronePrivacyExcludeCloud = localBundle.safetyPrivacy.droneExcludeCloud,
            sleepAndLimitSettings = localBundle.sleepAndLimitSettings,
            showSleepPreview = nav.showSleepPreview,
            customSongs = localBundle.customSongs,
            tokoCart = localBundle.tokoCart,
            smartWatchStrapId = localBundle.smartWatchStrapId
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = ShakillaUiState(
            userId = signedInUid.orEmpty(),
            isSignedIn = signedInUid != null,
            userDisplayName = currentUserDisplayName,
            userEmail = currentUserEmail
        )
    )

    init {
        viewModelScope.launch {
            prefsRepo.ensureDailyLevelInitialized()
        }
        if (signedInUid != null && cloudRepo != null) {
            viewModelScope.launch {
                val localTheme = prefsRepo.screenTheme.first()
                val localProfile = prefsRepo.localUserProfile.first()
                cloudRepo.ensureUserProfileInitialized(
                    userId = signedInUid,
                    displayName = currentUserDisplayName,
                    email = currentUserEmail,
                    defaultTheme = localTheme,
                    seedProfile = localProfile
                ).onFailure { err ->
                    _actionBanner.value = err.localizedMessage ?: "Gagal inisialisasi profil cloud."
                }
            }
        }
    }

    fun selectTab(tab: AppTab) {
        _activeTab.value = tab
    }

    fun selectBiodataSubTab(subTab: BiodataSubTab) {
        _biodataSubTab.value = subTab
    }

    fun selectBiodataCategory(category: BiodataCategory) {
        _selectedBiodataCategory.value = category
    }

    fun onBiodataSearchChanged(query: String) {
        _biodataSearchQuery.value = query
    }

    fun clearBanner() {
        _actionBanner.value = null
    }

    fun showBanner(message: String) {
        _actionBanner.value = message
    }

    fun clearCustomEmailLogin() {
        viewModelScope.launch {
            prefsRepo.clearCustomEmailProfile()
            _actionBanner.value = "Keluar dari sesi Email Sendiri. Kembali ke Mode Tamu! 👤"
        }
    }

    fun selectProfileAvatarPreset(preset: ProfileAvatarPreset) {
        viewModelScope.launch {
            prefsRepo.setProfileAvatarPreset(preset.name)
            _actionBanner.value = "Foto profil diubah ke ${preset.emoji} ${preset.title}!"
        }
    }

    fun setProfilePhotoFromGallery(uri: Uri) {
        viewModelScope.launch {
            prefsRepo.saveCustomProfilePhotoFromUri(uri)
                .onSuccess {
                    _actionBanner.value = "Foto profil dari Galeri berhasil dipasang! 🖼️✨"
                }
                .onFailure { err ->
                    _actionBanner.value = err.localizedMessage ?: "Gagal memuat foto dari Galeri."
                }
        }
    }

    fun setProfilePhotoFromCamera(bitmap: Bitmap) {
        viewModelScope.launch {
            prefsRepo.saveCustomProfilePhotoBitmap(bitmap)
                .onSuccess {
                    _actionBanner.value = "Foto profil dari Kamera berhasil dipasang! 📷✨"
                }
                .onFailure { err ->
                    _actionBanner.value = err.localizedMessage ?: "Gagal menyimpan foto dari Kamera."
                }
        }
    }

    suspend fun loadCustomProfileBitmap(): Bitmap? = prefsRepo.loadCustomProfileBitmap()

    suspend fun resetAppToInitialState() {
        orderProgressionJob?.cancel()
        orderProgressionJob = null
        _activeTokoOrder.value = null
        _activeTab.value = AppTab.BIODATA
        _biodataSubTab.value = BiodataSubTab.PROFIL
        _selectedBiodataCategory.value = BiodataCategory.SEMUA
        _biodataSearchQuery.value = ""
        _classmateSearchQuery.value = ""
        _classmateFilter.value = ClassmateFilter.SEMUA
        _droneChatError.value = null
        _droneStreamingReply.value = null
        _isDroneTyping.value = false
        _incognitoDroneMessages.value = emptyList()
        _showSleepPreview.value = false
        _actionBanner.value = null
        prefsRepo.resetAllPreferences()
        prefsRepo.ensureDailyLevelInitialized()
    }

    fun boostVipLevelFast(steps: Int = 1) {
        if (!uiState.value.isVipMember) {
            _actionBanner.value = "Fitur Naik Level Cepat khusus member KetuaShakillaVIP! Aktifkan VIP di Setelan ⚡👑"
            return
        }
        viewModelScope.launch {
            val newLevel = prefsRepo.boostVipLevel(steps)
            val lvl = shakillaLevelForNumber(newLevel)
            _actionBanner.value = if (newLevel >= 15) {
                "👑 VIP TURBO! Kamu sudah mencapai Level 15 (${lvl.name} ${lvl.emoji})! 🏆✨"
            } else {
                "⚡ VIP Naik Cepat! Sekarang Level ${lvl.number}/15: ${lvl.name} ${lvl.emoji}"
            }
        }
    }

    suspend fun saveDataToTheCloud(): Result<String> {
        val current = uiState.value
        prefsRepo.exportAllToBackupJson()
        return if (signedInUid != null && cloudRepo != null) {
            cloudRepo.saveProfileToCloud(
                userId = signedInUid,
                profile = current.profile,
                theme = current.screenTheme
            ).map {
                val msg = "Data berhasil di-save ke The Cloud (Firestore)! ☁️✅"
                _actionBanner.value = msg
                msg
            }
        } else {
            val msg = "Data siap dipindah lewat Paket Backup The Cloud! Salin kodenya atau login Google/Apple untuk Cloud Sync otomatis ☁️📦"
            _actionBanner.value = msg
            Result.success(msg)
        }
    }

    suspend fun restoreDataFromTheCloud(): Result<String> {
        return if (signedInUid != null && cloudRepo != null) {
            cloudRepo.fetchProfileFromCloud(signedInUid).map { cloudProfile ->
                if (cloudProfile != null) {
                    val cloudTheme = AppScreenTheme.fromStringOrDefault(cloudProfile.screenTheme)
                    prefsRepo.setScreenTheme(cloudTheme)
                    val msg = "Data berhasil dipindah & dimuat dari The Cloud (${cloudProfile.displayName})! ☁️📲✨"
                    _actionBanner.value = msg
                    msg
                } else {
                    val msg = "Belum ada data tersimpan di The Cloud untuk akun ini. Klik Save Data dulu ya! ☁️"
                    _actionBanner.value = msg
                    msg
                }
            }
        } else {
            Result.failure(
                IllegalStateException("Login Google/Apple dulu untuk muat dari Cloud Firestore, atau tempel Kode Pindah Data di bawah!")
            )
        }
    }

    suspend fun exportTheCloudTransferCode(): String {
        return prefsRepo.exportAllToBackupJson()
    }

    suspend fun importTheCloudTransferCode(rawCode: String): Result<String> {
        val result = prefsRepo.importFromBackupJson(rawCode)
        result.onSuccess { msg ->
            _actionBanner.value = msg
        }
        return result
    }

    fun setScreenTheme(theme: AppScreenTheme) {
        viewModelScope.launch {
            prefsRepo.setScreenTheme(theme)
            if (signedInUid != null && cloudRepo != null) {
                cloudRepo.updateScreenTheme(signedInUid, theme).onFailure { err ->
                    _actionBanner.value = err.localizedMessage ?: "Gagal menyimpan tema ke cloud."
                }
            }
        }
    }

    fun updateBiodata(
        nickname: String,
        school: String,
        hobbies: String,
        favoriteColors: String,
        device: String,
        foodDrink: String,
        motto: String
    ) {
        viewModelScope.launch {
            if (signedInUid != null && cloudRepo != null) {
                cloudRepo.updateBiodata(
                    userId = signedInUid,
                    bioNickname = nickname,
                    bioSchool = school,
                    bioHobbies = hobbies,
                    bioFavoriteColors = favoriteColors,
                    bioDevice = device,
                    bioFoodDrink = foodDrink,
                    bioMotto = motto
                ).onSuccess {
                    _actionBanner.value = "Biodata tersimpan ke Cloud! ☁️✨"
                }.onFailure { err ->
                    _actionBanner.value = err.localizedMessage ?: "Gagal menyimpan biodata."
                }
            } else {
                prefsRepo.updateLocalBiodata(
                    nickname, school, hobbies, favoriteColors, device, foodDrink, motto
                )
                _actionBanner.value = "Biodata tersimpan di HP ini! 📱✨"
            }
        }
    }

    fun selectBrioRgb(index: Int) {
        viewModelScope.launch {
            if (signedInUid != null && cloudRepo != null) {
                cloudRepo.updateBrioRgb(signedInUid, index).onFailure { err ->
                    _actionBanner.value = err.localizedMessage ?: "Gagal memperbarui mode RGB."
                }
            } else {
                prefsRepo.setBrioRgbIndex(index)
            }
        }
    }

    fun selectDroneMode(index: Int) {
        viewModelScope.launch {
            if (signedInUid != null && cloudRepo != null) {
                cloudRepo.updateDroneMode(signedInUid, index).onFailure { err ->
                    _actionBanner.value = err.localizedMessage ?: "Gagal memperbarui mode Drone."
                }
            } else {
                prefsRepo.setDroneModeIndex(index)
            }
        }
    }

    fun toggleSurahMastered(surahNumber: Int) {
        viewModelScope.launch {
            val current = uiState.value.masteredSurahs.toMutableSet()
            if (current.contains(surahNumber)) {
                current.remove(surahNumber)
            } else {
                current.add(surahNumber)
            }
            val updated = current.map { it.toLong() }
            if (signedInUid != null && cloudRepo != null) {
                cloudRepo.updateMasteredSurahs(signedInUid, updated).onFailure { err ->
                    _actionBanner.value = err.localizedMessage ?: "Gagal memperbarui hafalan."
                }
            } else {
                prefsRepo.setMasteredSurahs(updated)
            }
        }
    }

    fun sendLoveReaction() {
        viewModelScope.launch {
            if (signedInUid != null && cloudRepo != null) {
                cloudRepo.incrementLoveCounter(signedInUid).onFailure { err ->
                    _actionBanner.value = err.localizedMessage ?: "Gagal mengirim love."
                }
            } else {
                prefsRepo.incrementLoveCounter()
            }
        }
    }

    fun onClassmateSearchChanged(query: String) {
        _classmateSearchQuery.value = query
    }

    fun selectClassmateFilter(filter: ClassmateFilter) {
        _classmateFilter.value = filter
    }

    fun addFriend(name: String, emoji: String, roleTag: String, note: String) {
        if (name.trim().isEmpty()) return
        viewModelScope.launch {
            if (signedInUid != null && cloudRepo != null) {
                cloudRepo.addFriend(signedInUid, name, emoji, roleTag, note)
                    .onSuccess {
                        _actionBanner.value = "Teman $name tersimpan ke Cloud! 🤝☁️"
                    }
                    .onFailure { err ->
                        _actionBanner.value = err.localizedMessage ?: "Gagal menambahkan teman."
                    }
            } else {
                prefsRepo.addLocalFriend(name, emoji, roleTag, note)
                _actionBanner.value = "Teman $name ditambahkan! 🤝✨"
            }
        }
    }

    fun updateFriend(friendId: String, name: String, emoji: String, roleTag: String, note: String) {
        if (name.trim().isEmpty()) return
        viewModelScope.launch {
            if (signedInUid != null && cloudRepo != null) {
                cloudRepo.updateFriend(signedInUid, friendId, name, emoji, roleTag, note)
                    .onSuccess { _actionBanner.value = "Info teman $name diperbarui! ✨" }
                    .onFailure { err -> _actionBanner.value = err.localizedMessage ?: "Gagal memperbarui." }
            } else {
                prefsRepo.updateLocalFriend(friendId, name, emoji, roleTag, note)
                _actionBanner.value = "Info teman $name diperbarui! ✨"
            }
        }
    }

    fun deleteFriend(friendId: String) {
        viewModelScope.launch {
            if (signedInUid != null && cloudRepo != null) {
                cloudRepo.deleteFriend(signedInUid, friendId)
                    .onFailure { err -> _actionBanner.value = err.localizedMessage ?: "Gagal menghapus." }
            } else {
                prefsRepo.deleteLocalFriend(friendId)
            }
        }
    }

    fun respondToAniFriendRequest(accepted: Boolean) {
        viewModelScope.launch {
            prefsRepo.setAniRequestResolved(true)
            if (accepted) {
                if (signedInUid != null && cloudRepo != null) {
                    cloudRepo.addFriend(
                        userId = signedInUid,
                        name = "Ani",
                        emoji = "🌸",
                        roleTag = "Teman Baru! 🤝",
                        note = "Ani Ingin Berteman — Sudah diizinkan!"
                    ).onFailure { err ->
                        _actionBanner.value = err.localizedMessage ?: "Gagal menambahkan Ani ke Cloud."
                    }
                } else {
                    prefsRepo.addLocalFriend(
                        name = "Ani",
                        emoji = "🌸",
                        roleTag = "Teman Baru! 🤝",
                        note = "Ani Ingin Berteman — Sudah diizinkan!"
                    )
                }
                _actionBanner.value = "Yey! Ani sekarang berteman denganmu! 🌸✨"
            } else {
                _actionBanner.value = "Permintaan berteman Ani ditolak (Tidak, Terima kasih). 👋"
            }
        }
    }

    fun sendDroneMessage(rawMessage: String) {
        val cleanText = rawMessage.trim()
        if (cleanText.isEmpty() || _isDroneTyping.value) return

        val snapshot = uiState.value
        val activeMode = ShakillaData.droneModes.getOrElse(snapshot.selectedDroneModeIndex) {
            ShakillaData.droneModes.first()
        }
        val history = (snapshot.droneChatsState as? CloudDataState.Success)?.data ?: emptyList()

        viewModelScope.launch {
            _droneChatError.value = null
            _isDroneTyping.value = true
            _droneStreamingReply.value = ""

            if (snapshot.dronePrivacyIncognitoChat) {
                val incognitoUserMsg = DroneChatMessage(
                    id = UUID.randomUUID().toString(),
                    userId = signedInUid.orEmpty(),
                    sender = "user",
                    text = cleanText,
                    droneMode = activeMode.title
                )
                _incognitoDroneMessages.value = _incognitoDroneMessages.value + incognitoUserMsg
            } else if (signedInUid != null && cloudRepo != null) {
                val saveUserResult = cloudRepo.saveDroneChatMessage(
                    userId = signedInUid,
                    sender = "user",
                    text = cleanText,
                    droneMode = activeMode.title
                )
                if (saveUserResult.isFailure) {
                    _isDroneTyping.value = false
                    _droneStreamingReply.value = null
                    _droneChatError.value = saveUserResult.exceptionOrNull()?.localizedMessage
                        ?: "Gagal mengirim pesan ke Cloud."
                    return@launch
                }
            } else {
                prefsRepo.addLocalDroneChat("user", cleanText, activeMode.title)
            }

            val accumulated = StringBuilder()
            try {
                withTimeout(AI_TIMEOUT_MS) {
                    aiService.streamReply(
                        userMessage = cleanText,
                        activeDroneMode = activeMode,
                        recentHistory = history,
                        userNickname = snapshot.profile.bioNickname.ifBlank { snapshot.userDisplayName },
                        responseLanguage = snapshot.appLanguage,
                        maskIdentity = snapshot.dronePrivacyMaskIdentity,
                        safeFormationOnly = snapshot.dronePrivacySafeFormation
                    ).collect { chunk ->
                        accumulated.append(chunk)
                        _droneStreamingReply.value = accumulated.toString()
                    }
                }
                val finalReply = accumulated.toString().trim()
                if (finalReply.isNotEmpty()) {
                    if (snapshot.dronePrivacyIncognitoChat) {
                        val incognitoDroneMsg = DroneChatMessage(
                            id = UUID.randomUUID().toString(),
                            userId = signedInUid.orEmpty(),
                            sender = "drone",
                            text = finalReply,
                            droneMode = activeMode.title
                        )
                        _incognitoDroneMessages.value = _incognitoDroneMessages.value + incognitoDroneMsg
                    } else if (signedInUid != null && cloudRepo != null) {
                        cloudRepo.saveDroneChatMessage(
                            userId = signedInUid,
                            sender = "drone",
                            text = finalReply,
                            droneMode = activeMode.title
                        ).onFailure { err ->
                            _droneChatError.value = err.localizedMessage ?: "Balasan gagal disimpan."
                        }
                    } else {
                        prefsRepo.addLocalDroneChat("drone", finalReply, activeMode.title)
                    }
                } else {
                    _droneChatError.value = "Drone Tikar tidak memberikan jawaban. Coba lagi ya!"
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Drone Tikar AI timed out", e)
                _droneChatError.value = "Sinyal Drone Tikar timeout (60 detik). Coba kirim lagi ya! 🚁"
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Drone Tikar AI generation failed", e)
                _droneChatError.value = e.localizedMessage
                    ?: "Gagal menghubungi Drone Tikar AI. Periksa koneksi internetmu."
            } finally {
                _isDroneTyping.value = false
                _droneStreamingReply.value = null
            }
        }
    }

    fun clearDroneChatHistory() {
        viewModelScope.launch {
            _incognitoDroneMessages.value = emptyList()
            if (uiState.value.dronePrivacyIncognitoChat) {
                return@launch
            }
            if (signedInUid != null && cloudRepo != null) {
                cloudRepo.clearDroneChats(signedInUid).onFailure { err ->
                    _droneChatError.value = err.localizedMessage ?: "Gagal menghapus riwayat chat."
                }
            } else {
                prefsRepo.clearLocalDroneChats()
            }
        }
    }

    fun dismissDroneError() {
        _droneChatError.value = null
    }

    fun recordGameScore(gameKey: String, score: Int) {
        viewModelScope.launch {
            prefsRepo.saveGameBestScore(gameKey, score)
        }
    }

    fun setAutoFriendNotifications(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setAutoFriendNotifications(enabled)
        }
    }

    fun hatchZhouEgg() {
        viewModelScope.launch {
            prefsRepo.setZhouEggHatched(true)
            _actionBanner.value = "Telur menetas! Selamat datang teman baru: Zhou! 🐣✨"
        }
    }

    fun feedNadhira() {
        viewModelScope.launch {
            prefsRepo.incrementNadhiraFeedCount()
            _actionBanner.value = "Nyam nyam! Nadhira senang dikasih makan! 🍣💚"
        }
    }

    fun feedShakilla(foodLabel: String) {
        viewModelScope.launch {
            prefsRepo.incrementShakillaFeedCount()
            _actionBanner.value = "Nyam nyam! Ketua Shakilla makan $foodLabel! 🍣🍎👑"
        }
    }

    fun setAppLanguage(language: AppLanguage) {
        viewModelScope.launch {
            prefsRepo.setAppLanguage(language)
            _actionBanner.value = "${language.flag} Bahasa diubah ke ${language.labelIndo} (${language.nativeLabel}) • Nama App: ${language.appName}!"
        }
    }

    fun buyTokoItem(item: TokoItem, selectedColor: TokoColorOption? = null) {
        viewModelScope.launch {
            val bought = prefsRepo.buyTokoItem(item, selectedColor)
            if (bought) {
                val colorLabel = selectedColor?.let { "${it.emoji} ${it.label}" }.orEmpty()
                startOrderTracking(item = item, colorNote = colorLabel)
                _actionBanner.value = if (uiState.value.isVipMember) {
                    "VIP Gratis Beli! Pesanan ${item.name}${if (colorLabel.isNotBlank()) " ($colorLabel)" else ""} diproses! 🗺️👑"
                } else {
                    "Pesanan ${item.name}${if (colorLabel.isNotBlank()) " ($colorLabel)" else ""} (${item.priceLabel}) masuk! 🗺️🛍️"
                }
            } else {
                _actionBanner.value = "Saldo Ketuapoins masih 0 / kurang! Isi lagi di Setelan atau coba KetuaShakillaVIP! 💳✨"
            }
        }
    }

    fun addToTokoCart(item: TokoItem, selectedColor: TokoColorOption) {
        viewModelScope.launch {
            prefsRepo.addToTokoCart(item, selectedColor)
            _actionBanner.value = "🛒 ${item.name} (${selectedColor.emoji} ${selectedColor.label}) masuk keranjang!"
        }
    }

    fun updateTokoCartQuantity(itemId: String, colorId: String, delta: Int) {
        viewModelScope.launch {
            prefsRepo.updateTokoCartQuantity(itemId, colorId, delta)
        }
    }

    fun removeFromTokoCart(itemId: String, colorId: String) {
        viewModelScope.launch {
            prefsRepo.removeFromTokoCart(itemId, colorId)
        }
    }

    fun clearTokoCart() {
        viewModelScope.launch {
            prefsRepo.clearTokoCart()
            _actionBanner.value = "🧹 Keranjang belanja dikosongkan."
        }
    }

    fun checkoutTokoCart() {
        viewModelScope.launch {
            when (val res = prefsRepo.checkoutTokoCart(ShakillaData.tokoItems)) {
                is PreferencesRepository.TokoCheckoutResult.Success -> {
                    startOrderTracking(item = res.leadItem, colorNote = res.colorSummary)
                    _actionBanner.value = if (res.totalPaid == 0L) {
                        "👑 Checkout VIP Gratis ${res.totalQuantity} produk! Cek peta pengiriman! 🗺️"
                    } else {
                        "🛍️ Checkout ${res.totalQuantity} produk berhasil! Cek peta pengiriman! 🗺️"
                    }
                }
                is PreferencesRepository.TokoCheckoutResult.Failure -> {
                    _actionBanner.value = res.message
                }
            }
        }
    }

    fun selectSmartWatchStrap(strapId: String) {
        viewModelScope.launch {
            prefsRepo.setSmartWatchStrapId(strapId)
            val strapLabel = if (strapId == TokoColorOptions.GREEN_SMISKI.id) {
                "Green Smiski 💚🧚‍♀️"
            } else {
                "Pink Coral 🩷🌸"
            }
            _actionBanner.value = "⌚ Strap KetuaSmartWatch diganti ke $strapLabel! ✨"
        }
    }

    private fun startOrderTracking(item: TokoItem, colorNote: String = "") {
        val orderId = UUID.randomUUID().toString()
        _activeTokoOrder.value = TokoOrderTracking(
            orderId = orderId,
            item = item,
            step = TokoOrderStep.SEDANG_DIPESAN,
            showMapModal = true,
            colorNote = colorNote
        )
        orderProgressionJob?.cancel()
        orderProgressionJob = viewModelScope.launch {
            val steps = listOf(
                TokoOrderStep.SEDANG_DIKEMAS to 2_200L,
                TokoOrderStep.DIKIRIM to 2_400L,
                TokoOrderStep.SELESAI to 2_800L
            )
            for ((nextStep, waitMs) in steps) {
                delay(waitMs)
                val current = _activeTokoOrder.value ?: break
                if (current.orderId != orderId) break
                if (nextStep.ordinal > current.step.ordinal) {
                    _activeTokoOrder.value = current.copy(step = nextStep)
                }
            }
        }
    }

    fun openTokoOrderMap() {
        val current = _activeTokoOrder.value ?: return
        _activeTokoOrder.value = current.copy(showMapModal = true)
    }

    fun dismissTokoOrderMap() {
        val current = _activeTokoOrder.value ?: return
        _activeTokoOrder.value = current.copy(showMapModal = false)
    }

    fun selectTokoOrderStep(step: TokoOrderStep) {
        val current = _activeTokoOrder.value ?: return
        orderProgressionJob?.cancel()
        _activeTokoOrder.value = current.copy(step = step)
    }

    fun advanceTokoOrderStep() {
        val current = _activeTokoOrder.value ?: return
        val next = when (current.step) {
            TokoOrderStep.SEDANG_DIPESAN -> TokoOrderStep.SEDANG_DIKEMAS
            TokoOrderStep.SEDANG_DIKEMAS -> TokoOrderStep.DIKIRIM
            TokoOrderStep.DIKIRIM -> TokoOrderStep.SELESAI
            TokoOrderStep.SELESAI -> TokoOrderStep.SELESAI
        }
        orderProgressionJob?.cancel()
        _activeTokoOrder.value = current.copy(step = next)
    }

    fun claimSultanBonus() {
        viewModelScope.launch {
            prefsRepo.addSultanBonus(50_000_000L)
            _actionBanner.value = "Bonus Sultan +50jt Ketuapoins masuk ke saldo! 💎👑"
        }
    }

    fun topUpKetuapoins(amount: Long, label: String) {
        viewModelScope.launch {
            prefsRepo.addSultanBonus(amount)
            _actionBanner.value = "Berhasil isi $label ke Saldo Anda! 🪙👑✨"
        }
    }

    fun activateInfinityKetuapoins() {
        viewModelScope.launch {
            prefsRepo.setInfinityKetuapoins(true)
            _actionBanner.value = "Ketuapoins Infinity ♾️ AKTIF! Saldo tak terbatas! 👑✨"
        }
    }

    fun activateKetuaShakillaVip(planLabel: String) {
        viewModelScope.launch {
            val isTanpaHabis = planLabel.contains("Tanpa Habis", ignoreCase = true)
            prefsRepo.setVipMember(isVip = true, planLabel = planLabel)
            if (isTanpaHabis) {
                prefsRepo.setInfinityKetuapoins(true)
            }
            _actionBanner.value = if (isTanpaHabis) {
                "VIP Tanpa Habis ♾️ AKTIF! Sehari-hari Gratis Beli & SamKeyboard! 👑⚡✨"
            } else {
                "Selamat! KetuaShakillaVIP ($planLabel) AKTIF! Toko Gratis & SamKeyboard! 👑⚡✨"
            }
        }
    }

    fun deactivateKetuaShakillaVip() {
        viewModelScope.launch {
            prefsRepo.setVipMember(isVip = false, planLabel = "")
            _actionBanner.value = "Kembali ke mode Gratis biasa."
        }
    }

    fun unlockJuminocoreVipTricks() {
        viewModelScope.launch {
            prefsRepo.setJuminocoreTrickUnlocked(true)
            _actionBanner.value = "🔓 Password Juminocore VIP Terbuka! Semua Trik Rahasia Ketua kini bisa dilihat! 👑✨"
        }
    }

    fun activateVipAndUnlockJuminocoreTricks() {
        viewModelScope.launch {
            prefsRepo.setVipMember(isVip = true, planLabel = "VIP Tanpa Habis ♾️ • Sehari-hari")
            prefsRepo.setInfinityKetuapoins(true)
            prefsRepo.setJuminocoreTrickUnlocked(true)
            _actionBanner.value = "👑 KetuaShakillaVIP & Trik Rahasia Juminocore AKTIF! Selamat melihat semua trik! 🔓⚡✨"
        }
    }

    fun lockJuminocoreVipTricks() {
        viewModelScope.launch {
            prefsRepo.setJuminocoreTrickUnlocked(false)
            _actionBanner.value = "🔒 Vault Trik Juminocore VIP dikunci kembali."
        }
    }

    fun claimJuminocoreVipTrickBonus() {
        viewModelScope.launch {
            prefsRepo.addSultanBonus(500_000L)
            _actionBanner.value = "🎁 Trik VIP Berhasil! +500rb Ketuapoins masuk saldo! 🪙👑✨"
        }
    }

    fun setDronePrivacyMaskIdentity(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setDronePrivacyMaskIdentity(enabled)
            _actionBanner.value = if (enabled) {
                "🛡️ Pecahan 1 Aktif: Identitas & alamat base disamarkan di Drone Tikar!"
            } else {
                "🛡️ Pecahan 1 Nonaktif: Mode tampilan identitas normal."
            }
        }
    }

    fun setDronePrivacyIncognitoChat(enabled: Boolean) {
        viewModelScope.launch {
            if (!enabled) {
                _incognitoDroneMessages.value = emptyList()
            }
            prefsRepo.setDronePrivacyIncognitoChat(enabled)
            _actionBanner.value = if (enabled) {
                "🕵️‍♀️ Pecahan 2 Aktif: Chat Rahasia Drone Tikar tidak disimpan permanen!"
            } else {
                "🕵️‍♀️ Pecahan 2 Nonaktif: Chat Drone Tikar kembali disimpan ke riwayat."
            }
        }
    }

    fun setDronePrivacySafeFormation(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setDronePrivacySafeFormation(enabled)
            _actionBanner.value = if (enabled) {
                "🚁 Pecahan 3 Aktif: Formasi Aman 4 Tikar Terbang menjaga privasi kru!"
            } else {
                "🚁 Pecahan 3 Nonaktif: Mode formasi standar."
            }
        }
    }

    fun setDronePrivacyExcludeCloud(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setDronePrivacyExcludeCloud(enabled)
            _actionBanner.value = if (enabled) {
                "☁️ Pecahan 4 Aktif: Chat Drone Tikar dipisah dari backup The Cloud!"
            } else {
                "☁️ Pecahan 4 Nonaktif: Chat Drone Tikar ikut masuk backup The Cloud."
            }
        }
    }

    fun wipeAllDronePrivacyTraces() {
        viewModelScope.launch {
            _incognitoDroneMessages.value = emptyList()
            prefsRepo.clearLocalDroneChats()
            if (signedInUid != null && cloudRepo != null) {
                cloudRepo.clearDroneChats(signedInUid)
            }
            _actionBanner.value = "🧹 Semua jejak obrolan Drone Tikar sudah dihapus aman! 🛡️✨"
        }
    }

    fun setSleepNight20Enabled(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setSleepNight20Enabled(enabled)
            _actionBanner.value = if (enabled) {
                "🌙 Batas Waktu Tidur jam 20.00 Malam AKTIF! Selamat beristirahat tepat waktu!"
            } else {
                "🌙 Batas Waktu Tidur jam 20.00 Malam dimatikan."
            }
        }
    }

    fun setSleepNoon12Enabled(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setSleepNoon12Enabled(enabled)
            _actionBanner.value = if (enabled) {
                "☀️ Batas Waktu Tidur jam 12.00 Siang AKTIF! Waktunya bobo siang nanti!"
            } else {
                "☀️ Batas Waktu Tidur jam 12.00 Siang dimatikan."
            }
        }
    }

    fun selectScreenViewLimit(option: ScreenViewLimitOption) {
        viewModelScope.launch {
            prefsRepo.setScreenViewLimit(option)
            _actionBanner.value = if (option == ScreenViewLimitOption.TANPA_WAKTU) {
                "♾️ Batas Lihat diubah ke Tanpa Waktu!"
            } else {
                "${option.badgeEmoji} Batas Lihat dipasang: ${option.label}. Hitung mundur dimulai!"
            }
        }
    }

    fun restartScreenViewLimitTimer() {
        viewModelScope.launch {
            val opt = uiState.value.sleepAndLimitSettings.viewLimitOption
            if (opt != ScreenViewLimitOption.TANPA_WAKTU) {
                prefsRepo.restartScreenViewLimitTimer()
                _actionBanner.value = "🔄 Timer Batas Lihat (${opt.label}) dimulai ulang!"
            }
        }
    }

    fun openSleepScreenPreview() {
        _showSleepPreview.value = true
    }

    fun dismissSleepOverlay(reason: SleepTriggerReason, switchToUnlimited: Boolean = false) {
        viewModelScope.launch {
            when (reason) {
                SleepTriggerReason.MANUAL_PREVIEW -> {
                    _showSleepPreview.value = false
                }
                SleepTriggerReason.VIEW_LIMIT_EXPIRED -> {
                    if (switchToUnlimited) {
                        prefsRepo.setScreenViewLimit(ScreenViewLimitOption.TANPA_WAKTU)
                        _actionBanner.value = "♾️ Batas Lihat diubah ke Tanpa Waktu!"
                    } else {
                        prefsRepo.restartScreenViewLimitTimer()
                        val opt = uiState.value.sleepAndLimitSettings.viewLimitOption
                        _actionBanner.value = "🔄 Batas Lihat ${opt.label} dimulai ulang!"
                    }
                }
                SleepTriggerReason.NIGHT_20_00,
                SleepTriggerReason.NOON_12_00 -> {
                    prefsRepo.snoozeSleepReminder(System.currentTimeMillis() + 3_600_000L)
                    _actionBanner.value = "🌙 Pengingat tidur ditunda 1 jam. Jangan lupa istirahat ya!"
                }
            }
        }
    }

    suspend fun saveSongCoverFromGallery(uri: Uri): Result<String> {
        return prefsRepo.saveSongCoverFromUri(uri)
    }

    suspend fun saveSongCoverFromCamera(bitmap: Bitmap): Result<String> {
        return prefsRepo.saveSongCoverBitmap(bitmap)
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
    ): PreferencesRepository.CreateSongResult {
        val result = prefsRepo.createCustomSong(
            title = title,
            coverPath = coverPath,
            durationLabel = durationLabel,
            durationSeconds = durationSeconds,
            language = language,
            category = category,
            agency = agency,
            company = company,
            lyrics = lyrics,
            paymentTier = paymentTier
        )
        if (result is PreferencesRepository.CreateSongResult.Success) {
            val paidNote = if (result.song.paidAmount == 0L) "Gratis VIP 👑" else "Bayar Rp 900.000 🪙"
            _actionBanner.value = "🎵 Lagu \"${result.song.title}\" berhasil dibuat ($paidNote)! ✨"
        }
        return result
    }

    fun deleteCustomSong(songId: String) {
        viewModelScope.launch {
            prefsRepo.deleteCustomSong(songId)
            _actionBanner.value = "🗑️ Lagu kustom dihapus dari daftar musik."
        }
    }
}
