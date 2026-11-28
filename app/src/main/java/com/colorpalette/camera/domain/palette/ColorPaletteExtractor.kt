package com.colorpalette.camera.domain.palette

/**
 * Extracts the most frequent representative colors from ARGB pixels.
 *
 * The implementation is platform-independent so it can be tested on the JVM.
 * RGB values are grouped into 5-bit buckets, averaged per bucket, then ranked
 * by frequency. Near-duplicate colors are removed from the final palette.
 */
object ColorPaletteExtractor {
    data class PaletteColor(
        val red: Int,
        val green: Int,
        val blue: Int,
        val population: Int
    ) {
        init {
            require(red in 0..255 && green in 0..255 && blue in 0..255)
            require(population >= 0)
        }

        val hex: String
            get() = "#%02X%02X%02X".format(red, green, blue)
    }

    private data class Bucket(
        var red: Long = 0,
        var green: Long = 0,
        var blue: Long = 0,
        var count: Int = 0
    )

    /**
     * @param pixels ARGB pixel array, such as Bitmap pixel data.
     * @param maxColors maximum number of colors to return.
     * @param minimumDistance minimum RGB Euclidean distance between returned colors.
     * Transparent and mostly-transparent pixels (alpha < 128) are ignored.
     */
    fun extract(
        pixels: IntArray,
        maxColors: Int = 5,
        minimumDistance: Double = 28.0
    ): List<PaletteColor> {
        require(maxColors > 0) { "maxColors must be positive" }
        require(minimumDistance >= 0.0) { "minimumDistance cannot be negative" }
        if (pixels.isEmpty()) return emptyList()

        val buckets = HashMap<Int, Bucket>()
        pixels.forEach { argb ->
            val alpha = (argb ushr 24) and 0xFF
            if (alpha < 128) return@forEach

            val red = (argb ushr 16) and 0xFF
            val green = (argb ushr 8) and 0xFF
            val blue = argb and 0xFF
            val key = ((red shr 3) shl 10) or ((green shr 3) shl 5) or (blue shr 3)
            val bucket = buckets.getOrPut(key) { Bucket() }
            bucket.red += red
            bucket.green += green
            bucket.blue += blue
            bucket.count++
        }

        val ranked = buckets.values
            .filter { it.count > 0 }
            .map {
                PaletteColor(
                    red = (it.red / it.count).toInt(),
                    green = (it.green / it.count).toInt(),
                    blue = (it.blue / it.count).toInt(),
                    population = it.count
                )
            }
            .sortedByDescending { it.population }

        val result = ArrayList<PaletteColor>(maxColors)
        for (candidate in ranked) {
            val sufficientlyDifferent = result.none { selected ->
                val red = (candidate.red - selected.red).toDouble()
                val green = (candidate.green - selected.green).toDouble()
                val blue = (candidate.blue - selected.blue).toDouble()
                kotlin.math.sqrt(red * red + green * green + blue * blue) < minimumDistance
            }
            if (sufficientlyDifferent) result += candidate
            if (result.size == maxColors) break
        }
        return result
    }
}
