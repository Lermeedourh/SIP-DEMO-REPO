package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cart_items")
data class CartItemEntity(
    @PrimaryKey val localId: String,
    val productId: String,
    val merchantId: String,
    val merchantName: String,
    val productName: String,
    val imageKey: String,
    val basePriceKobo: Long,
    val quantity: Int,
    /** Encoded JSON list of SelectedCustomization stored as string for schema simplicity. */
    val selectionsJson: String,
    val specialInstructions: String,
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey val id: String,
    val reference: String,
    val idempotencyKey: String,
    val merchantId: String,
    val merchantName: String,
    val branchName: String,
    val fulfilmentType: String,
    val stationLabel: String?,
    val deliveryAddress: String?,
    val fulfilmentTime: String,
    val status: String,
    val paymentMethod: String,
    val paymentStatus: String,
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
    val itemsJson: String
)

@Entity(tableName = "favorites", primaryKeys = ["targetType", "targetId"])
data class FavoriteEntity(
    val targetType: String, // "MERCHANT" or "PRODUCT"
    val targetId: String,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "addresses")
data class AddressEntity(
    @PrimaryKey val id: String,
    val label: String,
    val streetLine: String,
    val area: String,
    val city: String,
    val landmark: String,
    val isDefault: Boolean
)

@Entity(tableName = "loyalty_transactions")
data class LoyaltyTxEntity(
    @PrimaryKey val id: String,
    val title: String,
    val orderReference: String?,
    val pointsDelta: Int,
    val timestampMillis: Long
)
