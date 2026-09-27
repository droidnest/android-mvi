# MVI style flavors — design

Date: 2026-09-27
Status: approved in conversation, awaiting written-spec review

## Goal

Turn androidmvi into a **learning showcase**: the same three screens (Products list, Product
detail, History) implemented in five MVI styles, one Android product flavor per style. A reader
switches build variant, or diffs two flavor source sets, and sees exactly what each style changes —
nothing else.

Success means:

- Five flavors build, install side by side, and behave identically on a device.
- Each flavor's presentation code and tests live only in that flavor's source sets.
- `diff -r src/<a> src/<b>` inside a feature `impl` module shows only style differences.
- The same test scenarios exist in every flavor, each written the way that style is naturally tested.

## Flavors

| Flavor     | State changes                                             | One-off messages               | Extra library              |
|------------|-----------------------------------------------------------|--------------------------------|----------------------------|
| `udf`      | `onIntent` → private functions → `_uiState.update { }`   | `userMessage` in state         | —                          |
| `reducer`  | `onIntent` → mutations → pure `reduce(state, mutation)`  | `userMessage` in state         | —                          |
| `effect`   | `onIntent` → `_uiState.update { }`                        | `Channel` of `UiEffect`        | —                          |
| `orbit`    | `intent { reduce { } }` in an `OrbitContainerHost`        | Orbit side effects             | orbit-mvi (viewmodel, compose, test) |
| `molecule` | `@Composable` presenter over local Compose state          | `userMessage` in state         | Molecule                   |

`udf` is the current code and the default flavor.

Navigation is a UI callback in every flavor; it is never an intent or an effect. Flavors differ
only in how state and one-off messages are produced.

## Build

- New convention plugin `androidmvi.android.mvi.flavors` (in `build-logic`) declares one flavor
  dimension `mvi` with `udf` (`isDefault = true`), `reducer`, `effect`, `orbit`, `molecule`.
  It works for both application and library extensions.
- Applied by `:app`, `:feature:products:impl`, `:feature:history:impl`. `:core:*` and
  `:feature:*:api` stay flavorless; a flavored consumer resolves a flavorless library without
  extra configuration.
- The plugin gives each non-default app flavor an `applicationIdSuffix` (`.reducer`, `.effect`,
  `.orbit`, `.molecule`), and `app/src/<flavor>/res/values/strings.xml` overrides `app_name`
  (`MVI · UDF`, `MVI · Reducer`, …), so all five install side by side and are told apart on the
  launcher.
- The flavor list is an enum in `build-logic`; each flavor is added to it in the step that
  implements it, so every variant that exists always compiles.
- Library versions go in `gradle/libs.versions.toml`; the latest stable orbit-mvi and Molecule
  releases are pinned at implementation time. Dependencies are flavor-scoped:
  `orbitImplementation(orbit-viewmodel, orbit-compose)`, `orbitTestImplementation(orbit-test)`,
  `moleculeImplementation(molecule-runtime)`. No other flavor gains a dependency.

## Source layout (each feature `impl` module)

```
src/main/          domain, data, mappers, UI models, nav graph,
                   shared state types, stateless *Content composables
src/test/          shared tests: data, domain, mappers (unchanged)
src/<flavor>/      *Contract.kt, *ViewModel.kt, stateful *Screen composable,
                   plus the flavor's own types (ProductsReducer.kt, presenters…)
src/test<Flavor>/  tests for that flavor's ViewModel / reducer / presenter
```

Every flavor uses the same class names and packages (`ProductsViewModel`, `ProductsScreen`,
`ProductDetailViewModel`, …) so the nav graphs in `src/main` resolve the flavor's screen without
change.

### Shared in `src/main`

- `ProductsContentState` (Loading / Empty / Success(products, isRefreshing) / Error), moved out of
  `ProductsContract.kt` into its own file.
- `ProductDetailUiState` and `HistoryUiState`, moved out of their contracts; they are identical in
  all flavors.
