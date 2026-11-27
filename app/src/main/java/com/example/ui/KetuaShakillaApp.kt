package com.example.ui

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SmartToy
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.R
import com.example.data.AppLanguage
import com.example.data.AppScreenTheme
import com.example.data.CloudSyncRepository
import com.example.data.DroneTikarAiService
import com.example.data.LocalAppStrings
import com.example.data.PreferencesRepository
import com.example.data.ProfileAvatarPreset
import com.example.data.ScreenViewLimitOption
import com.example.data.SleepTriggerReason
import com.example.data.applySystemAppLocale
import com.example.data.evaluateSleepTrigger
import com.example.data.layoutDirectionFor
import com.example.data.resetSystemAppLocale
import com.example.data.stringsFor
import com.example.firebase.authStateFlow
import com.example.firebase.onAppleSignInClicked
import com.example.firebase.onGoogleSignInClicked
import com.example.firebase.sendFirebaseEmailLoginLink
import com.example.firebase.signOutUser
import com.example.notifications.ShakillaNotificationHelper
import com.example.ui.components.CustomEmailLoginDialog
import com.example.ui.components.JuminocoreAeroBackdrop
import com.example.ui.components.LoginProviderKind
import com.example.ui.components.ProfileAvatarDialog
import com.example.ui.components.SelamatTidurOverlay
import com.example.ui.screens.BiodataScreen
import com.example.ui.screens.DroneChatScreen
import com.example.ui.screens.GamesScreen
import com.example.ui.screens.IntroScreen
import com.example.ui.screens.MusikScreen
import com.example.ui.screens.SetelanScreen
import com.example.ui.screens.TemanScreen
import com.example.ui.screens.TokoScreen
import com.example.ui.theme.KetuaShakillaTheme
import com.example.widget.ShakillaRichWidgetStore
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Calendar

