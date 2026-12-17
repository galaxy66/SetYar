package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

private val DarkColorScheme = darkColorScheme(
    primary = TerracottaNight,
    onPrimary = AtelierNightBg,
    primaryContainer = TerracottaNightContainer,
    onPrimaryContainer = Color(0xFFFFDBD0),
    secondary = SageNight,
    onSecondary = AtelierNightBg,
    secondaryContainer = SageNightContainer,
    onSecondaryContainer = Color(0xFFC5F2E4),
    tertiary = ChampagneNight,
    onTertiary = AtelierNightBg,
    tertiaryContainer = ChampagneNightContainer,
    onTertiaryContainer = Color(0xFFFFECC9),
    background = AtelierNightBg,
    onBackground = AtelierNightInk,
    surface = AtelierNightSurface,
    onSurface = AtelierNightInk,
    surfaceVariant = AtelierNightSurfaceSoft,
    onSurfaceVariant = AtelierNightMuted,
    outline = AtelierNightBorder,
    outlineVariant = Color(0xFF2E2722),
    error = Color(0xFFF28B9E),
    onError = Color(0xFF4F091B),
    errorContainer = Color(0xFF6B172B),
    onErrorContainer = Color(0xFFFFD9DF)
)

private val LightColorScheme = lightColorScheme(
    primary = TerracottaPrimary,
    onPrimary = Color.White,
    primaryContainer = TerracottaContainer,
    onPrimaryContainer = OnTerracottaContainer,
    secondary = SageSecondary,
    onSecondary = Color.White,
    secondaryContainer = SageContainer,
    onSecondaryContainer = OnSageContainer,
    tertiary = ChampagneTertiary,
    onTertiary = Color.White,
    tertiaryContainer = ChampagneContainer,
    onTertiaryContainer = OnChampagneContainer,
    background = AtelierIvory,
    onBackground = AtelierEspresso,
    surface = AtelierSurface,
    onSurface = AtelierEspresso,
    surfaceVariant = AtelierSurfaceSoft,
    onSurfaceVariant = AtelierMutedInk,
    outline = AtelierBorder,
    outlineVariant = AtelierSurfaceMuted,
    error = RoseError,
    onError = Color.White,
    errorContainer = RoseErrorContainer,
    onErrorContainer = Color(0xFF5A1123)
)

val AtelierShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun SetYarTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = AtelierShapes,
        content = content
    )
}
