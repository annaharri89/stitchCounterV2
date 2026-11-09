package dev.harrisonsoftware.stitchCounter.domain.usecase

import dev.harrisonsoftware.stitchCounter.data.backup.FileSystemProvider
import dev.harrisonsoftware.stitchCounter.data.repo.ProjectRepository
import dev.harrisonsoftware.stitchCounter.domain.mapper.toDomain
import dev.harrisonsoftware.stitchCounter.domain.mapper.toEntity
import dev.harrisonsoftware.stitchCounter.domain.model.Project
import dev.harrisonsoftware.stitchCounter.domain.model.ProjectMoveDirection
import dev.harrisonsoftware.stitchCounter.domain.model.calculateSortOrderAssignmentsAfterMove
import dev.harrisonsoftware.stitchCounter.domain.model.ProjectType
import dev.harrisonsoftware.stitchCounter.domain.validation.ProjectValidator
import dev.harrisonsoftware.stitchCounter.logging.projectDataInfo
import dev.harrisonsoftware.stitchCounter.logging.projectDataWarn
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ObserveProjects @Inject constructor(
    private val repo: ProjectRepository
) {
    operator fun invoke(): Flow<List<Project>> = repo.observeProjects().map { list -> list.map { it.toDomain() } }
}

@Singleton
class ObserveProjectsByCustomOrder @Inject constructor(
    private val repo: ProjectRepository
) {
    operator fun invoke(): Flow<List<Project>> =
        repo.observeProjectsByCustomOrder().map { list -> list.map { it.toDomain() } }
}

@Singleton
class MoveProjectInCustomOrder @Inject constructor(
    private val repo: ProjectRepository
) {
    suspend operator fun invoke(
        projectsInCustomOrder: List<Project>,
        projectId: Int,
        direction: ProjectMoveDirection
    ) {
        val assignments = calculateSortOrderAssignmentsAfterMove(projectsInCustomOrder, projectId, direction)
        if (assignments.isNotEmpty()) {
            repo.updateSortOrders(assignments)
        }
    }
}

@Singleton
class GetProject @Inject constructor(
    private val repo: ProjectRepository
) {
    suspend operator fun invoke(id: Int): Project? = repo.getProject(id)?.toDomain()
}

@Singleton
class UpsertProject @Inject constructor(
    private val repo: ProjectRepository
) {
    suspend operator fun invoke(project: Project): UpsertProjectResult {
        if (!ProjectValidator.isTitleValid(project.title)) {
            return UpsertProjectResult.InvalidTitle
        }
        val trimmedTitle = project.title.trim()
        val projectId = repo.upsert(project.copy(title = trimmedTitle).toEntity())
        return UpsertProjectResult.Success(projectId)
    }
}

sealed interface UpsertProjectResult {
    data class Success(val projectId: Long) : UpsertProjectResult
    data object InvalidTitle : UpsertProjectResult
}

@Singleton
class DeleteProject @Inject constructor(
    private val repo: ProjectRepository,
    private val fileSystemProvider: FileSystemProvider,
) {
    suspend operator fun invoke(project: Project) {
        projectDataInfo("delete_single_start projectId=${project.id} title=${project.title}")
        deleteProjectImageFiles(project.imagePaths, fileSystemProvider)
        repo.delete(project.toEntity())
        projectDataInfo("delete_single_done projectId=${project.id}")
    }
}

@Singleton
class DeleteProjects @Inject constructor(
    private val repo: ProjectRepository,
    private val fileSystemProvider: FileSystemProvider,
) {
    suspend operator fun invoke(projects: List<Project>) {
        if (projects.isNotEmpty()) {
            val projectIds = projects.joinToString(separator = ",") { it.id.toString() }
            projectDataInfo("delete_bulk_start count=${projects.size} projectIds=[$projectIds]")
            val allImagePaths = projects.flatMap { it.imagePaths }
            deleteProjectImageFiles(allImagePaths, fileSystemProvider)
            repo.deleteByIds(projects.map { it.id })
            projectDataInfo("delete_bulk_done count=${projects.size}")
        }
    }
}

