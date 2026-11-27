package com.aistudio.romaniandaily.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = PrimaryDark,
    onPrimary = Color(0xFF0B1440),
    primaryContainer = PrimaryContainerDark,
    onPrimaryContainer = PrimaryDark,
    secondary = SecondaryDark,
    onSecondary = Color(0xFF2A1E00),
    secondaryContainer = SecondaryContainerDark,
    onSecondaryContainer = SecondaryDark,
    tertiary = TertiaryDark,
    onTertiary = Color(0xFF1E0F45),
    tertiaryContainer = TertiaryContainerDark,
    onTertiaryContainer = TertiaryDark,
    error = DangerDark,
    errorContainer = DangerContainerDark,
    onErrorContainer = DangerDark,
    background = BackgroundDark,
    onBackground = InkDark,
    surface = SurfaceDark,
    onSurface = InkDark,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = MutedDark,
    surfaceContainerLowest = BackgroundDark,
    surfaceContainerLow = SurfaceDark,
    surfaceContainer = SurfaceDark,
    surfaceContainerHigh = SurfaceHighDark,
    surfaceContainerHighest = SurfaceVariantDark,
    outline = LineDark,
    outlineVariant = LineDark
)

private val LightColorScheme = lightColorScheme(
    primary = PrimaryLight,
    onPrimary = Color.White,
    primaryContainer = PrimaryContainerLight,
    onPrimaryContainer = PrimaryDeepLight,
    secondary = SecondaryLight,
    onSecondary = Color.White,
    secondaryContainer = SecondaryContainerLight,
    onSecondaryContainer = Color(0xFF6B4300),
    tertiary = TertiaryLight,
    onTertiary = Color.White,
    tertiaryContainer = TertiaryContainerLight,
    onTertiaryContainer = Color(0xFF3F2185),
    error = DangerLight,
    errorContainer = DangerContainerLight,
    onErrorContainer = DangerLight,
    background = BackgroundLight,
    onBackground = InkLight,
    surface = SurfaceLight,
    onSurface = InkLight,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = MutedLight,
    surfaceContainerLowest = SurfaceLight,
    surfaceContainerLow = SurfaceLight,
    surfaceContainer = SurfaceLight,
    surfaceContainerHigh = SurfaceHighLight,
    surfaceContainerHighest = SurfaceVariantLight,
    outline = LineLight,
    outlineVariant = LineLight
)

/** Цвета, которых нет в стандартной схеме Material: статусы и градиент героя. */
@Immutable
data class ExtendedColors(
    val success: Color,
    val successContainer: Color,
    val danger: Color,
    val dangerContainer: Color,
    val heroStart: Color,
    val heroEnd: Color,
    val onHero: Color
)

private val LightExtended = ExtendedColors(
    success = SuccessLight,
    successContainer = SuccessContainerLight,
    danger = DangerLight,
    dangerContainer = DangerContainerLight,
    heroStart = PrimaryLight,
    heroEnd = PrimaryDeepLight,
    onHero = Color.White
)

private val DarkExtended = ExtendedColors(
    success = SuccessDark,
    successContainer = SuccessContainerDark,
    danger = DangerDark,
    dangerContainer = DangerContainerDark,
    heroStart = Color(0xFF3355D6),
    heroEnd = Color(0xFF17246B),
    onHero = Color.White
)

val LocalExtendedColors = staticCompositionLocalOf { LightExtended }

/** Удобный доступ к статусным цветам из любого @Composable: `AppPalette.success`. */
object AppPalette {
    val success: Color
        @Composable @ReadOnlyComposable get() = LocalExtendedColors.current.success
    val successContainer: Color
        @Composable @ReadOnlyComposable get() = LocalExtendedColors.current.successContainer
    val danger: Color
        @Composable @ReadOnlyComposable get() = LocalExtendedColors.current.danger
    val dangerContainer: Color
        @Composable @ReadOnlyComposable get() = LocalExtendedColors.current.dangerContainer
    val heroStart: Color
        @Composable @ReadOnlyComposable get() = LocalExtendedColors.current.heroStart
    val heroEnd: Color
        @Composable @ReadOnlyComposable get() = LocalExtendedColors.current.heroEnd
    val onHero: Color
        @Composable @ReadOnlyComposable get() = LocalExtendedColors.current.onHero
}

val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun RomanianDailyTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extended = if (darkTheme) DarkExtended else LightExtended

    // Иконки статус-бара и навигации под выбранную тему (в т.ч. при ручном переключении).
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !darkTheme
            controller.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    CompositionLocalProvider(LocalExtendedColors provides extended) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = AppShapes,
            content = content
        )
    }
}
