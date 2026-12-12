package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = BrandRoyalBlue,
    onPrimary = PureWhite,
    primaryContainer = BrandBlueContainer,
    onPrimaryContainer = BrandDeepNavy,
    secondary = BrandOrange,
    onSecondary = PureWhite,
    secondaryContainer = BrandOrangeContainer,
    onSecondaryContainer = BrandDeepNavy,
    tertiary = BrandOrangeBright,
    onTertiary = PureWhite,
    background = SoftIceBackground,
    onBackground = InkPrimary,
    surface = CardSurfaceLight,
    onSurface = InkPrimary,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = InkSecondary,
    outline = OutlineSubtle,
    error = ErrorRed,
    onError = PureWhite
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkBluePrimary,
    onPrimary = BrandDeepNavy,
    primaryContainer = BrandRoyalBlue,
    onPrimaryContainer = PureWhite,
    secondary = DarkOrangeAccent,
    onSecondary = BrandDeepNavy,
    secondaryContainer = BrandOrange,
    onSecondaryContainer = PureWhite,
    tertiary = BrandOrangeBright,
    onTertiary = BrandDeepNavy,
    background = DarkBackground,
    onBackground = PureWhite,
    surface = DarkSurface,
    onSurface = PureWhite,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = OutlineSubtle,
    outline = BrandRoyalBlue,
    error = ErrorRed,
    onError = PureWhite
)

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp)
)

@Composable
fun RJCoachingTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
