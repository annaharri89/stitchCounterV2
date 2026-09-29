package dev.harrisonsoftware.stitchCounter.feature.doublecounter

import org.junit.Assert.assertEquals
import org.junit.Test

class DoubleCounterDisplayOrderTest {

    @Test
    fun `stitch then row orders stitch before row`() {
        assertEquals(
            listOf(CounterType.STITCH, CounterType.ROW),
            DoubleCounterDisplayOrder.STITCH_THEN_ROW.orderedTypes
        )
    }

    @Test
    fun `row then stitch orders row before stitch`() {
        assertEquals(
            listOf(CounterType.ROW, CounterType.STITCH),
            DoubleCounterDisplayOrder.ROW_THEN_STITCH.orderedTypes
        )
    }

    @Test
    fun `fromShowRowsFirst false maps to stitch then row`() {
        assertEquals(
            DoubleCounterDisplayOrder.STITCH_THEN_ROW,
            DoubleCounterDisplayOrder.fromShowRowsFirst(false)
        )
    }

    @Test
    fun `fromShowRowsFirst true maps to row then stitch`() {
        assertEquals(
            DoubleCounterDisplayOrder.ROW_THEN_STITCH,
            DoubleCounterDisplayOrder.fromShowRowsFirst(true)
        )
    }
}
