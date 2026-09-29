package dev.harrisonsoftware.stitchCounter.feature.doublecounter

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.harrisonsoftware.stitchCounter.R
import dev.harrisonsoftware.stitchCounter.domain.model.AdjustmentAmount
import dev.harrisonsoftware.stitchCounter.domain.model.CounterState
import dev.harrisonsoftware.stitchCounter.feature.sharedComposables.BottomActionButtons
import dev.harrisonsoftware.stitchCounter.feature.sharedComposables.CounterTopBar
import dev.harrisonsoftware.stitchCounter.feature.sharedComposables.RowProgressWithLabel
import dev.harrisonsoftware.stitchCounter.ui.theme.StitchCounterV3Theme

@Composable
fun DoubleCounterPortraitLayout(
    state: DoubleCounterUiState,
    actions: DoubleCounterActions,
    topBarContent: (@Composable () -> Unit)? = null
) {
    Column(
        modifier = Modifier.padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CounterTopBar(
            title = state.title,
            topBarContent = topBarContent
        )
        RowProgressWithLabel(
            currentRowCount = state.rowCounterState.count,
            totalRows = state.totalRows,
            modifier = Modifier.fillMaxWidth()
        )

        state.displayOrder.orderedTypes.forEach { type ->
            key(type) {
                DoubleCounterPane(
                    type = type,
                    state = state,
                    actions = actions,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        BottomActionButtons(
            onResetAll = actions::resetAll,
            labelText = stringResource(R.string.action_reset_all)
        )
    }
}

@Preview
@Composable
private fun DoubleCounterPortraitPreview() {
    StitchCounterV3Theme {
        Surface(modifier = Modifier.fillMaxSize()) {
            DoubleCounterPortraitLayout(
                state = DoubleCounterUiState(
                    stitchCounterState = CounterState(
                        count = 42,
                        adjustment = AdjustmentAmount.FIVE
                    ),
                    rowCounterState = CounterState(
                        count = 10,
                        adjustment = AdjustmentAmount.ONE
                    ),
                    totalRows = 20
                ),
                actions = DoubleCounterActions.NoOp
            )
        }
    }
}

@Preview(name = "Rows first")
@Composable
private fun DoubleCounterPortraitRowsFirstPreview() {
    StitchCounterV3Theme {
        Surface(modifier = Modifier.fillMaxSize()) {
            DoubleCounterPortraitLayout(
                state = DoubleCounterUiState(
                    stitchCounterState = CounterState(
                        count = 42,
                        adjustment = AdjustmentAmount.FIVE
                    ),
                    rowCounterState = CounterState(
                        count = 10,
                        adjustment = AdjustmentAmount.ONE
                    ),
                    totalRows = 20,
                    displayOrder = DoubleCounterDisplayOrder.ROW_THEN_STITCH,
                ),
                actions = DoubleCounterActions.NoOp
            )
        }
    }
}
