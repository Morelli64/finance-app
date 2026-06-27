package com.financeapp.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.financeapp.domain.model.AccountBalanceHistory
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.Serializable

@Entity(
    tableName = "account_balance_history",
    indices = [
        Index(value = ["accountId", "date"], unique = true),
        Index(value = ["accountId"]),
        Index(value = ["date"]),
    ],
    primaryKeys = ["accountId", "date"]
)
@Serializable
data class AccountBalanceHistoryEntity(
    val accountId: String,
    val date: LocalDate,
    val balanceCents: Long,
    val timestamp: LocalDateTime
) {
    companion object {
        fun fromDomain(history: AccountBalanceHistory): AccountBalanceHistoryEntity {
            return AccountBalanceHistoryEntity(
                accountId = history.accountId.value,
                date = history.date,
                balanceCents = history.balance.cents,
                timestamp = history.timestamp
            )
        }
    }

    fun toDomain(): AccountBalanceHistory {
        return AccountBalanceHistory(
            accountId = com.financeapp.common.model.Id.fromString(accountId),
            date = date,
            balance = com.financeapp.common.model.Money.fromCents(balanceCents),
            timestamp = timestamp
        )
    }
}