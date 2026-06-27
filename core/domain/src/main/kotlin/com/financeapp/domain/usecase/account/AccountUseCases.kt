package com.financeapp.domain.usecase.account

import com.financeapp.common.model.Id
import com.financeapp.common.model.Money
import com.financeapp.common.model.Result
import com.financeapp.domain.model.Account
import com.financeapp.domain.model.AccountBalanceHistory
import com.financeapp.domain.model.Reconciliation
import com.financeapp.domain.repository.AccountRepository
import com.financeapp.domain.usecase.FlowUseCase
import com.financeapp.domain.usecase.UseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDate

class GetAccountsUseCase(
    private val repository: AccountRepository
) : FlowUseCase<GetAccountsUseCase.Params, List<Account>>() {
    override operator fun invoke(params: Params): Flow<Result<List<Account>>> {
        return repository.observeAll(params.includeHidden, params.includeInactive)
    }

    data class Params(
        val includeHidden: Boolean = false,
        val includeInactive: Boolean = false
    )
}

class GetAccountUseCase(
    private val repository: AccountRepository
) : UseCase<Id<Account>, Account?>() {
    override suspend operator fun invoke(id: Id<Account>): Result<Account?> {
        return repository.getById(id)
    }
}

class CreateAccountUseCase(
    private val repository: AccountRepository
) : UseCase<Account, Account>() {
    override suspend operator fun invoke(account: Account): Result<Account> {
        return repository.insert(account)
    }
}

class UpdateAccountUseCase(
    private val repository: AccountRepository
) : UseCase<Account, Account>() {
    override suspend operator fun invoke(account: Account): Result<Account> {
        return repository.update(account)
    }
}

class DeleteAccountUseCase(
    private val repository: AccountRepository
) : UseCase<Id<Account>, Unit>() {
    override suspend operator fun invoke(id: Id<Account>): Result<Unit> {
        return repository.delete(id)
    }
}

class UpdateAccountBalanceUseCase(
    private val repository: AccountRepository
) : UseCase<UpdateAccountBalanceUseCase.Params, Account>() {
    override suspend operator fun invoke(params: Params): Result<Account> {
        return repository.updateBalance(params.accountId, params.newBalance)
    }

    data class Params(
        val accountId: Id<Account>,
        val newBalance: Money
    )
}

class GetAccountBalanceHistoryUseCase(
    private val repository: AccountRepository
) : FlowUseCase<GetAccountBalanceHistoryUseCase.Params, List<AccountBalanceHistory>>() {
    override operator fun invoke(params: Params): Flow<Result<List<AccountBalanceHistory>>> {
        return repository.observeBalanceHistory(params.accountId, params.startDate, params.endDate)
    }

    data class Params(
        val accountId: Id<Account>,
        val startDate: LocalDate,
        val endDate: LocalDate
    )
}

class ReconcileAccountUseCase(
    private val repository: AccountRepository
) : UseCase<Reconciliation, Reconciliation>() {
    override suspend operator fun invoke(reconciliation: Reconciliation): Result<Reconciliation> {
        return repository.reconcile(reconciliation)
    }
}