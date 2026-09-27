---
name: android-engineering-rules
description: "Production Android/Kotlin rulebook — Clean Architecture, MVI, SOLID, naming conventions (file/class prefixes & suffixes, injection naming), complexity limits, Compose, coroutines, performance, security, testing. Use when writing, reviewing, or refactoring Android/Kotlin code."
---

# Android Engineering Rules

Apply these rules to any Android/Kotlin work: writing new code, reviewing a diff, refactoring, or answering an architecture question. Target stack: Kotlin 2.x, Jetpack Compose, Coroutines/Flow, Hilt, Room. Context: long-lived, banking-grade apps.

**Severity tags:** **MUST** blocks a PR · **SHOULD** is the default choice · **AVOID** is a known anti-pattern.

## How to apply

| Mode | Behavior |
|---|---|
| Writing code | Follow the rules silently. Don't narrate them. Produce code that already complies. |
| Reviewing code | Report violations as `[MUST] file:line — rule — concrete failure`. Order by severity. No praise padding. |
| Answering a question | Lead with the rule, then one or two sentences of justification. Tables over prose, code over description. |
| Rule conflict | Correctness > security > readability > performance, unless a measurement proves the performance cost is user-visible. |

Never optimize without a measurement. Never abstract without a third duplication.

---

## 1. Clean Architecture

**Dependency rule (MUST):** source dependencies point inward. `Presentation → Domain ← Data`.

| Layer | Contains | MUST NOT contain |
|---|---|---|
| Domain | Entities, value objects, UseCases, repository **interfaces**, domain errors | `android.*`, Retrofit, Room, DTOs, `Context` |
| Data | Repository impls, data sources, DTOs, entities, mappers, cache policy | UI models, ViewModels, business rules |
| Presentation | ViewModels, `UiState`, UI models, composables, navigation | Direct API/DB calls, DTOs, business rules |

- **MUST** keep domain a pure JVM/KMP module (no Android plugin).
- **MUST** use separate models per layer: `Dto` → `Domain` → `UiModel`. No DTO leaks past the repository.
- **MUST** place mappers at the boundary as extension functions owned by the outer layer.
- **SHOULD** make the repository the single source of truth; UI observes Room, network refreshes it.
- **SHOULD** write UseCases only when they combine repos, hold business rules, are reused, or carry an audit trail. **AVOID** pass-through UseCases.
- **AVOID** god repositories. Split by aggregate, not by screen.
- Module shape: `:app`, `:core:{domain,data,ui,testing}`, `:feature:x:{api,impl}`. A feature `impl` never depends on another feature `impl`.

## 2. SOLID

| Principle | Rule | Violation signal |
|---|---|---|
| **SRP** | One reason to change per class | Names like `Manager`/`Helper`/`Util`; >5–7 constructor deps; heavy test setup |
| **OCP** | Extend by adding types, not editing stable code | A `when` chain that grows with every new payment type, product, or state → strategy + DI multibinding. Exhaustive `when` over a *closed* sealed set is fine and preferred |
| **LSP** | Subtype substitutable without surprises | Override throws `UnsupportedOperationException`; override skips `super`; fake behaves unlike the real impl (write contract tests for both) |
| **ISP** | No dependency on unused methods | Read-only screen depending on a repo with write/delete/export. Split into role interfaces; `fun interface` for single-method roles |
| **DIP** | Depend on abstractions, both directions | ViewModel building Retrofit; hidden deps. **MUST** inject `Clock`, dispatchers, UUID and randomness. Declare interfaces in the consumer's module |

## 3. Supporting principles

