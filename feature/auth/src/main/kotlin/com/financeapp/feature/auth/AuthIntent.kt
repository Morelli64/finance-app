package com.financeapp.feature.auth

sealed interface AuthIntent {
    data object Initialize : AuthIntent
    data object AuthenticateWithBiometric : AuthIntent
    data class EnterPin(val pin: String) : AuthIntent
    data class SetupPin(val pin: String) : AuthIntent
    data class ConfirmPin(val pin: String) : AuthIntent
    data object UsePinFallback : AuthIntent
    data object Lock : AuthIntent
    data object Unlock : AuthIntent
    data object Retry : AuthIntent
    data object UseEmailLogin : AuthIntent
    data class SetEmail(val email: String) : AuthIntent
    data class SetPassword(val password: String) : AuthIntent
    data class SetConfirmPassword(val password: String) : AuthIntent
    data object SubmitEmailLogin : AuthIntent
    data object SkipEmail : AuthIntent
}
