package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeliveryDining
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.MoneyFormatter
import com.example.domain.model.Product
import com.example.ui.components.CartBadgeIconButton
import com.example.ui.components.DemoNoticeChip
import com.example.ui.components.MerchantLogoBadge
import com.example.ui.components.ProductHorizontalCard
import com.example.ui.components.ProductListRowCard
import com.example.ui.components.RatingPill
import com.example.ui.components.resolveSipPortDrawable
import com.example.ui.state.SipPortUiState
import com.example.ui.theme.SipBorder
import com.example.ui.theme.SipCream
import com.example.ui.theme.SipError
import com.example.ui.theme.SipNavy
import com.example.ui.theme.SipOrange
import com.example.ui.theme.SipOrangeContainer
import com.example.ui.theme.SipOrangeDark
import com.example.ui.theme.SipSlateMuted
import com.example.ui.theme.SipSuccess
import com.example.ui.theme.SipTeal
import com.example.ui.theme.SipTealContainer
import com.example.ui.theme.SipWhite

@Composable
fun MerchantStorefrontScreen(
    merchantId: String,
    uiState: SipPortUiState,
    onBack: () -> Unit,
    onOpenCart: () -> Unit,
    onOpenProduct: (String) -> Unit,
    onQuickAddProduct: (Product) -> Unit,
    onToggleFavoriteMerchant: () -> Unit,
    onToggleFavoriteProduct: (String) -> Unit,
    onClearQrSession: () -> Unit
) {
    val merchant = uiState.merchants.find { it.id == merchantId } ?: uiState.merchants.first()
    val allProducts = remember(merchant.id, uiState.products) {
        uiState.products.filter { it.merchantId == merchant.id }
    }
    var searchInShop by remember { mutableStateOf("") }
    var selectedCatId by remember { mutableStateOf<String?>(null) }
    val merchantCategories = remember(merchant.id, uiState.categories) {
        uiState.categories.filter { it.id in merchant.categories }
    }
    val featured = allProducts.filter { it.isPopular }
    val menuItems = remember(allProducts, searchInShop, selectedCatId) {
        val q = searchInShop.trim().lowercase()
        allProducts.filter { p ->
            (selectedCatId == null || p.categoryId == selectedCatId) &&
                (q.isEmpty() || p.name.lowercase().contains(q) || p.description.lowercase().contains(q))
        }
    }
    val isFavMerchant = merchant.id in uiState.favoriteMerchantIds
    val qrActiveForMerchant = uiState.activeQrSession?.isValid == true && uiState.activeQrSession.merchantId == merchant.id

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SipCream),
        contentPadding = PaddingValues(bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Cover Hero Header
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
            ) {
                Image(
                    painter = painterResource(resolveSipPortDrawable(merchant.coverImageKey)),
                    contentDescription = merchant.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Black.copy(alpha = 0.45f), Color.Black.copy(alpha = 0.65f))
                            )
                        )
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(shape = CircleShape, color = SipWhite.copy(alpha = 0.92f)) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back), tint = SipNavy)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(shape = CircleShape, color = SipWhite.copy(alpha = 0.92f)) {
                            IconButton(onClick = onToggleFavoriteMerchant) {
                                Icon(
                                    imageVector = if (isFavMerchant) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                    contentDescription = stringResource(R.string.cd_favorite),
                                    tint = if (isFavMerchant) SipError else SipNavy
                                )
                            }
                        }
                        Surface(shape = CircleShape, color = SipWhite.copy(alpha = 0.92f)) {
                            CartBadgeIconButton(uiState.cartSummary.itemCount, onOpenCart)
                        }
                    }
                }
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MerchantLogoBadge(merchant.logoInitials, merchant.brandAccentHex, Modifier.size(56.dp))
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(merchant.name, style = MaterialTheme.typography.headlineMedium, color = SipWhite)
                        Text(merchant.branch.name, style = MaterialTheme.typography.labelSmall, color = SipWhite.copy(alpha = 0.9f))
                    }
                }
            }
        }

        // Active In-Store QR Mode Banner
        if (qrActiveForMerchant) {
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = SipNavy
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.QrCodeScanner, contentDescription = null, tint = SipOrange)
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("In-Store QR Ordering Active", style = MaterialTheme.typography.titleSmall, color = SipWhite)
                            Text(
                                text = "Station: ${uiState.activeQrSession?.stationLabel ?: "Counter"} • Zero delivery fee",
                                style = MaterialTheme.typography.labelSmall,
                                color = SipWhite.copy(alpha = 0.85f)
                            )
                        }
                        IconButton(onClick = onClearQrSession) {
                            Icon(Icons.Filled.Close, contentDescription = "Exit QR mode", tint = SipWhite)
                        }
                    }
                }
            }
        }

        // Merchant Info Card
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(16.dp),
                color = SipWhite,
                border = BorderStroke(1.dp, SipBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            RatingPill(merchant.rating, merchant.reviewCount)
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = if (merchant.isOpen) SipTealContainer else SipOrangeContainer
                            ) {
                                Text(
                                    text = if (merchant.isOpen) "Open Now" else "Closed",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (merchant.isOpen) SipSuccess else SipOrangeDark,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                        if (merchant.isDemoPartner) DemoNoticeChip("Demo Partner")
                    }
                    Text(merchant.description, style = MaterialTheme.typography.bodyMedium, color = SipSlateMuted)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.LocationOn, contentDescription = null, tint = SipTeal, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(merchant.branch.address, style = MaterialTheme.typography.labelSmall, color = SipNavy)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Schedule, contentDescription = null, tint = SipTeal, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Hours: ${merchant.branch.openingHours} • Prep ${merchant.prepTimeMinutes}", style = MaterialTheme.typography.labelSmall, color = SipNavy)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.DeliveryDining, contentDescription = null, tint = SipNavy, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = if (merchant.deliveryAvailable) "Delivery ${MoneyFormatter.formatKobo(merchant.deliveryFeeKobo)}" else "No delivery",
                                style = MaterialTheme.typography.labelSmall,
                                color = SipNavy
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Storefront, contentDescription = null, tint = SipNavy, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Pickup ready", style = MaterialTheme.typography.labelSmall, color = SipNavy)
                        }
                    }
                }
            }
        }

        // Featured items
        if (featured.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Featured at ${merchant.name}",
                        style = MaterialTheme.typography.titleMedium,
                        color = SipNavy,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(featured, key = { "mf_${it.id}" }) { prod ->
                            ProductHorizontalCard(
                                product = prod,
                                isFavorite = prod.id in uiState.favoriteProductIds,
                                onClick = { onOpenProduct(prod.id) },
                                onToggleFavorite = { onToggleFavoriteProduct(prod.id) },
                                onQuickAdd = { onQuickAddProduct(prod) }
                            )
                        }
                    }
                }
            }
        }

        // Search inside shop + Category tabs
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = searchInShop,
                    onValueChange = { searchInShop = it },
                    placeholder = { Text("Search ${merchant.name} menu...") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = SipSlateMuted) },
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
                        .testTag("merchant_search_input")
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        FilterChip(
                            selected = selectedCatId == null,
                            onClick = { selectedCatId = null },
                            label = { Text("Full Menu") },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = SipNavy, selectedLabelColor = SipWhite)
                        )
                    }
                    items(merchantCategories, key = { it.id }) { cat ->
                        FilterChip(
                            selected = selectedCatId == cat.id,
                            onClick = { selectedCatId = if (selectedCatId == cat.id) null else cat.id },
                            label = { Text(cat.name) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = SipTeal, selectedLabelColor = SipWhite)
                        )
                    }
                }
            }
        }

        item {
            Text(
                text = "Menu (${menuItems.size})",
                style = MaterialTheme.typography.titleMedium,
                color = SipNavy,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
        items(menuItems, key = { "mm_${it.id}" }) { product ->
            ProductListRowCard(
                product = product,
                isFavorite = product.id in uiState.favoriteProductIds,
                onClick = { onOpenProduct(product.id) },
                onQuickAdd = { onQuickAddProduct(product) },
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
    }
}