- **KISS / YAGNI**: simplest design meeting today's requirements; no `BaseRepository<T, ID>` "for later".
- **DRY** removes duplicated *knowledge*, not duplicated text. **Rule of Three**: abstract on the third occurrence.
- **Law of Demeter**: `state.account.owner.address.city` in UI → expose `ownerCity` on the UI model.
- **Composition over inheritance**: no `BaseFragment` → `BaseMvvmFragment` chains. Use delegation.
- **Tell, don't ask**: `account.canTransfer(amount)`, not balance/flag checks in the ViewModel.
- **CQS**: a function changes state or returns data, not both.
- **Fail fast**: `require`/`check` in value-object constructors.
- **Immutability by default**: `val`, `List`, `data class` + `copy()`. Mutable collections in UI state are a bug.
- **Least surprise**: `getX()` never does I/O — name it `fetchX()`/`loadX()`.

## 4. Complexity limits

| Metric | Target | Hard limit |
|---|---|---|
| Cyclomatic complexity / function | ≤ 7 | 15 |
| Cognitive complexity / function | ≤ 10 | 15 |
| Function length | ≤ 30 lines | 60 |
| Nesting depth | ≤ 3 | 4 |
| Parameters | ≤ 4 | 6 (composables 8) |
| Class length | ≤ 300 lines | 600 |
| Constructor dependencies | ≤ 5 | 7 |
| Public functions / class | ≤ 10 | 15 |

**Reduction techniques:** guard clauses / early return; lookup maps or polymorphism instead of growing `when` chains; named predicates for compound booleans; parameter objects; state machines instead of boolean flags; pipelines instead of mutable loops; one level of abstraction per function.

**Model states, not booleans (MUST):**

```kotlin
sealed interface TxUiState {
    data object Loading : TxUiState
    data object Empty : TxUiState
    data class Content(val items: ImmutableList<TxUi>, val isRefreshing: Boolean) : TxUiState
    data class Error(val error: UiError, val canRetry: Boolean) : TxUiState
}
```

**Algorithmic complexity.** Frame budget: 16.6 ms @ 60 Hz, 8.3 ms @ 120 Hz.

| Trap | Fix |
|---|---|
| `find {}` inside a loop → O(n²) | `associateBy { it.id }` then lookup → O(n) |
| `list + item` / `str += x` in a loop → O(n²) | `buildList {}` / `buildString {}` |
| `contains` on a `List` in a loop | Use a `Set`/`Map` |
| Sorting/filtering per recomposition | Do it in the ViewModel or data layer |
| Room query without index | `@Index` on `WHERE`/`JOIN`/`ORDER BY` columns |

Keep O(n log n)+ work off the main thread for n > ~1000.

## 5. Kotlin

- **MUST** represent money as `Long` minor units or `BigDecimal` — never `Double`/`Float`.
- **MUST NOT** use `!!`; use `requireNotNull(x) { "reason" }` or a real null path.
- **MUST** keep `when` over sealed types exhaustive as an expression.
- **SHOULD** use `@JvmInline value class` for IDs and typed primitives (`AccountId`, `Iban`), with invariants enforced in `init`.
- **SHOULD** prefer `sealed interface` over `sealed class`; `internal` by default; `explicitApi()` in library modules.
- **SHOULD** use `kotlinx.serialization` over Gson, and `kotlinx.collections.immutable` for UI state lists.
- **AVOID** `lateinit` outside DI/framework injection, nested scope functions, and extensions that hide I/O.

## 6. Coroutines & Flow

- **MUST NOT** use `GlobalScope`; inject an `@ApplicationScope CoroutineScope` with `SupervisorJob` for app-lifetime work.
- **MUST** inject dispatchers; suspend functions are main-safe (the callee switches).
- **MUST** rethrow `CancellationException` — `runCatching` and `catch (e: Exception)` swallow it:

```kotlin
suspend inline fun <T> safeCall(block: () -> T): Result<T> = try {
    Result.success(block())
} catch (e: CancellationException) { throw e } catch (e: Exception) { Result.failure(e) }
```

