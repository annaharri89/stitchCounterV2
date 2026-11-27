package dev.harrisonsoftware.stitchCounter.feature.library

import dev.harrisonsoftware.stitchCounter.domain.model.ProjectSortOrder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class ScrollResetTrackerTest {

    @Test
    fun `token is stable while the sort order is unchanged`() {
        val tracker = ScrollResetTracker(ProjectSortOrder.ASCENDING)

        assertEquals(tracker.resetTokenFor(ProjectSortOrder.ASCENDING), tracker.resetTokenFor(ProjectSortOrder.ASCENDING))
    }

    @Test
    fun `token changes when the sort order changes`() {
        val tracker = ScrollResetTracker(ProjectSortOrder.ASCENDING)
        val initialToken = tracker.resetTokenFor(ProjectSortOrder.ASCENDING)

        assertNotEquals(initialToken, tracker.resetTokenFor(ProjectSortOrder.DESCENDING))
    }

    @Test
    fun `token is stable when a drag switches to custom order`() {
        val tracker = ScrollResetTracker(ProjectSortOrder.ASCENDING)
        val initialToken = tracker.resetTokenFor(ProjectSortOrder.ASCENDING)

        tracker.expectSwitchToCustomWithoutReset(ProjectSortOrder.ASCENDING)

        assertEquals(initialToken, tracker.resetTokenFor(ProjectSortOrder.CUSTOM))
    }

    @Test
    fun `skip applies once so a later menu change resets`() {
        val tracker = ScrollResetTracker(ProjectSortOrder.ASCENDING)
        tracker.expectSwitchToCustomWithoutReset(ProjectSortOrder.ASCENDING)
        val tokenAfterDragSwitch = tracker.resetTokenFor(ProjectSortOrder.CUSTOM)

        assertNotEquals(tokenAfterDragSwitch, tracker.resetTokenFor(ProjectSortOrder.DESCENDING))
    }

    @Test
    fun `dragging while already custom does not suppress the next reset`() {
        val tracker = ScrollResetTracker(ProjectSortOrder.CUSTOM)
        val initialToken = tracker.resetTokenFor(ProjectSortOrder.CUSTOM)

        tracker.expectSwitchToCustomWithoutReset(ProjectSortOrder.CUSTOM)

        assertNotEquals(initialToken, tracker.resetTokenFor(ProjectSortOrder.ASCENDING))
    }
}
