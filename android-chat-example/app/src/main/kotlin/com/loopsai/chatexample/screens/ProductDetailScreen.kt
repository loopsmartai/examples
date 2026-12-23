package com.loopsai.chatexample.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Straighten
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.loopsai.chat.LoopsAIChat
import com.loopsai.chatexample.chat.ChatIntent
import com.loopsai.chatexample.chat.LoopsConfig
import com.loopsai.chatexample.chat.launchChat
import com.loopsai.chatexample.components.BrandPrimaryButton
import com.loopsai.chatexample.components.ProductImage
import com.loopsai.chatexample.data.AppState
import com.loopsai.chatexample.data.Bag
import com.loopsai.chatexample.data.Catalog
import com.loopsai.chatexample.model.Product
import com.loopsai.chatexample.ui.theme.BrandTheme

/**
 * Product detail page — the hub for SDK actions: every AI action presents the
 * chat carrying this product as `productContext`. Mirror of the iOS
 * `ProductDetailView`.
 */
@Composable
fun ProductDetailScreen(
    code: String,
    onBack: () -> Unit,
    onProductClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val product = remember(code) { Catalog.product(code) }
    if (product == null) {
        Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("Product not found") }
        return
    }

    val context = LocalContext.current
    var selectedSize by remember { mutableStateOf<String?>(null) }
    var addedToBag by remember { mutableStateOf(false) }
    var productQuestions by remember { mutableStateOf<List<String>>(emptyList()) }
    var resolvedQuestionProduct by remember { mutableStateOf<Map<String, String>?>(null) }
    val related = remember(code) { Catalog.related(product) }

    LaunchedEffect(product.code, AppState.locale, AppState.environment) {
        productQuestions = emptyList()
        resolvedQuestionProduct = null
        LoopsAIChat.fetchProductQuestions(
            agentId = LoopsConfig.AGENT_ID,
            productCode = product.code,
            locale = AppState.locale,
            environment = LoopsConfig.environment(AppState.environment)
        ) { result ->
            productQuestions = result.questions
            resolvedQuestionProduct = result.product
        }
    }

    Box(modifier.fillMaxSize()) {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 96.dp)
        ) {
            Box {
                ProductImage(
                    product = product,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxWidth().height(480.dp)
                )
                Surface(
                    onClick = onBack,
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                    modifier = Modifier.padding(12.dp).size(40.dp)
                ) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", modifier = Modifier.size(20.dp))
                    }
                }
                Text(
                    product.category.title.uppercase(),
                    color = BrandTheme.ink,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.2.sp,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                        .clip(CircleShape)
                        .background(BrandTheme.gradient)
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }

            Column(
                Modifier.padding(horizontal = 20.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(product.brand, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, letterSpacing = 1.5.sp)
                    Text(product.name, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
                    Text(product.formattedPrice, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                }

                HorizontalDivider()

                // Size selector
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Size", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clip(CircleShape).clickable {
                                launchChat(context, ChatIntent.SuggestSize, product.sdkProductContext)
                            }.padding(4.dp)
                        ) {
                            Icon(Icons.Outlined.Straighten, contentDescription = null, tint = BrandTheme.teal, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Find my size", style = MaterialTheme.typography.labelMedium, color = BrandTheme.teal, fontWeight = FontWeight.Medium)
                        }
                    }
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        sizeOptions(product.category).forEach { sizeOption ->
                            val isSelected = selectedSize == sizeOption
                            Box(
                                modifier = Modifier
                                    .height(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .then(
                                        if (isSelected) Modifier.background(BrandTheme.gradient)
                                        else Modifier.background(MaterialTheme.colorScheme.surfaceContainerHigh)
                                    )
                                    .clickable { selectedSize = sizeOption }
                                    .padding(horizontal = 16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    sizeOption,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                    color = if (isSelected) BrandTheme.ink else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                // AI actions
                Column(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(BrandTheme.cardRadius))
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Outlined.AutoAwesome, contentDescription = null, tint = BrandTheme.teal, modifier = Modifier.size(18.dp))
                        Text("AI Shopping Assistant", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ActionTile("Virtual Try-On", Icons.Outlined.CameraAlt, Modifier.weight(1f)) {
                            launchChat(context, ChatIntent.VirtualTryOn(product.sdkProductContext))
                        }
                        ActionTile("Find My Size", Icons.Outlined.Straighten, Modifier.weight(1f)) {
                            launchChat(context, ChatIntent.SuggestSize, product.sdkProductContext)
                        }
                    }
                    Surface(
                        onClick = { launchChat(context, ChatIntent.AskAboutProduct(product.sdkProductContext)) },
                        shape = RoundedCornerShape(BrandTheme.controlRadius),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(Modifier.padding(vertical = 12.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.ChatBubbleOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Ask about this product", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                        }
                    }
                    if (productQuestions.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                "Quick questions",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.SemiBold
                            )
                            productQuestions.forEach { question ->
                                Surface(
                                    onClick = {
                                        launchChat(
                                            context,
                                            ChatIntent.AskProductQuestion(
                                                question = question,
                                                product = resolvedQuestionProduct ?: product.sdkProductContext
                                            ),
                                            seedProduct = product.sdkProductContext,
                                            entryPoint = "showcase_pdp_question"
                                        )
                                    },
                                    shape = RoundedCornerShape(BrandTheme.controlRadius),
                                    color = MaterialTheme.colorScheme.surface,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        question,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Medium,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                if (related.isNotEmpty()) {
                    HorizontalDivider()
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("You may also like", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            items(related, key = { it.code }) { item ->
                                com.loopsai.chatexample.components.ProductCard(
                                    product = item,
                                    onClick = { onProductClick(item.code) },
                                    fixedWidth = 140.dp
                                )
                            }
                        }
                    }
                }
            }
        }

        // Sticky Add to Bag
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 12.dp,
            modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth()
        ) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text("PRICE", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, letterSpacing = 1.sp)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(product.formattedPrice, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        selectedSize?.let {
                            Text(
                                it,
                                style = MaterialTheme.typography.labelMedium,
                                color = BrandTheme.teal,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(BrandTheme.teal.copy(alpha = 0.12f))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
                BrandPrimaryButton(
                    title = if (addedToBag) "Added ✓" else "Add to Bag",
                    modifier = Modifier.weight(1f)
                ) {
                    Bag.add(product, selectedSize)
                    AppState.trackAddToCart(context, product, selectedSize)
                    addedToBag = true
                }
            }
        }
    }
}

@Composable
private fun ActionTile(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(BrandTheme.controlRadius))
            .background(BrandTheme.gradient)
            .clickable(onClick = onClick)
            .padding(vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(icon, contentDescription = null, tint = BrandTheme.ink, modifier = Modifier.size(22.dp))
        Text(title, color = BrandTheme.ink, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
    }
}

private fun sizeOptions(category: Product.Category): List<String> = when (category) {
    Product.Category.SHOES -> listOf("38", "39", "40", "41", "42", "43", "44")
    Product.Category.ACCESSORY -> listOf("One Size")
    else -> listOf("XS", "S", "M", "L", "XL")
}
