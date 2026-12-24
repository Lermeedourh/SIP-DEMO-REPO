package com.example.data.repository

import android.content.Context
import com.example.data.local.AddressEntity
import com.example.data.local.CartItemEntity
import com.example.data.local.FavoriteEntity
import com.example.data.local.LoyaltyTxEntity
import com.example.data.local.OrderEntity
import com.example.data.local.SipPortDatabase
import com.example.data.local.SipPortPreferences
import com.example.data.local.StoredPrefs
import com.example.domain.model.Address
import com.example.domain.model.CartItem
import com.example.domain.model.CartSummary
import com.example.domain.model.FulfilmentType
import com.example.domain.model.LoyaltyTransaction
import com.example.domain.model.Merchant
import com.example.domain.model.Order
import com.example.domain.model.OrderItem
import com.example.domain.model.OrderStatus
import com.example.domain.model.PaymentMethod
import com.example.domain.model.PaymentStatus
import com.example.domain.model.Product
import com.example.domain.model.QrScanResult
import com.example.domain.model.SelectedCustomization
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.util.UUID

sealed class AddToCartOutcome {
    data object Added : AddToCartOutcome()
    data class MerchantConflict(val currentMerchantName: String, val newMerchantName: String) : AddToCartOutcome()
}

/**
 * Single repository abstracting local Room persistence, DataStore preferences, and DemoCatalog.
 * Designed so switching from DemoCatalog to live SipPortApiService requires changing only this layer.
 */
class SipPortRepository(context: Context) {
    private val dao = SipPortDatabase.getInstance(context).sipPortDao()
    val prefs = SipPortPreferences(context)

    private val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
    private val selectionsType = Types.newParameterizedType(List::class.java, SelectedCustomization::class.java)
    private val selectionsAdapter = moshi.adapter<List<SelectedCustomization>>(selectionsType)
    private val orderItemsType = Types.newParameterizedType(List::class.java, OrderItem::class.java)
    private val orderItemsAdapter = moshi.adapter<List<OrderItem>>(orderItemsType)

    val merchants: List<Merchant> = DemoCatalog.merchants
    val products: List<Product> = DemoCatalog.products

    val prefsFlow: Flow<StoredPrefs> = prefs.prefsFlow

    val cartItemsFlow: Flow<List<CartItem>> = dao.observeCartItems().map { entities ->
        entities.map { entity ->
            val selections = runCatching {
                selectionsAdapter.fromJson(entity.selectionsJson).orEmpty()
            }.getOrDefault(emptyList())
            CartItem(
                localId = entity.localId,
                productId = entity.productId,
                merchantId = entity.merchantId,
                merchantName = entity.merchantName,
                productName = entity.productName,
                imageKey = entity.imageKey,
                basePriceKobo = entity.basePriceKobo,
                quantity = entity.quantity,
                selections = selections,
                specialInstructions = entity.specialInstructions
            )
        }
    }

    val ordersFlow: Flow<List<Order>> = dao.observeOrders().map { entities ->
        entities.map { it.toDomain() }
    }

    val favoriteMerchantIdsFlow: Flow<Set<String>> = dao.observeFavorites().map { rows ->
        rows.filter { it.targetType == "MERCHANT" }.map { it.targetId }.toSet()
    }

    val favoriteProductIdsFlow: Flow<Set<String>> = dao.observeFavorites().map { rows ->
        rows.filter { it.targetType == "PRODUCT" }.map { it.targetId }.toSet()
    }

    val addressesFlow: Flow<List<Address>> = dao.observeAddresses().map { rows ->
        rows.map { Address(it.id, it.label, it.streetLine, it.area, it.city, it.landmark, it.isDefault) }
    }

    val loyaltyTxFlow: Flow<List<LoyaltyTransaction>> = dao.observeLoyaltyTransactions().map { rows ->
        rows.map { LoyaltyTransaction(it.id, it.title, it.orderReference, it.pointsDelta, it.timestampMillis) }
    }

