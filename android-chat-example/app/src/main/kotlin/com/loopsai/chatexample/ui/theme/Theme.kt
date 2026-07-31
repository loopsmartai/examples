package com.loopsai.chatexample.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = BrandTheme.teal,
    onPrimary = Color.White,
    secondary = BrandTheme.teal,
    tertiary = BrandTheme.mint
)

private val DarkColors = darkColorScheme(
    primary = BrandTheme.mint,
    onPrimary = BrandTheme.ink,
    secondary = BrandTheme.mint,
    tertiary = BrandTheme.lime
)

/**
 * AURA showcase theme. Dynamic color is intentionally off so the brand teal is
 * the consistent tint (selection, switches, cursors); the mint→lime gradient
 * accent lives in [BrandTheme].
 */
@Composable
fun ChatExampleTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content
    )
}
