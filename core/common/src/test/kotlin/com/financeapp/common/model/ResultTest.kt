package com.financeapp.common.model

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class ResultTest {

    @Test
    fun `success creates Success result`() {
        val result = Result.success(42)
        assertTrue(result.isSuccess)
        assertFalse(result.isFailure)
        assertEquals(42, result.valueOrNull)
    }

    @Test
    fun `failure creates Failure result`() {
        val error = AppError.validation("Invalid input")
        val result = Result.failure<Int>(error)
        assertFalse(result.isSuccess)
        assertTrue(result.isFailure)
        assertEquals(error, result.errorOrNull)
    }

    @Test
    fun `map transforms success value`() {
        val result = Result.success(21).map { it * 2 }
        assertEquals(42, result.valueOrNull)
    }

    @Test
    fun `map passes through failure`() {
        val error = AppError.validation("error")
        val result = Result.failure<Int>(error).map { it * 2 }
        assertEquals(error, result.errorOrNull)
    }

    @Test
    fun `flatMap chains success results`() {
        val result = Result.success(21).flatMap { Result.success(it * 2) }
        assertEquals(42, result.valueOrNull)
    }

    @Test
    fun `flatMap short-circuits on failure`() {
        val error = AppError.validation("error")
        val result = Result.success(21).flatMap { Result.failure<Int>(error) }
        assertEquals(error, result.errorOrNull)
    }

    @Test
    fun `fold processes success`() {
        val result = Result.success("ok")
        val output = result.fold(
            onSuccess = { "value: $it" },
            onFailure = { "error: ${it.message}" }
        )
        assertEquals("value: ok", output)
    }

    @Test
    fun `fold processes failure`() {
        val result = Result.failure<String>(AppError.validation("bad"))
        val output = result.fold(
            onSuccess = { "value: $it" },
            onFailure = { "error: ${it.message}" }
        )
        assertEquals("error: bad", output)
    }

    @Test
    fun `valueOrNull returns null for failure`() {
        val result = Result.failure<Int>(AppError.validation("error"))
        assertNull(result.valueOrNull)
    }

    @Test
    fun `errorOrNull returns null for success`() {
        val result = Result.success(42)
        assertNull(result.errorOrNull)
    }

    @Test
    fun `AppError companion creates correct error types`() {
        assertTrue(AppError.database("db error") is AppError.DatabaseError)
        assertTrue(AppError.network("net error") is AppError.NetworkError)
        assertTrue(AppError.notFound("User", "123") is AppError.NotFoundError)
        assertTrue(AppError.validation("Invalid") is AppError.ValidationError)
        assertTrue(AppError.conflict("conflict") is AppError.ConflictError)
        assertTrue(AppError.unauthorized() is AppError.UnauthorizedError)
        assertTrue(AppError.encryption("enc error") is AppError.EncryptionError)
        assertTrue(AppError.biometric("bio error") is AppError.BiometricError)
        assertTrue(AppError.sync("sync error") is AppError.SyncError)
        assertTrue(AppError.unknown() is AppError.UnknownError)
    }
}
