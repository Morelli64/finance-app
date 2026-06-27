package com.financeapp.domain.repository

import com.financeapp.common.model.Id
import com.financeapp.common.model.Result
import com.financeapp.domain.model.Budget
import com.financeapp.domain.model.BudgetExecution
import com.financeapp.domain.model.BudgetSummary
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDate

interface BudgetRepository {
    suspend fun getById(id: Id<Budget>): Result<Budget?>
    suspend fun getAll(includeInactive: Boolean = false): Result<List<Budget>>
    fun observeAll(includeInactive: Boolean = false): Flow<Result<List<Budget>>>
    suspend fun getByPeriod(periodKey: String): Result<List<Budget>>
    suspend fun getByCategory(categoryId: Id<com.financeapp.domain.model.Category>): Result<List<Budget>>
    suspend fun insert(budget: Budget): Result<Budget>
    suspend fun update(budget: Budget): Result<Budget>
    suspend fun delete(id: Id<Budget>): Result<Unit>
    suspend fun getExecution(budgetId: Id<Budget>, periodKey: String): Result<BudgetExecution>
    fun observeExecution(budgetId: Id<Budget>, periodKey: String): Flow<Result<BudgetExecution>>
    suspend fun getSummary(periodKey: String): Result<BudgetSummary>
    fun observeSummary(periodKey: String): Flow<Result<BudgetSummary>>
    suspend fun recalculateAll(periodKey: String): Result<Int>
    suspend fun applyRollover(fromPeriod: String, toPeriod: String): Result<Int>
}