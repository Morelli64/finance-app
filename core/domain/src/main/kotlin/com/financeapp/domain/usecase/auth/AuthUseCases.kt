package com.financeapp.domain.usecase.auth

import com.financeapp.common.model.Result
import com.financeapp.domain.repository.AuthRepository
import com.financeapp.domain.usecase.FlowUseCase
import com.financeapp.domain.usecase.UseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ObserveAuthStateUseCase(
    private val repository: AuthRepository
) : FlowUseCase<UseCase.NoParams, AuthRepository.AuthState>() {
    override operator fun invoke(params: UseCase.NoParams): Flow<Result<AuthRepository.AuthState>> {
        return repository.authState.map { Result.success(it) }
    }
}

class SetupBiometricUseCase(
    private val repository: AuthRepository
) : UseCase<UseCase.NoParams, Unit>() {
    override suspend operator fun invoke(params: UseCase.NoParams): Result<Unit> {
        return repository.setupBiometric()
    }
}

class DisableBiometricUseCase(
    private val repository: AuthRepository
) : UseCase<UseCase.NoParams, Unit>() {
    override suspend operator fun invoke(params: UseCase.NoParams): Result<Unit> {
        return repository.disableBiometric()
    }
}

class SetupPinUseCase(
    private val repository: AuthRepository
) : UseCase<SetupPinUseCase.Params, Unit>() {
    override suspend operator fun invoke(params: Params): Result<Unit> {
        return repository.setupPin(params.pin)
    }

    data class Params(val pin: String)
}

class ChangePinUseCase(
    private val repository: AuthRepository
) : UseCase<ChangePinUseCase.Params, Unit>() {
    override suspend operator fun invoke(params: Params): Result<Unit> {
        return repository.changePin(params.oldPin, params.newPin)
    }

    data class Params(val oldPin: String, val newPin: String)
}

class VerifyPinUseCase(
    private val repository: AuthRepository
) : UseCase<VerifyPinUseCase.Params, Boolean>() {
    override suspend operator fun invoke(params: Params): Result<Boolean> {
        return repository.verifyPin(params.pin)
    }

    data class Params(val pin: String)
}

class AuthenticateWithBiometricUseCase(
    private val repository: AuthRepository
) : UseCase<AuthenticateWithBiometricUseCase.Params, Boolean>() {
    override suspend operator fun invoke(params: Params): Result<Boolean> {
        return repository.authenticateWithBiometric(params.reason)
    }

    data class Params(val reason: String)
}

class LockAppUseCase(
    private val repository: AuthRepository
) : UseCase<UseCase.NoParams, Unit>() {
    override suspend operator fun invoke(params: UseCase.NoParams): Result<Unit> {
        return repository.lockApp()
    }
}

class UnlockAppUseCase(
    private val repository: AuthRepository
) : UseCase<UseCase.NoParams, Unit>() {
    override suspend operator fun invoke(params: UseCase.NoParams): Result<Unit> {
        return repository.unlockApp()
    }
}

class CheckBiometricAvailabilityUseCase(
    private val repository: AuthRepository
) : UseCase<UseCase.NoParams, Boolean>() {
    override suspend operator fun invoke(params: UseCase.NoParams): Result<Boolean> {
        return repository.isBiometricAvailable()
    }
}