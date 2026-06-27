package com.financeapp.feature.transaction

import androidx.compose.runtime.Composable

@Composable
fun TransactionEditScreen(
    transactionId: String,
    onSaved: () -> Unit,
    onBackClick: () -> Unit
) {
    TransactionCreateScreen(onSaved = onSaved, onBackClick = onBackClick, transactionId = transactionId)
}
