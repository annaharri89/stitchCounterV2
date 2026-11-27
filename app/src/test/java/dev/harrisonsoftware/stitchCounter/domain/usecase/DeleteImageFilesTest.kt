package dev.harrisonsoftware.stitchCounter.domain.usecase

import dev.harrisonsoftware.stitchCounter.data.backup.FileSystemProvider
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class DeleteImageFilesTest {

    @get:Rule
    val temporaryFolder = TemporaryFolder()

    private lateinit var filesDirectory: File
    private lateinit var deleteImageFiles: DeleteImageFiles

    @Before
    fun setUp() {
        filesDirectory = temporaryFolder.newFolder("files")
        File(filesDirectory, "project_images").mkdirs()
        val fileSystemProvider = object : FileSystemProvider {
            override fun getCacheDirectory(): File = temporaryFolder.newFolder("cache")
            override fun getFilesDirectory(): File = filesDirectory
            override fun getExternalFilesDirectory(): File? = null
        }
        deleteImageFiles = DeleteImageFiles(fileSystemProvider)
    }

    private fun createImage(relativePath: String): File =
        File(filesDirectory, relativePath).apply { writeText("image") }

    @Test
    fun `deletes the requested image files`() = runTest {
        val first = createImage("project_images/first.jpg")
        val second = createImage("project_images/second.jpg")

        deleteImageFiles(listOf("project_images/first.jpg", "project_images/second.jpg"))

        assertFalse(first.exists())
        assertFalse(second.exists())
    }

    @Test
    fun `leaves image files that were not requested`() = runTest {
        createImage("project_images/removed.jpg")
        val kept = createImage("project_images/kept.jpg")

        deleteImageFiles(listOf("project_images/removed.jpg"))

        assertTrue(kept.exists())
    }

    @Test
    fun `ignores paths whose files do not exist`() = runTest {
        val kept = createImage("project_images/kept.jpg")

        deleteImageFiles(listOf("project_images/missing.jpg", "project_images/kept.jpg"))

        assertFalse(kept.exists())
    }
}