- `ProductsContent`, `ProductDetailContent`, `HistoryContent` switch from
  `onIntent: (XUiIntent) -> Unit` to plain callbacks:
  - `ProductsContent(content, snackbarHostState, onRetryClick, onRefresh, onProductClick, onHistoryClick, modifier)`
  - `ProductDetailContent(uiState, onRetryClick, onBackClick, modifier)`
  - `HistoryContent(uiState, onRemoveClick: (productId: Int) -> Unit, onClearAllClick, onProductClick, onBackClick, modifier)`

  Existing parameter names other than `onIntent` are kept. Previews stay in `src/main`.

### Per flavor in `src/<flavor>`

- `ProductsContract.kt`: `ProductsUiState` (with or without `userMessage`), `ProductsUiIntent`,
  and the flavor's extra types.
- `ProductDetailContract.kt`, `HistoryContract.kt`: the intents, plus extra types if the style has
  them.
- The ViewModel (and presenter for `molecule`).
- The stateful `*Screen` composable: collects state, delivers messages, maps intents to the shared
  `*Content` callbacks.

## Flavor shapes

Products list is described in full; Detail and History follow the same pattern.

### udf

Unchanged from `main`: `onIntent` dispatches to private functions; `userMessage` is cleared by
`ProductsUiIntent.UserMessageShown`.

### reducer

```kotlin
internal sealed interface ProductsMutation {
    data object LoadStarted : ProductsMutation
    data object RefreshStarted : ProductsMutation
    data class ProductsLoaded(val products: ImmutableList<ProductUiModel>) : ProductsMutation
    data class LoadFailed(val message: UiText) : ProductsMutation
    data object MessageShown : ProductsMutation
}

internal object ProductsReducer {
    fun reduce(state: ProductsUiState, mutation: ProductsMutation): ProductsUiState
}
```

- The ViewModel maps each intent to mutations, doing the async fetch between them, and applies
  each with `_uiState.update { ProductsReducer.reduce(it, mutation) }`.
- Every state rule lives in `reduce`, including: an empty list gives `Empty`; a failed load
  with products on screen keeps them, stops refreshing and sets `userMessage`; otherwise it gives
  `Error`. `RefreshStarted` on a non-Success state behaves as `LoadStarted`.
- Detail: `ProductDetailMutation` (`LoadStarted`, `Loaded`, `LoadFailed(message, canRetry)`)
  and `ProductDetailReducer`. Recording the product view stays a side effect in the ViewModel,
  after the `Loaded` mutation.
- History: `HistoryMutation.ViewedProductsChanged(list)` fed by the repository flow, and
  `HistoryReducer` choosing `Empty` or `Success`. Remove and clear-all are repository calls whose
  result arrives through that flow.

### effect

- `ProductsUiState(content)` — no `userMessage`, no `UserMessageShown` intent.
- `sealed interface ProductsUiEffect { data class ShowMessage(val message: UiText) }`.
- The ViewModel holds `Channel<ProductsUiEffect>(Channel.BUFFERED)` and exposes
  `effects: Flow<ProductsUiEffect> = channel.receiveAsFlow()`.
- The Screen collects `effects` in a `LaunchedEffect` with `repeatOnLifecycle(STARTED)` and shows
  the snackbar.
- Known trade-off, documented in a KDoc on the ViewModel: an effect sent while the screen is
  stopped waits in the buffer and is delivered on return; one sent after the collector is gone
  for good is lost. This is the contrast with the state-held messages of the other styles.
- Detail and History have no one-off messages, so they have no effect type and no channel; their
  code matches `udf`. The README states this explicitly.

### orbit

- `ProductsViewModel : ViewModel(), OrbitContainerHost<ProductsUiState, ProductsUiState, ProductsSideEffect>`
  with `override val container = orbitContainer<ProductsUiState, ProductsSideEffect>(ProductsUiState()) { loadProducts() }`
  (Orbit 12 names; `ContainerHost` and `container` are deprecated aliases).
- Intents are functions built on `intent { reduce { state.copy(…) }; postSideEffect(…) }`;
  `onIntent` is kept as the single public entry so the Screen shape matches the other flavors.
