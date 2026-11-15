package dev.harrisonsoftware.stitchCounter.feature.library

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import dev.harrisonsoftware.stitchCounter.domain.model.Project
import dev.harrisonsoftware.stitchCounter.domain.model.ProjectMoveDirection
import dev.harrisonsoftware.stitchCounter.domain.model.ProjectSortOrder
import dev.harrisonsoftware.stitchCounter.feature.navigation.SheetScreen
import kotlin.math.abs

/** If the new project is farther than this many items away, snap near it first, then animate. */
private const val NEW_PROJECT_SNAP_DISTANCE = 10

internal fun newProjectScrollTargetIndex(sortOrder: ProjectSortOrder, projectCount: Int): Int {
    val lastIndex = (projectCount - 1).coerceAtLeast(0)
    return when (sortOrder) {
        ProjectSortOrder.DESCENDING -> 0
        ProjectSortOrder.ASCENDING, ProjectSortOrder.CUSTOM -> lastIndex
    }
}

/**
 * Single owner of the "a project was just created, scroll to it" behavior.
 *
 * Projects are created in a bottom sheet, so the list isn't visible until the sheet closes.
 * We record the project count when a sheet opens; when the sheet is closed and the count is
 * higher, we scroll to the new project (snap near it if far away, then smooth-scroll).
 *
 * Effect keys are only (isSheetOpen, projectCount) — never scroll state — so a running
 * animation is never cancelled/restarted by its own scrolling.
 */
@Composable
internal fun NewProjectScrollEffect(
    projectCount: Int,
    isSheetOpen: Boolean,
    projectSortOrder: ProjectSortOrder,
    firstVisibleIndex: () -> Int,
    scrollToItem: suspend (Int) -> Unit,
    animateScrollToItem: suspend (Int) -> Unit
) {
    var baselineCount by remember { mutableStateOf<Int?>(null) }

    val latestCount by rememberUpdatedState(projectCount)
    val latestSortOrder by rememberUpdatedState(projectSortOrder)
    val latestFirstVisibleIndex by rememberUpdatedState(firstVisibleIndex)
    val latestScrollToItem by rememberUpdatedState(scrollToItem)
    val latestAnimateScrollToItem by rememberUpdatedState(animateScrollToItem)

    LaunchedEffect(isSheetOpen) {
        if (isSheetOpen) baselineCount = latestCount
    }

    LaunchedEffect(isSheetOpen, projectCount) {
        val baseline = baselineCount ?: return@LaunchedEffect
        if (isSheetOpen) return@LaunchedEffect

        when {
            projectCount > baseline -> {
                baselineCount = null
                val lastIndex = projectCount - 1
                val target = newProjectScrollTargetIndex(latestSortOrder, projectCount)

                val firstVisible = latestFirstVisibleIndex()
                if (abs(target - firstVisible) > NEW_PROJECT_SNAP_DISTANCE) {
                    val snapTarget = if (target > firstVisible) {
                        target - NEW_PROJECT_SNAP_DISTANCE
                    } else {
                        target + NEW_PROJECT_SNAP_DISTANCE
                    }.coerceIn(0, lastIndex)
                    latestScrollToItem(snapTarget)
                }
                latestAnimateScrollToItem(target)
            }
            projectCount < baseline -> baselineCount = null
        }
    }
}