    suspend fun seedDemoDataIfEmpty() = withContext(Dispatchers.IO) {
        if (dao.countAddresses() == 0) {
            DemoCatalog.defaultAddresses.forEach { addr ->
                dao.upsertAddress(
                    AddressEntity(addr.id, addr.label, addr.streetLine, addr.area, addr.city, addr.landmark, addr.isDefault)
                )
            }
        }
        if (dao.countFavorites() == 0) {
            dao.upsertFavorite(FavoriteEntity("MERCHANT", "jay-sip"))
            dao.upsertFavorite(FavoriteEntity("PRODUCT", "p-js-1"))
            dao.upsertFavorite(FavoriteEntity("PRODUCT", "p-jw-1"))
        }
        if (dao.countOrders() == 0) {
            val now = System.currentTimeMillis()
            val activeOrderItems = listOf(
                OrderItem(
                    productId = "p-js-1",
                    productName = "Iced Caramel Latte",
                    imageKey = "prod_coffee",
                    quantity = 1,
                    unitPriceKobo = 360000L,
                    lineTotalKobo = 360000L,
                    customizationSummary = "Large (16oz) • Iced • Full Cream Milk • Less Sweet"
                ),
                OrderItem(
                    productId = "p-js-2",
                    productName = "Citrus Passion Slush",
                    imageKey = "prod_slush",
                    quantity = 1,
                    unitPriceKobo = 220000L,
                    lineTotalKobo = 220000L,
                    customizationSummary = "Regular (12oz) • Regular (100%)"
                )
            )
            dao.upsertOrder(
                OrderEntity(
                    id = "ord-demo-active",
                    reference = "SP-2026-4812",
                    idempotencyKey = "seed-active-4812",
                    merchantId = "jay-sip",
                    merchantName = "Jay Sip",
                    branchName = "Jay Sip — Tarauni Flagship",
                    fulfilmentType = FulfilmentType.DELIVERY.name,
                    stationLabel = null,
                    deliveryAddress = "18 Race Course Road, Nassarawa GRA, Kano",
                    fulfilmentTime = "ASAP (20–30 min)",
                    status = OrderStatus.PREPARING.name,
                    paymentMethod = PaymentMethod.PAYSTACK_SANDBOX.name,
                    paymentStatus = PaymentStatus.VERIFIED.name,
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
                    itemsJson = orderItemsAdapter.toJson(activeOrderItems)
                )
            )

            val pastOrderItems = listOf(
                OrderItem(
                    productId = "p-jw-1",
                    productName = "Classic Chicken Shawarma",
                    imageKey = "shawarma_feast",
                    quantity = 2,
                    unitPriceKobo = 320000L,
                    lineTotalKobo = 640000L,
                    customizationSummary = "Regular Wrap • Medium Pepper"
                ),
                OrderItem(
                    productId = "p-jw-4",
                    productName = "Fresh Lime Mint Cooler",
                    imageKey = "prod_iced_tea",
                    quantity = 1,
                    unitPriceKobo = 140000L,
                    lineTotalKobo = 140000L,
                    customizationSummary = "Regular (12oz) • Less Sweet"
                )
            )
            dao.upsertOrder(
                OrderEntity(
                    id = "ord-demo-completed",
                    reference = "SP-2026-4703",
                    idempotencyKey = "seed-past-4703",
                    merchantId = "jay-shawarma",
                    merchantName = "Jay Shawarma",
                    branchName = "Jay Shawarma — Ahmadu Bello Way",
                    fulfilmentType = FulfilmentType.PICKUP.name,
                    stationLabel = null,
                    deliveryAddress = null,
                    fulfilmentTime = "Picked up at 2:15 PM",
                    status = OrderStatus.COMPLETED.name,
                    paymentMethod = PaymentMethod.FLUTTERWAVE_SANDBOX.name,
                    paymentStatus = PaymentStatus.VERIFIED.name,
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
                    itemsJson = orderItemsAdapter.toJson(pastOrderItems)
                )
            )

            dao.upsertOrder(
                OrderEntity(
                    id = "ord-demo-qr",
                    reference = "SP-2026-4619",
                    idempotencyKey = "seed-qr-4619",
                    merchantId = "coffee-house",
                    merchantName = "SipPort Coffee House",
                    branchName = "SipPort Coffee House — Nassarawa GRA",
                    fulfilmentType = FulfilmentType.IN_STORE_QR.name,
                    stationLabel = "Bar Seat 2",
                    deliveryAddress = null,
                    fulfilmentTime = "In-Store Express",
                    status = OrderStatus.COMPLETED.name,
                    paymentMethod = PaymentMethod.PAYSTACK_SANDBOX.name,
                    paymentStatus = PaymentStatus.VERIFIED.name,
                    paymentReference = "PSK-SBX-31920KNO",
                    subtotalKobo = 320000L,
                    discountKobo = 0L,
                    deliveryFeeKobo = 0L,
                    serviceFeeKobo = 10000L,
                    totalKobo = 330000L,
                    loyaltyPointsAwarded = 33,
                    loyaltyCredited = true,
                    estimatedMinutes = "Completed",
                    createdAtMillis = now - 72 * 3_600_000L,
                    itemsJson = orderItemsAdapter.toJson(
                        listOf(
                            OrderItem("p-sc-1", "Cold Brew Vanilla Cream", "prod_coffee", 1, 320000L, 320000L, "Regular (12oz) • Oat Milk")
                        )
                    )
                )
            )
        }
        if (dao.countLoyaltyTransactions() == 0) {
            val now = System.currentTimeMillis()
            dao.upsertLoyaltyTx(LoyaltyTxEntity("lx-1", "Welcome bonus", null, 200, now - 10 * 86_400_000L))
            dao.upsertLoyaltyTx(LoyaltyTxEntity("lx-2", "Referral: Ibrahim Sadiq", null, 100, now - 6 * 86_400_000L))
            dao.upsertLoyaltyTx(LoyaltyTxEntity("lx-3", "Order completed — Coffee House", "SP-2026-4619", 33, now - 72 * 3_600_000L))
            dao.upsertLoyaltyTx(LoyaltyTxEntity("lx-4", "Order completed — Jay Shawarma", "SP-2026-4703", 79, now - 26 * 3_600_000L))
        }
    }

