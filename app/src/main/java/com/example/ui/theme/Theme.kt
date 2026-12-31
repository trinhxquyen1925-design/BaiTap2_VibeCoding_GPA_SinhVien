package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class SemanticColors(
    val gradeA: Color,
    val gradeB: Color,
    val gradeC: Color,
    val gradeD: Color,
    val gradeF: Color,
    val gradeNone: Color,
    val success: Color,
    val warning: Color,
    val warningContainer: Color,
    val onWarningContainer: Color,
    val heroGradientStart: Color,
    val heroGradientEnd: Color,
    val isDark: Boolean,
)

private val LightSemanticColors = SemanticColors(
    gradeA = GradeALight,
    gradeB = GradeBLight,
    gradeC = GradeCLight,
    gradeD = GradeDLight,
    gradeF = GradeFLight,
    gradeNone = GradeNoneLight,
    success = SuccessGreenLight,
    warning = WarningAmberLight,
    warningContainer = WarningContainerLight,
    onWarningContainer = OnWarningContainerLight,
    heroGradientStart = BrandBlueDeep,
    heroGradientEnd = BrandTealSecondary,
    isDark = false,
)

private val DarkSemanticColors = SemanticColors(
    gradeA = GradeADark,
    gradeB = GradeBDark,
    gradeC = GradeCDark,
    gradeD = GradeDDark,
    gradeF = GradeFDark,
    gradeNone = GradeNoneDark,
    success = SuccessGreenDark,
    warning = WarningAmberDark,
    warningContainer = WarningContainerDark,
    onWarningContainer = OnWarningContainerDark,
    heroGradientStart = Color(0xFF0A3270),
    heroGradientEnd = Color(0xFF0B5C56),
    isDark = true,
)

val LocalSemanticColors = staticCompositionLocalOf { LightSemanticColors }

private val LightColorScheme = lightColorScheme(
    primary = BrandBluePrimary,
    onPrimary = Color.White,
    primaryContainer = BrandBlueContainerLight,
    onPrimaryContainer = BrandBlueOnContainerLight,
    secondary = BrandTealSecondary,
    onSecondary = Color.White,
    secondaryContainer = BrandTealContainerLight,
    onSecondaryContainer = BrandTealOnContainerLight,
    tertiary = BrandSkyTertiary,
    onTertiary = Color.White,
    tertiaryContainer = BrandSkyContainerLight,
    onTertiaryContainer = BrandSkyOnContainerLight,
    error = ErrorRedLight,
    onError = Color.White,
    errorContainer = ErrorContainerLight,
    onErrorContainer = OnErrorContainerLight,
    background = LightBackground,
    onBackground = LightOnBackground,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    surfaceContainerLow = LightSurfaceContainerLow,
    surfaceContainer = LightSurface,
    surfaceContainerHigh = LightSurfaceContainerHigh,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    secondary = DarkSecondary,
    onSecondary = DarkOnSecondary,
    secondaryContainer = DarkSecondaryContainer,
    onSecondaryContainer = DarkOnSecondaryContainer,
    tertiary = DarkTertiary,
    onTertiary = DarkOnTertiary,
    tertiaryContainer = DarkTertiaryContainer,
    onTertiaryContainer = DarkOnTertiaryContainer,
    error = ErrorRedDark,
    onError = Color(0xFF450A0A),
    errorContainer = ErrorContainerDark,
    onErrorContainer = OnErrorContainerDark,
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    surfaceContainerLow = DarkSurfaceContainerLow,
    surfaceContainer = DarkSurface,
    surfaceContainerHigh = DarkSurfaceContainerHigh,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
)

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun GpaSinhVienTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val semanticColors = if (darkTheme) DarkSemanticColors else LightSemanticColors

    CompositionLocalProvider(LocalSemanticColors provides semanticColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content,
        )
    }
}
