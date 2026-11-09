package dev.harrisonsoftware.stitchCounter.domain.model

data class ProjectSortOrderAssignment(val projectId: Int, val sortOrder: Int)

fun calculateSortOrderAssignmentsAfterMove(
    projectsInCustomOrder: List<Project>,
    projectId: Int,
    direction: ProjectMoveDirection
): List<ProjectSortOrderAssignment> {
    val fromIndex = projectsInCustomOrder.indexOfFirst { it.id == projectId }
    val toIndex = fromIndex + direction.indexOffset
    if (fromIndex < 0 || toIndex !in projectsInCustomOrder.indices) return emptyList()

    val reorderedProjects = projectsInCustomOrder.toMutableList().apply {
        add(toIndex, removeAt(fromIndex))
    }
    return reorderedProjects
        .mapIndexedNotNull { position, project ->
            if (project.sortOrder == position) null
            else ProjectSortOrderAssignment(projectId = project.id, sortOrder = position)
        }
}
