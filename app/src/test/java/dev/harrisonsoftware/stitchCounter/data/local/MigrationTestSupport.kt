package dev.harrisonsoftware.stitchCounter.data.local

import android.app.Instrumentation
import android.content.Context
import android.content.ContextWrapper
import android.content.res.AssetManager
import android.database.Cursor
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.test.platform.app.InstrumentationRegistry
import io.mockk.every
import io.mockk.mockk
import java.io.File

typealias TableSnapshot = List<List<Any?>>

object MigrationTestSupport {

    private const val SEED_RESOURCE_DIRECTORY = "migration"
    private const val SCHEMA_FILE_SUFFIX = ".json"
    private const val SCHEMA_DIRECTORY = "schemas"

    fun instrumentationReadingSchemasFromDisk(): Instrumentation {
        val realInstrumentation = InstrumentationRegistry.getInstrumentation()
        val schemaAssets = mockk<AssetManager> {
            every { open(any()) } answers { File(SCHEMA_DIRECTORY, firstArg<String>()).inputStream() }
        }
        val contextServingSchemas = object : ContextWrapper(realInstrumentation.targetContext) {
            override fun getAssets(): AssetManager = schemaAssets
        }
        return object : Instrumentation() {
            override fun getContext(): Context = contextServingSchemas
            override fun getTargetContext(): Context = realInstrumentation.targetContext
        }
    }

    fun exportedSchemaVersions(): List<Int> {
        val schemaDirectory = File(SCHEMA_DIRECTORY, AppDatabase::class.java.name)
        return schemaDirectory.listFiles().orEmpty()
            .filter { it.name.endsWith(SCHEMA_FILE_SUFFIX) }
            .mapNotNull { it.name.removeSuffix(SCHEMA_FILE_SUFFIX).toIntOrNull() }
            .sorted()
    }

    fun seedStatementsForVersion(version: Int): List<String> {
        val resourcePath = "$SEED_RESOURCE_DIRECTORY/seed_v$version.sql"
        val seedStream = javaClass.classLoader?.getResourceAsStream(resourcePath)
            ?: return emptyList()
        return seedStream.bufferedReader().useLines { lines ->
            lines.filter { it.startsWith("INSERT") }.toList()
        }
    }

    fun SupportSQLiteDatabase.seedForVersion(version: Int) {
        seedStatementsForVersion(version).forEach(::execSQL)
    }

    fun SupportSQLiteDatabase.columnNames(table: String): List<String> =
        query("PRAGMA table_info($table)").use { cursor ->
            buildList {
                while (cursor.moveToNext()) add(cursor.getString(cursor.getColumnIndexOrThrow("name")))
            }
        }

    fun SupportSQLiteDatabase.snapshot(table: String, columns: List<String>): TableSnapshot =
        query("SELECT ${columns.joinToString(",")} FROM $table ORDER BY _id").use { cursor ->
            buildList {
                while (cursor.moveToNext()) add(cursor.readRow())
            }
        }

    private fun Cursor.readRow(): List<Any?> =
        (0 until columnCount).map { column ->
            when (getType(column)) {
                Cursor.FIELD_TYPE_NULL -> null
                Cursor.FIELD_TYPE_INTEGER -> getLong(column)
                Cursor.FIELD_TYPE_FLOAT -> getDouble(column)
                Cursor.FIELD_TYPE_BLOB -> getBlob(column).toList()
                else -> getString(column)
            }
        }
}
