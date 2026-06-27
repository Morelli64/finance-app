package com.financeapp.feature.auth

import androidx.compose.runtime.Composable

@Composable
fun PinVerifyScreen(onVerified: () -> Unit) {
    AuthScreen(onAuthenticated = onVerified)
}
