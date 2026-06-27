package com.financeapp.feature.transaction

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import androidx.paging.map
import com.financeapp.common.model.Id
import com.financeapp.common.model.Money
import com.financeapp.domain.model.Category
import com.financeapp.domain.model.Transaction
import com.financeapp.domain.model.TransactionFilter
import com.financeapp.domain.model.TransactionType
import com.financeapp.domain.repository.AccountRepository
import com.financeapp.domain.repository.CategoryRepository
import com.financeapp.domain.repository.TransactionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TransactionViewModel @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val categoryRepository: CategoryRepository,
    private val accountRepository: AccountRepository,
    private val settingsRepository: com.financeapp.domain.repository.SettingsRepository
) : ViewModel() {

    private val _listState = MutableStateFlow<TransactionListState>(TransactionListState.Loading)
    val listState: StateFlow<TransactionListState> = _listState.asStateFlow()

    val pagedTransactions: StateFlow<PagingData<Transaction>> = Pager(
        config = PagingConfig(
            pageSize = 20,
            enablePlaceholders = false,
            prefetchDistance = 5
        ),
        pagingSourceFactory = { transactionRepository.getTransactionsPagingSource() }
    ).flow
        .cachedIn(viewModelScope)
        .catch { e ->
            _listState.value = TransactionListState.Error(e.message ?: "Erro ao carregar transações")
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), PagingData.empty())

    private val _formState = MutableStateFlow<TransactionFormState>(TransactionFormState.Idle)
    val formState: StateFlow<TransactionFormState> = _formState.asStateFlow()

    private val _formData = MutableStateFlow(TransactionFormData())
    val formData: StateFlow<TransactionFormData> = _formData.asStateFlow()

    private var editingTransactionId: Id<Transaction>? = null

    private val _detailState = MutableStateFlow(TransactionDetailState())
    val detailState: StateFlow<TransactionDetailState> = _detailState.asStateFlow()

    private val _effects = Channel<TransactionEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    fun onIntent(intent: TransactionIntent) {
        when (intent) {
            is TransactionIntent.LoadTransactions -> loadTransactions()
            is TransactionIntent.LoadTransaction -> loadTransaction(intent.id)
            is TransactionIntent.SetDescription -> updateForm { copy(description = intent.value) }
            is TransactionIntent.SetAmount -> updateForm { copy(amount = intent.value) }
            is TransactionIntent.SetCategoryId -> updateForm { copy(categoryId = intent.value) }
            is TransactionIntent.SetAccountId -> updateForm { copy(accountId = intent.value) }
            is TransactionIntent.SetDate -> updateForm { copy(date = intent.value) }
            is TransactionIntent.SetNote -> updateForm { copy(note = intent.value) }
            is TransactionIntent.SetType -> updateForm { copy(isExpense = intent.isExpense) }
            is TransactionIntent.SetRecurring -> updateForm { copy(isRecurring = intent.value) }
            is TransactionIntent.SaveTransaction -> saveTransaction()
            is TransactionIntent.DeleteTransaction -> deleteTransaction(intent.id)
            is TransactionIntent.LoadFormData -> loadFormData()
            is TransactionIntent.LoadTransactionForEdit -> loadTransactionForEdit(intent.id)
        }
    }

    private fun loadTransactions() {
        viewModelScope.launch {
            transactionRepository.observeAll(TransactionFilter())
                .catch { e ->
                    _listState.value = TransactionListState.Error(e.message ?: "Erro ao carregar transacoes")
                }
                .collect { result ->
                    result.fold(
                        onSuccess = { transactions ->
                            _listState.value = TransactionListState.Success(
                                transactions = transactions,
                                totalIncome = Money.ZERO,
                                totalExpense = Money.ZERO,
                                balance = Money.ZERO
                            )
                        },
                        onFailure = { error ->
                            _listState.value = TransactionListState.Error(error.message ?: "Erro desconhecido")
                        }
                    )
                }
        }
    }

    private fun loadTransaction(id: Id<Transaction>) {
        viewModelScope.launch {
            _detailState.value = TransactionDetailState(isLoading = true)
            transactionRepository.getById(id).fold(
                onSuccess = { transaction ->
                    _detailState.value = TransactionDetailState(isLoading = false, transaction = transaction)
                },
                onFailure = { error ->
                    _detailState.value = TransactionDetailState(
                        isLoading = false, error = error.message ?: "Erro ao carregar transacao"
                    )
                }
            )
        }
    }

    private fun loadTransactionForEdit(id: Id<Transaction>) {
        editingTransactionId = id
        viewModelScope.launch {
            val settingsResult = settingsRepository.getSettings()
            val userCurrency = settingsResult.fold(
                onSuccess = { java.util.Currency.getInstance(it.defaultCurrency) },
                onFailure = { java.util.Currency.getInstance("BRL") }
            )
            val result = transactionRepository.getById(id)
            when (result) {
                is com.financeapp.common.model.Result.Success -> {
                    val transaction = result.value
                    if (transaction != null) {
                        updateForm {
                            copy(
                                description = transaction.description,
                                amount = transaction.amount.toFormattedString(userCurrency, java.util.Locale("pt", "BR")),
                                isExpense = transaction.type == TransactionType.Expense,
                                categoryId = transaction.categoryId?.value,
                                accountId = transaction.accountId.value,
                                date = transaction.date,
                                note = transaction.note
                            )
                        }
                    }
                    loadFormData()
                }
                is com.financeapp.common.model.Result.Failure -> {
                    _formState.value = TransactionFormState.Error(result.error.message)
                    _effects.send(TransactionEffect.ShowError(result.error.message))
                }
            }
        }
    }

    private fun loadFormData() {
        viewModelScope.launch {
            val categories = categoryRepository.getAll().fold(
                onSuccess = { it }, onFailure = { emptyList() }
            )
            val accounts = accountRepository.getAll().fold(
                onSuccess = { it }, onFailure = { emptyList() }
            )
            updateForm { copy(categories = categories, accounts = accounts) }
        }
    }

    private fun saveTransaction() {
        val data = _formData.value
        val errors = mutableMapOf<String, String>()
        if (data.description.isBlank()) errors["description"] = "Descricao e obrigatoria"
        if (data.amount.isBlank()) errors["amount"] = "Valor e obrigatorio"
        if (data.accountId.isBlank()) errors["account"] = "Conta e obrigatoria"
        if (errors.isNotEmpty()) { updateForm { copy(errors = errors) }; return }

        viewModelScope.launch {
            _formState.value = TransactionFormState.Saving
            val sanitizedAmount = data.amount.replace(".", "").replace(",", ".")
            val amount = try {
                Money.fromString(sanitizedAmount)
            } catch (e: Exception) {
                updateForm { copy(errors = mapOf("amount" to "Valor invalido")) }
                _formState.value = TransactionFormState.Error("Valor invalido")
                return@launch
            }
            val transaction = Transaction(
                description = data.description, amount = amount,
                type = if (data.isExpense) TransactionType.Expense else TransactionType.Income,
                categoryId = data.categoryId?.let { Id(it) }, accountId = Id(data.accountId),
                date = data.date, note = data.note.ifBlank { "" }, isRecurring = data.isRecurring
            )
            val result = if (editingTransactionId != null) {
                transactionRepository.update(transaction.copy(id = editingTransactionId!!))
            } else {
                transactionRepository.insert(transaction)
            }
            val state = result.fold(
                onSuccess = { TransactionFormState.Success(transactionId = "") as TransactionFormState },
                onFailure = { error -> TransactionFormState.Error(error.message) }
            )
            _formState.value = state
            val effect = result.fold<TransactionEffect>(
                onSuccess = { TransactionEffect.TransactionSaved },
                onFailure = { error -> TransactionEffect.ShowError(error.message) }
            )
            _effects.send(effect)
            editingTransactionId = null
        }
    }

    private fun deleteTransaction(id: Id<Transaction>) {
        viewModelScope.launch {
            val result = transactionRepository.delete(id)
            val effect = result.fold<TransactionEffect>(
                onSuccess = { TransactionEffect.TransactionDeleted },
                onFailure = { error -> TransactionEffect.ShowError(error.message) }
            )
            _effects.send(effect)
            if (result.isSuccess) loadTransactions()
        }
    }

    private fun updateForm(transform: TransactionFormData.() -> TransactionFormData) {
        _formData.update(transform)
    }
}
