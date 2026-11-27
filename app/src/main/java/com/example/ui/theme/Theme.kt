package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.AppScreenTheme

val LocalAppScreenTheme = staticCompositionLocalOf { AppScreenTheme.FRUTIG_JUMINOCORE }

private val LightTerangColorScheme = lightColorScheme(
    primary = Color(0xFF0284C7),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE0F2FE),
    onPrimaryContainer = Color(0xFF0C4A6E),
    secondary = CloverGreen,
    onSecondary = Color.White,
    secondaryContainer = CloverSoft,
    onSecondaryContainer = CloverDeep,
    tertiary = JuminoPink,
    onTertiary = Color.White,
    tertiaryContainer = JuminoPinkSoft,
    onTertiaryContainer = JuminoPinkDeep,
    background = Color(0xFFF8FAFC),
    onBackground = Color(0xFF0F172A),
    surface = Color.White,
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFF1F5F9),
    onSurfaceVariant = Color(0xFF475569),
    outline = Color(0xFFCBD5E1),
    error = Color(0xFFDC2626),
    onError = Color.White
)

private val FrutigJuminocoreColorScheme = lightColorScheme(
    primary = JuminoPink,
    onPrimary = Color.White,
    primaryContainer = JuminoPinkSoft,
    onPrimaryContainer = JuminoPinkDeep,
    secondary = CloverGreen,
    onSecondary = Color.White,
    secondaryContainer = CloverSoft,
    onSecondaryContainer = CloverDeep,
    tertiary = AeroBlue,
    onTertiary = Color.White,
    tertiaryContainer = AeroAqua,
    onTertiaryContainer = AeroDeep,
    background = BackgroundLight,
    onBackground = TextDarkInk,
    surface = SurfaceGlassLight,
    onSurface = TextDarkInk,
    surfaceVariant = AeroAqua,
    onSurfaceVariant = TextMutedInk,
    outline = OutlineAero,
    error = Color(0xFFDC2626),
    onError = Color.White
)

private val DarkColorScheme = darkColorScheme(
    primary = JuminoPinkBright,
    onPrimary = Color(0xFF3E001E),
    primaryContainer = JuminoPinkDeep,
    onPrimaryContainer = JuminoPinkSoft,
    secondary = CloverMint,
    onSecondary = Color(0xFF003824),
    secondaryContainer = CloverDeep,
    onSecondaryContainer = CloverSoft,
    tertiary = AeroSky,
    onTertiary = Color(0xFF00324D),
    tertiaryContainer = AeroDeep,
    onTertiaryContainer = AeroAqua,
    background = BackgroundDark,
    onBackground = Color(0xFFEAF7FF),
    surface = SurfaceDarkCard,
    onSurface = Color(0xFFEAF7FF),
    surfaceVariant = Color(0xFF1E3448),
    onSurfaceVariant = Color(0xFFB6D7EB),
    outline = Color(0xFF38BDF8),
    error = Color(0xFFFCA5A5),
    onError = Color(0xFF450A0A)
)

val AeroShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(34.dp)
)

@Composable
fun KetuaShakillaTheme(
    screenTheme: AppScreenTheme = AppScreenTheme.FRUTIG_JUMINOCORE,
    content: @Composable () -> Unit
) {
    val colorScheme = when (screenTheme) {
        AppScreenTheme.TERANG -> LightTerangColorScheme
        AppScreenTheme.GELAP -> DarkColorScheme
        AppScreenTheme.FRUTIG_JUMINOCORE,
        AppScreenTheme.WALLPAPER_25_SURAT -> FrutigJuminocoreColorScheme
    }

    CompositionLocalProvider(LocalAppScreenTheme provides screenTheme) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AeroShapes,
            content = content
        )
    }
}
