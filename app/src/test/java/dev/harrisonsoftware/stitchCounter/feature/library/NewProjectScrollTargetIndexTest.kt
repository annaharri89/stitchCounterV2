package dev.harrisonsoftware.stitchCounter.feature.library

import dev.harrisonsoftware.stitchCounter.domain.model.ProjectSortOrder
import org.junit.Assert.assertEquals
import org.junit.Test

class NewProjectScrollTargetIndexTest {

    @Test
    fun `ascending order scrolls to last project`() {
        assertEquals(4, newProjectScrollTargetIndex(ProjectSortOrder.ASCENDING, 5))
    }

    @Test
    fun `custom order scrolls to last project`() {
        assertEquals(4, newProjectScrollTargetIndex(ProjectSortOrder.CUSTOM, 5))
    }

    @Test
    fun `descending order scrolls to first project`() {
        assertEquals(0, newProjectScrollTargetIndex(ProjectSortOrder.DESCENDING, 5))
    }

    @Test
    fun `empty list targets index zero`() {
        assertEquals(0, newProjectScrollTargetIndex(ProjectSortOrder.CUSTOM, 0))
    }
}
