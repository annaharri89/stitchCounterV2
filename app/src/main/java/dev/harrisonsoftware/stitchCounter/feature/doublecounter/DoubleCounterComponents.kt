package dev.harrisonsoftware.stitchCounter.feature.doublecounter

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import dev.harrisonsoftware.stitchCounter.domain.model.AdjustmentAmount
import dev.harrisonsoftware.stitchCounter.feature.sharedComposables.CounterView

interface DoubleCounterActions {
    fun increment(type: CounterType)
    fun decrement(type: CounterType)
    fun reset(type: CounterType)
    fun changeAdjustment(type: CounterType, value: AdjustmentAmount)
    fun setCustomAdjustmentAmount(type: CounterType, value: Int)
    fun resetAll()
    fun showCustomAdjustmentDialog(type: CounterType)
    fun dismissCustomAdjustmentDialog()
    fun updateCustomAdjustmentDialogInput(input: String)

    companion object {
        val NoOp = object : DoubleCounterActions {
            override fun increment(type: CounterType) {}
            override fun decrement(type: CounterType) {}
            override fun reset(type: CounterType) {}
            override fun changeAdjustment(type: CounterType, value: AdjustmentAmount) {}
            override fun setCustomAdjustmentAmount(type: CounterType, value: Int) {}
            override fun resetAll() {}
            override fun showCustomAdjustmentDialog(type: CounterType) {}
            override fun dismissCustomAdjustmentDialog() {}
            override fun updateCustomAdjustmentDialogInput(input: String) {}
        }
    }
}

@Composable
fun DoubleCounterPane(
    type: CounterType,
    state: DoubleCounterUiState,
    actions: DoubleCounterActions,
    modifier: Modifier = Modifier,
) {
    val counterState = state.counterStateFor(type)
    CounterView(
        modifier = modifier,
        label = stringResource(state.labelResFor(type)),
        count = counterState.count,
        selectedAdjustmentAmount = counterState.adjustment,
        customAdjustmentAmount = counterState.customAdjustmentAmount,
        onIncrement = { actions.increment(type) },
        onDecrement = { actions.decrement(type) },
        onReset = { actions.reset(type) },
        onAdjustmentClick = { actions.changeAdjustment(type, it) },
        onCustomAdjustmentAmountChange = { actions.setCustomAdjustmentAmount(type, it) },
        customAdjustmentDialogState = state.customAdjustmentDialogStateFor(type),
        onShowCustomAdjustmentDialog = { actions.showCustomAdjustmentDialog(type) },
        onDismissCustomAdjustmentDialog = actions::dismissCustomAdjustmentDialog,
        onCustomAdjustmentDialogInputChange = actions::updateCustomAdjustmentDialogInput,
    )
}
