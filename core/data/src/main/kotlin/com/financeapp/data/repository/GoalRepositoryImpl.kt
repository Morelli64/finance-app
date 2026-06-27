package com.financeapp.data.repository

import com.financeapp.common.model.Id
import com.financeapp.common.model.Money
import com.financeapp.common.model.Result
import com.financeapp.data.local.dao.GoalDao
import com.financeapp.data.mapper.GoalMapper
import com.financeapp.domain.model.Account
import com.financeapp.domain.model.Goal
import com.financeapp.domain.model.GoalContribution
import com.financeapp.domain.model.GoalProjection
import com.financeapp.domain.repository.GoalRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.datetime.Clock
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

class GoalRepositoryImpl(
    private val dao: GoalDao
) : GoalRepository {

    override suspend fun getById(id: Id<Goal>): Result<Goal?> {
        return try {
            val entity = dao.getById(id.value)
            Result.success(entity?.let(GoalMapper::toDomain))
        } catch (e: Exception) {
            Result.failure(com.financeapp.common.model.AppError.database("Failed to get goal", e))
        }
    }

    override suspend fun getAll(
        includeInactive: Boolean,
        includeCompleted: Boolean
    ): Result<List<Goal>> {
        return try {
            val entities = if (includeInactive) dao.observeAll().first() else dao.observeActive().first()
            val goals = entities.map(GoalMapper::toDomain)
            val filtered = if (!includeCompleted) goals.filter { !it.isCompleted } else goals
            Result.success(filtered)
        } catch (e: Exception) {
            Result.failure(com.financeapp.common.model.AppError.database("Failed to get goals", e))
        }
    }

    override fun observeAll(
        includeInactive: Boolean,
        includeCompleted: Boolean
    ): Flow<Result<List<Goal>>> {
        val flow = if (includeInactive) dao.observeAll() else dao.observeActive()
        return flow.map { entities ->
            try {
                var goals = entities.map(GoalMapper::toDomain)
                if (!includeCompleted) goals = goals.filter { !it.isCompleted }
                Result.success(goals)
            } catch (e: Exception) {
                Result.failure(com.financeapp.common.model.AppError.database("Failed to observe goals", e))
            }
        }
    }

    override suspend fun getByAccount(accountId: Id<Account>): Result<List<Goal>> {
        return try {
            val entities = dao.getByAccount(accountId.value)
            Result.success(entities.map(GoalMapper::toDomain))
        } catch (e: Exception) {
            Result.failure(com.financeapp.common.model.AppError.database("Failed to get goals by account", e))
        }
    }

    override suspend fun insert(goal: Goal): Result<Goal> {
        return try {
            val entity = GoalMapper.toEntity(goal)
            dao.insert(entity)
            Result.success(goal)
        } catch (e: Exception) {
            Result.failure(com.financeapp.common.model.AppError.database("Failed to insert goal", e))
        }
    }

    override suspend fun update(goal: Goal): Result<Goal> {
        return try {
            val entity = GoalMapper.toEntity(goal.copy(updatedAt = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())))
            dao.update(entity)
            Result.success(goal)
        } catch (e: Exception) {
            Result.failure(com.financeapp.common.model.AppError.database("Failed to update goal", e))
        }
    }

    override suspend fun delete(id: Id<Goal>): Result<Unit> {
        return try {
            dao.deleteById(id.value)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(com.financeapp.common.model.AppError.database("Failed to delete goal", e))
        }
    }

    override suspend fun addContribution(contribution: GoalContribution): Result<GoalContribution> {
        return try {
            val entity = GoalMapper.toEntity(contribution)
            dao.insertContribution(entity)
            Result.success(contribution)
        } catch (e: Exception) {
            Result.failure(com.financeapp.common.model.AppError.database("Failed to add contribution", e))
        }
    }

    override suspend fun getContributions(goalId: Id<Goal>): Result<List<GoalContribution>> {
        return try {
            val entities = dao.getContributions(goalId.value)
            Result.success(entities.map(GoalMapper::toDomain))
        } catch (e: Exception) {
            Result.failure(com.financeapp.common.model.AppError.database("Failed to get contributions", e))
        }
    }

    override fun observeContributions(goalId: Id<Goal>): Flow<Result<List<GoalContribution>>> {
        return dao.observeContributions(goalId.value).map { entities ->
            try {
                Result.success(entities.map(GoalMapper::toDomain))
            } catch (e: Exception) {
                Result.failure(com.financeapp.common.model.AppError.database("Failed to observe contributions", e))
            }
        }
    }

    override suspend fun getProjection(goalId: Id<Goal>): Result<GoalProjection> {
        return try {
            val entity = dao.getById(goalId.value)
                ?: return Result.failure(com.financeapp.common.model.AppError.notFound("Goal", goalId.value))
            val goal = GoalMapper.toDomain(entity)
            Result.success(
                GoalProjection(
                    goal = goal,
                    currentTrajectory = GoalProjection.ProjectionScenario(
                        name = "Current",
                        projectedCompletionDate = goal.targetDate ?: LocalDate(2099, 12, 31),
                        monthlyContribution = com.financeapp.common.model.Money.ZERO,
                        confidence = 0.0
                    ),
                    optimisticScenario = GoalProjection.ProjectionScenario(
                        name = "Optimistic",
                        projectedCompletionDate = goal.targetDate ?: LocalDate(2099, 12, 31),
                        monthlyContribution = com.financeapp.common.model.Money.ZERO,
                        confidence = 0.0
                    ),
                    pessimisticScenario = GoalProjection.ProjectionScenario(
                        name = "Pessimistic",
                        projectedCompletionDate = goal.targetDate ?: LocalDate(2099, 12, 31),
                        monthlyContribution = com.financeapp.common.model.Money.ZERO,
                        confidence = 0.0
                    ),
                    recommendedMonthlyContribution = com.financeapp.common.model.Money.ZERO
                )
            )
        } catch (e: Exception) {
            Result.failure(com.financeapp.common.model.AppError.database("Failed to get projection", e))
        }
    }

    override suspend fun updateProgress(goalId: Id<Goal>, newAmount: Money): Result<Goal> {
        return try {
            val now = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
            dao.updateProgress(goalId.value, newAmount.cents, now.date)
            val entity = dao.getById(goalId.value)
                ?: return Result.failure(com.financeapp.common.model.AppError.notFound("Goal", goalId.value))
            Result.success(GoalMapper.toDomain(entity))
        } catch (e: Exception) {
            Result.failure(com.financeapp.common.model.AppError.database("Failed to update goal progress", e))
        }
    }
}
