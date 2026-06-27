# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Added
- Initial project structure with Clean Architecture + MVI
- Core domain models: Account, Budget, Category, Goal, Transaction
- Data layer with Room database, DAOs, entities, and mappers
- Repository pattern with `Result<T>` sealed interface
- `Money` inline value class with cents-based arithmetic
- `Id` type-safe value class with UUID generation
- `AppError` sealed class hierarchy for error handling
- Hilt dependency injection setup
- Material3 theme with light/dark/dynamic color support
- Compose Navigation graph with all screen routes
- Auth feature: Biometric + PIN authentication flow
- Transaction feature: List, create, detail screens
- Dashboard screen with summary cards and quick actions
- Budget, Account, Goal, Report, Settings screens
- Unit tests for Money, Result, Id, and use cases
- Detekt, Ktlint, and EditorConfig configuration
- GitHub Actions CI/CD pipeline
- Gradle version catalog with dependency management
- Convention plugins for Android app/library modules

### Security
- EncryptedSharedPreferences for sensitive data
- BiometricPrompt for authentication
- ProGuard/R8 rules for release builds
