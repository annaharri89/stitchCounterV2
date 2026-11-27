package dev.harrisonsoftware.stitchCounter.feature.library

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarData
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarVisuals
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.harrisonsoftware.stitchCounter.R
import dev.harrisonsoftware.stitchCounter.domain.model.ProjectSortOrder
import dev.harrisonsoftware.stitchCounter.feature.navigation.BottomNavTab
import dev.harrisonsoftware.stitchCounter.feature.navigation.BottomNavigationLayout
import dev.harrisonsoftware.stitchCounter.ui.theme.StitchCounterV3Theme

private class PreviewSnackbarData(message: String, actionLabel: String) : SnackbarData {
    override val visuals = object : SnackbarVisuals {
        override val message = message
        override val actionLabel = actionLabel
        override val withDismissAction = false
        override val duration = SnackbarDuration.Long
    }

    override fun performAction() = Unit

    override fun dismiss() = Unit
}

private val SCREEN_MARGIN = 16.dp

@Composable
private fun LibraryContent(snackbarData: SnackbarData) {
    val projects = listOf(
        singleCounterProject.withPhoto(),
        doubleCounterProject,
        rowAndRepeatProject.withPhoto(),
        completedProject
    )
    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            topBar = {
                LibraryTopBar(
                    onSupportClick = {},
                    hasSupported = false,
                    onEnterMultiSelect = {},
                    currentSortOrder = ProjectSortOrder.CUSTOM
                )
            },
            floatingActionButton = {
                FloatingActionButton(
                    onClick = {},
                    containerColor = MaterialTheme.colorScheme.primary
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = null)
                }
            }
        ) { paddingValues ->
            LazyColumn(
                contentPadding = PaddingValues(
                    top = paddingValues.calculateTopPadding(),
                    bottom = 80.dp,
                    start = 16.dp,
                    end = 16.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(projects) { project ->
                    ProjectRow(
                        project = project,
                        isSelected = false,
                        isMultiSelectMode = false,
                        onOpen = {},
                        onSelect = {},
                        onDelete = {},
                        onToggleMultiSelect = {},
                        onInfoClick = {}
                    )
                }
            }
        }
        Snackbar(
            snackbarData = snackbarData,
            modifier = Modifier.align(Alignment.BottomCenter).padding(SCREEN_MARGIN)
        )
    }
}

@Composable
private fun LibraryScreenWithUndoSnackbar() {
    val snackbarData = PreviewSnackbarData(
        message = stringResource(R.string.snackbar_switched_to_custom_order),
        actionLabel = stringResource(R.string.action_undo)
    )

    StitchCounterV3Theme {
        Column {
            Box(modifier = Modifier.weight(1f)) {
                LibraryContent(snackbarData)
            }
            BottomNavigationLayout(selectedTab = BottomNavTab.entries.first(), onTabSelected = {})
        }
    }
}

@Preview(name = "Library: undo snackbar", showBackground = true, widthDp = 360, heightDp = 720)
@Composable
private fun LibraryUndoSnackbarPreview() = LibraryScreenWithUndoSnackbar()

@Preview(
    name = "Library: undo snackbar, dark",
    showBackground = true,
    widthDp = 360,
    heightDp = 720,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun LibraryUndoSnackbarDarkPreview() = LibraryScreenWithUndoSnackbar()

@Preview(
    name = "Library: undo snackbar, font scale 200%",
    showBackground = true,
    widthDp = 360,
    heightDp = 720,
    fontScale = 2f
)
@Composable
private fun LibraryUndoSnackbarLargeFontPreview() = LibraryScreenWithUndoSnackbar()
