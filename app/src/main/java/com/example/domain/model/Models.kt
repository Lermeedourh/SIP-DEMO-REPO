package com.example.domain.model

import java.text.NumberFormat
import java.util.Locale

/**
 * Financial safety: all prices and totals are stored as integer minor units (kobo).
 * 1 Naira (₦1) = 100 kobo. Zero floating-point arithmetic is used for money.
 */
object MoneyFormatter {
    private val nigerianLocale = Locale("en", "NG")

    fun formatKobo(kobo: Long): String {
        val safe = kobo.coerceAtLeast(0L)
        val naira = safe / 100L
        val remainder = safe % 100L
        val formattedNaira = NumberFormat.getIntegerInstance(nigerianLocale).format(naira)
        return if (remainder == 0L) {
            "₦$formattedNaira"
        } else {
            "₦$formattedNaira.${remainder.toString().padStart(2, '0')}"
        }
    }

    fun formatNigerianPhone(raw: String): String {
        val digits = raw.filter { it.isDigit() }
        return when {
            digits.startsWith("234") && digits.length >= 13 -> {
                val local = digits.substring(3, 13)
                "+234 ${local.substring(0, 3)} ${local.substring(3, 6)} ${local.substring(6)}"
            }
            digits.startsWith("0") && digits.length == 11 -> {
                val local = digits.substring(1)
                "+234 ${local.substring(0, 3)} ${local.substring(3, 6)} ${local.substring(6)}"
            }
            else -> raw.trim()
        }
    }

    fun isValidNigerianPhone(raw: String): Boolean {
        val digits = raw.filter { it.isDigit() }
        return (digits.startsWith("0") && digits.length == 11 && digits[1] in setOf('7', '8', '9')) ||
            (digits.startsWith("234") && digits.length == 13 && digits[3] in setOf('7', '8', '9'))
    }
}

data class Category(
    val id: String,
    val name: String,
    val iconKey: String,
    val imageKey: String
)

data class MerchantBranch(
    val id: String,
    val merchantId: String,
    val name: String,
    val address: String,
    val area: String,
    val distanceKm: Double,
    val isOpen: Boolean,
    val openingHours: String
)

data class Merchant(
    val id: String,
    val name: String,
    val tagline: String,
    val description: String,
    val coverImageKey: String,
    val logoInitials: String,
    val brandAccentHex: Long,
    val rating: Double,
    val reviewCount: Int,
    val prepTimeMinutes: String,
    val deliveryFeeKobo: Long,
    val deliveryEtaMinutes: String,
    val deliveryAvailable: Boolean,
    val pickupAvailable: Boolean,
    val inStoreQrAvailable: Boolean,
    val isOpen: Boolean,
    val isFeatured: Boolean,
    val isDemoPartner: Boolean,
    val categories: List<String>,
    val branch: MerchantBranch
)

data class CustomizationOption(
    val id: String,
    val label: String,
    val priceDeltaKobo: Long = 0L,
    val isDefault: Boolean = false
)

data class CustomizationGroup(
    val id: String,
    val name: String,
    val isRequired: Boolean,
    val maxSelections: Int,
    val options: List<CustomizationOption>
)

data class Product(
    val id: String,
    val merchantId: String,
    val merchantName: String,
    val categoryId: String,
    val name: String,
    val description: String,
    val imageKey: String,
    val basePriceKobo: Long,
    val rating: Double,
    val popularityScore: Int,
    val isPopular: Boolean,
    val isRecommended: Boolean,
    val isAvailable: Boolean = true,
    val prepMinutes: Int = 10,
    val customizationGroups: List<CustomizationGroup> = emptyList()
)

data class SelectedCustomization(
    val groupId: String,
    val groupName: String,
    val optionId: String,
    val optionLabel: String,
    val priceDeltaKobo: Long
)

data class CartItem(
    val localId: String,
    val productId: String,
    val merchantId: String,
    val merchantName: String,
    val productName: String,
    val imageKey: String,
    val basePriceKobo: Long,
    val quantity: Int,
    val selections: List<SelectedCustomization>,
    val specialInstructions: String
) {
    val unitPriceKobo: Long
        get() = basePriceKobo + selections.sumOf { it.priceDeltaKobo }

    val lineTotalKobo: Long
        get() = unitPriceKobo * quantity

    val summaryText: String
        get() = buildList {
            if (selections.isNotEmpty()) add(selections.joinToString(" • ") { it.optionLabel })
            if (specialInstructions.isNotBlank()) add("Note: $specialInstructions")
        }.joinToString(" | ")
}

data class PromoCode(
    val code: String,
    val title: String,
    val description: String,
    val minSubtotalKobo: Long,
    val percentOff: Int = 0,
    val flatDiscountKobo: Long = 0L,
    val freeDelivery: Boolean = false
)