    fun calculateCartSummary(
        items: List<CartItem>,
        appliedPromoCode: String?,
        fulfilmentType: FulfilmentType = FulfilmentType.DELIVERY
    ): CartSummary {
        if (items.isEmpty()) {
            return CartSummary(emptyList(), null, null, 0L, 0L, 0L, 0L, 0L, appliedPromoCode)
        }
        val merchantId = items.first().merchantId
        val merchantName = items.first().merchantName
        val merchant = merchants.find { it.id == merchantId }
        val subtotal = items.sumOf { it.lineTotalKobo }
        val baseDeliveryFee = when (fulfilmentType) {
            FulfilmentType.DELIVERY -> merchant?.deliveryFeeKobo ?: 70000L
            FulfilmentType.PICKUP, FulfilmentType.IN_STORE_QR -> 0L
        }
        val serviceFee = if (fulfilmentType == FulfilmentType.IN_STORE_QR) 10000L else 15000L

        var discount = 0L
        var deliveryFee = baseDeliveryFee
        var validPromo: String? = null
        var promoError: String? = null

        if (!appliedPromoCode.isNullOrBlank()) {
            val promo = DemoCatalog.promoCodes.find { it.code.equals(appliedPromoCode.trim(), ignoreCase = true) }
            when {
                promo == null -> promoError = "Promo code not recognized."
                subtotal < promo.minSubtotalKobo -> promoError = "Add more items to unlock ${promo.code}."
                else -> {
                    validPromo = promo.code
                    discount = when {
                        promo.percentOff > 0 -> (subtotal * promo.percentOff) / 100L
                        promo.flatDiscountKobo > 0L -> promo.flatDiscountKobo.coerceAtMost(subtotal)
                        else -> 0L
                    }
                    if (promo.freeDelivery) deliveryFee = 0L
                }
            }
        }
        val total = (subtotal - discount + deliveryFee + serviceFee).coerceAtLeast(0L)
        return CartSummary(
            items = items,
            merchantId = merchantId,
            merchantName = merchantName,
            subtotalKobo = subtotal,
            discountKobo = discount,
            deliveryFeeKobo = deliveryFee,
            serviceFeeKobo = serviceFee,
            totalKobo = total,
            appliedPromoCode = validPromo,
            promoError = promoError
        )
    }

