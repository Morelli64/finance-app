package com.financeapp.feature.transaction

import com.financeapp.common.model.Id
import com.financeapp.domain.model.Transaction
import kotlinx.datetime.LocalDate

sealed interface TransactionIntent {
    data object LoadTransactions : TransactionIntent
    data class LoadTransaction(val id: Id<Transaction>) : TransactionIntent
    data class SetDescription(val value: String) : TransactionIntent
    data class SetAmount(val value: String) : TransactionIntent
    data class SetCategoryId(val value: String) : TransactionIntent
    data class SetAccountId(val value: String) : TransactionIntent
    data class SetDate(val value: LocalDate) : TransactionIntent
    data class SetNote(val value: String) : TransactionIntent
    data class SetType(val isExpense: Boolean) : TransactionIntent
    data class SetRecurring(val value: Boolean) : TransactionIntent
    data object SaveTransaction : TransactionIntent
    data class DeleteTransaction(val id: Id<Transaction>) : TransactionIntent
    data object LoadFormData : TransactionIntent
    data class LoadTransactionForEdit(val id: Id<Transaction>) : TransactionIntent
}
