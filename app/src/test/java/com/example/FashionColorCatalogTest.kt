package com.example

import com.example.data.FashionColorCatalog
import com.example.model.GarmentItem
import com.example.model.GarmentType
import com.example.model.StyleSeason
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FashionColorCatalogTest {

    @Test
    fun neutralPlusSingleAccentScoresHigh() {
        val outfit = listOf(
            GarmentItem(GarmentType.TOP, "سفید شیری", "#FAF8F5"),
            GarmentItem(GarmentType.BOTTOM, "سرمه‌ای", "#1D2B44"),
            GarmentItem(GarmentType.SHOES, "کرم استخوانی", "#EFE6D5")
        )
        val summary = FashionColorCatalog.analyzeColorHarmony(outfit, StyleSeason.ALL)
        assertTrue("Expected score >= 80, got ${summary.heuristicScore}", summary.heuristicScore >= 80)
        assertEquals("خنثی + رنگ تاکیدی", summary.harmonyLabel)
    }

    @Test
    fun tooManySaturatedColorsScoresLower() {
        val loudOutfit = listOf(
            GarmentItem(GarmentType.TOP, "قرمز کلاسیک", "#FF0000"),
            GarmentItem(GarmentType.BOTTOM, "سبز", "#00FF00"),
            GarmentItem(GarmentType.SHOES, "آبی", "#0000FF")
        )
        val summary = FashionColorCatalog.analyzeColorHarmony(loudOutfit, StyleSeason.ALL)
        assertTrue("Expected lower score for 3 primary saturated colors, got ${summary.heuristicScore}", summary.heuristicScore < 70)
    }

    @Test
    fun hexRoundTripAndClosestColorName() {
        val parsed = FashionColorCatalog.parseHexToColor("#1D2B44")
        assertEquals("#1D2B44", FashionColorCatalog.colorToHex(parsed))
        assertEquals("سرمه‌ای", FashionColorCatalog.findClosestColorName("#1D2B44"))
    }
}
