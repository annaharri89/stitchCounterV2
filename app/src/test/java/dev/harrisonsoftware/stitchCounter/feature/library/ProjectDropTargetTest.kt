package dev.harrisonsoftware.stitchCounter.feature.library

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ProjectDropTargetTest {

    @Test
    fun `returns the new index when the project moved`() {
        assertEquals(1, projectDropTargetIndexOrNull(listOf(1, 2, 3, 4), listOf(1, 4, 2, 3), 4))
    }

    @Test
    fun `returns null when dropped back in the same position`() {
        assertNull(projectDropTargetIndexOrNull(listOf(1, 2, 3), listOf(1, 2, 3), 2))
    }

    @Test
    fun `returns null when the project is not in the dragged order`() {
        assertNull(projectDropTargetIndexOrNull(listOf(1, 2, 3), listOf(1, 2), 3))
    }

    @Test
    fun `second consecutive drag of the same project reports the second move`() {
        val orderAfterFirstDrag = listOf(1, 4, 2, 3)

        assertEquals(0, projectDropTargetIndexOrNull(orderAfterFirstDrag, listOf(4, 1, 2, 3), 4))
    }
}
