package dev.harrisonsoftware.stitchCounter.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ProjectReorderingTest {

    private fun project(id: Int, sortOrder: Int) =
        Project(id = id, type = ProjectType.SINGLE, title = "P$id", sortOrder = sortOrder)

    private val orderedProjects = listOf(project(1, 0), project(2, 1), project(3, 2))

    @Test
    fun `moving middle project up swaps it with the previous project`() {
        val assignments = calculateSortOrderAssignmentsAfterMove(orderedProjects, 2, ProjectMoveDirection.UP)

        assertEquals(
            listOf(ProjectSortOrderAssignment(2, 0), ProjectSortOrderAssignment(1, 1)),
            assignments
        )
    }

    @Test
    fun `moving middle project down swaps it with the next project`() {
        val assignments = calculateSortOrderAssignmentsAfterMove(orderedProjects, 2, ProjectMoveDirection.DOWN)

        assertEquals(
            listOf(ProjectSortOrderAssignment(3, 1), ProjectSortOrderAssignment(2, 2)),
            assignments
        )
    }

    @Test
    fun `moving first project up returns no assignments`() {
        assertTrue(calculateSortOrderAssignmentsAfterMove(orderedProjects, 1, ProjectMoveDirection.UP).isEmpty())
    }

    @Test
    fun `moving last project down returns no assignments`() {
        assertTrue(calculateSortOrderAssignmentsAfterMove(orderedProjects, 3, ProjectMoveDirection.DOWN).isEmpty())
    }

    @Test
    fun `moving unknown project returns no assignments`() {
        assertTrue(calculateSortOrderAssignmentsAfterMove(orderedProjects, 99, ProjectMoveDirection.UP).isEmpty())
    }

    @Test
    fun `moving in empty list returns no assignments`() {
        assertTrue(calculateSortOrderAssignmentsAfterMove(emptyList(), 1, ProjectMoveDirection.DOWN).isEmpty())
    }

    @Test
    fun `tied sort orders are normalized to sequential positions after a move`() {
        val tiedProjects = listOf(project(1, 0), project(2, 0), project(3, 0))

        val assignments = calculateSortOrderAssignmentsAfterMove(tiedProjects, 3, ProjectMoveDirection.UP)

        assertEquals(
            listOf(ProjectSortOrderAssignment(3, 1), ProjectSortOrderAssignment(2, 2)),
            assignments
        )
    }

    @Test
    fun `sparse sort orders are renumbered from zero`() {
        val sparseProjects = listOf(project(1, 5), project(2, 9))

        val assignments = calculateSortOrderAssignmentsAfterMove(sparseProjects, 2, ProjectMoveDirection.UP)

        assertEquals(
            listOf(ProjectSortOrderAssignment(2, 0), ProjectSortOrderAssignment(1, 1)),
            assignments
        )
    }
}
