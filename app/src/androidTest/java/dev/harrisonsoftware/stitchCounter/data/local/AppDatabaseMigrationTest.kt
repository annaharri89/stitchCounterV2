package dev.harrisonsoftware.stitchCounter.data.local

import android.content.Context
import androidx.room.Room
import androidx.room.testing.MigrationTestHelper
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AppDatabaseMigrationTest {

    private val testDatabaseName = "migration-test"

    @get:Rule
    val migrationTestHelper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        AppDatabase::class.java
    )

    @After
    fun deleteTestDatabase() {
        ApplicationProvider.getApplicationContext<Context>().deleteDatabase(testDatabaseName)
    }

    private fun SupportSQLiteDatabase.insertProject(title: String) {
        execSQL(
            """
            INSERT INTO entry (
                type, title, notes, stitch_counter_number, stitch_adjustment,
                row_counter_number, row_adjustment, total_rows, image_paths,
                created_at, updated_at, completed_at, total_stitches_ever
            ) VALUES ('single', '$title', '', 12, 1, 0, 1, 0, '[]', 1, 2, NULL, 12)
            """.trimIndent()
        )
    }

    @Test
    fun migrate_2_to_3_passes_room_schema_validation_and_backfills_sort_order() {
        migrationTestHelper.createDatabase(testDatabaseName, 2).apply {
            insertProject("First")
            insertProject("Second")
            close()
        }

        val migratedDatabase = migrationTestHelper.runMigrationsAndValidate(
            testDatabaseName, 3, true, DatabaseMigrations.MIGRATION_2_3
        )

        migratedDatabase.query("SELECT title, sort_order FROM entry ORDER BY _id").use { cursor ->
            assertEquals(2, cursor.count)
            cursor.moveToFirst()
            assertEquals("First", cursor.getString(0))
            assertEquals(1, cursor.getInt(1))
            cursor.moveToNext()
            assertEquals("Second", cursor.getString(0))
            assertEquals(2, cursor.getInt(1))
        }
    }

    @Test
    fun migrate_1_to_3_through_all_migrations_keeps_projects_and_creates_notes() {
        migrationTestHelper.createDatabase(testDatabaseName, 1).apply {
            insertProject("Scarf")
            close()
        }

        val migratedDatabase = migrationTestHelper.runMigrationsAndValidate(
            testDatabaseName, 3, true, *DatabaseMigrations.ALL
        )

        migratedDatabase.query("SELECT title, total_stitches_ever FROM entry").use { cursor ->
            assertEquals(1, cursor.count)
            cursor.moveToFirst()
            assertEquals("Scarf", cursor.getString(0))
            assertEquals(12, cursor.getInt(1))
        }
        migratedDatabase.query("SELECT COUNT(*) FROM note").use { cursor ->
            cursor.moveToFirst()
            assertEquals(0, cursor.getInt(0))
        }
    }

    @Test
    fun migrated_database_opens_with_room_and_orders_projects_by_custom_order() = runBlocking {
        migrationTestHelper.createDatabase(testDatabaseName, 2).apply {
            insertProject("First")
            insertProject("Second")
            close()
        }

        val database = Room.databaseBuilder(
            ApplicationProvider.getApplicationContext<Context>(),
            AppDatabase::class.java,
            testDatabaseName
        ).addMigrations(*DatabaseMigrations.ALL).build()

        val projectsInCustomOrder = database.projectDao().observeAllByCustomOrder().first()
        database.close()

        assertEquals(listOf("First", "Second"), projectsInCustomOrder.map { it.title })
        assertEquals(listOf(1, 2), projectsInCustomOrder.map { it.sortOrder })
    }
}
