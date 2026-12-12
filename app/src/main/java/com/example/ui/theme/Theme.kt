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
    primary = PlumPrimary,
    onPrimary = SoftWhite,
    primaryContainer = PlumPrimaryLight,
    onPrimaryContainer = PlumPrimaryDeep,
    secondary = EmotionHuzurluFill,
    onSecondary = TitleBadgeText,
    secondaryContainer = WarmCardTint,
    onSecondaryContainer = EspressoInk,
    tertiary = EmotionKorkmusFill,
    onTertiary = EspressoInk,
    background = WarmCreamTop,
    onBackground = EspressoInk,
    surface = WarmCardSurface,
    onSurface = EspressoInk,
    surfaceVariant = WarmCardTint,
    onSurfaceVariant = MutedPlumInk,
    outline = WarmBorder,
    outlineVariant = WarmDashedBorder,
    error = FeedbackErrorText,
    errorContainer = FeedbackErrorBg,
    onErrorContainer = FeedbackErrorText
)

private val DarkColorScheme = darkColorScheme(
    primary = HubGlowMid,
    onPrimary = EspressoInk,
    primaryContainer = PlumPrimaryDeep,
    onPrimaryContainer = PlumPrimaryLight,
    secondary = EmotionHuzurluFill,
    onSecondary = TitleBadgeText,
    secondaryContainer = DarkPlumCard,
    onSecondaryContainer = DarkPlumText,
    tertiary = EmotionKorkmusFill,
    onTertiary = EspressoInk,
    background = DarkPlumBackground,
    onBackground = DarkPlumText,
    surface = DarkPlumSurface,
    onSurface = DarkPlumText,
    surfaceVariant = DarkPlumCard,
    onSurfaceVariant = DarkPlumMuted,
    outline = DarkPlumBorder,
    outlineVariant = DarkPlumBorder,
    error = EmotionKizginFill,
    errorContainer = FeedbackErrorText,
    onErrorContainer = FeedbackErrorBg
)

val AppShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp)
)

@Composable
fun DuyguCarkiTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = AppShapes,
        content = content
    )
}
