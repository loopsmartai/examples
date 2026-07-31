package com.loopsai.chatexample.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.loopsai.chatexample.ui.theme.BrandTheme

/**
 * Floating "Ask AI" control — the app's single entry point into the SDK chat.
 * Circular surface with the brand-teal sparkles glyph. Mirror of the iOS `ChatFAB`.
 */
@Composable
fun ChatFab(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 8.dp,
        tonalElevation = 2.dp,
        modifier = modifier.size(60.dp)
    ) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Icon(
                Icons.Outlined.AutoAwesome,
                contentDescription = "Ask the AI shopping assistant",
                tint = BrandTheme.teal,
                modifier = Modifier.size(26.dp)
            )
        }
    }
}
