package com.financeapp.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.financeapp.common.model.Id
import com.financeapp.domain.model.Account
import com.financeapp.domain.model.Budget
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.Serializable

@Entity(
    tableName = "budgets",
    indices = [
        Index(value = ["categoryId"]),
        Index(value = ["period"]),
        Index(value = ["startDate"]),
        Index(value = ["isActive"]),
    ]
)
@Serializable
data class BudgetEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val categoryId: String,
    val accountIds: String = "",
    val amountCents: Long,
    val period: String,
    val startDate: LocalDate,
    val endDate: LocalDate? = null,
    val rollover: Boolean = false,
    val alertThreshold: Double = 0.8,
    val alertEnabled: Boolean = true,
    val color: Int = 0xFF4CAF50.toInt(),
    val isActive: Boolean = true,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime
) {
    companion object {
        fun fromDomain(budget: Budget): BudgetEntity {
            return BudgetEntity(
                id = budget.id.value,
                name = budget.name,
                categoryId = budget.categoryId.value,
                accountIds = budget.accountIds.joinToString(","),
                amountCents = budget.amount.cents,
                period = budget.period.name,
                startDate = budget.startDate,
                endDate = budget.endDate,
                rollover = budget.rollover,
                alertThreshold = budget.alertThreshold,
                alertEnabled = budget.alertEnabled,
                color = budget.color,
                isActive = budget.isActive,
                createdAt = budget.createdAt,
                updatedAt = budget.updatedAt
            )
        }
    }

    fun toDomain(): Budget {
        return Budget(
            id = com.financeapp.common.model.Id.fromString(id),
            name = name,
            categoryId = com.financeapp.common.model.Id.fromString(categoryId),
            accountIds = if (accountIds.isBlank()) emptySet<Id<Account>>() else accountIds.split(",").map { Id.fromString<Account>(it) }.toSet(),
            amount = com.financeapp.common.model.Money.fromCents(amountCents),
            period = Budget.BudgetPeriod.valueOf(period),
            startDate = startDate,
            endDate = endDate,
            rollover = rollover,
            alertThreshold = alertThreshold,
            alertEnabled = alertEnabled,
            color = color,
            isActive = isActive,
            createdAt = createdAt,
            updatedAt = updatedAt
        )
    }
}