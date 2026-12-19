package com.example

import com.example.data.model.PaymentMethod
import com.example.data.model.Product
import com.example.data.payment.PaymentGatewayRegistry
import com.example.ui.components.formatTry
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EzyYoUnitTest {

    @Test
    fun discountPercent_calculatedCorrectly() {
        val product = Product(price = 750.0, oldPrice = 1000.0)
        assertEquals(25, product.discountPercent)

        val noDiscount = Product(price = 500.0, oldPrice = 500.0)
        assertEquals(0, noDiscount.discountPercent)
    }

    @Test
    fun paymentGateway_neverExposesFullCardNumber() = runTest {
        val provider = PaymentGatewayRegistry.providerFor(PaymentMethod.CARD_TEST)
        val result = provider.authorize(
            amount = 1499.90,
            cardHolder = "Test User",
            rawCardDigits = "4242424242428899"
        )
        assertTrue(result.success)
        assertEquals("8899", result.cardLast4)
        assertFalse(result.paymentRef.contains("42424242"))
    }

    @Test
    fun wireTransfer_hasEmptyCardLast4() = runTest {
        val provider = PaymentGatewayRegistry.providerFor(PaymentMethod.WIRE_TRANSFER)
        val result = provider.authorize(500.0, "Test", "")
        assertTrue(result.success)
        assertEquals("", result.cardLast4)
        assertTrue(result.paymentRef.startsWith("EZY-EFT-"))
    }

    @Test
    fun formatTry_formatsTurkishCurrencySuffix() {
        val formatted = formatTry(2499.0)
        assertTrue(formatted.endsWith("TL"))
        assertTrue(formatted.contains("2.499"))
    }
}
