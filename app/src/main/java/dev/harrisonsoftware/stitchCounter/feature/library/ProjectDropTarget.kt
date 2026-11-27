package dev.harrisonsoftware.stitchCounter.feature.library

internal fun projectDropTargetIndexOrNull(
    orderBeforeDrag: List<Int>,
    orderAfterDrag: List<Int>,
    projectId: Int
): Int? {
    val toIndex = orderAfterDrag.indexOf(projectId)
    return toIndex.takeIf { it >= 0 && it != orderBeforeDrag.indexOf(projectId) }
}