@Singleton
class UpdateSingleCounterValues @Inject constructor(
    private val repo: ProjectRepository
) {
    suspend operator fun invoke(
        id: Int,
        stitchCount: Int,
        stitchAdjustment: Int,
        totalStitchesEver: Int,
        clearCompletedAt: Boolean = false,
        updatedAt: Long
    ) = repo.updateSingleCounterValues(
        id = id,
        stitchCount = stitchCount,
        stitchAdjustment = stitchAdjustment,
        totalStitchesEver = totalStitchesEver,
        clearCompletedAt = clearCompletedAt,
        updatedAt = updatedAt
    )
}

@Singleton
class UpdateDoubleCounterValues @Inject constructor(
    private val repo: ProjectRepository
) {
    suspend operator fun invoke(
        id: Int,
        stitchCount: Int,
        stitchAdjustment: Int,
        rowCount: Int,
        rowAdjustment: Int,
        totalStitchesEver: Int,
        clearCompletedAt: Boolean = false,
        updatedAt: Long
    ) = repo.updateDoubleCounterValues(
        id = id,
        stitchCount = stitchCount,
        stitchAdjustment = stitchAdjustment,
        rowCount = rowCount,
        rowAdjustment = rowAdjustment,
        totalStitchesEver = totalStitchesEver,
        clearCompletedAt = clearCompletedAt,
        updatedAt = updatedAt
    )
}

@Singleton
class UpdateRowAndRepeatValues @Inject constructor(
    private val repo: ProjectRepository
) {
    suspend operator fun invoke(
        id: Int,
        repeatCount: Int,
        rowCount: Int,
        rowsPerRepeat: Int,
        repeatGoal: Int,
        clearCompletedAt: Boolean = false,
        updatedAt: Long
    ) = repo.updateRowAndRepeatValues(
        id = id,
        repeatCount = repeatCount,
        rowCount = rowCount,
        rowsPerRepeat = rowsPerRepeat,
        repeatGoal = repeatGoal,
        clearCompletedAt = clearCompletedAt,
        updatedAt = updatedAt
    )
}

@Singleton
class UpdateProjectDetailValues @Inject constructor(
    private val repo: ProjectRepository
) {
    suspend operator fun invoke(
        id: Int,
        title: String,
        notes: String,
        totalRows: Int,
        rowsPerRepeat: Int,
        projectType: ProjectType,
        imagePaths: List<String>,
        completedAt: Long?,
        updatedAt: Long
    ): UpdateProjectDetailResult {
        if (!ProjectValidator.isTitleValid(title)) {
            return UpdateProjectDetailResult.InvalidTitle
        }
        if (!ProjectValidator.areTotalRowsValidForType(totalRows, projectType)) {
            return UpdateProjectDetailResult.InvalidTotalRows
        }
        if (projectType == ProjectType.ROW_AND_REPEAT && !ProjectValidator.areRowsPerRepeatValid(rowsPerRepeat)) {
            return UpdateProjectDetailResult.InvalidRowsPerRepeat
        }
        if (projectType == ProjectType.ROW_AND_REPEAT) {
            repo.updateRowAndRepeatProjectDetailValues(
                id = id,
                title = title,
                notes = notes,
                repeatGoal = totalRows,
                rowsPerRepeat = rowsPerRepeat,
                imagePaths = imagePaths,
                completedAt = completedAt,
                updatedAt = updatedAt,
            )
        } else {
            repo.updateProjectDetailValues(
                id = id,
                title = title,
                notes = notes,
                totalRows = totalRows,
                imagePaths = imagePaths,
                completedAt = completedAt,
                updatedAt = updatedAt,
            )
        }
        return UpdateProjectDetailResult.Success
    }
}

sealed interface UpdateProjectDetailResult {
    data object Success : UpdateProjectDetailResult
    data object InvalidTitle : UpdateProjectDetailResult
    data object InvalidTotalRows : UpdateProjectDetailResult
    data object InvalidRowsPerRepeat : UpdateProjectDetailResult
}

private fun deleteProjectImageFiles(
    imagePaths: List<String>,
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
