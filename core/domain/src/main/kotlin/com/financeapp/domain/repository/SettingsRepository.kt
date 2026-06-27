package com.financeapp.domain.repository

import com.financeapp.common.model.Result
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.TimeZone

interface SettingsRepository {
    @kotlinx.serialization.Serializable
    data class AppSettings(
        val defaultCurrency: String = "BRL",
        val defaultAccountId: String? = null,
        val theme: Theme = Theme.SYSTEM,
        val language: String = "pt",
        val firstDayOfWeek: Int = 1,
        val dateFormat: String = "dd/MM/yyyy",
        val numberFormat: String = "#,##0.00",
        val autoBackupEnabled: Boolean = true,
        val backupFrequency: BackupFrequency = BackupFrequency.DAILY,
        val backupDestination: BackupDestination = BackupDestination.LOCAL,
        val googleDriveAccount: String? = null,
        val notificationsEnabled: Boolean = true,
        val budgetAlertsEnabled: Boolean = true,
        val goalRemindersEnabled: Boolean = true,
        val transactionRemindersEnabled: Boolean = false,
        val lockTimeoutMinutes: Int = 5,
        val showBalancesOnLock: Boolean = false,
        val exportFormat: ExportFormat = ExportFormat.CSV,
        val timeZone: String = TimeZone.currentSystemDefault().id
    ) {
        enum class Theme { LIGHT, DARK, SYSTEM }
        enum class BackupFrequency { DAILY, WEEKLY, MONTHLY, MANUAL }
        enum class BackupDestination { LOCAL, GOOGLE_DRIVE, DROPBOX }
        enum class ExportFormat { CSV, PDF, EXCEL, JSON }
    }

    val settings: Flow<AppSettings>

    suspend fun getSettings(): Result<AppSettings>
    suspend fun updateSettings(settings: AppSettings): Result<Unit>
    suspend fun resetToDefaults(): Result<Unit>
    suspend fun exportData(format: AppSettings.ExportFormat): Result<ByteArray>
    suspend fun importData(data: ByteArray, format: AppSettings.ExportFormat): Result<Unit>
    suspend fun clearAllData(): Result<Unit>
}