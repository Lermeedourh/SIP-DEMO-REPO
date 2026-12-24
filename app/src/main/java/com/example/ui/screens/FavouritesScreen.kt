package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults.SecondaryIndicator
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.domain.model.Product
import com.example.ui.components.CartBadgeIconButton
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.MerchantCard
import com.example.ui.components.ProductListRowCard
import com.example.ui.state.SipPortUiState
import com.example.ui.theme.SipCream
import com.example.ui.theme.SipNavy
import com.example.ui.theme.SipSlateMuted
import com.example.ui.theme.SipTeal

@Composable
fun FavouritesScreen(
    uiState: SipPortUiState,
    onOpenCart: () -> Unit,
    onExplore: () -> Unit,
    onOpenMerchant: (String) -> Unit,
    onOpenProduct: (String) -> Unit,
    onQuickAddProduct: (Product) -> Unit,
    onToggleFavoriteMerchant: (String) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val favMerchants = uiState.merchants.filter { it.id in uiState.favoriteMerchantIds }
    val favProducts = uiState.products.filter { it.id in uiState.favoriteProductIds }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SipCream)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Favourites", style = MaterialTheme.typography.headlineMedium, color = SipNavy)
                Text("Quick access to your saved shops & sips", style = MaterialTheme.typography.labelSmall, color = SipSlateMuted)
            }
            CartBadgeIconButton(uiState.cartSummary.itemCount, onOpenCart)
        }

        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = SipCream,
            contentColor = SipTeal,
            indicator = { tabPositions ->
                SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                    color = SipTeal
                )
            }
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("Shops (${favMerchants.size})", color = if (selectedTab == 0) SipNavy else SipSlateMuted) }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("Items (${favProducts.size})", color = if (selectedTab == 1) SipNavy else SipSlateMuted) }
            )
        }

        if (selectedTab == 0) {
            if (favMerchants.isEmpty()) {
                EmptyStateCard(
                    icon = Icons.Filled.FavoriteBorder,
                    title = "No saved shops yet",
                    message = "Tap the heart icon on any Kano shop to keep it one tap away.",
                    actionLabel = "Browse Shops",
                    onAction = onExplore,
                    modifier = Modifier.weight(1f)
                )
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(favMerchants, key = { it.id }) { merchant ->
                        MerchantCard(
                            merchant = merchant,
                            isFavorite = true,
                            onClick = { onOpenMerchant(merchant.id) },
                            onToggleFavorite = { onToggleFavoriteMerchant(merchant.id) }
                        )
                    }
                }
            }
        } else {
            if (favProducts.isEmpty()) {
                EmptyStateCard(
                    icon = Icons.Filled.FavoriteBorder,
                    title = "No saved drinks yet",
                    message = "Heart your favourite iced lattes, slushies, or shawarma wraps for fast reordering.",
                    actionLabel = "Explore Menu",
                    onAction = onExplore,
                    modifier = Modifier.weight(1f)
                )
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(favProducts, key = { it.id }) { product ->
                        ProductListRowCard(
                            product = product,
                            isFavorite = true,
                            onClick = { onOpenProduct(product.id) },
                            onQuickAdd = { onQuickAddProduct(product) }
                        )
                    }
                }
            }
        }
    }
}
