package com.jumparoundcreations.mva_sugarcounter.database

import androidx.room.migration.Migration
import androidx.room.testing.MigrationTestHelper
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.IOException

@RunWith(AndroidJUnit4::class)
class AppDatabaseTest {
    /*
    Table name of table that is tested: calories_table
    Mandatory for the test are both json schemes, the origin and the target scheme of the migration.
    These schemes need to be generated first by adding the migration to the main app and building the app
    Also check within the JSON files that both schemes have the expected fields
     */

    private val TEST_DB = "migration-test"

    @get:Rule
    val helper: MigrationTestHelper =
        MigrationTestHelper(
            // Instrumentation allows test cases to interact with app components like databases, activities, services, and UI.
            instrumentation = InstrumentationRegistry.getInstrumentation(),
            databaseClass = AppDatabase::class.java,
            // Specs is a list of AutoMigrationSpec implementations.
            specs = emptyList(),
            // OpenFactory creates an SQLite database instance that Room will use inside the test environment.
            openFactory = FrameworkSQLiteOpenHelperFactory(),
        )
    private val MIGRATION_8_9 =
        object : Migration(8, 9) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE calories_table ADD COLUMN caloriesPerPiece INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE calories_table ADD COLUMN caloriesAmount INTEGER NOT NULL DEFAULT 1")
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_category_table_category` ON `category_table` (`category`)")
            }
        }

    @Test
    @Throws(IOException::class)
    fun migrate8To9() {
        // Step 1: Create the database at version X
        val db = helper.createDatabase(TEST_DB, 8)
        db.execSQL(
            "INSERT INTO calories_table (currentTimestamp, date, category, caloriesTotal) VALUES (1740250521, '2025-02-22', 'Pizza', 800)",
        )

        // Step 1.1: Check column count
        val cursorOne = db.query("PRAGMA table_info(calories_table)")
        val columnCountBefore = cursorOne.count
        cursorOne.close()

        db.close()

        val dbMigrated = helper.runMigrationsAndValidate(TEST_DB, 9, true, MIGRATION_8_9)

        // Step 2: Query to verify that the migration worked
        val cursor = dbMigrated.query("SELECT * FROM calories_table")
        cursor.moveToFirst()

        // Step 3: Check if indexes are correct
        val currentTimestamp = cursor.getColumnIndex("currentTimestamp")
        assertTrue(currentTimestamp != -1)
        val category = cursor.getColumnIndex("category")
        assertTrue(category != -1)
        val caloriesPerPiece = cursor.getColumnIndex("caloriesPerPiece")
        assertTrue(caloriesPerPiece != -1)
        val caloriesAmount = cursor.getColumnIndex("caloriesAmount")
        assertTrue(caloriesAmount != -1) // Ensure the column exists
        assertEquals(1, cursor.getInt(caloriesAmount))
        cursor.close()

        // Step 4: Check column count
        val cursorTwo = dbMigrated.query("PRAGMA table_info(calories_table)")
        val columnCountAfter = cursorTwo.count
        cursorTwo.close()

        // Step 5: Verify the column count before and after migration
        assertEquals(5, columnCountBefore)
        assertEquals(7, columnCountAfter)
    }

    @Test
    @Throws(IOException::class)
    fun migrate12To13() {
        val db = helper.createDatabase(TEST_DB, 12)
        db.execSQL(
            "INSERT INTO category_table (id, category, deletionCheckbox, barcodeNumber) VALUES (1, 'Smarties', 0, '40345512')",
        )
        db.execSQL(
            "INSERT INTO category_table (id, category, deletionCheckbox, barcodeNumber) VALUES (2, 'Oreo', 1, '7622210826251')",
        )
        db.close()

        val dbMigrated = helper.runMigrationsAndValidate(TEST_DB, 13, true, AppDatabase.migration_12_13)

        val cursor =
            dbMigrated.query(
                "SELECT productName, brand, barcodeNumber, countriesAvailableIn, deletionCheckbox " +
                    "FROM product_table ORDER BY productName ASC",
            )
        assertEquals(2, cursor.count)

        cursor.moveToFirst()
        assertEquals("Oreo", cursor.getString(0))
        assertEquals("", cursor.getString(1))
        assertEquals("7622210826251", cursor.getString(2))
        assertEquals("", cursor.getString(3))
        assertEquals(1, cursor.getInt(4))

        cursor.moveToNext()
        assertEquals("Smarties", cursor.getString(0))
        assertEquals("", cursor.getString(1))
        assertEquals("40345512", cursor.getString(2))
        assertEquals("", cursor.getString(3))
        assertEquals(0, cursor.getInt(4))
        cursor.close()
    }

    @Test
    @Throws(IOException::class)
    fun migrate12To13WithNoCategories() {
        helper.createDatabase(TEST_DB, 12).close()

        val migrated = helper.runMigrationsAndValidate(TEST_DB, 13, true, AppDatabase.migration_12_13)

        migrated.query("SELECT id FROM product_table").use { assertEquals(0, it.count) }
        migrated.query("SELECT name FROM sqlite_master WHERE type = 'table' AND name = 'category_table'").use {
            assertEquals(0, it.count)
        }
    }

    @Test
    fun migrate12To13KeepsHighestIdPerBarcodeAndPreservesHistory() {
        val db = helper.createDatabase(TEST_DB, 12)
        db.execSQL(
            """
            INSERT INTO category_table (id, category, barcodeNumber, deletionCheckbox)
            VALUES (1, 'Old', '00123', 0),
                   (2, 'New', ' 00123 ', 1),
                   (3, 'Other', '123', 0),
                   (4, 'Apple', '', 0),
                   (5, 'Pear', '   ', 0)
            """.trimIndent(),
        )
        db.execSQL(
            "INSERT INTO sugarEntriesTable (currentTimestamp, date, category, entryType) VALUES (1, '2026-01-01', 'Old', 'PerPiece')",
        )
        db.close()

        val migrated = helper.runMigrationsAndValidate(TEST_DB, 13, true, AppDatabase.migration_12_13)
        migrated
            .query(
                "SELECT id, productName, brand, countriesAvailableIn, deletionCheckbox FROM product_table WHERE barcodeNumber = '00123'",
            ).use {
                assertEquals(1, it.count)
                assertTrue(it.moveToFirst())
                assertEquals(2, it.getInt(0))
                assertEquals("New", it.getString(1))
                assertEquals("", it.getString(2))
                assertEquals("", it.getString(3))
                assertEquals(1, it.getInt(4))
            }
        migrated.query("SELECT id FROM product_table WHERE barcodeNumber IS NULL").use { assertEquals(2, it.count) }
        migrated.query("SELECT category FROM sugarEntriesTable").use {
            assertTrue(it.moveToFirst())
            assertEquals("Old", it.getString(0))
        }
        migrated.execSQL("UPDATE OR IGNORE product_table SET barcodeNumber = '00123' WHERE id = 3")
        migrated.query("SELECT barcodeNumber FROM product_table WHERE id = 3").use {
            assertTrue(it.moveToFirst())
            assertEquals("123", it.getString(0))
        }
    }
}
