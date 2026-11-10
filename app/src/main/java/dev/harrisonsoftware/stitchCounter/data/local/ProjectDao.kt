package dev.harrisonsoftware.stitchCounter.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object (DAO) for ProjectEntity database operations.
 *
 * This interface defines all database operations for managing knitting/crochet projects.
 * All write operations are suspend functions to ensure they run on background threads.
 * Query operations return Flow for reactive UI updates.
 */
@Dao
interface ProjectDao {

    /**
     * Observes all projects ordered by ID (ascending).
     *
     * @return Flow<List<ProjectEntity>> Reactive stream of all projects
     */
    @Query("SELECT * FROM entry ORDER BY _id ASC")
    fun observeAll(): Flow<List<ProjectEntity>>

    /**
     * Observes all projects ordered by user-defined sort order (custom drag-and-drop).
     *
     * @return Flow<List<ProjectEntity>> Reactive stream of projects in custom order
     */
    @Query("SELECT * FROM entry ORDER BY sort_order ASC, _id ASC")
    fun observeAllByCustomOrder(): Flow<List<ProjectEntity>>

    /**
     * Retrieves a specific project by its unique ID.
     *
     * @param id The unique identifier of the project to retrieve
     * @return ProjectEntity? The project if found, null otherwise
     */
    @Query("SELECT * FROM entry WHERE _id = :id")
    suspend fun getById(id: Int): ProjectEntity?

    /**
     * Inserts a new project or replaces an existing one.
     *
     * Uses REPLACE conflict strategy, which means if a project with the same ID exists,
     * it will be replaced with the new data. If no conflict occurs, a new project is inserted.
     *
     * @param entity The project entity to insert or replace
     * @return Long The row ID of the inserted/updated record
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: ProjectEntity): Long

    /**
     * Deletes a project from the database.
     *
     * The project must exist in the database. If the project doesn't exist,
     * this operation will have no effect.
     *
     * @param entity The project entity to delete
     */
    @Delete
    suspend fun delete(entity: ProjectEntity)

    /**
     * Deletes multiple projects from the database by their IDs.
     *
     * Projects that don't exist will be silently ignored.
     *
     * @param ids List of project IDs to delete
     */
    @Query("DELETE FROM entry WHERE _id IN (:ids)")
    suspend fun deleteByIds(ids: List<Int>)

    /**
     * Updates project detail values (title, notes, total rows, images, completed flag).
     */
    @Query(
        """
        UPDATE entry
        SET title = :title,
            notes = :notes,
            total_rows = :totalRows,
            image_paths = :imagePaths,
            completed_at = :completedAt,
            updated_at = :updatedAt
        WHERE _id = :id
    """
    )
    suspend fun updateProjectDetailValues(
        id: Int,
        title: String,
        notes: String,
        totalRows: Int,
        imagePaths: List<String>,
        completedAt: Long?,
        updatedAt: Long
    )

    /**
     * Updates row-and-repeat project detail values.
     */
    @Query(
        """
        UPDATE entry
        SET title = :title,
            notes = :notes,
            total_rows = :repeatGoal,
            row_adjustment = :rowsPerRepeat,
            image_paths = :imagePaths,
            completed_at = :completedAt,
            updated_at = :updatedAt
        WHERE _id = :id
    """
    )
    suspend fun updateRowAndRepeatProjectDetailValues(
        id: Int,
        title: String,
        notes: String,
        repeatGoal: Int,
        rowsPerRepeat: Int,
        imagePaths: List<String>,
        completedAt: Long?,
        updatedAt: Long
    )

    /**
     * Updates single counter values (stitch count, adjustment, total stitches ever).
     */
    @Query(
        """
        UPDATE entry
        SET stitch_counter_number = :stitchCount,
            stitch_adjustment = :stitchAdjustment,
            total_stitches_ever = :totalStitchesEver,
            completed_at = CASE WHEN :clearCompletedAt THEN NULL ELSE completed_at END,
            updated_at = :updatedAt
        WHERE _id = :id
    """
    )
    suspend fun updateSingleCounterValues(
        id: Int,
        stitchCount: Int,
        stitchAdjustment: Int,
        totalStitchesEver: Int,
        clearCompletedAt: Boolean,
        updatedAt: Long
    )

    /**
     * Updates the user-defined sort order for a project.
     */
    @Query("UPDATE entry SET sort_order = :sortOrder WHERE _id = :id")
    suspend fun updateSortOrder(id: Int, sortOrder: Int)

    @Query("SELECT COALESCE(MAX(sort_order), -1) + 1 FROM entry")
    suspend fun getNextSortOrder(): Int

    @Transaction
    suspend fun updateSortOrders(sortOrdersByProjectId: Map<Int, Int>) {
        sortOrdersByProjectId.forEach { (id, sortOrder) -> updateSortOrder(id, sortOrder) }
    }

    /**
     * Updates double counter values (stitch count, adjustment, row count, adjustment, total stitches ever).
     */
    @Query(
        """
        UPDATE entry
        SET stitch_counter_number = :stitchCount,
            stitch_adjustment = :stitchAdjustment,
            row_counter_number = :rowCount,
            row_adjustment = :rowAdjustment,
            total_stitches_ever = :totalStitchesEver,
            completed_at = CASE WHEN :clearCompletedAt THEN NULL ELSE completed_at END,
            updated_at = :updatedAt
        WHERE _id = :id
    """
    )
    suspend fun updateDoubleCounterValues(
        id: Int,
        stitchCount: Int,
        stitchAdjustment: Int,
        rowCount: Int,
        rowAdjustment: Int,
        totalStitchesEver: Int,
        clearCompletedAt: Boolean,
        updatedAt: Long
    )

    /**
     * Updates row-and-repeat values (repeat count, row count, rows per repeat, repeat goal).
     */
    @Query(
        """
        UPDATE entry
        SET stitch_counter_number = :repeatCount,
            row_counter_number = :rowCount,
            row_adjustment = :rowsPerRepeat,
            total_rows = :repeatGoal,
            completed_at = CASE WHEN :clearCompletedAt THEN NULL ELSE completed_at END,
            updated_at = :updatedAt
        WHERE _id = :id
    """
    )
    suspend fun updateRowAndRepeatValues(
        id: Int,
        repeatCount: Int,
        rowCount: Int,
        rowsPerRepeat: Int,
        repeatGoal: Int,
        clearCompletedAt: Boolean,
        updatedAt: Long
    )
}