enum class FulfilmentType(val label: String, val shortLabel: String) {
    DELIVERY("Delivery", "Delivery"),
    PICKUP("Pickup", "Pickup"),
    IN_STORE_QR("In-Store QR", "In-Store")
}

data class CartSummary(
    val items: List<CartItem>,
    val merchantId: String?,
    val merchantName: String?,
    val subtotalKobo: Long,
    val discountKobo: Long,
    val deliveryFeeKobo: Long,
    val serviceFeeKobo: Long,
    val totalKobo: Long,
    val appliedPromoCode: String?,
    val promoError: String? = null
) {
    val itemCount: Int get() = items.sumOf { it.quantity }
    val isEmpty: Boolean get() = items.isEmpty()
}

enum class OrderStatus(val label: String, val stepIndex: Int, val canCancel: Boolean) {
    PENDING_PAYMENT("Pending payment", 0, true),
    PLACED("Placed", 1, true),
    ACCEPTED("Accepted", 2, true),
    PREPARING("Preparing", 3, false),
    READY_FOR_PICKUP("Ready for pickup", 4, false),
    AWAITING_RIDER("Awaiting rider", 4, false),
    OUT_FOR_DELIVERY("Out for delivery", 5, false),
    COMPLETED("Completed", 6, false),
    CANCELLED("Cancelled", -1, false)
}

enum class PaymentMethod(val id: String, val label: String, val subtitle: String) {
    PAYSTACK_SANDBOX("paystack_sandbox", "Paystack (Card / Transfer)", "Demo Sandbox — Backend verification simulated"),
    FLUTTERWAVE_SANDBOX("flutterwave_sandbox", "Flutterwave (Bank / USSD)", "Demo Sandbox — Backend verification simulated"),
    PAY_AT_COUNTER("pay_at_counter", "Pay at Counter / Pickup", "Settle directly at the shop counter")
}

enum class PaymentStatus(val label: String) {
    PENDING("Pending verification"),
    VERIFIED("Verified"),
    FAILED("Failed"),
    REFUNDED("Refunded")
}

data class OrderItem(
    val productId: String,
    val productName: String,
    val imageKey: String,
    val quantity: Int,
    val unitPriceKobo: Long,
    val lineTotalKobo: Long,
    val customizationSummary: String
)

data class Order(
    val id: String,
    val reference: String,
    val idempotencyKey: String,
    val merchantId: String,
    val merchantName: String,
    val branchName: String,
    val fulfilmentType: FulfilmentType,
    val stationLabel: String?,
    val deliveryAddress: String?,
    val fulfilmentTime: String,
    val status: OrderStatus,
    val paymentMethod: PaymentMethod,
    val paymentStatus: PaymentStatus,
    val paymentReference: String,
    val subtotalKobo: Long,
    val discountKobo: Long,
    val deliveryFeeKobo: Long,
    val serviceFeeKobo: Long,
    val totalKobo: Long,
    val loyaltyPointsAwarded: Int,
    val loyaltyCredited: Boolean,
    val estimatedMinutes: String,
    val createdAtMillis: Long,
    val items: List<OrderItem>
)

data class Address(
    val id: String,
    val label: String,
    val streetLine: String,
    val area: String,
    val city: String = "Kano",
    val landmark: String = "",
    val isDefault: Boolean = false
) {
    val fullDisplay: String
        get() = listOf(streetLine, area, city).filter { it.isNotBlank() }.joinToString(", ")
}

data class UserProfile(
    val fullName: String,
    val phoneNumber: String,
    val email: String,
    val isSignedIn: Boolean,
    val isPhoneVerified: Boolean,
    val referralCode: String
)

data class LoyaltyTransaction(
    val id: String,
    val title: String,
    val orderReference: String?,
    val pointsDelta: Int,
    val timestampMillis: Long
)

data class RewardItem(
    val id: String,
    val title: String,
    val description: String,
    val pointsCost: Int,
    val promoCodeToUnlock: String,
    val discountValueLabel: String
)

data class ReferralRecord(
    val id: String,
    val friendName: String,
    val status: String,
    val bonusPoints: Int
)

data class QrScanResult(
    val rawCode: String,
    val isValid: Boolean,
    val merchantId: String? = null,
    val branchId: String? = null,
    val stationLabel: String? = null,
    val errorMessage: String? = null
)

data class PromoBanner(
    val id: String,
    val badge: String,
    val title: String,
    val subtitle: String,
    val ctaLabel: String,
    val targetMerchantId: String?,
    val promoCode: String?,
    val imageKey: String
)

enum class ExploreSort(val label: String) {
    POPULAR("Popular"),
    RATING("Top Rated"),
    PRICE_LOW("Price: Low"),
    PRICE_HIGH("Price: High")
}
