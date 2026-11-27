package dev.harrisonsoftware.stitchCounter.feature.library

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ProjectReorderActionsTest {

    @Test
    fun `first item cannot move up but can move down`() {
        val actions = projectReorderActions(0, 3) { }

        assertFalse(actions.canMoveUp)
        assertTrue(actions.canMoveDown)
    }

    @Test
    fun `last item can move up but cannot move down`() {
        val actions = projectReorderActions(2, 3) { }

        assertTrue(actions.canMoveUp)
        assertFalse(actions.canMoveDown)
    }

    @Test
    fun `only item cannot move in either direction`() {
        val actions = projectReorderActions(0, 1) { }

        assertFalse(actions.canMoveUp)
        assertFalse(actions.canMoveDown)
    }

    @Test
    fun `move callbacks report the neighbouring indexes`() {
        val targetIndexes = mutableListOf<Int>()
        val actions = projectReorderActions(1, 3) { targetIndexes += it }

        actions.onMoveUp()
        actions.onMoveDown()

        assertEquals(listOf(0, 2), targetIndexes)
    }
}
