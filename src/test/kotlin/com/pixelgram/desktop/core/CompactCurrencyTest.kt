package com.pixelgram.desktop.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CompactCurrencyTest {
    @Test fun hryvniaInMessagesAndComposer() {
        for (text in listOf("2к грн", "2к гривен", "2K UAH", "₴2к")) {
            val price = ChatRates.amounts(text).single()
            assertEquals("UAH", price.code)
            assertEquals("2000", price.amount.toPlainString())
            assertEquals(text.indices, price.range)
            assertEquals(price, ChatRates.expression("$text="))
        }
        assertEquals("1234", ChatRates.amounts("1,234к грн").single().amount.toPlainString())
        assertEquals("KZT", ChatRates.amounts("1KZT").single().code)
        assertTrue(ChatRates.amounts("4K видео, 1кг и 3квартиры").isEmpty())
    }
}
