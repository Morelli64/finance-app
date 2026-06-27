package com.financeapp.common.model

sealed interface Result<out T> {
    data class Success<out T>(val value: T) : Result<T>

    data class Failure(val error: AppError) : Result<Nothing>

    companion object {
        fun <T> success(value: T): Result<T> = Success(value)
        fun <T> failure(error: AppError): Result<T> = Failure(error)
    }

    fun <R> map(transform: (T) -> R): Result<R> = when (this) {
        is Success -> Success(transform(value))
        is Failure -> this
    }

    fun <R> flatMap(transform: (T) -> Result<R>): Result<R> = when (this) {
        is Success -> transform(value)
        is Failure -> this
    }

    fun <R> fold(onSuccess: (T) -> R, onFailure: (AppError) -> R): R = when (this) {
        is Success -> onSuccess(value)
        is Failure -> onFailure(error)
    }

    val isSuccess: Boolean get() = this is Success
    val isFailure: Boolean get() = this is Failure

    val valueOrNull: T? get() = when (this) {
        is Success -> value
        is Failure -> null
    }

    val errorOrNull: AppError? get() = when (this) {
        is Success -> null
        is Failure -> error
    }
}

sealed class AppError(
    override val message: String,
    open val code: String
) : Exception(message) {

    data class ValidationError(
        override val message: String,
        override val code: String = "VALIDATION_ERROR",
        val fieldErrors: Map<String, List<String>> = emptyMap()
    ) : AppError(message, code)

    data class NotFoundError(
        override val message: String,
        override val code: String = "NOT_FOUND",
        val resourceType: String = "",
        val resourceId: String = ""
    ) : AppError(message, code)

    data class ConflictError(
        override val message: String,
        override val code: String = "CONFLICT"
    ) : AppError(message, code)

    data class UnauthorizedError(
        override val message: String = "Unauthorized",
        override val code: String = "UNAUTHORIZED"
    ) : AppError(message, code)

    data class DatabaseError(
        override val message: String,
        override val code: String = "DATABASE_ERROR"
    ) : AppError(message, code)

    data class NetworkError(
        override val message: String,
        override val code: String = "NETWORK_ERROR"
    ) : AppError(message, code)

    data class EncryptionError(
        override val message: String,
        override val code: String = "ENCRYPTION_ERROR"
    ) : AppError(message, code)

    data class BiometricError(
        override val message: String,
        override val code: String = "BIOMETRIC_ERROR"
    ) : AppError(message, code)

    data class SyncError(
        override val message: String,
        override val code: String = "SYNC_ERROR"
    ) : AppError(message, code)

    data class UnknownError(
        override val message: String = "Unknown error occurred",
        override val code: String = "UNKNOWN_ERROR"
    ) : AppError(message, code)

    companion object {
        fun validation(message: String, fieldErrors: Map<String, List<String>> = emptyMap()): ValidationError =
            ValidationError(message, fieldErrors = fieldErrors)

        fun notFound(resourceType: String, resourceId: String): NotFoundError =
            NotFoundError("$resourceType not found: $resourceId", resourceType = resourceType, resourceId = resourceId)

        fun conflict(message: String): ConflictError = ConflictError(message)

        fun unauthorized(): UnauthorizedError = UnauthorizedError()

        fun database(message: String, throwable: Throwable? = null): DatabaseError = DatabaseError(message)

        fun network(message: String, throwable: Throwable? = null): NetworkError = NetworkError(message)

        fun encryption(message: String, throwable: Throwable? = null): EncryptionError = EncryptionError(message)

        fun biometric(message: String, throwable: Throwable? = null): BiometricError = BiometricError(message)

        fun sync(message: String, throwable: Throwable? = null): SyncError = SyncError(message)

        fun unknown(message: String = "Unknown error", throwable: Throwable? = null): UnknownError = UnknownError(message)
    }
}
