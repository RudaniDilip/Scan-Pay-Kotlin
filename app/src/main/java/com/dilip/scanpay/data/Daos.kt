package com.dilip.scanpay.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

data class CartRow(val barcode: String, val name: String, val priceMinor: Long, val qty: Int)

@Dao
interface ProductDao {
    @Query("SELECT * FROM products WHERE barcode = :barcode LIMIT 1")
    suspend fun find(barcode: String): ProductEntity?

    @Query("SELECT COUNT(*) FROM products")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<ProductEntity>)
}

@Dao
abstract class CartDao {
    @Query(
        "SELECT c.barcode AS barcode, p.name AS name, p.priceMinor AS priceMinor, c.qty AS qty " +
            "FROM cart c INNER JOIN products p ON p.barcode = c.barcode ORDER BY p.name"
    )
    abstract fun observe(): Flow<List<CartRow>>

    @Query("SELECT qty FROM cart WHERE barcode = :barcode")
    abstract suspend fun qty(barcode: String): Int?

    @Upsert
    abstract suspend fun upsert(item: CartItemEntity)

    @Query("DELETE FROM cart WHERE barcode = :barcode")
    abstract suspend fun remove(barcode: String)

    @Query("DELETE FROM cart")
    abstract suspend fun clear()

    /** Read-modify-write inside one DB transaction so rapid scans can't lose updates. */
    @Transaction
    open suspend fun changeQty(barcode: String, delta: Int) {
        val q = (qty(barcode) ?: 0) + delta
        if (q <= 0) remove(barcode) else upsert(CartItemEntity(barcode, q))
    }
}

@Dao
interface TransactionDao {
    @Insert
    suspend fun insert(tx: TransactionEntity)

    @Query("UPDATE transactions SET status = :status, reference = :reference WHERE id = :id")
    suspend fun updateStatus(id: String, status: String, reference: String?)

    @Query("SELECT * FROM transactions ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions WHERE status = 'APPROVED' AND synced = 0")
    suspend fun pendingSync(): List<TransactionEntity>

    @Query("UPDATE transactions SET synced = 1 WHERE id IN (:ids)")
    suspend fun markSynced(ids: List<String>)
}
