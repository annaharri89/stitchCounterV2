package dev.harrisonsoftware.stitchCounter.feature.library

import dev.harrisonsoftware.stitchCounter.R
import dev.harrisonsoftware.stitchCounter.domain.model.ProjectSortOrder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ProjectSortMenuTest {

    @Test
    fun `each sort order maps to its own label`() {
        assertEquals(R.string.sort_ascending, ProjectSortOrder.ASCENDING.labelResId())
        assertEquals(R.string.sort_descending, ProjectSortOrder.DESCENDING.labelResId())
        assertEquals(R.string.sort_custom, ProjectSortOrder.CUSTOM.labelResId())
    }

    @Test
    fun `all sort orders have distinct labels`() {
        val labels = ProjectSortOrder.entries.map { it.labelResId() }

        assertTrue(labels.size == labels.toSet().size)
    }
}
