package dev.harrisonsoftware.stitchCounter.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class ProjectSortOrderTest {

    @Test
    fun `fromString returns matching enum value`() {
        assertEquals(ProjectSortOrder.ASCENDING, ProjectSortOrder.fromString("ASCENDING"))
        assertEquals(ProjectSortOrder.DESCENDING, ProjectSortOrder.fromString("DESCENDING"))
        assertEquals(ProjectSortOrder.CUSTOM, ProjectSortOrder.fromString("CUSTOM"))
    }

    @Test
    fun `fromString is case sensitive`() {
        assertEquals(ProjectSortOrder.ASCENDING, ProjectSortOrder.fromString("ascending"))
    }

    @Test
    fun `fromString returns ASCENDING for null`() {
        assertEquals(ProjectSortOrder.ASCENDING, ProjectSortOrder.fromString(null))
    }

    @Test
    fun `fromString returns ASCENDING for unknown value`() {
        assertEquals(ProjectSortOrder.ASCENDING, ProjectSortOrder.fromString("UNKNOWN"))
    }

    @Test
    fun `enum names match expected strings`() {
        assertEquals("ASCENDING", ProjectSortOrder.ASCENDING.name)
        assertEquals("DESCENDING", ProjectSortOrder.DESCENDING.name)
        assertEquals("CUSTOM", ProjectSortOrder.CUSTOM.name)
    }
}