    suspend fun addToCart(
        product: Product,
        quantity: Int,
        selections: List<SelectedCustomization>,
        specialInstructions: String,
        replaceExistingCart: Boolean = false
    ): AddToCartOutcome = withContext(Dispatchers.IO) {
        val current = dao.getCartItemsOnce()
        if (current.isNotEmpty() && current.first().merchantId != product.merchantId) {
            if (!replaceExistingCart) {
                return@withContext AddToCartOutcome.MerchantConflict(
                    currentMerchantName = current.first().merchantName,
                    newMerchantName = product.merchantName
                )
            }
            dao.clearCart()
        }
        val localId = "${product.id}_${selections.map { it.optionId }.sorted().joinToString("-")}_${specialInstructions.trim().hashCode()}"
        val existing = current.find { it.localId == localId }
        val newQty = (existing?.quantity ?: 0) + quantity.coerceAtLeast(1)
        dao.upsertCartItem(
            CartItemEntity(
                localId = localId,
                productId = product.id,
                merchantId = product.merchantId,
                merchantName = product.merchantName,
                productName = product.name,
                imageKey = product.imageKey,
                basePriceKobo = product.basePriceKobo,
                quantity = newQty,
                selectionsJson = selectionsAdapter.toJson(selections),
                specialInstructions = specialInstructions.trim(),
                updatedAtMillis = System.currentTimeMillis()
            )
        )
        AddToCartOutcome.Added
    }

    suspend fun updateCartItemQuantity(localId: String, newQty: Int) = withContext(Dispatchers.IO) {
        if (newQty <= 0) {
            dao.deleteCartItem(localId)
        } else {
            val existing = dao.getCartItemsOnce().find { it.localId == localId } ?: return@withContext
            dao.upsertCartItem(existing.copy(quantity = newQty, updatedAtMillis = System.currentTimeMillis()))
        }
    }

