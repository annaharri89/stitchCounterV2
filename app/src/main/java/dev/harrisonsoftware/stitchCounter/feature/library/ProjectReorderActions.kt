package dev.harrisonsoftware.stitchCounter.feature.library

data class ProjectReorderActions(
    val canMoveUp: Boolean,
    val canMoveDown: Boolean,
    val onMoveUp: () -> Unit,
    val onMoveDown: () -> Unit
)

internal fun projectReorderActions(
    projectIndex: Int,
    projectCount: Int,
    onMoveToIndex: (Int) -> Unit
): ProjectReorderActions = ProjectReorderActions(
    canMoveUp = projectIndex > 0,
    canMoveDown = projectIndex < projectCount - 1,
    onMoveUp = { onMoveToIndex(projectIndex - 1) },
    onMoveDown = { onMoveToIndex(projectIndex + 1) }
)
