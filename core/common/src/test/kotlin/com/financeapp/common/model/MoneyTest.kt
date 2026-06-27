package com.financeapp.common.model

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.math.BigDecimal

class MoneyTest {

    @Test
    fun `fromCents creates Money correctly`() {
        val money = Money.fromCents(10050)
        assertEquals(10050, money.cents)
    }

    @Test
    fun `fromDecimal creates Money from BigDecimal`() {
        val money = Money.fromDecimal(BigDecimal("100.50"))
        assertEquals(10050, money.cents)
    }

    @Test
    fun `fromDouble creates Money from double`() {
        val money = Money.fromDouble(100.50)
        assertEquals(10050, money.cents)
    }

    @Test
    fun `fromString creates Money from string`() {
        val money = Money.fromString("100.50")
        assertEquals(10050, money.cents)
    }

    @Test
    fun `fromMajorUnits creates Money correctly`() {
        val money = Money.fromMajorUnits(100, 50)
        assertEquals(10050, money.cents)
    }

    @Test
    fun `zero constant represents zero cents`() {
        assertEquals(0L, Money.ZERO.cents)
        assertTrue(Money.ZERO.isZero())
    }

    @Test
    fun `plus adds two Money values`() {
        val a = Money.fromCents(1000)
        val b = Money.fromCents(2000)
        assertEquals(Money.fromCents(3000), a.plus(b))
    }

    @Test
    fun `minus subtracts two Money values`() {
        val a = Money.fromCents(3000)
        val b = Money.fromCents(1000)
        assertEquals(Money.fromCents(2000), a.minus(b))
    }

    @Test
    fun `times multiplies Money by integer`() {
        val money = Money.fromCents(1000)
        assertEquals(Money.fromCents(3000), money.times(3))
    }

    @Test
    fun `dividedBy divides Money by integer`() {
        val money = Money.fromCents(1000)
        assertEquals(Money.fromCents(333), money.dividedBy(3))
    }

    @Test
    fun `abs returns absolute value`() {
        val negative = Money.fromCents(-500)
        val positive = Money.fromCents(500)
        assertEquals(Money.fromCents(500), negative.abs())
        assertEquals(Money.fromCents(500), positive.abs())
    }

    @Test
    fun `isPositive checks if money is positive`() {
        assertTrue(Money.fromCents(1).isPositive())
        assertFalse(Money.fromCents(0).isPositive())
        assertFalse(Money.fromCents(-1).isPositive())
    }

    @Test
    fun `isNegative checks if money is negative`() {
        assertFalse(Money.fromCents(0).isNegative())
        assertTrue(Money.fromCents(-1).isNegative())
    }

    @Test
    fun `compareTo compares Money correctly`() {
        assertTrue(Money.fromCents(100) > Money.fromCents(50))
        assertTrue(Money.fromCents(50) < Money.fromCents(100))
        assertEquals(0, Money.fromCents(100).compareTo(Money.fromCents(100)))
    }

    @Test
    fun `toString formats correctly`() {
        assertEquals("100.50", Money.fromCents(10050).toString())
        assertEquals("-100.50", Money.fromCents(-10050).toString())
        assertEquals("0.00", Money.ZERO.toString())
    }

    @Test
    fun `negate flips sign`() {
        assertEquals(Money.fromCents(-100), Money.fromCents(100).negate())
        assertEquals(Money.fromCents(100), Money.fromCents(-100).negate())
    }

    @Test
    fun `asDecimal returns BigDecimal`() {
        assertEquals(BigDecimal("100.50"), Money.fromCents(10050).asDecimal)
    }

    @Test
    fun `majorUnits returns whole units`() {
        assertEquals(100L, Money.fromCents(10050).majorUnits)
    }

    @Test
    fun `minorUnits returns fractional part in cents`() {
        assertEquals(50, Money.fromCents(10050).minorUnits)
    }

    @Test
    fun `ExchangeRate converts Money correctly`() {
        val rate = ExchangeRate("USD", "BRL", BigDecimal("5.00"))
        val dollars = Money.fromCents(10000)
        val reais = rate.convert(dollars)
        assertEquals(Money.fromCents(50000), reais)
    }
}
