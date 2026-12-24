package com.example.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.navArgument
import com.example.ui.screens.AddressesScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CartScreen
import com.example.ui.screens.CheckoutScreen
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.FavouritesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LocationSetupScreen
import com.example.ui.screens.MerchantStorefrontScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.OrderDetailScreen
import com.example.ui.screens.OrdersScreen
import com.example.ui.screens.PaymentSandboxScreen
import com.example.ui.screens.ProductDetailScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.QrScannerScreen
import com.example.ui.screens.RewardsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.state.SipPortUiState
import com.example.ui.state.SipPortViewModel
import com.example.ui.theme.SipCream
import com.example.ui.theme.SipNavy
import com.example.ui.theme.SipSlateMuted
import com.example.ui.theme.SipTeal
import com.example.ui.theme.SipTealContainer
import com.example.ui.theme.SipWhite

object SipPortRoutes {
    const val SPLASH = "splash"
    const val ONBOARDING = "onboarding"
    const val LOCATION = "location"
    const val AUTH = "auth"

    const val HOME = "home"
    const val EXPLORE = "explore"
    const val ORDERS = "orders"
    const val FAVOURITES = "favourites"
    const val PROFILE = "profile"

    const val MERCHANT = "merchant/{merchantId}"
    const val PRODUCT = "product/{productId}"
    const val CART = "cart"
    const val CHECKOUT = "checkout"
    const val PAYMENT = "payment/{orderId}"
    const val ORDER_DETAIL = "order/{orderId}"
    const val QR_SCANNER = "qr_scanner"
    const val REWARDS = "rewards"
    const val ADDRESSES = "addresses"

    fun merchant(id: String) = "merchant/$id"
    fun product(id: String) = "product/$id"
    fun payment(orderId: String) = "payment/$orderId"
    fun orderDetail(orderId: String) = "order/$orderId"
}

