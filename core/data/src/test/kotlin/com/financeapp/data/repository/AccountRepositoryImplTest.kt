package com.financeapp.data.repository

import com.financeapp.common.model.Id
import com.financeapp.common.model.Money
import com.financeapp.common.model.Result
import com.financeapp.data.local.dao.AccountDao
import com.financeapp.data.local.entity.AccountEntity
import com.financeapp.domain.model.Account
import com.financeapp.domain.model.AccountType
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class AccountRepositoryImplTest {

    private val dao: AccountDao = mockk()
    private val repository = AccountRepositoryImpl(dao)

    @Test
    fun `getAll returns accounts list`() = runTest {
        val entities = listOf(
            AccountEntity(id = "1", name = "Checking", type = "CHECKING", balance = 100000),
            AccountEntity(id = "2", name = "Savings", type = "SAVINGS", balance = 500000)
        )
        coEvery { dao.getAll() } returns entities
        coEvery { dao.observeAll() } returns flowOf(entities)

        val result = repository.getAll()

        assertTrue(result.isSuccess)
        assertEquals(2, result.valueOrNull?.size)
    }

    @Test
    fun `getById returns account`() = runTest {
        val entity = AccountEntity(
            id = "acc-1", name = "My Account", type = "CHECKING",
            balance = 250000, currency = "BRL"
        )
        coEvery { dao.getById("acc-1") } returns entity

        val result = repository.getById(Id.fromString("acc-1"))

        assertTrue(result.isSuccess)
        assertEquals("My Account", result.valueOrNull?.name)
    }

    @Test
    fun `getById returns failure on exception`() = runTest {
        coEvery { dao.getById("bad-id") } throws RuntimeException("Error")

        val result = repository.getById(Id.fromString("bad-id"))

        assertTrue(result.isFailure)
    }
}
