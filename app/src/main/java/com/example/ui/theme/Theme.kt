package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val SipPortLightColorScheme = lightColorScheme(
    primary = SipTeal,
    onPrimary = SipWhite,
    primaryContainer = SipTealContainer,
    onPrimaryContainer = SipNavy,
    secondary = SipNavy,
    onSecondary = SipWhite,
    secondaryContainer = SipNavyContainer,
    onSecondaryContainer = SipNavy,
    tertiary = SipOrange,
    onTertiary = SipNavy,
    tertiaryContainer = SipOrangeContainer,
    onTertiaryContainer = SipOrangeDark,
    background = SipCream,
    onBackground = SipCharcoal,
    surface = SipWhite,
    onSurface = SipCharcoal,
    surfaceVariant = SipCreamDark,
    onSurfaceVariant = SipSlateMuted,
    outline = SipBorder,
    outlineVariant = SipBorder,
    error = SipError,
    onError = SipWhite,
    errorContainer = SipErrorContainer,
    onErrorContainer = SipError
)

val SipPortShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun SipPortTheme(
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = true
                WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = true
            }
        }
    }

    MaterialTheme(
        colorScheme = SipPortLightColorScheme,
        typography = SipPortTypography,
        shapes = SipPortShapes,
        content = content
    )
}
