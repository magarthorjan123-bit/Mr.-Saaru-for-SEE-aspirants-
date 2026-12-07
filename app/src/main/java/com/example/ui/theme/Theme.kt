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

private val DarkColorScheme = darkColorScheme(
    primary = VibrantCyan,
    onPrimary = DeepNavy,
    primaryContainer = MidnightBlue,
    onPrimaryContainer = IceCyan,
    secondary = ElectricCyan,
    onSecondary = DeepNavy,
    secondaryContainer = DarkSurfaceVariant,
    onSecondaryContainer = IceCyan,
    tertiary = EmeraldSuccess,
    onTertiary = CrispWhite,
    tertiaryContainer = EmeraldSuccessDarkContainer,
    onTertiaryContainer = EmeraldSuccessContainer,
    error = Color(0xFFF87171),
    onError = DeepNavy,
    errorContainer = CoralErrorDarkContainer,
    onErrorContainer = CoralErrorContainer,
    background = DarkBackground,
    onBackground = Color(0xFFEAF2FC),
    surface = DarkSurface,
    onSurface = Color(0xFFEAF2FC),
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = Color(0xFFB3C7E6),
    outline = DarkOutline,
    outlineVariant = Color(0xFF1E355B)
)

private val LightColorScheme = lightColorScheme(
    primary = RoyalScienceBlue,
    onPrimary = CrispWhite,
    primaryContainer = Color(0xFFD6E9FF),
    onPrimaryContainer = DeepNavy,
    secondary = VibrantCyan,
    onSecondary = CrispWhite,
    secondaryContainer = IceCyan,
    onSecondaryContainer = Color(0xFF003544),
    tertiary = EmeraldSuccess,
    onTertiary = CrispWhite,
    tertiaryContainer = EmeraldSuccessContainer,
    onTertiaryContainer = Color(0xFF042F2E),
    error = CoralError,
    onError = CrispWhite,
    errorContainer = CoralErrorContainer,
    onErrorContainer = Color(0xFF7F1D1D),
    background = LightBackground,
    onBackground = DeepNavy,
    surface = LightSurface,
    onSurface = DeepNavy,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = Color(0xFF3E5676),
    outline = LightOutline,
    outlineVariant = Color(0xFFDCE8F5)
)

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun SeeScienceTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    isNepali: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val fontFamily = appFontFamily(isNepali)
    val localizedTypography = Typography.copy(
        displaySmall = Typography.displaySmall.copy(fontFamily = fontFamily),
        headlineMedium = Typography.headlineMedium.copy(fontFamily = fontFamily),
        headlineSmall = Typography.headlineSmall.copy(fontFamily = fontFamily),
        titleLarge = Typography.titleLarge.copy(fontFamily = fontFamily),
        titleMedium = Typography.titleMedium.copy(fontFamily = fontFamily),
        titleSmall = Typography.titleSmall.copy(fontFamily = fontFamily),
        bodyLarge = Typography.bodyLarge.copy(fontFamily = fontFamily),
        bodyMedium = Typography.bodyMedium.copy(fontFamily = fontFamily),
        bodySmall = Typography.bodySmall.copy(fontFamily = fontFamily),
        labelLarge = Typography.labelLarge.copy(fontFamily = fontFamily),
        labelMedium = Typography.labelMedium.copy(fontFamily = fontFamily),
        labelSmall = Typography.labelSmall.copy(fontFamily = fontFamily),
    )

    MaterialTheme(
        colorScheme = colorScheme,
        typography = localizedTypography,
        shapes = AppShapes,
        content = content
    )
}