private data class NavDestination(
    val tab: AppTab,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val navDestinations = listOf(
    NavDestination(AppTab.BIODATA, "Biodata", Icons.Filled.Badge, Icons.Outlined.Badge, "nav_biodata"),
    NavDestination(AppTab.TEMAN, "Teman", Icons.Filled.Group, Icons.Outlined.Group, "nav_teman"),
    NavDestination(AppTab.GAMES, "Games", Icons.Filled.SportsEsports, Icons.Outlined.SportsEsports, "nav_games"),
    NavDestination(AppTab.TOKO, "Toko", Icons.Filled.Storefront, Icons.Outlined.Storefront, "nav_toko"),
    NavDestination(AppTab.MUSIK, "Musik", Icons.Filled.MusicNote, Icons.Outlined.MusicNote, "nav_musik"),
    NavDestination(AppTab.DRONE_CHAT, "Drone", Icons.Filled.SmartToy, Icons.Outlined.SmartToy, "nav_drone_chat"),
    NavDestination(AppTab.SETELAN, "Setelan", Icons.Filled.Settings, Icons.Outlined.Settings, "nav_setelan")
)

@Composable
fun KetuaShakillaApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val auth = remember { Firebase.auth }
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
    val prefsRepo = remember(context) { PreferencesRepository(context.applicationContext) }
    val localTheme by prefsRepo.screenTheme.collectAsStateWithLifecycle(
        initialValue = AppScreenTheme.FRUTIG_JUMINOCORE
    )
    val localLanguage by prefsRepo.appLanguage.collectAsStateWithLifecycle(
        initialValue = AppLanguage.INDO_ASLI
    )
    val savedCustomEmailPair by prefsRepo.customEmailProfile.collectAsStateWithLifecycle(
        initialValue = "" to ""
    )
    val localAvatarPair by prefsRepo.profileAvatarState.collectAsStateWithLifecycle(
        initialValue = ProfileAvatarPreset.DEFAULT_KETUA.name to 0L
    )
    var customAvatarBitmap by remember { mutableStateOf<ImageBitmap?>(null) }
    var showProfileAvatarDialog by remember { mutableStateOf(false) }

    LaunchedEffect(localAvatarPair.second) {
        customAvatarBitmap = prefsRepo.loadCustomProfileBitmap()?.asImageBitmap()
    }

    var showIntro by rememberSaveable { mutableStateOf(true) }
    var isSigningIn by remember { mutableStateOf(false) }
    var activeAuthProvider by remember { mutableStateOf<LoginProviderKind?>(null) }
    var introAuthMessage by remember { mutableStateOf<String?>(null) }
    var introAuthIsError by remember { mutableStateOf(false) }
    var showCustomEmailDialog by remember { mutableStateOf(false) }
    var isSendingEmailLink by remember { mutableStateOf(false) }
    var emailDialogFeedback by remember { mutableStateOf<String?>(null) }
    var emailDialogIsError by remember { mutableStateOf(false) }
    var shellBannerCallback by remember { mutableStateOf<((String) -> Unit)?>(null) }

    val user = currentUser
    val sessionKey = user?.uid ?: "guest_local"

    val triggerGoogleSignIn: () -> Unit = {
        if (!isSigningIn) {
            isSigningIn = true
            activeAuthProvider = LoginProviderKind.GOOGLE
            introAuthMessage = null
            introAuthIsError = false
            onGoogleSignInClicked(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = {
                    isSigningIn = false
                    activeAuthProvider = null
                    introAuthMessage = null
                    introAuthIsError = false
                    showIntro = false
                    shellBannerCallback?.invoke("Berhasil masuk dengan Google! ☁️👑")
                },
                onAuthError = { msg ->
                    isSigningIn = false
                    activeAuthProvider = null
                    if (showIntro) {
                        introAuthMessage = msg
                        introAuthIsError = true
                    } else {
                        shellBannerCallback?.invoke(msg)
                    }
                },
                onAuthCancelled = {
                    isSigningIn = false
                    activeAuthProvider = null
                },
                scope = scope
            )
        }
    }

    val triggerAppleSignIn: () -> Unit = {
        if (!isSigningIn) {
            isSigningIn = true
            activeAuthProvider = LoginProviderKind.APPLE
            introAuthMessage = null
            introAuthIsError = false
            onAppleSignInClicked(
                context = context,
                onAuthSuccess = {
                    isSigningIn = false
                    activeAuthProvider = null
                    introAuthMessage = null
                    introAuthIsError = false
                    showIntro = false
                    shellBannerCallback?.invoke("Berhasil masuk dengan Apple! 🍎☁️")
                },
                onAuthError = { msg ->
                    isSigningIn = false
                    activeAuthProvider = null
                    if (showIntro) {
                        introAuthMessage = msg
                        introAuthIsError = true
                    } else {
                        shellBannerCallback?.invoke(msg)
                    }
                },
                onAuthCancelled = {
                    isSigningIn = false
                    activeAuthProvider = null
                },
                scope = scope
            )
        }
    }

    val openCustomEmailDialog: () -> Unit = {
        emailDialogFeedback = null
        emailDialogIsError = false
        showCustomEmailDialog = true
    }

    Crossfade(
        targetState = showIntro,
        animationSpec = tween(durationMillis = 360),
        label = "app_intro_transition"
    ) { isIntroVisible ->
        if (isIntroVisible) {
            val introStrings = remember(localLanguage) { stringsFor(localLanguage) }
            val introDirection = remember(localLanguage) { layoutDirectionFor(localLanguage) }
            CompositionLocalProvider(
                LocalAppStrings provides introStrings,
                LocalLayoutDirection provides introDirection
            ) {
                KetuaShakillaTheme(screenTheme = localTheme) {
                    IntroScreen(
                        isSigningIn = isSigningIn,
                        activeProvider = activeAuthProvider,
                        signedInUserName = user?.displayName,
                        savedCustomEmail = savedCustomEmailPair.first,
                        authStatusMessage = introAuthMessage,
                        authIsError = introAuthIsError,
                        avatarPreset = ProfileAvatarPreset.fromNameOrDefault(localAvatarPair.first),
                        customPhotoBitmap = customAvatarBitmap,
                        onAvatarClick = { showProfileAvatarDialog = true },
                        onContinueSignedInClick = {
                            introAuthMessage = null
                            showIntro = false
                        },
                        onContinueCustomEmailClick = {
                            introAuthMessage = null
                            showIntro = false
                        },
                        onGoogleLoginClick = triggerGoogleSignIn,
                        onAppleLoginClick = triggerAppleSignIn,
                        onEmailLoginClick = openCustomEmailDialog,
                        onGuestModeClick = {
                            introAuthMessage = null
                            introAuthIsError = false
                            if (user != null) {
                                signOutUser(credentialManager = credentialManager, scope = scope)
                            }
                            showIntro = false
                        }
                    )
                }
            }
        } else {
            key(sessionKey) {
                val viewModel: ShakillaViewModel = viewModel(
                    key = sessionKey,
                    factory = viewModelFactory {
                        initializer {
                            val app = checkNotNull(this[APPLICATION_KEY])
                            val cloudRepo = if (user != null) {
                                val databaseId = app.getString(R.string.firestore_database_id)
                                val db = FirebaseFirestore.getInstance(databaseId)
                                CloudSyncRepository(db, auth)
                            } else {
                                null
                            }
                            ShakillaViewModel(
                                cloudRepo = cloudRepo,
                                aiService = DroneTikarAiService(),
                                prefsRepo = PreferencesRepository(app),
                                currentUserId = user?.uid,
                                currentUserDisplayName = user?.displayName ?: "Ketua Shakilla",
                                currentUserEmail = user?.email ?: ""
                            )
                        }
                    }
                )

                LaunchedEffect(viewModel) {
                    shellBannerCallback = { msg -> viewModel.showBanner(msg) }
                }

                KetuaShakillaShell(
                    viewModel = viewModel,
                    isSigningIn = isSigningIn,
                    activeAuthProvider = activeAuthProvider,
                    customPhotoBitmap = customAvatarBitmap,
                    onAvatarClick = { showProfileAvatarDialog = true },
                    onSignInWithGoogle = triggerGoogleSignIn,
                    onSignInWithApple = triggerAppleSignIn,
                    onSignInWithEmail = openCustomEmailDialog,
                    onSignOut = {
                        signOutUser(credentialManager = credentialManager, scope = scope)
                    },
                    onResetApp = {
                        scope.launch {
                            viewModel.resetAppToInitialState()
                            resetSystemAppLocale(context)
                            if (user != null) {
                                signOutUser(credentialManager = credentialManager, scope = scope)
                            }
                            customAvatarBitmap = null
                            introAuthMessage = null
                            introAuthIsError = false
                            activeAuthProvider = null
                            showIntro = true
                        }
                    }
                )
            }
        }
    }

    if (showCustomEmailDialog) {
        val dialogStrings = remember(localLanguage) { stringsFor(localLanguage) }
        CompositionLocalProvider(LocalAppStrings provides dialogStrings) {
            KetuaShakillaTheme(screenTheme = localTheme) {
                CustomEmailLoginDialog(
                    initialEmail = savedCustomEmailPair.first,
                    isSendingLink = isSendingEmailLink,
                    feedbackMessage = emailDialogFeedback,
                    feedbackIsError = emailDialogIsError,
                    onContinueLocalEmail = { enteredEmail, enteredName ->
                        scope.launch {
                            prefsRepo.setCustomEmailProfile(enteredEmail, enteredName)
                            showCustomEmailDialog = false
                            introAuthMessage = null
                            introAuthIsError = false
                            if (showIntro) {
                                showIntro = false
                            } else {
                                shellBannerCallback?.invoke("Masuk dengan email $enteredEmail! ✉️👑")
                            }
                        }
                    },
                    onSendFirebaseEmailLink = { enteredEmail ->
                        if (!isSendingEmailLink) {
                            isSendingEmailLink = true
                            emailDialogFeedback = null
                            emailDialogIsError = false
                            sendFirebaseEmailLoginLink(
                                context = context,
                                rawEmail = enteredEmail,
                                prefsRepo = prefsRepo,
                                onLinkSent = { successMsg ->
                                    isSendingEmailLink = false
                                    emailDialogFeedback = successMsg
                                    emailDialogIsError = false
                                },
                                onError = { errMsg, _ ->
                                    isSendingEmailLink = false
                                    emailDialogFeedback = errMsg
                                    emailDialogIsError = true
                                },
                                scope = scope
                            )
                        }
                    },
                    onDismiss = {
                        if (!isSendingEmailLink) {
                            showCustomEmailDialog = false
                        }
                    }
                )
            }
        }
    }

    if (showProfileAvatarDialog) {
        val dialogStrings = remember(localLanguage) { stringsFor(localLanguage) }
        val activePreset = ProfileAvatarPreset.fromNameOrDefault(localAvatarPair.first)
        CompositionLocalProvider(LocalAppStrings provides dialogStrings) {
            KetuaShakillaTheme(screenTheme = localTheme) {
                ProfileAvatarDialog(
                    selectedPreset = activePreset,
                    customPhotoBitmap = customAvatarBitmap,
                    onSelectPreset = { preset ->
                        scope.launch {
                            prefsRepo.setProfileAvatarPreset(preset.name)
                            shellBannerCallback?.invoke("Foto profil diubah ke ${preset.emoji} ${preset.title}!")
                        }
                    },
                    onPickGalleryUri = { uri ->
                        scope.launch {
                            prefsRepo.saveCustomProfilePhotoFromUri(uri)
                                .onSuccess {
                                    customAvatarBitmap = prefsRepo.loadCustomProfileBitmap()?.asImageBitmap()
                                    shellBannerCallback?.invoke("Foto profil dari Di Galeri berhasil dipasang! 🖼️✨")
                                }
                                .onFailure { err ->
                                    shellBannerCallback?.invoke(err.localizedMessage ?: "Gagal memuat foto dari Galeri.")
                                }
                        }
                    },
                    onCaptureCameraBitmap = { bmp ->
                        scope.launch {
                            prefsRepo.saveCustomProfilePhotoBitmap(bmp)
                                .onSuccess {
                                    customAvatarBitmap = prefsRepo.loadCustomProfileBitmap()?.asImageBitmap()
                                    shellBannerCallback?.invoke("Foto profil dari Kamera berhasil dipasang! 📷✨")
                                }
                                .onFailure { err ->
                                    shellBannerCallback?.invoke(err.localizedMessage ?: "Gagal menyimpan foto dari Kamera.")
                                }
                        }
                    },
                    onDismiss = { showProfileAvatarDialog = false }
                )
            }
        }
    }
}

