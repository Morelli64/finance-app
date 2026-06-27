package com.financeapp.domain.model

import com.financeapp.common.model.Id
import com.financeapp.common.model.Money
import kotlinx.datetime.Clock
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import java.math.BigDecimal
import kotlinx.serialization.Serializable

@Serializable
data class Account(
    val id: Id<Account> = Id.generate(),
    val name: String,
    val type: AccountType,
    val currency: String = "BRL",
    val initialBalance: Money = Money.ZERO,
    val currentBalance: Money = Money.ZERO,
    val creditLimit: Money? = null,
    val dueDay: Int? = null,
    val closingDay: Int? = null,
    val institution: String = "",
    val accountNumber: String = "",
    val agency: String = "",
    val color: Int = 0xFF2196F3.toInt(),
    val icon: String = "account_balance",
    val isActive: Boolean = true,
    val isHidden: Boolean = false,
    val sortOrder: Int = 0,
    val lastSyncAt: LocalDateTime? = null,
    val createdAt: LocalDateTime = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()),
    val updatedAt: LocalDateTime = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
) {
    enum class AccountType {
        CHECKING, SAVINGS, INVESTMENT, CREDIT_CARD, CASH, DIGITAL_WALLET, LOAN, OTHER
    }

    val availableBalance: Money
        get() = when (type) {
            AccountType.CREDIT_CARD -> creditLimit?.minus(currentBalance) ?: currentBalance
            else -> currentBalance
        }

    val isOverLimit: Boolean
        get() = creditLimit != null && currentBalance.compareTo(creditLimit!!) > 0

    val utilizationPercentage: Double
        get() = creditLimit?.let { (currentBalance.asDecimal / it.asDecimal * BigDecimal.valueOf(100)).toDouble() } ?: 0.0
}

@Serializable
data class AccountBalanceHistory(
    val accountId: Id<Account>,
    val date: LocalDate,
    val balance: Money,
    val timestamp: LocalDateTime = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
)

@Serializable
data class Reconciliation(
    val id: Id<Reconciliation> = Id.generate(),
    val accountId: Id<Account>,
    val statementDate: LocalDate,
    val statementBalance: Money,
    val calculatedBalance: Money,
    val difference: Money,
    val status: ReconciliationStatus = ReconciliationStatus.PENDING,
    val note: String = "",
    val createdAt: LocalDateTime = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()),
    val completedAt: LocalDateTime? = null
) {
    enum class ReconciliationStatus {
        PENDING, MATCHED, MISMATCHED, COMPLETED
    }

    val isBalanced: Boolean get() = difference.isZero()
}