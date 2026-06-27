package com.financeapp.domain.model

import com.financeapp.common.model.Id
import com.financeapp.common.model.Money
import kotlinx.datetime.Clock
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlinx.serialization.Serializable

@Serializable
sealed interface TransactionType {
    @Serializable
    object Expense : TransactionType
    @Serializable
    object Income : TransactionType
    @Serializable
    object Transfer : TransactionType
}

@Serializable
data class Transaction(
    val id: Id<Transaction> = Id.generate(),
    val accountId: Id<Account>,
    val categoryId: Id<Category>?,
    val type: TransactionType,
    val amount: Money,
    val description: String = "",
    val note: String = "",
    val date: LocalDate = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date,
    val dateTime: LocalDateTime = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()),
    val isRecurring: Boolean = false,
    val recurringRule: RecurringRule? = null,
    val attachmentUri: String? = null,
    val tags: List<String> = emptyList(),
    val createdAt: LocalDateTime = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()),
    val updatedAt: LocalDateTime = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()),
    val isDeleted: Boolean = false
) {
    val isExpense: Boolean get() = type == TransactionType.Expense
    val isIncome: Boolean get() = type == TransactionType.Income
    val isTransfer: Boolean get() = type == TransactionType.Transfer

    val signedAmount: Money
        get() = when (type) {
            TransactionType.Expense -> amount.negate()
            TransactionType.Income -> amount
            TransactionType.Transfer -> amount
        }
}

@Serializable
data class RecurringRule(
    val frequency: RecurringFrequency,
    val interval: Int = 1,
    val dayOfMonth: Int? = null,
    val dayOfWeek: Int? = null,
    val endDate: LocalDate? = null,
    val occurrences: Int? = null
) {
    enum class RecurringFrequency {
        DAILY, WEEKLY, MONTHLY, YEARLY
    }

    fun nextOccurrence(from: LocalDate): LocalDate? {
        val jFrom = java.time.LocalDate.of(from.year, from.monthNumber, from.dayOfMonth)
        val jResult = when (frequency) {
            RecurringFrequency.DAILY -> jFrom.plusDays(interval.toLong())
            RecurringFrequency.WEEKLY -> jFrom.plusWeeks(interval.toLong())
            RecurringFrequency.MONTHLY -> jFrom.plusMonths(interval.toLong())
            RecurringFrequency.YEARLY -> jFrom.plusYears(interval.toLong())
        }
        return LocalDate(jResult.year, jResult.monthValue, jResult.dayOfMonth)
    }
}

@Serializable
data class TransactionFilter(
    val accountIds: Set<Id<Account>> = emptySet(),
    val categoryIds: Set<Id<Category>> = emptySet(),
    val types: Set<TransactionType> = emptySet(),
    val startDate: LocalDate? = null,
    val endDate: LocalDate? = null,
    val minAmount: Money? = null,
    val maxAmount: Money? = null,
    val searchQuery: String = "",
    val tags: Set<String> = emptySet(),
    val includeDeleted: Boolean = false,
    val includeRecurring: Boolean = true,
    val limit: Int? = null,
    val offset: Int? = null
)

@Serializable
data class TransactionSummary(
    val totalIncome: Money,
    val totalExpense: Money,
    val balance: Money,
    val transactionCount: Int,
    val byCategory: Map<Id<Category>, Money>,
    val byAccount: Map<Id<Account>, Money>,
    val byMonth: Map<String, Money>
)