- **MUST** collect lifecycle-aware in UI (`collectAsStateWithLifecycle()` / `repeatOnLifecycle`).
- **MUST** keep mutable flows private and mutate with `update { }` (atomic), never `value = value.copy(...)`.
- **SHOULD** expose screen state via `stateIn(scope, WhileSubscribed(5_000), initial)`.
- **SHOULD** use `supervisorScope` for independent children, `ensureActive()`/`yield()` in long loops.
- **SHOULD** map search/typeahead through `debounce` + `distinctUntilChanged` + `flatMapLatest`; use `conflate`/`collectLatest` for backpressure.
- One-off events: prefer consumable state; otherwise `Channel(BUFFERED).receiveAsFlow()` (a `SharedFlow` can drop events).
- **AVOID** `runBlocking` in production, `async` without `await`, and manual `Thread`/`Executor` creation.

## 7. State management (UDF)

> These rules describe the house style, the `udf` flavor. The `reducer`, `effect`, `orbit` and
> `molecule` flavors break them on purpose as teaching variants; that code lives only in their own
> `src/<flavor>` source sets. New feature work follows `udf`.

- **MUST** have one immutable `UiState` per screen and one entry point `fun onIntent(intent: <Screen>UiIntent)`.
- **MUST** update state inline in the ViewModel (`_uiState.update { }`); no reducer class, no effect channel. One-off messages live in `UiState` (`userMessage`) and are cleared by a `UserMessageShown` intent.
- **SHOULD** let the UI navigate directly through callbacks; navigation is not an intent unless business logic decides it.
- **MUST** keep business logic out of composables and fragments.
- **MUST** persist critical input in `SavedStateHandle` / `rememberSaveable` to survive process death.

## 8. Jetpack Compose

| Rule | Level |
|---|---|
| Stateful `Screen(vm)` wrapper → stateless `Content(state, onAction, modifier)` | MUST |
| `modifier: Modifier = Modifier` as first optional param, applied to the root | MUST |
| `collectAsStateWithLifecycle()` over `collectAsState()` | MUST |
| `key` **and** `contentType` on lazy list items | MUST |
| ViewModels only at screen level, never in leaf components | MUST |
| Side effects only in `LaunchedEffect`/`DisposableEffect` with correct keys | MUST |
| No sorting/mapping/formatting inside composition | MUST |
| Edge-to-edge + insets, predictive back, adaptive large-screen layouts | MUST |
| Semantics: content descriptions, roles, 48dp touch targets, RTL, font scaling | MUST |
| Defer fast-changing reads into lambda modifiers (`offset {}`, `graphicsLayer {}`, `drawBehind {}`) | SHOULD |
| `derivedStateOf` when output changes less often than input | SHOULD |
| Stable/immutable UI models + a stability config file for third-party types | SHOULD |
| **AVOID** backwards writes, `SubcomposeLayout`/`BoxWithConstraints` in list items, nested same-direction scrolling | AVOID |

Strong skipping is default with the Kotlin 2.x Compose compiler — manual `remember` of every lambda is no longer needed.

## 9. Data layer, DI, errors

**Data**
- **MUST** be offline-first: UI observes Room, network refresh writes to Room.
- **MUST** write explicit Room migrations + migration tests. Never `fallbackToDestructiveMigration()` in production.
- **MUST** use `@Transaction` for multi-table writes, `@Index` on filter/sort/FK columns, no `allowMainThreadQueries()`.
- **SHOULD** use one shared `OkHttpClient`, explicit timeouts, HTTP cache, Paging 3 for long lists, WorkManager for deferrable work, DataStore instead of `SharedPreferences`.
- **AVOID** returning `Response<T>` or DTOs from repositories.

**DI (Hilt)**
- **MUST** use constructor injection; field injection only for framework classes.
- **MUST** use the narrowest correct scope; `@Binds` over `@Provides` for interface bindings.
- **SHOULD** use `Lazy<T>`/`Provider<T>` for expensive deps and qualifiers for dispatchers/clients.
- **AVOID** injecting `Context` into domain classes or Activity context into longer-lived objects.

