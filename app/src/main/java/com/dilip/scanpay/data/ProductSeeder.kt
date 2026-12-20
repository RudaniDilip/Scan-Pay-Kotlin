package com.dilip.scanpay.data

import javax.inject.Inject
import javax.inject.Singleton

/** Seeds a tiny catalogue. Prices are in minor units (paise). Generate QR/EAN codes from these barcodes to test. */
@Singleton
class ProductSeeder @Inject constructor(private val dao: ProductDao) {
    suspend fun seedIfEmpty() {
        if (dao.count() > 0) return
        dao.insertAll(
            listOf(
                ProductEntity("8901000000011", "Milk 1L", 6_200),
                ProductEntity("8901000000028", "Brown Bread", 4_500),
                ProductEntity("8901000000035", "Eggs (12 pack)", 9_000),
                ProductEntity("8901000000042", "Basmati Rice 5kg", 38_000),
                ProductEntity("8901000000059", "Masala Tea 250g", 14_500),
                ProductEntity("8901000000066", "Dark Chocolate", 12_000),
            )
        )
    }
}
