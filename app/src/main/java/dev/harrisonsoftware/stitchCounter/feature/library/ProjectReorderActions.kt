package dev.harrisonsoftware.stitchCounter.feature.library

import dev.harrisonsoftware.stitchCounter.domain.model.Project
import dev.harrisonsoftware.stitchCounter.domain.model.ProjectMoveDirection

data class ProjectReorderActions(
    val canMoveUp: Boolean,
    val canMoveDown: Boolean,
    val onMoveUp: () -> Unit,
    val onMoveDown: () -> Unit
)

internal fun projectReorderActionsOrNull(
    projectIndex: Int,
    projectCount: Int,
    project: Project,
    onMoveProject: ((Project, ProjectMoveDirection) -> Unit)?
): ProjectReorderActions? = onMoveProject?.let { moveProject ->
    ProjectReorderActions(
        canMoveUp = projectIndex > 0,
        canMoveDown = projectIndex < projectCount - 1,
        onMoveUp = { moveProject(project, ProjectMoveDirection.UP) },
        onMoveDown = { moveProject(project, ProjectMoveDirection.DOWN) }
    )
}
