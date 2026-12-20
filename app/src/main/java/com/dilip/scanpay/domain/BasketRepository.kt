package com.dilip.scanpay.domain

import com.dilip.scanpay.data.CartDao
import com.dilip.scanpay.data.ProductDao
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BasketRepository @Inject constructor(
    private val products: ProductDao,
    private val cart: CartDao,
) {
    fun observeLines(): Flow<List<CartLine>> = cart.observe().map { rows ->
        rows.map { CartLine(Product(it.barcode, it.name, it.priceMinor), it.qty) }
    }

    suspend fun addByBarcode(code: String): ScanResult {
        val product = products.find(code.trim()) ?: return ScanResult.NotFound(code)
        cart.changeQty(product.barcode, +1)
        return ScanResult.Added(product.name)
    }

    suspend fun changeQty(barcode: String, delta: Int) = cart.changeQty(barcode, delta)
}
