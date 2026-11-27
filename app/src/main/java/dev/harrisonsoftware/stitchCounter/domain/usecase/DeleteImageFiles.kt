package dev.harrisonsoftware.stitchCounter.domain.usecase

import dev.harrisonsoftware.stitchCounter.data.backup.FileSystemProvider
import dev.harrisonsoftware.stitchCounter.logging.projectDataWarn
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DeleteImageFiles @Inject constructor(
    private val fileSystemProvider: FileSystemProvider,
) {
    suspend operator fun invoke(relativePaths: Collection<String>) {
        withContext(Dispatchers.IO + NonCancellable) {
            deleteProjectImageFiles(relativePaths, fileSystemProvider)
        }
    }
}

internal fun deleteProjectImageFiles(
    imagePaths: Collection<String>,
    fileSystemProvider: FileSystemProvider,
) {
    val filesDirectory = fileSystemProvider.getFilesDirectory()
    for (relativePath in imagePaths) {
        try {
            val imageFile = File(filesDirectory, relativePath)
            if (imageFile.exists()) {
                imageFile.delete()
            }
        } catch (e: Exception) {
            projectDataWarn("delete_image_failed path=$relativePath", e)
        }
    }
}