**Errors**
- **MUST** model expected failures as sealed domain errors; map infra exceptions in data, UI text in presentation (string resources, never `e.message`).
- **MUST NOT** swallow exceptions silently.
- **SHOULD** carry actionability (`canRetry`, limits) in the error type.

## 10. Performance

**Measure first (MUST).** Release/`profileable` build, mid-range device, before-and-after numbers. Tools: Macrobenchmark (startup/scroll), Microbenchmark (hot functions), Perfetto, Studio Profiler, Layout Inspector recomposition counts, JankStats, LeakCanary + StrictMode (debug only), Android Vitals.

Targets: cold start < 500 ms mid-range; frame ≤ 16.6 ms (8.3 ms @ 120 Hz); user-perceived ANR < 0.2%, crash < 0.5% (Play flags ~0.47% / ~1.09% — verify current thresholds in Play Console).

**Startup**
- **MUST** ship Baseline + Startup Profiles; no disk/network/heavy work in `Application.onCreate`; defer analytics/remote-config/chat SDK init until after the first frame; use the SplashScreen API.
- **SHOULD** report TTFD (`reportFullyDrawn()` / `ReportDrawnWhen`), control library auto-init via App Startup, inject heavy deps as `Lazy<T>`, render cached Room data first.

**Main thread / ANR** — zero I/O on main (StrictMode enforces in debug); DataStore instead of `SharedPreferences` (`apply()` flushes on `onStop` → ANR); short `onReceive` (`goAsync()`/WorkManager); treat binder and `ContentResolver` calls as I/O; no `runBlocking` reachable from main.

**Memory** — no `Activity`/`View`/`Context` held in ViewModels or singletons; null out view bindings in `onDestroyView`; symmetric listener registration; sized image loading via Coil/Glide; no allocations in `onDraw`/animation loops; `SparseArray`/`ArrayMap` for small primitive-keyed maps; react to `onTrimMemory`; **AVOID** `largeHeap`.

**Views/RecyclerView** — `ListAdapter` + `DiffUtil` with stable IDs, never `notifyDataSetChanged()`; no heavy work in `onBindViewHolder`; flatten hierarchies; `setHasFixedSize(true)`; shared `RecycledViewPool` for nested lists; **AVOID** `wrap_content` RecyclerView inside `NestedScrollView`.

**Network/DB** — parallelize independent calls with `async` in `coroutineScope`; paginate; cache with `ETag`/`Cache-Control`; batch analytics; project only needed columns; check query plans.

**Battery/size** — WorkManager with constraints, no untimed wake locks, push over polling, lifecycle-scoped sensor/BLE/location; App Bundle, R8 full mode + `isShrinkResources`, limited locales, vector/WebP assets, targeted keep rules, 16 KB native page-size support.

**Micro-optimizations only in measured hot paths:** `inline` lambdas, cached `Regex`/formatters, `Sequence` for long chains, primitive arrays, `lazy(NONE)` for single-thread properties, no `kotlin-reflect`.

**CI gates:** nightly Macrobenchmarks on a physical device; alert on cold-start P50 +10% or frame P90 +15%; regenerate Baseline Profiles per release; track APK/AAB size.

## 11. Security (fintech)

- **MUST** keep keys in Android Keystore (StrongBox when available); no tokens in plain `SharedPreferences`.
- **MUST** pin certificates with backup pins and a rotation plan; `cleartextTrafficPermitted=false`.
- **MUST** bind `BiometricPrompt` to a `CryptoObject` for sensitive actions.
- **MUST** set `FLAG_SECURE` on balance/card/OTP screens.
- **MUST** verify Play Integrity **server-side**; client checks are signals only.
- **MUST** keep PII/tokens out of logs, analytics and crash reports; strip `Log.*` in release.
- **MUST** set `android:exported` explicitly and validate deep-link/intent inputs; disable backup of sensitive data.
- **SHOULD** use Credential Manager (passkeys), enforce session timeout, clear sensitive memory on background, and audit against OWASP MASVS.

## 12. Testing

