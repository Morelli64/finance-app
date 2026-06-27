package com.financeapp.domain.usecase.transaction

import com.financeapp.common.model.Id
import com.financeapp.common.model.Result
import com.financeapp.domain.model.Transaction
import com.financeapp.domain.model.TransactionFilter
import com.financeapp.domain.model.TransactionSummary
import com.financeapp.domain.repository.TransactionRepository
import com.financeapp.domain.usecase.FlowUseCase
import com.financeapp.domain.usecase.UseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.Clock
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.toLocalDateTime

class GetTransactionsUseCase(
    private val repository: TransactionRepository
) : FlowUseCase<TransactionFilter, List<Transaction>>() {
    override operator fun invoke(filter: TransactionFilter): Flow<Result<List<Transaction>>> {
        return repository.observeAll(filter)
    }
}

class GetTransactionUseCase(
    private val repository: TransactionRepository
) : UseCase<Id<Transaction>, Transaction?>() {
    override suspend operator fun invoke(id: Id<Transaction>): Result<Transaction?> {
        return repository.getById(id)
    }
}

class GetTransactionSummaryUseCase(
    private val repository: TransactionRepository
) : FlowUseCase<TransactionFilter, TransactionSummary>() {
    override operator fun invoke(filter: TransactionFilter): Flow<Result<TransactionSummary>> {
        return repository.observeSummary(filter)
    }
}

class CreateTransactionUseCase(
    private val repository: TransactionRepository
) : UseCase<Transaction, Transaction>() {
    override suspend operator fun invoke(transaction: Transaction): Result<Transaction> {
        return repository.insert(transaction)
    }
}

class UpdateTransactionUseCase(
    private val repository: TransactionRepository
) : UseCase<Transaction, Transaction>() {
    override suspend operator fun invoke(transaction: Transaction): Result<Transaction> {
        return repository.update(transaction)
    }
}

class DeleteTransactionUseCase(
    private val repository: TransactionRepository
) : UseCase<Id<Transaction>, Unit>() {
    override suspend operator fun invoke(id: Id<Transaction>): Result<Unit> {
        return repository.delete(id)
    }
}

class CreateRecurringTransactionsUseCase(
    private val repository: TransactionRepository
) : UseCase<LocalDate, Int>() {
    override suspend operator fun invoke(date: LocalDate): Result<Int> {
        val dueResult = repository.getRecurringDue(date)
        val transactions = when (dueResult) {
            is com.financeapp.common.model.Result.Success -> dueResult.value
            is com.financeapp.common.model.Result.Failure -> return Result.success(0)
        }
        if (transactions.isEmpty()) return Result.success(0)
        val newTransactions = transactions.map { it.copy(
            id = Id.generate(),
            date = date,
            dateTime = LocalDateTime(date.year, date.monthNumber, date.dayOfMonth, 0, 0, 0, 0),
            createdAt = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()),
            updatedAt = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
        ) }
        return repository.insertAll(newTransactions).map { newTransactions.size }
    }
}

data class SearchParams(
    val query: String,
    val limit: Int = 20
)

class SearchTransactionsUseCase(
    private val repository: TransactionRepository
) : UseCase<SearchParams, List<Transaction>>() {
    override suspend operator fun invoke(params: SearchParams): Result<List<Transaction>> {
        return repository.search(params.query, params.limit)
    }
}