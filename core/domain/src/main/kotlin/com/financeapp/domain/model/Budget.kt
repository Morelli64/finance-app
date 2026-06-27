package com.financeapp.domain.model

import com.financeapp.common.model.Id
import com.financeapp.common.model.Money
import kotlinx.datetime.Clock
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlinx.serialization.Serializable

@Serializable
data class Budget(
    val id: Id<Budget> = Id.generate(),
    val name: String,
    val categoryId: Id<Category>,
    val accountIds: Set<Id<Account>> = emptySet(),
    val amount: Money,
    val period: BudgetPeriod,
    val startDate: LocalDate,
    val endDate: LocalDate? = null,
    val rollover: Boolean = false,
    val alertThreshold: Double = 0.8,
    val alertEnabled: Boolean = true,
    val color: Int = 0xFF4CAF50.toInt(),
    val isActive: Boolean = true,
    val createdAt: LocalDateTime = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()),
    val updatedAt: LocalDateTime = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
) {
    enum class BudgetPeriod {
        WEEKLY, MONTHLY, QUARTERLY, YEARLY, CUSTOM
    }

    fun getPeriodKey(date: LocalDate = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date): String {
        return when (period) {
            BudgetPeriod.WEEKLY -> date.year.toString() + "-W" + "%02d".format((date.dayOfYear / 7) + 1)
            BudgetPeriod.MONTHLY -> "${date.year}-${date.monthNumber.toString().padStart(2, '0')}"
            BudgetPeriod.QUARTERLY -> "${date.year}-Q${(date.monthNumber - 1) / 3 + 1}"
            BudgetPeriod.YEARLY -> date.year.toString()
            BudgetPeriod.CUSTOM -> "${startDate}_${endDate ?: "open"}"
        }
    }

    fun isInPeriod(date: LocalDate): Boolean {
        return date >= startDate && (endDate == null || date <= endDate!!)
    }
}

@Serializable
data class BudgetExecution(
    val budgetId: Id<Budget>,
    val periodKey: String,
    val budgetedAmount: Money,
    val spentAmount: Money,
    val remainingAmount: Money,
    val percentageUsed: Double,
    val isOverBudget: Boolean,
    val isAlertTriggered: Boolean,
    val rolloverAmount: Money = Money.ZERO,
    val lastCalculatedAt: LocalDateTime = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
) {
    val status: BudgetStatus
        get() = when {
            isOverBudget -> BudgetStatus.OVER_BUDGET
            isAlertTriggered -> BudgetStatus.WARNING
            percentageUsed >= 1.0 -> BudgetStatus.AT_LIMIT
            percentageUsed >= 0.5 -> BudgetStatus.ON_TRACK
            else -> BudgetStatus.UNDER_BUDGET
        }

    enum class BudgetStatus {
        UNDER_BUDGET, ON_TRACK, AT_LIMIT, WARNING, OVER_BUDGET
    }
}

@Serializable
data class BudgetSummary(
    val totalBudgeted: Money,
    val totalSpent: Money,
    val totalRemaining: Money,
    val overallPercentage: Double,
    val byCategory: Map<Id<Category>, BudgetExecution>,
    val alerts: List<BudgetAlert>
)

@Serializable
data class BudgetAlert(
    val budgetId: Id<Budget>,
    val budgetName: String,
    val categoryName: String,
    val percentageUsed: Double,
    val message: String,
    val severity: AlertSeverity,
    val triggeredAt: LocalDateTime = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
) {
    enum class AlertSeverity {
        INFO, WARNING, CRITICAL
    }
}