@Composable
private fun KetuaShakillaShell(
    viewModel: ShakillaViewModel,
    isSigningIn: Boolean,
    activeAuthProvider: LoginProviderKind?,
    customPhotoBitmap: ImageBitmap?,
    onAvatarClick: () -> Unit,
    onSignInWithGoogle: () -> Unit,
    onSignInWithApple: () -> Unit,
    onSignInWithEmail: () -> Unit,
    onSignOut: () -> Unit,
    onResetApp: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    var hasNotifPermission by remember {
        mutableStateOf(ShakillaNotificationHelper.hasNotificationPermission(context))
    }
    var didFireLaunchNotifications by rememberSaveable { mutableStateOf(false) }
    var currentEpochMs by remember { mutableStateOf(System.currentTimeMillis()) }

    LaunchedEffect(Unit) {
        while (true) {
            currentEpochMs = System.currentTimeMillis()
            delay(1_000L)
        }
    }

    val currentHour24 = remember(currentEpochMs) {
        Calendar.getInstance().apply { timeInMillis = currentEpochMs }.get(Calendar.HOUR_OF_DAY)
    }
    val activeSleepTrigger = if (uiState.showSleepPreview) {
        SleepTriggerReason.MANUAL_PREVIEW
    } else {
        evaluateSleepTrigger(
            settings = uiState.sleepAndLimitSettings,
            nowMs = currentEpochMs,
            hour24 = currentHour24
        )
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotifPermission = granted
        if (granted) {
            ShakillaNotificationHelper.showAllKetuaNotifications(context)
            didFireLaunchNotifications = true
        }
    }

    LaunchedEffect(uiState.autoFriendNotificationsEnabled) {
        if (!didFireLaunchNotifications && uiState.autoFriendNotificationsEnabled) {
            if (ShakillaNotificationHelper.hasNotificationPermission(context)) {
                didFireLaunchNotifications = true
                ShakillaNotificationHelper.showAllKetuaNotifications(context)
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                didFireLaunchNotifications = true
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    LaunchedEffect(uiState.actionBannerMessage) {
        val msg = uiState.actionBannerMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearBanner()
        }
    }

    LaunchedEffect(uiState.selectedDroneModeIndex) {
        ShakillaRichWidgetStore.syncDroneMode(context, uiState.selectedDroneModeIndex)
    }

    LaunchedEffect(uiState.masteredSurahs.size) {
        ShakillaRichWidgetStore.syncMasteredSurahs(context, uiState.masteredSurahs.size)
    }

    if (uiState.activeTab != AppTab.BIODATA) {
        BackHandler {
            viewModel.selectTab(AppTab.BIODATA)
        }
    }

    val appStrings = remember(uiState.appLanguage) { stringsFor(uiState.appLanguage) }
    val layoutDirection = remember(uiState.appLanguage) { layoutDirectionFor(uiState.appLanguage) }

    CompositionLocalProvider(
        LocalAppStrings provides appStrings,
        LocalLayoutDirection provides layoutDirection
    ) {
        KetuaShakillaTheme(screenTheme = uiState.screenTheme) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useRail = maxWidth >= 600.dp

                JuminocoreAeroBackdrop {
                    Scaffold(
                        containerColor = Color.Transparent,
                        contentWindowInsets = WindowInsets.safeDrawing,
                        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                        bottomBar = {
                            if (!useRail) {
                                NavigationBar(
                                    containerColor = MaterialTheme.colorScheme.surface.copy(
                                        alpha = if (uiState.screenTheme == AppScreenTheme.WALLPAPER_25_SURAT) 0.84f else 0.94f
                                    ),
                                    windowInsets = WindowInsets.navigationBars
                                ) {
                                    navDestinations.forEach { dest ->
                                        val selected = uiState.activeTab == dest.tab
                                        val tabLabel = when (dest.tab) {
                                            AppTab.BIODATA -> appStrings.tabBiodata
                                            AppTab.TEMAN -> appStrings.tabTeman
                                            AppTab.GAMES -> appStrings.tabGames
                                            AppTab.TOKO -> appStrings.tabToko
                                            AppTab.MUSIK -> appStrings.tabMusik
                                            AppTab.DRONE_CHAT -> appStrings.tabDrone
                                            AppTab.SETELAN -> appStrings.tabSetelan
                                        }
                                        NavigationBarItem(
                                            selected = selected,
                                            onClick = { viewModel.selectTab(dest.tab) },
                                            icon = {
                                                Icon(
                                                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                    contentDescription = tabLabel
                                                )
                                            },
                                            label = {
                                                Text(
                                                    text = tabLabel,
                                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                                    maxLines = 1,
                                                    softWrap = false,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            },
                                            colors = NavigationBarItemDefaults.colors(
                                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                            ),
                                            modifier = Modifier.testTag(dest.testTag)
                                        )
                                    }
                                }
                            }
                        }
                    ) { innerPadding ->
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            if (useRail) {
                                NavigationRail(
                                    containerColor = MaterialTheme.colorScheme.surface.copy(
                                        alpha = if (uiState.screenTheme == AppScreenTheme.WALLPAPER_25_SURAT) 0.84f else 0.92f
                                    ),
                                    modifier = Modifier.fillMaxHeight()
                                ) {
                                    navDestinations.forEach { dest ->
                                        val selected = uiState.activeTab == dest.tab
                                        val tabLabel = when (dest.tab) {
                                            AppTab.BIODATA -> appStrings.tabBiodata
                                            AppTab.TEMAN -> appStrings.tabTeman
                                            AppTab.GAMES -> appStrings.tabGames
                                            AppTab.TOKO -> appStrings.tabToko
                                            AppTab.MUSIK -> appStrings.tabMusik
                                            AppTab.DRONE_CHAT -> appStrings.tabDrone
                                            AppTab.SETELAN -> appStrings.tabSetelan
                                        }
                                        NavigationRailItem(
                                            selected = selected,
                                            onClick = { viewModel.selectTab(dest.tab) },
                                            icon = {
                                                Icon(
                                                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                    contentDescription = tabLabel
                                                )
                                            },
                                            label = { Text(text = tabLabel) },
                                            colors = NavigationRailItemDefaults.colors(
                                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                                indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                            ),
                                            modifier = Modifier.testTag(dest.testTag)
                                        )
                                    }
                                }
                            }

                        Box(modifier = Modifier.weight(1f)) {
                            Crossfade(targetState = uiState.activeTab, label = "tab_switch") { tab ->
                                when (tab) {
                                    AppTab.BIODATA -> BiodataScreen(
                                        uiState = uiState,
                                        onSelectSubTab = viewModel::selectBiodataSubTab,
                                        onCategorySelected = viewModel::selectBiodataCategory,
                                        onSearchChanged = viewModel::onBiodataSearchChanged,
                                        onLoveClick = viewModel::sendLoveReaction,
                                        onUpdateBiodata = viewModel::updateBiodata,
                                        onSelectBrioRgb = viewModel::selectBrioRgb,
                                        onToggleSurah = viewModel::toggleSurahMastered,
                                        onOpenSettings = { viewModel.selectTab(AppTab.SETELAN) },
                                        onFeedShakilla = { food ->
                                            viewModel.feedShakilla(food)
                                            ShakillaNotificationHelper.showFeedShakillaNotification(context)
                                        },
                                        onVipFastLevelUp = viewModel::boostVipLevelFast,
                                        customPhotoBitmap = customPhotoBitmap,
                                        onAvatarClick = onAvatarClick,
                                        onShowBanner = viewModel::showBanner
                                    )
                                    AppTab.TEMAN -> TemanScreen(
                                        uiState = uiState,
                                        onAddFriend = viewModel::addFriend,
                                        onUpdateFriend = viewModel::updateFriend,
                                        onDeleteFriend = viewModel::deleteFriend,
                                        onRespondAniRequest = viewModel::respondToAniFriendRequest,
                                        onClassmateSearchChanged = viewModel::onClassmateSearchChanged,
                                        onClassmateFilterSelected = viewModel::selectClassmateFilter,
                                        onHatchZhouEgg = {
                                            viewModel.hatchZhouEgg()
                                            ShakillaNotificationHelper.showZhouEggNotification(context)
                                        },
                                        onFeedNadhira = {
                                            viewModel.feedNadhira()
                                            ShakillaNotificationHelper.showFeedNadhiraNotification(context)
                                        }
                                    )
                                    AppTab.GAMES -> GamesScreen(
                                        uiState = uiState,
                                        onRecordGameScore = viewModel::recordGameScore
                                    )
                                    AppTab.TOKO -> TokoScreen(
                                        uiState = uiState,
                                        onBuyItem = viewModel::buyTokoItem,
                                        onAddToCart = viewModel::addToTokoCart,
                                        onUpdateCartQuantity = viewModel::updateTokoCartQuantity,
                                        onRemoveFromCart = viewModel::removeFromTokoCart,
                                        onClearCart = viewModel::clearTokoCart,
                                        onCheckoutCart = viewModel::checkoutTokoCart,
                                        onSelectSmartWatchStrap = viewModel::selectSmartWatchStrap,
                                        onClaimSultanBonus = viewModel::claimSultanBonus,
                                        onOpenSettings = { viewModel.selectTab(AppTab.SETELAN) },
                                        onOpenOrderMap = viewModel::openTokoOrderMap,
                                        onDismissOrderMap = viewModel::dismissTokoOrderMap,
                                        onAdvanceOrderStep = viewModel::advanceTokoOrderStep,
                                        onSelectOrderStep = viewModel::selectTokoOrderStep,
                                        customPhotoBitmap = customPhotoBitmap,
                                        onSaveProfilePhotoFromGallery = viewModel::setProfilePhotoFromGallery,
                                        onSaveProfilePhotoFromCamera = viewModel::setProfilePhotoFromCamera,
                                        onNavigateToTab = viewModel::selectTab,
                                        onShowBanner = viewModel::showBanner
                                    )
                                    AppTab.MUSIK -> MusikScreen(
                                        uiState = uiState,
                                        onSaveCoverFromGallery = viewModel::saveSongCoverFromGallery,
                                        onSaveCoverFromCamera = viewModel::saveSongCoverFromCamera,
                                        onCreateSong = viewModel::createCustomSong,
                                        onDeleteCustomSong = viewModel::deleteCustomSong,
                                        onOpenSettingsForVip = { viewModel.selectTab(AppTab.SETELAN) },
                                        onShowBanner = viewModel::showBanner
                                    )
                                    AppTab.DRONE_CHAT -> DroneChatScreen(
                                        uiState = uiState,
                                        onSelectDroneMode = viewModel::selectDroneMode,
                                        onSendMessage = viewModel::sendDroneMessage,
                                        onClearChat = viewModel::clearDroneChatHistory,
                                        onDismissError = viewModel::dismissDroneError
                                    )
                                    AppTab.SETELAN -> SetelanScreen(
                                        uiState = uiState,
                                        isSigningIn = isSigningIn,
                                        activeAuthProvider = activeAuthProvider,
                                        hasNotificationPermission = hasNotifPermission,
                                        onRequestNotificationPermission = {
                                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                            }
                                        },
                                        onToggleAutoNotifications = viewModel::setAutoFriendNotifications,
                                        onSendZhouNotification = {
                                            if (ShakillaNotificationHelper.showZhouEggNotification(context)) {
                                                viewModel.showBanner("Notif Telur Zhou terkirim ke HP! 🥚🔔")
                                            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                            }
                                        },
                                        onSendFeedNadhiraNotification = {
                                            if (ShakillaNotificationHelper.showFeedNadhiraNotification(context)) {
                                                viewModel.showBanner("Notif Kasih Makan Nadhira terkirim ke HP! 🍣🔔")
                                            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                            }
                                        },
                                        onSendAlBaladNotification = {
                                            if (ShakillaNotificationHelper.showAlBaladNotification(context)) {
                                                viewModel.showBanner("Notif Al Balad 25 Surat Fix terkirim ke HP! ⛰️🔔")
                                            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                            }
                                        },
                                        onSendFeedShakillaNotification = {
                                            if (ShakillaNotificationHelper.showFeedShakillaNotification(context)) {
                                                viewModel.showBanner("Notif Ketua Shakilla Lapar terkirim ke HP! 🍣🍎🔔")
                                            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                            }
                                        },
                                        onSelectTheme = viewModel::setScreenTheme,
                                        onSelectLanguage = { lang ->
                                            viewModel.setAppLanguage(lang)
                                            applySystemAppLocale(context, lang)
                                        },
                                        onTopUpKetuapoins = viewModel::topUpKetuapoins,
                                        onActivateInfinityKetuapoins = viewModel::activateInfinityKetuapoins,
                                        onActivateVip = viewModel::activateKetuaShakillaVip,
                                        onDeactivateVip = viewModel::deactivateKetuaShakillaVip,
                                        onShowBanner = viewModel::showBanner,
                                        onSignInWithGoogleClick = onSignInWithGoogle,
                                        onSignInWithAppleClick = onSignInWithApple,
                                        onSignInWithEmailClick = onSignInWithEmail,
                                        onClearCustomEmailClick = viewModel::clearCustomEmailLogin,
                                        onLogoutClick = onSignOut,
                                        onResetAppClick = onResetApp,
                                        onSaveToCloud = viewModel::saveDataToTheCloud,
                                        onRestoreFromCloud = viewModel::restoreDataFromTheCloud,
                                        onExportTransferCode = viewModel::exportTheCloudTransferCode,
                                        onImportTransferCode = viewModel::importTheCloudTransferCode,
                                        onUnlockJuminocoreTricks = viewModel::unlockJuminocoreVipTricks,
                                        onActivateVipAndUnlockTricks = viewModel::activateVipAndUnlockJuminocoreTricks,
                                        onLockJuminocoreTricks = viewModel::lockJuminocoreVipTricks,
                                        onBoostVipLevelNow = { viewModel.boostVipLevelFast(1) },
                                        onClaimVipTrickBonus = viewModel::claimJuminocoreVipTrickBonus,
                                        onOpenSurahTabFromTrick = {
                                            viewModel.selectTab(AppTab.BIODATA)
                                            viewModel.selectBiodataSubTab(BiodataSubTab.HAFALAN)
                                        },
                                        onOpenDroneTabFromTrick = {
                                            viewModel.selectTab(AppTab.DRONE_CHAT)
                                        },
                                        onToggleDroneMaskIdentity = viewModel::setDronePrivacyMaskIdentity,
                                        onToggleDroneIncognitoChat = viewModel::setDronePrivacyIncognitoChat,
                                        onToggleDroneSafeFormation = viewModel::setDronePrivacySafeFormation,
                                        onToggleDroneExcludeCloud = viewModel::setDronePrivacyExcludeCloud,
                                        onWipeAllDroneTraces = viewModel::wipeAllDronePrivacyTraces,
                                        sleepLimitNowMs = currentEpochMs,
                                        onToggleSleepNight20 = viewModel::setSleepNight20Enabled,
                                        onToggleSleepNoon12 = viewModel::setSleepNoon12Enabled,
                                        onSelectScreenViewLimit = viewModel::selectScreenViewLimit,
                                        onRestartViewLimitTimer = viewModel::restartScreenViewLimitTimer,
                                        onPreviewSleepScreen = viewModel::openSleepScreenPreview,
                                        customPhotoBitmap = customPhotoBitmap,
                                        onAvatarClick = onAvatarClick
                                    )
                                }
                            }
                        }
                    }
                }
            }
                if (activeSleepTrigger != null) {
                    SelamatTidurOverlay(
                        reason = activeSleepTrigger,
                        viewLimitLabel = uiState.sleepAndLimitSettings.viewLimitOption.label,
                        onDismiss = { switchToUnlimited ->
                            viewModel.dismissSleepOverlay(
                                reason = activeSleepTrigger,
                                switchToUnlimited = switchToUnlimited
                            )
                        }
                    )
                }
            }
        }
    }
}