private data class BottomNavDest(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val topLevelDestinations = listOf(
    BottomNavDest(SipPortRoutes.HOME, "Home", Icons.Filled.Home, Icons.Outlined.Home),
    BottomNavDest(SipPortRoutes.EXPLORE, "Explore", Icons.Filled.Explore, Icons.Outlined.Explore),
    BottomNavDest(SipPortRoutes.ORDERS, "Orders", Icons.Filled.ReceiptLong, Icons.Outlined.ReceiptLong),
    BottomNavDest(SipPortRoutes.FAVOURITES, "Favourites", Icons.Filled.Favorite, Icons.Outlined.FavoriteBorder),
    BottomNavDest(SipPortRoutes.PROFILE, "Profile", Icons.Filled.Person, Icons.Outlined.PersonOutline)
)

@Composable
fun SipPortAppShell(
    navController: NavHostController,
    uiState: SipPortUiState,
    viewModel: SipPortViewModel,
    snackbarHostState: SnackbarHostState,
    onOpenLocationPicker: () -> Unit
) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showTopLevelNav = currentRoute in topLevelDestinations.map { it.route }

    val navigateTab: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp && showTopLevelNav

        Scaffold(
            containerColor = SipCream,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (showTopLevelNav && !useRail) {
                    NavigationBar(
                        containerColor = SipWhite,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        topLevelDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTab(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = SipTeal,
                                    selectedTextColor = SipNavy,
                                    indicatorColor = SipTealContainer,
                                    unselectedIconColor = SipSlateMuted,
                                    unselectedTextColor = SipSlateMuted
                                ),
                                modifier = Modifier.testTag("nav_${dest.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(containerColor = SipWhite) {
                        topLevelDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTab(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = SipTeal,
                                    selectedTextColor = SipNavy,
                                    indicatorColor = SipTealContainer,
                                    unselectedIconColor = SipSlateMuted,
                                    unselectedTextColor = SipSlateMuted
                                )
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.weight(1f).fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = SipPortRoutes.SPLASH,
                        modifier = Modifier.fillMaxSize().widthIn(max = 720.dp)
                    ) {
                        composable(SipPortRoutes.SPLASH) {
                            SplashScreen(
                                onFinished = {
                                    val target = if (uiState.hasCompletedOnboarding) SipPortRoutes.HOME else SipPortRoutes.ONBOARDING
                                    navController.navigate(target) {
                                        popUpTo(SipPortRoutes.SPLASH) { inclusive = true }
                                    }
                                }
                            )
                        }

                        composable(SipPortRoutes.ONBOARDING) {
                            OnboardingScreen(
                                onExploreAsGuest = {
                                    viewModel.completeOnboarding()
                                    navController.navigate(SipPortRoutes.HOME) {
                                        popUpTo(SipPortRoutes.ONBOARDING) { inclusive = true }
                                    }
                                },
                                onSignIn = {
                                    viewModel.completeOnboarding()
                                    navController.navigate(SipPortRoutes.HOME) {
                                        popUpTo(SipPortRoutes.ONBOARDING) { inclusive = true }
                                    }
                                    navController.navigate(SipPortRoutes.AUTH)
                                },
                                onSetupLocation = { navController.navigate(SipPortRoutes.LOCATION) }
                            )
                        }

                        composable(SipPortRoutes.LOCATION) {
                            LocationSetupScreen(
                                selectedArea = uiState.selectedAreaLabel,
                                onSelectArea = viewModel::selectArea,
                                onContinue = {
                                    viewModel.completeOnboarding()
                                    navController.navigate(SipPortRoutes.HOME) {
                                        popUpTo(SipPortRoutes.ONBOARDING) { inclusive = true }
                                    }
                                },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(SipPortRoutes.AUTH) {
                            AuthScreen(
                                onBack = { navController.popBackStack() },
                                onLogin = viewModel::signInDemo,
                                onRegister = viewModel::registerAccount,
                                onVerifyOtp = viewModel::verifyPhoneOtp,
                                onGuestContinue = { navController.popBackStack() }
                            )
                        }

                        composable(SipPortRoutes.HOME) {
                            HomeScreen(
                                uiState = uiState,
                                onOpenLocationPicker = onOpenLocationPicker,
                                onOpenSearch = { navigateTab(SipPortRoutes.EXPLORE) },
                                onOpenCart = { navController.navigate(SipPortRoutes.CART) },
                                onOpenQrScanner = { navController.navigate(SipPortRoutes.QR_SCANNER) },
                                onSelectCategory = { catId ->
                                    viewModel.selectExploreCategory(catId)
                                    navigateTab(SipPortRoutes.EXPLORE)
                                },
                                onOpenMerchant = { id -> navController.navigate(SipPortRoutes.merchant(id)) },
                                onOpenProduct = { id -> navController.navigate(SipPortRoutes.product(id)) },
                                onQuickAddProduct = { p ->
                                    val defaults = p.customizationGroups.flatMap { g ->
                                        g.options.filter { it.isDefault }.map {
                                            com.example.domain.model.SelectedCustomization(g.id, g.name, it.id, it.label, it.priceDeltaKobo)
                                        }
                                    }
                                    viewModel.addToCart(p, 1, defaults, "")
                                },
                                onToggleFavoriteMerchant = viewModel::toggleFavoriteMerchant,
                                onToggleFavoriteProduct = viewModel::toggleFavoriteProduct,
                                onOpenOrderDetail = { id -> navController.navigate(SipPortRoutes.orderDetail(id)) },
                                onReorder = { order ->
                                    viewModel.reorder(order)
                                    navController.navigate(SipPortRoutes.CART)
                                },
                                onApplyBannerPromo = viewModel::applyPromoCode,
                                onViewAllExplore = { navigateTab(SipPortRoutes.EXPLORE) }
                            )
                        }

                        composable(SipPortRoutes.EXPLORE) {
                            ExploreScreen(
                                uiState = uiState,
                                onQueryChange = viewModel::updateExploreQuery,
                                onSelectCategory = viewModel::selectExploreCategory,
                                onSelectSort = viewModel::setExploreSort,
                                onSelectMaxPrice = viewModel::setExploreMaxPrice,
                                onToggleOpenOnly = viewModel::toggleExploreOpenOnly,
                                onToggleDeliveryOnly = viewModel::toggleExploreDeliveryOnly,
                                onResetFilters = viewModel::resetExploreFilters,
                                onOpenCart = { navController.navigate(SipPortRoutes.CART) },
                                onOpenMerchant = { id -> navController.navigate(SipPortRoutes.merchant(id)) },
                                onOpenProduct = { id -> navController.navigate(SipPortRoutes.product(id)) },
                                onQuickAddProduct = { p ->
                                    val defaults = p.customizationGroups.flatMap { g ->
                                        g.options.filter { it.isDefault }.map {
                                            com.example.domain.model.SelectedCustomization(g.id, g.name, it.id, it.label, it.priceDeltaKobo)
                                        }
                                    }
                                    viewModel.addToCart(p, 1, defaults, "")
                                },
                                onToggleFavoriteMerchant = viewModel::toggleFavoriteMerchant
                            )
                        }

                        composable(SipPortRoutes.ORDERS) {
                            OrdersScreen(
                                uiState = uiState,
                                onOpenCart = { navController.navigate(SipPortRoutes.CART) },
                                onExplore = { navigateTab(SipPortRoutes.EXPLORE) },
                                onOpenOrderDetail = { id -> navController.navigate(SipPortRoutes.orderDetail(id)) },
                                onReorder = { order ->
                                    viewModel.reorder(order)
                                    navController.navigate(SipPortRoutes.CART)
                                }
                            )
                        }

                        composable(SipPortRoutes.FAVOURITES) {
                            FavouritesScreen(
                                uiState = uiState,
                                onOpenCart = { navController.navigate(SipPortRoutes.CART) },
                                onExplore = { navigateTab(SipPortRoutes.EXPLORE) },
                                onOpenMerchant = { id -> navController.navigate(SipPortRoutes.merchant(id)) },
                                onOpenProduct = { id -> navController.navigate(SipPortRoutes.product(id)) },
                                onQuickAddProduct = { p ->
                                    val defaults = p.customizationGroups.flatMap { g ->
                                        g.options.filter { it.isDefault }.map {
                                            com.example.domain.model.SelectedCustomization(g.id, g.name, it.id, it.label, it.priceDeltaKobo)
                                        }
                                    }
                                    viewModel.addToCart(p, 1, defaults, "")
                                },
                                onToggleFavoriteMerchant = viewModel::toggleFavoriteMerchant
                            )
                        }

                        composable(SipPortRoutes.PROFILE) {
                            ProfileScreen(
                                uiState = uiState,
                                onOpenCart = { navController.navigate(SipPortRoutes.CART) },
                                onOpenAuth = { navController.navigate(SipPortRoutes.AUTH) },
                                onOpenRewards = { navController.navigate(SipPortRoutes.REWARDS) },
                                onOpenAddresses = { navController.navigate(SipPortRoutes.ADDRESSES) },
                                onOpenOrders = { navigateTab(SipPortRoutes.ORDERS) },
                                onOpenFavourites = { navigateTab(SipPortRoutes.FAVOURITES) },
                                onUpdateProfile = viewModel::updateProfile,
                                onUpdateNotifications = viewModel::updateNotificationPrefs,
                                onUpdatePreferredPayment = viewModel::updatePreferredPayment,
                                onSignOut = viewModel::signOut,
                                onDeleteAccount = viewModel::deleteAccountData
                            )
                        }

                        composable(
                            route = SipPortRoutes.MERCHANT,
                            arguments = listOf(navArgument("merchantId") { type = NavType.StringType })
                        ) { entry ->
                            val merchantId = entry.arguments?.getString("merchantId") ?: "jay-sip"
                            MerchantStorefrontScreen(
                                merchantId = merchantId,
                                uiState = uiState,
                                onBack = { navController.popBackStack() },
                                onOpenCart = { navController.navigate(SipPortRoutes.CART) },
                                onOpenProduct = { id -> navController.navigate(SipPortRoutes.product(id)) },
                                onQuickAddProduct = { p ->
                                    val defaults = p.customizationGroups.flatMap { g ->
                                        g.options.filter { it.isDefault }.map {
                                            com.example.domain.model.SelectedCustomization(g.id, g.name, it.id, it.label, it.priceDeltaKobo)
                                        }
                                    }
                                    viewModel.addToCart(p, 1, defaults, "")
                                },
                                onToggleFavoriteMerchant = { viewModel.toggleFavoriteMerchant(merchantId) },
                                onToggleFavoriteProduct = viewModel::toggleFavoriteProduct,
                                onClearQrSession = viewModel::clearQrSession
                            )
                        }

                        composable(
                            route = SipPortRoutes.PRODUCT,
                            arguments = listOf(navArgument("productId") { type = NavType.StringType })
                        ) { entry ->
                            val prodId = entry.arguments?.getString("productId")
                            val product = uiState.products.find { it.id == prodId } ?: uiState.products.first()
                            ProductDetailScreen(
                                product = product,
                                isFavorite = product.id in uiState.favoriteProductIds,
                                onBack = { navController.popBackStack() },
                                onToggleFavorite = { viewModel.toggleFavoriteProduct(product.id) },
                                onAddToCart = { qty, selections, notes ->
                                    viewModel.addToCart(product, qty, selections, notes)
                                }
                            )
                        }

                        composable(SipPortRoutes.CART) {
                            CartScreen(
                                uiState = uiState,
                                onBack = { navController.popBackStack() },
                                onExplore = { navigateTab(SipPortRoutes.EXPLORE) },
                                onUpdateQuantity = viewModel::updateCartQuantity,
                                onRemoveItem = viewModel::removeCartItem,
                                onEditItemProduct = { prodId -> navController.navigate(SipPortRoutes.product(prodId)) },
                                onClearCart = viewModel::clearCart,
                                onApplyPromo = viewModel::applyPromoCode,
                                onRemovePromo = viewModel::removePromoCode,
                                onProceedToCheckout = { navController.navigate(SipPortRoutes.CHECKOUT) }
                            )
                        }

                        composable(SipPortRoutes.CHECKOUT) {
                            CheckoutScreen(
                                uiState = uiState,
                                onBack = { navController.popBackStack() },
                                onSelectFulfilment = viewModel::setFulfilmentType,
                                onManageAddresses = { navController.navigate(SipPortRoutes.ADDRESSES) },
                                onSubmitOrder = viewModel::submitOrder
                            )
                        }

                        composable(
                            route = SipPortRoutes.PAYMENT,
                            arguments = listOf(navArgument("orderId") { type = NavType.StringType })
                        ) { entry ->
                            val orderId = entry.arguments?.getString("orderId")
                            val order = uiState.orders.find { it.id == orderId } ?: uiState.orders.firstOrNull()
                            if (order != null) {
                                PaymentSandboxScreen(
                                    order = order,
                                    onSimulateOutcome = { status -> viewModel.completeSandboxPayment(order.id, status) },
                                    onViewOrder = {
                                        navController.navigate(SipPortRoutes.orderDetail(order.id)) {
                                            popUpTo(SipPortRoutes.HOME)
                                        }
                                    },
                                    onBackHome = {
                                        navController.navigate(SipPortRoutes.HOME) {
                                            popUpTo(SipPortRoutes.HOME) { inclusive = true }
                                        }
                                    }
                                )
                            }
                        }

                        composable(
                            route = SipPortRoutes.ORDER_DETAIL,
                            arguments = listOf(navArgument("orderId") { type = NavType.StringType })
                        ) { entry ->
                            val orderId = entry.arguments?.getString("orderId")
                            val order = uiState.orders.find { it.id == orderId } ?: uiState.orders.firstOrNull()
                            if (order != null) {
                                OrderDetailScreen(
                                    order = order,
                                    onBack = { navController.popBackStack() },
                                    onAdvanceStatus = { viewModel.advanceOrderStatus(order.id) },
                                    onCancelOrder = { viewModel.cancelOrder(order.id) },
                                    onReorder = {
                                        viewModel.reorder(order)
                                        navController.navigate(SipPortRoutes.CART)
                                    }
                                )
                            }
                        }

                        composable(SipPortRoutes.QR_SCANNER) {
                            QrScannerScreen(
                                lastQrResult = uiState.lastQrResult,
                                onBack = { navController.popBackStack() },
                                onScanCode = viewModel::processQrCode,
                                onClearError = viewModel::clearLastQrError
                            )
                        }

                        composable(SipPortRoutes.REWARDS) {
                            RewardsScreen(
                                uiState = uiState,
                                onBack = { navController.popBackStack() },
                                onRedeemReward = viewModel::redeemReward
                            )
                        }

                        composable(SipPortRoutes.ADDRESSES) {
                            AddressesScreen(
                                uiState = uiState,
                                onBack = { navController.popBackStack() },
                                onSaveAddress = viewModel::saveAddress,
                                onSetDefault = viewModel::setDefaultAddress,
                                onDeleteAddress = viewModel::deleteAddress
                            )
                        }
                    }
                }
            }
        }
    }
}
