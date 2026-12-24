package com.example.ui.state

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.StoredPrefs
import com.example.data.repository.AddToCartOutcome
import com.example.data.repository.DemoCatalog
import com.example.data.repository.SipPortRepository
import com.example.domain.model.Address
import com.example.domain.model.CartItem
import com.example.domain.model.CartSummary
import com.example.domain.model.Category
import com.example.domain.model.ExploreSort
import com.example.domain.model.FulfilmentType
import com.example.domain.model.LoyaltyTransaction
import com.example.domain.model.Merchant
import com.example.domain.model.MoneyFormatter
import com.example.domain.model.Order
import com.example.domain.model.OrderStatus
import com.example.domain.model.PaymentMethod
import com.example.domain.model.PaymentStatus
import com.example.domain.model.Product
import com.example.domain.model.QrScanResult
import com.example.domain.model.SelectedCustomization
import com.example.domain.model.UserProfile
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

data class PendingCartAddition(
    val product: Product,
    val quantity: Int,
    val selections: List<SelectedCustomization>,
    val specialInstructions: String,
    val currentMerchantName: String,
    val newMerchantName: String
)

data class ExploreFilterState(
    val query: String = "",
    val selectedCategoryId: String? = null,
    val maxPriceKobo: Long? = null,
    val sortBy: ExploreSort = ExploreSort.POPULAR,
    val openOnly: Boolean = false,
    val deliveryOnly: Boolean = false
)

data class SipPortUiState(
    val isReady: Boolean = false,
    val hasCompletedOnboarding: Boolean = false,
    val user: UserProfile = UserProfile("Amina Yusuf", "+234 803 451 2098", "amina.yusuf@sipport.demo", false, true, "SIP-AMINA24"),
    val selectedAreaLabel: String = "Nassarawa GRA, Kano",
    val categories: List<Category> = DemoCatalog.categories,
    val merchants: List<Merchant> = DemoCatalog.merchants,
    val products: List<Product> = DemoCatalog.products,
    val cartItems: List<CartItem> = emptyList(),
    val cartSummary: CartSummary = CartSummary(emptyList(), null, null, 0L, 0L, 0L, 0L, 0L, null),
    val checkoutFulfilmentType: FulfilmentType = FulfilmentType.DELIVERY,
    val activeQrSession: QrScanResult? = null,
    val pendingCartConflict: PendingCartAddition? = null,
    val orders: List<Order> = emptyList(),
    val favoriteMerchantIds: Set<String> = emptySet(),
    val favoriteProductIds: Set<String> = emptySet(),
    val addresses: List<Address> = emptyList(),
    val loyaltyTransactions: List<LoyaltyTransaction> = emptyList(),
    val loyaltyBalance: Int = 0,
    val loyaltyEarnedTotal: Int = 0,
    val loyaltyRedeemedTotal: Int = 0,
    val orderNotificationsEnabled: Boolean = true,
    val promoNotificationsEnabled: Boolean = true,
    val preferredPaymentMethod: PaymentMethod = PaymentMethod.PAYSTACK_SANDBOX,
    val exploreFilters: ExploreFilterState = ExploreFilterState(),
    val currentPaymentOrderId: String? = null,
    val lastQrResult: QrScanResult? = null
) {
    val activeOrders: List<Order>
        get() = orders.filter { it.status != OrderStatus.COMPLETED && it.status != OrderStatus.CANCELLED }

    val pastOrders: List<Order>
        get() = orders.filter { it.status == OrderStatus.COMPLETED || it.status == OrderStatus.CANCELLED }

    val defaultAddress: Address?
        get() = addresses.firstOrNull { it.isDefault } ?: addresses.firstOrNull()

    val membershipTier: String
        get() = when {
            loyaltyEarnedTotal >= 1000 -> "Platinum Sipper"
            loyaltyEarnedTotal >= 500 -> "Gold Sipper"
            loyaltyEarnedTotal >= 250 -> "Silver Sipper"
            else -> "Kano Explorer"
        }

    val nextTierThreshold: Int
        get() = when {
            loyaltyEarnedTotal >= 1000 -> 1500
            loyaltyEarnedTotal >= 500 -> 1000
            loyaltyEarnedTotal >= 250 -> 500
            else -> 250
        }
}

