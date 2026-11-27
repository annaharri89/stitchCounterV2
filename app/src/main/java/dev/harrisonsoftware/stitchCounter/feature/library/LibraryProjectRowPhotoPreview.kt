package dev.harrisonsoftware.stitchCounter.feature.library

import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview

@Preview(name = "Photo: single counter", showBackground = true)
@Composable
private fun SingleCounterPhotoRowPreview() = PreviewProjectRow(singleCounterProject.withPhoto())

@Preview(name = "Photo: double counter", showBackground = true)
@Composable
private fun DoubleCounterPhotoRowPreview() = PreviewProjectRow(doubleCounterProject.withPhoto())

@Preview(name = "Photo: row and repeat", showBackground = true)
@Composable
private fun RowAndRepeatPhotoRowPreview() = PreviewProjectRow(rowAndRepeatProject.withPhoto())

@Preview(name = "Photo: completed badge", showBackground = true)
@Composable
private fun CompletedPhotoRowPreview() = PreviewProjectRow(completedProject.withPhoto())

@Preview(name = "Photo: long title truncates", showBackground = true)
@Composable
private fun LongTitlePhotoRowPreview() = PreviewProjectRow(longTitleProject.withPhoto())

@Preview(name = "Photo: untitled project", showBackground = true)
@Composable
private fun UntitledPhotoRowPreview() = PreviewProjectRow(untitledProject.withPhoto())

@Preview(name = "Photo: unknown type", showBackground = true)
@Composable
private fun UnknownTypePhotoRowPreview() = PreviewProjectRow(unknownTypeProject.withPhoto())

@Preview(name = "Photo, multi-select: unselected, photo replaced by checkbox", showBackground = true)
@Composable
private fun MultiSelectUnselectedPhotoRowPreview() =
    PreviewProjectRow(singleCounterProject.withPhoto(), isMultiSelectMode = true)

@Preview(name = "Photo, multi-select: selected", showBackground = true)
@Composable
private fun MultiSelectSelectedPhotoRowPreview() =
    PreviewProjectRow(singleCounterProject.withPhoto(), isSelected = true, isMultiSelectMode = true)

@Preview(name = "Photo: font scale 200%, long title, completed", showBackground = true, fontScale = 2f)
@Composable
private fun LargeFontPhotoRowPreview() =
    PreviewProjectRow(longTitleProject.copy(completedAt = COMPLETED_AT_PREVIEW_TIMESTAMP).withPhoto())

@Preview(name = "Photo: font scale 200%, row and repeat", showBackground = true, fontScale = 2f)
@Composable
private fun LargeFontRowAndRepeatPhotoPreview() = PreviewProjectRow(rowAndRepeatProject.withPhoto())

@Preview(name = "Photo: dark theme", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun DarkPhotoRowPreview() = PreviewProjectRow(completedProject.withPhoto())

@Preview(name = "Photo: narrow screen 320dp", showBackground = true, widthDp = 320)
@Composable
private fun NarrowScreenPhotoRowPreview() = PreviewProjectRow(longTitleProject.withPhoto())

@Preview(name = "Photo: library list, mixed cards", showBackground = true)
@Composable
private fun MixedLibraryListPhotoPreview() = PreviewProjectRowList(
    listOf(
        singleCounterProject.withPhoto(),
        completedProject.withPhoto(),
        doubleCounterProject,
        rowAndRepeatProject.withPhoto()
    )
)
