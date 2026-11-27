package dev.harrisonsoftware.stitchCounter.feature.library

import dev.harrisonsoftware.stitchCounter.domain.model.Project
import dev.harrisonsoftware.stitchCounter.domain.model.ProjectSortOrderAssignment
import dev.harrisonsoftware.stitchCounter.domain.model.ProjectSortOrder
import dev.harrisonsoftware.stitchCounter.domain.model.ProjectType
import dev.harrisonsoftware.stitchCounter.domain.usecase.DeleteProject
import dev.harrisonsoftware.stitchCounter.domain.usecase.DeleteProjects
import dev.harrisonsoftware.stitchCounter.domain.usecase.MoveProjectToIndex
import dev.harrisonsoftware.stitchCounter.domain.usecase.RestoreProjectSortOrders
import dev.harrisonsoftware.stitchCounter.domain.usecase.ObserveProjects
import dev.harrisonsoftware.stitchCounter.domain.usecase.ObserveProjectsByCustomOrder
import dev.harrisonsoftware.stitchCounter.data.repo.AppPreferencesRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.coVerifyOrder
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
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
    private lateinit var moveProjectToIndex: MoveProjectToIndex
    private lateinit var restoreProjectSortOrders: RestoreProjectSortOrders
    private lateinit var appPreferencesRepository: AppPreferencesRepository
    private lateinit var defaultProjectsFlow: MutableStateFlow<List<Project>>
    private lateinit var customProjectsFlow: MutableStateFlow<List<Project>>
    private lateinit var sortOrderFlow: MutableStateFlow<ProjectSortOrder>

    private val sampleProjects = listOf(
        Project(id = 1, type = ProjectType.SINGLE, title = "Scarf", sortOrder = 4),
        Project(id = 2, type = ProjectType.DOUBLE, title = "Blanket", sortOrder = 7),
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        observeProjects = mockk()
        observeProjectsByCustomOrder = mockk()
        deleteProject = mockk(relaxed = true)
        deleteProjects = mockk(relaxed = true)
        moveProjectToIndex = mockk(relaxed = true)
        restoreProjectSortOrders = mockk(relaxed = true)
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
        moveProjectToIndex = moveProjectToIndex,
        restoreProjectSortOrders = restoreProjectSortOrders,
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
    fun `moveProject in CUSTOM order moves without switching sort order or emitting event`() = runTest {
        sortOrderFlow.value = ProjectSortOrder.CUSTOM
        val viewModel = createViewModel()
        backgroundScope.launch(testDispatcher) { viewModel.projects.collect {} }

        viewModel.moveProject(2, 0)

        coVerify { moveProjectToIndex(sampleProjects, 2, 0) }
        coVerify(exactly = 0) { appPreferencesRepository.setProjectSortOrder(any()) }
    }

    @Test
    fun `moveProject in ASCENDING order moves then switches to CUSTOM`() = runTest {
        val viewModel = createViewModel()
        backgroundScope.launch(testDispatcher) { viewModel.projects.collect {} }

        viewModel.moveProject(2, 0)

        coVerifyOrder {
            moveProjectToIndex(sampleProjects, 2, 0)
            appPreferencesRepository.setProjectSortOrder(ProjectSortOrder.CUSTOM)
        }
    }

    @Test
    fun `moveProject in DESCENDING order moves the displayed list`() = runTest {
        sortOrderFlow.value = ProjectSortOrder.DESCENDING
        val viewModel = createViewModel()
        backgroundScope.launch(testDispatcher) { viewModel.projects.collect {} }

        viewModel.moveProject(1, 0)

        coVerify { moveProjectToIndex(sampleProjects.reversed(), 1, 0) }
        coVerify { appPreferencesRepository.setProjectSortOrder(ProjectSortOrder.CUSTOM) }
    }

    @Test
    fun `moveProject emits switched to custom order event when sort order changes`() = runTest {
        val viewModel = createViewModel()
        backgroundScope.launch(testDispatcher) { viewModel.projects.collect {} }

        viewModel.moveProject(2, 0)

        assertEquals(LibraryEvent.SwitchedToCustomOrder, viewModel.events.first())
    }

    @Test
    fun `moveProject to the same index does nothing`() = runTest {
        val viewModel = createViewModel()
        backgroundScope.launch(testDispatcher) { viewModel.projects.collect {} }

        viewModel.moveProject(1, 0)

        coVerify(exactly = 0) { moveProjectToIndex(any(), any(), any()) }
        coVerify(exactly = 0) { appPreferencesRepository.setProjectSortOrder(any()) }
    }

    @Test
    fun `moveProject with out of range index does nothing`() = runTest {
        val viewModel = createViewModel()
        backgroundScope.launch(testDispatcher) { viewModel.projects.collect {} }

        viewModel.moveProject(1, 5)

        coVerify(exactly = 0) { moveProjectToIndex(any(), any(), any()) }
    }

    @Test
    fun `moveProject for unknown project does nothing`() = runTest {
        val viewModel = createViewModel()
        backgroundScope.launch(testDispatcher) { viewModel.projects.collect {} }

        viewModel.moveProject(99, 0)

        coVerify(exactly = 0) { moveProjectToIndex(any(), any(), any()) }
    }

    @Test
    fun `undoSwitchToCustomOrder restores previous sort orders and sort order`() = runTest {
        sortOrderFlow.value = ProjectSortOrder.DESCENDING
        val viewModel = createViewModel()
        backgroundScope.launch(testDispatcher) { viewModel.projects.collect {} }
        viewModel.moveProject(1, 0)

        viewModel.undoSwitchToCustomOrder()

        coVerify {
            restoreProjectSortOrders(
                listOf(ProjectSortOrderAssignment(2, 7), ProjectSortOrderAssignment(1, 4))
            )
        }
        coVerify { appPreferencesRepository.setProjectSortOrder(ProjectSortOrder.DESCENDING) }
    }

    @Test
    fun `undoSwitchToCustomOrder without a pending switch does nothing`() = runTest {
        val viewModel = createViewModel()

        viewModel.undoSwitchToCustomOrder()

        coVerify(exactly = 0) { restoreProjectSortOrders(any()) }
        coVerify(exactly = 0) { appPreferencesRepository.setProjectSortOrder(any()) }
    }

    @Test
    fun `undoSwitchToCustomOrder can only be used once`() = runTest {
        val viewModel = createViewModel()
        backgroundScope.launch(testDispatcher) { viewModel.projects.collect {} }
        viewModel.moveProject(2, 0)

        viewModel.undoSwitchToCustomOrder()
        viewModel.undoSwitchToCustomOrder()

        coVerify(exactly = 1) { restoreProjectSortOrders(any()) }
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