sealed interface SipPortEvent {
    data class ShowMessage(val message: String, val isError: Boolean = false) : SipPortEvent
    data class NavigateToPayment(val orderId: String) : SipPortEvent
    data class NavigateToMerchant(val merchantId: String, val fromQr: Boolean) : SipPortEvent
    data object NavigateBackAfterAuth : SipPortEvent
}

private data class LocalTransientState(
    val isReady: Boolean = false,
    val fulfilmentType: FulfilmentType = FulfilmentType.DELIVERY,
    val activeQrSession: QrScanResult? = null,
    val pendingConflict: PendingCartAddition? = null,
    val exploreFilters: ExploreFilterState = ExploreFilterState(),
    val currentPaymentOrderId: String? = null,
    val lastQrResult: QrScanResult? = null
)

class SipPortViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = SipPortRepository(application.applicationContext)

    private val transient = MutableStateFlow(LocalTransientState())
    private val _events = MutableSharedFlow<SipPortEvent>(extraBufferCapacity = 8)
    val events = _events.asSharedFlow()

    private val combinedData = combine(
        repository.prefsFlow,
        repository.cartItemsFlow,
        repository.ordersFlow,
        repository.favoriteMerchantIdsFlow,
        repository.favoriteProductIdsFlow
    ) { prefs, cart, orders, favMerchants, favProducts ->
        FiveTuple(prefs, cart, orders, favMerchants, favProducts)
    }

    val uiState: StateFlow<SipPortUiState> = combine(
        combinedData,
        repository.addressesFlow,
        repository.loyaltyTxFlow,
        transient
    ) { tuple, addresses, loyaltyTx, local ->
        val prefs = tuple.prefs
        val cart = tuple.cart
        val effectiveFulfilment = if (local.activeQrSession != null && local.activeQrSession.isValid &&
            cart.firstOrNull()?.merchantId == local.activeQrSession.merchantId
        ) {
            FulfilmentType.IN_STORE_QR
        } else {
            local.fulfilmentType
        }
        val cartSummary = repository.calculateCartSummary(cart, prefs.appliedPromoCode, effectiveFulfilment)
        val earned = loyaltyTx.filter { it.pointsDelta > 0 }.sumOf { it.pointsDelta }
        val redeemed = loyaltyTx.filter { it.pointsDelta < 0 }.sumOf { -it.pointsDelta }
        val balance = (earned - redeemed).coerceAtLeast(0)
        val paymentMethod = PaymentMethod.entries.find { it.id == prefs.preferredPaymentId }
            ?: PaymentMethod.PAYSTACK_SANDBOX

        SipPortUiState(
            isReady = local.isReady,
            hasCompletedOnboarding = prefs.hasCompletedOnboarding,
            user = UserProfile(
                fullName = prefs.fullName,
                phoneNumber = prefs.phoneNumber,
                email = prefs.email,
                isSignedIn = prefs.isSignedIn,
                isPhoneVerified = prefs.isPhoneVerified,
                referralCode = prefs.referralCode
            ),
            selectedAreaLabel = prefs.selectedAreaLabel,
            cartItems = cart,
            cartSummary = cartSummary,
            checkoutFulfilmentType = effectiveFulfilment,
            activeQrSession = local.activeQrSession,
            pendingCartConflict = local.pendingConflict,
            orders = tuple.orders,
            favoriteMerchantIds = tuple.favMerchants,
            favoriteProductIds = tuple.favProducts,
            addresses = addresses,
            loyaltyTransactions = loyaltyTx,
            loyaltyBalance = balance,
            loyaltyEarnedTotal = earned,
            loyaltyRedeemedTotal = redeemed,
            orderNotificationsEnabled = prefs.orderNotificationsEnabled,
            promoNotificationsEnabled = prefs.promoNotificationsEnabled,
            preferredPaymentMethod = paymentMethod,
            exploreFilters = local.exploreFilters,
            currentPaymentOrderId = local.currentPaymentOrderId,
            lastQrResult = local.lastQrResult
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SipPortUiState()
    )

    init {
        viewModelScope.launch {
            repository.seedDemoDataIfEmpty()
            transient.value = transient.value.copy(isReady = true)
        }
    }

    // --- Onboarding & Auth ---
    fun completeOnboarding() {
        viewModelScope.launch { repository.prefs.setOnboardingComplete(true) }
    }

    fun selectArea(areaLabel: String) {
        viewModelScope.launch {
            repository.prefs.setSelectedArea(areaLabel)
            _events.emit(SipPortEvent.ShowMessage("Location set to $areaLabel"))
        }
    }

    fun signInDemo(phoneOrEmail: String, password: String): Boolean {
        if (phoneOrEmail.isBlank() || password.length < 4) {
            _events.tryEmit(SipPortEvent.ShowMessage("Enter your phone/email and a valid password.", true))
            return false
        }
        viewModelScope.launch {
            val isEmail = phoneOrEmail.contains("@")
            repository.prefs.setOnboardingComplete(true)
            repository.prefs.setAuthSession(
                signedIn = true,
                fullName = uiState.value.user.fullName.ifBlank { "Amina Yusuf" },
                phone = if (!isEmail) MoneyFormatter.formatNigerianPhone(phoneOrEmail) else uiState.value.user.phoneNumber,
                email = if (isEmail) phoneOrEmail.trim() else uiState.value.user.email,
                verified = true
            )
            _events.emit(SipPortEvent.ShowMessage("Welcome back to SipPort!"))
            _events.emit(SipPortEvent.NavigateBackAfterAuth)
        }
        return true
    }

    fun registerAccount(fullName: String, phone: String, email: String, password: String, confirm: String): Boolean {
        return when {
            fullName.trim().length < 2 -> {
                _events.tryEmit(SipPortEvent.ShowMessage("Please enter your full name.", true))
                false
            }
            !MoneyFormatter.isValidNigerianPhone(phone) -> {
                _events.tryEmit(SipPortEvent.ShowMessage("Enter a valid Nigerian phone number (e.g. 0803 123 4567).", true))
                false
            }
            !email.contains("@") || !email.contains(".") -> {
                _events.tryEmit(SipPortEvent.ShowMessage("Please enter a valid email address.", true))
                false
            }
            password.length < 6 -> {
                _events.tryEmit(SipPortEvent.ShowMessage("Password must be at least 6 characters.", true))
                false
            }
            password != confirm -> {
                _events.tryEmit(SipPortEvent.ShowMessage("Passwords do not match.", true))
                false
            }
            else -> {
                viewModelScope.launch {
                    repository.prefs.setOnboardingComplete(true)
                    repository.prefs.setAuthSession(
                        signedIn = true,
                        fullName = fullName.trim(),
                        phone = MoneyFormatter.formatNigerianPhone(phone),
                        email = email.trim(),
                        verified = false
                    )
                }
                true
            }
        }
    }

    fun verifyPhoneOtp(otp: String): Boolean {
        if (otp.trim().length != 6) {
            _events.tryEmit(SipPortEvent.ShowMessage("Enter the 6-digit demo code (123456).", true))
            return false
        }
        viewModelScope.launch {
            val user = uiState.value.user
            repository.prefs.setAuthSession(true, user.fullName, user.phoneNumber, user.email, true)
            _events.emit(SipPortEvent.ShowMessage("Phone verified successfully."))
            _events.emit(SipPortEvent.NavigateBackAfterAuth)
        }
        return true
    }

    fun updateProfile(fullName: String, phone: String, email: String) {
        viewModelScope.launch {
            repository.prefs.updateProfile(
                fullName = fullName.trim().ifBlank { uiState.value.user.fullName },
                phone = MoneyFormatter.formatNigerianPhone(phone),
                email = email.trim()
            )
            _events.emit(SipPortEvent.ShowMessage("Profile updated"))
        }
    }

    fun signOut() {
        viewModelScope.launch {
            repository.prefs.setSignedOut()
            _events.emit(SipPortEvent.ShowMessage("Signed out safely"))
        }
    }

    fun deleteAccountData() {
        viewModelScope.launch {
            repository.deleteLocalAccountAndReset()
            transient.value = LocalTransientState(isReady = true)
            _events.emit(SipPortEvent.ShowMessage("Local account data reset for demo"))
        }
    }

    // --- Explore & Filters ---
    fun updateExploreQuery(q: String) {
        transient.value = transient.value.copy(exploreFilters = transient.value.exploreFilters.copy(query = q))
    }

    fun selectExploreCategory(categoryId: String?) {
        val current = transient.value.exploreFilters.selectedCategoryId
        val next = if (current == categoryId) null else categoryId
        transient.value = transient.value.copy(exploreFilters = transient.value.exploreFilters.copy(selectedCategoryId = next))
    }

    fun setExploreSort(sort: ExploreSort) {
        transient.value = transient.value.copy(exploreFilters = transient.value.exploreFilters.copy(sortBy = sort))
    }

    fun setExploreMaxPrice(maxKobo: Long?) {
        transient.value = transient.value.copy(exploreFilters = transient.value.exploreFilters.copy(maxPriceKobo = maxKobo))
    }

    fun toggleExploreOpenOnly() {
        val f = transient.value.exploreFilters
        transient.value = transient.value.copy(exploreFilters = f.copy(openOnly = !f.openOnly))
    }

    fun toggleExploreDeliveryOnly() {
        val f = transient.value.exploreFilters
        transient.value = transient.value.copy(exploreFilters = f.copy(deliveryOnly = !f.deliveryOnly))
    }

    fun resetExploreFilters() {
        transient.value = transient.value.copy(exploreFilters = ExploreFilterState())
    }

    // --- Cart ---
    fun addToCart(
        product: Product,
        quantity: Int,
        selections: List<SelectedCustomization>,
        specialInstructions: String
    ) {
        viewModelScope.launch {
            when (val res = repository.addToCart(product, quantity, selections, specialInstructions, false)) {
                AddToCartOutcome.Added -> {
                    _events.emit(SipPortEvent.ShowMessage("${product.name} added to cart"))
                }
                is AddToCartOutcome.MerchantConflict -> {
                    transient.value = transient.value.copy(
                        pendingConflict = PendingCartAddition(
                            product = product,
                            quantity = quantity,
                            selections = selections,
                            specialInstructions = specialInstructions,
                            currentMerchantName = res.currentMerchantName,
                            newMerchantName = res.newMerchantName
                        )
                    )
                }
            }
        }
    }

    fun resolveCartConflictReplace() {
        val pending = transient.value.pendingConflict ?: return
        viewModelScope.launch {
            repository.addToCart(
                pending.product, pending.quantity, pending.selections, pending.specialInstructions, true
            )
            transient.value = transient.value.copy(pendingConflict = null)
            _events.emit(SipPortEvent.ShowMessage("Cart switched to ${pending.newMerchantName}"))
        }
    }

    fun dismissCartConflict() {
        transient.value = transient.value.copy(pendingConflict = null)
    }

    fun updateCartQuantity(localId: String, qty: Int) {
        viewModelScope.launch { repository.updateCartItemQuantity(localId, qty) }
    }

    fun removeCartItem(localId: String) {
        viewModelScope.launch { repository.removeCartItem(localId) }
    }

    fun clearCart() {
        viewModelScope.launch {
            repository.clearCart()
            _events.emit(SipPortEvent.ShowMessage("Cart cleared"))
        }
    }

    fun applyPromoCode(rawCode: String) {
        viewModelScope.launch {
            val cleaned = rawCode.trim().uppercase()
            if (cleaned.isEmpty()) {
                repository.prefs.setAppliedPromo(null)
                return@launch
            }
            val found = DemoCatalog.promoCodes.find { it.code == cleaned }
            if (found == null) {
                _events.emit(SipPortEvent.ShowMessage("Promo code '$cleaned' is invalid.", true))
                return@launch
            }
            repository.prefs.setAppliedPromo(cleaned)
            val subtotal = uiState.value.cartSummary.subtotalKobo
            if (subtotal < found.minSubtotalKobo) {
                _events.emit(
                    SipPortEvent.ShowMessage(
                        "Saved ${found.code} — min spend ${MoneyFormatter.formatKobo(found.minSubtotalKobo)}.",
                        false
                    )
                )
            } else {
                _events.emit(SipPortEvent.ShowMessage("Promo code ${found.code} applied!"))
            }
        }
    }

    fun removePromoCode() {
        viewModelScope.launch { repository.prefs.setAppliedPromo(null) }
    }

    fun setFulfilmentType(type: FulfilmentType) {
        transient.value = transient.value.copy(fulfilmentType = type)
    }

    // --- Checkout & Payment Sandbox ---
    fun submitOrder(
        fulfilmentType: FulfilmentType,
        address: Address?,
        fulfilmentTime: String,
        paymentMethod: PaymentMethod,
        idempotencyKey: String = UUID.randomUUID().toString()
    ) {
        val state = uiState.value
        if (state.cartSummary.isEmpty) {
            _events.tryEmit(SipPortEvent.ShowMessage("Your cart is empty.", true))
            return
        }
        if (fulfilmentType == FulfilmentType.DELIVERY && address == null) {
            _events.tryEmit(SipPortEvent.ShowMessage("Please select or add a delivery address.", true))
            return
        }
        val summary = repository.calculateCartSummary(
            state.cartItems,
            state.cartSummary.appliedPromoCode,
            fulfilmentType
        )
        viewModelScope.launch {
            repository.prefs.setPreferredPayment(paymentMethod.id)
            val order = repository.createPendingOrder(
                idempotencyKey = idempotencyKey,
                summary = summary,
                fulfilmentType = fulfilmentType,
                stationLabel = state.activeQrSession?.stationLabel,
                deliveryAddress = address?.fullDisplay,
                fulfilmentTime = fulfilmentTime,
                paymentMethod = paymentMethod
            )
            transient.value = transient.value.copy(currentPaymentOrderId = order.id)
            if (paymentMethod == PaymentMethod.PAY_AT_COUNTER) {
                repository.clearCart()
                _events.emit(SipPortEvent.ShowMessage("Order ${order.reference} placed! Pay at the counter."))
            }
            _events.emit(SipPortEvent.NavigateToPayment(order.id))
        }
    }

    fun completeSandboxPayment(orderId: String, status: PaymentStatus) {
        viewModelScope.launch {
            val updated = repository.settleSandboxPayment(orderId, status)
            if (updated != null) {
                val msg = when (status) {
                    PaymentStatus.VERIFIED -> "Sandbox payment verified for ${updated.reference}"
                    PaymentStatus.PENDING -> "Payment marked pending verification"
                    PaymentStatus.FAILED -> "Payment failed. You can retry safely."
                    PaymentStatus.REFUNDED -> "Payment marked refunded"
                }
                _events.emit(SipPortEvent.ShowMessage(msg, isError = status == PaymentStatus.FAILED))
            }
        }
    }

    fun advanceOrderStatus(orderId: String) {
        viewModelScope.launch {
            val updated = repository.advanceOrderStatus(orderId)
            if (updated != null) {
                val suffix = if (updated.status == OrderStatus.COMPLETED) {
                    " (+${updated.loyaltyPointsAwarded} pts credited!)"
                } else ""
                _events.emit(SipPortEvent.ShowMessage("Order status: ${updated.status.label}$suffix"))
            }
        }
    }

    fun cancelOrder(orderId: String) {
        viewModelScope.launch {
            val ok = repository.cancelOrder(orderId)
            if (ok) _events.emit(SipPortEvent.ShowMessage("Order cancelled"))
            else _events.emit(SipPortEvent.ShowMessage("This order is already being prepared and cannot be cancelled.", true))
        }
    }

    fun reorder(order: Order) {
        viewModelScope.launch {
            repository.reorderFromOrder(order)
            _events.emit(SipPortEvent.ShowMessage("Added ${order.merchantName} items to your cart"))
        }
    }

    // --- QR ---
    fun processQrCode(rawCode: String) {
        val result = repository.parseQrCode(rawCode)
        transient.value = transient.value.copy(lastQrResult = result)
        if (result.isValid && result.merchantId != null) {
            transient.value = transient.value.copy(
                activeQrSession = result,
                fulfilmentType = FulfilmentType.IN_STORE_QR
            )
            _events.tryEmit(SipPortEvent.ShowMessage("Connected to ${result.stationLabel}"))
            _events.tryEmit(SipPortEvent.NavigateToMerchant(result.merchantId, fromQr = true))
        } else {
            _events.tryEmit(SipPortEvent.ShowMessage(result.errorMessage ?: "Invalid QR code", true))
        }
    }

    fun clearQrSession() {
        transient.value = transient.value.copy(
            activeQrSession = null,
            fulfilmentType = FulfilmentType.DELIVERY
        )
    }

    fun clearLastQrError() {
        transient.value = transient.value.copy(lastQrResult = null)
    }

    // --- Favourites, Addresses, Rewards, Preferences ---
    fun toggleFavoriteMerchant(merchantId: String) {
        val isFav = merchantId in uiState.value.favoriteMerchantIds
        viewModelScope.launch {
            repository.toggleFavoriteMerchant(merchantId, isFav)
            _events.emit(SipPortEvent.ShowMessage(if (isFav) "Removed from favourites" else "Saved to favourites"))
        }
    }

    fun toggleFavoriteProduct(productId: String) {
        val isFav = productId in uiState.value.favoriteProductIds
        viewModelScope.launch {
            repository.toggleFavoriteProduct(productId, isFav)
            _events.emit(SipPortEvent.ShowMessage(if (isFav) "Removed from favourites" else "Saved to favourites"))
        }
    }

    fun saveAddress(label: String, street: String, area: String, landmark: String, makeDefault: Boolean) {
        if (street.trim().length < 3 || area.trim().isEmpty()) {
            _events.tryEmit(SipPortEvent.ShowMessage("Enter street address and Kano area.", true))
            return
        }
        viewModelScope.launch {
            repository.saveAddress(
                Address(
                    id = "addr-${UUID.randomUUID().toString().take(6)}",
                    label = label.trim().ifBlank { "Saved Address" },
                    streetLine = street.trim(),
                    area = area.trim(),
                    city = "Kano",
                    landmark = landmark.trim(),
                    isDefault = makeDefault
                )
            )
            _events.emit(SipPortEvent.ShowMessage("Address saved"))
        }
    }

    fun setDefaultAddress(address: Address) {
        viewModelScope.launch {
            repository.setDefaultAddress(address)
            _events.emit(SipPortEvent.ShowMessage("Default set to ${address.label}"))
        }
    }

    fun deleteAddress(id: String) {
        viewModelScope.launch {
            repository.deleteAddress(id)
            _events.emit(SipPortEvent.ShowMessage("Address removed"))
        }
    }

    fun redeemReward(title: String, pointsCost: Int, promoToUnlock: String) {
        viewModelScope.launch {
            val ok = repository.redeemReward(title, pointsCost, promoToUnlock, uiState.value.loyaltyBalance)
            if (ok) {
                _events.emit(SipPortEvent.ShowMessage("Unlocked $promoToUnlock & applied to your cart!"))
            } else {
                _events.emit(SipPortEvent.ShowMessage("Not enough points for this reward yet.", true))
            }
        }
    }

    fun updateNotificationPrefs(orderNotifs: Boolean, promoNotifs: Boolean) {
        viewModelScope.launch { repository.prefs.setNotificationPrefs(orderNotifs, promoNotifs) }
    }

    fun updatePreferredPayment(method: PaymentMethod) {
        viewModelScope.launch {
            repository.prefs.setPreferredPayment(method.id)
            _events.emit(SipPortEvent.ShowMessage("Preferred method: ${method.label}"))
        }
    }
}

private data class FiveTuple(
    val prefs: StoredPrefs,
    val cart: List<CartItem>,
    val orders: List<Order>,
    val favMerchants: Set<String>,
    val favProducts: Set<String>
)
