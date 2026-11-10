package dev.harrisonsoftware.stitchCounter.feature.library

import dev.harrisonsoftware.stitchCounter.domain.model.Project
import dev.harrisonsoftware.stitchCounter.domain.model.ProjectMoveDirection
import dev.harrisonsoftware.stitchCounter.domain.model.ProjectSortOrder
import dev.harrisonsoftware.stitchCounter.domain.model.ProjectType
import dev.harrisonsoftware.stitchCounter.domain.usecase.DeleteProject
import dev.harrisonsoftware.stitchCounter.domain.usecase.DeleteProjects
import dev.harrisonsoftware.stitchCounter.domain.usecase.MoveProjectInCustomOrder
import dev.harrisonsoftware.stitchCounter.domain.usecase.ObserveProjects
import dev.harrisonsoftware.stitchCounter.domain.usecase.ObserveProjectsByCustomOrder
import dev.harrisonsoftware.stitchCounter.data.repo.AppPreferencesRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LibraryViewModelSortOrderTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private lateinit var observeProjects: ObserveProjects
    private lateinit var observeProjectsByCustomOrder: ObserveProjectsByCustomOrder
    private lateinit var deleteProject: DeleteProject
    private lateinit var deleteProjects: DeleteProjects
    private lateinit var moveProjectInCustomOrder: MoveProjectInCustomOrder
    private lateinit var appPreferencesRepository: AppPreferencesRepository
    private lateinit var defaultProjectsFlow: MutableStateFlow<List<Project>>
    private lateinit var customProjectsFlow: MutableStateFlow<List<Project>>
    private lateinit var sortOrderFlow: MutableStateFlow<ProjectSortOrder>

    private val sampleProjects = listOf(
        Project(id = 1, type = ProjectType.SINGLE, title = "Scarf"),
        Project(id = 2, type = ProjectType.DOUBLE, title = "Blanket"),
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        observeProjects = mockk()
        observeProjectsByCustomOrder = mockk()
        deleteProject = mockk(relaxed = true)
        deleteProjects = mockk(relaxed = true)
        moveProjectInCustomOrder = mockk(relaxed = true)
        appPreferencesRepository = mockk()

        defaultProjectsFlow = MutableStateFlow(sampleProjects)
        customProjectsFlow = MutableStateFlow(sampleProjects)
        sortOrderFlow = MutableStateFlow(ProjectSortOrder.ASCENDING)

        every { observeProjects() } returns defaultProjectsFlow
        every { observeProjectsByCustomOrder() } returns customProjectsFlow
        every { appPreferencesRepository.projectSortOrder } returns sortOrderFlow
        coEvery { appPreferencesRepository.setProjectSortOrder(any()) } returns Unit
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel() = LibraryViewModel(
        observeProjects = observeProjects,
        observeProjectsByCustomOrder = observeProjectsByCustomOrder,
        deleteProject = deleteProject,
        deleteProjects = deleteProjects,
        moveProjectInCustomOrder = moveProjectInCustomOrder,
        appPreferencesRepository = appPreferencesRepository,
    )

    @Test
    fun `default sortOrder returns projects from default observe`() = runTest {
        val viewModel = createViewModel()
        backgroundScope.launch(testDispatcher) { viewModel.projects.collect {} }

        assertEquals(sampleProjects, viewModel.projects.value)
    }

    @Test
    fun `CUSTOM sortOrder returns projects from custom observe`() = runTest {
        val viewModel = createViewModel()
        sortOrderFlow.value = ProjectSortOrder.CUSTOM
        backgroundScope.launch(testDispatcher) { viewModel.projects.collect {} }

        assertEquals(customProjectsFlow.value, viewModel.projects.value)
    }

    @Test
    fun `DESCENDING sortOrder returns projects reversed`() = runTest {
        val viewModel = createViewModel()
        sortOrderFlow.value = ProjectSortOrder.DESCENDING
        backgroundScope.launch(testDispatcher) { viewModel.projects.collect {} }

        assertEquals(sampleProjects.reversed(), viewModel.projects.value)
    }

    @Test
    fun `projectSortOrder exposes the stored sort order`() = runTest {
        sortOrderFlow.value = ProjectSortOrder.DESCENDING
        val viewModel = createViewModel()
        backgroundScope.launch(testDispatcher) { viewModel.projectSortOrder.collect {} }

        assertEquals(ProjectSortOrder.DESCENDING, viewModel.projectSortOrder.value)
    }

    @Test
    fun `setProjectSortOrder calls repository`() = runTest {
        val viewModel = createViewModel()
        viewModel.setProjectSortOrder(ProjectSortOrder.CUSTOM)

        coVerify { appPreferencesRepository.setProjectSortOrder(ProjectSortOrder.CUSTOM) }
    }

    @Test
    fun `moveProject in CUSTOM order delegates to use case with current projects`() = runTest {
        sortOrderFlow.value = ProjectSortOrder.CUSTOM
        val viewModel = createViewModel()
        backgroundScope.launch(testDispatcher) { viewModel.projects.collect {} }

        viewModel.moveProject(2, ProjectMoveDirection.UP)

        coVerify { moveProjectInCustomOrder(sampleProjects, 2, ProjectMoveDirection.UP) }
    }

    @Test
    fun `moveProject outside CUSTOM order does nothing`() = runTest {
        val viewModel = createViewModel()
        backgroundScope.launch(testDispatcher) { viewModel.projects.collect {} }

        viewModel.moveProject(2, ProjectMoveDirection.UP)

        coVerify(exactly = 0) { moveProjectInCustomOrder(any(), any(), any()) }
    }

    @Test
    fun `initial uiState has isLoading true`() {
        every { observeProjects() } returns flowOf()
        every { observeProjectsByCustomOrder() } returns emptyFlow()
        val viewModel = createViewModel()
        assertTrue(viewModel.uiState.value.isLoading)
    }

    @Test
    fun `toggleMultiSelectMode enables multi-select and clears selection`() {
        val viewModel = createViewModel()
        viewModel.toggleProjectSelection(1)
        viewModel.toggleMultiSelectMode()

        assertTrue(viewModel.uiState.value.isMultiSelectMode)
        assertTrue(viewModel.uiState.value.selectedProjectIds.isEmpty())
    }

    @Test
    fun `requestDelete shows confirmation for single project`() {
        val viewModel = createViewModel()
        val project = sampleProjects[0]
        viewModel.requestDelete(project)

        val state = viewModel.uiState.value
        assertTrue(state.showDeleteConfirmation)
        assertEquals(listOf(project), state.projectsToDelete)
    }

    @Test
    fun `confirmDelete resets state after deleting`() = runTest {
        val viewModel = createViewModel()
        backgroundScope.launch(testDispatcher) { viewModel.projects.collect {} }
        viewModel.toggleMultiSelectMode()
        viewModel.toggleProjectSelection(1)
        viewModel.requestBulkDelete()
        viewModel.confirmDelete()

        val state = viewModel.uiState.value
        assertFalse(state.showDeleteConfirmation)
        assertTrue(state.projectsToDelete.isEmpty())
        assertTrue(state.selectedProjectIds.isEmpty())
        assertFalse(state.isMultiSelectMode)
    }
}
