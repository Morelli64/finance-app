package com.financeapp.domain.usecase

import com.financeapp.common.model.AppError
import com.financeapp.common.model.Id
import com.financeapp.common.model.Money
import com.financeapp.common.model.Result
import com.financeapp.domain.model.Account
import com.financeapp.domain.repository.AccountRepository
import com.financeapp.domain.usecase.account.CreateAccountUseCase
import com.financeapp.domain.usecase.account.DeleteAccountUseCase
import com.financeapp.domain.usecase.account.GetAccountUseCase
import com.financeapp.domain.usecase.account.GetAccountsUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class AccountUseCasesTest {

    private val repository: AccountRepository = mockk()

    @Test
    fun `GetAccountsUseCase emits success list`() = runTest {
        val accounts = listOf(
            Account(id = Id.generate(), name = "Checking", type = Account.AccountType.CHECKING),
            Account(id = Id.generate(), name = "Savings", type = Account.AccountType.SAVINGS)
        )
        coEvery { repository.observeAll(false, false) } returns flowOf(Result.success(accounts))

        val useCase = GetAccountsUseCase(repository)
        val result = useCase(GetAccountsUseCase.Params()).first()

        assertTrue(result.isSuccess)
        assertEquals(2, result.valueOrNull?.size)
    }

    @Test
    fun `GetAccountUseCase returns account by id`() = runTest {
        val account = Account(id = Id.generate(), name = "My Account", type = Account.AccountType.CHECKING)
        coEvery { repository.getById(account.id) } returns Result.success(account)

        val useCase = GetAccountUseCase(repository)
        val result = useCase(account.id)

        assertTrue(result.isSuccess)
        assertEquals(account.name, result.valueOrNull?.name)
    }

    @Test
    fun `CreateAccountUseCase inserts and returns account`() = runTest {
        val account = Account(id = Id.generate(), name = "New Account", type = Account.AccountType.SAVINGS)
        coEvery { repository.insert(account) } returns Result.success(account)

        val useCase = CreateAccountUseCase(repository)
        val result = useCase(account)

        assertTrue(result.isSuccess)
        coVerify { repository.insert(account) }
    }

    @Test
    fun `DeleteAccountUseCase removes account`() = runTest {
        val id = Id.generate<Account>()
        coEvery { repository.delete(id) } returns Result.success(Unit)

        val useCase = DeleteAccountUseCase(repository)
        val result = useCase(id)

        assertTrue(result.isSuccess)
        coVerify { repository.delete(id) }
    }

    @Test
    fun `GetAccountUseCase returns failure when not found`() = runTest {
        val id = Id.generate<Account>()
        coEvery { repository.getById(id) } returns Result.failure(AppError.notFound("Account", id.value))

        val useCase = GetAccountUseCase(repository)
        val result = useCase(id)

        assertTrue(result.isFailure)
        assertTrue(result.errorOrNull is AppError.NotFoundError)
    }
}
