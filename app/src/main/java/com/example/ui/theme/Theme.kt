package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage

private val ChessTrapColorScheme = darkColorScheme(
    primary = GoldMetallic,
    onPrimary = NavyDeep,
    primaryContainer = GoldContainer,
    onPrimaryContainer = GoldBright,
    secondary = DeepRed,
    onSecondary = IvoryWhite,
    secondaryContainer = DeepRedContainer,
    onSecondaryContainer = DeepRedBright,
    tertiary = GoldBright,
    onTertiary = NavyDeep,
    background = NavyDeep,
    onBackground = IvoryWhite,
    surface = NavySurface,
    onSurface = IvoryWhite,
    surfaceVariant = NavyCard,
    onSurfaceVariant = LightGrayText,
    surfaceContainerHigh = NavyElevated,
    outline = NavyOutline,
    outlineVariant = GoldMuted,
    error = DeepRedBright,
    onError = IvoryWhite
)

private val ChessTrapShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp)
)

@Composable
fun ChessTrapTheme(
    language: AppLanguage = AppLanguage.EN,
    content: @Composable () -> Unit
) {
    val direction = if (language == AppLanguage.FA) LayoutDirection.Rtl else LayoutDirection.Ltr
    CompositionLocalProvider(LocalLayoutDirection provides direction) {
        MaterialTheme(
            colorScheme = ChessTrapColorScheme,
            typography = chessTrapTypography(language),
            shapes = ChessTrapShapes,
            content = content
        )
    }
}
