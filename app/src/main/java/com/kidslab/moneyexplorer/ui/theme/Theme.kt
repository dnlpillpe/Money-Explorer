package com.kidslab.moneyexplorer.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val MoneyExplorerColors = lightColorScheme(
    primary = PurpleMain,
    onPrimary = Color.White,
    primaryContainer = PurpleLight,
    onPrimaryContainer = TextDark,
    secondary = GreenSave,
    onSecondary = Color.White,
    secondaryContainer = GreenLight,
    onSecondaryContainer = TextDark,
    tertiary = OrangeSpend,
    onTertiary = Color.White,
    tertiaryContainer = OrangeLight,
    onTertiaryContainer = TextDark,
    background = SurfaceCream,
    onBackground = TextDark,
    surface = Color.White,
    onSurface = TextDark,
    surfaceVariant = PurpleLight,
    onSurfaceVariant = TextSoft,
    error = RedAlert,
    onError = Color.White
)

/** Bordes muy redondeados: mas amables para ninos. */
private val MoneyExplorerShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun MoneyExplorerTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = MoneyExplorerColors,
        typography = MoneyExplorerTypography,
        shapes = MoneyExplorerShapes,
        content = content
    )
}