| Layer | Share | Tools |
|---|---|---|
| Unit (domain, ViewModel, mappers, reducers) | ~70% | JUnit, `runTest`, Turbine, **fakes over mocks** |
| Integration (Room, network, repo) | ~20% | in-memory Room, MockWebServer, Hilt testing |
| UI / E2E | ~10% | Compose test rule, Roborazzi/Paparazzi, Macrobenchmark |

- **MUST** use `runTest` with injected test dispatchers; AAA structure; behaviour-named tests.
- **MUST** cover every mapper, reducer branch and Room migration.
- **SHOULD** enforce architecture with Konsist tests ("domain imports no `android.*`").
- **SHOULD** treat coverage as a signal: domain ≥ 90%, presentation ≥ 70%. Don't chase 100%.

## 13. Review checklist

- [ ] Dependencies point inward; no DTO leak; correct module
- [ ] One reason to change per new class; abstractions injected (incl. `Clock`, dispatchers)
- [ ] No function over cyclomatic/cognitive 15, 60 lines, nesting 4
- [ ] Impossible states unrepresentable; no boolean-flag state
- [ ] No `!!`, `GlobalScope`, `runBlocking`, swallowed `CancellationException`; money is not `Double`
- [ ] Lazy lists keyed; no work in composition; lifecycle-aware collection; state survives process death
- [ ] Accessibility: descriptions, touch targets, font scale, RTL
- [ ] No new main-thread I/O; nothing heavy added to startup path
- [ ] Indexes for new queries; batched writes; parallel independent calls
- [ ] No PII in logs; new components have explicit `exported`
- [ ] Tests for new logic; benchmark or trace attached for performance-sensitive changes
- [ ] Every new file, class, function, injected dependency and resource follows §15 naming

## 14. Detekt thresholds

```yaml
complexity:
  CyclomaticComplexMethod: { active: true, threshold: 15, ignoreSimpleWhenEntries: true }
  CognitiveComplexMethod:  { active: true, threshold: 15 }
  LongMethod:              { active: true, threshold: 60 }
  LongParameterList:       { active: true, functionThreshold: 6, constructorThreshold: 7, ignoreDefaultParameters: true, ignoreAnnotated: ['Composable'] }
  NestedBlockDepth:        { active: true, threshold: 4 }
  LargeClass:              { active: true, threshold: 600 }
  TooManyFunctions:        { active: true, thresholdInClasses: 15, ignorePrivate: true }
potential-bugs:
  UnsafeCallOnNullableType: { active: true }
coroutines:
  GlobalCoroutineUsage: { active: true }
  InjectDispatcher:     { active: true }
exceptions:
  SwallowedException:      { active: true }
  TooGenericExceptionCaught: { active: true }
```

Use a detekt baseline to freeze legacy debt while blocking new debt, and add `io.nlopez.compose.rules:detekt` for the Compose rules above.

## 15. Naming conventions

Names are the architecture's table of contents: a reader must know a type's **layer and role from its name alone**. When a project already has an established convention, follow it; otherwise these rules are the default. Treat a violation as **MUST** in review.

### 15.1 Files & packages

- **MUST** name a file after its single top-level public type (`PostsViewModel.kt`). One public class/interface per file.
- **MUST** name a file holding several related top-level declarations after its role: `ProductsContract.kt` (`UiState` + `UiIntent`), `PostDtoMapper.kt` (mapping extensions for `PostDto`), `NotesScreen.kt` (screen + its private components + previews).
- **MUST** package by **feature first, then layer**: `<root>.feature.<feature>.{domain,data,presentation,di}`; shared code under `<root>.core.<concern>`. Packages are lowercase, singular-or-plural matching the feature noun, no underscores added by you.
- Sub-packages inside a layer by role: `domain/{model,repository,usecase,error}`, `data/{remote,local,repository,mapper}`, `presentation/{model,component}`.

### 15.2 Type prefixes & suffixes by layer

