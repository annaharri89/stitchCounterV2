package dev.harrisonsoftware.stitchCounter.data.local

import android.content.Context
import androidx.room.Room
import androidx.room.testing.MigrationTestHelper
import androidx.test.core.app.ApplicationProvider
import dev.harrisonsoftware.stitchCounter.data.local.MigrationTestSupport.columnNames
import dev.harrisonsoftware.stitchCounter.data.local.MigrationTestSupport.exportedSchemaVersions
import dev.harrisonsoftware.stitchCounter.data.local.MigrationTestSupport.instrumentationReadingSchemasFromDisk
import dev.harrisonsoftware.stitchCounter.data.local.MigrationTestSupport.seedForVersion
import dev.harrisonsoftware.stitchCounter.data.local.MigrationTestSupport.seedStatementsForVersion
import dev.harrisonsoftware.stitchCounter.data.local.MigrationTestSupport.snapshot
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class AppDatabaseMigrationChainTest {

    private val databaseName = "migration-chain-test"
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val historicalVersions = exportedSchemaVersions().dropLast(1)
    private val latestVersion = exportedSchemaVersions().last()

    @get:Rule
    val migrationTestHelper = MigrationTestHelper(
        instrumentationReadingSchemasFromDisk(),
        AppDatabase::class.java
    )

    @After
    fun deleteTestDatabase() {
        context.deleteDatabase(databaseName)
    }

    private fun createSeededDatabase(version: Int) =
        migrationTestHelper.createDatabase(databaseName, version).apply { seedForVersion(version) }

    private fun migrateToLatest() = migrationTestHelper.runMigrationsAndValidate(
        databaseName, latestVersion, true, *DatabaseMigrations.ALL
    )

    @Test
    fun `exported schemas cover every version up to the latest without gaps`() {
        assertEquals((1..latestVersion).toList(), exportedSchemaVersions())
    }

    @Test
    fun `every historical version has realistic seed data`() {
        historicalVersions.forEach { version ->
            assertTrue(
                "Missing or empty app/src/test/resources/migration/seed_v$version.sql",
                seedStatementsForVersion(version).isNotEmpty()
            )
        }
    }

    @Test
    fun `every historical version migrates to the latest and passes Room schema validation`() {
        historicalVersions.forEach { version ->
            createSeededDatabase(version).close()

            migrateToLatest().close()

            context.deleteDatabase(databaseName)
        }
    }

    @Test
    fun `every historical version opens with the current Room database after migration`() {
        historicalVersions.forEach { version ->
            createSeededDatabase(version).close()
            migrateToLatest().close()

            val database = Room.databaseBuilder(context, AppDatabase::class.java, databaseName)
                .addMigrations(*DatabaseMigrations.ALL)
                .allowMainThreadQueries()
                .build()
            val projectCount = runBlocking { database.projectDao().observeAllByCustomOrder().first().size }
            val noteCount = runBlocking { database.noteDao().observeAll().first().size }
            database.close()

            assertEquals(
                seedStatementsForVersion(version).count { it.startsWith("INSERT INTO entry") },
                projectCount
            )
            assertEquals(
                seedStatementsForVersion(version).count { it.startsWith("INSERT INTO note") },
                noteCount
            )
            context.deleteDatabase(databaseName)
        }
    }

    @Test
    fun `every historical version keeps all project rows unchanged after migration`() {
        historicalVersions.forEach { version ->
            val before = createSeededDatabase(version).run {
                val columns = columnNames("entry")
                (columns to snapshot("entry", columns)).also { close() }
            }

            val after = migrateToLatest().run { snapshot("entry", before.first).also { close() } }

            assertEquals("Project rows changed migrating from version $version", before.second, after)
            context.deleteDatabase(databaseName)
        }
    }

    @Test
    fun `every historical version keeps all note rows unchanged after migration`() {
        historicalVersions.filter { version ->
            seedStatementsForVersion(version).any { it.startsWith("INSERT INTO note") }
        }.forEach { version ->
            val before = createSeededDatabase(version).run {
                val columns = columnNames("note")
                (columns to snapshot("note", columns)).also { close() }
            }

            val after = migrateToLatest().run { snapshot("note", before.first).also { close() } }

            assertEquals("Note rows changed migrating from version $version", before.second, after)
            context.deleteDatabase(databaseName)
        }
    }

    @Test
    fun `migrating a version 1 database creates an empty notes table`() {
        createSeededDatabase(1).close()

        val migrated = migrateToLatest()
        val noteRows = migrated.snapshot("note", listOf("_id"))
        migrated.close()

        assertTrue(noteRows.isEmpty())
    }

    @Test
    fun `migration backfills sort order from project ids keeping id gaps`() {
        createSeededDatabase(2).close()

        val migrated = migrateToLatest()
        val rows = migrated.snapshot("entry", listOf("_id", "sort_order"))
        migrated.close()

        assertTrue(rows.isNotEmpty())
        rows.forEach { (id, sortOrder) -> assertEquals(id, sortOrder) }
    }
}
