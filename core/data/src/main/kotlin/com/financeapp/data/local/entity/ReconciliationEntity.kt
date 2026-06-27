package com.financeapp.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.financeapp.domain.model.Reconciliation
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.Serializable

@Entity(
    tableName = "reconciliations",
    indices = [
        Index(value = ["accountId"]),
        Index(value = ["statementDate"]),
        Index(value = ["status"]),
    ]
)
@Serializable
data class ReconciliationEntity(
    @PrimaryKey
    val id: String,
    val accountId: String,
    val statementDate: LocalDate,
    val statementBalanceCents: Long,
    val calculatedBalanceCents: Long,
    val differenceCents: Long,
    val status: String,
    val note: String = "",
    val createdAt: LocalDateTime,
    val completedAt: LocalDateTime? = null
) {
    companion object {
        fun fromDomain(reconciliation: Reconciliation): ReconciliationEntity {
            return ReconciliationEntity(
                id = reconciliation.id.value,
                accountId = reconciliation.accountId.value,
                statementDate = reconciliation.statementDate,
                statementBalanceCents = reconciliation.statementBalance.cents,
                calculatedBalanceCents = reconciliation.calculatedBalance.cents,
                differenceCents = reconciliation.difference.cents,
                status = reconciliation.status.name,
                note = reconciliation.note,
                createdAt = reconciliation.createdAt,
                completedAt = reconciliation.completedAt
            )
        }
    }

    fun toDomain(): Reconciliation {
        return Reconciliation(
            id = com.financeapp.common.model.Id.fromString(id),
            accountId = com.financeapp.common.model.Id.fromString(accountId),
            statementDate = statementDate,
            statementBalance = com.financeapp.common.model.Money.fromCents(statementBalanceCents),
            calculatedBalance = com.financeapp.common.model.Money.fromCents(calculatedBalanceCents),
            difference = com.financeapp.common.model.Money.fromCents(differenceCents),
            status = Reconciliation.ReconciliationStatus.valueOf(status),
            note = note,
            createdAt = createdAt,
            completedAt = completedAt
        )
    }
}