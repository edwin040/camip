package com.colorpalette.camera.domain.palette

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ColorPaletteExtractorTest {
    @Test
    fun returnsMostFrequentColorsInDescendingPopulationOrder() {
        val red = 0xFFFF0000.toInt()
        val blue = 0xFF0000FF.toInt()
        val green = 0xFF00FF00.toInt()
        val pixels = intArrayOf(red, red, red, red, blue, blue, green)

        val result = ColorPaletteExtractor.extract(pixels, maxColors = 3)

        assertEquals(3, result.size)
        assertEquals("#FF0000", result[0].hex)
        assertEquals("#0000FF", result[1].hex)
        assertEquals("#00FF00", result[2].hex)
        assertEquals(listOf(4, 2, 1), result.map { it.population })
    }

    @Test
    fun ignoresTransparentPixels() {
        val transparentRed = 0x00FF0000
        val opaqueBlue = 0xFF0000FF.toInt()

        val result = ColorPaletteExtractor.extract(
            intArrayOf(transparentRed, transparentRed, opaqueBlue),
            maxColors = 5
        )

        assertEquals(1, result.size)
        assertEquals("#0000FF", result.single().hex)
    }

    @Test
    fun returnsEmptyForEmptyOrFullyTransparentInput() {
        assertTrue(ColorPaletteExtractor.extract(intArrayOf()).isEmpty())
        assertTrue(ColorPaletteExtractor.extract(intArrayOf(0x00FFFFFF)).isEmpty())
    }

    @Test
    fun removesNearDuplicateColors() {
        val pixels = intArrayOf(
            0xFFFF0000.toInt(),
            0xFFFF0505.toInt(),
            0xFF0000FF.toInt()
        )

        val result = ColorPaletteExtractor.extract(pixels, maxColors = 5)

        assertEquals(2, result.size)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsNonPositiveColorLimit() {
        ColorPaletteExtractor.extract(intArrayOf(0xFFFFFFFF.toInt()), maxColors = 0)
    }
}
