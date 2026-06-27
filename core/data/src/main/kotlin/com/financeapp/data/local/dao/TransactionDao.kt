package com.financeapp.data.local.dao

import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.financeapp.data.local.entity.TransactionEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime

@Dao
interface TransactionDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(transactions: List<TransactionEntity>): List<Long>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(transaction: TransactionEntity): Long

    @Update
    suspend fun update(transaction: TransactionEntity): Int

    @Query("DELETE FROM transactions WHERE id = :id")
    suspend fun deleteById(id: String): Int

    @Query("UPDATE transactions SET isDeleted = 1, updatedAt = :updatedAt WHERE id = :id")
    suspend fun softDelete(id: String, updatedAt: LocalDateTime): Int

    @Query("DELETE FROM transactions WHERE isDeleted = 1 AND updatedAt < :cutoffDate")
    suspend fun purgeDeleted(cutoffDate: LocalDateTime): Int

    @Query("SELECT * FROM transactions WHERE id = :id AND isDeleted = 0")
    suspend fun getById(id: String): TransactionEntity?

    @Query("SELECT * FROM transactions WHERE accountId = :accountId AND isDeleted = 0 ORDER BY dateTime DESC")
    fun observeByAccount(accountId: String): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions WHERE categoryId = :categoryId AND isDeleted = 0 ORDER BY dateTime DESC")
    fun observeByCategory(categoryId: String): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions WHERE date BETWEEN :startDate AND :endDate AND isDeleted = 0 ORDER BY dateTime DESC")
    fun observeByDateRange(startDate: LocalDate, endDate: LocalDate): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions WHERE type = :type AND isDeleted = 0 ORDER BY dateTime DESC")
    fun observeByType(type: String): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions WHERE isRecurring = 1 AND isDeleted = 0 AND (recurringEndDate IS NULL OR recurringEndDate >= :date) ORDER BY dateTime")
    suspend fun getRecurringDue(date: LocalDate): List<TransactionEntity>

    @Query("SELECT * FROM transactions WHERE isDeleted = 0 ORDER BY dateTime DESC")
    fun observeAllPaged(): PagingSource<Int, TransactionEntity>

    @Query("SELECT * FROM transactions WHERE isDeleted = 0 ORDER BY dateTime DESC LIMIT :limit OFFSET :offset")
    suspend fun getPaged(limit: Int, offset: Int): List<TransactionEntity>

    @Query("SELECT COUNT(*) FROM transactions WHERE isDeleted = 0")
    suspend fun getCount(): Int

    @Transaction
    @Query("SELECT * FROM transactions WHERE (description LIKE :query OR note LIKE :query OR tags LIKE :query) AND isDeleted = 0 ORDER BY dateTime DESC LIMIT :limit")
    suspend fun search(query: String, limit: Int): List<TransactionEntity>

    @Query("SELECT SUM(amountCents) FROM transactions WHERE accountId = :accountId AND type = 'INCOME' AND isDeleted = 0")
    suspend fun getTotalIncomeByAccount(accountId: String): Long?

    @Query("SELECT SUM(amountCents) FROM transactions WHERE accountId = :accountId AND type = 'EXPENSE' AND isDeleted = 0")
    suspend fun getTotalExpenseByAccount(accountId: String): Long?

    @Query("SELECT categoryId, SUM(amountCents) as total FROM transactions WHERE accountId = :accountId AND type = 'EXPENSE' AND isDeleted = 0 GROUP BY categoryId")
    suspend fun getExpensesByCategory(accountId: String): List<CategoryTotal>

    @Query("SELECT strftime('%Y-%m', date) as month, SUM(amountCents) as total FROM transactions WHERE accountId = :accountId AND type = 'EXPENSE' AND isDeleted = 0 GROUP BY month ORDER BY month")
    suspend fun getMonthlyExpenses(accountId: String): List<MonthlyTotal>

    data class CategoryTotal(
        val categoryId: String,
        val total: Long
    )

    data class MonthlyTotal(
        val month: String,
        val total: Long
    )
}