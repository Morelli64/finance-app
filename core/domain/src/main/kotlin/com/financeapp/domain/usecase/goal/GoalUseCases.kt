package com.financeapp.domain.usecase.goal

import com.financeapp.common.model.Id
import com.financeapp.common.model.Money
import com.financeapp.common.model.Result
import com.financeapp.domain.model.Goal
import com.financeapp.domain.model.GoalContribution
import com.financeapp.domain.model.GoalProjection
import com.financeapp.domain.repository.GoalRepository
import com.financeapp.domain.usecase.FlowUseCase
import com.financeapp.domain.usecase.UseCase
import kotlinx.coroutines.flow.Flow

class GetGoalsUseCase(
    private val repository: GoalRepository
) : FlowUseCase<GetGoalsUseCase.Params, List<Goal>>() {
    override operator fun invoke(params: Params): Flow<Result<List<Goal>>> {
        return repository.observeAll(params.includeInactive, params.includeCompleted)
    }

    data class Params(
        val includeInactive: Boolean = false,
        val includeCompleted: Boolean = false
    )
}

class GetGoalUseCase(
    private val repository: GoalRepository
) : UseCase<Id<Goal>, Goal?>() {
    override suspend operator fun invoke(id: Id<Goal>): Result<Goal?> {
        return repository.getById(id)
    }
}

class CreateGoalUseCase(
    private val repository: GoalRepository
) : UseCase<Goal, Goal>() {
    override suspend operator fun invoke(goal: Goal): Result<Goal> {
        return repository.insert(goal)
    }
}

class UpdateGoalUseCase(
    private val repository: GoalRepository
) : UseCase<Goal, Goal>() {
    override suspend operator fun invoke(goal: Goal): Result<Goal> {
        return repository.update(goal)
    }
}

class DeleteGoalUseCase(
    private val repository: GoalRepository
) : UseCase<Id<Goal>, Unit>() {
    override suspend operator fun invoke(id: Id<Goal>): Result<Unit> {
        return repository.delete(id)
    }
}

class AddGoalContributionUseCase(
    private val repository: GoalRepository
) : UseCase<AddGoalContributionUseCase.Params, GoalContribution>() {
    override suspend operator fun invoke(params: Params): Result<GoalContribution> {
        return repository.addContribution(params.contribution)
    }

    data class Params(val contribution: GoalContribution)
}

class GetGoalContributionsUseCase(
    private val repository: GoalRepository
) : FlowUseCase<Id<Goal>, List<GoalContribution>>() {
    override operator fun invoke(goalId: Id<Goal>): Flow<Result<List<GoalContribution>>> {
        return repository.observeContributions(goalId)
    }
}

class GetGoalProjectionUseCase(
    private val repository: GoalRepository
) : UseCase<Id<Goal>, GoalProjection>() {
    override suspend operator fun invoke(goalId: Id<Goal>): Result<GoalProjection> {
        return repository.getProjection(goalId)
    }
}

class UpdateGoalProgressUseCase(
    private val repository: GoalRepository
) : UseCase<UpdateGoalProgressUseCase.Params, Goal>() {
    override suspend operator fun invoke(params: Params): Result<Goal> {
        return repository.updateProgress(params.goalId, params.newAmount)
    }

    data class Params(
        val goalId: Id<Goal>,
        val newAmount: Money
    )
}