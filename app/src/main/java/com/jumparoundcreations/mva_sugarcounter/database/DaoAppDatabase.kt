package com.jumparoundcreations.mva_sugarcounter.database

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.jumparoundcreations.mva_sugarcounter.data.SugarEntry
import com.jumparoundcreations.mva_sugarcounter.data.categoryData.Category
import com.jumparoundcreations.mva_sugarcounter.data.historyData.DateGramSummary
import com.jumparoundcreations.mva_sugarcounter.data.productData.Product
import kotlinx.coroutines.flow.Flow

@Dao
interface DaoAppDatabase {
    // SugarEntry

    @Insert
    suspend fun insertSugarEntry(vararg sugarEntry: SugarEntry)

    @Query(
        "UPDATE sugarEntriesTable SET " +
            "gramPerHundred = :gramPerHundred, " +
            "gramPerPiece = :gramPerPiece, " +
            "quantity = :quantity, " +
            "amount = :amount, " +
            "gramTotal = :gramTotal " +
            "WHERE id = :id",
    )
    suspend fun updateSugarEntry(
        id: Int,
        gramPerHundred: Double?,
        gramPerPiece: Double?,
        quantity: Double?,
        amount: Double?,
        gramTotal: Double?,
    )

    @Query("SELECT * FROM sugarEntriesTable WHERE id = :id")
    suspend fun getSugarEntryById(id: Int): SugarEntry?

    // On the timeline startPoint is further to the left/in the past than endPoint
    @Query(
        """
        SELECT * FROM sugarEntriesTable 
        WHERE currentTimestamp > :startPoint AND currentTimestamp < :endPoint 
        """,
    )
    fun getEntriesInTimeframe(
        startPoint: Long,
        endPoint: Long,
    ): Flow<List<SugarEntry>>

    @Query("""SELECT * FROM sugarEntriesTable""")
    suspend fun getAllEntries(): List<SugarEntry>

    @Query("""DELETE FROM sugarEntriesTable WHERE id = (SELECT MAX(id) FROM sugarEntriesTable)""")
    suspend fun deleteLastEntry()

    @Query("""DELETE FROM sugarEntriesTable WHERE id = :id""")
    suspend fun deleteSpecificEntryRow(id: Int)

    @Query(
        """
        SELECT * FROM sugarEntriesTable 
        WHERE category = :category 
        ORDER BY id DESC LIMIT 1
        """,
    )
    suspend fun checkIfEntryExistsForCategory(category: String): SugarEntry?

    @Query("""SELECT SUM(gramTotal) FROM sugarEntriesTable WHERE date = :dateString""")
    fun getGramSumForSpecificDate(dateString: String): Int?

    @Query("SELECT category FROM sugarEntriesTable WHERE currentTimestamp < :deletionPointInTime")
    fun getCategoriesOfSugarEntriesToBeDeleted(deletionPointInTime: Long): List<String>

    @Query(
        """
        SELECT EXISTS(
            SELECT 1 FROM sugarEntriesTable 
            WHERE category = :category AND currentTimestamp > :deletionPointInTime
        )
        """,
    )
    fun checkIfCategoryIsPresentSinceInSugarTable(
        category: String,
        deletionPointInTime: Long,
    ): Boolean

    @Query("""DELETE FROM sugarEntriesTable WHERE currentTimestamp < :deletionPointInTime""")
    fun deleteEntriesSugarOlderThanN(deletionPointInTime: Long)

    @Query(
        """
        UPDATE sugarEntriesTable SET category = :newCategory 
        WHERE category = :oldCategory AND 
        (currentTimestamp > :startPoint AND currentTimestamp < :endPoint)
        """,
    )
    fun updateEntrySugarCategoryOfLastXDays(
        oldCategory: String,
        newCategory: String,
        startPoint: Long,
        endPoint: Long,
    )

    @Query("""
    SELECT date, SUM(gramTotal) as totalGram 
    FROM sugarEntriesTable 
    WHERE currentTimestamp >= :sinceTimestamp 
    GROUP BY date
""")
    fun getGramSummariesByDate(sinceTimestamp: Long): Flow<List<DateGramSummary>>

    // Products

    @Insert
    suspend fun insertProduct(vararg product: Product)

    @Update
    suspend fun updateProduct(vararg product: Product)

    @Query("UPDATE product_table SET productName = :newProduct WHERE productName = :oldProduct ")
    suspend fun updateProductOnEdit(
        oldProduct: String,
        newProduct: String,
    )

    @Query("""SELECT * FROM product_table""")
    fun getAllProducts(): LiveData<List<Product>>

    @Query("""SELECT * FROM product_table""")
    fun observeAllProducts(): Flow<List<Product>>

    @Query("""DELETE FROM product_table WHERE id = :id""")
    fun deleteSpecificProduct(id: Int)

    @Query("""DELETE FROM product_table WHERE productName = :productName""")
    suspend fun deleteSpecificProductByName(productName: String)

    @Query("""DELETE FROM product_table WHERE deletionCheckbox = 1""") // 1 = Boolean: true
    fun deleteCheckedProducts()

    @Query("""SELECT * from product_table WHERE productName = :productName LIMIT 1""")
    suspend fun getProductByProductName(productName: String): Product?

    @Query("""SELECT productName from product_table WHERE barcodeNumber = :barcodeNumber""")
    suspend fun getProductByBarcodeNumber(barcodeNumber: String): String?

    @Query("SELECT COUNT(*) FROM product_table")
    suspend fun getProductTableRowCount(): Int


    // Categories

    @Insert
    suspend fun insertCategory(vararg category: Category)

    @Update
    suspend fun updateCategory(vararg category: Category)

    @Query("UPDATE category_table SET category = :newCategory WHERE category = :oldCategory ")
    suspend fun updateCategoryOnEdit(
        oldCategory: String,
        newCategory: String,
    )

    @Query("""SELECT * FROM category_table""")
    fun getAllCategories(): LiveData<List<Category>>

    @Query("""SELECT * FROM category_table""")
    fun observeAllCategories(): Flow<List<Category>>

    @Query("""DELETE FROM category_table WHERE id = :id""")
    fun deleteSpecificCategory(id: Int)

    @Query("""DELETE FROM category_table WHERE category = :categoryName""")
    suspend fun deleteSpecificCategoryByName(categoryName: String)

    @Query("""DELETE FROM category_table WHERE deletionCheckbox = 1""") // 1 = Boolean: true
    fun deleteCheckedCategories()

    @Query("""SELECT * from category_table WHERE category = :category LIMIT 1""")
    suspend fun getCategoryByCategoryName(category: String): Category

    @Query("""SELECT category from category_table WHERE barcodeNumber = :barcodeNumber""")
    suspend fun getCategoryByBarcodeNumber(barcodeNumber: String): String?

    @Query("SELECT COUNT(*) FROM category_table")
    suspend fun getCategoryTableRowCount(): Int
}
