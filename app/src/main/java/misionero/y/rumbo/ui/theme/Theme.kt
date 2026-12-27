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

val NavyPrimary = Color(0xFF163A5F)
val NavyLight = Color(0xFF285785)
val NavyDark = Color(0xFF0D253D)
val AmberAccent = Color(0xFFC87D2F)
val AmberSoft = Color(0xFFF6E7D4)
val WarmPaper = Color(0xFFFBF8F3)
val WarmSurface = Color(0xFFFFFFFF)
val WarmSurfaceVariant = Color(0xFFF1ECE2)
val InkPrimary = Color(0xFF1A212B)
val InkSecondary = Color(0xFF566170)

val SepiaBackground = Color(0xFFF4ECD8)
val SepiaSurface = Color(0xFFEDE2C8)
val SepiaInk = Color(0xFF3B2E1E)
val SepiaInkSecondary = Color(0xFF6B5842)

val DarkBackground = Color(0xFF11161C)
val DarkSurface = Color(0xFF1A222C)
val DarkSurfaceVariant = Color(0xFF242F3D)
val DarkInk = Color(0xFFECE9E2)
val DarkInkSecondary = Color(0xFFA7B1BE)

val SuccessGreen = Color(0xFF2E7D52)

private val LightColorScheme = lightColorScheme(
    primary = NavyPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD7E6F5),
    onPrimaryContainer = NavyDark,
    secondary = AmberAccent,
    onSecondary = Color.White,
    secondaryContainer = AmberSoft,
    onSecondaryContainer = Color(0xFF4A2B08),
    background = WarmPaper,
    onBackground = InkPrimary,
    surface = WarmSurface,
    onSurface = InkPrimary,
    surfaceVariant = WarmSurfaceVariant,
    onSurfaceVariant = InkSecondary,
    outline = Color(0xFFDAD3C7)
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF8AB8E6),
    onPrimary = NavyDark,
    primaryContainer = NavyPrimary,
    onPrimaryContainer = Color(0xFFDCEBFF),
    secondary = Color(0xFFE9AE67),
    onSecondary = Color(0xFF3B2004),
    secondaryContainer = Color(0xFF56340C),
    onSecondaryContainer = AmberSoft,
    background = DarkBackground,
    onBackground = DarkInk,
    surface = DarkSurface,
    onSurface = DarkInk,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkInkSecondary,
    outline = Color(0xFF324052)
)

private val AppTypography = Typography(
    headlineMedium = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 32.sp
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 28.sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 19.sp,
        lineHeight = 25.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Normal,
        fontSize = 17.sp,
        lineHeight = 27.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 18.sp
    )
)

@Composable
fun RelatoMisioneroTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = AppTypography,
        content = content
    )
}
