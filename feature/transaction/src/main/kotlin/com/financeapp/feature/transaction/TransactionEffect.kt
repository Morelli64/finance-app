package com.financeapp.feature.transaction

sealed interface TransactionEffect {
    data object NavigateBack : TransactionEffect
    data class ShowError(val message: String) : TransactionEffect
    data object TransactionSaved : TransactionEffect
    data object TransactionDeleted : TransactionEffect
}
