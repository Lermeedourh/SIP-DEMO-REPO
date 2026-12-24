package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SipPortDao {

    // Cart
    @Query("SELECT * FROM cart_items ORDER BY updatedAtMillis ASC")
    fun observeCartItems(): Flow<List<CartItemEntity>>

    @Query("SELECT * FROM cart_items")
    suspend fun getCartItemsOnce(): List<CartItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCartItem(item: CartItemEntity)

    @Query("DELETE FROM cart_items WHERE localId = :localId")
    suspend fun deleteCartItem(localId: String)

    @Query("DELETE FROM cart_items")
    suspend fun clearCart()

    // Orders
    @Query("SELECT * FROM orders ORDER BY createdAtMillis DESC")
    fun observeOrders(): Flow<List<OrderEntity>>

    @Query("SELECT COUNT(*) FROM orders")
    suspend fun countOrders(): Int

    @Query("SELECT * FROM orders WHERE idempotencyKey = :key LIMIT 1")
    suspend fun findOrderByIdempotencyKey(key: String): OrderEntity?

    @Query("SELECT * FROM orders WHERE id = :id LIMIT 1")
    suspend fun getOrderById(id: String): OrderEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertOrder(order: OrderEntity)

    // Favorites
    @Query("SELECT * FROM favorites")
    fun observeFavorites(): Flow<List<FavoriteEntity>>

    @Query("SELECT COUNT(*) FROM favorites")
    suspend fun countFavorites(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFavorite(favorite: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE targetType = :type AND targetId = :id")
    suspend fun deleteFavorite(type: String, id: String)

    // Addresses
    @Query("SELECT * FROM addresses ORDER BY isDefault DESC, label ASC")
    fun observeAddresses(): Flow<List<AddressEntity>>

    @Query("SELECT COUNT(*) FROM addresses")
    suspend fun countAddresses(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAddress(address: AddressEntity)

    @Query("UPDATE addresses SET isDefault = 0")
    suspend fun clearDefaultAddressFlags()

    @Query("DELETE FROM addresses WHERE id = :id")
    suspend fun deleteAddress(id: String)

    // Loyalty Transactions
    @Query("SELECT * FROM loyalty_transactions ORDER BY timestampMillis DESC")
    fun observeLoyaltyTransactions(): Flow<List<LoyaltyTxEntity>>

    @Query("SELECT COUNT(*) FROM loyalty_transactions")
    suspend fun countLoyaltyTransactions(): Int

    @Query("SELECT COUNT(*) FROM loyalty_transactions WHERE orderReference = :orderRef AND pointsDelta > 0")
    suspend fun countPositiveRewardForOrder(orderRef: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLoyaltyTx(tx: LoyaltyTxEntity)

    // Full local account wipe for account deletion
    @Query("DELETE FROM cart_items")
    suspend fun wipeCart()

    @Query("DELETE FROM favorites")
    suspend fun wipeFavorites()

    @Query("DELETE FROM addresses")
    suspend fun wipeAddresses()

    @Query("DELETE FROM loyalty_transactions")
    suspend fun wipeLoyalty()

    @Query("DELETE FROM orders")
    suspend fun wipeOrders()
}
