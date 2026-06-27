package com.financeapp.feature.account

sealed interface AccountIntent {
    data object LoadAccounts : AccountIntent
    data class LoadAccount(val id: String) : AccountIntent
    data class SetName(val value: String) : AccountIntent
    data class SetType(val value: com.financeapp.domain.model.Account.AccountType) : AccountIntent
    data class SetInitialBalance(val value: String) : AccountIntent
    data class SetCurrency(val value: String) : AccountIntent
    data class SetInstitution(val value: String) : AccountIntent
    data class SetAccountNumber(val value: String) : AccountIntent
    data class SetAgency(val value: String) : AccountIntent
    data class SetCreditLimit(val value: String) : AccountIntent
    data class SetDueDay(val value: String) : AccountIntent
    data class SetClosingDay(val value: String) : AccountIntent
    data object SaveAccount : AccountIntent
}
