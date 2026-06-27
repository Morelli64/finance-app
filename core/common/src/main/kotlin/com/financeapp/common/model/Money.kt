package com.financeapp.common.model

import kotlinx.serialization.Contextual
import kotlinx.serialization.Serializable
import java.math.BigDecimal
import java.math.RoundingMode
import java.util.Currency
import java.util.Locale

@Serializable
@JvmInline
value class Money(
    val cents: Long
) : Comparable<Money> {

    companion object {
        val ZERO: Money = Money(0)
        private val SCALE = 2
        private val ROUNDING = RoundingMode.HALF_EVEN

        fun fromDecimal(value: BigDecimal, currency: Currency = Currency.getInstance(Locale.getDefault())): Money {
            val scaled = value.setScale(SCALE, ROUNDING)
            return Money(scaled.multiply(BigDecimal.valueOf(100)).toLong())
        }

        fun fromDouble(value: Double, currency: Currency = Currency.getInstance(Locale.getDefault())): Money {
            return fromDecimal(BigDecimal.valueOf(value), currency)
        }

        fun fromString(value: String, currency: Currency = Currency.getInstance(Locale.getDefault())): Money {
            return fromDecimal(BigDecimal(value), currency)
        }

        fun fromCents(cents: Long): Money = Money(cents)

        fun fromMajorUnits(major: Long, minor: Int = 0): Money {
            val sign = if (major < 0 || minor < 0) -1L else 1L
            return Money(sign * (kotlin.math.abs(major) * 100 + kotlin.math.abs(minor)))
        }
    }

    val asDecimal: BigDecimal
        get() = BigDecimal(cents).movePointLeft(2)

    val majorUnits: Long
        get() = cents / 100

    val minorUnits: Int
        get() = (cents % 100).toInt()

    fun plus(other: Money): Money = Money(cents + other.cents)

    fun minus(other: Money): Money = Money(cents - other.cents)

    fun times(multiplier: Int): Money = Money(cents * multiplier)

    fun times(multiplier: Double): Money = fromDecimal(asDecimal.multiply(BigDecimal.valueOf(multiplier)))

    fun times(multiplier: BigDecimal): Money = fromDecimal(asDecimal.multiply(multiplier))

    fun dividedBy(divisor: Int): Money = Money(cents / divisor)

    fun dividedBy(divisor: Double): Money = fromDecimal(asDecimal.divide(BigDecimal.valueOf(divisor), ROUNDING))

    fun dividedBy(divisor: BigDecimal): Money = fromDecimal(asDecimal.divide(divisor, ROUNDING))

    fun abs(): Money = Money(kotlin.math.abs(cents))

    fun isZero(): Boolean = cents == 0L

    fun isPositive(): Boolean = cents > 0L

    fun isNegative(): Boolean = cents < 0L

    fun negate(): Money = Money(-cents)

    override fun compareTo(other: Money): Int = cents.compareTo(other.cents)

    override fun toString(): String {
        val sign = if (cents < 0) "-" else ""
        val absCents = kotlin.math.abs(cents)
        val major = absCents / 100
        val minor = absCents % 100
        return "$sign$major.${"%02d".format(minor)}"
    }

    fun toFormattedString(currency: Currency = Currency.getInstance(Locale.getDefault()), locale: Locale = Locale.getDefault()): String {
        return java.text.NumberFormat.getCurrencyInstance(locale).run {
            this.currency = currency
            format(asDecimal)
        }
    }
}

@Serializable
data class ExchangeRate(
    val fromCurrency: String,
    val toCurrency: String,
    @Contextual val rate: BigDecimal,
    val timestamp: Long = System.currentTimeMillis()
) {
    fun convert(amount: Money): Money {
        return Money.fromDecimal(amount.asDecimal.multiply(rate))
    }
}
