package dev.harrisonsoftware.stitchCounter.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ProjectReorderingTest {

    private fun project(id: Int, sortOrder: Int) =
        Project(id = id, type = ProjectType.SINGLE, title = "P$id", sortOrder = sortOrder)

    private val orderedProjects = listOf(project(1, 0), project(2, 1), project(3, 2))

    @Test
    fun `moving project up one place swaps it with the previous project`() {
        val assignments = calculateSortOrderAssignmentsAfterMove(orderedProjects, 2, 0)

        assertEquals(
            listOf(ProjectSortOrderAssignment(2, 0), ProjectSortOrderAssignment(1, 1)),
            assignments
        )
    }

    @Test
    fun `moving project down one place swaps it with the next project`() {
        val assignments = calculateSortOrderAssignmentsAfterMove(orderedProjects, 2, 2)

        assertEquals(
            listOf(ProjectSortOrderAssignment(3, 1), ProjectSortOrderAssignment(2, 2)),
            assignments
        )
    }

    @Test
    fun `moving first project to the end shifts every other project up`() {
        val assignments = calculateSortOrderAssignmentsAfterMove(orderedProjects, 1, 2)

        assertEquals(
            listOf(
                ProjectSortOrderAssignment(2, 0),
                ProjectSortOrderAssignment(3, 1),
                ProjectSortOrderAssignment(1, 2)
            ),
            assignments
        )
    }

    @Test
    fun `moving to the same index returns no assignments`() {
        assertTrue(calculateSortOrderAssignmentsAfterMove(orderedProjects, 2, 1).isEmpty())
    }

    @Test
    fun `moving to an index outside the list returns no assignments`() {
        assertTrue(calculateSortOrderAssignmentsAfterMove(orderedProjects, 1, 3).isEmpty())
        assertTrue(calculateSortOrderAssignmentsAfterMove(orderedProjects, 1, -1).isEmpty())
    }

    @Test
    fun `moving unknown project returns no assignments`() {
        assertTrue(calculateSortOrderAssignmentsAfterMove(orderedProjects, 99, 0).isEmpty())
    }

    @Test
    fun `moving in empty list returns no assignments`() {
        assertTrue(calculateSortOrderAssignmentsAfterMove(emptyList(), 1, 0).isEmpty())
    }

    @Test
    fun `tied sort orders are normalized to sequential positions after a move`() {
        val tiedProjects = listOf(project(1, 0), project(2, 0), project(3, 0))

        val assignments = calculateSortOrderAssignmentsAfterMove(tiedProjects, 3, 1)

        assertEquals(
            listOf(ProjectSortOrderAssignment(3, 1), ProjectSortOrderAssignment(2, 2)),
            assignments
        )
    }

    @Test
    fun `sparse sort orders are renumbered from zero`() {
        val sparseProjects = listOf(project(1, 5), project(2, 9))

        val assignments = calculateSortOrderAssignmentsAfterMove(sparseProjects, 2, 0)

        assertEquals(
            listOf(ProjectSortOrderAssignment(2, 0), ProjectSortOrderAssignment(1, 1)),
            assignments
        )
    }

    @Test
    fun `moving within a differently ordered displayed list seeds sort orders from that list`() {
        val descendingDisplay = listOf(project(3, 2), project(2, 1), project(1, 0))

        val assignments = calculateSortOrderAssignmentsAfterMove(descendingDisplay, 1, 0)

        assertEquals(
            listOf(ProjectSortOrderAssignment(3, 1), ProjectSortOrderAssignment(2, 2)),
            assignments
        )
    }

    @Test
    fun `toSortOrderAssignments captures each project's current sort order`() {
        assertEquals(
            listOf(ProjectSortOrderAssignment(1, 5), ProjectSortOrderAssignment(2, 9)),
            listOf(project(1, 5), project(2, 9)).toSortOrderAssignments()
        )
    }
}
