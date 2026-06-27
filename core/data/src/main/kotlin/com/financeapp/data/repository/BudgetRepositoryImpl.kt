package com.financeapp.data.repository

import com.financeapp.common.model.Id
import com.financeapp.common.model.Result
import com.financeapp.data.local.dao.BudgetDao
import com.financeapp.data.mapper.BudgetMapper
import com.financeapp.domain.model.Budget
import com.financeapp.domain.model.BudgetAlert
import com.financeapp.domain.model.BudgetExecution
import com.financeapp.domain.model.BudgetSummary
import com.financeapp.domain.model.Category
import com.financeapp.domain.repository.BudgetRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

class BudgetRepositoryImpl(
    private val dao: BudgetDao
) : BudgetRepository {

    override suspend fun getById(id: Id<Budget>): Result<Budget?> {
        return try {
            val entity = dao.getById(id.value)
            Result.success(entity?.let(BudgetMapper::toDomain))
        } catch (e: Exception) {
            Result.failure(com.financeapp.common.model.AppError.database("Failed to get budget", e))
        }
    }

    override suspend fun getAll(includeInactive: Boolean): Result<List<Budget>> {
        return try {
            val entities = if (includeInactive) dao.observeAll().first() else dao.observeActive().first()
            Result.success(entities.map(BudgetMapper::toDomain))
        } catch (e: Exception) {
            Result.failure(com.financeapp.common.model.AppError.database("Failed to get budgets", e))
        }
    }

    override fun observeAll(includeInactive: Boolean): Flow<Result<List<Budget>>> {
        val flow = if (includeInactive) dao.observeAll() else dao.observeActive()
        return flow.map { entities ->
            try {
                Result.success(entities.map(BudgetMapper::toDomain))
            } catch (e: Exception) {
                Result.failure(com.financeapp.common.model.AppError.database("Failed to observe budgets", e))
            }
        }
    }

    override suspend fun getByPeriod(periodKey: String): Result<List<Budget>> {
        return try {
            val entities = dao.getByPeriod(periodKey)
            Result.success(entities.map(BudgetMapper::toDomain))
        } catch (e: Exception) {
            Result.failure(com.financeapp.common.model.AppError.database("Failed to get budgets by period", e))
        }
    }

    override suspend fun getByCategory(categoryId: Id<Category>): Result<List<Budget>> {
        return try {
            val entities = dao.getByCategory(categoryId.value)
            Result.success(entities.map(BudgetMapper::toDomain))
        } catch (e: Exception) {
            Result.failure(com.financeapp.common.model.AppError.database("Failed to get budgets by category", e))
        }
    }

    override suspend fun insert(budget: Budget): Result<Budget> {
        return try {
            val entity = BudgetMapper.toEntity(budget)
            dao.insert(entity)
            Result.success(budget)
        } catch (e: Exception) {
            Result.failure(com.financeapp.common.model.AppError.database("Failed to insert budget", e))
        }
    }

    override suspend fun update(budget: Budget): Result<Budget> {
        return try {
            val entity = BudgetMapper.toEntity(budget.copy(updatedAt = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())))
            dao.update(entity)
            Result.success(budget)
        } catch (e: Exception) {
            Result.failure(com.financeapp.common.model.AppError.database("Failed to update budget", e))
        }
    }

    override suspend fun delete(id: Id<Budget>): Result<Unit> {
        return try {
            dao.deleteById(id.value)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(com.financeapp.common.model.AppError.database("Failed to delete budget", e))
        }
    }

    override suspend fun getExecution(budgetId: Id<Budget>, periodKey: String): Result<BudgetExecution> {
        return try {
            val entity = dao.getById(budgetId.value)
                ?: return Result.failure(com.financeapp.common.model.AppError.notFound("Budget", budgetId.value))
            val budget = BudgetMapper.toDomain(entity)
            Result.success(
                BudgetExecution(
                    budgetId = budgetId,
                    periodKey = periodKey,
                    budgetedAmount = budget.amount,
                    spentAmount = com.financeapp.common.model.Money.ZERO,
                    remainingAmount = budget.amount,
                    percentageUsed = 0.0,
                    isOverBudget = false,
                    isAlertTriggered = false,
                    rolloverAmount = com.financeapp.common.model.Money.ZERO,
                    lastCalculatedAt = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
                )
            )
        } catch (e: Exception) {
            Result.failure(com.financeapp.common.model.AppError.database("Failed to get budget execution", e))
        }
    }

    override fun observeExecution(budgetId: Id<Budget>, periodKey: String): Flow<Result<BudgetExecution>> {
        return dao.observeAll().map { entities ->
            try {
                val entity = entities.find { it.id == budgetId.value }
                    ?: return@map Result.failure(com.financeapp.common.model.AppError.notFound("Budget", budgetId.value))
                val budget = BudgetMapper.toDomain(entity)
                Result.success(
                    BudgetExecution(
                        budgetId = budgetId,
                        periodKey = periodKey,
                        budgetedAmount = budget.amount,
                        spentAmount = com.financeapp.common.model.Money.ZERO,
                        remainingAmount = budget.amount,
                        percentageUsed = 0.0,
                        isOverBudget = false,
                        isAlertTriggered = false,
                        rolloverAmount = com.financeapp.common.model.Money.ZERO,
                        lastCalculatedAt = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
                    )
                )
            } catch (e: Exception) {
                Result.failure(com.financeapp.common.model.AppError.database("Failed to observe budget execution", e))
            }
        }
    }

    override suspend fun getSummary(periodKey: String): Result<BudgetSummary> {
        return try {
            val entities = dao.getByPeriod(periodKey)
            val budgets = entities.map(BudgetMapper::toDomain)
            val totalBudgeted = budgets.fold(com.financeapp.common.model.Money.ZERO) { acc, b -> acc.plus(b.amount) }
            Result.success(
                BudgetSummary(
                    totalBudgeted = totalBudgeted,
                    totalSpent = com.financeapp.common.model.Money.ZERO,
                    totalRemaining = totalBudgeted,
                    overallPercentage = 0.0,
                    byCategory = emptyMap(),
                    alerts = emptyList()
                )
            )
        } catch (e: Exception) {
            Result.failure(com.financeapp.common.model.AppError.database("Failed to get budget summary", e))
        }
    }

    override fun observeSummary(periodKey: String): Flow<Result<BudgetSummary>> {
        return observeByPeriod(periodKey).map { result ->
            result.map { budgets ->
                val totalBudgeted = budgets.fold(com.financeapp.common.model.Money.ZERO) { acc, b -> acc.plus(b.amount) }
                BudgetSummary(
                    totalBudgeted = totalBudgeted,
                    totalSpent = com.financeapp.common.model.Money.ZERO,
                    totalRemaining = totalBudgeted,
                    overallPercentage = 0.0,
                    byCategory = emptyMap(),
                    alerts = emptyList()
                )
            }
        }
    }

    override suspend fun recalculateAll(periodKey: String): Result<Int> {
        return try {
            val entities = dao.getByPeriod(periodKey)
            Result.success(entities.size)
        } catch (e: Exception) {
            Result.failure(com.financeapp.common.model.AppError.database("Failed to recalculate budgets", e))
        }
    }

    override suspend fun applyRollover(fromPeriod: String, toPeriod: String): Result<Int> {
        return try {
            Result.success(0)
        } catch (e: Exception) {
            Result.failure(com.financeapp.common.model.AppError.database("Failed to apply rollover", e))
        }
    }

    private fun observeByPeriod(periodKey: String): Flow<Result<List<Budget>>> {
        return observeAll(false).map { result ->
            result.map { budgets ->
                budgets.filter { it.period.name == periodKey }
            }
        }
    }
}
