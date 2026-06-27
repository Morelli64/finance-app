package com.financeapp.domain.usecase.settings

import com.financeapp.common.model.Result
import com.financeapp.domain.repository.SettingsRepository
import com.financeapp.domain.usecase.FlowUseCase
import com.financeapp.domain.usecase.UseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ObserveSettingsUseCase(
    private val repository: SettingsRepository
) : FlowUseCase<UseCase.NoParams, SettingsRepository.AppSettings>() {
    override operator fun invoke(params: UseCase.NoParams): Flow<Result<SettingsRepository.AppSettings>> {
        return repository.settings.map { Result.success(it) }
    }
}

class GetSettingsUseCase(
    private val repository: SettingsRepository
) : UseCase<UseCase.NoParams, SettingsRepository.AppSettings>() {
    override suspend operator fun invoke(params: UseCase.NoParams): Result<SettingsRepository.AppSettings> {
        return repository.getSettings()
    }
}

class UpdateSettingsUseCase(
    private val repository: SettingsRepository
) : UseCase<SettingsRepository.AppSettings, Unit>() {
    override suspend operator fun invoke(settings: SettingsRepository.AppSettings): Result<Unit> {
        return repository.updateSettings(settings)
    }
}

class ResetSettingsUseCase(
    private val repository: SettingsRepository
) : UseCase<UseCase.NoParams, Unit>() {
    override suspend operator fun invoke(params: UseCase.NoParams): Result<Unit> {
        return repository.resetToDefaults()
    }
}

class ExportDataUseCase(
    private val repository: SettingsRepository
) : UseCase<ExportDataUseCase.Params, ByteArray>() {
    override suspend operator fun invoke(params: Params): Result<ByteArray> {
        return repository.exportData(params.format)
    }

    data class Params(val format: SettingsRepository.AppSettings.ExportFormat)
}

class ImportDataUseCase(
    private val repository: SettingsRepository
) : UseCase<ImportDataUseCase.Params, Unit>() {
    override suspend operator fun invoke(params: Params): Result<Unit> {
        return repository.importData(params.data, params.format)
    }

    data class Params(
        val data: ByteArray,
        val format: SettingsRepository.AppSettings.ExportFormat
    )
}

class ClearAllDataUseCase(
    private val repository: SettingsRepository
) : UseCase<UseCase.NoParams, Unit>() {
    override suspend operator fun invoke(params: UseCase.NoParams): Result<Unit> {
        return repository.clearAllData()
    }
}