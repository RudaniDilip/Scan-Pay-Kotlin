package com.dilip.scanpay.domain

import java.text.NumberFormat
import java.util.Locale

data class Product(val barcode: String, val name: String, val priceMinor: Long)

data class CartLine(val product: Product, val qty: Int) {
    val totalMinor: Long get() = product.priceMinor * qty
}

fun List<CartLine>.totalMinor(): Long = sumOf { it.totalMinor }

fun Long.asMoney(): String =
    NumberFormat.getCurrencyInstance(Locale.forLanguageTag("en-IN")).format(this / 100.0)

sealed interface ScanResult {
    data class Added(val name: String) : ScanResult
    data class NotFound(val code: String) : ScanResult
}

sealed interface CheckoutOutcome {
    data class Success(val reference: String) : CheckoutOutcome
    data class Failed(val reason: String) : CheckoutOutcome
}
