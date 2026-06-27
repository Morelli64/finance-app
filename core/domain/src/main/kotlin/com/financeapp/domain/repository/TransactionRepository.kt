package com.financeapp.domain.repository

import androidx.paging.PagingData
import com.financeapp.common.model.Id
import com.financeapp.common.model.Result
import com.financeapp.domain.model.Transaction
import com.financeapp.domain.model.TransactionFilter
import com.financeapp.domain.model.TransactionSummary
import kotlinx.coroutines.flow.Flow

interface TransactionRepository {
    suspend fun getById(id: Id<Transaction>): Result<Transaction?>
    suspend fun getAll(filter: TransactionFilter): Result<List<Transaction>>
    fun observeAll(filter: TransactionFilter): Flow<Result<List<Transaction>>>
    fun getTransactionsPagingSource(): androidx.paging.PagingSource<Int, Transaction>
    suspend fun getSummary(filter: TransactionFilter): Result<TransactionSummary>
    fun observeSummary(filter: TransactionFilter): Flow<Result<TransactionSummary>>
    suspend fun insert(transaction: Transaction): Result<Transaction>
    suspend fun insertAll(transactions: List<Transaction>): Result<Int>
    suspend fun update(transaction: Transaction): Result<Transaction>
    suspend fun delete(id: Id<Transaction>): Result<Unit>
    suspend fun deleteAll(filter: TransactionFilter): Result<Int>
    suspend fun getRecurringDue(date: kotlinx.datetime.LocalDate): Result<List<Transaction>>
    suspend fun search(query: String, limit: Int): Result<List<Transaction>>
}