- `ProductsUiState(content)`; `ProductsSideEffect.ShowMessage(message)`.
- The Screen uses orbit-compose `collectAsState()` and `collectSideEffect { }`.
- Detail and History use `OrbitContainerHost<State, State, Nothing>`; History collects the database
  inside `repeatOnSubscription`.

### molecule

```kotlin
@Composable
internal fun productsPresenter(
    intents: Flow<ProductsUiIntent>,
    productsRepository: ProductsRepository,
    moneyTextFormatter: MoneyTextFormatter,
): ProductsUiState
```

- State is local Compose state (`remember { mutableStateOf(…) }`); a load request counter keyed
  into `LaunchedEffect` triggers fetches; a `LaunchedEffect(Unit)` collects `intents`.
- `userMessage` lives in state, cleared by `UserMessageShown`, as in `udf`.
- The ViewModel owns a `Channel<ProductsUiIntent>(Channel.UNLIMITED)` (a `SharedFlow` would drop an
  intent sent before the presenter collects), launches
  `viewModelScope.launchMolecule(RecompositionMode.Immediate) { productsPresenter(…) }` as
  `uiState: StateFlow<ProductsUiState>`, and exposes `onIntent` which `trySend`s. The ViewModel
  holds no state logic.
- Detail: `productDetailPresenter(productId, intents, …)`; History: `historyPresenter(intents, …)`
  collecting the repository flow with `collectAsState`.

## Testing

- `src/test/` (data, domain, mappers) is unchanged and runs for every variant.
- Each flavor has its own `ProductsViewModelTest`, `ProductDetailViewModelTest`,
  `HistoryViewModelTest` (or presenter/reducer tests) in `src/test<Flavor>/`, covering the **same
  scenarios**:
  - Products: loads products; empty list; first load fails then retry recovers; failed refresh
    keeps products and reports the message; message is cleared (state styles) or delivered once
    (effect, orbit).
  - Detail: loads the product and records one view; failure does not record a view;
    not-found error cannot be retried; retry recovers.
  - History: empty; lists viewed products; remove; clear all.
- Per-style technique:
  - `udf`: the existing tests, moved to `src/testUdf/`.
  - `reducer`: `*ReducerTest` with plain synchronous assertions and no coroutines, plus a thinner
    ViewModel test for intent → mutation wiring.
  - `effect`: Turbine on `uiState` and on `effects`; asserts the message never appears in state.
  - `orbit`: `orbit-test` `viewModel.testWithInternalState(this) { runOnCreate(); expectInternalState(…); expectSideEffect(…) }`.
  - `molecule`: `moleculeFlow(RecompositionMode.Immediate) { presenter(…) }.test { }` against the
    presenter, without a ViewModel.
- Existing fakes (`FakeProductsRepository`, `FakeHistoryRepository` from `testFixtures`,
  `FakeProductViewRecorder` from `src/test`) are reused unchanged.

## Verification

- `./gradlew assembleDebug testDebugUnitTest` builds five debug APKs and runs every flavor's tests;
  all pass.
- All five debug APKs installed side by side on an emulator; in each: list → detail → history →
  back; pull-to-refresh with the network off shows the message; remove and clear-all in history.

## Documentation

- README gains an "MVI styles" section: the flavor table above, with a "when to choose it" column,
  plus `./gradlew install<Flavor>Debug` and a `diff -r` example.
- `.claude/skills/android-engineering-rules/SKILL.md` gains a note that its single-`onIntent`,
  no-reducer, no-effect-channel rules describe the house style (`udf`); the other flavors are
  teaching variants confined to their own source sets.

## Delivery order

Each step is one commit and leaves the build and all tests green.

1. `build`: flavor convention plugin applied to `:app` and both `impl` modules; current
   presentation code moves to `src/udf` and `src/testUdf`; shared state types and callback-based
   `*Content` move to `src/main`. App behaviour unchanged.
2. `reducer` flavor, both features, with tests.
3. `effect` flavor, with tests.
4. `orbit` flavor, with tests.
5. `molecule` flavor, with tests.
6. `docs`: README section and rulebook note.

## Out of scope

- A runtime style picker.
- Instrumented or UI tests per flavor.
- CI configuration.
- Release-build verification beyond it continuing to compile.
