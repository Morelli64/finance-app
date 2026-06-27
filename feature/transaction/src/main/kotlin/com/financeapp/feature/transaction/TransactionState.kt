package com.financeapp.feature.transaction

import com.financeapp.common.model.Money
import com.financeapp.domain.model.Category
import com.financeapp.domain.model.Transaction
import kotlinx.datetime.Clock
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

sealed interface TransactionListState {
    data object Loading : TransactionListState
    data class Success(
        val transactions: List<Transaction>,
        val totalIncome: Money = Money.ZERO,
        val totalExpense: Money = Money.ZERO,
        val balance: Money = Money.ZERO
    ) : TransactionListState
    data class Error(val message: String) : TransactionListState
}

sealed interface TransactionFormState {
    data object Idle : TransactionFormState
    data object Saving : TransactionFormState
    data class Success(val transactionId: String) : TransactionFormState
    data class Error(val message: String) : TransactionFormState
}

data class TransactionFormData(
    val description: String = "",
    val amount: String = "",
    val categoryId: String? = null,
    val accountId: String = "",
    val date: LocalDate = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date,
    val note: String = "",
    val isExpense: Boolean = true,
    val isRecurring: Boolean = false,
    val categories: List<Category> = emptyList(),
    val accounts: List<com.financeapp.domain.model.Account> = emptyList(),
    val errors: Map<String, String> = emptyMap()
)

data class TransactionDetailState(
    val isLoading: Boolean = true,
    val transaction: Transaction? = null,
    val error: String? = null
)
