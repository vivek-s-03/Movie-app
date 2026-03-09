# Android Development — Reference

Supplementary details for the android-development skill.

## Feature Module Checklist

- [ ] Create `feature/name/api` (navigation routes) and `feature/name/impl` (Screen, ViewModel, UiState).
- [ ] ViewModel: `@HiltViewModel`, inject Repository; expose `StateFlow<UiState>` via `stateIn`.
- [ ] Screen: Route uses `hiltViewModel()` and `collectAsStateWithLifecycle()`; separate pure Screen composable for previews.
- [ ] Repository: Interface in appropriate layer; impl with Room (and optional Retrofit). Expose `Flow<T>`.
- [ ] Register Hilt modules and navigation in app.

## Gradle

- Use **version catalog** (`libs.versions.toml`) for dependency versions.
- Use **convention plugins** in `build-logic/` for consistent module configuration (e.g. `com.android.library`, Compose, Hilt, Room).
- Feature modules depend on `core/data`, `core/database`, `core/network`, `core/model` as needed; never the reverse.

## Optional Domain Layer

When logic is reused across features, introduce use cases:

```kotlin
class GetItemsUseCase @Inject constructor(
    private val repository: MyRepository,
) {
    operator fun invoke(): Flow<List<Item>> = repository.getData()
}
```

ViewModel then injects the use case instead of the repository. Keep use cases thin; avoid duplicating repository logic.

## UiState Conventions

- Use a **data class** for UiState (e.g. `data class MyFeatureUiState(val items: List<Item> = emptyList(), val isLoading: Boolean = false)`).
- Use **sealed classes** for one-shot events (navigation, snackbar) if the app uses an event stream from ViewModel; otherwise handle via callbacks from Screen.

## Testing

- **Repositories**: Test with in-memory Room DB or fakes implementing the interface.
- **ViewModels**: Use Turbine to collect Flow/StateFlow and assert state and timing.
- **Compose**: Use `composeUiTest` and `onNodeWithText`, `performClick`, etc.; avoid depending on ViewModel in composable tests by testing the pure Screen with fixed UiState.
