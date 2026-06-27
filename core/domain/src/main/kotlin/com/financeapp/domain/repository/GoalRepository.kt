package com.financeapp.domain.repository

import com.financeapp.common.model.Id
import com.financeapp.common.model.Result
import com.financeapp.domain.model.Goal
import com.financeapp.domain.model.GoalContribution
import com.financeapp.domain.model.GoalProjection
import kotlinx.coroutines.flow.Flow

interface GoalRepository {
    suspend fun getById(id: Id<Goal>): Result<Goal?>
    suspend fun getAll(includeInactive: Boolean = false, includeCompleted: Boolean = false): Result<List<Goal>>
    fun observeAll(includeInactive: Boolean = false, includeCompleted: Boolean = false): Flow<Result<List<Goal>>>
    suspend fun getByAccount(accountId: Id<com.financeapp.domain.model.Account>): Result<List<Goal>>
    suspend fun insert(goal: Goal): Result<Goal>
    suspend fun update(goal: Goal): Result<Goal>
    suspend fun delete(id: Id<Goal>): Result<Unit>
    suspend fun addContribution(contribution: GoalContribution): Result<GoalContribution>
    suspend fun getContributions(goalId: Id<Goal>): Result<List<GoalContribution>>
    fun observeContributions(goalId: Id<Goal>): Flow<Result<List<GoalContribution>>>
    suspend fun getProjection(goalId: Id<Goal>): Result<GoalProjection>
    suspend fun updateProgress(goalId: Id<Goal>, newAmount: com.financeapp.common.model.Money): Result<Goal>
}