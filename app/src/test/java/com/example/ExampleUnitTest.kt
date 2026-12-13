package com.example

import com.example.data.model.CurrencyMode
import com.example.data.model.ProductCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun addition_isCorrect() {
        assertEquals(4, 2 + 2)
    }

    @Test
    fun catalog_contains_canva_gemini_and_duo() {
        val ids = ProductCatalog.products.map { it.id }
        assertTrue(ids.contains("canva_pro"))
        assertTrue(ids.contains("gemini_pro"))
        assertTrue(ids.contains("creative_duo"))
    }

    @Test
    fun plans_format_prices_for_both_currencies() {
        val canva = ProductCatalog.findProduct("canva_pro")!!
        val firstPlan = canva.startingPlan
        assertTrue(firstPlan.formattedPrice(CurrencyMode.DZD).contains("د.ج"))
        assertTrue(firstPlan.formattedPrice(CurrencyMode.USD).startsWith("$"))
    }
}
