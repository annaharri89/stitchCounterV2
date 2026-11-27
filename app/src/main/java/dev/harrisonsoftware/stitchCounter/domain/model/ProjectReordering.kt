package dev.harrisonsoftware.stitchCounter.domain.model

data class ProjectSortOrderAssignment(val projectId: Int, val sortOrder: Int)

fun List<Project>.toSortOrderAssignments(): List<ProjectSortOrderAssignment> =
    map { ProjectSortOrderAssignment(projectId = it.id, sortOrder = it.sortOrder) }

fun calculateSortOrderAssignmentsAfterMove(
    displayedProjects: List<Project>,
    projectId: Int,
    toIndex: Int
): List<ProjectSortOrderAssignment> {
    val fromIndex = displayedProjects.indexOfFirst { it.id == projectId }
    if (fromIndex < 0 || fromIndex == toIndex || toIndex !in displayedProjects.indices) return emptyList()

    val reorderedProjects = displayedProjects.toMutableList().apply {
        add(toIndex, removeAt(fromIndex))
    }
    return reorderedProjects
        .mapIndexedNotNull { position, project ->
            if (project.sortOrder == position) null
            else ProjectSortOrderAssignment(projectId = project.id, sortOrder = position)
        }
}
