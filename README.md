# FinanceApp

A production-ready personal finance management Android application built with Kotlin, Clean Architecture, and Jetpack Compose.

## Tech Stack

| Layer | Technology |
|-------|-----------|
| Language | Kotlin 2.0+ (K2 compiler) |
| Architecture | Clean Architecture + MVI |
| DI | Hilt |
| Async | Coroutines + Flow |
| Database | Room (SQLite) |
| UI | Jetpack Compose (Material3) |
| Navigation | Compose Navigation |
| Serialization | Kotlinx Serialization |
| Testing | JUnit5, MockK, Turbine, Compose UI Test |

## Architecture

```mermaid
graph TD
    subgraph Presentation
        UI[Compose UI] --> VM[ViewModel]
        VM --> UI
        VM --> UC[Use Cases]
    end

    subgraph Domain
        UC --> Repo[Repository Interfaces]
        UC --> Model[Domain Models]
    end

    subgraph Data
        RepoImpl[Repository Impl] --> Repo
        RepoImpl --> DAO[Room DAO]
        RepoImpl --> DataStore[DataStore]
        DAO --> DB[(Room DB)]
    end

    subgraph DI
        Hilt[Hilt Modules] --> RepoImpl
        Hilt --> VM
        Hilt --> DB
    end
```

## Data Flow

```mermaid
sequenceDiagram
    participant UI as Compose UI
    participant VM as ViewModel
    participant UC as UseCase
    participant Repo as Repository
    participant DB as Room DB

    UI->>VM: Intent (Action)
    VM->>UC: Execute UseCase
    UC->>Repo: Call Repository
    Repo->>DB: Query/Insert
    DB-->>Repo: Result
    Repo-->>UC: Result<T>
    UC-->>VM: Result<T>
    VM->>VM: Update StateFlow
    VM-->>UI: Render State
```

## Module Structure

```
finance-app/
├── app/                          # Main application module
├── build-logic/                  # Convention plugins
│   ├── convention/               # Custom convention plugins
│   └── precompiled/              # Precompiled script plugins
├── core/
│   ├── common/                   # Shared models (Id, Money, Result)
│   ├── data/                     # Data layer (Room, DAOs, Repositories)
│   └── domain/                   # Domain layer (Models, Use Cases, Repositories)
├── feature/
│   ├── auth/                     # Authentication (Biometric + PIN)
│   ├── account/                  # Account management
│   ├── budget/                   # Budget planning
│   ├── goal/                     # Savings goals
│   ├── report/                   # Reports & charts
│   ├── settings/                 # App settings
│   └── transaction/              # Transaction CRUD
└── gradle/
    └── libs.versions.toml        # Version catalog
```

## Architecture Decision Records (ADRs)

### ADR-001: Clean Architecture with MVI Pattern

**Context:** We need a scalable architecture that separates concerns and provides predictable state management.

**Decision:** Use Clean Architecture with MVI (Model-View-Intent) pattern. Each screen has:
- **State** (sealed interface): immutable UI state
- **Intent** (sealed interface): user actions
- **Effect** (sealed interface): one-shot side effects
- **ViewModel**: processes intents, updates state, emits effects

### ADR-002: Result\<T> Sealed Interface over Exceptions

**Context:** Error handling in Kotlin can use exceptions or sealed types.

**Decision:** Use `Result<T>` sealed interface (Success/Failure) instead of try-catch. This makes error paths explicit in function signatures and forces callers to handle both success and failure cases.

### ADR-003: Money Value Class with Long Cents

**Context:** Financial calculations require precision; Float/Double are unsuitable.

**Decision:** Use an inline `Money` value class backed by `Long` cents. All arithmetic uses integer math, avoiding floating-point precision issues. Conversion methods accept BigDecimal, Double, and String.

### ADR-004: Hilt for Dependency Injection

**Context:** DI framework choice for Android.

**Decision:** Use Hilt (Dagger wrapper) for its compile-time safety, Android lifecycle-aware scoping, and official AndroidX support. Koin was considered but Hilt's compile-time validation better suits a production app.

### ADR-005: kotlinx-datetime for Date/Time

**Context:** Date/time handling must be timezone-aware and multiplatform-compatible.

**Decision:** Use `kotlinx-datetime` instead of `java.time` or `ThreeTenBP`. Provides `Instant`, `LocalDate`, `LocalDateTime`, `TimeZone` with first-class Kotlin support and serialization.

### ADR-006: Offline-First with Room

**Context:** The app must work without network connectivity.

**Decision:** Room is the single source of truth. All data operations go through Room first. Sync operations run in the background via WorkManager when connectivity is available.

## Build Variants

| Variant | ApplicationId | Minification | Debuggable |
|---------|--------------|--------------|------------|
| debug | com.financeapp.debug | No | Yes |
| staging | com.financeapp.staging | Yes | Yes |
| release | com.financeapp | Yes (R8) | No |

## Testing Strategy

- **Unit Tests (>80% coverage):** Domain models, Use Cases, ViewModels, Repositories
- **Integration Tests:** Room DAOs, Repository implementations
- **UI Tests (Critical paths):** Auth flow, Transaction creation

## CI/CD Pipeline

```mermaid
graph LR
    A[Push/PR] --> B[Lint]
    B --> C[Detekt + Ktlint]
    C --> D[Unit Tests]
    D --> E[Build APK]
    E --> F[Instrumentation Tests]
```

## Getting Started

1. Clone the repository
2. Open in Android Studio Ladybug+
3. Sync Gradle
4. Run on emulator/device (min SDK 24)

```bash
./gradlew assembleDebug
./gradlew test
./gradlew lint
```

## License

MIT License