    suspend fun updateCartItemDetails(
        oldLocalId: String,
        quantity: Int,
        selections: List<SelectedCustomization>,
        specialInstructions: String
    ) = withContext(Dispatchers.IO) {
        val existing = dao.getCartItemsOnce().find { it.localId == oldLocalId } ?: return@withContext
        dao.upsertCartItem(
            existing.copy(
                quantity = quantity.coerceAtLeast(1),
                selectionsJson = selectionsAdapter.toJson(selections),
                specialInstructions = specialInstructions.trim(),
                updatedAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun removeCartItem(localId: String) = withContext(Dispatchers.IO) {
        dao.deleteCartItem(localId)
    }

    suspend fun clearCart() = withContext(Dispatchers.IO) {
        dao.clearCart()
        prefs.setAppliedPromo(null)
    }

    suspend fun reorderFromOrder(order: Order) = withContext(Dispatchers.IO) {
        dao.clearCart()
        order.items.forEachIndexed { idx, item ->
            val product = products.find { it.id == item.productId }
            val entity = CartItemEntity(
                localId = "${item.productId}_reorder_$idx",
                productId = item.productId,
                merchantId = order.merchantId,
                merchantName = order.merchantName,
                productName = item.productName,
                imageKey = item.imageKey,
                basePriceKobo = product?.basePriceKobo ?: item.unitPriceKobo,
                quantity = item.quantity,
                selectionsJson = "[]",
                specialInstructions = item.customizationSummary,
                updatedAtMillis = System.currentTimeMillis()
            )
            dao.upsertCartItem(entity)
        }
    }

    suspend fun createPendingOrder(
        idempotencyKey: String,
        summary: CartSummary,
        fulfilmentType: FulfilmentType,
        stationLabel: String?,
        deliveryAddress: String?,
        fulfilmentTime: String,
        paymentMethod: PaymentMethod
    ): Order = withContext(Dispatchers.IO) {
        val existing = dao.findOrderByIdempotencyKey(idempotencyKey)
        if (existing != null) return@withContext existing.toDomain()

        val merchant = merchants.find { it.id == summary.merchantId }
        val orderId = "ord-${UUID.randomUUID().toString().take(8)}"
        val refNum = (1000..9999).random()
        val reference = "SP-2026-$refNum"
        val paymentPrefix = when (paymentMethod) {
            PaymentMethod.PAYSTACK_SANDBOX -> "PSK-SBX"
            PaymentMethod.FLUTTERWAVE_SANDBOX -> "FLW-SBX"
            PaymentMethod.PAY_AT_COUNTER -> "CTR"
        }
        val paymentRef = "$paymentPrefix-${UUID.randomUUID().toString().take(6).uppercase()}"
        val items = summary.items.map {
            OrderItem(
                productId = it.productId,
                productName = it.productName,
                imageKey = it.imageKey,
                quantity = it.quantity,
                unitPriceKobo = it.unitPriceKobo,
                lineTotalKobo = it.lineTotalKobo,
                customizationSummary = it.summaryText.ifBlank { "Standard preparation" }
            )
        }
        val loyaltyPts = (summary.totalKobo / 10000L).toInt().coerceAtLeast(10) // 1 pt per ₦100
        val initialStatus = if (paymentMethod == PaymentMethod.PAY_AT_COUNTER) {
            OrderStatus.PLACED
        } else {
            OrderStatus.PENDING_PAYMENT
        }
        val entity = OrderEntity(
            id = orderId,
            reference = reference,
            idempotencyKey = idempotencyKey,
            merchantId = summary.merchantId ?: "jay-sip",
            merchantName = summary.merchantName ?: "SipPort Shop",
            branchName = merchant?.branch?.name ?: "Kano Branch",
            fulfilmentType = fulfilmentType.name,
            stationLabel = stationLabel,
            deliveryAddress = if (fulfilmentType == FulfilmentType.DELIVERY) deliveryAddress else null,
            fulfilmentTime = fulfilmentTime,
            status = initialStatus.name,
            paymentMethod = paymentMethod.name,
            paymentStatus = PaymentStatus.PENDING.name,
            paymentReference = paymentRef,
            subtotalKobo = summary.subtotalKobo,
            discountKobo = summary.discountKobo,
            deliveryFeeKobo = summary.deliveryFeeKobo,
            serviceFeeKobo = summary.serviceFeeKobo,
            totalKobo = summary.totalKobo,
            loyaltyPointsAwarded = loyaltyPts,
            loyaltyCredited = false,
            estimatedMinutes = merchant?.prepTimeMinutes ?: "10–15 min",
            createdAtMillis = System.currentTimeMillis(),
            itemsJson = orderItemsAdapter.toJson(items)
        )
        dao.upsertOrder(entity)
        entity.toDomain()
    }

    suspend fun settleSandboxPayment(orderId: String, outcome: PaymentStatus): Order? = withContext(Dispatchers.IO) {
        val current = dao.getOrderById(orderId) ?: return@withContext null
        val updatedStatus = when (outcome) {
            PaymentStatus.VERIFIED -> OrderStatus.PLACED
            PaymentStatus.PENDING -> OrderStatus.PENDING_PAYMENT
            PaymentStatus.FAILED -> OrderStatus.PENDING_PAYMENT
            PaymentStatus.REFUNDED -> OrderStatus.CANCELLED
        }
        val updated = current.copy(
            paymentStatus = outcome.name,
            status = updatedStatus.name
        )
        dao.upsertOrder(updated)
        if (outcome == PaymentStatus.VERIFIED) {
            dao.clearCart()
            prefs.setAppliedPromo(null)
        }
        updated.toDomain()
    }

    suspend fun advanceOrderStatus(orderId: String): Order? = withContext(Dispatchers.IO) {
        val current = dao.getOrderById(orderId) ?: return@withContext null
        val status = runCatching { OrderStatus.valueOf(current.status) }.getOrDefault(OrderStatus.PLACED)
        val fulfilment = runCatching { FulfilmentType.valueOf(current.fulfilmentType) }.getOrDefault(FulfilmentType.DELIVERY)
        val next = when (status) {
            OrderStatus.PENDING_PAYMENT -> OrderStatus.PLACED
            OrderStatus.PLACED -> OrderStatus.ACCEPTED
            OrderStatus.ACCEPTED -> OrderStatus.PREPARING
            OrderStatus.PREPARING -> if (fulfilment == FulfilmentType.DELIVERY) OrderStatus.AWAITING_RIDER else OrderStatus.READY_FOR_PICKUP
            OrderStatus.AWAITING_RIDER -> OrderStatus.OUT_FOR_DELIVERY
            OrderStatus.READY_FOR_PICKUP -> OrderStatus.COMPLETED
            OrderStatus.OUT_FOR_DELIVERY -> OrderStatus.COMPLETED
            OrderStatus.COMPLETED, OrderStatus.CANCELLED -> status
        }
        val updatedPaymentStatus = if (next == OrderStatus.COMPLETED) PaymentStatus.VERIFIED.name else current.paymentStatus
        val updated = current.copy(
            status = next.name,
            paymentStatus = updatedPaymentStatus,
            estimatedMinutes = if (next == OrderStatus.COMPLETED) "Completed" else "Updating live"
        )
        dao.upsertOrder(updated)
        // Duplicate-safe loyalty crediting ONLY once after confirmed completion
        if (next == OrderStatus.COMPLETED && !current.loyaltyCredited) {
            val existingCount = dao.countPositiveRewardForOrder(current.reference)
            if (existingCount == 0) {
                dao.upsertLoyaltyTx(
                    LoyaltyTxEntity(
                        id = "lx-${current.id}",
                        title = "Order completed — ${current.merchantName}",
                        orderReference = current.reference,
                        pointsDelta = current.loyaltyPointsAwarded,
                        timestampMillis = System.currentTimeMillis()
                    )
                )
            }
            dao.upsertOrder(updated.copy(loyaltyCredited = true))
        }
        updated.toDomain()
    }

    suspend fun cancelOrder(orderId: String): Boolean = withContext(Dispatchers.IO) {
        val current = dao.getOrderById(orderId) ?: return@withContext false
        val status = runCatching { OrderStatus.valueOf(current.status) }.getOrDefault(OrderStatus.PLACED)
        if (!status.canCancel) return@withContext false
        val refundState = if (current.paymentStatus == PaymentStatus.VERIFIED.name) PaymentStatus.REFUNDED.name else current.paymentStatus
        dao.upsertOrder(
            current.copy(
                status = OrderStatus.CANCELLED.name,
                paymentStatus = refundState,
                estimatedMinutes = "Cancelled"
            )
        )
        true
    }

    suspend fun toggleFavoriteMerchant(merchantId: String, currentlyFavorite: Boolean) = withContext(Dispatchers.IO) {
        if (currentlyFavorite) dao.deleteFavorite("MERCHANT", merchantId)
        else dao.upsertFavorite(FavoriteEntity("MERCHANT", merchantId))
    }

    suspend fun toggleFavoriteProduct(productId: String, currentlyFavorite: Boolean) = withContext(Dispatchers.IO) {
        if (currentlyFavorite) dao.deleteFavorite("PRODUCT", productId)
        else dao.upsertFavorite(FavoriteEntity("PRODUCT", productId))
    }

    suspend fun saveAddress(address: Address) = withContext(Dispatchers.IO) {
        if (address.isDefault) {
            dao.clearDefaultAddressFlags()
        }
        dao.upsertAddress(
            AddressEntity(address.id, address.label, address.streetLine, address.area, address.city, address.landmark, address.isDefault)
        )
        if (address.isDefault) {
            prefs.setSelectedArea("${address.area}, ${address.city}")
        }
    }

    suspend fun setDefaultAddress(address: Address) = withContext(Dispatchers.IO) {
        dao.clearDefaultAddressFlags()
        dao.upsertAddress(
            AddressEntity(address.id, address.label, address.streetLine, address.area, address.city, address.landmark, true)
        )
        prefs.setSelectedArea("${address.area}, ${address.city}")
    }

    suspend fun deleteAddress(id: String) = withContext(Dispatchers.IO) {
        dao.deleteAddress(id)
    }

    suspend fun redeemReward(title: String, pointsCost: Int, promoToUnlock: String, currentBalance: Int): Boolean =
        withContext(Dispatchers.IO) {
            if (currentBalance < pointsCost) return@withContext false
            dao.upsertLoyaltyTx(
                LoyaltyTxEntity(
                    id = "lx-red-${UUID.randomUUID().toString().take(8)}",
                    title = "Redeemed: $title",
                    orderReference = promoToUnlock,
                    pointsDelta = -pointsCost,
                    timestampMillis = System.currentTimeMillis()
                )
            )
            prefs.setAppliedPromo(promoToUnlock)
            true
        }

    fun parseQrCode(rawCode: String): QrScanResult {
        val cleaned = rawCode.trim()
        val parts = cleaned.split(":")
        if (parts.size < 4 || !parts[0].equals("SP", ignoreCase = true)) {
            return QrScanResult(
                rawCode = cleaned,
                isValid = false,
                errorMessage = "Unrecognized QR code. Please scan an official SipPort in-store table or counter code."
            )
        }
        val merchantId = parts[1].lowercase()
        val branchId = parts[2].lowercase()
        val station = parts.drop(3).joinToString(":")
        val merchant = merchants.find { it.id == merchantId && it.branch.id == branchId }
        if (merchant == null) {
            return QrScanResult(
                rawCode = cleaned,
                isValid = false,
                errorMessage = "This merchant station is not currently active on SipPort."
            )
        }
        if (!merchant.isOpen) {
            return QrScanResult(
                rawCode = cleaned,
                isValid = false,
                merchantId = merchant.id,
                branchId = branchId,
                stationLabel = station,
                errorMessage = "${merchant.name} is currently closed (${merchant.branch.openingHours}). You can still browse their menu."
            )
        }
        return QrScanResult(
            rawCode = cleaned,
            isValid = true,
            merchantId = merchant.id,
            branchId = branchId,
            stationLabel = station
        )
    }

    suspend fun deleteLocalAccountAndReset() = withContext(Dispatchers.IO) {
        dao.wipeCart()
        dao.wipeFavorites()
        dao.wipeAddresses()
        dao.wipeLoyalty()
        dao.wipeOrders()
        prefs.clearAll()
        seedDemoDataIfEmpty()
    }

    private fun OrderEntity.toDomain(): Order {
        val parsedItems = runCatching {
            orderItemsAdapter.fromJson(itemsJson).orEmpty()
        }.getOrDefault(emptyList())
        return Order(
            id = id,
            reference = reference,
            idempotencyKey = idempotencyKey,
            merchantId = merchantId,
            merchantName = merchantName,
            branchName = branchName,
            fulfilmentType = runCatching { FulfilmentType.valueOf(fulfilmentType) }.getOrDefault(FulfilmentType.DELIVERY),
            stationLabel = stationLabel,
            deliveryAddress = deliveryAddress,
            fulfilmentTime = fulfilmentTime,
            status = runCatching { OrderStatus.valueOf(status) }.getOrDefault(OrderStatus.PLACED),
            paymentMethod = runCatching { PaymentMethod.valueOf(paymentMethod) }.getOrDefault(PaymentMethod.PAYSTACK_SANDBOX),
            paymentStatus = runCatching { PaymentStatus.valueOf(paymentStatus) }.getOrDefault(PaymentStatus.PENDING),
            paymentReference = paymentReference,
            subtotalKobo = subtotalKobo,
            discountKobo = discountKobo,
            deliveryFeeKobo = deliveryFeeKobo,
            serviceFeeKobo = serviceFeeKobo,
            totalKobo = totalKobo,
            loyaltyPointsAwarded = loyaltyPointsAwarded,
            loyaltyCredited = loyaltyCredited,
            estimatedMinutes = estimatedMinutes,
            createdAtMillis = createdAtMillis,
            items = parsedItems
        )
    }
}
