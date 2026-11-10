package dev.harrisonsoftware.stitchCounter.data.backup

import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BackupFormatTest {

    private val json = Json { ignoreUnknownKeys = true }

    private fun projectJson(extraFields: String = "") = """
        {"id":1,"type":"single","title":"Scarf","stitch_counter_number":1,"stitch_adjustment":1,
         "row_counter_number":0,"row_adjustment":1,"total_rows":0,"image_paths":[]$extraFields}
    """.trimIndent()

    @Test
    fun `project without sort_order decodes to null`() {
        assertNull(json.decodeFromString<BackupProject>(projectJson()).sortOrder)
    }

    @Test
    fun `project with sort_order decodes the value`() {
        val project = json.decodeFromString<BackupProject>(projectJson(""","sort_order":6"""))

        assertEquals(6, project.sortOrder)
    }
}
