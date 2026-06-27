package com.financeapp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.financeapp.data.local.entity.AccountBalanceHistoryEntity
import com.financeapp.data.local.entity.AccountEntity
import com.financeapp.data.local.entity.ReconciliationEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime

@Dao
interface AccountDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(accounts: List<AccountEntity>): List<Long>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(account: AccountEntity): Long

    @Update
    suspend fun update(account: AccountEntity): Int

    @Query("DELETE FROM accounts WHERE id = :id")
    suspend fun deleteById(id: String): Int

    @Query("SELECT * FROM accounts WHERE id = :id")
    suspend fun getById(id: String): AccountEntity?

    @Query("SELECT * FROM accounts WHERE isHidden = 0 AND isActive = 1 ORDER BY sortOrder, name")
    fun observeActive(): Flow<List<AccountEntity>>

    @Query("SELECT * FROM accounts WHERE isHidden = 0 ORDER BY sortOrder, name")
    fun observeAll(): Flow<List<AccountEntity>>

    @Query("SELECT * FROM accounts WHERE type = :type ORDER BY sortOrder, name")
    suspend fun getByType(type: String): List<AccountEntity>

    @Query("UPDATE accounts SET currentBalanceCents = :balance, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateBalance(id: String, balance: Long, updatedAt: LocalDateTime): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBalanceHistory(history: AccountBalanceHistoryEntity): Long

    @Query("SELECT * FROM account_balance_history WHERE accountId = :accountId AND date BETWEEN :startDate AND :endDate ORDER BY date")
    fun observeBalanceHistory(accountId: String, startDate: LocalDate, endDate: LocalDate): Flow<List<AccountBalanceHistoryEntity>>

    @Query("SELECT * FROM account_balance_history WHERE accountId = :accountId AND date BETWEEN :startDate AND :endDate ORDER BY date")
    suspend fun getBalanceHistory(accountId: String, startDate: LocalDate, endDate: LocalDate): List<AccountBalanceHistoryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReconciliation(reconciliation: ReconciliationEntity): Long

    @Query("SELECT * FROM reconciliations WHERE accountId = :accountId ORDER BY statementDate DESC")
    suspend fun getReconciliations(accountId: String): List<ReconciliationEntity>

    @Query("SELECT * FROM reconciliations WHERE id = :id")
    suspend fun getReconciliationById(id: String): ReconciliationEntity?
}