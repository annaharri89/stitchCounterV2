package dev.harrisonsoftware.stitchCounter.feature.library

import androidx.compose.foundation.ExperimentalFoundationApi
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import dev.harrisonsoftware.stitchCounter.domain.model.Project
import dev.harrisonsoftware.stitchCounter.domain.model.ProjectSortOrder
import dev.harrisonsoftware.stitchCounter.feature.navigation.SheetScreen
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyGridState
import sh.calvin.reorderable.rememberReorderableLazyListState

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun LibraryCollectionContent(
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
    onMoveProject: (projectId: Int, toIndex: Int) -> Unit
) {
    val lazyListState = rememberLazyListState()
    val lazyGridState = rememberLazyGridState()

    NewProjectScrollEffect(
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

    val projectIdOrder = projects.map { it.id }
    val dragOrderedProjectIds = remember(projectIdOrder) { projectIdOrder.toMutableStateList() }
    val projectsById = remember(projects) { projects.associateBy { it.id } }
    val displayedProjects = dragOrderedProjectIds.mapNotNull { projectsById[it] }

    val onDragStopped: (Int) -> Unit = { projectId ->
        projectDropTargetIndexOrNull(projectIdOrder, dragOrderedProjectIds, projectId)?.let { toIndex ->
            onMoveProject(projectId, toIndex)
        }
    }
    val latestOnDragStopped by rememberUpdatedState(onDragStopped)

    val projectItem: @Composable (Project, Int, Int, Modifier) -> Unit =
        { project, index, projectCount, dragHandleModifier ->
            LibraryProjectItem(
                modifier = equalHeightModifier,
                project = project,
                selectedProjectIds = selectedProjectIds,
                isMultiSelectMode = isMultiSelectMode,
                onOpen = { onOpen(project) },
                onSelect = { onSelect(project) },
                onDelete = onDelete,
                onToggleMultiSelect = onToggleMultiSelect,
                onInfoClick = onInfoClick,
                reorderActions = projectReorderActions(index, projectCount) { toIndex ->
                    onMoveProject(project.id, toIndex)
                },
                dragHandleModifier = dragHandleModifier
            )
        }

    if (isLandscape) {
        val reorderableState = rememberReorderableLazyGridState(lazyGridState) { from, to ->
            dragOrderedProjectIds.add(to.index, dragOrderedProjectIds.removeAt(from.index))
        }
        LazyVerticalGrid(
            columns = GridCells.Fixed(LANDSCAPE_GRID_COLUMN_COUNT),
            state = lazyGridState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = contentPadding,
            horizontalArrangement = Arrangement.spacedBy(PROJECT_SPACING),
            verticalArrangement = Arrangement.spacedBy(PROJECT_SPACING)
        ) {
            itemsIndexed(displayedProjects, key = { _, project -> project.id }) { index, project ->
                ReorderableItem(reorderableState, key = project.id) {
                    projectItem(
                        project,
                        index,
                        displayedProjects.size,
                        Modifier.draggableHandle(onDragStopped = { latestOnDragStopped(project.id) })
                    )
                }
            }
        }
    } else {
        val reorderableState = rememberReorderableLazyListState(lazyListState) { from, to ->
            dragOrderedProjectIds.add(to.index, dragOrderedProjectIds.removeAt(from.index))
        }
        LazyColumn(
            state = lazyListState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = contentPadding,
            verticalArrangement = Arrangement.spacedBy(PROJECT_SPACING)
        ) {
            itemsIndexed(displayedProjects, key = { _, project -> project.id }) { index, project ->
                ReorderableItem(reorderableState, key = project.id) {
                    projectItem(
                        project,
                        index,
                        displayedProjects.size,
                        Modifier.draggableHandle(onDragStopped = { latestOnDragStopped(project.id) })
                    )
                }
            }
        }
    }
}

private val PROJECT_SPACING = 12.dp
private const val LANDSCAPE_GRID_COLUMN_COUNT = 2
