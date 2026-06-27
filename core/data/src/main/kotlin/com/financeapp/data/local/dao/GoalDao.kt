package com.financeapp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.financeapp.data.local.entity.GoalContributionEntity
import com.financeapp.data.local.entity.GoalEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDate

@Dao
interface GoalDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(goals: List<GoalEntity>): List<Long>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(goal: GoalEntity): Long

    @Update
    suspend fun update(goal: GoalEntity): Int

    @Query("DELETE FROM goals WHERE id = :id")
    suspend fun deleteById(id: String): Int

    @Query("SELECT * FROM goals WHERE id = :id")
    suspend fun getById(id: String): GoalEntity?

    @Query("SELECT * FROM goals WHERE isActive = 1 AND isCompleted = 0 ORDER BY targetDate")
    fun observeActive(): Flow<List<GoalEntity>>

    @Query("SELECT * FROM goals WHERE isActive = 1 ORDER BY targetDate")
    fun observeAll(): Flow<List<GoalEntity>>

    @Query("SELECT * FROM goals WHERE accountId = :accountId ORDER BY targetDate")
    suspend fun getByAccount(accountId: String): List<GoalEntity>

    @Query("UPDATE goals SET currentAmountCents = :amount, updatedAt = :updatedAt, isCompleted = CASE WHEN :amount >= targetAmountCents THEN 1 ELSE 0 END, completedAt = CASE WHEN :amount >= targetAmountCents AND completedAt IS NULL THEN :updatedAt ELSE completedAt END WHERE id = :id")
    suspend fun updateProgress(id: String, amount: Long, updatedAt: LocalDate): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContribution(contribution: GoalContributionEntity): Long

    @Query("SELECT * FROM goal_contributions WHERE goalId = :goalId ORDER BY date DESC")
    fun observeContributions(goalId: String): Flow<List<GoalContributionEntity>>

    @Query("SELECT * FROM goal_contributions WHERE goalId = :goalId ORDER BY date DESC")
    suspend fun getContributions(goalId: String): List<GoalContributionEntity>

    @Query("SELECT SUM(amountCents) FROM goal_contributions WHERE goalId = :goalId")
    suspend fun getTotalContributions(goalId: String): Long?
}