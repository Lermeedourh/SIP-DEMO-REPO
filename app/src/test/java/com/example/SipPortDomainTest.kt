package com.example

import com.example.data.repository.DemoCatalog
import com.example.domain.model.MoneyFormatter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SipPortDomainTest {

    @Test
    fun formatKobo_formatsNairaWithoutFloatingPoint() {
        assertEquals("₦3,000", MoneyFormatter.formatKobo(300000L))
        assertEquals("₦700", MoneyFormatter.formatKobo(70000L))
        assertEquals("₦3,250.50", MoneyFormatter.formatKobo(325050L))
        assertEquals("₦0", MoneyFormatter.formatKobo(0L))
    }

    @Test
    fun nigerianPhoneValidation_acceptsLocalAndIntlFormats() {
        assertTrue(MoneyFormatter.isValidNigerianPhone("0803 451 2098"))
        assertTrue(MoneyFormatter.isValidNigerianPhone("+2348091234567"))
        assertFalse(MoneyFormatter.isValidNigerianPhone("12345"))
        assertEquals("+234 803 451 2098", MoneyFormatter.formatNigerianPhone("08034512098"))
    }

    @Test
    fun demoCatalog_containsExpectedPilotEntities() {
        assertEquals(4, DemoCatalog.merchants.size)
        assertTrue(DemoCatalog.categories.size >= 8)
        assertTrue(DemoCatalog.products.size >= 20)
        assertTrue(DemoCatalog.products.all { it.basePriceKobo > 0L })
        val icedLatte = DemoCatalog.products.first { it.name == "Iced Caramel Latte" }
        assertEquals(300000L, icedLatte.basePriceKobo)
    }

    @Test
    fun promoCodes_haveValidMinimumSubtotals() {
        assertTrue(DemoCatalog.promoCodes.any { it.code == "SIPKANO" && it.percentOff == 10 })
        assertTrue(DemoCatalog.promoCodes.any { it.code == "FREEDEL" && it.freeDelivery })
        assertTrue(DemoCatalog.promoCodes.all { it.minSubtotalKobo >= 0L })
    }
}
