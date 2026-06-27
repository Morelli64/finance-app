package com.financeapp.feature.auth

import androidx.compose.runtime.Composable

@Composable
fun PinSetupScreen(onComplete: () -> Unit) {
    AuthScreen(onAuthenticated = onComplete)
}
