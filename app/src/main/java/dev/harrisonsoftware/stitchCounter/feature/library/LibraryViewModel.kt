package dev.harrisonsoftware.stitchCounter.feature.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.harrisonsoftware.stitchCounter.Constants
import dev.harrisonsoftware.stitchCounter.domain.model.Project
import dev.harrisonsoftware.stitchCounter.domain.model.ProjectSortOrderAssignment
import dev.harrisonsoftware.stitchCounter.domain.model.toSortOrderAssignments
import dev.harrisonsoftware.stitchCounter.domain.model.ProjectSortOrder
import dev.harrisonsoftware.stitchCounter.domain.usecase.DeleteProject
import dev.harrisonsoftware.stitchCounter.domain.usecase.DeleteProjects
import dev.harrisonsoftware.stitchCounter.domain.usecase.MoveProjectToIndex
import dev.harrisonsoftware.stitchCounter.domain.usecase.ObserveProjects
import dev.harrisonsoftware.stitchCounter.domain.usecase.ObserveProjectsByCustomOrder
import dev.harrisonsoftware.stitchCounter.domain.usecase.RestoreProjectSortOrders
import dev.harrisonsoftware.stitchCounter.data.repo.AppPreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import timber.log.Timber

data class LibraryUiState(
    val isMultiSelectMode: Boolean = false,
    val selectedProjectIds: Set<Int> = emptySet(),
    val showDeleteConfirmation: Boolean = false,
    val projectsToDelete: List<Project> = emptyList(),
    val isLoading: Boolean = true
)

sealed interface LibraryEvent {
    data object SwitchedToCustomOrder : LibraryEvent
}

private data class CustomOrderUndoSnapshot(
    val previousSortOrder: ProjectSortOrder,
    val previousAssignments: List<ProjectSortOrderAssignment>
)

