package com.financeapp.data.repository

import com.financeapp.common.model.Result
import com.financeapp.data.local.UserPreferences
import com.financeapp.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class SettingsRepositoryImpl(
    private val userPreferences: UserPreferences
) : SettingsRepository {

    override val settings: Flow<SettingsRepository.AppSettings> = userPreferences.defaultCurrency.map { currency ->
        SettingsRepository.AppSettings(defaultCurrency = currency)
    }

    override suspend fun getSettings(): Result<SettingsRepository.AppSettings> {
        return try {
            val currency = userPreferences.defaultCurrency.first()
            Result.success(SettingsRepository.AppSettings(defaultCurrency = currency))
        } catch (e: Exception) {
            Result.failure(com.financeapp.common.model.AppError.database("Failed to get settings", e))
        }
    }

    override suspend fun updateSettings(settings: SettingsRepository.AppSettings): Result<Unit> {
        return try {
            userPreferences.saveDefaultCurrency(settings.defaultCurrency)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(com.financeapp.common.model.AppError.database("Failed to update settings", e))
        }
    }

    override suspend fun resetToDefaults(): Result<Unit> {
        return try {
            userPreferences.saveDefaultCurrency("BRL")
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(com.financeapp.common.model.AppError.database("Failed to reset settings", e))
        }
    }

    override suspend fun exportData(format: SettingsRepository.AppSettings.ExportFormat): Result<ByteArray> {
        return Result.failure(com.financeapp.common.model.AppError.database("Export not implemented", null))
    }

    override suspend fun importData(data: ByteArray, format: SettingsRepository.AppSettings.ExportFormat): Result<Unit> {
        return Result.failure(com.financeapp.common.model.AppError.database("Import not implemented", null))
    }

    override suspend fun clearAllData(): Result<Unit> {
        return try {
            userPreferences.saveDefaultCurrency("BRL")
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(com.financeapp.common.model.AppError.database("Failed to clear data", e))
        }
    }
}
