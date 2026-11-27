package dev.harrisonsoftware.stitchCounter.feature.library

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import dev.harrisonsoftware.stitchCounter.R
import dev.harrisonsoftware.stitchCounter.domain.model.ProjectSortOrder

@StringRes
internal fun ProjectSortOrder.labelResId(): Int = when (this) {
    ProjectSortOrder.ASCENDING -> R.string.sort_ascending_date
    ProjectSortOrder.DESCENDING -> R.string.sort_descending_date
    ProjectSortOrder.CUSTOM -> R.string.sort_custom
}

@Composable
fun ProjectSortMenuButton(
    currentSortOrder: ProjectSortOrder,
    onSortOrderChange: (ProjectSortOrder) -> Unit
) {
    var isMenuExpanded by remember { mutableStateOf(false) }

    Box {
        IconButton(onClick = { isMenuExpanded = true }) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.Sort,
                contentDescription = stringResource(R.string.cd_sort_projects)
            )
        }
        DropdownMenu(
            expanded = isMenuExpanded,
            onDismissRequest = { isMenuExpanded = false }
        ) {
            Text(
                text = stringResource(R.string.sort_order_title),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
            ProjectSortOrder.entries.forEach { sortOrder ->
                val isSelected = sortOrder == currentSortOrder
                DropdownMenuItem(
                    text = { Text(stringResource(sortOrder.labelResId())) },
                    leadingIcon = {
                        if (isSelected) {
                            Icon(imageVector = Icons.Default.Check, contentDescription = null)
                        }
                    },
                    modifier = Modifier.semantics { selected = isSelected },
                    onClick = {
                        onSortOrderChange(sortOrder)
                        isMenuExpanded = false
                    }
                )
            }
        }
    }
}
