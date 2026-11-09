package dev.harrisonsoftware.stitchCounter.feature.library

import dev.harrisonsoftware.stitchCounter.domain.model.Project
import dev.harrisonsoftware.stitchCounter.domain.model.ProjectMoveDirection
import dev.harrisonsoftware.stitchCounter.domain.model.ProjectType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ProjectReorderActionsTest {

    private val project = Project(id = 7, type = ProjectType.SINGLE, title = "Hat")

    @Test
    fun `returns null when moving is not supported`() {
        assertNull(projectReorderActionsOrNull(0, 3, project, null))
    }

    @Test
    fun `first item cannot move up but can move down`() {
        val actions = projectReorderActionsOrNull(0, 3, project) { _, _ -> }
        assertNotNull(actions)
        assertFalse(actions!!.canMoveUp)
        assertTrue(actions.canMoveDown)
    }

    @Test
    fun `last item can move up but cannot move down`() {
        val actions = projectReorderActionsOrNull(2, 3, project) { _, _ -> }
        assertNotNull(actions)
        assertTrue(actions!!.canMoveUp)
        assertFalse(actions.canMoveDown)
    }

    @Test
    fun `move callbacks report the project and direction`() {
        val moves = mutableListOf<Pair<Project, ProjectMoveDirection>>()
        val actions = projectReorderActionsOrNull(1, 3, project) { p, d -> moves += p to d }

        actions?.onMoveUp?.invoke()
        actions?.onMoveDown?.invoke()

        assertEquals(listOf(project to ProjectMoveDirection.UP, project to ProjectMoveDirection.DOWN), moves)
    }
}
