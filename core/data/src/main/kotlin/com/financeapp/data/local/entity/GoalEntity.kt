package com.financeapp.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.financeapp.domain.model.Goal
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.Serializable

@Entity(
    tableName = "goals",
    indices = [
        Index(value = ["accountId"]),
        Index(value = ["type"]),
        Index(value = ["isActive"]),
        Index(value = ["targetDate"]),
    ]
)
@Serializable
data class GoalEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val description: String = "",
    val targetAmountCents: Long,
    val currentAmountCents: Long = 0,
    val targetDate: LocalDate? = null,
    val accountId: String? = null,
    val type: String,
    val icon: String = "savings",
    val color: Int = 0xFF9C27B0.toInt(),
    val isActive: Boolean = true,
    val isCompleted: Boolean = false,
    val completedAt: LocalDateTime? = null,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime
) {
    companion object {
        fun fromDomain(goal: Goal): GoalEntity {
            return GoalEntity(
                id = goal.id.value,
                name = goal.name,
                description = goal.description,
                targetAmountCents = goal.targetAmount.cents,
                currentAmountCents = goal.currentAmount.cents,
                targetDate = goal.targetDate,
                accountId = goal.accountId?.value,
                type = goal.type.name,
                icon = goal.icon,
                color = goal.color,
                isActive = goal.isActive,
                isCompleted = goal.isCompleted,
                completedAt = goal.completedAt,
                createdAt = goal.createdAt,
                updatedAt = goal.updatedAt
            )
        }
    }

    fun toDomain(): Goal {
        return Goal(
            id = com.financeapp.common.model.Id.fromString(id),
            name = name,
            description = description,
            targetAmount = com.financeapp.common.model.Money.fromCents(targetAmountCents),
            currentAmount = com.financeapp.common.model.Money.fromCents(currentAmountCents),
            targetDate = targetDate,
            accountId = accountId?.let { com.financeapp.common.model.Id.fromString(it) },
            type = Goal.GoalType.valueOf(type),
            icon = icon,
            color = color,
            isActive = isActive,
            isCompleted = isCompleted,
            completedAt = completedAt,
            createdAt = createdAt,
            updatedAt = updatedAt
        )
    }
}