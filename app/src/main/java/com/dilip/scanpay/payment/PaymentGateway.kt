package com.dilip.scanpay.payment

import kotlinx.coroutines.delay
import java.util.UUID
import javax.inject.Inject

sealed interface PaymentResult {
    data class Approved(val reference: String) : PaymentResult
    data class Declined(val reason: String) : PaymentResult
}

/** Abstraction over a payment SDK (Stripe, Paytm, a POS terminal SDK...). Swap the binding in DI. */
interface PaymentGateway {
    suspend fun charge(amountMinor: Long, idempotencyKey: String): PaymentResult
}

/** Simulated gateway for the demo. Declines anything above Rs 50,000 to exercise the failure path. */
class SimulatedGateway @Inject constructor() : PaymentGateway {
    override suspend fun charge(amountMinor: Long, idempotencyKey: String): PaymentResult {
        delay(800)
        return if (amountMinor > 5_000_000) {
            PaymentResult.Declined("Amount exceeds card limit")
        } else {
            PaymentResult.Approved("SIM-" + UUID.randomUUID().toString().take(8).uppercase())
        }
    }
}
