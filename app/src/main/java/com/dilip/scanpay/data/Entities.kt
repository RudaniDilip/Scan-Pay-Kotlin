package com.dilip.scanpay.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey val barcode: String,
    val name: String,
    val priceMinor: Long,
)

@Entity(tableName = "cart")
data class CartItemEntity(
    @PrimaryKey val barcode: String,
    val qty: Int,
)

object TxStatus {
    const val PENDING = "PENDING"
    const val APPROVED = "APPROVED"
    const val DECLINED = "DECLINED"
    const val UNKNOWN = "UNKNOWN" // gateway call failed mid-flight: needs reconciliation
}

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey val id: String,
    val totalMinor: Long,
    val status: String,
    val reference: String?,
    val createdAt: Long,
    val synced: Boolean = false,
)
