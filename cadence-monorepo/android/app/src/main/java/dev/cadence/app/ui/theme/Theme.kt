package dev.cadence.app.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val LightColors = lightColorScheme(
    primary = CadencePrimary,
    onPrimary = CadenceOnPrimary,
    primaryContainer = CadencePrimaryContainer,
    onPrimaryContainer = CadenceOnPrimaryContainer,
    secondary = CadenceSecondary,
    secondaryContainer = CadenceSecondaryContainer,
    tertiary = CadenceTertiary,
    tertiaryContainer = CadenceTertiaryContainer,
    surface = CadenceSurface,
    surfaceVariant = CadenceSurfaceVariant,
    onSurface = CadenceOnSurface,
    onSurfaceVariant = CadenceOnSurfaceVariant,
    outline = CadenceOutline
)

private val DarkColors = darkColorScheme(
    primary = CadenceDarkPrimary,
    primaryContainer = CadenceDarkPrimaryContainer,
    surface = CadenceDarkSurface,
    surfaceVariant = CadenceDarkSurfaceVariant,
    onSurface = CadenceDarkOnSurface
)

// Display typography uses a heavy, condensed system fallback to remain fully offline on Android.
private val CadenceTypography = Typography(
    displayLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Black, fontSize = 54.sp, lineHeight = 58.sp, letterSpacing = 0.5.sp),
    headlineLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.ExtraBold, fontSize = 32.sp, lineHeight = 36.sp, letterSpacing = 0.2.sp),
    headlineMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, fontSize = 26.sp, lineHeight = 32.sp),
    titleLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, fontSize = 20.sp, lineHeight = 26.sp),
    bodyLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontSize = 16.sp, lineHeight = 24.sp),
    bodyMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontSize = 14.sp, lineHeight = 20.sp),
    labelLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, fontSize = 14.sp, lineHeight = 20.sp)
)

@Composable
fun CadenceTheme(content: @Composable () -> Unit) {
    val context = LocalContext.current
    val dark = isSystemInDarkTheme()
    val colors = when {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && dark -> dynamicDarkColorScheme(context)
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> dynamicLightColorScheme(context)
        dark -> DarkColors
        else -> LightColors
    }
    MaterialTheme(colorScheme = colors, typography = CadenceTypography, content = content)
}
