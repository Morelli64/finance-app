package com.financeapp.feature.auth

sealed interface AuthEffect {
    data object NavigateToDashboard : AuthEffect
    data object NavigateToPinSetup : AuthEffect
    data object NavigateToPinVerify : AuthEffect
    data class ShowError(val message: String) : AuthEffect
    data class LaunchBiometricPrompt(val title: String, val subtitle: String) : AuthEffect
    data object AppLocked : AuthEffect
}
