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
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import android.content.Intent
import com.loopsai.chatexample.chat.ChatIntent
import com.loopsai.chatexample.chat.launchChat
import com.loopsai.chatexample.components.BrandPrimaryButton
import com.loopsai.chatexample.components.ProductImage
import com.loopsai.chatexample.data.Bag

/**
 * Local demo cart (no real payment). Checkout emits the begin_checkout + purchase
 * commerce events and shows a confirmation. Mirror of the iOS `BagView`.
 */
@Composable
fun BagScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current

    Box(modifier.fillMaxSize()) {
        if (Bag.isEmpty) {
            Column(
                Modifier.fillMaxSize().padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(Icons.Outlined.ShoppingBag, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(48.dp))
                Text("Your bag is empty", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 12.dp))
                Text("Add pieces from the shop or ask the AI stylist to fill your bag.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 4.dp, bottom = 16.dp))
                BrandPrimaryButton(title = "Ask AI Stylist", icon = Icons.Outlined.AutoAwesome) {
                    launchChat(context, ChatIntent.Open, entryPoint = "showcase_bag")
                }
            }
        } else {
            LazyColumn(Modifier.fillMaxSize(), contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 220.dp)) {
                item(key = "shipping-banner") {
                    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        val message = if (Bag.shippingFee == 0.0) {
                            "Free shipping unlocked"
                        } else {
                            "Add ${Bag.formatAmount(Bag.remainingForFreeShipping)} more for free shipping"
                        }
                        Text(message, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Medium)
                        LinearProgressIndicator(
                            progress = { (Bag.subtotal / Bag.FREE_SHIPPING_THRESHOLD).toFloat().coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    HorizontalDivider()
                }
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
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Subtotal", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(Bag.formattedSubtotal, style = MaterialTheme.typography.bodyMedium)
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Shipping", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(Bag.formattedShipping, style = MaterialTheme.typography.bodyMedium)
                    }
                    HorizontalDivider()
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Total", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text(Bag.formattedTotal, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    }
                    BrandPrimaryButton(title = "Checkout", icon = Icons.Outlined.Lock) {
                        context.startActivity(Intent(context, CheckoutActivity::class.java))
                    }
                }
            }
        }
    }

}
