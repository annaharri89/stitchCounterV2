package dev.harrisonsoftware.stitchCounter.ui.theme

import androidx.compose.material3.surfaceColorAtElevation
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class Material12SurfacesTest {

    private val light = forestFiberLightColors().withMaterial12Surfaces(isDark = false)
    private val dark = forestFiberDarkColors().withMaterial12Surfaces(isDark = true)

    private fun assertCloseTo(expectedRgb: Int, actual: Color, tolerance: Int = 3) {
        val argb = actual.toArgbRgb()
        val channelDifferences = listOf(16, 8, 0).map { shift ->
            abs(((argb shr shift) and 0xFF) - ((expectedRgb shr shift) and 0xFF))
        }
        assertTrue(
            "expected #%06X but was #%06X".format(expectedRgb, argb),
            channelDifferences.all { it <= tolerance }
        )
    }

    private fun Color.toArgbRgb(): Int =
        (((red * 255f) + 0.5f).toInt() shl 16) or (((green * 255f) + 0.5f).toInt() shl 8) or ((blue * 255f) + 0.5f).toInt()

    @Test
    fun `light surface and background use the Material 3 1_2 baseline`() {
        assertEquals(Color(0xFFFFFBFE), light.surface)
        assertEquals(Color(0xFFFFFBFE), light.background)
        assertEquals(Color(0xFF1C1B1F), light.onSurface)
    }

    @Test
    fun `dark surface and background use the Material 3 1_2 baseline`() {
        assertEquals(Color(0xFF1C1B1F), dark.surface)
        assertEquals(Color(0xFF1C1B1F), dark.background)
        assertEquals(Color(0xFFE6E1E5), dark.onSurface)
    }

    @Test
    fun `theme specific roles are preserved`() {
        assertEquals(forestFiberLightColors().primary, light.primary)
        assertEquals(forestFiberDarkColors().primaryContainer, dark.primaryContainer)
    }

    @Test
    fun `light elevated card color matches the pre 1_3 screenshot`() {
        assertCloseTo(0xF2F1F2, light.surfaceColorAtElevation(ELEVATED_CARD_ELEVATION))
    }

    @Test
    fun `light surface container matches the pre 1_3 tab bar`() {
        assertCloseTo(0xF0EFEF, light.surfaceContainer)
    }

    @Test
    fun `dark elevated card color matches the pre 1_3 screenshot`() {
        assertCloseTo(0x242627, dark.surfaceColorAtElevation(ELEVATED_CARD_ELEVATION))
    }

    @Test
    fun `dark surface container matches the pre 1_3 tab bar`() {
        assertCloseTo(0x252829, dark.surfaceContainer)
    }

    @Test
    fun `container roles follow the old tonal elevation levels`() {
        assertEquals(light.surfaceColorAtElevation(1.dp), light.surfaceContainerLow)
        assertEquals(light.surfaceColorAtElevation(3.dp), light.surfaceContainer)
        assertEquals(light.surfaceColorAtElevation(6.dp), light.surfaceContainerHigh)
    }

    @Test
    fun `highest container keeps the old surface variant look`() {
        assertEquals(light.surfaceVariant, light.surfaceContainerHighest)
        assertEquals(dark.surfaceVariant, dark.surfaceContainerHighest)
    }
}
