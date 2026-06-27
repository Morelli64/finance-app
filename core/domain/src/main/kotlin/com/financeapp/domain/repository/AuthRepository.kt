package com.financeapp.domain.repository

import com.financeapp.common.model.Result
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    sealed interface AuthState {
        data class Authenticated(val userId: String, val biometricEnabled: Boolean, val pinSet: Boolean) : AuthState
        data class Unauthenticated(val requiresSetup: Boolean) : AuthState
        data class Locked(val reason: String, val retryAt: Long?) : AuthState
    }

    val authState: Flow<AuthState>

    suspend fun setupBiometric(): Result<Unit>
    suspend fun disableBiometric(): Result<Unit>
    suspend fun setupPin(pin: String): Result<Unit>
    suspend fun changePin(oldPin: String, newPin: String): Result<Unit>
    suspend fun verifyPin(pin: String): Result<Boolean>
    suspend fun authenticateWithBiometric(reason: String): Result<Boolean>
    suspend fun lockApp(): Result<Unit>
    suspend fun unlockApp(): Result<Unit>
    suspend fun isBiometricAvailable(): Result<Boolean>
    suspend fun getBiometricType(): Result<BiometricType>
}

enum class BiometricType {
    NONE, FINGERPRINT, FACE, IRIS
}