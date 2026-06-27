package com.financeapp.feature.account

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.financeapp.domain.model.Account.AccountType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountCreateScreen(
    onSaved: () -> Unit,
    onBackClick: () -> Unit,
    accountId: String? = null,
    viewModel: AccountViewModel = hiltViewModel()
) {
    val formState by viewModel.formState.collectAsState()
    val formData by viewModel.formData.collectAsState()

    var typeExpanded by remember { mutableStateOf(false) }
    var currencyExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(accountId) {
        if (accountId != null) {
            viewModel.onIntent(AccountIntent.LoadAccount(accountId))
        }
    }

    LaunchedEffect(Unit) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is AccountEffect.AccountSaved -> onSaved()
                else -> {}
            }
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(if (accountId != null) "Editar Conta" else "Nova Conta") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Voltar")
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            OutlinedTextField(
                value = formData.name,
                onValueChange = { viewModel.onIntent(AccountIntent.SetName(it)) },
                label = { Text("Nome da conta") },
                isError = formData.errors.containsKey("name"),
                supportingText = formData.errors["name"]?.let { { Text(it) } },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            ExposedDropdownMenuBox(
                expanded = typeExpanded,
                onExpandedChange = { typeExpanded = it }
            ) {
                OutlinedTextField(
                    value = when (formData.type) {
                        AccountType.CHECKING -> "Conta Corrente"
                        AccountType.SAVINGS -> "Poupança"
                        AccountType.INVESTMENT -> "Investimento"
                        AccountType.CREDIT_CARD -> "Cartão de Crédito"
                        AccountType.CASH -> "Dinheiro"
                        AccountType.DIGITAL_WALLET -> "Carteira Digital"
                        AccountType.LOAN -> "Empréstimo"
                        AccountType.OTHER -> "Outro"
                    },
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Tipo") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = typeExpanded) },
                    modifier = Modifier.fillMaxWidth().menuAnchor()
                )
                ExposedDropdownMenu(
                    expanded = typeExpanded,
                    onDismissRequest = { typeExpanded = false }
                ) {
                    AccountType.entries.forEach { type ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    when (type) {
                                        AccountType.CHECKING -> "Conta Corrente"
                                        AccountType.SAVINGS -> "Poupança"
                                        AccountType.INVESTMENT -> "Investimento"
                                        AccountType.CREDIT_CARD -> "Cartão de Crédito"
                                        AccountType.CASH -> "Dinheiro"
                                        AccountType.DIGITAL_WALLET -> "Carteira Digital"
                                        AccountType.LOAN -> "Empréstimo"
                                        AccountType.OTHER -> "Outro"
                                    }
                                )
                            },
                            onClick = {
                                viewModel.onIntent(AccountIntent.SetType(type))
                                typeExpanded = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            ExposedDropdownMenuBox(
                expanded = currencyExpanded,
                onExpandedChange = { currencyExpanded = it }
            ) {
                OutlinedTextField(
                    value = formData.currency,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Moeda") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = currencyExpanded) },
                    modifier = Modifier.fillMaxWidth().menuAnchor()
                )
                ExposedDropdownMenu(
                    expanded = currencyExpanded,
                    onDismissRequest = { currencyExpanded = false }
                ) {
                    listOf("BRL", "USD", "EUR", "GBP", "ARS", "CAD", "JPY", "CHF", "AUD", "CNY").forEach { code ->
                        DropdownMenuItem(
                            text = { Text(code) },
                            onClick = {
                                viewModel.onIntent(AccountIntent.SetCurrency(code))
                                currencyExpanded = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = formData.initialBalance,
                onValueChange = { viewModel.onIntent(AccountIntent.SetInitialBalance(it)) },
                label = { Text("Saldo inicial") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = formData.institution,
                onValueChange = { viewModel.onIntent(AccountIntent.SetInstitution(it)) },
                label = { Text("Instituição (opcional)") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = formData.accountNumber,
                onValueChange = { viewModel.onIntent(AccountIntent.SetAccountNumber(it)) },
                label = { Text("Número da conta (opcional)") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = formData.agency,
                onValueChange = { viewModel.onIntent(AccountIntent.SetAgency(it)) },
                label = { Text("Agência (opcional)") },
                modifier = Modifier.fillMaxWidth()
            )

            if (formData.type == AccountType.CREDIT_CARD) {
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = formData.creditLimit,
                    onValueChange = { viewModel.onIntent(AccountIntent.SetCreditLimit(it)) },
                    label = { Text("Limite de crédito") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = formData.dueDay,
                    onValueChange = { viewModel.onIntent(AccountIntent.SetDueDay(it)) },
                    label = { Text("Dia de vencimento") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = formData.closingDay,
                    onValueChange = { viewModel.onIntent(AccountIntent.SetClosingDay(it)) },
                    label = { Text("Dia de fechamento") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = { viewModel.onIntent(AccountIntent.SaveAccount) },
                modifier = Modifier.fillMaxWidth(),
                enabled = formState !is AccountFormState.Saving
            ) {
                Text(if (formState is AccountFormState.Saving) "Salvando..." else "Salvar")
            }
        }
    }
}
