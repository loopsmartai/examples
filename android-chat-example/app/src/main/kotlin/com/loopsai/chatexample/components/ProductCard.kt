package com.loopsai.chatexample.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddShoppingCart
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import android.content.Context
import com.loopsai.chatexample.data.AppState
import com.loopsai.chatexample.data.Bag
import com.loopsai.chatexample.model.Product
import com.loopsai.chatexample.ui.theme.BrandTheme

/**
 * 9:16 portrait product card: garment image on a neutral fill, ink name + price
 * below. `fixedWidth` set → carousel sizing; `null` → fills its container (grid).
 * Mirror of the iOS `ProductCard`.
 */
@Composable
fun ProductCard(
    product: Product,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    fixedWidth: Dp? = 168.dp,
    onAddToBag: (() -> Unit)? = null
) {
    val sizing = if (fixedWidth != null) Modifier.width(fixedWidth) else Modifier.fillMaxWidth()
    Column(
        modifier = modifier
            .then(sizing)
            .clickable(onClick = onClick),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box {
            ProductImage(
                product = product,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(9f / 16f)
                    .clip(RoundedCornerShape(BrandTheme.cardRadius))
            )
            if (onAddToBag != null) {
                var added by remember(product.code) { mutableStateOf(false) }
                LaunchedEffect(added) {
                    if (added) {
                        delay(900)
                        added = false
                    }
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(8.dp)
                        .size(36.dp)
                        .shadow(2.dp, CircleShape)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surface)
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            added = true
                            onAddToBag()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        if (added) Icons.Outlined.Check else Icons.Outlined.AddShoppingCart,
                        contentDescription = "Add to bag",
                        tint = if (added) BrandTheme.teal else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(2.dp), modifier = Modifier.padding(horizontal = 2.dp)) {
            Text(
                product.name,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                product.formattedPrice,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

fun quickAddToBag(context: Context, product: Product): () -> Unit = {
    Bag.add(product, null)
    AppState.trackAddToCart(context, product, null)
}
