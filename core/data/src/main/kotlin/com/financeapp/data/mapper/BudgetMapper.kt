package com.financeapp.data.mapper

import com.financeapp.common.model.Id
import com.financeapp.common.model.Money
import com.financeapp.data.local.entity.BudgetEntity
import com.financeapp.domain.model.Account
import com.financeapp.domain.model.Budget

object BudgetMapper {

    fun toDomain(entity: BudgetEntity): Budget {
        return Budget(
            id = Id.fromString(entity.id),
            name = entity.name,
            categoryId = Id.fromString(entity.categoryId),
            accountIds = if (entity.accountIds.isBlank()) emptySet<Id<Account>>() else entity.accountIds.split(",").map { Id.fromString<Account>(it) }.toSet(),
            amount = Money.fromCents(entity.amountCents),
            period = Budget.BudgetPeriod.valueOf(entity.period),
            startDate = entity.startDate,
            endDate = entity.endDate,
            rollover = entity.rollover,
            alertThreshold = entity.alertThreshold,
            alertEnabled = entity.alertEnabled,
            color = entity.color,
            isActive = entity.isActive,
            createdAt = entity.createdAt,
            updatedAt = entity.updatedAt
        )
    }

    fun toEntity(domain: Budget): BudgetEntity {
        return BudgetEntity(
            id = domain.id.value,
            name = domain.name,
            categoryId = domain.categoryId.value,
            accountIds = domain.accountIds.joinToString(","),
            amountCents = domain.amount.cents,
            period = domain.period.name,
            startDate = domain.startDate,
            endDate = domain.endDate,
            rollover = domain.rollover,
            alertThreshold = domain.alertThreshold,
            alertEnabled = domain.alertEnabled,
            color = domain.color,
            isActive = domain.isActive,
            createdAt = domain.createdAt,
            updatedAt = domain.updatedAt
        )
    }
}