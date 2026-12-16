# android-mvi

One product catalogue app (list, detail, viewed-product history) implemented in five MVI styles as build flavors, so you can compare UDF, reducer, effect, Orbit and Molecule on the same domain, data and Compose UI.

<p align="center">
  <img src="docs/screenshots/products.png" width="240" alt="Product list">
  <img src="docs/screenshots/detail.png" width="240" alt="Product detail">
  <img src="docs/screenshots/history.png" width="240" alt="Viewed-product history">
</p>

Kotlin · Jetpack Compose · Hilt · Room · Retrofit · Kotlinx Serialization · Coil · Navigation Compose · modular Clean Architecture with `api`/`impl` feature modules and Gradle convention plugins. Products come from [dummyjson.com](https://dummyjson.com). Min SDK 24, compile SDK 37.

## Get started

This is a sample app, not a library: clone it and install a flavor.

```bash
git clone https://github.com/droidnest/android-mvi.git
cd android-mvi
./gradlew installUdfDebug
```

## The same screen in two styles

`udf`, the default flavor:

```kotlin
fun onIntent(intent: ProductDetailUiIntent) {
    when (intent) {
        ProductDetailUiIntent.RetryClicked -> {
            _uiState.value = ProductDetailUiState.Loading
            loadProduct()
        }
    }
}
```

`orbit`, the same intent through an Orbit container:

```kotlin
private fun retry() {
    intent {
        reduce { ProductDetailUiState.Loading }
        loadProduct()
    }
}
```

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

## License

Apache License 2.0, see [LICENSE](LICENSE).
