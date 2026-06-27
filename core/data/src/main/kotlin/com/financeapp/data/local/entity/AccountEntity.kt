package com.financeapp.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.financeapp.domain.model.Account
import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.Serializable

@Entity(
    tableName = "accounts",
    indices = [
        Index(value = ["type"]),
        Index(value = ["isActive"]),
        Index(value = ["sortOrder"]),
    ]
)
@Serializable
data class AccountEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val type: String,
    val currency: String = "BRL",
    val initialBalanceCents: Long = 0,
    val currentBalanceCents: Long = 0,
    val creditLimitCents: Long? = null,
    val dueDay: Int? = null,
    val closingDay: Int? = null,
    val institution: String = "",
    val accountNumber: String = "",
    val agency: String = "",
    val color: Int = 0xFF2196F3.toInt(),
    val icon: String = "account_balance",
    val isActive: Boolean = true,
    val isHidden: Boolean = false,
    val sortOrder: Int = 0,
    val lastSyncAt: LocalDateTime? = null,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime
) {
    companion object {
        fun fromDomain(account: Account): AccountEntity {
            return AccountEntity(
                id = account.id.value,
                name = account.name,
                type = account.type.name,
                currency = account.currency,
                initialBalanceCents = account.initialBalance.cents,
                currentBalanceCents = account.currentBalance.cents,
                creditLimitCents = account.creditLimit?.cents,
                dueDay = account.dueDay,
                closingDay = account.closingDay,
                institution = account.institution,
                accountNumber = account.accountNumber,
                agency = account.agency,
                color = account.color,
                icon = account.icon,
                isActive = account.isActive,
                isHidden = account.isHidden,
                sortOrder = account.sortOrder,
                lastSyncAt = account.lastSyncAt,
                createdAt = account.createdAt,
                updatedAt = account.updatedAt
            )
        }
    }

    fun toDomain(): Account {
        return Account(
            id = com.financeapp.common.model.Id.fromString(id),
            name = name,
            type = Account.AccountType.valueOf(type),
            currency = currency,
            initialBalance = com.financeapp.common.model.Money.fromCents(initialBalanceCents),
            currentBalance = com.financeapp.common.model.Money.fromCents(currentBalanceCents),
            creditLimit = creditLimitCents?.let { com.financeapp.common.model.Money.fromCents(it) },
            dueDay = dueDay,
            closingDay = closingDay,
            institution = institution,
            accountNumber = accountNumber,
            agency = agency,
            color = color,
            icon = icon,
            isActive = isActive,
            isHidden = isHidden,
            sortOrder = sortOrder,
            lastSyncAt = lastSyncAt,
            createdAt = createdAt,
            updatedAt = updatedAt
        )
    }
}