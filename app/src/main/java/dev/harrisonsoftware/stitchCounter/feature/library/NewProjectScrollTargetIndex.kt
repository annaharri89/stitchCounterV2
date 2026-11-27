package dev.harrisonsoftware.stitchCounter.feature.library

import dev.harrisonsoftware.stitchCounter.domain.model.ProjectSortOrder

internal fun newProjectScrollTargetIndex(sortOrder: ProjectSortOrder, projectCount: Int): Int {
    val lastIndex = (projectCount - 1).coerceAtLeast(0)
    return when (sortOrder) {
        ProjectSortOrder.DESCENDING -> 0
        ProjectSortOrder.ASCENDING, ProjectSortOrder.CUSTOM -> lastIndex
    }
}
