package com.smapp.brinme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.smapp.brinme.data.AppSettings
import com.smapp.brinme.data.Theme
import kotlinx.coroutines.flow.Flow

@Composable
fun HitchhikingTheme(
    settings: Flow<AppSettings>,
    content: @Composable () -> Unit,
) {
    val appSettings by settings.collectAsStateWithLifecycle(initialValue = AppSettings.Default)

    val isDarkTheme = when (appSettings.theme) {
        Theme.Light -> false
        Theme.Dark -> true
        Theme.Auto -> isSystemInDarkTheme()
    }

    MaterialTheme(
        colorScheme = if (isDarkTheme) DarkColorScheme else LightColorScheme,
        typography = HitchhikingTypography,
        content = content
    )
}

val LightColorScheme = lightColorScheme(
    primary = Color(0xFF2196F3),            // Blue for elements
    onPrimary = Color(0x303AAFFC),          // 30 percent blue
    primaryContainer = Color(0xFF2196F3),   // 100 percent blue for containers
    onPrimaryContainer = Color(0xFFF5F5F5), // White text color on container
    secondaryContainer = Color(0xFFDEDEDE), // Light gray for containers
    tertiaryContainer = Color(0xFFFFFFFF),  // White for containers

    background = Color(0xFFF5F5F5),         // Main background
    onBackground = Color(0xFF404040),       // Gray text color on background
    surface = Color(0xFFF5F5F5),            // Background for surface
    onSurface = Color(0xFF404040),          // Gray text color on surface
    onSurfaceVariant = Color(0xFF9E9E9E),   // Secondary text color on surface

    error = Color(0xFFB00020),              // Red for texts
    errorContainer = Color(0xFFC61636),     // Red for containers
)

val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF64B5F6),            // A lighter, less intense blue
    onPrimary = Color(0x3064B5F6),          // Dark blue
    primaryContainer = Color(0xFF003D82),   // A deep blue for containers
    onPrimaryContainer = Color(0xFFD2E4FF), // A very light blue for text
    secondaryContainer = Color(0xFF333333), // Dark gray for secondary containers
    tertiaryContainer = Color(0xFF333333),  // Translucent light blue

    background = Color(0xFF121212),         // Standard dark theme background
    onBackground = Color(0xFFE0E0E0),       // Light gray for text
    surface = Color(0xFF1E1E1E),            // A slightly lighter gray for surfaces
    onSurface = Color(0xFFE0E0E0),          // Light gray for text
    onSurfaceVariant = Color(0xFFBDBDBD),   // Medium gray for secondary text

    error = Color(0xFFCF6679),              // A lighter, less jarring red
    errorContainer = Color(0xFFB00020),     // The original, darker red for containers
)

val HitchhikingFont = FontFamily(
    Font(R.font.montserrat, FontWeight.W600)
)

val HitchhikingTypography = Typography(
    titleLarge = TextStyle(
        fontFamily = HitchhikingFont,
        fontSize = 30.sp,
    ),
    titleMedium = TextStyle(
        fontFamily = HitchhikingFont,
        fontSize = 16.sp,
    ),
    titleSmall = TextStyle(
        fontFamily = HitchhikingFont,
        fontSize = 14.sp,
    ),
    displaySmall = TextStyle(
        fontFamily = HitchhikingFont,
        fontSize = 12.sp,
    ),
    displayMedium = TextStyle(
        fontFamily = HitchhikingFont,
        fontSize = 20.sp,
    ),
)