| Layer | Role | Pattern | Example | AVOID |
|---|---|---|---|---|
| Domain | Model / entity | plain noun | `Post`, `Note` | `PostModel`, `PostDomain`, `PostData` |
| Domain | Value object / id | noun + kind | `NoteId`, `Iban`, `Amount` | raw `String`/`Long` ids |
| Domain | Repository contract | `<Noun>Repository` | `PostsRepository` | `IPostsRepository`, `PostsRepo` |
| Domain | Use case | `<Verb><Noun>UseCase` with `operator fun invoke` | `GetPostsUseCase`, `ObserveNotesUseCase`, `AddNoteUseCase` | `PostsUseCase`, `PostsInteractor`, `execute()` |
| Domain | Error | `<Noun>Error` sealed | `DataError`, `NoteValidationError` | `PostsException` for expected failures |
| Data | Network DTO | `<Noun>Dto` / `<Verb><Noun>Request` / `<Noun>Response` | `PostDto`, `CreateNoteRequest` | reusing DTOs as domain models |
| Data | Retrofit service | `<Noun>ApiService` | `PostsApiService` | `PostsApi`, `Service`, `RetrofitClient` |
| Data | Room entity / DAO / DB | `<Noun>Entity` / `<Noun>Dao` / `<App>Database` | `NoteEntity`, `NoteDao`, `AppDatabase` | `NoteTable`, `NotesDb` |
| Data | Data source | `<Noun>RemoteDataSource` / `<Noun>LocalDataSource` | `PostsRemoteDataSource` | `PostsSource` |
| Data | Repository impl | `<Noun>RepositoryImpl` (or a strategy prefix: `OfflineFirst<Noun>Repository`) | `PostsRepositoryImpl` | `PostsRepositoryImplementation`, `PostsRepo2` |
| Data | Mapper | extension functions `toDomain()`, `toEntity()`, `toDto()` in `<Source>Mapper.kt` | `fun PostDto.toDomain(): Post` | `PostMapper` classes with one method, `convert()` |
| Presentation | ViewModel | `<Screen>ViewModel` | `PostsViewModel` | `PostsVM`, `PostsPresenter` |
| Presentation | UI state | `<Screen>UiState` | `ProductsUiState` | `ProductsState`, `ProductsViewState` mixed in one codebase |
| Presentation | UI intent | `<Screen>UiIntent` sealed; members name **what the user did** (`RetryClicked`, `RefreshPulled`, `RemoveClicked`) | `ProductsUiIntent.RetryClicked` | `ProductsIntent`, `ProductsUiIntent.LoadData`, `DoRetry` |
| Presentation | Contract file | `<Screen>Contract.kt` holding `<Screen>UiState` + `<Screen>UiIntent` | `ProductsContract.kt` | `Effect` channels, `Reducer` classes (not used in this project) |
| Presentation | UI model | `<Noun>UiModel` | `PostUiModel` | passing domain models with formatting needs straight to UI |
| Presentation | Composables | stateful `<Screen>Screen(viewModel)`, stateless `<Screen>Content(state, onIntent, modifier)`, leaf `<Noun>Item` / `<Noun>Card`, preview `<Composable>Preview` (private) | `PostsScreen`, `PostsContent`, `PostItem` | `PostsView`, `PostsUI`, public previews |
| Presentation | Navigation route | `<Screen>Route` (`@Serializable` object/data class) | `PostsRoute` | string routes `"posts/{id}"` scattered in code |
| DI | Module | `<Concern>Module` (`NetworkModule`, `DatabaseModule`, `PostsModule`) | `NotesModule` | `AppModule` holding everything |
| DI | Bindings | `@Binds abstract fun bind<Contract>(impl)`, `@Provides fun provide<Type>()` | `bindPostsRepository`, `providePostsApiService` | `getRepo()`, `repo()` |
| DI | Qualifier | `@<Purpose><Type>` annotation class | `@IoDispatcher`, `@DefaultDispatcher`, `@AuthOkHttpClient` | `@Named("io")` strings |
| Any | Interfaces | no `I` prefix; implementations carry the qualifier | `TimeProvider` / `SystemTimeProvider` | `ITimeProvider` / `TimeProviderImpl` when a descriptive name exists |

