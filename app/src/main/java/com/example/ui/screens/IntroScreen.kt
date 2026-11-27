package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.LocalAppStrings
import com.example.data.ProfileAvatarPreset
import com.example.data.ShakillaData
import com.example.ui.components.GlossyAeroCard
import com.example.ui.components.JuminocoreAeroBackdrop
import com.example.ui.components.KetuaCrownAvatar
import com.example.ui.components.LoginProviderKind
import com.example.ui.components.LoginProvidersSection
import com.example.ui.theme.AeroBlue
import com.example.ui.theme.JuminoPink
import com.example.ui.theme.JuminoPinkBright
import kotlinx.coroutines.launch

@Composable
fun IntroScreen(
    isSigningIn: Boolean,
    activeProvider: LoginProviderKind?,
    signedInUserName: String?,
    savedCustomEmail: String,
    authStatusMessage: String?,
    authIsError: Boolean,
    avatarPreset: ProfileAvatarPreset,
    customPhotoBitmap: ImageBitmap?,
    onAvatarClick: () -> Unit,
    onContinueSignedInClick: () -> Unit,
    onContinueCustomEmailClick: () -> Unit,
    onGoogleLoginClick: () -> Unit,
    onAppleLoginClick: () -> Unit,
    onEmailLoginClick: () -> Unit,
    onGuestModeClick: () -> Unit
) {
    val strings = LocalAppStrings.current
    val avatarScale = remember { Animatable(0.55f) }
    val progressAnim = remember { Animatable(0f) }
    var isLoadingFinished by rememberSaveable { mutableStateOf(false) }

    val pulseTransition = rememberInfiniteTransition(label = "intro_pulse")
    val loadingAlpha by pulseTransition.animateFloat(
        initialValue = 0.55f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 650, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "loading_pulse"
    )

    LaunchedEffect(Unit) {
        launch {
            avatarScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
        }
        launch {
            if (isLoadingFinished) {
                progressAnim.snapTo(1f)
            } else {
                progressAnim.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 1900, easing = FastOutSlowInEasing)
                )
                isLoadingFinished = true
            }
        }
    }

    JuminocoreAeroBackdrop {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 20.dp, vertical = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(modifier = Modifier.scale(avatarScale.value)) {
                    KetuaCrownAvatar(
                        size = 96.dp,
                        preset = avatarPreset,
                        customPhotoBitmap = customPhotoBitmap,
                        onClick = onAvatarClick,
                        modifier = Modifier.testTag("intro_profile_avatar_button")
                    )
                }

                GlossyAeroCard(accentColor = JuminoPinkBright) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "👑 ${strings.appName}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.secondary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("intro_localized_app_name")
                        )

                        Text(
                            text = "KETUA SHAKILLA IN DA HOUSE! 👑🌸☘️🍎🍀❄️🥬🍣🍵",
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                lineHeight = 32.sp
                            ),
                            color = MaterialTheme.colorScheme.primary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("intro_headline_text")
                        )

                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.92f),
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = ShakillaData.MODE_TEXT,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = if (isLoadingFinished) {
                            "Loading selesai! Pilih Login atau Mode Tamu ✨"
                        } else {
                            strings.introLoading
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary.copy(
                            alpha = if (isLoadingFinished) 1f else loadingAlpha
                        ),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.testTag("intro_loading_text")
                    )

                    LinearProgressIndicator(
                        progress = { progressAnim.value },
                        color = JuminoPink,
                        trackColor = AeroBlue.copy(alpha = 0.22f),
                        modifier = Modifier
                            .fillMaxWidth(0.84f)
                            .height(8.dp)
                            .clip(RoundedCornerShape(50))
                    )

                    AnimatedVisibility(
                        visible = isLoadingFinished,
                        enter = fadeIn(tween(320)) + expandVertically(tween(320))
                    ) {
                        LoginProvidersSection(
                            isSigningIn = isSigningIn,
                            activeProvider = activeProvider,
                            signedInUserName = signedInUserName,
                            customEmail = savedCustomEmail,
                            statusMessage = authStatusMessage,
                            isStatusError = authIsError,
                            onContinueSignedInClick = onContinueSignedInClick,
                            onContinueCustomEmailClick = onContinueCustomEmailClick,
                            onGoogleClick = onGoogleLoginClick,
                            onAppleClick = onAppleLoginClick,
                            onEmailClick = onEmailLoginClick,
                            onGuestModeClick = onGuestModeClick,
                            modifier = Modifier
                                .fillMaxWidth(0.92f)
                                .padding(top = 6.dp)
                        )
                    }
                }
            }
        }
    }
}
