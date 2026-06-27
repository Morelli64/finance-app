package com.financeapp.feature.account

sealed interface AccountEffect {
    data object NavigateBack : AccountEffect
    data class ShowError(val message: String) : AccountEffect
    data object AccountSaved : AccountEffect
}
