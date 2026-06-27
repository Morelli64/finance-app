package com.financeapp.common.model

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class IdTest {

    @Test
    fun `generate creates unique IDs`() {
        val id1 = Id.generate<String>()
        val id2 = Id.generate<String>()
        assertNotEquals(id1, id2)
    }

    @Test
    fun `fromString creates Id from string`() {
        val id = Id.fromString<String>("test-id")
        assertEquals("test-id", id.value)
    }

    @Test
    fun `toString returns value`() {
        val id = Id.fromString<String>("my-id")
        assertEquals("my-id", id.toString())
    }

    @Test
    fun `generated ID is UUID format`() {
        val id = Id.generate<String>()
        assertTrue(id.value.matches(Regex("^[0-9a-f-]+$")))
    }

    @Test
    fun `Id with type parameter maintains type safety`() {
        val userId = Id.generate<Int>()
        val transactionId = Id.generate<String>()
        assertNotEquals(userId, transactionId)
    }
}
