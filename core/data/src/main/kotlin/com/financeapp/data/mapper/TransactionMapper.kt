package com.financeapp.data.mapper

import com.financeapp.common.model.Id
import com.financeapp.common.model.Money
import com.financeapp.data.local.entity.TransactionEntity
import com.financeapp.domain.model.RecurringRule
import com.financeapp.domain.model.Transaction
import com.financeapp.domain.model.TransactionType
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime

object TransactionMapper {

    fun toDomain(entity: TransactionEntity): Transaction {
        return Transaction(
            id = Id.fromString(entity.id),
            accountId = Id.fromString(entity.accountId),
            categoryId = entity.categoryId?.let { Id.fromString(it) },
            type = when (entity.type) {
                "Expense" -> TransactionType.Expense
                "Income" -> TransactionType.Income
                "Transfer" -> TransactionType.Transfer
                else -> throw IllegalArgumentException("Unknown TransactionType: ${entity.type}")
            },
            amount = Money.fromCents(entity.amountCents),
            description = entity.description,
            note = entity.note,
            date = entity.date,
            dateTime = entity.dateTime,
            isRecurring = entity.isRecurring,
            recurringRule = entity.recurringFrequency?.let {
                RecurringRule(
                    frequency = RecurringRule.RecurringFrequency.valueOf(it),
                    interval = entity.recurringInterval,
                    dayOfMonth = entity.recurringDayOfMonth,
                    dayOfWeek = entity.recurringDayOfWeek,
                    endDate = entity.recurringEndDate,
                    occurrences = entity.recurringOccurrences
                )
            },
            attachmentUri = entity.attachmentUri,
            tags = if (entity.tags.isBlank()) emptyList() else entity.tags.split(","),
            createdAt = entity.createdAt,
            updatedAt = entity.updatedAt,
            isDeleted = entity.isDeleted
        )
    }

    fun toEntity(domain: Transaction): TransactionEntity {
        return TransactionEntity(
            id = domain.id.value,
            accountId = domain.accountId.value,
            categoryId = domain.categoryId?.value,
            type = when (domain.type) {
                TransactionType.Expense -> "Expense"
                TransactionType.Income -> "Income"
                TransactionType.Transfer -> "Transfer"
            },
            amountCents = domain.amount.cents,
            description = domain.description,
            note = domain.note,
            date = domain.date,
            dateTime = domain.dateTime,
            isRecurring = domain.isRecurring,
            recurringFrequency = domain.recurringRule?.frequency?.name,
            recurringInterval = domain.recurringRule?.interval ?: 1,
            recurringDayOfMonth = domain.recurringRule?.dayOfMonth,
            recurringDayOfWeek = domain.recurringRule?.dayOfWeek,
            recurringEndDate = domain.recurringRule?.endDate,
            recurringOccurrences = domain.recurringRule?.occurrences,
            attachmentUri = domain.attachmentUri,
            tags = domain.tags.joinToString(","),
            createdAt = domain.createdAt,
            updatedAt = domain.updatedAt,
            isDeleted = domain.isDeleted
        )
    }
}