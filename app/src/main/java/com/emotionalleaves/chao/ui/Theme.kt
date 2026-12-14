package com.emotionalleaves.chao.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val Jade = Color(0xFF1F6F5C)
private val JadeLight = Color(0xFF7FCBB4)
private val Apricot = Color(0xFFF2A65A)

private val Light = lightColorScheme(
    primary = Jade,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD5EEE6),
    onPrimaryContainer = Color(0xFF07382D),
    secondary = Color(0xFF9A5B1E),
    secondaryContainer = Color(0xFFFFE6CC),
    onSecondaryContainer = Color(0xFF3A1F00),
    tertiary = Apricot,
    background = Color(0xFFFAF7F2),
    onBackground = Color(0xFF1C1B19),
    surface = Color(0xFFFAF7F2),
    onSurface = Color(0xFF1C1B19),
    surfaceVariant = Color(0xFFEFEAE2),
    onSurfaceVariant = Color(0xFF55504A),
    surfaceContainerLow = Color(0xFFF4F0E9),
    surfaceContainer = Color(0xFFEFEAE2),
    surfaceContainerHigh = Color(0xFFE9E3DA),
    outline = Color(0xFFB9B1A6),
    outlineVariant = Color(0xFFDDD6CC),
)

private val Dark = darkColorScheme(
    primary = JadeLight,
    onPrimary = Color(0xFF003829),
    primaryContainer = Color(0xFF14503F),
    onPrimaryContainer = Color(0xFFCDEFE3),
    secondary = Color(0xFFFFB877),
    secondaryContainer = Color(0xFF5A3510),
    onSecondaryContainer = Color(0xFFFFE6CC),
    tertiary = Apricot,
    background = Color(0xFF121614),
    onBackground = Color(0xFFE6E2DC),
    surface = Color(0xFF121614),
    onSurface = Color(0xFFE6E2DC),
    surfaceVariant = Color(0xFF2A2F2C),
    onSurfaceVariant = Color(0xFFC2C8C3),
    surfaceContainerLow = Color(0xFF1A1E1C),
    surfaceContainer = Color(0xFF1F2421),
    surfaceContainerHigh = Color(0xFF282D2A),
    outline = Color(0xFF6F7672),
    outlineVariant = Color(0xFF3B413E),
)

/** Colors for answer feedback, tuned for both themes. */
@Immutable
data class Marks(val right: Color, val rightBg: Color, val almost: Color, val almostBg: Color, val wrong: Color, val wrongBg: Color)

private val LightMarks = Marks(
    right = Color(0xFF1E6B3A), rightBg = Color(0xFFDDF3E3),
    almost = Color(0xFF8A5A00), almostBg = Color(0xFFFFF0CF),
    wrong = Color(0xFFA3261F), wrongBg = Color(0xFFFBE1DE),
)
private val DarkMarks = Marks(
    right = Color(0xFF8BDCA5), rightBg = Color(0xFF173A24),
    almost = Color(0xFFF5C76A), almostBg = Color(0xFF3D2E0A),
    wrong = Color(0xFFFFA59C), wrongBg = Color(0xFF4A1A16),
)

val LocalMarks = staticCompositionLocalOf { LightMarks }

private val type = Typography().let { t ->
    t.copy(
        headlineMedium = t.headlineMedium.copy(fontWeight = FontWeight.SemiBold),
        titleLarge = t.titleLarge.copy(fontWeight = FontWeight.SemiBold),
        titleMedium = t.titleMedium.copy(fontWeight = FontWeight.SemiBold),
    )
}

/** Big Vietnamese text: the thing on screen that matters most. */
val VietBig = TextStyle(fontSize = 34.sp, lineHeight = 42.sp, fontWeight = FontWeight.SemiBold)
val VietMedium = TextStyle(fontSize = 22.sp, lineHeight = 28.sp, fontWeight = FontWeight.Medium)

@Composable
fun ChaoTheme(content: @Composable () -> Unit) {
    val dark = isSystemInDarkTheme()
    androidx.compose.runtime.CompositionLocalProvider(LocalMarks provides if (dark) DarkMarks else LightMarks) {
        MaterialTheme(colorScheme = if (dark) Dark else Light, typography = type, content = content)
    }
}
