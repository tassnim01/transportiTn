package tn.transportitn.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = BrandBlue,
    onPrimary = Color.White,
    primaryContainer = BrandIce,
    onPrimaryContainer = BrandNavy,
    secondary = BrandOrange,
    onSecondary = Color.White,
    tertiary = TransportMetroColor,
    onTertiary = Color.White,
    background = Color(0xFFF5F8FD),
    onBackground = BrandNavy,
    surface = Color.White,
    onSurface = BrandNavy,
    surfaceVariant = BrandIce,
    onSurfaceVariant = Color(0xFF4A5B75),
    outline = BrandMist
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF8FB5FF),
    onPrimary = BrandNavy,
    primaryContainer = Color(0xFF123F8A),
    onPrimaryContainer = BrandIce,
    secondary = BrandOrange,
    onSecondary = Color(0xFF2B1700),
    tertiary = Color(0xFFC3A8F5),
    onTertiary = Color(0xFF2A1458),
    background = Color(0xFF081A33),
    onBackground = BrandIce,
    surface = Color(0xFF0D2347),
    onSurface = BrandIce,
    surfaceVariant = Color(0xFF173560),
    onSurfaceVariant = BrandMist,
    outline = Color(0xFF5C7399)
)

@Composable
fun TransportiTNTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = Typography,
        content = content
    )
}