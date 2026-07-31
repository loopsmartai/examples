package com.loopsai.chatexample.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.loopsai.chatexample.components.BrandPrimaryButton
import com.loopsai.chatexample.components.ProductImage
import com.loopsai.chatexample.data.AppState
import com.loopsai.chatexample.data.Bag
import com.loopsai.chatexample.ui.theme.BrandTheme
import kotlin.math.abs

/**
 * Local demo cart (no real payment). Checkout emits the begin_checkout + purchase
 * commerce events and shows a confirmation. Mirror of the iOS `BagView`.
 */
@Composable
fun BagScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var confirmation by remember { mutableStateOf<String?>(null) }

    Box(modifier.fillMaxSize()) {
        if (Bag.isEmpty) {
            Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Icon(Icons.Outlined.ShoppingBag, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(48.dp))
                Text("Your bag is empty", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 12.dp))
                Text("Add pieces from the shop to see them here.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            LazyColumn(Modifier.fillMaxSize(), contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 180.dp)) {
                items(Bag.lines, key = { it.id }) { line ->
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ProductImage(
                            product = line.product,
                            modifier = Modifier.width(60.dp).height(80.dp).clip(RoundedCornerShape(10.dp))
                        )
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(line.product.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                            line.size?.let { Text("Size $it", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                            Text(line.product.formattedPrice, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { Bag.setQuantity(line.quantity - 1, line) }) {
                                Icon(Icons.Outlined.Remove, contentDescription = "Decrease", modifier = Modifier.size(18.dp))
                            }
                            Text("${line.quantity}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                            IconButton(onClick = { Bag.setQuantity(line.quantity + 1, line) }) {
                                Icon(Icons.Outlined.Add, contentDescription = "Increase", modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                    HorizontalDivider(Modifier.padding(horizontal = 16.dp))
                }
            }

            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 12.dp,
                modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth()
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Subtotal", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(Bag.formattedSubtotal, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    }
                    BrandPrimaryButton(title = "Checkout", icon = Icons.Outlined.Lock) {
                        val lines = Bag.lines.toList()
                        val total = Bag.subtotal
                        val transactionId = "AURA-${abs(lines.hashCode())}"
                        AppState.trackBeginCheckout(context, lines, total)
                        AppState.trackPurchase(context, lines, total, transactionId)
                        confirmation = transactionId
                        Bag.clear()
                    }
                }
            }
        }
    }

    confirmation?.let { orderId ->
        AlertDialog(
            onDismissRequest = { confirmation = null },
            confirmButton = { TextButton(onClick = { confirmation = null }) { Text("Continue shopping") } },
            icon = { Icon(Icons.Outlined.ShoppingBag, contentDescription = null, tint = BrandTheme.teal) },
            title = { Text("Order confirmed") },
            text = { Text("Thank you! Your order $orderId is on its way.") }
        )
    }
}
