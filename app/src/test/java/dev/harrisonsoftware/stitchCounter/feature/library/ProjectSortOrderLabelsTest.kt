package dev.harrisonsoftware.stitchCounter.feature.library

import dev.harrisonsoftware.stitchCounter.R
import dev.harrisonsoftware.stitchCounter.domain.model.ProjectSortOrder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ProjectSortOrderLabelsTest {

    @Test
    fun `each sort order maps to its own label`() {
        assertEquals(R.string.sort_ascending_date, ProjectSortOrder.ASCENDING.labelResId())
        assertEquals(R.string.sort_descending_date, ProjectSortOrder.DESCENDING.labelResId())
        assertEquals(R.string.sort_custom, ProjectSortOrder.CUSTOM.labelResId())
    }

    @Test
    fun `all sort orders have distinct labels`() {
        val labels = ProjectSortOrder.entries.map { it.labelResId() }

        assertTrue(labels.size == labels.toSet().size)
    }
}
