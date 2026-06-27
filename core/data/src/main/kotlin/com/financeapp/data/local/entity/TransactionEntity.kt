package com.financeapp.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.financeapp.domain.model.Transaction
import com.financeapp.domain.model.TransactionType
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.Serializable

@Entity(
    tableName = "transactions",
    indices = [
        Index(value = ["accountId"]),
        Index(value = ["categoryId"]),
        Index(value = ["date"]),
        Index(value = ["type"]),
        Index(value = ["isDeleted"]),
    ]
)
@Serializable
data class TransactionEntity(
    @PrimaryKey
    val id: String,
    val accountId: String,
    val categoryId: String?,
    val type: String,
    val amountCents: Long,
    val description: String = "",
    val note: String = "",
    val date: LocalDate,
    val dateTime: LocalDateTime,
    val isRecurring: Boolean = false,
    val recurringFrequency: String? = null,
    val recurringInterval: Int = 1,
    val recurringDayOfMonth: Int? = null,
    val recurringDayOfWeek: Int? = null,
    val recurringEndDate: LocalDate? = null,
    val recurringOccurrences: Int? = null,
    val attachmentUri: String? = null,
    val tags: String = "",
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime,
    val isDeleted: Boolean = false
) {
    companion object {
        fun fromDomain(transaction: Transaction): TransactionEntity {
            return TransactionEntity(
                id = transaction.id.value,
                accountId = transaction.accountId.value,
                categoryId = transaction.categoryId?.value,
                type = when (transaction.type) {
                    TransactionType.Expense -> "Expense"
                    TransactionType.Income -> "Income"
                    TransactionType.Transfer -> "Transfer"
                },
                amountCents = transaction.amount.cents,
                description = transaction.description,
                note = transaction.note,
                date = transaction.date,
                dateTime = transaction.dateTime,
                isRecurring = transaction.isRecurring,
                recurringFrequency = transaction.recurringRule?.frequency?.name,
                recurringInterval = transaction.recurringRule?.interval ?: 1,
                recurringDayOfMonth = transaction.recurringRule?.dayOfMonth,
                recurringDayOfWeek = transaction.recurringRule?.dayOfWeek,
                recurringEndDate = transaction.recurringRule?.endDate,
                recurringOccurrences = transaction.recurringRule?.occurrences,
                attachmentUri = transaction.attachmentUri,
                tags = transaction.tags.joinToString(","),
                createdAt = transaction.createdAt,
                updatedAt = transaction.updatedAt,
                isDeleted = transaction.isDeleted
            )
        }
    }

    fun toDomain(): Transaction {
        return Transaction(
            id = com.financeapp.common.model.Id.fromString(id),
            accountId = com.financeapp.common.model.Id.fromString(accountId),
            categoryId = categoryId?.let { com.financeapp.common.model.Id.fromString(it) },
            type = when (type) {
                "Expense" -> TransactionType.Expense
                "Income" -> TransactionType.Income
                "Transfer" -> TransactionType.Transfer
                else -> throw IllegalArgumentException("Unknown TransactionType: $type")
            },
            amount = com.financeapp.common.model.Money.fromCents(amountCents),
            description = description,
            note = note,
            date = date,
            dateTime = dateTime,
            isRecurring = isRecurring,
            recurringRule = recurringFrequency?.let {
                com.financeapp.domain.model.RecurringRule(
                    frequency = com.financeapp.domain.model.RecurringRule.RecurringFrequency.valueOf(it),
                    interval = recurringInterval,
                    dayOfMonth = recurringDayOfMonth,
                    dayOfWeek = recurringDayOfWeek,
                    endDate = recurringEndDate,
                    occurrences = recurringOccurrences
                )
            },
            attachmentUri = attachmentUri,
            tags = if (tags.isBlank()) emptyList() else tags.split(","),
            createdAt = createdAt,
            updatedAt = updatedAt,
            isDeleted = isDeleted
        )
    }
}