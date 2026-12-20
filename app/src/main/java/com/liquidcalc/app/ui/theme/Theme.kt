package com.liquidcalc.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val MonochromeColorScheme = darkColorScheme(
    primary = PureWhite,
    onPrimary = PureBlack,
    secondary = SoftWhite,
    onSecondary = PureBlack,
    tertiary = MutedGray,
    background = PureBlack,
    onBackground = PureWhite,
    surface = DeepCharcoal,
    onSurface = PureWhite,
    surfaceVariant = DarkSurface,
    onSurfaceVariant = SoftWhite,
    outline = PureWhite.copy(alpha = 0.3f)
)

@Composable
fun LiquidCalcTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = MonochromeColorScheme,
        typography = LiquidTypography,
        content = content
    )
}
