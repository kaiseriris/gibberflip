package com.gibberflip.game.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val Night = Color(0xFF0D0B1E)
val Dusk = Color(0xFF1B1446)
val PanelColor = Color(0xFF211C45)
val Violet = Color(0xFF8B5CF6)
val Blue = Color(0xFF3B82F6)
val Cyan = Color(0xFF67E8F9)
val Good = Color(0xFF34D399)
val Bad = Color(0xFFFB7185)

val PlayerColors = listOf(
    Color(0xFFF87171), Color(0xFFFB923C), Color(0xFFFACC15), Color(0xFFA3E635),
    Color(0xFF34D399), Color(0xFF22D3EE), Color(0xFF60A5FA), Color(0xFF818CF8),
    Color(0xFFC084FC), Color(0xFFF472B6), Color(0xFFE2E8F0), Color(0xFFD6A77A)
)

private val colors = darkColorScheme(
    primary = Violet, onPrimary = Color.White,
    primaryContainer = Color(0xFF4C2E9E), onPrimaryContainer = Color.White,
    secondary = Cyan, onSecondary = Night,
    secondaryContainer = Color(0xFF2B3F8F), onSecondaryContainer = Color.White,
    background = Night, onBackground = Color(0xFFF1EFFF),
    surface = PanelColor, onSurface = Color(0xFFF1EFFF),
    surfaceVariant = Color(0xFF2C2659), onSurfaceVariant = Color(0xFFC4BEE8),
    surfaceContainerHigh = PanelColor,
    error = Bad, outline = Color(0xFF6E66A8)
)

private val base = Typography()
private val type = base.copy(
    displayMedium = base.displayMedium.copy(fontWeight = FontWeight.Black, letterSpacing = (-1).sp),
    headlineLarge = base.headlineLarge.copy(fontWeight = FontWeight.ExtraBold),
    headlineMedium = base.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
    titleLarge = base.titleLarge.copy(fontWeight = FontWeight.Bold),
    titleMedium = base.titleMedium.copy(fontWeight = FontWeight.SemiBold),
    labelLarge = base.labelLarge.copy(fontSize = 16.sp, fontWeight = FontWeight.Bold)
)

@Composable
fun GibberflipTheme(content: @Composable () -> Unit) =
    MaterialTheme(colorScheme = colors, typography = type, content = content)
