package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.repository.DemoCatalog
import com.example.domain.model.MoneyFormatter
import com.example.domain.model.Order
import com.example.domain.model.Product
import com.example.domain.model.PromoBanner
import com.example.ui.components.CartBadgeIconButton
import com.example.ui.components.MerchantCard
import com.example.ui.components.OrderStatusChip
import com.example.ui.components.ProductHorizontalCard
import com.example.ui.components.SectionHeaderRow
import com.example.ui.components.resolveSipPortDrawable
import com.example.ui.state.SipPortUiState
import com.example.ui.theme.SipBorder
import com.example.ui.theme.SipCharcoal
import com.example.ui.theme.SipCream
import com.example.ui.theme.SipNavy
import com.example.ui.theme.SipOrange
import com.example.ui.theme.SipSlateMuted
import com.example.ui.theme.SipTeal
import com.example.ui.theme.SipTealContainer
import com.example.ui.theme.SipWhite

@Composable
fun HomeScreen(
    uiState: SipPortUiState,
    onOpenLocationPicker: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenCart: () -> Unit,
    onOpenQrScanner: () -> Unit,
    onSelectCategory: (String) -> Unit,
    onOpenMerchant: (String) -> Unit,
    onOpenProduct: (String) -> Unit,
    onQuickAddProduct: (Product) -> Unit,
    onToggleFavoriteMerchant: (String) -> Unit,
    onToggleFavoriteProduct: (String) -> Unit,
    onOpenOrderDetail: (String) -> Unit,
    onReorder: (Order) -> Unit,
    onApplyBannerPromo: (String) -> Unit,
    onViewAllExplore: () -> Unit
) {
    val activeOrder = uiState.activeOrders.firstOrNull()
    val featuredMerchants = uiState.merchants.filter { it.isFeatured }
    val popularProducts = uiState.products.filter { it.isPopular }.sortedByDescending { it.popularityScore }
    val recommendedProducts = uiState.products.filter { it.isRecommended }.take(6)
    val recentOrder = uiState.pastOrders.firstOrNull()
    val greetingName = uiState.user.fullName.substringBefore(" ").ifBlank { "there" }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SipCream),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Brand Header + Location + Cart + QR
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 8.dp, top = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Good day, $greetingName",
                            style = MaterialTheme.typography.labelLarge,
                            color = SipTeal
                        )
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(onClick = onOpenLocationPicker)
                                .padding(vertical = 4.dp)
                                .testTag("home_location_selector"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.LocationOn,
                                contentDescription = stringResource(R.string.cd_location),
                                tint = SipNavy,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = uiState.selectedAreaLabel,
                                style = MaterialTheme.typography.titleSmall,
                                color = SipNavy,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Icon(
                                imageVector = Icons.Filled.KeyboardArrowDown,
                                contentDescription = null,
                                tint = SipNavy,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    IconButton(
                        onClick = onOpenQrScanner,
                        modifier = Modifier.testTag("home_qr_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.QrCodeScanner,
                            contentDescription = stringResource(R.string.cd_qr_scanner),
                            tint = SipNavy
                        )
                    }
                    CartBadgeIconButton(
                        count = uiState.cartSummary.itemCount,
                        onClick = onOpenCart
                    )
                }

                Spacer(Modifier.height(10.dp))
                // Search bar trigger
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(end = 8.dp)
                        .height(52.dp)
                        .clickable(onClick = onOpenSearch)
                        .testTag("home_search_bar"),
                    shape = RoundedCornerShape(12.dp),
                    color = SipWhite,
                    border = BorderStroke(1.dp, SipBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = stringResource(R.string.cd_search),
                            tint = SipSlateMuted
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "Search coffee, slush, shawarma or shops...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SipSlateMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Active Order Live Tracking Card
        if (activeOrder != null) {
            item {
                ActiveOrderBannerCard(
                    order = activeOrder,
                    onClick = { onOpenOrderDetail(activeOrder.id) },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }

        // Promo Banner Carousel
        item {
            val banners = DemoCatalog.promoBanners
            val pagerState = rememberPagerState(pageCount = { banners.size })
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                HorizontalPager(
                    state = pagerState,
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    pageSpacing = 12.dp
                ) { idx ->
                    val banner = banners[idx]
                    PromoCarouselCard(
                        banner = banner,
                        onClick = {
                            if (!banner.promoCode.isNullOrBlank()) {
                                onApplyBannerPromo(banner.promoCode)
                            }
                            if (banner.targetMerchantId != null) {
                                onOpenMerchant(banner.targetMerchantId)
                            } else {
                                onOpenQrScanner()
                            }
                        }
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    repeat(banners.size) { idx ->
                        val active = pagerState.currentPage == idx
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 3.dp)
                                .height(6.dp)
                                .width(if (active) 20.dp else 6.dp)
                                .clip(CircleShape)
                                .background(if (active) SipNavy else SipBorder)
                        )
                    }
                }
            }
        }

        // Product Categories
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeaderRow("Explore Categories", "See all", onViewAllExplore)
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(uiState.categories, key = { it.id }) { cat ->
                        Surface(
                            modifier = Modifier
                                .clickable { onSelectCategory(cat.id) }
                                .testTag("home_category_${cat.id}"),
                            shape = RoundedCornerShape(14.dp),
                            color = SipWhite,
                            border = BorderStroke(1.dp, SipBorder)
                        ) {
                            Column(
                                modifier = Modifier
                                    .width(86.dp)
                                    .padding(vertical = 10.dp, horizontal = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Image(
                                    painter = painterResource(resolveSipPortDrawable(cat.imageKey)),
                                    contentDescription = cat.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = cat.name,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SipNavy,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        // QR In-Store Ordering Quick Strip
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clickable(onClick = onOpenQrScanner)
                    .testTag("home_qr_banner"),
                shape = RoundedCornerShape(16.dp),
                color = SipNavy
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        modifier = Modifier.size(46.dp),
                        shape = RoundedCornerShape(12.dp),
                        color = SipTeal
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Filled.QrCodeScanner, contentDescription = null, tint = SipWhite)
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Ordering inside a shop?", style = MaterialTheme.typography.titleSmall, color = SipWhite)
                        Text(
                            "Scan a table or counter QR to pay without waiting in line",
                            style = MaterialTheme.typography.labelSmall,
                            color = SipWhite.copy(alpha = 0.78f)
                        )
                    }
                    Text("Scan", style = MaterialTheme.typography.labelLarge, color = SipOrange)
                }
            }
        }

        // Featured Merchants
        item {
            SectionHeaderRow("Featured Shops in Kano", "Explore", onViewAllExplore)
        }
        items(featuredMerchants, key = { it.id }) { merchant ->
            MerchantCard(
                merchant = merchant,
                isFavorite = merchant.id in uiState.favoriteMerchantIds,
                onClick = { onOpenMerchant(merchant.id) },
                onToggleFavorite = { onToggleFavoriteMerchant(merchant.id) },
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        // Popular Drinks
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeaderRow("Popular Sips & Bites")
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(popularProducts, key = { it.id }) { product ->
                        ProductHorizontalCard(
                            product = product,
                            isFavorite = product.id in uiState.favoriteProductIds,
                            onClick = { onOpenProduct(product.id) },
                            onToggleFavorite = { onToggleFavoriteProduct(product.id) },
                            onQuickAdd = { onQuickAddProduct(product) }
                        )
                    }
                }
            }
        }

        // Recommended For You
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeaderRow("Recommended for You")
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(recommendedProducts, key = { "rec_${it.id}" }) { product ->
                        ProductHorizontalCard(
                            product = product,
                            isFavorite = product.id in uiState.favoriteProductIds,
                            onClick = { onOpenProduct(product.id) },
                            onToggleFavorite = { onToggleFavoriteProduct(product.id) },
                            onQuickAdd = { onQuickAddProduct(product) }
                        )
                    }
                }
            }
        }

        // Recently Ordered Reorder Card
        if (recentOrder != null) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeaderRow("Order Again")
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = SipWhite),
                        border = BorderStroke(1.dp, SipBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                modifier = Modifier.size(48.dp),
                                shape = RoundedCornerShape(12.dp),
                                color = SipTealContainer
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Filled.LocalCafe, contentDescription = null, tint = SipTeal)
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(recentOrder.merchantName, style = MaterialTheme.typography.titleSmall, color = SipNavy)
                                Text(
                                    text = "${recentOrder.items.sumOf { it.quantity }} item(s) • ${MoneyFormatter.formatKobo(recentOrder.totalKobo)}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = SipSlateMuted
                                )
                            }
                            Button(
                                onClick = { onReorder(recentOrder) },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = SipTeal),
                                modifier = Modifier.testTag("home_reorder_button")
                            ) {
                                Icon(Icons.Filled.Replay, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Reorder")
                            }
                        }
                    }
                }
            }
        }

        // Nearby Shops (all remaining)
        item {
            SectionHeaderRow("More Shops Nearby", "All shops", onViewAllExplore)
        }
        items(uiState.merchants.filterNot { it.isFeatured }, key = { "nearby_${it.id}" }) { merchant ->
            MerchantCard(
                merchant = merchant,
                isFavorite = merchant.id in uiState.favoriteMerchantIds,
                onClick = { onOpenMerchant(merchant.id) },
                onToggleFavorite = { onToggleFavoriteMerchant(merchant.id) },
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        item {
            Text(
                text = "Demonstration listings shown for Kano pilot preview (e.g. Jay Sip, Jay Shawarma are prospective partners).",
                style = MaterialTheme.typography.labelSmall,
                color = SipSlateMuted,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
    }
}

@Composable
private fun ActiveOrderBannerCard(
    order: Order,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("home_active_order_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SipWhite),
        border = BorderStroke(1.5.dp, SipTeal)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Active Order • ${order.reference}",
                    style = MaterialTheme.typography.labelLarge,
                    color = SipTeal
                )
                OrderStatusChip(order.status)
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = order.merchantName,
                style = MaterialTheme.typography.titleMedium,
                color = SipNavy
            )
            Text(
                text = "${order.fulfilmentType.label} • Est. ${order.estimatedMinutes} • Tap to track live",
                style = MaterialTheme.typography.bodyMedium,
                color = SipSlateMuted
            )
        }
    }
}

@Composable
private fun PromoCarouselCard(
    banner: PromoBanner,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(164.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("promo_banner_${banner.id}")
    ) {
        Image(
            painter = painterResource(resolveSipPortDrawable(banner.imageKey)),
            contentDescription = banner.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        listOf(SipNavy.copy(alpha = 0.92f), SipNavy.copy(alpha = 0.58f), SipNavy.copy(alpha = 0.12f))
                    )
                )
        )
        Column(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(18.dp)
                .fillMaxWidth(0.76f)
        ) {
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = SipOrange
            ) {
                Text(
                    text = banner.badge,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = SipNavy,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = banner.title,
                style = MaterialTheme.typography.titleLarge,
                color = SipWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = banner.subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = SipWhite.copy(alpha = 0.9f),
                maxLines = 2
            )
            Spacer(Modifier.height(10.dp))
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = SipTeal
            ) {
                Text(
                    text = banner.ctaLabel,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = SipWhite,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }
    }
}
