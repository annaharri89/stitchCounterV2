package dev.harrisonsoftware.stitchCounter.feature.library

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Test

class ProjectThumbnailSizeTest {

    @Test
    fun `wide cards keep the full thumbnail size`() {
        assertEquals(PROJECT_THUMBNAIL_MAX_SIZE, projectThumbnailSize(500.dp))
    }

    @Test
    fun `card exactly wide enough for the full thumbnail keeps it`() {
        assertEquals(PROJECT_THUMBNAIL_MAX_SIZE, projectThumbnailSize(376.dp))
    }

    @Test
    fun `thumbnail shrinks to leave room for the title`() {
        assertEquals(80.dp, projectThumbnailSize(356.dp))
    }

    @Test
    fun `thumbnail never shrinks below the minimum`() {
        assertEquals(PROJECT_THUMBNAIL_MIN_SIZE, projectThumbnailSize(200.dp))
    }
}
