package com.financeapp.domain.model

import com.financeapp.common.model.Id
import com.financeapp.common.model.Money
import kotlinx.datetime.Clock
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import java.math.BigDecimal
import kotlinx.serialization.Serializable

@Serializable
data class Goal(
    val id: Id<Goal> = Id.generate(),
    val name: String,
    val description: String = "",
    val targetAmount: Money,
    val currentAmount: Money = Money.ZERO,
    val targetDate: LocalDate?,
    val accountId: Id<Account>?,
    val type: GoalType,
    val icon: String = "savings",
    val color: Int = 0xFF9C27B0.toInt(),
    val isActive: Boolean = true,
    val isCompleted: Boolean = false,
    val completedAt: LocalDateTime? = null,
    val createdAt: LocalDateTime = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()),
    val updatedAt: LocalDateTime = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
) {
    enum class GoalType {
        SAVINGS, DEBT_PAYOFF, EMERGENCY_FUND, PURCHASE, INVESTMENT, CUSTOM
    }

    val progressPercentage: Double
        get() = if (targetAmount.isZero()) 0.0 else (currentAmount.asDecimal / targetAmount.asDecimal * BigDecimal.valueOf(100)).toDouble()

    val remainingAmount: Money
        get() = targetAmount.minus(currentAmount)

    val isOnTrack: Boolean
        get() = targetDate == null || Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date <= targetDate!!

    val daysRemaining: Long?
        get() = targetDate?.let {
            val today = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date
            java.time.temporal.ChronoUnit.DAYS.between(
                java.time.LocalDate.of(today.year, today.monthNumber, today.dayOfMonth),
                java.time.LocalDate.of(it.year, it.monthNumber, it.dayOfMonth)
            )
        }

    val projectedCompletionDate: LocalDate?
        get() = if (currentAmount.isPositive() && targetDate != null) {
            val todayDate = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date
            val jToday = java.time.LocalDate.of(todayDate.year, todayDate.monthNumber, todayDate.dayOfMonth)
            val createdAtDate = createdAt.date
            val jCreatedAt = java.time.LocalDate.of(createdAtDate.year, createdAtDate.monthNumber, createdAtDate.dayOfMonth)
            val daysElapsed = java.time.temporal.ChronoUnit.DAYS.between(jCreatedAt, jToday)
            if (daysElapsed > 0) {
                val dailyRate = currentAmount.asDecimal / BigDecimal.valueOf(daysElapsed)
                if (dailyRate > BigDecimal.ZERO) {
                    val remainingDays = (remainingAmount.asDecimal / dailyRate).toLong()
                    val jProjected = jToday.plusDays(remainingDays)
                    LocalDate(jProjected.year, jProjected.monthValue, jProjected.dayOfMonth)
                } else null
            } else null
        } else null
}

@Serializable
data class GoalContribution(
    val id: Id<GoalContribution> = Id.generate(),
    val goalId: Id<Goal>,
    val amount: Money,
    val date: LocalDate = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date,
    val note: String = "",
    val transactionId: Id<Transaction>? = null,
    val createdAt: LocalDateTime = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
)

@Serializable
data class GoalProjection(
    val goal: Goal,
    val currentTrajectory: ProjectionScenario,
    val optimisticScenario: ProjectionScenario,
    val pessimisticScenario: ProjectionScenario,
    val recommendedMonthlyContribution: Money
) {
    @Serializable
    data class ProjectionScenario(
        val name: String,
        val projectedCompletionDate: LocalDate?,
        val monthlyContribution: Money,
        val confidence: Double
    )
}