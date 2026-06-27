package com.financeapp.domain.repository

import com.financeapp.common.model.Id
import com.financeapp.common.model.Result
import com.financeapp.domain.model.Account
import com.financeapp.domain.model.AccountBalanceHistory
import com.financeapp.domain.model.Reconciliation
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDate

interface AccountRepository {
    suspend fun getById(id: Id<Account>): Result<Account?>
    suspend fun getAll(includeHidden: Boolean = false, includeInactive: Boolean = false): Result<List<Account>>
    fun observeAll(includeHidden: Boolean = false, includeInactive: Boolean = false): Flow<Result<List<Account>>>
    suspend fun getByType(type: Account.AccountType): Result<List<Account>>
    suspend fun insert(account: Account): Result<Account>
    suspend fun update(account: Account): Result<Account>
    suspend fun delete(id: Id<Account>): Result<Unit>
    suspend fun updateBalance(accountId: Id<Account>, newBalance: com.financeapp.common.model.Money): Result<Account>
    suspend fun addBalanceHistory(history: AccountBalanceHistory): Result<AccountBalanceHistory>
    suspend fun getBalanceHistory(accountId: Id<Account>, startDate: LocalDate, endDate: LocalDate): Result<List<AccountBalanceHistory>>
    fun observeBalanceHistory(accountId: Id<Account>, startDate: LocalDate, endDate: LocalDate): Flow<Result<List<AccountBalanceHistory>>>
    suspend fun reconcile(reconciliation: Reconciliation): Result<Reconciliation>
    suspend fun getReconciliations(accountId: Id<Account>): Result<List<Reconciliation>>
}