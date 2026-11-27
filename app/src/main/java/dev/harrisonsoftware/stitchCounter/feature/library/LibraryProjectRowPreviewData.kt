package dev.harrisonsoftware.stitchCounter.feature.library

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.harrisonsoftware.stitchCounter.domain.model.Project
import dev.harrisonsoftware.stitchCounter.domain.model.ProjectType
import dev.harrisonsoftware.stitchCounter.ui.theme.StitchCounterV3Theme

internal const val COMPLETED_AT_PREVIEW_TIMESTAMP = 1_700_000_000_000L

internal val singleCounterProject = Project(
    id = 1,
    type = ProjectType.SINGLE,
    title = "Cable Hat with stretchy brim",
    stitchCounterNumber = 84
)

internal val doubleCounterProject = Project(
    id = 2,
    type = ProjectType.DOUBLE,
    title = "Baby Blanket with cables and fringe",
    stitchCounterNumber = 120,
    rowCounterNumber = 18
)

internal val rowAndRepeatProject = Project(
    id = 3,
    type = ProjectType.ROW_AND_REPEAT,
    title = "Lace Shawl",
    stitchCounterNumber = 36,
    rowCounterNumber = 8,
    totalRows = 72
)

internal val longTitleProject = singleCounterProject.copy(
    title = "Extra Long Cozy Winter Cable Knit Hat With Pom Pom For Grandma"
)

internal val completedProject = singleCounterProject.copy(completedAt = COMPLETED_AT_PREVIEW_TIMESTAMP)

internal val untitledProject = singleCounterProject.copy(title = "")

internal val unknownTypeProject = singleCounterProject.copy(type = ProjectType.UNKNOWN)

@Composable
internal fun PreviewProjectRow(
    project: Project,
    isSelected: Boolean = false,
    isMultiSelectMode: Boolean = false
) {
    StitchCounterV3Theme {
        Surface {
            ProjectRow(
                modifier = Modifier.padding(16.dp),
                project = project,
                isSelected = isSelected,
                isMultiSelectMode = isMultiSelectMode,
                onOpen = {},
                onSelect = {},
                onDelete = {},
                onToggleMultiSelect = {},
                onInfoClick = {}
            )
        }
    }
}

internal const val PREVIEW_PHOTO_PATH = "images/preview_photo.jpg"

internal fun Project.withPhoto(): Project = copy(imagePaths = listOf(PREVIEW_PHOTO_PATH))

@Composable
internal fun PreviewProjectRowList(projects: List<Project>) {
    StitchCounterV3Theme {
        Surface {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                projects.forEach { project ->
                    ProjectRow(
                        project = project,
                        isSelected = false,
                        isMultiSelectMode = false,
                        onOpen = {},
                        onSelect = {},
                        onDelete = {},
                        onToggleMultiSelect = {},
                        onInfoClick = {}
                    )
                }
            }
        }
    }
}
