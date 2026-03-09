---
name: android-development
description: Build Android applications following Clean Architecture, Jetpack Compose, and Now in Android patterns. Use when creating or modifying Android apps, feature modules, Compose screens, ViewModels, repositories, Hilt DI, Room database, offline-first data layers, multi-module Gradle setup, or navigation. Triggers on requests for MVVM, Compose UI, Hilt, Room, Retrofit, or Android architecture guidance.
---

# Android Development

Production-quality Android apps using Clean Architecture, Jetpack Compose, Hilt, Room, and patterns from [Now in Android](https://github.com/android/nowinandroid).

## Core Principles

1. **Offline-first**: Local database (Room) as source of truth; sync with remote when needed.
2. **Unidirectional data flow**: Events flow down, data flows up (UDF).
3. **Reactive streams**: Expose data via Kotlin Flow (and StateFlow in ViewModels).
4. **Modular by feature**: Each feature is self-contained with clear API boundaries.
5. **Testable by design**: Prefer interfaces and test doubles; avoid heavy mocking.

## Architecture

```
┌─────────────────────────────────────────┐
│              UI Layer                    │
│  (Compose Screens + ViewModels)          │
├─────────────────────────────────────────┤
│           Domain Layer                   │
│  (Use Cases — optional, for reuse)       │
├─────────────────────────────────────────┤
│            Data Layer                    │
│  (Repositories + DataSources)            │
└─────────────────────────────────────────┘
```

## Module Types

```
app/                    # Application module
feature/
  ├── featurename/
  │   ├── api/          # Public navigation contracts
  │   └── impl/         # Internal implementation
core/
  ├── data/             # Repositories
  ├── database/         # Room DAOs & entities
  ├── network/          # Retrofit & API models
  ├── model/            # Domain models
  ├── ui/               # Reusable components
  ├── designsystem/     # Theme & design tokens
  └── testing/          # Test utilities
```

## Standard Patterns

### ViewModel (Hilt + StateFlow)

```kotlin
@HiltViewModel
class MyFeatureViewModel @Inject constructor(
    private val repository: MyRepository,
) : ViewModel() {
    val uiState: StateFlow<MyFeatureUiState> = repository
        .getData()
        .map { MyFeatureUiState.Success(it) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = MyFeatureUiState.Loading,
        )
}
```

### Screen (Route + Content)

```kotlin
@Composable
internal fun MyFeatureRoute(
    viewModel: MyFeatureViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    MyFeatureScreen(uiState = uiState)
}

@Composable
internal fun MyFeatureScreen(
    uiState: MyFeatureUiState,
    modifier: Modifier = Modifier,
) { /* Pure UI from uiState */ }
```

### Repository (interface + offline-first impl)

```kotlin
interface MyRepository {
    fun getData(): Flow<List<MyModel>>
}

internal class OfflineFirstMyRepository @Inject constructor(
    private val dao: MyDao,
    private val api: MyNetworkApi,
) : MyRepository {
    override fun getData(): Flow<List<MyModel>> =
        dao.getAll().map { it.toModel() }
}
```

## Technology Stack

| Concern   | Library / approach              |
|----------|----------------------------------|
| Language | Kotlin                           |
| UI       | Jetpack Compose                  |
| Architecture | MVVM with UDF                |
| DI       | Hilt                             |
| Database | Room                             |
| Network  | Retrofit + Kotlinx Serialization|
| Async    | Coroutines + Flow                |
| Testing  | JUnit, Turbine, Compose Testing  |
| Build    | Gradle + convention plugins      |

## Workflow

**New feature module**  
→ Create `feature/name/api` (navigation) and `feature/name/impl` (Screen, ViewModel, UiState).  
→ Follow [reference.md](reference.md) for Gradle and Hilt setup.

**New Compose screen**  
→ Add Route composable with `hiltViewModel()` and `collectAsStateWithLifecycle()`.  
→ Separate Screen composable that only receives UiState (previewable).

**New data source**  
→ Define Repository interface; implement with Room DAO (and optional remote sync).  
→ Expose `Flow<T>` from repository; map to UiState in ViewModel with `stateIn`.

## Additional Resources

- For Gradle convention plugins and version catalogs, see [reference.md](reference.md).
- [Android Architecture](https://developer.android.com/topic/architecture)
- [Now in Android](https://github.com/android/nowinandroid)
