package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val EzyYoLightColorScheme = lightColorScheme(
    primary = EzyOrange,
    onPrimary = EzyWhite,
    primaryContainer = EzyOrangeSoft,
    onPrimaryContainer = EzyOrangeDark,
    secondary = EzyTextPrimary,
    onSecondary = EzyWhite,
    secondaryContainer = EzySurfaceAlt,
    onSecondaryContainer = EzyTextPrimary,
    tertiary = EzySuccess,
    onTertiary = EzyWhite,
    tertiaryContainer = EzySuccessSoft,
    onTertiaryContainer = EzySuccess,
    background = EzyBackground,
    onBackground = EzyTextPrimary,
    surface = EzyWhite,
    onSurface = EzyTextPrimary,
    surfaceVariant = EzySurfaceAlt,
    onSurfaceVariant = EzyTextSecondary,
    outline = EzyDivider,
    outlineVariant = EzySurfaceAlt,
    error = EzyError,
    onError = EzyWhite,
    errorContainer = EzyErrorSoft,
    onErrorContainer = EzyError
)

val EzyYoShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun EzyYoTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = EzyYoLightColorScheme,
        typography = EzyYoTypography,
        shapes = EzyYoShapes,
        content = content
    )
}
