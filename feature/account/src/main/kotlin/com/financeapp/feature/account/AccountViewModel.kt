package com.financeapp.feature.account

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.financeapp.common.model.Id
import com.financeapp.common.model.Money
import com.financeapp.domain.model.Account
import com.financeapp.domain.repository.AccountRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AccountViewModel @Inject constructor(
    private val accountRepository: AccountRepository,
    private val settingsRepository: com.financeapp.domain.repository.SettingsRepository
) : ViewModel() {

    private val _listState = MutableStateFlow<AccountListState>(AccountListState.Loading)
    val listState: StateFlow<AccountListState> = _listState.asStateFlow()

    private val _detailState = MutableStateFlow(AccountDetailState())
    val detailState: StateFlow<AccountDetailState> = _detailState.asStateFlow()

    private val _formState = MutableStateFlow<AccountFormState>(AccountFormState.Idle)
    val formState: StateFlow<AccountFormState> = _formState.asStateFlow()

    private val _formData = MutableStateFlow(AccountFormData())
    val formData: StateFlow<AccountFormData> = _formData.asStateFlow()

    private val _effects = Channel<AccountEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    init {
        viewModelScope.launch {
            val result = settingsRepository.getSettings()
            result.fold(
                onSuccess = { settings ->
                    if (_formData.value.id == null) {
                        updateForm { copy(currency = settings.defaultCurrency) }
                    }
                },
                onFailure = { }
            )
        }
    }

    fun onIntent(intent: AccountIntent) {
        when (intent) {
            is AccountIntent.LoadAccounts -> loadAccounts()
            is AccountIntent.LoadAccount -> loadAccount(intent.id)
            is AccountIntent.SetName -> updateForm { copy(name = intent.value) }
            is AccountIntent.SetType -> updateForm { copy(type = intent.value) }
            is AccountIntent.SetInitialBalance -> updateForm { copy(initialBalance = intent.value) }
            is AccountIntent.SetCurrency -> updateForm { copy(currency = intent.value) }
            is AccountIntent.SetInstitution -> updateForm { copy(institution = intent.value) }
            is AccountIntent.SetAccountNumber -> updateForm { copy(accountNumber = intent.value) }
            is AccountIntent.SetAgency -> updateForm { copy(agency = intent.value) }
            is AccountIntent.SetCreditLimit -> updateForm { copy(creditLimit = intent.value) }
            is AccountIntent.SetDueDay -> updateForm { copy(dueDay = intent.value) }
            is AccountIntent.SetClosingDay -> updateForm { copy(closingDay = intent.value) }
            is AccountIntent.SaveAccount -> saveAccount()
        }
    }

    private fun loadAccount(id: String) {
        viewModelScope.launch {
            _detailState.value = AccountDetailState(isLoading = true)
            when (val result = accountRepository.getById(Id(id))) {
                is com.financeapp.common.model.Result.Success -> {
                    val account = result.value
                    _detailState.value = AccountDetailState(isLoading = false, account = account)
                    if (account != null) {
                        _formData.value = AccountFormData(
                            id = account.id.value,
                            name = account.name,
                            type = account.type,
                            initialBalance = account.initialBalance.toFormattedString(java.util.Currency.getInstance(account.currency), java.util.Locale("pt", "BR")),
                            currency = account.currency,
                            institution = account.institution,
                            accountNumber = account.accountNumber,
                            agency = account.agency,
                            creditLimit = account.creditLimit?.toFormattedString(java.util.Currency.getInstance(account.currency), java.util.Locale("pt", "BR")) ?: "",
                            dueDay = account.dueDay?.toString() ?: "",
                            closingDay = account.closingDay?.toString() ?: "",
                            isActive = account.isActive,
                            isHidden = account.isHidden
                        )
                    }
                }
                is com.financeapp.common.model.Result.Failure -> {
                    val msg = result.error.message
                    _detailState.value = AccountDetailState(isLoading = false, error = msg)
                    _effects.send(AccountEffect.ShowError(msg ?: "Erro ao carregar conta"))
                }
            }
        }
    }

    private fun loadAccounts() {
        viewModelScope.launch {
            accountRepository.observeAll()
                .catch { e ->
                    _listState.value = AccountListState.Error(e.message ?: "Erro ao carregar contas")
                }
                .collect { result ->
                    result.fold(
                        onSuccess = { accounts ->
                            _listState.value = AccountListState.Success(accounts = accounts)
                        },
                        onFailure = { error ->
                            _listState.value = AccountListState.Error(error.message ?: "Erro desconhecido")
                        }
                    )
                }
        }
    }

    private fun sanitizeMoney(value: String): String {
        val cleaned = value.filter { it.isDigit() || it == ',' || it == '.' || it == '-' }
        val normalized = cleaned
            .replace(".", "")
            .replace(",", ".")
        return if (normalized.count { it == '.' } > 1) {
            normalized.replace(".", "")
        } else {
            normalized
        }
    }

    private fun saveAccount() {
        val data = _formData.value
        val errors = mutableMapOf<String, String>()

        if (data.name.isBlank()) errors["name"] = "Nome é obrigatório"

        if (errors.isNotEmpty()) {
            updateForm { copy(errors = errors) }
            return
        }

        viewModelScope.launch {
            _formState.value = AccountFormState.Saving

            val initialBalance = try {
                if (data.initialBalance.isNotBlank())
                    Money.fromString(sanitizeMoney(data.initialBalance))
                else Money.ZERO
            } catch (e: Exception) {
                updateForm { copy(errors = mapOf("initialBalance" to "Valor inválido")) }
                _formState.value = AccountFormState.Error("Valor inválido para saldo inicial")
                return@launch
            }

            val account = if (data.isEdit && data.id != null) {
                val existing = accountRepository.getById(Id(data.id))
                val currentBalance = when (existing) {
                    is com.financeapp.common.model.Result.Success ->
                        existing.value?.currentBalance ?: initialBalance
                    else -> initialBalance
                }
                Account(
                    id = Id(data.id),
                    name = data.name,
                    type = data.type,
                    currency = data.currency,
                    initialBalance = initialBalance,
                    currentBalance = currentBalance,
                    institution = data.institution,
                    accountNumber = data.accountNumber,
                    agency = data.agency,
                    creditLimit = try {
                        if (data.creditLimit.isNotBlank()) Money.fromString(sanitizeMoney(data.creditLimit)) else null
                    } catch (e: Exception) { null },
                    dueDay = data.dueDay.toIntOrNull(),
                    closingDay = data.closingDay.toIntOrNull(),
                    isActive = data.isActive,
                    isHidden = data.isHidden
                )
            } else {
                Account(
                    name = data.name,
                    type = data.type,
                    currency = data.currency,
                    initialBalance = initialBalance,
                    currentBalance = initialBalance,
                    institution = data.institution,
                    accountNumber = data.accountNumber,
                    agency = data.agency,
                    creditLimit = try {
                        if (data.creditLimit.isNotBlank()) Money.fromString(sanitizeMoney(data.creditLimit)) else null
                    } catch (e: Exception) { null },
                    dueDay = data.dueDay.toIntOrNull(),
                    closingDay = data.closingDay.toIntOrNull(),
                    isActive = data.isActive,
                    isHidden = data.isHidden
                )
            }

            val result = if (data.isEdit) accountRepository.update(account)
                else accountRepository.insert(account)

            when (result) {
                is com.financeapp.common.model.Result.Success -> {
                    _formState.value = AccountFormState.Success(accountId = result.value.id.value)
                    _effects.send(AccountEffect.AccountSaved)
                }
                is com.financeapp.common.model.Result.Failure -> {
                    val msg = result.error.message
                    _formState.value = AccountFormState.Error(msg)
                    _effects.send(AccountEffect.ShowError(msg ?: "Erro ao salvar"))
                }
            }
        }
    }

    private fun updateForm(transform: AccountFormData.() -> AccountFormData) {
        _formData.update(transform)
    }
}
