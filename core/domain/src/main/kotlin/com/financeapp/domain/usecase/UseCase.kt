package com.financeapp.domain.usecase

import com.financeapp.common.model.Result
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.runBlocking

abstract class UseCase<in Params, out ResultType> {
    abstract suspend operator fun invoke(params: Params): Result<ResultType>

    abstract class NoParams
}

abstract class FlowUseCase<in Params, out ResultType> {
    abstract operator fun invoke(params: Params): Flow<Result<ResultType>>

    abstract class NoParams
}

interface UseCaseHandler {
    fun <T> executeUseCase(useCase: suspend () -> Result<T>): Result<T>
}

class DefaultUseCaseHandler(private val scope: CoroutineScope) : UseCaseHandler {
    override fun <T> executeUseCase(useCase: suspend () -> Result<T>): Result<T> {
        return runBlocking { useCase() }
    }
}