package dev.harrisonsoftware.stitchCounter.feature.doublecounter

import org.junit.Assert.assertEquals
import org.junit.Test
import dev.harrisonsoftware.stitchCounter.R
import dev.harrisonsoftware.stitchCounter.domain.model.CounterState

class DoubleCounterUiStateTest {

    @Test
    fun `counterStateFor returns stitch and row states`() {
        val state = DoubleCounterUiState(
            stitchCounterState = CounterState(count = 3),
            rowCounterState = CounterState(count = 7),
        )

        assertEquals(3, state.counterStateFor(CounterType.STITCH).count)
        assertEquals(7, state.counterStateFor(CounterType.ROW).count)
    }

    @Test
    fun `labelResFor maps counter types to string resources`() {
        val state = DoubleCounterUiState()

        assertEquals(R.string.counter_type_stitches, state.labelResFor(CounterType.STITCH))
        assertEquals(R.string.counter_type_rows_rounds, state.labelResFor(CounterType.ROW))
    }
}
