package com.financeapp.feature.budget

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.financeapp.common.model.Id
import com.financeapp.common.model.Money
import com.financeapp.common.model.Result
import com.financeapp.domain.model.Budget
import com.financeapp.domain.repository.BudgetRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import javax.inject.Inject

data class BudgetCreateUiState(
    val name: String = "",
    val amountText: String = "",
    val selectedPeriod: Budget.BudgetPeriod = Budget.BudgetPeriod.MONTHLY,
    val isSaving: Boolean = false,
    val error: String? = null,
    val isSaved: Boolean = false
)

@HiltViewModel
class BudgetViewModel @Inject constructor(
    private val budgetRepository: BudgetRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(BudgetCreateUiState())
    val uiState: StateFlow<BudgetCreateUiState> = _uiState.asStateFlow()

    fun setName(value: String) {
        _uiState.value = _uiState.value.copy(name = value, error = null)
    }

    fun setAmount(value: String) {
        _uiState.value = _uiState.value.copy(amountText = value, error = null)
    }

    fun setPeriod(period: Budget.BudgetPeriod) {
        _uiState.value = _uiState.value.copy(selectedPeriod = period)
    }

    fun save() {
        val state = _uiState.value

        if (state.name.isBlank()) {
            _uiState.value = state.copy(error = "Nome é obrigatório")
            return
        }
        if (state.amountText.isBlank()) {
            _uiState.value = state.copy(error = "Valor é obrigatório")
            return
        }

        val amount = try {
            val sanitized = state.amountText.replace(".", "").replace(",", ".")
            Money.fromString(sanitized)
        } catch (e: Exception) {
            _uiState.value = state.copy(error = "Valor inválido")
            return
        }

        _uiState.value = state.copy(isSaving = true, error = null)

        viewModelScope.launch {
            val now = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
            val budget = Budget(
                name = state.name,
                categoryId = Id.generate(),
                amount = amount,
                period = state.selectedPeriod,
                startDate = now.date,
                endDate = null,
                rollover = false,
                alertThreshold = 0.8,
                alertEnabled = true,
                color = 0xFF4CAF50.toInt(),
                isActive = true,
                createdAt = now,
                updatedAt = now
            )

            when (val result = budgetRepository.insert(budget)) {
                is Result.Success -> {
                    _uiState.value = _uiState.value.copy(isSaving = false, isSaved = true)
                }
                is Result.Failure -> {
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        error = result.error.message ?: "Erro ao salvar orçamento"
                    )
                }
            }
        }
    }
}
