package dev.harrisonsoftware.stitchCounter.feature.library

import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.SelectAll
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import dev.harrisonsoftware.stitchCounter.R
import dev.harrisonsoftware.stitchCounter.domain.model.ProjectSortOrder
import dev.harrisonsoftware.stitchCounter.feature.sharedComposables.SparklingHeartIcon

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryTopBar(
    onSupportClick: () -> Unit,
    hasSupported: Boolean,
    onEnterMultiSelect: () -> Unit,
    onSortOrderChange: (ProjectSortOrder) -> Unit = {},
    currentSortOrder: ProjectSortOrder = ProjectSortOrder.ASCENDING,
    hasProjects: Boolean = true
) {
    val supportLabel = stringResource(R.string.cd_support_the_app)
    val supportDescription =
        if (hasSupported) "$supportLabel ${stringResource(R.string.support_thank_you_title)}" else supportLabel
    var isSortMenuExpanded by remember { mutableStateOf(false) }

    TopAppBar(
        title = {

        },
        actions = {
            if (hasProjects) {
                IconButton(onClick = onEnterMultiSelect) {
                    Icon(
                        imageVector = Icons.Default.SelectAll,
                        contentDescription = stringResource(R.string.cd_select_multiple)
                    )
                }
                val sortProjects = stringResource(R.string.cd_sort_projects)

                IconButton(
                    onClick = { isSortMenuExpanded = true },
                    enabled = hasProjects,
                    modifier = Modifier.semantics {
                        contentDescription = sortProjects
                    }
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Sort,
                        contentDescription = null
                    )
                }
            }

            if (hasProjects) {
                DropdownMenu(
                    expanded = isSortMenuExpanded,
                    onDismissRequest = { isSortMenuExpanded = false }
                ) {
                    Text(text = stringResource(R.string.sort_order_title))
                    DropdownMenuItem(
                        text = {
                            Text(stringResource(R.string.sort_ascending))
                        },
                        leadingIcon = {
                            if (currentSortOrder == ProjectSortOrder.ASCENDING) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null
                                )
                            }
                        },
                        onClick = {
                            onSortOrderChange(ProjectSortOrder.ASCENDING)
                            isSortMenuExpanded = false
                        }
                    )
                    DropdownMenuItem(
                        text = {
                            Text(stringResource(R.string.sort_descending))
                        },
                        leadingIcon = {
                            if (currentSortOrder == ProjectSortOrder.DESCENDING) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null
                                )
                            }
                        },
                        onClick = {
                            onSortOrderChange(ProjectSortOrder.DESCENDING)
                            isSortMenuExpanded = false
                        }
                    )
                    DropdownMenuItem(
                        text = {
                            Text(stringResource(R.string.sort_custom))
                        },
                        leadingIcon = {
                            if (currentSortOrder == ProjectSortOrder.CUSTOM) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null
                                )
                            }
                        },
                        onClick = {
                            onSortOrderChange(ProjectSortOrder.CUSTOM)
                            isSortMenuExpanded = false
                        }
                    )
                }
            }

            /*todo uncomment after beta
            IconButton(
                onClick = onSupportClick,
                modifier = Modifier.semantics {
                    contentDescription = supportDescription
                }
            ) {
                if (hasSupported) {
                    SparklingHeartIcon(modifier = Modifier.size(48.dp))
                } else {
                    Icon(
                        imageVector = Icons.Outlined.FavoriteBorder,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
            }*/
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MultiSelectTopBar(
    selectedCount: Int,
    totalCount: Int,
    onSelectAll: () -> Unit,
    onClearSelection: () -> Unit,
    onDelete: () -> Unit,
    onCancel: () -> Unit
) {
    TopAppBar(
        title = {
            Text(
                text = if (selectedCount > 0) {
                    stringResource(R.string.library_selected_count, selectedCount)
                } else {
                    stringResource(R.string.library_multi_delete)
                }
            )
        },
        navigationIcon = {
            IconButton(onClick = onCancel) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = stringResource(R.string.cd_cancel_selection)
                )
            }
        },
        actions = {
            if (selectedCount == totalCount && totalCount > 0) {
                IconButton(onClick = onClearSelection) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = stringResource(R.string.cd_clear_selection)
                    )
                }
            } else {
                IconButton(onClick = onSelectAll) {
                    Icon(
                        imageVector = Icons.Default.SelectAll,
                        contentDescription = stringResource(R.string.cd_select_all)
                    )
                }
            }
            IconButton(
                onClick = onDelete,
                enabled = selectedCount > 0
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = stringResource(R.string.cd_delete_selected),
                    tint = if (selectedCount > 0) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
                    }
                )
            }
        }
    )
}
