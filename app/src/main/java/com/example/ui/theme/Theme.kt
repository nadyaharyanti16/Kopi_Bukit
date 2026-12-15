package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/** Skema warna terang dengan dominasi cokelat kopi #6F4E37 dan latar krem hangat. */
private val LightColorScheme =
  lightColorScheme(
    primary = CoffeeBrown,
    onPrimary = Color.White,
    primaryContainer = CoffeeCreamContainer,
    onPrimaryContainer = OnCoffeeCreamContainer,
    secondary = PalmSugarAmber,
    onSecondary = Color.White,
    secondaryContainer = PalmSugarContainer,
    onSecondaryContainer = OnPalmSugarContainer,
    tertiary = BukitLeafGreen,
    onTertiary = Color.White,
    tertiaryContainer = BukitLeafContainer,
    onTertiaryContainer = OnBukitLeafContainer,
    background = WarmCreamBackground,
    onBackground = EspressoText,
    surface = WarmCreamSurface,
    onSurface = EspressoText,
    surfaceVariant = WarmCreamSurfaceVariant,
    onSurfaceVariant = RoastedMutedText,
    outline = WarmOatBorder,
    outlineVariant = WarmOatBorder,
    error = TerracottaError,
    onError = Color.White,
    errorContainer = TerracottaErrorContainer,
    onErrorContainer = OnTerracottaErrorContainer,
  )

/** Skema warna gelap bertema espresso hangat untuk kenyamanan membaca di malam hari. */
private val DarkColorScheme =
  darkColorScheme(
    primary = DarkLattePrimary,
    onPrimary = DarkOnLattePrimary,
    primaryContainer = DarkCoffeeContainer,
    onPrimaryContainer = DarkCreamText,
    secondary = DarkAmberSecondary,
    onSecondary = DarkOnLattePrimary,
    secondaryContainer = DarkEspressoSurfaceVariant,
    onSecondaryContainer = DarkCreamText,
    tertiary = DarkLeafTertiary,
    onTertiary = DarkOnLattePrimary,
    tertiaryContainer = DarkEspressoSurfaceVariant,
    onTertiaryContainer = DarkCreamText,
    background = DarkEspressoBackground,
    onBackground = DarkCreamText,
    surface = DarkEspressoSurface,
    onSurface = DarkCreamText,
    surfaceVariant = DarkEspressoSurfaceVariant,
    onSurfaceVariant = DarkMutedText,
    outline = DarkOutline,
    outlineVariant = DarkOutline,
    error = TerracottaErrorDark,
    onError = DarkEspressoBackground,
    errorContainer = TerracottaErrorContainerDark,
    onErrorContainer = OnTerracottaErrorContainerDark,
  )

/** Sudut membulat yang konsisten untuk kartu, tombol, dan wadah di Kopi Bukit. */
val KopiBukitShapes =
  Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
  )

/**
 * Tema utama aplikasi UMKM Kopi Bukit.
 * Menggunakan palet warna khas kopi Lampung agar identitas merek tetap konsisten.
 */
@Composable
fun KopiBukitTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

  MaterialTheme(
    colorScheme = colorScheme,
    typography = Typography,
    shapes = KopiBukitShapes,
    content = content,
  )
}
