package com.financeapp.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.financeapp.domain.model.GoalContribution
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.Serializable

@Entity(
    tableName = "goal_contributions",
    indices = [
        Index(value = ["goalId"]),
        Index(value = ["date"]),
    ]
)
@Serializable
data class GoalContributionEntity(
    @PrimaryKey
    val id: String,
    val goalId: String,
    val amountCents: Long,
    val date: LocalDate,
    val note: String = "",
    val transactionId: String? = null,
    val createdAt: LocalDateTime
) {
    companion object {
        fun fromDomain(contribution: GoalContribution): GoalContributionEntity {
            return GoalContributionEntity(
                id = contribution.id.value,
                goalId = contribution.goalId.value,
                amountCents = contribution.amount.cents,
                date = contribution.date,
                note = contribution.note,
                transactionId = contribution.transactionId?.value,
                createdAt = contribution.createdAt
            )
        }
    }

    fun toDomain(): GoalContribution {
        return GoalContribution(
            id = com.financeapp.common.model.Id.fromString(id),
            goalId = com.financeapp.common.model.Id.fromString(goalId),
            amount = com.financeapp.common.model.Money.fromCents(amountCents),
            date = date,
            note = note,
            transactionId = transactionId?.let { com.financeapp.common.model.Id.fromString(it) },
            createdAt = createdAt
        )
    }
}