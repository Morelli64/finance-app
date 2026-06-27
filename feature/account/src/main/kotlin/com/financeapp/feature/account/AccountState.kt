package com.financeapp.feature.account

import com.financeapp.domain.model.Account
import com.financeapp.domain.model.Account.AccountType
import com.financeapp.common.model.Money

sealed interface AccountListState {
    data object Loading : AccountListState
    data class Success(val accounts: List<Account>) : AccountListState
    data class Error(val message: String) : AccountListState
}

data class AccountDetailState(
    val isLoading: Boolean = true,
    val account: Account? = null,
    val error: String? = null
)

sealed interface AccountFormState {
    data object Idle : AccountFormState
    data object Saving : AccountFormState
    data class Success(val accountId: String) : AccountFormState
    data class Error(val message: String) : AccountFormState
}

data class AccountFormData(
    val id: String? = null,
    val name: String = "",
    val type: AccountType = AccountType.CHECKING,
    val initialBalance: String = "",
    val currency: String = "BRL",
    val institution: String = "",
    val accountNumber: String = "",
    val agency: String = "",
    val creditLimit: String = "",
    val dueDay: String = "",
    val closingDay: String = "",
    val isActive: Boolean = true,
    val isHidden: Boolean = false,
    val errors: Map<String, String> = emptyMap()
) {
    val isEdit: Boolean get() = id != null
}
