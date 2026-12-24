package com.example

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.view.View
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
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
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.example.data.repository.DemoCatalog
import com.example.domain.model.CartItem
import com.example.domain.model.CartSummary
import com.example.domain.model.FulfilmentType
import com.example.domain.model.LoyaltyTransaction
import com.example.domain.model.Order
import com.example.domain.model.OrderItem
import com.example.domain.model.OrderStatus
import com.example.domain.model.PaymentMethod
import com.example.domain.model.PaymentStatus
import com.example.domain.model.SelectedCustomization
import com.example.domain.model.UserProfile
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
import com.example.ui.theme.SipCream
import com.example.ui.theme.SipNavy
import com.example.ui.theme.SipPortTheme
import com.example.ui.theme.SipSlateMuted
import com.example.ui.theme.SipTeal
import com.example.ui.theme.SipTealContainer
import com.example.ui.theme.SipWhite
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.io.FileOutputStream

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = "w412dp-h915dp-xhdpi")
class SipPortScreenshotTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private fun outputDir(): File {
        val cwd = File(System.getProperty("user.dir") ?: ".")
        val projectRoot = if (cwd.name == "app") cwd.parentFile ?: cwd else cwd
        return File(projectRoot, "screenshots").apply { mkdirs() }
    }

    private fun sampleState(): SipPortUiState {
        val now = 1_766_500_000_000L
        val cartItems = listOf(
            CartItem(
                localId = "c1",
                productId = "p-js-1",
                merchantId = "jay-sip",
                merchantName = "Jay Sip",
                productName = "Iced Caramel Latte",
                imageKey = "prod_coffee",
                basePriceKobo = 300000L,
                quantity = 1,
                selections = listOf(
                    SelectedCustomization("size", "Cup Size", "sz_lrg", "Large (16oz)", 60000L),
                    SelectedCustomization("temp", "Temperature", "tmp_iced", "Iced", 0L),
                    SelectedCustomization("milk", "Milk Preference", "mlk_oat", "Oat Milk", 40000L)
                ),
                specialInstructions = "Light ice please"
            ),
            CartItem(
                localId = "c2",
                productId = "p-js-2",
                merchantId = "jay-sip",
                merchantName = "Jay Sip",
                productName = "Citrus Passion Slush",
                imageKey = "prod_slush",
                basePriceKobo = 220000L,
                quantity = 1,
                selections = listOf(
                    SelectedCustomization("size", "Cup Size", "sz_reg", "Regular (12oz)", 0L)
                ),
                specialInstructions = ""
            )
        )
        val cartSummary = CartSummary(
            items = cartItems,
            merchantId = "jay-sip",
            merchantName = "Jay Sip",
            subtotalKobo = 620000L,
            discountKobo = 62000L,
            deliveryFeeKobo = 70000L,
            serviceFeeKobo = 15000L,
            totalKobo = 643000L,
            appliedPromoCode = "SIPKANO"
        )
        val activeOrder = Order(
            id = "ord-demo-active",
            reference = "SP-2026-4812",
            idempotencyKey = "k1",
            merchantId = "jay-sip",
            merchantName = "Jay Sip",
            branchName = "Jay Sip — Tarauni Flagship",
            fulfilmentType = FulfilmentType.DELIVERY,
            stationLabel = null,
            deliveryAddress = "18 Race Course Road, Nassarawa GRA, Kano",
            fulfilmentTime = "ASAP (20–30 min)",
            status = OrderStatus.PREPARING,
            paymentMethod = PaymentMethod.PAYSTACK_SANDBOX,
            paymentStatus = PaymentStatus.VERIFIED,
            paymentReference = "PSK-SBX-88412KNO",
            subtotalKobo = 580000L,
            discountKobo = 58000L,
            deliveryFeeKobo = 70000L,
            serviceFeeKobo = 15000L,
            totalKobo = 607000L,
            loyaltyPointsAwarded = 60,
            loyaltyCredited = false,
            estimatedMinutes = "14 min",
            createdAtMillis = now - 8 * 60_000L,
            items = listOf(
                OrderItem("p-js-1", "Iced Caramel Latte", "prod_coffee", 1, 360000L, 360000L, "Large (16oz) • Iced • Full Cream Milk"),
                OrderItem("p-js-2", "Citrus Passion Slush", "prod_slush", 1, 220000L, 220000L, "Regular (12oz)")
            )
        )
        val pastOrder = Order(
            id = "ord-demo-completed",
            reference = "SP-2026-4703",
            idempotencyKey = "k2",
            merchantId = "jay-shawarma",
            merchantName = "Jay Shawarma",
            branchName = "Jay Shawarma — Ahmadu Bello Way",
            fulfilmentType = FulfilmentType.PICKUP,
            stationLabel = null,
            deliveryAddress = null,
            fulfilmentTime = "Picked up at 2:15 PM",
            status = OrderStatus.COMPLETED,
            paymentMethod = PaymentMethod.FLUTTERWAVE_SANDBOX,
            paymentStatus = PaymentStatus.VERIFIED,
            paymentReference = "FLW-SBX-55091KNO",
            subtotalKobo = 780000L,
            discountKobo = 0L,
            deliveryFeeKobo = 0L,
            serviceFeeKobo = 15000L,
            totalKobo = 795000L,
            loyaltyPointsAwarded = 79,
            loyaltyCredited = true,
            estimatedMinutes = "Completed",
            createdAtMillis = now - 26 * 3_600_000L,
            items = listOf(
                OrderItem("p-jw-1", "Classic Chicken Shawarma", "shawarma_feast", 2, 320000L, 640000L, "Regular Wrap • Medium Pepper"),
                OrderItem("p-jw-4", "Fresh Lime Mint Cooler", "prod_iced_tea", 1, 140000L, 140000L, "Regular (12oz)")
            )
        )
        return SipPortUiState(
            isReady = true,
            hasCompletedOnboarding = true,
            user = UserProfile("Amina Yusuf", "+234 803 451 2098", "amina.yusuf@sipport.demo", true, true, "SIP-AMINA24"),
            selectedAreaLabel = "Nassarawa GRA, Kano",
            categories = DemoCatalog.categories,
            merchants = DemoCatalog.merchants,
            products = DemoCatalog.products,
            cartItems = cartItems,
            cartSummary = cartSummary,
            orders = listOf(activeOrder, pastOrder),
            favoriteMerchantIds = setOf("jay-sip", "jay-shawarma"),
            favoriteProductIds = setOf("p-js-1", "p-jw-1", "p-fb-1"),
            addresses = DemoCatalog.defaultAddresses,
            loyaltyTransactions = listOf(
                LoyaltyTransaction("lx-4", "Order completed — Jay Shawarma", "SP-2026-4703", 79, now - 26 * 3_600_000L),
                LoyaltyTransaction("lx-3", "Order completed — Coffee House", "SP-2026-4619", 33, now - 72 * 3_600_000L),
                LoyaltyTransaction("lx-2", "Referral: Ibrahim Sadiq", null, 100, now - 6 * 86_400_000L),
                LoyaltyTransaction("lx-1", "Welcome bonus", null, 200, now - 10 * 86_400_000L)
            ),
            loyaltyBalance = 412,
            loyaltyEarnedTotal = 412,
            loyaltyRedeemedTotal = 0
        )
    }

    private fun capture(filename: String, content: @Composable () -> Unit) {
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            SipPortTheme { content() }
        }
        composeRule.mainClock.advanceTimeBy(150)
        composeRule.waitForIdle()

        val decorView = composeRule.activity.window.decorView
        val width = 824
        val height = 1830
        composeRule.runOnUiThread {
            val widthSpec = View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY)
            val heightSpec = View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY)
            decorView.measure(widthSpec, heightSpec)
            decorView.layout(0, 0, width, height)
        }
        composeRule.waitForIdle()

        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(Color.parseColor("#F7F4ED"))
        composeRule.runOnUiThread {
            decorView.draw(canvas)
        }
        val outFile = File(outputDir(), filename)
        FileOutputStream(outFile).use { fos ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, fos)
        }
        bitmap.recycle()
        assertTrue("Screenshot $filename should exist and be non-empty", outFile.exists() && outFile.length() > 5_000)
    }

    private data class NavTab(val label: String, val selected: ImageVector, val unselected: ImageVector)

    @Composable
    private fun TabShell(activeIndex: Int, content: @Composable () -> Unit) {
        val tabs = listOf(
            NavTab("Home", Icons.Filled.Home, Icons.Outlined.Home),
            NavTab("Explore", Icons.Filled.Explore, Icons.Outlined.Explore),
            NavTab("Orders", Icons.Filled.ReceiptLong, Icons.Outlined.ReceiptLong),
            NavTab("Favourites", Icons.Filled.Favorite, Icons.Outlined.FavoriteBorder),
            NavTab("Profile", Icons.Filled.Person, Icons.Outlined.PersonOutline)
        )
        Scaffold(
            containerColor = SipCream,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                NavigationBar(containerColor = SipWhite) {
                    tabs.forEachIndexed { idx, tab ->
                        val isSel = idx == activeIndex
                        NavigationBarItem(
                            selected = isSel,
                            onClick = {},
                            icon = { Icon(if (isSel) tab.selected else tab.unselected, contentDescription = tab.label) },
                            label = { Text(tab.label) },
                            colors = NavigationBarItemDefaults.colors(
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
        ) { inner ->
            Box(modifier = Modifier.fillMaxSize().padding(inner)) { content() }
        }
    }

    @Test fun shot_01_splash() = capture("01_splash.jpg") { SplashScreen {} }
    @Test fun shot_02_onboarding() = capture("02_onboarding.jpg") { OnboardingScreen({}, {}, {}) }
    @Test fun shot_03_location_setup() = capture("03_location_setup.jpg") {
        LocationSetupScreen(sampleState().selectedAreaLabel, {}, {}, {})
    }
    @Test fun shot_04_auth_login() = capture("04_auth_login.jpg") {
        AuthScreen({}, { _, _ -> true }, { _, _, _, _, _ -> true }, { true }, {})
    }
    @Test fun shot_05_home() {
        val state = sampleState()
        capture("05_home.jpg") { TabShell(0) { HomeScreen(state, {}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {}) } }
    }
    @Test fun shot_06_explore() {
        val state = sampleState()
        capture("06_explore.jpg") { TabShell(1) { ExploreScreen(state, {}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {}) } }
    }
    @Test fun shot_07_merchant_storefront() {
        val state = sampleState()
        capture("07_merchant_storefront.jpg") { MerchantStorefrontScreen("jay-sip", state, {}, {}, {}, {}, {}, {}, {}) }
    }
    @Test fun shot_08_product_detail() {
        val latte = sampleState().products.first { it.id == "p-js-1" }
        capture("08_product_detail.jpg") { ProductDetailScreen(latte, true, {}, {}, { _, _, _ -> }) }
    }
    @Test fun shot_09_cart() {
        val state = sampleState()
        capture("09_cart.jpg") { CartScreen(state, {}, {}, { _, _ -> }, {}, {}, {}, {}, {}, {}) }
    }
    @Test fun shot_10_checkout() {
        val state = sampleState()
        capture("10_checkout.jpg") { CheckoutScreen(state, {}, {}, {}, { _, _, _, _, _ -> }) }
    }
    @Test fun shot_11_payment_sandbox() {
        val order = sampleState().orders.first()
        capture("11_payment_sandbox.jpg") { PaymentSandboxScreen(order, {}, {}, {}) }
    }
    @Test fun shot_12_orders() {
        val state = sampleState()
        capture("12_orders.jpg") { TabShell(2) { OrdersScreen(state, {}, {}, {}, {}) } }
    }
    @Test fun shot_13_order_detail() {
        val order = sampleState().orders.first()
        capture("13_order_detail.jpg") { OrderDetailScreen(order, {}, {}, {}, {}) }
    }
    @Test fun shot_14_qr_scanner() = capture("14_qr_scanner.jpg") { QrScannerScreen(null, {}, {}, {}) }
    @Test fun shot_15_favourites() {
        val state = sampleState()
        capture("15_favourites.jpg") { TabShell(3) { FavouritesScreen(state, {}, {}, {}, {}, {}, {}) } }
    }
    @Test fun shot_16_profile() {
        val state = sampleState()
        capture("16_profile.jpg") { TabShell(4) { ProfileScreen(state, {}, {}, {}, {}, {}, {}, { _, _, _ -> }, { _, _ -> }, {}, {}, {}) } }
    }
    @Test fun shot_17_rewards() {
        val state = sampleState()
        capture("17_rewards.jpg") { RewardsScreen(state, {}, { _, _, _ -> }) }
    }
    @Test fun shot_18_addresses() {
        val state = sampleState()
        capture("18_addresses.jpg") { AddressesScreen(state, {}, { _, _, _, _, _ -> }, {}, {}) }
    }
}
