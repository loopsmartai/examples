package com.loopsai.chatexample.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * AURA / Loops AI brand language, mirroring the iOS `BrandTheme`. The
 * mint→lime brand gradient is the single accent (primary CTAs, selected
 * states, badges); deep teal is the primary tint.
 */
object BrandTheme {
    val mint = Color(0xFF87D7D7)
    val lime = Color(0xFFBCE1A6)
    val limeSoft = Color(0xFFCBEAA7)
    val teal = Color(0xFF15A3A3)
    val ink = Color(0xFF121212)

    /** Single brand accent gradient (mint → lime), diagonal top-left → bottom-right. */
    val gradient = Brush.linearGradient(listOf(mint, lime))
    val gradientHorizontal = Brush.horizontalGradient(listOf(mint, lime))

    val cardRadius = 22.dp
    val controlRadius = 14.dp
}
