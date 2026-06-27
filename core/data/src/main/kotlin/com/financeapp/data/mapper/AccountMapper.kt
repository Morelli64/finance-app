package com.financeapp.data.mapper

import com.financeapp.common.model.Id
import com.financeapp.common.model.Money
import com.financeapp.data.local.entity.AccountBalanceHistoryEntity
import com.financeapp.data.local.entity.AccountEntity
import com.financeapp.data.local.entity.ReconciliationEntity
import com.financeapp.domain.model.Account
import com.financeapp.domain.model.AccountBalanceHistory
import com.financeapp.domain.model.Reconciliation
import kotlinx.datetime.LocalDateTime

object AccountMapper {

    fun toDomain(entity: AccountEntity): Account {
        return Account(
            id = Id.fromString(entity.id),
            name = entity.name,
            type = Account.AccountType.valueOf(entity.type),
            currency = entity.currency,
            initialBalance = Money.fromCents(entity.initialBalanceCents),
            currentBalance = Money.fromCents(entity.currentBalanceCents),
            creditLimit = entity.creditLimitCents?.let { Money.fromCents(it) },
            dueDay = entity.dueDay,
            closingDay = entity.closingDay,
            institution = entity.institution,
            accountNumber = entity.accountNumber,
            agency = entity.agency,
            color = entity.color,
            icon = entity.icon,
            isActive = entity.isActive,
            isHidden = entity.isHidden,
            sortOrder = entity.sortOrder,
            lastSyncAt = entity.lastSyncAt,
            createdAt = entity.createdAt,
            updatedAt = entity.updatedAt
        )
    }

    fun toEntity(domain: Account): AccountEntity {
        return AccountEntity(
            id = domain.id.value,
            name = domain.name,
            type = domain.type.name,
            currency = domain.currency,
            initialBalanceCents = domain.initialBalance.cents,
            currentBalanceCents = domain.currentBalance.cents,
            creditLimitCents = domain.creditLimit?.cents,
            dueDay = domain.dueDay,
            closingDay = domain.closingDay,
            institution = domain.institution,
            accountNumber = domain.accountNumber,
            agency = domain.agency,
            color = domain.color,
            icon = domain.icon,
            isActive = domain.isActive,
            isHidden = domain.isHidden,
            sortOrder = domain.sortOrder,
            lastSyncAt = domain.lastSyncAt,
            createdAt = domain.createdAt,
            updatedAt = domain.updatedAt
        )
    }

    fun toDomain(history: AccountBalanceHistoryEntity): AccountBalanceHistory {
        return AccountBalanceHistory(
            accountId = Id.fromString(history.accountId),
            date = history.date,
            balance = Money.fromCents(history.balanceCents),
            timestamp = history.timestamp
        )
    }

    fun toEntity(domain: AccountBalanceHistory): AccountBalanceHistoryEntity {
        return AccountBalanceHistoryEntity(
            accountId = domain.accountId.value,
            date = domain.date,
            balanceCents = domain.balance.cents,
            timestamp = domain.timestamp
        )
    }

    fun toDomain(reconciliation: ReconciliationEntity): Reconciliation {
        return Reconciliation(
            id = Id.fromString(reconciliation.id),
            accountId = Id.fromString(reconciliation.accountId),
            statementDate = reconciliation.statementDate,
            statementBalance = Money.fromCents(reconciliation.statementBalanceCents),
            calculatedBalance = Money.fromCents(reconciliation.calculatedBalanceCents),
            difference = Money.fromCents(reconciliation.differenceCents),
            status = Reconciliation.ReconciliationStatus.valueOf(reconciliation.status),
            note = reconciliation.note,
            createdAt = reconciliation.createdAt,
            completedAt = reconciliation.completedAt
        )
    }

    fun toEntity(domain: Reconciliation): ReconciliationEntity {
        return ReconciliationEntity(
            id = domain.id.value,
            accountId = domain.accountId.value,
            statementDate = domain.statementDate,
            statementBalanceCents = domain.statementBalance.cents,
            calculatedBalanceCents = domain.calculatedBalance.cents,
            differenceCents = domain.difference.cents,
            status = domain.status.name,
            note = domain.note,
            createdAt = domain.createdAt,
            completedAt = domain.completedAt
        )
    }
}