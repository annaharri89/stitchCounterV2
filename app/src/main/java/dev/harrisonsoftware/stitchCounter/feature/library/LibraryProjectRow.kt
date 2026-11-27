package dev.harrisonsoftware.stitchCounter.feature.library

import androidx.compose.animation.core.tween
import androidx.compose.animation.rememberSplineBasedDecay
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.AnchoredDraggableState
import androidx.compose.foundation.gestures.DraggableAnchors
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.anchoredDraggable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.harrisonsoftware.stitchCounter.R
import dev.harrisonsoftware.stitchCounter.domain.model.Project
import dev.harrisonsoftware.stitchCounter.ui.theme.ELEVATED_CARD_ELEVATION
import dev.harrisonsoftware.stitchCounter.ui.theme.elevatedCardContainerColor
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import kotlin.math.roundToInt

internal enum class ProjectRowSwipeState {
    Closed,
    Revealed
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SwipeableProjectRow(
    modifier: Modifier = Modifier,
    project: Project,
    isSelected: Boolean,
    isMultiSelectMode: Boolean,
    onOpen: () -> Unit,
    onSelect: () -> Unit,
    onDelete: () -> Unit,
    onToggleMultiSelect: () -> Unit,
    onInfoClick: () -> Unit,
    reorderActions: ProjectReorderActions,
    dragHandleModifier: Modifier = Modifier
) {
    val swipeThreshold = 80.dp
    val density = LocalDensity.current
    val swipeThresholdPx = with(density) { swipeThreshold.toPx() }
    val swipeVelocityThresholdPx = with(density) { 125.dp.toPx() }
    var swipeResetVersion by remember(project.id) { mutableIntStateOf(0) }
    val anchors = remember(swipeThresholdPx) {
        DraggableAnchors {
            ProjectRowSwipeState.Closed at 0f
            ProjectRowSwipeState.Revealed at -swipeThresholdPx
        }
    }
    val flingDecayAnimationSpec = rememberSplineBasedDecay<Float>()
    val swipeState = remember(project.id, swipeResetVersion, anchors) {
        AnchoredDraggableState(
            initialValue = ProjectRowSwipeState.Closed,
            positionalThreshold = { totalDistance -> totalDistance / 2f },
            velocityThreshold = { swipeVelocityThresholdPx },
            snapAnimationSpec = tween(durationMillis = 220),
            decayAnimationSpec = flingDecayAnimationSpec
        ).apply {
            updateAnchors(anchors)
        }
    }

    LaunchedEffect(isMultiSelectMode) {
        if (isMultiSelectMode) {
            swipeResetVersion += 1
        }
    }

    val deleteActionLabel = stringResource(R.string.cd_delete_project)
    val multiSelectActionLabel = stringResource(R.string.cd_enter_multi_select)
    val detailsActionLabel = stringResource(R.string.cd_project_details)
    val moveUpActionLabel = stringResource(R.string.cd_move_project_up)
    val moveDownActionLabel = stringResource(R.string.cd_move_project_down)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .semantics {
                customActions = buildList {
                    if (!isMultiSelectMode) {
                        add(CustomAccessibilityAction(deleteActionLabel) { onDelete(); true })
                        add(CustomAccessibilityAction(multiSelectActionLabel) { onToggleMultiSelect(); onSelect(); true })
                        add(CustomAccessibilityAction(detailsActionLabel) { onInfoClick(); true })
                        if (reorderActions.canMoveUp) {
                            add(CustomAccessibilityAction(moveUpActionLabel) { reorderActions.onMoveUp(); true })
                        }
                        if (reorderActions.canMoveDown) {
                            add(CustomAccessibilityAction(moveDownActionLabel) { reorderActions.onMoveDown(); true })
                        }
                    }
                }
            }
    ) {
        if (!isMultiSelectMode) {
            Box(
                modifier = Modifier.matchParentSize(),
                contentAlignment = Alignment.CenterEnd
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(swipeThreshold)
                        .background(
                            MaterialTheme.colorScheme.error,
                            RoundedCornerShape(16.dp)
                        )
                        .combinedClickable(
                            onClick = {
                                if (swipeState.settledValue == ProjectRowSwipeState.Revealed) {
                                    onDelete()
                                    swipeResetVersion += 1
                                }
                            }
                        )
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = stringResource(R.string.cd_delete),
                        tint = MaterialTheme.colorScheme.onError,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }

        ProjectRow(
            project = project,
            isSelected = isSelected,
            isMultiSelectMode = isMultiSelectMode,
            isSwipeRevealed = swipeState.settledValue == ProjectRowSwipeState.Revealed,
            onOpen = onOpen,
            onSelect = onSelect,
            onDelete = onDelete,
            onToggleMultiSelect = onToggleMultiSelect,
            onInfoClick = onInfoClick,
            dragHandleModifier = dragHandleModifier,
            onResetSwipe = {
                swipeResetVersion += 1
            },
            modifier = modifier
                .fillMaxWidth()
                .offset { IntOffset(swipeState.requireOffset().roundToInt(), 0) }
                .anchoredDraggable(
                    state = swipeState,
                    orientation = Orientation.Horizontal,
                    enabled = !isMultiSelectMode
                )
        )
    }
}

internal enum class ProjectRowTapAction {
    OpenProject,
    ToggleSelection,
    ResetSwipeState
}

internal fun resolveProjectRowTapAction(
    isMultiSelectMode: Boolean,
    isSwipeRevealed: Boolean
): ProjectRowTapAction {
    return when {
        isMultiSelectMode -> ProjectRowTapAction.ToggleSelection
        isSwipeRevealed -> ProjectRowTapAction.ResetSwipeState
        else -> ProjectRowTapAction.OpenProject
    }
}

internal fun longClickEntersMultiSelectMode(isMultiSelectMode: Boolean): Boolean = !isMultiSelectMode

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ProjectRow(
    modifier: Modifier = Modifier,
    project: Project,
    isSelected: Boolean,
    isMultiSelectMode: Boolean,
    isSwipeRevealed: Boolean = false,
    onOpen: () -> Unit,
    onSelect: () -> Unit,
    onDelete: () -> Unit,
    onToggleMultiSelect: () -> Unit,
    onInfoClick: () -> Unit,
    dragHandleModifier: Modifier = Modifier,
    onResetSwipe: () -> Unit = {},
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = {
                    when (resolveProjectRowTapAction(isMultiSelectMode, isSwipeRevealed)) {
                        ProjectRowTapAction.OpenProject -> onOpen()
                        ProjectRowTapAction.ToggleSelection -> onSelect()
                        ProjectRowTapAction.ResetSwipeState -> onResetSwipe()
                    }
                },
                onLongClick = {
                    if (longClickEntersMultiSelectMode(isMultiSelectMode)) {
                        onToggleMultiSelect()
                        onSelect()
                    }
                }
            ),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = ELEVATED_CARD_ELEVATION),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected && isMultiSelectMode) {
                MaterialTheme.colorScheme.secondaryContainer
            } else {
                elevatedCardContainerColor()
            }
        )
    ) {
        BoxWithConstraints {
            val thumbnailSize = projectThumbnailSize(maxWidth)
            Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
                if (!isMultiSelectMode) {
                    ProjectDragHandle(dragHandleModifier)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ProjectImageOrCheckbox(
                            project = project,
                            isSelected = isSelected,
                            isMultiSelectMode = isMultiSelectMode,
                            thumbnailSize = thumbnailSize,
                            onSelect = onSelect
                        )

                        ProjectInfoSection(
                            project = project,
                            modifier = Modifier.weight(1f)
                        )

                        if (!isMultiSelectMode) {
                            ProjectActionButtons(
                                onInfoClick = onInfoClick,
                                onDelete = onDelete
                            )
                        }
                    }
                    ProjectStatsContent(
                        project = project,
                        modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp)
                    )
                }
            }
        }
    }
}
