package com.financeapp.domain.usecase

import com.financeapp.common.model.AppError
import com.financeapp.common.model.Id
import com.financeapp.common.model.Money
import com.financeapp.common.model.Result
import com.financeapp.domain.model.Transaction
import com.financeapp.domain.model.TransactionFilter
import com.financeapp.domain.model.TransactionType
import com.financeapp.domain.repository.TransactionRepository
import com.financeapp.domain.usecase.transaction.CreateTransactionUseCase
import com.financeapp.domain.usecase.transaction.DeleteTransactionUseCase
import com.financeapp.domain.usecase.transaction.GetTransactionsUseCase
import com.financeapp.domain.usecase.transaction.SearchTransactionsUseCase
import com.financeapp.domain.usecase.transaction.UpdateTransactionUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import kotlinx.datetime.LocalDate

class TransactionUseCasesTest {

    private val repository: TransactionRepository = mockk()

    @Test
    fun `GetTransactionsUseCase emits flow success`() = runTest {
        val transactions = listOf(
            Transaction(
                description = "Test",
                amount = Money.fromCents(1000),
                type = TransactionType.Expense,
                accountId = Id.generate(),
                date = LocalDate.now()
            )
        )
        coEvery { repository.observeAll(any<TransactionFilter>()) } returns flowOf(Result.success(transactions))

        val useCase = GetTransactionsUseCase(repository)
        val result = useCase(TransactionFilter()).first()

        assertTrue(result.isSuccess)
        assertEquals(1, result.valueOrNull?.size)
    }

    @Test
    fun `CreateTransactionUseCase inserts and returns transaction`() = runTest {
        val transaction = Transaction(
            description = "Salary",
            amount = Money.fromCents(500000),
            type = TransactionType.Income,
            accountId = Id.generate(),
            date = LocalDate.now()
        )
        coEvery { repository.insert(transaction) } returns Result.success(transaction)

        val useCase = CreateTransactionUseCase(repository)
        val result = useCase(transaction)

        assertTrue(result.isSuccess)
        coVerify { repository.insert(transaction) }
    }

    @Test
    fun `DeleteTransactionUseCase soft deletes transaction`() = runTest {
        val id = Id.generate<Transaction>()
        coEvery { repository.delete(id) } returns Result.success(Unit)

        val useCase = DeleteTransactionUseCase(repository)
        val result = useCase(id)

        assertTrue(result.isSuccess)
        coVerify { repository.delete(id) }
    }

    @Test
    fun `UpdateTransactionUseCase returns failure on error`() = runTest {
        val transaction = Transaction(
            description = "Updated",
            amount = Money.fromCents(2000),
            type = TransactionType.Expense,
            accountId = Id.generate(),
            date = LocalDate.now()
        )
        coEvery { repository.update(transaction) } returns Result.failure(AppError.database("Update failed"))

        val useCase = UpdateTransactionUseCase(repository)
        val result = useCase(transaction)

        assertTrue(result.isFailure)
    }

    @Test
    fun `SearchTransactionsUseCase returns matching results`() = runTest {
        val transactions = listOf(
            Transaction(
                description = "Groceries",
                amount = Money.fromCents(5000),
                type = TransactionType.Expense,
                accountId = Id.generate(),
                date = LocalDate.now()
            )
        )
        coEvery { repository.search("groceries", 20) } returns Result.success(transactions)

        val useCase = SearchTransactionsUseCase(repository)
        val result = useCase(SearchTransactionsUseCase.SearchParams("groceries"))

        assertTrue(result.isSuccess)
        assertEquals(1, result.valueOrNull?.size)
    }
}
