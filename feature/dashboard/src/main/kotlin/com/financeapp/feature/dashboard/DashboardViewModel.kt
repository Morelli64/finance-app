package com.financeapp.feature.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.financeapp.common.model.Money
import com.financeapp.domain.model.TransactionFilter
import com.financeapp.domain.repository.AccountRepository
import com.financeapp.domain.repository.SettingsRepository
import com.financeapp.domain.repository.TransactionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DashboardUiState(
    val isLoading: Boolean = true,
    val totalBalance: Money = Money.ZERO,
    val totalIncome: Money = Money.ZERO,
    val totalExpense: Money = Money.ZERO,
    val defaultCurrency: String = "BRL",
    val error: String? = null
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val accountRepository: AccountRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    fun loadData() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            try {
                val summaryResult = transactionRepository.getSummary(TransactionFilter())
                val accountsResult = accountRepository.getAll()
                val settingsResult = settingsRepository.getSettings()

                val summary = when (summaryResult) {
                    is com.financeapp.common.model.Result.Success -> summaryResult.value
                    else -> null
                }
                val accounts = when (accountsResult) {
                    is com.financeapp.common.model.Result.Success -> accountsResult.value
                    else -> null
                }
                val currency = when (settingsResult) {
                    is com.financeapp.common.model.Result.Success -> settingsResult.value.defaultCurrency
                    else -> "BRL"
                }

                val totalBalance = accounts?.fold(Money.ZERO) { acc, a ->
                    acc.plus(a.currentBalance)
                } ?: Money.ZERO

                _uiState.value = DashboardUiState(
                    isLoading = false,
                    totalBalance = totalBalance,
                    totalIncome = summary?.totalIncome ?: Money.ZERO,
                    totalExpense = summary?.totalExpense ?: Money.ZERO,
                    defaultCurrency = currency,
                    error = when (summaryResult) {
                        is com.financeapp.common.model.Result.Failure -> summaryResult.error.message
                        else -> null
                    }
                )
            } catch (e: Exception) {
                _uiState.value = DashboardUiState(
                    isLoading = false,
                    error = e.message ?: "Erro ao carregar dados"
                )
            }
        }
    }
}
