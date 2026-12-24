package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.domain.model.ExploreSort
import com.example.domain.model.Product
import com.example.ui.components.CartBadgeIconButton
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.MerchantCard
import com.example.ui.components.ProductListRowCard
import com.example.ui.state.SipPortUiState
import com.example.ui.theme.SipBorder
import com.example.ui.theme.SipCream
import com.example.ui.theme.SipNavy
import com.example.ui.theme.SipSlateMuted
import com.example.ui.theme.SipTeal
import com.example.ui.theme.SipTealContainer
import com.example.ui.theme.SipWhite

@Composable
fun ExploreScreen(
    uiState: SipPortUiState,
    onQueryChange: (String) -> Unit,
    onSelectCategory: (String?) -> Unit,
    onSelectSort: (ExploreSort) -> Unit,
    onSelectMaxPrice: (Long?) -> Unit,
    onToggleOpenOnly: () -> Unit,
    onToggleDeliveryOnly: () -> Unit,
    onResetFilters: () -> Unit,
    onOpenCart: () -> Unit,
    onOpenMerchant: (String) -> Unit,
    onOpenProduct: (String) -> Unit,
    onQuickAddProduct: (Product) -> Unit,
    onToggleFavoriteMerchant: (String) -> Unit
) {
    val filters = uiState.exploreFilters
    val query = filters.query.trim().lowercase()

    val filteredMerchants = remember(uiState.merchants, filters) {
        uiState.merchants.filter { m ->
            val matchesQuery = query.isEmpty() ||
                m.name.lowercase().contains(query) ||
                m.tagline.lowercase().contains(query) ||
                m.branch.area.lowercase().contains(query)
            val matchesCat = filters.selectedCategoryId == null || filters.selectedCategoryId in m.categories
            val matchesOpen = !filters.openOnly || m.isOpen
            val matchesDelivery = !filters.deliveryOnly || m.deliveryAvailable
            matchesQuery && matchesCat && matchesOpen && matchesDelivery
        }.let { list ->
            when (filters.sortBy) {
                ExploreSort.RATING -> list.sortedByDescending { it.rating }
                else -> list.sortedBy { it.branch.distanceKm }
            }
        }
    }

    val filteredProducts = remember(uiState.products, uiState.merchants, filters) {
        val allowedMerchantIds = uiState.merchants.filter { m ->
            (!filters.openOnly || m.isOpen) && (!filters.deliveryOnly || m.deliveryAvailable)
        }.map { it.id }.toSet()
        uiState.products.filter { p ->
            val matchesMerchant = p.merchantId in allowedMerchantIds
            val matchesQuery = query.isEmpty() ||
                p.name.lowercase().contains(query) ||
                p.description.lowercase().contains(query) ||
                p.merchantName.lowercase().contains(query)
            val matchesCat = filters.selectedCategoryId == null || p.categoryId == filters.selectedCategoryId
            val matchesPrice = filters.maxPriceKobo == null || p.basePriceKobo <= filters.maxPriceKobo
            matchesMerchant && matchesQuery && matchesCat && matchesPrice
        }.let { list ->
            when (filters.sortBy) {
                ExploreSort.POPULAR -> list.sortedByDescending { it.popularityScore }
                ExploreSort.RATING -> list.sortedByDescending { it.rating }
                ExploreSort.PRICE_LOW -> list.sortedBy { it.basePriceKobo }
                ExploreSort.PRICE_HIGH -> list.sortedByDescending { it.basePriceKobo }
            }
        }
    }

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
                Text("Explore Kano", style = MaterialTheme.typography.headlineMedium, color = SipNavy)
                Text("Search shops, drinks, shawarma & snacks", style = MaterialTheme.typography.labelSmall, color = SipSlateMuted)
            }
            CartBadgeIconButton(uiState.cartSummary.itemCount, onOpenCart)
        }

        OutlinedTextField(
            value = filters.query,
            onValueChange = onQueryChange,
            placeholder = { Text("Search iced latte, slush, Jay Sip...") },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = SipSlateMuted) },
            trailingIcon = {
                if (filters.query.isNotEmpty()) {
                    IconButton(onClick = { onQueryChange("") }) {
                        Icon(Icons.Filled.Close, contentDescription = "Clear search")
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = SipWhite,
                unfocusedContainerColor = SipWhite,
                focusedBorderColor = SipTeal,
                unfocusedBorderColor = SipBorder
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .testTag("explore_search_input")
        )

        Spacer(Modifier.height(10.dp))

        // Category chips
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                FilterChip(
                    selected = filters.selectedCategoryId == null,
                    onClick = { onSelectCategory(null) },
                    label = { Text("All") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = SipNavy,
                        selectedLabelColor = SipWhite
                    )
                )
            }
            items(uiState.categories, key = { it.id }) { cat ->
                FilterChip(
                    selected = filters.selectedCategoryId == cat.id,
                    onClick = { onSelectCategory(cat.id) },
                    label = { Text(cat.name) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = SipTeal,
                        selectedLabelColor = SipWhite
                    ),
                    modifier = Modifier.testTag("explore_cat_${cat.id}")
                )
            }
        }

        // Secondary filter & sort row
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                FilterChip(
                    selected = filters.openOnly,
                    onClick = onToggleOpenOnly,
                    label = { Text("Open now") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = SipTealContainer,
                        selectedLabelColor = SipNavy
                    )
                )
            }
            item {
                FilterChip(
                    selected = filters.deliveryOnly,
                    onClick = onToggleDeliveryOnly,
                    label = { Text("Delivery") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = SipTealContainer,
                        selectedLabelColor = SipNavy
                    )
                )
            }
            item {
                val under2500 = filters.maxPriceKobo == 250000L
                FilterChip(
                    selected = under2500,
                    onClick = { onSelectMaxPrice(if (under2500) null else 250000L) },
                    label = { Text("≤ ₦2,500") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = SipTealContainer,
                        selectedLabelColor = SipNavy
                    )
                )
            }
            items(ExploreSort.entries) { sort ->
                FilterChip(
                    selected = filters.sortBy == sort,
                    onClick = { onSelectSort(sort) },
                    label = { Text(sort.label) },
                    border = BorderStroke(1.dp, if (filters.sortBy == sort) SipTeal else SipBorder)
                )
            }
        }

        val hasActiveFilter = query.isNotEmpty() || filters.selectedCategoryId != null ||
            filters.openOnly || filters.deliveryOnly || filters.maxPriceKobo != null

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (filteredMerchants.isEmpty() && filteredProducts.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Filled.SearchOff,
                        title = "No matches found",
                        message = "Try adjusting your search terms, price cap, or shop status filters.",
                        actionLabel = "Reset Filters",
                        onAction = onResetFilters
                    )
                }
            } else {
                if (filteredMerchants.isNotEmpty()) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Shops (${filteredMerchants.size})",
                                style = MaterialTheme.typography.titleMedium,
                                color = SipNavy
                            )
                            if (hasActiveFilter) {
                                TextButton(onClick = onResetFilters) {
                                    Text("Clear all", color = SipTeal)
                                }
                            }
                        }
                    }
                    items(filteredMerchants, key = { "em_${it.id}" }) { merchant ->
                        MerchantCard(
                            merchant = merchant,
                            isFavorite = merchant.id in uiState.favoriteMerchantIds,
                            onClick = { onOpenMerchant(merchant.id) },
                            onToggleFavorite = { onToggleFavoriteMerchant(merchant.id) }
                        )
                    }
                }

                if (filteredProducts.isNotEmpty()) {
                    item {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Menu Items (${filteredProducts.size})",
                            style = MaterialTheme.typography.titleMedium,
                            color = SipNavy
                        )
                    }
                    items(filteredProducts, key = { "ep_${it.id}" }) { product ->
                        ProductListRowCard(
                            product = product,
                            isFavorite = product.id in uiState.favoriteProductIds,
                            onClick = { onOpenProduct(product.id) },
                            onQuickAdd = { onQuickAddProduct(product) }
                        )
                    }
                }
            }
        }
    }
}
