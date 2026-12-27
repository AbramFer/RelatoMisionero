package misionero.y.rumbo.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// Restrained daylight editorial palette — crisp neutral canvas + deep forest accent
val ForestAccent = Color(0xFF145C3E)
val ForestAccentLight = Color(0xFF4ADE80)
val ForestTint = Color(0xFFE9F3EE)
val ForestTintDark = Color(0xFF152A21)

val LightCanvas = Color(0xFFFFFFFF)
val LightSubtle = Color(0xFFF4F5F7)
val LightInk = Color(0xFF101214)
val LightInkMuted = Color(0xFF5A606A)
val LightDivider = Color(0xFFE6E8EC)

val DarkCanvas = Color(0xFF0F1113)
val DarkSubtle = Color(0xFF181B1F)
val DarkInk = Color(0xFFF2F4F7)
val DarkInkMuted = Color(0xFF9BA1AC)
val DarkDivider = Color(0xFF252930)

val SepiaCanvas = Color(0xFFF6F0E4)
val SepiaSubtle = Color(0xFFECE3D2)
val SepiaInk = Color(0xFF2E251B)
val SepiaInkMuted = Color(0xFF6A5B49)

private val LightColors = lightColorScheme(
    primary = ForestAccent,
    onPrimary = Color.White,
    primaryContainer = ForestTint,
    onPrimaryContainer = Color(0xFF0A3623),
    secondary = Color(0xFF334155),
    onSecondary = Color.White,
    secondaryContainer = LightSubtle,
    onSecondaryContainer = LightInk,
    background = LightCanvas,
    onBackground = LightInk,
    surface = LightCanvas,
    onSurface = LightInk,
    surfaceVariant = LightSubtle,
    onSurfaceVariant = LightInkMuted,
    outline = LightDivider,
    outlineVariant = LightDivider
)

private val DarkColors = darkColorScheme(
    primary = ForestAccentLight,
    onPrimary = Color(0xFF062616),
    primaryContainer = ForestTintDark,
    onPrimaryContainer = Color(0xFFB7F4CE),
    secondary = Color(0xFFCBD5E1),
    onSecondary = Color(0xFF0F172A),
    secondaryContainer = DarkSubtle,
    onSecondaryContainer = DarkInk,
    background = DarkCanvas,
    onBackground = DarkInk,
    surface = DarkCanvas,
    onSurface = DarkInk,
    surfaceVariant = DarkSubtle,
    onSurfaceVariant = DarkInkMuted,
    outline = DarkDivider,
    outlineVariant = DarkDivider
)

private val EditorialTypography = Typography(
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 25.sp,
        lineHeight = 31.sp,
        letterSpacing = (-0.4).sp
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 21.sp,
        lineHeight = 27.sp,
        letterSpacing = (-0.3).sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 19.sp,
        lineHeight = 24.sp,
        letterSpacing = (-0.2).sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        letterSpacing = (-0.1).sp
    ),
    titleSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 18.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontFeatureSettings = "tnum"
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        fontFeatureSettings = "tnum"
    )
)

@Composable
fun RelatoMisioneroTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = EditorialTypography,
        content = content
    )
}
