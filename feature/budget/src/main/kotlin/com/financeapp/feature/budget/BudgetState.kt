package com.financeapp.feature.budget

import com.financeapp.domain.model.Budget

sealed interface BudgetListState {
    data object Loading : BudgetListState
    data class Success(val budgets: List<Budget>) : BudgetListState
    data class Error(val message: String) : BudgetListState
}

data class BudgetDetailState(
    val isLoading: Boolean = true,
    val budget: Budget? = null,
    val error: String? = null
)
