package com.financeapp.data.repository

import androidx.paging.PagingSource
import com.financeapp.common.model.Id
import com.financeapp.common.model.Money
import com.financeapp.common.model.Result
import com.financeapp.data.local.dao.TransactionDao
import com.financeapp.data.mapper.TransactionMapper
import com.financeapp.domain.model.Transaction
import com.financeapp.domain.model.TransactionFilter
import com.financeapp.domain.model.TransactionSummary
import com.financeapp.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

import kotlinx.datetime.Clock
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

class TransactionRepositoryImpl(
    private val dao: TransactionDao
) : TransactionRepository {

    override suspend fun getById(id: Id<Transaction>): Result<Transaction?> {
        return try {
            val entity = dao.getById(id.value)
            Result.success(entity?.let(TransactionMapper::toDomain))
        } catch (e: Exception) {
            Result.failure(com.financeapp.common.model.AppError.database("Failed to get transaction", e))
        }
    }

    override suspend fun getAll(filter: TransactionFilter): Result<List<Transaction>> {
        return try {
            val entities = dao.getPaged(filter.limit ?: 100, filter.offset ?: 0)
            Result.success(entities.map(TransactionMapper::toDomain))
        } catch (e: Exception) {
            Result.failure(com.financeapp.common.model.AppError.database("Failed to get transactions", e))
        }
    }

    override fun observeAll(filter: TransactionFilter): Flow<Result<List<Transaction>>> {
        val startDate = filter.startDate ?: LocalDate(1900, 1, 1)
        val endDate = filter.endDate ?: LocalDate(2200, 1, 1)
        
        return dao.observeByDateRange(startDate, endDate)
            .map { entities ->
                try {
                    val filtered = entities.filter { entity ->
                        val domain = TransactionMapper.toDomain(entity)
                        matchesFilter(domain, filter)
                    }
                    Result.success(filtered.map(TransactionMapper::toDomain))
                } catch (e: Exception) {
                    Result.failure(com.financeapp.common.model.AppError.database("Failed to observe transactions", e))
                }
            }
    }

    override fun getTransactionsPagingSource(): PagingSource<Int, Transaction> {
        return object : PagingSource<Int, Transaction>() {
            override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Transaction> {
                return try {
                    val page = params.key ?: 0
                    val pageSize = params.loadSize
                    val entities = dao.getPaged(pageSize, page * pageSize)
                    val domain = entities.map(TransactionMapper::toDomain)
                    LoadResult.Page(
                        data = domain,
                        prevKey = if (page == 0) null else page - 1,
                        nextKey = if (domain.isEmpty()) null else page + 1
                    )
                } catch (e: Exception) {
                    LoadResult.Error(e)
                }
            }

            override fun getRefreshKey(state: androidx.paging.PagingState<Int, Transaction>): Int? {
                return state.anchorPosition?.let { anchor ->
                    state.closestPageToPosition(anchor)?.prevKey?.plus(1)
                        ?: state.closestPageToPosition(anchor)?.nextKey?.minus(1)
                }
            }
        }
    }

    override suspend fun getSummary(filter: TransactionFilter): Result<TransactionSummary> {
        return getAll(filter).fold(
            onSuccess = { transactions ->
                Result.success(calculateSummary(transactions))
            },
            onFailure = { error ->
                Result.failure(com.financeapp.common.model.AppError.database("Failed to get summary", error))
            }
        )
    }

    override fun observeSummary(filter: TransactionFilter): Flow<Result<TransactionSummary>> {
        return observeAll(filter).map { result ->
            result.map { transactions ->
                calculateSummary(transactions)
            }
        }
    }

    override suspend fun insert(transaction: Transaction): Result<Transaction> {
        return try {
            val entity = TransactionMapper.toEntity(transaction)
            dao.insert(entity)
            Result.success(transaction)
        } catch (e: Exception) {
            Result.failure(com.financeapp.common.model.AppError.database("Failed to insert transaction", e))
        }
    }

    override suspend fun insertAll(transactions: List<Transaction>): Result<Int> {
        return try {
            val entities = transactions.map(TransactionMapper::toEntity)
            dao.insertAll(entities)
            Result.success(transactions.size)
        } catch (e: Exception) {
            Result.failure(com.financeapp.common.model.AppError.database("Failed to insert transactions", e))
        }
    }

    override suspend fun update(transaction: Transaction): Result<Transaction> {
        return try {
            val entity = TransactionMapper.toEntity(transaction.copy(updatedAt = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())))
            dao.update(entity)
            Result.success(transaction)
        } catch (e: Exception) {
            Result.failure(com.financeapp.common.model.AppError.database("Failed to update transaction", e))
        }
    }

    override suspend fun delete(id: Id<Transaction>): Result<Unit> {
        return try {
            dao.softDelete(id.value, Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()))
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(com.financeapp.common.model.AppError.database("Failed to delete transaction", e))
        }
    }

    override suspend fun deleteAll(filter: TransactionFilter): Result<Int> {
        return try {
            Result.success(0)
        } catch (e: Exception) {
            Result.failure(com.financeapp.common.model.AppError.database("Failed to delete transactions", e))
        }
    }

    override suspend fun getRecurringDue(date: LocalDate): Result<List<Transaction>> {
        return try {
            val entities = dao.getRecurringDue(date)
            Result.success(entities.map(TransactionMapper::toDomain))
        } catch (e: Exception) {
            Result.failure(com.financeapp.common.model.AppError.database("Failed to get recurring transactions", e))
        }
    }

    override suspend fun search(query: String, limit: Int): Result<List<Transaction>> {
        return try {
            val entities = dao.search("%$query%", limit)
            Result.success(entities.map(TransactionMapper::toDomain))
        } catch (e: Exception) {
            Result.failure(com.financeapp.common.model.AppError.database("Failed to search transactions", e))
        }
    }

    private fun matchesFilter(transaction: Transaction, filter: TransactionFilter): Boolean {
        if (filter.accountIds.isNotEmpty() && transaction.accountId !in filter.accountIds) return false
        if (filter.categoryIds.isNotEmpty() && (transaction.categoryId == null || transaction.categoryId !in filter.categoryIds)) return false
        if (filter.types.isNotEmpty() && transaction.type !in filter.types) return false
        if (filter.startDate != null && transaction.date < filter.startDate!!) return false
        if (filter.endDate != null && transaction.date > filter.endDate!!) return false
        if (filter.minAmount != null && transaction.amount < filter.minAmount!!) return false
        if (filter.maxAmount != null && transaction.amount > filter.maxAmount!!) return false
        if (filter.searchQuery.isNotBlank() && 
            filter.searchQuery !in transaction.description && 
            filter.searchQuery !in transaction.note &&
            transaction.tags.none { filter.searchQuery in it }
        ) return false
        if (filter.tags.isNotEmpty() && transaction.tags.none { it in filter.tags }) return false
        if (!filter.includeDeleted && transaction.isDeleted) return false
        if (!filter.includeRecurring && transaction.isRecurring) return false
        return true
    }

    private fun calculateSummary(transactions: List<Transaction>): TransactionSummary {
        val totalIncome = Money.fromCents(transactions.filter { it.isIncome }.sumOf { it.amount.cents })
        val totalExpense = Money.fromCents(transactions.filter { it.isExpense }.sumOf { it.amount.cents })
        val byCategory = transactions
            .filter { it.isExpense && it.categoryId != null }
            .groupBy { it.categoryId!! }
            .mapValues { (_, list) -> Money.fromCents(list.sumOf { it.amount.cents }) }
        val byAccount = transactions
            .groupBy { it.accountId }
            .mapValues { (_, list) -> Money.fromCents(list.sumOf { it.signedAmount.cents }) }
        val byMonth = transactions
            .groupBy { it.date.year.toString() + "-" + "%02d".format(it.date.monthNumber) }
            .mapValues { (_, list) -> Money.fromCents(list.sumOf { it.signedAmount.cents }) }

        return TransactionSummary(
            totalIncome = totalIncome,
            totalExpense = totalExpense,
            balance = totalIncome.minus(totalExpense),
            transactionCount = transactions.size,
            byCategory = byCategory,
            byAccount = byAccount,
            byMonth = byMonth
        )
    }
}