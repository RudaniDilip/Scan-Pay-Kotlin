package com.dilip.scanpay

import com.dilip.scanpay.domain.CartLine
import com.dilip.scanpay.domain.Product
import com.dilip.scanpay.domain.totalMinor
import org.junit.Assert.assertEquals
import org.junit.Test

class CartMathTest {
    private val milk = Product("1", "Milk", 6_200)
    private val bread = Product("2", "Bread", 4_500)

    @Test fun emptyCartTotalsZero() {
        assertEquals(0L, emptyList<CartLine>().totalMinor())
    }

    @Test fun totalsQuantityTimesPrice() {
        val lines = listOf(CartLine(milk, 2), CartLine(bread, 1))
        assertEquals(16_900L, lines.totalMinor())
    }
}
