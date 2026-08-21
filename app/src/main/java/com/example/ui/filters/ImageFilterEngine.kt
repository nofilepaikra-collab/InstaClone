package com.example.ui.filters

import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix

data class FilterPreset(
    val name: String,
    val description: String,
    val colorMatrix: ColorMatrix,
    val previewGradient: List<Long>
)

object ImageFilterEngine {

    val Normal = FilterPreset(
        name = "Normal",
        description = "Original natural colors",
        colorMatrix = ColorMatrix(),
        previewGradient = listOf(0xFF888888, 0xFF444444)
    )

    val Clarendon = FilterPreset(
        name = "Clarendon",
        description = "Intense contrast & cool highlights",
        colorMatrix = ColorMatrix(
            floatArrayOf(
                1.2f, 0.0f, 0.0f, 0.0f, 10f,
                0.0f, 1.15f, 0.0f, 0.0f, 15f,
                0.0f, 0.0f, 1.35f, 0.0f, 25f,
                0.0f, 0.0f, 0.0f, 1.0f, 0f
            )
        ),
        previewGradient = listOf(0xFF00C9FF, 0xFF92FE9D)
    )

    val Nashville = FilterPreset(
        name = "Nashville",
        description = "Warm pastel magenta & golden glow",
        colorMatrix = ColorMatrix(
            floatArrayOf(
                1.3f, 0.0f, 0.0f, 0.0f, 25f,
                0.0f, 1.05f, 0.0f, 0.0f, 10f,
                0.0f, 0.0f, 1.25f, 0.0f, 35f,
                0.0f, 0.0f, 0.0f, 1.0f, 0f
            )
        ),
        previewGradient = listOf(0xFFFF758C, 0xFFFF7EB3)
    )

    val Valencia = FilterPreset(
        name = "Valencia",
        description = "Warm vintage golden tones",
        colorMatrix = ColorMatrix(
            floatArrayOf(
                1.2f, 0.1f, 0.0f, 0.0f, 20f,
                0.1f, 1.1f, 0.0f, 0.0f, 15f,
                0.0f, 0.0f, 0.85f, 0.0f, -10f,
                0.0f, 0.0f, 0.0f, 1.0f, 0f
            )
        ),
        previewGradient = listOf(0xFFF6D365, 0xFFFDA085)
    )

    val Cyberpunk = FilterPreset(
        name = "Cyberpunk",
        description = "High tech neon cyan & electric pink",
        colorMatrix = ColorMatrix(
            floatArrayOf(
                1.4f, -0.2f, 0.1f, 0.0f, 30f,
                -0.1f, 1.0f, 0.3f, 0.0f, -10f,
                0.2f, 0.1f, 1.6f, 0.0f, 40f,
                0.0f, 0.0f, 0.0f, 1.0f, 0f
            )
        ),
        previewGradient = listOf(0xFFF72585, 0xFF4CC9F0)
    )

    val GoldenHour = FilterPreset(
        name = "Golden Hour",
        description = "Rich sunset amber & warm glow",
        colorMatrix = ColorMatrix(
            floatArrayOf(
                1.35f, 0.05f, 0.0f, 0.0f, 30f,
                0.05f, 1.15f, 0.0f, 0.0f, 15f,
                0.0f, 0.0f, 0.75f, 0.0f, -25f,
                0.0f, 0.0f, 0.0f, 1.0f, 0f
            )
        ),
        previewGradient = listOf(0xFFFF9900, 0xFFFF5E3A)
    )

    val DramaticBW = FilterPreset(
        name = "Dramatic B&W",
        description = "High contrast classic monochrome",
        colorMatrix = ColorMatrix(
            floatArrayOf(
                0.33f * 1.3f, 0.59f * 1.3f, 0.11f * 1.3f, 0.0f, -20f,
                0.33f * 1.3f, 0.59f * 1.3f, 0.11f * 1.3f, 0.0f, -20f,
                0.33f * 1.3f, 0.59f * 1.3f, 0.11f * 1.3f, 0.0f, -20f,
                0.0f, 0.0f, 0.0f, 1.0f, 0f
            )
        ),
        previewGradient = listOf(0xFF232526, 0xFF414345)
    )

    val Vintage1977 = FilterPreset(
        name = "1977 Retro",
        description = "Muted nostalgic 70s film look",
        colorMatrix = ColorMatrix(
            floatArrayOf(
                1.1f, 0.1f, 0.1f, 0.0f, 25f,
                0.1f, 1.0f, 0.1f, 0.0f, 20f,
                0.1f, 0.1f, 0.9f, 0.0f, 35f,
                0.0f, 0.0f, 0.0f, 1.0f, 0f
            )
        ),
        previewGradient = listOf(0xFFD4A373, 0xFFFAEDCD)
    )

    val EmeraldGlow = FilterPreset(
        name = "Emerald Glow",
        description = "Lush botanical greens & deep teal",
        colorMatrix = ColorMatrix(
            floatArrayOf(
                0.9f, 0.1f, 0.0f, 0.0f, -10f,
                0.0f, 1.35f, 0.1f, 0.0f, 25f,
                0.1f, 0.1f, 1.15f, 0.0f, 10f,
                0.0f, 0.0f, 0.0f, 1.0f, 0f
            )
        ),
        previewGradient = listOf(0xFF0BA360, 0xFF3CBA92)
    )

    val VividWarmth = FilterPreset(
        name = "Vivid Warmth",
        description = "Punchy saturation & tropical brightness",
        colorMatrix = ColorMatrix(
            floatArrayOf(
                1.3f, 0.0f, 0.0f, 0.0f, 15f,
                0.0f, 1.25f, 0.0f, 0.0f, 10f,
                0.0f, 0.0f, 1.1f, 0.0f, -5f,
                0.0f, 0.0f, 0.0f, 1.0f, 0f
            )
        ),
        previewGradient = listOf(0xFFFF0844, 0xFFFFB199)
    )

    val allFilters = listOf(
        Normal,
        Clarendon,
        Nashville,
        Valencia,
        Cyberpunk,
        GoldenHour,
        DramaticBW,
        Vintage1977,
        EmeraldGlow,
        VividWarmth
    )

    fun getFilterByName(name: String): FilterPreset {
        return allFilters.find { it.name.equals(name, ignoreCase = true) } ?: Normal
    }

    fun getColorFilter(
        presetName: String,
        brightness: Float = 0f, // -50 to 50
        contrast: Float = 1f,    // 0.5 to 1.5
        saturation: Float = 1f   // 0.0 to 2.0
    ): ColorFilter {
        val base = getFilterByName(presetName).colorMatrix

        // If no adjustments, return base filter
        if (brightness == 0f && contrast == 1f && saturation == 1f) {
            return ColorFilter.colorMatrix(base)
        }

        val resultMatrix = ColorMatrix()
        // Start with base
        resultMatrix.set(base)

        // Apply saturation
        if (saturation != 1f) {
            val satMatrix = ColorMatrix()
            satMatrix.setToSaturation(saturation)
            resultMatrix.timesAssign(satMatrix)
        }

        // Apply contrast & brightness
        val values = resultMatrix.values
        val t = (1.0f - contrast) / 2.0f * 255.0f + brightness
        for (i in 0 until 3) {
            for (j in 0 until 3) {
                values[i * 5 + j] *= contrast
            }
            values[i * 5 + 4] += t
        }

        return ColorFilter.colorMatrix(ColorMatrix(values))
    }
}
