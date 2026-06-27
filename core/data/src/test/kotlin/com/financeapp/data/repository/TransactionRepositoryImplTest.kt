package com.financeapp.data.repository

import com.financeapp.common.model.Id
import com.financeapp.common.model.Money
import com.financeapp.common.model.Result
import com.financeapp.data.local.dao.TransactionDao
import com.financeapp.data.local.entity.TransactionEntity
import com.financeapp.domain.model.Transaction
import com.financeapp.domain.model.TransactionFilter
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class TransactionRepositoryImplTest {

    private val dao: TransactionDao = mockk()
    private val repository = TransactionRepositoryImpl(dao)

    @Test
    fun `getById returns transaction when found`() = runTest {
        val entity = TransactionEntity(
            id = "test-id",
            description = "Test Transaction",
            amount = 1000,
            accountId = "account-1",
            date = LocalDate.now(),
            isExpense = true,
            isRecurring = false,
            isDeleted = false,
            createdAt = LocalDateTime.now(),
            updatedAt = LocalDateTime.now()
        )
        coEvery { dao.getById("test-id") } returns entity

        val result = repository.getById(Id.fromString("test-id"))

        assertTrue(result.isSuccess)
        assertEquals("Test Transaction", result.valueOrNull?.description)
    }

    @Test
    fun `getById returns null when not found`() = runTest {
        coEvery { dao.getById("non-existent") } returns null

        val result = repository.getById(Id.fromString("non-existent"))

        assertTrue(result.isSuccess)
        assertEquals(null, result.valueOrNull)
    }

    @Test
    fun `getById returns failure on exception`() = runTest {
        coEvery { dao.getById("error-id") } throws RuntimeException("DB error")

        val result = repository.getById(Id.fromString("error-id"))

        assertTrue(result.isFailure)
    }

    @Test
    fun `getAll returns transactions`() = runTest {
        val entities = listOf(
            TransactionEntity(
                id = "1", description = "First", amount = 500,
                accountId = "a1", date = LocalDate.now(),
                isExpense = true, isRecurring = false, isDeleted = false,
                createdAt = LocalDateTime.now(), updatedAt = LocalDateTime.now()
            ),
            TransactionEntity(
                id = "2", description = "Second", amount = 1000,
                accountId = "a2", date = LocalDate.now(),
                isExpense = false, isRecurring = false, isDeleted = false,
                createdAt = LocalDateTime.now(), updatedAt = LocalDateTime.now()
            )
        )
        coEvery { dao.getPaged(100, 0) } returns entities

        val result = repository.getAll(TransactionFilter())

        assertTrue(result.isSuccess)
        assertEquals(2, result.valueOrNull?.size)
    }

    @Test
    fun `insert persists transaction`() = runTest {
        val entity = TransactionEntity(
            id = "new-id", description = "New", amount = 2000,
            accountId = "a1", date = LocalDate.now(),
            isExpense = true, isRecurring = false, isDeleted = false,
            createdAt = LocalDateTime.now(), updatedAt = LocalDateTime.now()
        )
        coEvery { dao.insert(any()) } returns Unit

        val transaction = Transaction(
            description = "New",
            amount = Money.fromCents(2000),
            accountId = Id.fromString("a1"),
            date = LocalDate.now()
        )
        val result = repository.insert(transaction)

        assertTrue(result.isSuccess)
        coVerify { dao.insert(any()) }
    }

    @Test
    fun `observeAll emits flow of results`() = runTest {
        val entities = listOf(
            TransactionEntity(
                id = "1", description = "Flow Test", amount = 500,
                accountId = "a1", date = LocalDate.now(),
                isExpense = true, isRecurring = false, isDeleted = false,
                createdAt = LocalDateTime.now(), updatedAt = LocalDateTime.now()
            )
        )
        coEvery { dao.observeByDateRange(any(), any()) } returns flowOf(entities)

        val result = repository.observeAll(TransactionFilter()).first()

        assertTrue(result.isSuccess)
        assertEquals(1, result.valueOrNull?.size)
    }
}
