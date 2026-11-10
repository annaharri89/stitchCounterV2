package dev.harrisonsoftware.stitchCounter.feature.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.harrisonsoftware.stitchCounter.Constants
import dev.harrisonsoftware.stitchCounter.domain.model.Project
import dev.harrisonsoftware.stitchCounter.domain.model.ProjectMoveDirection
import dev.harrisonsoftware.stitchCounter.domain.model.ProjectSortOrder
import dev.harrisonsoftware.stitchCounter.domain.usecase.DeleteProject
import dev.harrisonsoftware.stitchCounter.domain.usecase.DeleteProjects
import dev.harrisonsoftware.stitchCounter.domain.usecase.MoveProjectInCustomOrder
import dev.harrisonsoftware.stitchCounter.domain.usecase.ObserveProjects
import dev.harrisonsoftware.stitchCounter.domain.usecase.ObserveProjectsByCustomOrder
import dev.harrisonsoftware.stitchCounter.data.repo.AppPreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import timber.log.Timber

data class LibraryUiState(
    val isMultiSelectMode: Boolean = false,
    val selectedProjectIds: Set<Int> = emptySet(),
    val showDeleteConfirmation: Boolean = false,
    val projectsToDelete: List<Project> = emptyList(),
    val isLoading: Boolean = true
)

@HiltViewModel
class LibraryViewModel @Inject constructor(
    observeProjects: ObserveProjects,
    observeProjectsByCustomOrder: ObserveProjectsByCustomOrder,
    private val deleteProject: DeleteProject,
    private val deleteProjects: DeleteProjects,
    private val moveProjectInCustomOrder: MoveProjectInCustomOrder,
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

    fun moveProject(projectId: Int, direction: ProjectMoveDirection) {
        viewModelScope.launch {
            val currentSortOrder = appPreferencesRepository.projectSortOrder.first()
            if (currentSortOrder == ProjectSortOrder.CUSTOM) {
                moveProjectInCustomOrder(projects.value, projectId, direction)
            }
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
