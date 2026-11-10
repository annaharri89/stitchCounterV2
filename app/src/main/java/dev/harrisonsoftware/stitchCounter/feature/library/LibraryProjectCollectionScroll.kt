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

/**
 * LazyColumn for custom project ordering.
 *
 * Item keys are the stable project id, so they never depend on sort order.
 */
@Composable
internal fun customOrderLazyColumn(
    projects: List<Project>,
    contentPadding: PaddingValues,
    verticalArrangement: Arrangement.Vertical,
    equalHeightModifier: Modifier,
    selectedProjectIds: Set<Int>,
    isMultiSelectMode: Boolean,
    currentSheet: SheetScreen?,
    onOpen: (Project) -> Unit,
    onSelect: (Project) -> Unit,
    onDelete: (Project) -> Unit,
    onToggleMultiSelect: () -> Unit,
    onInfoClick: (Project) -> Unit,
    projectSortOrder: ProjectSortOrder,
    onMoveProject: ((Project, ProjectMoveDirection) -> Unit)?
) {
    val lazyListState = rememberLazyListState()

    newProjectScrollEffect(
        projectCount = projects.size,
        isSheetOpen = currentSheet != null,
        projectSortOrder = projectSortOrder,
        firstVisibleIndex = { lazyListState.firstVisibleItemIndex },
        scrollToItem = { index -> lazyListState.scrollToItem(index) },
        animateScrollToItem = { index -> lazyListState.animateScrollToItem(index) }
    )

    LazyColumn(
        state = lazyListState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = contentPadding,
        verticalArrangement = verticalArrangement
    ) {
        itemsIndexed(projects, key = { _, project -> project.id }) { index, project ->
            libraryProjectItem(
                modifier = equalHeightModifier,
                project = project,
                selectedProjectIds = selectedProjectIds,
                isMultiSelectMode = isMultiSelectMode,
                onOpen = { onOpen(project) },
                onSelect = { onSelect(project) },
                onDelete = onDelete,
                onToggleMultiSelect = onToggleMultiSelect,
                onInfoClick = onInfoClick,
                reorderActions = projectReorderActionsOrNull(index, projects.size, project, onMoveProject)
            )
        }
    }
}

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
internal fun newProjectScrollEffect(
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

    // Sheet opened: remember how many projects existed.
    LaunchedEffect(isSheetOpen) {
        if (isSheetOpen) baselineCount = latestCount
    }

    // Sheet closed (or count changed after close): scroll if projects were added.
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
                    // Suspends until the snap has been applied, so no delay() is needed.
                    latestScrollToItem(snapTarget)
                }
                latestAnimateScrollToItem(target)
            }
            // Projects were removed; the old baseline is stale.
            projectCount < baseline -> baselineCount = null
        }
    }
}