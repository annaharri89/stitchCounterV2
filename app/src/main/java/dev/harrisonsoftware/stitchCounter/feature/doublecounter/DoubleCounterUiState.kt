package dev.harrisonsoftware.stitchCounter.feature.doublecounter

import androidx.annotation.StringRes
import dev.harrisonsoftware.stitchCounter.R
import dev.harrisonsoftware.stitchCounter.domain.model.CounterState
import dev.harrisonsoftware.stitchCounter.feature.sharedComposables.CustomAdjustmentDialogState

enum class CounterType {
    STITCH,
    ROW,
}

enum class DoubleCounterDisplayOrder {
    STITCH_THEN_ROW,
    ROW_THEN_STITCH,
    ;

    val orderedTypes: List<CounterType>
        get() = when (this) {
            STITCH_THEN_ROW -> listOf(CounterType.STITCH, CounterType.ROW)
            ROW_THEN_STITCH -> listOf(CounterType.ROW, CounterType.STITCH)
        }

    companion object {
        fun fromShowRowsFirst(showRowsFirst: Boolean): DoubleCounterDisplayOrder =
            if (showRowsFirst) ROW_THEN_STITCH else STITCH_THEN_ROW
    }
}

data class DoubleCounterUiState(
    val id: Int = 0,
    val title: String = "",
    val stitchCounterState: CounterState = CounterState(),
    val rowCounterState: CounterState = CounterState(),
    val totalRows: Int = 0,
    val totalStitchesEver: Int = 0,
    val displayOrder: DoubleCounterDisplayOrder = DoubleCounterDisplayOrder.STITCH_THEN_ROW,
    val shouldShowCustomAdjustmentTip: Boolean = false,
    val forceCounterScreensOn: Boolean = false,
    val counterHapticFeedbackEnabled: Boolean = true,
    val activeCustomAdjustmentDialogCounterType: CounterType? = null,
    val customAdjustmentDialogInput: String = "",
    @StringRes val loadError: Int? = null,
) {
    fun customAdjustmentDialogStateFor(counterType: CounterType) = CustomAdjustmentDialogState(
        isVisible = activeCustomAdjustmentDialogCounterType == counterType,
        input = customAdjustmentDialogInput,
    )

    fun counterStateFor(type: CounterType): CounterState = when (type) {
        CounterType.STITCH -> stitchCounterState
        CounterType.ROW -> rowCounterState
    }

    @StringRes
    fun labelResFor(type: CounterType): Int = when (type) {
        CounterType.STITCH -> R.string.counter_type_stitches
        CounterType.ROW -> R.string.counter_type_rows_rounds
    }

    val rowProgress: Float? = if (totalRows > 0) {
        (rowCounterState.count.toFloat() / totalRows.toFloat()).coerceIn(0f, 1f)
    } else {
        null
    }
}
