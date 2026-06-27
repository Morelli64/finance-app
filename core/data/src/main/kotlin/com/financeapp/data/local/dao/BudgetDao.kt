package com.financeapp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.financeapp.data.local.entity.BudgetEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDate

@Dao
interface BudgetDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(budgets: List<BudgetEntity>): List<Long>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(budget: BudgetEntity): Long

    @Update
    suspend fun update(budget: BudgetEntity): Int

    @Query("DELETE FROM budgets WHERE id = :id")
    suspend fun deleteById(id: String): Int

    @Query("SELECT * FROM budgets WHERE id = :id")
    suspend fun getById(id: String): BudgetEntity?

    @Query("SELECT * FROM budgets WHERE isActive = 1 ORDER BY name")
    fun observeActive(): Flow<List<BudgetEntity>>

    @Query("SELECT * FROM budgets ORDER BY name")
    fun observeAll(): Flow<List<BudgetEntity>>

    @Query("SELECT * FROM budgets WHERE period = :periodKey AND isActive = 1 ORDER BY name")
    suspend fun getByPeriod(periodKey: String): List<BudgetEntity>

    @Query("SELECT * FROM budgets WHERE categoryId = :categoryId ORDER BY name")
    suspend fun getByCategory(categoryId: String): List<BudgetEntity>

    @Query("SELECT * FROM budgets WHERE startDate <= :date AND (endDate IS NULL OR endDate >= :date) AND isActive = 1")
    suspend fun getActiveForDate(date: LocalDate): List<BudgetEntity>
}