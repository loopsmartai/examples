package com.loopsai.chatexample.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.loopsai.chatexample.model.Product

/**
 * Renders a bundled catalog image (`assets/catalog/images/<code>.jpg`) via Coil,
 * on a neutral placeholder fill. Mirror of the iOS `ProductImage`.
 */
@Composable
fun ProductImage(
    product: Product,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    Box(
        modifier = modifier.background(MaterialTheme.colorScheme.surfaceContainerHighest),
        contentAlignment = Alignment.Center
    ) {
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(product.imageAssetUri)
                .crossfade(true)
                .build(),
            contentDescription = product.name,
            contentScale = contentScale,
            modifier = Modifier.fillMaxSize()
        )
    }
}
