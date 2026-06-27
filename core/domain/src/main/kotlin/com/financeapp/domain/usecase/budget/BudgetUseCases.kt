package com.financeapp.domain.usecase.budget

import com.financeapp.common.model.Id
import com.financeapp.common.model.Result
import com.financeapp.domain.model.Budget
import com.financeapp.domain.model.BudgetExecution
import com.financeapp.domain.model.BudgetSummary
import com.financeapp.domain.repository.BudgetRepository
import com.financeapp.domain.usecase.FlowUseCase
import com.financeapp.domain.usecase.UseCase
import kotlinx.coroutines.flow.Flow

class GetBudgetsUseCase(
    private val repository: BudgetRepository
) : FlowUseCase<GetBudgetsUseCase.Params, List<Budget>>() {
    override operator fun invoke(params: Params): Flow<Result<List<Budget>>> {
        return repository.observeAll(params.includeInactive)
    }

    data class Params(val includeInactive: Boolean = false)
}

class GetBudgetUseCase(
    private val repository: BudgetRepository
) : UseCase<Id<Budget>, Budget?>() {
    override suspend operator fun invoke(id: Id<Budget>): Result<Budget?> {
        return repository.getById(id)
    }
}

class CreateBudgetUseCase(
    private val repository: BudgetRepository
) : UseCase<Budget, Budget>() {
    override suspend operator fun invoke(budget: Budget): Result<Budget> {
        return repository.insert(budget)
    }
}

class UpdateBudgetUseCase(
    private val repository: BudgetRepository
) : UseCase<Budget, Budget>() {
    override suspend operator fun invoke(budget: Budget): Result<Budget> {
        return repository.update(budget)
    }
}

class DeleteBudgetUseCase(
    private val repository: BudgetRepository
) : UseCase<Id<Budget>, Unit>() {
    override suspend operator fun invoke(id: Id<Budget>): Result<Unit> {
        return repository.delete(id)
    }
}

class GetBudgetExecutionUseCase(
    private val repository: BudgetRepository
) : FlowUseCase<GetBudgetExecutionUseCase.Params, BudgetExecution>() {
    override operator fun invoke(params: Params): Flow<Result<BudgetExecution>> {
        return repository.observeExecution(params.budgetId, params.periodKey)
    }

    data class Params(
        val budgetId: Id<Budget>,
        val periodKey: String
    )
}

class GetBudgetSummaryUseCase(
    private val repository: BudgetRepository
) : FlowUseCase<String, BudgetSummary>() {
    override operator fun invoke(periodKey: String): Flow<Result<BudgetSummary>> {
        return repository.observeSummary(periodKey)
    }
}

class RecalculateBudgetsUseCase(
    private val repository: BudgetRepository
) : UseCase<String, Int>() {
    override suspend operator fun invoke(periodKey: String): Result<Int> {
        return repository.recalculateAll(periodKey)
    }
}

class ApplyBudgetRolloverUseCase(
    private val repository: BudgetRepository
) : UseCase<ApplyBudgetRolloverUseCase.Params, Int>() {
    override suspend operator fun invoke(params: Params): Result<Int> {
        return repository.applyRollover(params.fromPeriod, params.toPeriod)
    }

    data class Params(
        val fromPeriod: String,
        val toPeriod: String
    )
}