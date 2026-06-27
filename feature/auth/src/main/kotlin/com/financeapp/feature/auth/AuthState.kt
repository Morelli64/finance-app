package com.financeapp.feature.auth

sealed interface AuthState {
    data object Loading : AuthState
    data object BiometricAvailable : AuthState
    data object PinRequired : AuthState
    data class PinEntry(val attemptsRemaining: Int = 5) : AuthState
    data class PinSetup(val step: PinSetupStep = PinSetupStep.CREATE) : AuthState
    data class EmailLogin(
        val isRegistration: Boolean = true,
        val deviceEmail: String = "",
        val email: String = "",
        val password: String = "",
        val confirmPassword: String = "",
        val error: String? = null
    ) : AuthState
    data object Authenticated : AuthState
    data object Locked : AuthState
    data class Error(val message: String) : AuthState
}

enum class PinSetupStep {
    CREATE, CONFIRM
}