@HiltViewModel
class LibraryViewModel @Inject constructor(
    observeProjects: ObserveProjects,
    observeProjectsByCustomOrder: ObserveProjectsByCustomOrder,
    private val deleteProject: DeleteProject,
    private val deleteProjects: DeleteProjects,
    private val moveProjectToIndex: MoveProjectToIndex,
    private val restoreProjectSortOrders: RestoreProjectSortOrders,
    private val appPreferencesRepository: AppPreferencesRepository,
) : ViewModel() {

    private val projectsFlow: StateFlow<List<Project>> = combine(
        observeProjects(),
        observeProjectsByCustomOrder(),
        appPreferencesRepository.projectSortOrder
    ) { defaultProjects, customProjects, sortOrder ->
        when (sortOrder) {
            ProjectSortOrder.CUSTOM -> customProjects
            ProjectSortOrder.DESCENDING -> defaultProjects.reversed()
            else -> defaultProjects
        }
    }
        .onEach {
            if (_uiState.value.isLoading) {
                _uiState.value = _uiState.value.copy(isLoading = false)
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _uiState = MutableStateFlow(LibraryUiState())
    val uiState: StateFlow<LibraryUiState> = _uiState.asStateFlow()

    val projects: StateFlow<List<Project>> = projectsFlow

    val projectSortOrder: StateFlow<ProjectSortOrder> = appPreferencesRepository.projectSortOrder
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ProjectSortOrder.ASCENDING)

    private val eventChannel = Channel<LibraryEvent>(Channel.BUFFERED)
    val events: Flow<LibraryEvent> = eventChannel.receiveAsFlow()

    private var customOrderUndoSnapshot: CustomOrderUndoSnapshot? = null

    fun moveProject(projectId: Int, toIndex: Int) {
        val displayedProjects = projects.value
        val fromIndex = displayedProjects.indexOfFirst { it.id == projectId }
        if (fromIndex < 0 || fromIndex == toIndex || toIndex !in displayedProjects.indices) return

        viewModelScope.launch {
            val previousSortOrder = appPreferencesRepository.projectSortOrder.first()
            moveProjectToIndex(displayedProjects, projectId, toIndex)
            if (previousSortOrder != ProjectSortOrder.CUSTOM) {
                customOrderUndoSnapshot = CustomOrderUndoSnapshot(
                    previousSortOrder = previousSortOrder,
                    previousAssignments = displayedProjects.toSortOrderAssignments()
                )
                appPreferencesRepository.setProjectSortOrder(ProjectSortOrder.CUSTOM)
                eventChannel.send(LibraryEvent.SwitchedToCustomOrder)
            }
        }
    }

    fun undoSwitchToCustomOrder() {
        val snapshot = customOrderUndoSnapshot ?: return
        customOrderUndoSnapshot = null
        viewModelScope.launch {
            restoreProjectSortOrders(snapshot.previousAssignments)
            appPreferencesRepository.setProjectSortOrder(snapshot.previousSortOrder)
        }
    }

    fun setProjectSortOrder(order: ProjectSortOrder) {
        viewModelScope.launch {
            appPreferencesRepository.setProjectSortOrder(order)
        }
    }

    fun toggleMultiSelectMode() {
        _uiState.value = _uiState.value.copy(
            isMultiSelectMode = !_uiState.value.isMultiSelectMode,
            selectedProjectIds = emptySet()
        )
    }

    fun toggleProjectSelection(projectId: Int) {
        val currentSelected = _uiState.value.selectedProjectIds
        _uiState.value = _uiState.value.copy(
            selectedProjectIds = if (currentSelected.contains(projectId)) {
                currentSelected - projectId
            } else {
                currentSelected + projectId
            }
        )
    }

    fun selectAllProjects() {
        _uiState.value = _uiState.value.copy(
            selectedProjectIds = projects.value.map { it.id }.toSet()
        )
    }

    fun clearSelection() {
        _uiState.value = _uiState.value.copy(selectedProjectIds = emptySet())
    }

    fun requestDelete(project: Project) {
        Timber.tag(Constants.LOG_TAG_LIBRARY_VIEW_MODEL)
            .i("event=delete_requested mode=single projectId=${project.id} title=${project.title}")
        _uiState.value = _uiState.value.copy(
            showDeleteConfirmation = true,
            projectsToDelete = listOf(project)
        )
    }

    fun requestBulkDelete() {
        val selectedIds = _uiState.value.selectedProjectIds
        val projectsToDelete = projects.value.filter { it.id in selectedIds }
        if (projectsToDelete.isNotEmpty()) {
            Timber.tag(Constants.LOG_TAG_LIBRARY_VIEW_MODEL)
                .i(
                    "event=delete_requested mode=bulk selectedCount=${projectsToDelete.size} selectedIds=[${
                        projectsToDelete.joinToString(
                            ","
                        ) { it.id.toString() }
                    }]"
                )
            _uiState.value = _uiState.value.copy(
                showDeleteConfirmation = true,
                projectsToDelete = projectsToDelete
            )
        }
    }

    fun confirmDelete() {
        val projectsToDelete = _uiState.value.projectsToDelete
        Timber.tag(Constants.LOG_TAG_LIBRARY_VIEW_MODEL)
            .i("event=delete_confirmed mode=${if (projectsToDelete.size == 1) "single" else "bulk"} count=${projectsToDelete.size}")
        if (projectsToDelete.size == 1) {
            viewModelScope.launch {
                deleteProject(projectsToDelete.first())
            }
        } else {
            viewModelScope.launch {
                deleteProjects(projectsToDelete)
            }
        }
        _uiState.value = _uiState.value.copy(
            showDeleteConfirmation = false,
            projectsToDelete = emptyList(),
            selectedProjectIds = emptySet(),
            isMultiSelectMode = false
        )
    }

    fun cancelDelete() {
        val projectsToDelete = _uiState.value.projectsToDelete
        Timber.tag(Constants.LOG_TAG_LIBRARY_VIEW_MODEL)
            .i("event=delete_cancelled pendingCount=${projectsToDelete.size}")
        _uiState.value = _uiState.value.copy(
            showDeleteConfirmation = false,
            projectsToDelete = emptyList()
        )
    }
}
