package com.financeapp.data.mapper

import com.financeapp.common.model.Id
import com.financeapp.common.model.Money
import com.financeapp.data.local.entity.GoalContributionEntity
import com.financeapp.data.local.entity.GoalEntity
import com.financeapp.domain.model.Goal
import com.financeapp.domain.model.GoalContribution

object GoalMapper {

    fun toDomain(entity: GoalEntity): Goal {
        return Goal(
            id = Id.fromString(entity.id),
            name = entity.name,
            description = entity.description,
            targetAmount = Money.fromCents(entity.targetAmountCents),
            currentAmount = Money.fromCents(entity.currentAmountCents),
            targetDate = entity.targetDate,
            accountId = entity.accountId?.let { Id.fromString(it) },
            type = Goal.GoalType.valueOf(entity.type),
            icon = entity.icon,
            color = entity.color,
            isActive = entity.isActive,
            isCompleted = entity.isCompleted,
            completedAt = entity.completedAt,
            createdAt = entity.createdAt,
            updatedAt = entity.updatedAt
        )
    }

    fun toEntity(domain: Goal): GoalEntity {
        return GoalEntity(
            id = domain.id.value,
            name = domain.name,
            description = domain.description,
            targetAmountCents = domain.targetAmount.cents,
            currentAmountCents = domain.currentAmount.cents,
            targetDate = domain.targetDate,
            accountId = domain.accountId?.value,
            type = domain.type.name,
            icon = domain.icon,
            color = domain.color,
            isActive = domain.isActive,
            isCompleted = domain.isCompleted,
            completedAt = domain.completedAt,
            createdAt = domain.createdAt,
            updatedAt = domain.updatedAt
        )
    }

    fun toDomain(entity: GoalContributionEntity): GoalContribution {
        return GoalContribution(
            id = Id.fromString(entity.id),
            goalId = Id.fromString(entity.goalId),
            amount = Money.fromCents(entity.amountCents),
            date = entity.date,
            note = entity.note,
            transactionId = entity.transactionId?.let { Id.fromString(it) },
            createdAt = entity.createdAt
        )
    }

    fun toEntity(domain: GoalContribution): GoalContributionEntity {
        return GoalContributionEntity(
            id = domain.id.value,
            goalId = domain.goalId.value,
            amountCents = domain.amount.cents,
            date = domain.date,
            note = domain.note,
            transactionId = domain.transactionId?.value,
            createdAt = domain.createdAt
        )
    }
}