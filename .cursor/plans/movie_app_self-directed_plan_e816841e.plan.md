---
name: Movie App Self-Directed Plan
overview: "A phased learning and implementation plan so you can build the Movie App on your own: set up the API and dependencies, then implement data layer, MVVM/MVI, list screen, navigation and details, search, and finally pagination, Hilt, and offline-first."
todos: []
isProject: false
---

# Movie App – Self-directed learning and implementation plan

You have a **Kotlin Multiplatform** project with **Compose Multiplatform** and an Android app in `composeApp`. The UI lives in [composeApp/src/androidMain/kotlin/com/google/vivek/App.kt](composeApp/src/androidMain/kotlin/com/google/vivek/App.kt) and [MainActivity.kt](composeApp/src/androidMain/kotlin/com/google/vivek/MainActivity.kt). Material 3 and ViewModel Compose are already in [composeApp/build.gradle.kts](composeApp/build.gradle.kts); you will add Retrofit, Coil, and Navigation and implement the app in clear phases so you can learn by doing.

---

## How to use this plan

- **Order:** Do phases in sequence. Each phase has a “Learn first” and “Implement” part.
- **Learn first:** Use the linked docs and concepts before coding so you understand why things are done.
- **Implement:** Build the feature yourself; use the checklist to verify. Prefer official Android/Kotlin docs over random tutorials.
- **Stuck:** Re-read the relevant doc section, check the API response shape (e.g. with Postman or browser), then retry. Avoid copying full solutions.

---

## Phase 0: Choose API and add dependencies

**Learn first**

