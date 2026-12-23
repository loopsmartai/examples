package com.loopsai.chatexample.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.ViewAgenda
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.loopsai.chatexample.components.BrandChip
import com.loopsai.chatexample.components.ProductCard
import com.loopsai.chatexample.components.quickAddToBag
import com.loopsai.chatexample.components.categoryIcon
import com.loopsai.chatexample.data.Catalog
import com.loopsai.chatexample.model.Product
import com.loopsai.chatexample.ui.theme.BrandTheme

/**
 * Catalog home: brand header, gender toggle, then category carousels (editorial)
 * or a single vertical grid (browse). Mirror of the iOS `ShopHomeView`.
 */
@Composable
fun ShopScreen(
    onProductClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var gender by remember { mutableStateOf<Product.Gender?>(Product.Gender.FEMALE) }
    var grid by remember { mutableStateOf(false) }
    val sections = remember(gender) { Catalog.sections(gender) }
    val gridProducts = remember(gender) { Catalog.products(gender) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 4.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("AURA", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                IconButton(onClick = { grid = !grid }) {
                    Icon(
                        if (grid) Icons.Outlined.ViewAgenda else Icons.Outlined.GridView,
                        contentDescription = "Toggle layout"
                    )
                }
            }
        }

        item {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                BrandChip("Women", selected = gender == Product.Gender.FEMALE) { gender = Product.Gender.FEMALE }
                BrandChip("Men", selected = gender == Product.Gender.MALE) { gender = Product.Gender.MALE }
            }
        }

        val error = Catalog.loadError
        if (error != null) {
            item { Text(error, Modifier.padding(16.dp), color = MaterialTheme.colorScheme.error) }
        } else if (!grid) {
            sections.forEach { (category, items) ->
                item(key = "hdr-${category.raw}") {
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(categoryIcon(category), contentDescription = null, tint = BrandTheme.teal, modifier = Modifier.size(18.dp))
                        Text(category.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                        Text("${items.size}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                item(key = "row-${category.raw}") {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        items(items, key = { it.code }) { product ->
                            ProductCard(product = product, onClick = { onProductClick(product.code) }, fixedWidth = 168.dp, onAddToBag = quickAddToBag(context, product))
                        }
                    }
                }
            }
        } else {
            items(gridProducts.chunked(2), key = { it.first().code }) { pair ->
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    pair.forEach { product ->
                        Box(Modifier.weight(1f)) {
                            ProductCard(product = product, onClick = { onProductClick(product.code) }, fixedWidth = null, onAddToBag = quickAddToBag(context, product))
                        }
                    }
                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}
