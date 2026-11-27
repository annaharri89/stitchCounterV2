package dev.harrisonsoftware.stitchCounter.feature.library

import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview

@Preview(name = "Single counter", showBackground = true)
@Composable
private fun SingleCounterRowPreview() = PreviewProjectRow(singleCounterProject)

@Preview(name = "Double counter", showBackground = true)
@Composable
private fun DoubleCounterRowPreview() = PreviewProjectRow(doubleCounterProject)

@Preview(name = "Row and repeat", showBackground = true)
@Composable
private fun RowAndRepeatRowPreview() = PreviewProjectRow(rowAndRepeatProject)

@Preview(name = "Completed badge", showBackground = true)
@Composable
private fun CompletedRowPreview() = PreviewProjectRow(completedProject)

@Preview(name = "Long title truncates", showBackground = true)
@Composable
private fun LongTitleRowPreview() = PreviewProjectRow(longTitleProject)

@Preview(name = "Untitled project", showBackground = true)
@Composable
private fun UntitledRowPreview() = PreviewProjectRow(untitledProject)

@Preview(name = "Unknown type", showBackground = true)
@Composable
private fun UnknownTypeRowPreview() = PreviewProjectRow(unknownTypeProject)

@Preview(name = "Multi-select: unselected, no handle or buttons", showBackground = true)
@Composable
private fun MultiSelectUnselectedRowPreview() =
    PreviewProjectRow(singleCounterProject, isMultiSelectMode = true)

@Preview(name = "Multi-select: selected", showBackground = true)
@Composable
private fun MultiSelectSelectedRowPreview() =
    PreviewProjectRow(singleCounterProject, isSelected = true, isMultiSelectMode = true)

@Preview(name = "Font scale 200%, long title, completed", showBackground = true, fontScale = 2f)
@Composable
private fun LargeFontRowPreview() =
    PreviewProjectRow(longTitleProject.copy(completedAt = COMPLETED_AT_PREVIEW_TIMESTAMP))

@Preview(name = "Font scale 200%, row and repeat", showBackground = true, fontScale = 2f)
@Composable
private fun LargeFontRowAndRepeatPreview() = PreviewProjectRow(rowAndRepeatProject)

@Preview(name = "Dark theme", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun DarkRowPreview() = PreviewProjectRow(completedProject)

@Preview(name = "Narrow screen 320dp", showBackground = true, widthDp = 320)
@Composable
private fun NarrowScreenRowPreview() = PreviewProjectRow(longTitleProject)

@Preview(name = "Library list: mixed cards", showBackground = true)
@Composable
private fun MixedLibraryListPreview() = PreviewProjectRowList(
    listOf(singleCounterProject, completedProject, doubleCounterProject, rowAndRepeatProject)
)