- **AVOID** `Manager`, `Helper`, `Util(s)`, `Handler`, `Processor`, `Base` in new names — they signal an SRP violation. Name the single responsibility instead (`DateFormatter`, `SessionRefresher`).
- **AVOID** abbreviations except universal ones (`Id`, `Url`, `Api`, `Dto`, `Ui`, `Db` in `DbModule` is fine only if already used): `Repo`, `Mgr`, `Vm`, `Btn`, `Ctx` are banned.
- Acronyms are camel-cased as words: `UrlProvider`, `HttpClient`, `IbanValidator` — not `URLProvider`.

### 15.3 Functions & properties

| Kind | Pattern | Example |
|---|---|---|
| One-shot read (suspend) | `get<Noun>()` for cheap/local, `fetch<Noun>()` for network | `fetchPosts()` |
| Stream | `observe<Noun>()` returning `Flow` | `observeNotes(): Flow<List<Note>>` |
| Command | verb + noun | `addNote()`, `deleteNote(id)` |
| Boolean | `is` / `has` / `can` / `should` prefix | `isRefreshing`, `canRetry` |
| Backing property | `_state` private mutable, `state` public read-only | `private val _state = MutableStateFlow(...)` |
| Intent entry point | exactly one: `fun onIntent(intent: <Screen>UiIntent)` | — |
| Event lambdas in composables | `on<Event>` | `onIntent`, `onRetryClick` |
| Constants | `UPPER_SNAKE_CASE` in `companion object` or top-level `private const val` | `private const val MAX_TITLE_LENGTH = 80` |

### 15.4 Injection naming (MUST)

Name every injected dependency **after its type in lowerCamelCase**, dropping only a feature/module prefix that every type in that feature carries (e.g. `SimplePay`). Never a short verb, abbreviation or role name that drops the rest of the type.

```kotlin
// GOOD
class PostsViewModel @Inject constructor(
    private val getPostsUseCase: GetPostsUseCase,
) : ViewModel()

class PostsRepositoryImpl @Inject constructor(
    private val postsApiService: PostsApiService,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : PostsRepository

class SimplePayViewModel @Inject constructor(
    private val loadAccountsUseCase: SimplePayLoadAccountsUseCase, // feature prefix "SimplePay" dropped
    private val repository: SimplePayRepository,                    // feature prefix dropped
)

// BAD
class PostsViewModel @Inject constructor(
    private val getPosts: GetPostsUseCase,   // verb only
    private val repo: PostsRepository,       // abbreviation
    private val useCase: AddNoteUseCase,     // role only
    private val api: PostsApiService,        // drops the type
    private val dispatcher: CoroutineDispatcher, // unqualified, ambiguous
)
```

- Only qualified dispatchers/clients keep their qualifier name: `@IoDispatcher ioDispatcher`, `@AuthOkHttpClient authOkHttpClient`.
- Use cases are invoked as functions: `getPostsUseCase()`, never `getPostsUseCase.execute()` / `.invoke()`.
- When renaming, update named-argument call sites, DI modules and tests in the same change.

### 15.5 Resources & tests

- Resources are `snake_case` with a feature prefix: `posts_title`, `notes_error_title_blank`, `common_retry`. Drawables by kind: `ic_`, `img_`, `bg_`. Never reuse a string across features just because the text matches today.
- Test class = `<Sut>Test` in the same package as the SUT; fakes `Fake<Contract>`; test-data builders `a<Model>()` / `an<Model>()`; rules `MainDispatcherRule`. See the `android-unit-testing` skill.

---

*Rule of thumb: optimize for the next engineer who reads the code. In a banking app, that engineer may be an auditor.*