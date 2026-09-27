# android-mvi

A products catalogue (list, detail, viewed-product history) built on a modular Clean Architecture,
implemented five times: one Android product flavor per MVI style. Domain, data and the stateless
Compose UI are shared; only the presentation logic differs.

## MVI styles

| Flavor | State changes | One-off messages | Tested with | Extra library | Choose it when |
|---|---|---|---|---|---|
| `udf` (default) | `onIntent` → private functions → `_uiState.update { }` | `userMessage` in state, cleared by `UserMessageShown` | Turbine on the ViewModel | — | You want the least ceremony; Google's recommended UDF |
| `reducer` | `onIntent` → mutations → pure `reduce(state, mutation)` | `userMessage` in state | Plain reducer unit tests + ViewModel tests | — | State rules are complex enough to deserve one pure, synchronous function |
| `effect` | `onIntent` → `_uiState.update { }` | `Channel` of `UiEffect`, collected while started | Turbine on `uiState` and `effects` | — | You prefer fire-and-forget events and accept that one sent after the screen is gone is lost |
| `orbit` | `intent { reduce { } }` in an `OrbitContainerHost` | Orbit side effects | `orbit-test` (`testWithInternalState`) | orbit-mvi 12 | You want a library to own the state machine and its test DSL |
| `molecule` | A `@Composable` presenter over local Compose state | `userMessage` in state | `moleculeFlow` + Turbine on the presenter | Molecule 2 | You like writing presentation logic with Compose's `remember` / `LaunchedEffect` |

The Product detail and History screens have no one-off messages, so in `effect` their code is the
same as in `udf`, and in `orbit` their side-effect type is `Nothing`.

## Build and run a style

```bash
./gradlew installUdfDebug        # or installReducerDebug, installEffectDebug, installOrbitDebug, installMoleculeDebug
./gradlew test                   # every flavor's unit tests
```

Each flavor has its own application id suffix and launcher label (`MVI · Reducer`, …), so all five
can be installed side by side.

## Compare two styles

The flavor source sets hold only what differs, under the same file and class names:

```bash
diff -r feature/products/impl/src/udf feature/products/impl/src/reducer
diff -r feature/products/impl/src/testUdf feature/products/impl/src/testOrbit
```

## Layout

- `:core:*` — domain primitives, networking, shared UI (flavorless).
- `:feature:<name>:api` — routes and cross-feature contracts (flavorless).
- `:feature:<name>:impl` — `src/main` holds domain, data, mappers, shared state types and the
  stateless `*Content` composables; `src/<flavor>` holds that style's contract, ViewModel or
  presenter and stateful `*Screen`; `src/test<Flavor>` holds its tests.
