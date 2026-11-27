package dev.harrisonsoftware.stitchCounter.feature.library

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import android.content.res.Configuration as AndroidConfiguration
import androidx.compose.ui.unit.dp
import dev.harrisonsoftware.stitchCounter.domain.model.Project
import dev.harrisonsoftware.stitchCounter.domain.model.ProjectSortOrder
import dev.harrisonsoftware.stitchCounter.feature.navigation.SheetScreen

internal fun shouldEqualizeLibraryProjectHeights(isLandscape: Boolean): Boolean = isLandscape

internal fun tallestLibraryProjectHeightRememberKey(isMultiSelectMode: Boolean): Boolean =
    isMultiSelectMode

@Composable
internal fun LibraryProjectCollection(
    projects: List<Project>,
    selectedProjectIds: Set<Int>,
    isMultiSelectMode: Boolean,
    currentSheet: SheetScreen?,
    contentPadding: PaddingValues,
    projectSortOrder: ProjectSortOrder = ProjectSortOrder.ASCENDING,
    onOpen: (Project) -> Unit,
    onSelect: (Project) -> Unit,
    onDelete: (Project) -> Unit,
    onToggleMultiSelect: () -> Unit,
    onInfoClick: (Project) -> Unit,
    onMoveProject: (projectId: Int, toIndex: Int) -> Unit
) {
    val scrollResetTracker = remember { ScrollResetTracker(projectSortOrder) }
    val isLandscape = LocalConfiguration.current.orientation == AndroidConfiguration.ORIENTATION_LANDSCAPE

    // Hoisted OUTSIDE the key block so landscape item heights aren't re-measured from 0
    // when the sort order changes.
    val tallestProjectHeightPx = remember(tallestLibraryProjectHeightRememberKey(isMultiSelectMode)) {
        mutableStateOf(0)
    }

    // A sort change disposes and recreates the list (and its scroll state) in the SAME
    // composition pass that receives the new order. The first frame shown is therefore
    // new order + item 0: no old scroll position is ever applied to the new order.
    // Items are keyed by project.id only, so keys never depend on sort order.
    key(scrollResetTracker.resetTokenFor(projectSortOrder)) {
        LibraryCollectionContent(
            projects = projects,
            selectedProjectIds = selectedProjectIds,
            isMultiSelectMode = isMultiSelectMode,
            currentSheet = currentSheet,
            contentPadding = contentPadding,
            isLandscape = isLandscape,
            projectSortOrder = projectSortOrder,
            tallestProjectHeightPx = tallestProjectHeightPx,
            onOpen = onOpen,
            onSelect = onSelect,
            onDelete = onDelete,
            onToggleMultiSelect = onToggleMultiSelect,
            onInfoClick = onInfoClick,
            onMoveProject = { projectId, toIndex ->
                scrollResetTracker.expectSwitchToCustomWithoutReset(projectSortOrder)
                onMoveProject(projectId, toIndex)
            }
        )
    }
}

@Composable
internal fun LibraryProjectItem(
    modifier: Modifier = Modifier,
    project: Project,
    selectedProjectIds: Set<Int>,
    isMultiSelectMode: Boolean,
    onOpen: (Project) -> Unit,
    onSelect: (Project) -> Unit,
    onDelete: (Project) -> Unit,
    onToggleMultiSelect: () -> Unit,
    onInfoClick: (Project) -> Unit,
    reorderActions: ProjectReorderActions,
    dragHandleModifier: Modifier
) {
    SwipeableProjectRow(
        modifier = modifier,
        project = project,
        isSelected = selectedProjectIds.contains(project.id),
        isMultiSelectMode = isMultiSelectMode,
        onOpen = { onOpen(project) },
        onSelect = { onSelect(project) },
        onDelete = { onDelete(project) },
        onToggleMultiSelect = onToggleMultiSelect,
        onInfoClick = { onInfoClick(project) },
        reorderActions = reorderActions,
        dragHandleModifier = dragHandleModifier
    )
}
