package com.dilip.scanpay.domain

import com.dilip.scanpay.data.CartDao
import com.dilip.scanpay.data.TransactionDao
import com.dilip.scanpay.data.TransactionEntity
import com.dilip.scanpay.data.TxStatus
import com.dilip.scanpay.payment.PaymentGateway
import com.dilip.scanpay.payment.PaymentResult
import com.dilip.scanpay.sync.SyncScheduler
import kotlinx.coroutines.CancellationException
import java.util.UUID
import javax.inject.Inject

/**
 * Payment flow designed for high-volume use:
 *  1. Persist a PENDING transaction BEFORE calling the gateway (survives process death).
 *  2. Use the transaction id as an idempotency key so retries can never double-charge.
 *  3. Only clear the basket once the charge is approved.
 *  4. Approved transactions are synced to the backend by WorkManager (offline-first).
 */
class CheckoutUseCase @Inject constructor(
    private val transactions: TransactionDao,
    private val cart: CartDao,
    private val gateway: PaymentGateway,
    private val sync: SyncScheduler,
) {
    suspend operator fun invoke(totalMinor: Long): CheckoutOutcome {
        if (totalMinor <= 0) return CheckoutOutcome.Failed("Basket is empty")

        val id = UUID.randomUUID().toString()
        transactions.insert(
            TransactionEntity(id, totalMinor, TxStatus.PENDING, null, System.currentTimeMillis())
        )

        val result = try {
            gateway.charge(totalMinor, idempotencyKey = id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            transactions.updateStatus(id, TxStatus.UNKNOWN, null)
            return CheckoutOutcome.Failed("Network problem. Payment status will be verified.")
        }

        return when (result) {
            is PaymentResult.Approved -> {
                transactions.updateStatus(id, TxStatus.APPROVED, result.reference)
                cart.clear()
                sync.schedule()
                CheckoutOutcome.Success(result.reference)
            }
            is PaymentResult.Declined -> {
                transactions.updateStatus(id, TxStatus.DECLINED, null)
                CheckoutOutcome.Failed(result.reason)
            }
        }
    }
}