- TMDB: [API overview](https://developer.themoviedb.org/docs) and [getting started](https://developer.themoviedb.org/docs/getting-started). You need a free API key and base URL `https://api.themoviedb.org/3/`. Image base URL for posters: `https://image.tmdb.org/t/p/w500`.
- OMDb: [API](https://www.omdbapi.com/) (free key, different JSON shape). Pick **one** API and stick to it for the whole app.

**Implement**

1. Get an API key (TMDB or OMDb) and keep it out of version control (e.g. `BuildConfig` or local `gradle.properties`).
2. In [gradle/libs.versions.toml](gradle/libs.versions.toml): add version catalogs for **Retrofit** (including converter-gson), **Coil**, **Navigation Compose** (androidx), and **OkHttp** (for logging interceptor, optional).
3. In [composeApp/build.gradle.kts](composeApp/build.gradle.kts): add these to `androidMain.dependencies` (and `buildFeatures { buildConfig = true }` if you use `BuildConfig` for the API key). Do **not** add Hilt yet.

**Checklist:** Project builds; you can add a temporary `Retrofit.create()` in code and see it compile.

---

## Phase 1: Data layer (models, API, Retrofit)

**Learn first**

- [Retrofit](https://square.github.io/retrofit/): interface with `@GET`, `@Query`; how `Call` or suspend functions work.
- JSON parsing: [Gson](https://github.com/google/gson) with `@SerializedName` for fields that differ from JSON (e.g. `poster_path` → `posterPath`).
- Kotlin data classes for API responses (e.g. `Movie`, `MovieListResponse`).

**Implement**

1. Define **data classes** that match your API’s JSON (e.g. TMDB: `results` array, `id`, `title`, `poster_path`, `release_date`, `vote_average`, `overview`, `original_language`). Use one “list response” model and one “movie” model used in list and detail.
2. Create a **Retrofit interface** (e.g. `MoviesApi`): one method for “popular/now playing” list, one for “movie by id” if your API supports it. Use suspend functions and return the data classes.
3. Create a **Retrofit instance**: `Retrofit.Builder()`, base URL, `GsonConverterFactory`, optional `HttpLoggingInterceptor`. Provide it via a simple factory or object for now (no DI).
4. **Optional:** Write a small unit test or `@Preview` that calls the API and prints the result to confirm parsing and network work.

**Checklist:** You can call the API from app code and get a list of movies and one movie by ID (if applicable) without UI.

---

## Phase 2: MVVM / MVI and ViewModel

**Learn first**

- [ViewModel](https://developer.android.com/topic/architecture/components/viewmodel): survives configuration changes; use `viewModel()` in Compose.
- [StateFlow](https://kotlinlang.org/docs/flow.html) and [State in Compose](https://developer.android.com/jetpack/compose/state): `ViewModel` exposes `StateFlow<UiState>`; Composable collects with `collectAsState()`.
- One-way data flow: UI sends events (e.g. “Load”, “Search”, “Open detail”); ViewModel updates state; UI only renders state.

**Implement**

1. Define a **UiState** (e.g. sealed class or data class) for the list screen: `Loading`, `Success(movies)`, `Error(message)`. Same idea for detail screen and search.
2. Create **MovieListViewModel**:
  - `private val _state = MutableStateFlow<ListUiState>(Loading)`  
  - `val state: StateFlow<ListUiState> = _state.asStateFlow()`  
  - `init { loadMovies() }`  
  - `loadMovies()`: launch a coroutine, call your Retrofit API, emit `Success` or `Error`. Use `viewModelScope`.
3. In Compose: get the ViewModel with `viewModel()`, collect `viewModel.state.collectAsState()`, and render based on state (loading indicator, list, or error message). Don’t fetch in the Composable.
4. Repeat the pattern for **detail** (e.g. `MovieDetailViewModel` with `DetailUiState`) and later for **search** (e.g. `SearchUiState` with query + results).

**Checklist:** List screen shows loading, then list or error, and survives rotation without re-fetching from scratch.

---

## Phase 3: Movie list screen (Compose + Coil)

**Learn first**

- [Compose lists](https://developer.android.com/jetpack/compose/lists): `LazyColumn`, `items()` or `items(movies) { }`.
- [Coil](https://coil-kt.github.io/coil/): `AsyncImage` with `ImageRequest` and placeholder/error; use Coil’s Compose dependency.
- [Material 3](https://mvnrepository.com/artifact/androidx.compose.material3/material3) components: `Card`, `Text`, `CircularProgressIndicator`; typography and color from `MaterialTheme`.

**Implement**

1. **List item:** One Composable that takes a `Movie` and shows poster (Coil `AsyncImage` with TMDB/OMDb image URL), title, release date, rating. Use `Card` or `Row` with a clear hierarchy.
2. **List screen:** Use `LazyColumn`; for each item use your list-item Composable. Handle **Loading** (e.g. `CircularProgressIndicator`), **Error** (e.g. `Text` + retry button that calls ViewModel), **Success** (list of items). Clicking an item will navigate in Phase 4.
3. **Image URLs:** Build full URL from API (e.g. TMDB: `"https://image.tmdb.org/t/p/w500" + posterPath`). Handle null or empty poster with a placeholder.

**Checklist:** List shows poster, title, release date, rating; loading and error states work; no crashes on missing image.

---

## Phase 4: Navigation and movie detail screen

**Learn first**

- [Navigation Compose](https://developer.android.com/jetpack/compose/navigation): `NavHost`, `NavController`, `composable()` routes, `navigate(route)` and back stack.
- Passing arguments: [documentation](https://developer.android.com/jetpack/compose/navigation#passing_data) (e.g. movie ID in route or type-safe navigation if you add the dependency).

**Implement**

1. Define **routes** (e.g. `"list"`, `"detail/{movieId}"`). Create `NavHost` in `App.kt` (or a dedicated Composable) with `list` as start destination.
2. **List screen:** On item click, call `navController.navigate("detail/${movie.id}")` (or equivalent). You need to pass `NavController` into your list Composable or get it from a higher level.
3. **Detail screen:** New Composable and `MovieDetailViewModel`. In ViewModel, get `movieId` from the route (e.g. from `SavedStateHandle`), fetch movie by ID (or from list cache if you prefer), expose `DetailUiState` (Loading / Success / Error).
4. Detail UI: large poster (Coil), title, overview, release date, rating, language. Reuse the same state pattern (loading, error, success).

**Checklist:** Tapping a movie opens detail; back returns to list; detail shows all required fields and handles loading/error.

---

## Phase 5: Search

**Learn first**

- Search endpoint of your API (e.g. TMDB “Search movies” with `query`).
- [Compose state for text input](https://developer.android.com/jetpack/compose/state#state-in-compose): `TextField` with `value` and `onValueChange`; optional debouncing so you don’t call API on every keystroke.

**Implement**

1. In **ViewModel** (or a dedicated SearchViewModel): add a search method that takes a query string and calls the search API; expose search results in state (e.g. `SearchUiState`: idle, loading, empty, success list).
2. **UI:** Add a search bar (e.g. at top of list screen or as a separate search screen). On submit or after debounced input, call ViewModel search. Show results in the same list style; if query is not empty and results are empty, show **empty state** (“No results for …”).
3. Decide: same screen as “popular list” with a search bar, or separate “Search” tab/destination. Both are fine; keep navigation consistent.

**Checklist:** Typing (or submitting) a query shows loading then results or empty state; list and detail still work.

---

## Phase 6: Next steps (after core is solid)

- **Pagination:** Learn [paging](https://developer.android.com/topic/architecture/components/paging) or “load more” (e.g. TMDB `page` parameter). Add “next page” in ViewModel and append to list; trigger load when user scrolls near the end (`LazyListState`).
- **Hilt:** [Dependency injection with Hilt](https://developer.android.com/training/dependency-injection/hilt-android). Move Retrofit/API and ViewModels to Hilt modules and `@Inject`; then add ViewModel injection.
- **Offline first:** [Room](https://developer.android.com/training/data-storage/room) + caching strategy: save list/detail in DB, show cache first, refresh from API and update DB. Optionally use [Offline-first with Flow](https://developer.android.com/codelabs/android-room-with-a-view-kotlin) pattern.

---

## Suggested folder structure (inside `composeApp/src/androidMain/kotlin/com/google/vivek/`)

Keep it flat at first; split when it gets crowded:

- `data/` – `Movie`, `MovieListResponse`, `MoviesApi`, `RetrofitModule` or factory
- `ui/list/` – list screen Composable, list item, `MovieListViewModel`
- `ui/detail/` – detail screen Composable, `MovieDetailViewModel`
- `ui/search/` – search bar and search state handling (or reuse list screen)
- `ui/navigation/` – routes, `AppNavigation` (NavHost)
- `App.kt`, `MainActivity.kt` – set content and NavHost

---

## High-level flow (reference)

```mermaid
flowchart LR
  subgraph ui [UI Layer]
    ListScreen[ListScreen]
    DetailScreen[DetailScreen]
    Search[Search bar / results]
  end
  subgraph vm [ViewModels]
    ListVM[MovieListViewModel]
    DetailVM[MovieDetailViewModel]
  end
  subgraph data [Data Layer]
    Api[MoviesApi]
    Retrofit[Retrofit]
  end
  ListScreen --> ListVM
  DetailScreen --> DetailVM
  Search --> ListVM
  ListVM --> Api
  DetailVM --> Api
  Api --> Retrofit
```



---

## Summary


| Phase | Focus               | Outcome                                            |
| ----- | ------------------- | -------------------------------------------------- |
| 0     | API + dependencies  | Retrofit, Coil, Navigation in the project          |
| 1     | Data layer          | Data classes, API interface, working network calls |
| 2     | MVVM/MVI            | ViewModels, StateFlow, UI state and events         |
| 3     | List screen         | LazyColumn, Coil, loading/error                    |
| 4     | Navigation + detail | NavHost, detail screen, ViewModel with ID          |
| 5     | Search              | Search API, empty state, optional debounce         |
| 6     | Next                | Pagination, Hilt, offline-first                    |


Work through phases in order, use “Learn first” before coding, and rely on official Android and Kotlin docs. That will give you a solid, self-built Movie App and a deep understanding of each part.