package com.flyinghumanoids.shimmer.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val LightColors = lightColorScheme(
    primary = ShimmerGold,
    onPrimary = ShimmerCream,
    background = ShimmerCream,
    surface = ShimmerCream,
    onBackground = ShimmerCharcoal,
    onSurface = ShimmerCharcoal,
)

private val DarkColors = darkColorScheme(
    primary = ShimmerGold,
    onPrimary = ShimmerCharcoal,
    background = ShimmerCharcoal,
    surface = ShimmerCharcoal,
)

@Composable
fun ShimmerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColors
        else -> LightColors
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = ShimmerTypography,
        content = content,
    )
}
