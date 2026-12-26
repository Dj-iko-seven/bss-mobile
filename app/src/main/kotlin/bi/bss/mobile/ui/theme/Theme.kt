package bi.bss.mobile.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = BssGreen,
    onPrimary = BssOnGreen,
    primaryContainer = BssGreenLight,
    onPrimaryContainer = BssGreenDark,
    secondary = Color(0xFF4E6355),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD1E8D8),
    onSecondaryContainer = Color(0xFF0C1F15),
    error = BssRed,
    onError = BssOnRed,
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    background = BssSurface,
    onBackground = BssNeutral10,
    surface = BssSurface,
    onSurface = BssNeutral10,
    surfaceVariant = BssNeutral95,
    onSurfaceVariant = BssNeutral40,
    outline = Color(0xFF747874)
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF8DD6A8),
    onPrimary = Color(0xFF00391F),
    primaryContainer = Color(0xFF00522F),
    onPrimaryContainer = Color(0xFFA9F2C3),
    secondary = Color(0xFFB5CCBC),
    onSecondary = Color(0xFF213528),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    background = Color(0xFF111412),
    onBackground = Color(0xFFE1E3DF),
    surface = Color(0xFF111412),
    onSurface = Color(0xFFE1E3DF)
)

@Composable
fun BssmobileTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    // Dynamic color disabled to preserve BSS brand identity.
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
