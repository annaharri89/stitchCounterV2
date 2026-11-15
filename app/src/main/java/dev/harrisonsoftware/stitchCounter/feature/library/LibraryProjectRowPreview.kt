package dev.harrisonsoftware.stitchCounter.feature.library

import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import dev.harrisonsoftware.stitchCounter.domain.model.Project
import dev.harrisonsoftware.stitchCounter.domain.model.ProjectType
import dev.harrisonsoftware.stitchCounter.ui.theme.StitchCounterV3Theme

@Preview(showBackground = true)
@Composable
private fun ProjectRowPreview() {
    StitchCounterV3Theme {
        Surface {
            ProjectRow(
                project = Project(
                    id = 1,
                    type = ProjectType.SINGLE,
                    title = "Cable Hat",
                    notes = "Needle size 5mm",
                    stitchCounterNumber = 84,
                    rowCounterNumber = 18,
                    totalRows = 72
                ),
                isSelected = false,
                isMultiSelectMode = false,
                isSwipeRevealed = false,
                onOpen = {},
                onSelect = {},
                onDelete = {},
                onToggleMultiSelect = {},
                onInfoClick = {}
            )
        }
    }
}
