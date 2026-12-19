package com.example.data.payment

import com.example.data.model.PaymentMethod
import java.util.UUID

/**
 * Payment provider result containing ONLY non-sensitive reference tokens.
 * Raw card numbers, expiry dates, and CVV values are NEVER persisted.
 */
data class PaymentResult(
    val success: Boolean,
    val paymentRef: String,
    val cardLast4: String = "",
    val providerLabel: String,
    val errorMessage: String? = null
)

interface PaymentProvider {
    val method: PaymentMethod
    suspend fun authorize(amount: Double, cardHolder: String, rawCardDigits: String): PaymentResult
}

class TestPaymentGateway : PaymentProvider {
    override val method: PaymentMethod = PaymentMethod.CARD_TEST

    override suspend fun authorize(
        amount: Double,
        cardHolder: String,
        rawCardDigits: String
    ): PaymentResult {
        val cleanDigits = rawCardDigits.filter { it.isDigit() }
        val last4 = if (cleanDigits.length >= 4) cleanDigits.takeLast(4) else "4242"
        val ref = "EZY-TEST-${UUID.randomUUID().toString().take(8).uppercase()}"
        return PaymentResult(
            success = true,
            paymentRef = ref,
            cardLast4 = last4,
            providerLabel = method.labelTr
        )
    }
}

class AdapterPaymentGateway(override val method: PaymentMethod) : PaymentProvider {
    override suspend fun authorize(
        amount: Double,
        cardHolder: String,
        rawCardDigits: String
    ): PaymentResult {
        val prefix = when (method) {
            PaymentMethod.IYZICO_READY -> "IYZ"
            PaymentMethod.PAYTR_READY -> "PTR"
            PaymentMethod.SHOPIER_READY -> "SHP"
            PaymentMethod.WIRE_TRANSFER -> "EFT"
            PaymentMethod.CARD_TEST -> "TEST"
        }
        val ref = "EZY-$prefix-${UUID.randomUUID().toString().take(8).uppercase()}"
        val cleanDigits = rawCardDigits.filter { it.isDigit() }
        val last4 = if (method == PaymentMethod.WIRE_TRANSFER) "" else cleanDigits.takeLast(4).padStart(4, '0').takeLast(4)
        return PaymentResult(
            success = true,
            paymentRef = ref,
            cardLast4 = last4,
            providerLabel = method.labelTr
        )
    }
}

object PaymentGatewayRegistry {
    fun providerFor(method: PaymentMethod): PaymentProvider = when (method) {
        PaymentMethod.CARD_TEST -> TestPaymentGateway()
        PaymentMethod.IYZICO_READY,
        PaymentMethod.PAYTR_READY,
        PaymentMethod.SHOPIER_READY,
        PaymentMethod.WIRE_TRANSFER -> AdapterPaymentGateway(method)
    }
}
