package com.financeapp.data.repository

import com.financeapp.common.model.Id
import com.financeapp.common.model.Money
import com.financeapp.common.model.Result
import com.financeapp.data.local.dao.AccountDao
import com.financeapp.data.mapper.AccountMapper
import com.financeapp.domain.model.Account
import com.financeapp.domain.model.AccountBalanceHistory
import com.financeapp.domain.model.Reconciliation
import com.financeapp.domain.repository.AccountRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.datetime.Clock
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

class AccountRepositoryImpl(
    private val dao: AccountDao
) : AccountRepository {

    override suspend fun getById(id: Id<Account>): Result<Account?> {
        return try {
            val entity = dao.getById(id.value)
            Result.success(entity?.let(AccountMapper::toDomain))
        } catch (e: Exception) {
            Result.failure(com.financeapp.common.model.AppError.database("Failed to get account", e))
        }
    }

    override suspend fun getAll(includeHidden: Boolean, includeInactive: Boolean): Result<List<Account>> {
        return try {
            val entities = if (includeHidden && includeInactive) {
                dao.observeAll().first()
            } else if (!includeHidden && !includeInactive) {
                dao.observeActive().first()
            } else {
                dao.observeAll().first()
            }
            Result.success<List<Account>>(entities.map { AccountMapper.toDomain(it) })
        } catch (e: Exception) {
            Result.failure<List<Account>>(com.financeapp.common.model.AppError.database("Failed to get accounts", e))
        }
    }

    override fun observeAll(includeHidden: Boolean, includeInactive: Boolean): Flow<Result<List<Account>>> {
        val flow = if (includeHidden && includeInactive) dao.observeAll() else dao.observeActive()
        return flow.map { entities ->
            try {
                Result.success(entities.map(AccountMapper::toDomain))
            } catch (e: Exception) {
                Result.failure(com.financeapp.common.model.AppError.database("Failed to observe accounts", e))
            }
        }
    }

    override suspend fun getByType(type: Account.AccountType): Result<List<Account>> {
        return try {
            val entities = dao.getByType(type.name)
            Result.success(entities.map(AccountMapper::toDomain))
        } catch (e: Exception) {
            Result.failure(com.financeapp.common.model.AppError.database("Failed to get accounts by type", e))
        }
    }

    override suspend fun insert(account: Account): Result<Account> {
        return try {
            val entity = AccountMapper.toEntity(account)
            dao.insert(entity)
            Result.success(account)
        } catch (e: Exception) {
            Result.failure(com.financeapp.common.model.AppError.database("Failed to insert account", e))
        }
    }

    override suspend fun update(account: Account): Result<Account> {
        return try {
            val entity = AccountMapper.toEntity(account.copy(updatedAt = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())))
            dao.update(entity)
            Result.success(account)
        } catch (e: Exception) {
            Result.failure(com.financeapp.common.model.AppError.database("Failed to update account", e))
        }
    }

    override suspend fun delete(id: Id<Account>): Result<Unit> {
        return try {
            dao.deleteById(id.value)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(com.financeapp.common.model.AppError.database("Failed to delete account", e))
        }
    }

    override suspend fun updateBalance(accountId: Id<Account>, newBalance: Money): Result<Account> {
        return try {
            dao.updateBalance(accountId.value, newBalance.cents, Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()))
            val entity = dao.getById(accountId.value)
            Result.success(entity?.let(AccountMapper::toDomain)!!)
        } catch (e: Exception) {
            Result.failure(com.financeapp.common.model.AppError.database("Failed to update balance", e))
        }
    }

    override suspend fun addBalanceHistory(history: AccountBalanceHistory): Result<AccountBalanceHistory> {
        return try {
            val entity = AccountMapper.toEntity(history)
            dao.insertBalanceHistory(entity)
            Result.success(history)
        } catch (e: Exception) {
            Result.failure(com.financeapp.common.model.AppError.database("Failed to add balance history", e))
        }
    }

    override suspend fun getBalanceHistory(accountId: Id<Account>, startDate: LocalDate, endDate: LocalDate): Result<List<AccountBalanceHistory>> {
        return try {
            val entities = dao.getBalanceHistory(accountId.value, startDate, endDate)
            Result.success(entities.map(AccountMapper::toDomain))
        } catch (e: Exception) {
            Result.failure(com.financeapp.common.model.AppError.database("Failed to get balance history", e))
        }
    }

    override fun observeBalanceHistory(accountId: Id<Account>, startDate: LocalDate, endDate: LocalDate): Flow<Result<List<AccountBalanceHistory>>> {
        return dao.observeBalanceHistory(accountId.value, startDate, endDate)
            .map { entities ->
                try {
                    Result.success(entities.map(AccountMapper::toDomain))
                } catch (e: Exception) {
                    Result.failure(com.financeapp.common.model.AppError.database("Failed to observe balance history", e))
                }
            }
    }

    override suspend fun reconcile(reconciliation: Reconciliation): Result<Reconciliation> {
        return try {
            val entity = AccountMapper.toEntity(reconciliation)
            dao.insertReconciliation(entity)
            Result.success(reconciliation)
        } catch (e: Exception) {
            Result.failure(com.financeapp.common.model.AppError.database("Failed to reconcile account", e))
        }
    }

    override suspend fun getReconciliations(accountId: Id<Account>): Result<List<Reconciliation>> {
        return try {
            val entities = dao.getReconciliations(accountId.value)
            Result.success(entities.map(AccountMapper::toDomain))
        } catch (e: Exception) {
            Result.failure(com.financeapp.common.model.AppError.database("Failed to get reconciliations", e))
        }
    }
}