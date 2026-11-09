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
import dev.harrisonsoftware.stitchCounter.domain.model.ProjectMoveDirection
import dev.harrisonsoftware.stitchCounter.domain.model.ProjectSortOrder
import dev.harrisonsoftware.stitchCounter.feature.navigation.SheetScreen

internal fun shouldEqualizeLibraryProjectHeights(isLandscape: Boolean): Boolean = isLandscape

internal fun tallestLibraryProjectHeightRememberKey(isMultiSelectMode: Boolean): Boolean =
    isMultiSelectMode

@Composable
internal fun libraryProjectCollection(
    projects: List<Project>,
    selectedProjectIds: Set<Int>,
    isMultiSelectMode: Boolean,
    currentSheet: SheetScreen?,
    contentPadding: PaddingValues,
    projectSortOrder: ProjectSortOrder = ProjectSortOrder.ASCENDING,
    isCustomOrderMode: Boolean = false,
    onOpen: (Project) -> Unit,
    onSelect: (Project) -> Unit,
    onDelete: (Project) -> Unit,
    onToggleMultiSelect: () -> Unit,
    onInfoClick: (Project) -> Unit,
    onMoveProject: ((Project, ProjectMoveDirection) -> Unit)? = null
) {
    val isLandscape = LocalConfiguration.current.orientation == AndroidConfiguration.ORIENTATION_LANDSCAPE

    if (isCustomOrderMode && !isLandscape) {
        customOrderLazyColumn(
            projects = projects,
            contentPadding = contentPadding,
            verticalArrangement = Arrangement.spacedBy(PROJECT_SPACING),
            equalHeightModifier = Modifier,
            selectedProjectIds = selectedProjectIds,
            isMultiSelectMode = isMultiSelectMode,
            currentSheet = currentSheet,
            onOpen = { project -> onOpen(project) },
            onSelect = { project -> onSelect(project) },
            onDelete = { project -> onDelete(project) },
            onToggleMultiSelect = onToggleMultiSelect,
            onInfoClick = { project -> onInfoClick(project) },
            projectSortOrder = projectSortOrder,
            onMoveProject = onMoveProject
        )
    } else {
        standardLibraryCollection(
            projects = projects,
            selectedProjectIds = selectedProjectIds,
            isMultiSelectMode = isMultiSelectMode,
            currentSheet = currentSheet,
            contentPadding = contentPadding,
            isLandscape = isLandscape,
            projectSortOrder = projectSortOrder,
            onOpen = { project -> onOpen(project) },
            onSelect = { project -> onSelect(project) },
            onDelete = { project -> onDelete(project) },
            onToggleMultiSelect = onToggleMultiSelect,
            onInfoClick = { project -> onInfoClick(project) },
            onMoveProject = onMoveProject
        )
    }
}

@Composable
private fun standardLibraryCollection(
    projects: List<Project>,
    selectedProjectIds: Set<Int>,
    isMultiSelectMode: Boolean,
    currentSheet: SheetScreen?,
    contentPadding: PaddingValues,
    isLandscape: Boolean,
    projectSortOrder: ProjectSortOrder,
    onOpen: (Project) -> Unit,
    onSelect: (Project) -> Unit,
    onDelete: (Project) -> Unit,
    onToggleMultiSelect: () -> Unit,
    onInfoClick: (Project) -> Unit,
    onMoveProject: ((Project, ProjectMoveDirection) -> Unit)?
) {
    // Hoisted OUTSIDE the key block so landscape item heights aren't re-measured from 0
    // when the sort order changes.
    val tallestProjectHeightPx = remember(tallestLibraryProjectHeightRememberKey(isMultiSelectMode)) {
        mutableStateOf(0)
    }

    // A sort change disposes and recreates the list (and its scroll state) in the SAME
    // composition pass that receives the new order. The first frame shown is therefore
    // new order + item 0: no old scroll position is ever applied to the new order.
    // Items are keyed by project.id only, so keys never depend on sort order.
    key(projectSortOrder) {
        standardLibraryCollectionContent(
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
            onMoveProject = onMoveProject
        )
    }
}

@Composable
private fun standardLibraryCollectionContent(
    projects: List<Project>,
    selectedProjectIds: Set<Int>,
    isMultiSelectMode: Boolean,
    currentSheet: SheetScreen?,
    contentPadding: PaddingValues,
    isLandscape: Boolean,
    projectSortOrder: ProjectSortOrder,
    tallestProjectHeightPx: MutableState<Int>,
    onOpen: (Project) -> Unit,
    onSelect: (Project) -> Unit,
    onDelete: (Project) -> Unit,
    onToggleMultiSelect: () -> Unit,
    onInfoClick: (Project) -> Unit,
    onMoveProject: ((Project, ProjectMoveDirection) -> Unit)?
) {
    val lazyListState = rememberLazyListState()
    val lazyGridState = rememberLazyGridState()

    newProjectScrollEffect(
        projectCount = projects.size,
        isSheetOpen = currentSheet != null,
        projectSortOrder = projectSortOrder,
        firstVisibleIndex = {
            if (isLandscape) lazyGridState.firstVisibleItemIndex
            else lazyListState.firstVisibleItemIndex
        },
        scrollToItem = { index ->
            if (isLandscape) lazyGridState.scrollToItem(index)
            else lazyListState.scrollToItem(index)
        },
        animateScrollToItem = { index ->
            if (isLandscape) lazyGridState.animateScrollToItem(index)
            else lazyListState.animateScrollToItem(index)
        }
    )

    val equalHeightModifier = if (isLandscape && shouldEqualizeLibraryProjectHeights(isLandscape)) {
        Modifier
            .heightIn(min = with(LocalDensity.current) { tallestProjectHeightPx.value.toDp() })
            .onSizeChanged { size ->
                if (size.height > tallestProjectHeightPx.value) {
                    tallestProjectHeightPx.value = size.height
                }
            }
    } else {
        Modifier
    }

    if (isLandscape) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(LANDSCAPE_GRID_COLUMN_COUNT),
            state = lazyGridState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = contentPadding,
            horizontalArrangement = Arrangement.spacedBy(PROJECT_SPACING),
            verticalArrangement = Arrangement.spacedBy(PROJECT_SPACING)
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
    } else {
        LazyColumn(
            state = lazyListState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = contentPadding,
            verticalArrangement = Arrangement.spacedBy(PROJECT_SPACING)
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
}

@Composable
internal fun libraryProjectItem(
    modifier: Modifier = Modifier,
    project: Project,
    selectedProjectIds: Set<Int>,
    isMultiSelectMode: Boolean,
    onOpen: (Project) -> Unit,
    onSelect: (Project) -> Unit,
    onDelete: (Project) -> Unit,
    onToggleMultiSelect: () -> Unit,
    onInfoClick: (Project) -> Unit,
    reorderActions: ProjectReorderActions? = null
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
        reorderActions = reorderActions
    )
}

private val PROJECT_SPACING = 12.dp
private const val LANDSCAPE_GRID_COLUMN_COUNT = 2