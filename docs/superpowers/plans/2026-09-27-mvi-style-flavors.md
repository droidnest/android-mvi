# MVI Style Flavors Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Ship the three screens (Products list, Product detail, History) in five MVI styles — `udf`, `reducer`, `effect`, `orbit`, `molecule` — one Android product flavor per style.

**Architecture:** A `build-logic` convention plugin declares the `mvi` flavor dimension on `:app` and both `:feature:*:impl` modules. Everything style-independent (domain, data, mappers, UI models, shared state types, stateless `*Content` composables, nav graphs) stays in `src/main`; each flavor's contract, ViewModel/presenter and stateful `*Screen` live in `src/<flavor>`, with their tests in `src/test<Flavor>`. Every flavor uses the same class names and packages, so the nav graphs in `src/main` compile against whichever flavor is built.

**Tech Stack:** Kotlin 2.2.10, AGP 9.4.1 (built-in Kotlin), Jetpack Compose (BOM 2026.02.01), Hilt 2.59.2, coroutines 1.10.2, Turbine 1.2.1, Truth 1.4.4, orbit-mvi 12.0.1, Molecule 2.2.0.

**Spec:** `docs/superpowers/specs/2026-09-27-mvi-style-flavors-design.md`

## Global Constraints

- One flavor dimension, `mvi`; flavors `udf` (default, `isDefault = true`), `reducer`, `effect`, `orbit`, `molecule`.
- `:core:*` and `:feature:*:api` stay flavorless.
- Non-default app flavors get `applicationIdSuffix = ".<flavor>"`; `app_name` per flavor: `MVI · UDF`, `MVI · Reducer`, `MVI · Effect`, `MVI · Orbit`, `MVI · Molecule`.
- orbit-mvi `12.0.1` and Molecule `2.2.0`, added only to their own flavors' configurations.
- Same class names and packages in every flavor: `ProductsViewModel`, `ProductsScreen`, `ProductDetailViewModel`, `ProductDetailScreen`, `HistoryViewModel`, `HistoryScreen`.
- Navigation is always a UI callback, never an intent or effect.
- Messages: in state (`userMessage` + `UserMessageShown`) for `udf`, `reducer`, `molecule`; one-off effects for `effect` (Channel) and `orbit` (side effects). Detail and History have no one-off messages in any flavor.
- Tests: Given/When/Then names in backticks, Truth assertions, fakes from `testFixtures` / `src/test` — no mocking library.
- Constructor injection names follow the type: `productsRepository`, `productViewRecorder`, `moneyTextFormatter`, `dateTimeTextFormatter`, `historyRepository`.
- Commits: `type(scope): subject` in English, no `Co-Authored-By` or tool trailer.
- Each task ends with the build and all existing tests green.

## Review Focus

1. **An intent sent before the Molecule presenter starts collecting** (a tap during the first frame) must be processed, not dropped — pinned by `given an intent sent before the presenter starts, when started, then it is processed` in `HistoryPresenterTest`, Task 5.
2. **An effect sent while nobody collects** (screen stopped) must reach the next collector exactly once — pinned by `given a message was delivered, when collected again, then it is not delivered twice` and the send-before-collect ordering in Task 3.
3. **Orbit's first load runs exactly once** — the `onCreate` block must not re-run per collector — pinned by `given products, when created, then fetches once` in Task 4.
4. **A refresh pulled while another is in flight** must end with the refreshing indicator off and the latest result shown — pinned by `given a refresh in flight, when RefreshPulled again, then ends with one not-refreshing Success` in Task 2.
5. **A second failed refresh before the first message is shown** must replace the message, not stack or drop it — pinned by `given a user message, when LoadFailed again, then replaces the message` in Task 2.

## Path shorthands

Used in every task below; they are plain shell variables, set them in your shell once:

```bash
PP=kotlin/io/droidnest/android_mvi/feature/products/presentation   # products presentation package dir
HP=kotlin/io/droidnest/android_mvi/feature/history/presentation    # history presentation package dir
PROD=feature/products/impl/src
HIST=feature/history/impl/src
```

So `$PROD/main/$PP/list/ProductsContent.kt` means
`feature/products/impl/src/main/kotlin/io/droidnest/android_mvi/feature/products/presentation/list/ProductsContent.kt`.

## File map

| Where | File | Responsibility |
|---|---|---|
| `build-logic/.../buildlogic/MviFlavor.kt` | new | The flavor list; one enum entry per implemented style |
| `build-logic/.../AndroidMviFlavorsConventionPlugin.kt` | new | Declares the `mvi` dimension on app and library modules |
| `app/src/<flavor>/res/values/strings.xml` | new ×5 | Launcher label per flavor |
| `$PROD/main/$PP/list/ProductsContentState.kt` | new (moved type) | List content states, shared |
| `$PROD/main/$PP/list/ProductsContent.kt` | renamed from `ProductsScreen.kt` | Stateless list UI with plain callbacks |
| `$PROD/main/$PP/detail/ProductDetailUiState.kt` | new (moved type) | Detail state, shared |
| `$PROD/main/$PP/detail/ProductDetailContent.kt` | renamed from `ProductDetailScreen.kt` | Stateless detail UI |
| `$HIST/main/$HP/HistoryUiState.kt` | new (moved type) | History state, shared |
| `$HIST/main/$HP/HistoryContent.kt` | renamed from `HistoryScreen.kt` | Stateless history UI |
| `$PROD/<flavor>/$PP/list/{ProductsContract,ProductsViewModel,ProductsScreen}.kt` | per flavor | Style-specific list code |
| `$PROD/<flavor>/$PP/detail/{ProductDetailContract,ProductDetailViewModel,ProductDetailScreen}.kt` | per flavor | Style-specific detail code |
| `$HIST/<flavor>/$HP/{HistoryContract,HistoryViewModel,HistoryScreen}.kt` | per flavor | Style-specific history code |
| `reducer` extras | `ProductsReducer.kt`, `ProductDetailReducer.kt`, `HistoryReducer.kt` | Pure state transitions |
| `molecule` extras | `ProductsPresenter.kt`, `ProductDetailPresenter.kt`, `HistoryPresenter.kt` | Composable presenters |
| `$PROD/test<Flavor>/…`, `$HIST/test<Flavor>/…` | per flavor | That style's tests |
| `README.md` | new | "MVI styles" guide |
| `.claude/skills/android-engineering-rules/SKILL.md` | modify §7 | Rules apply to `udf`; others are teaching variants |

---

### Task 1: Flavor dimension, with today's code as the `udf` flavor

**Files:**
- Create: `build-logic/convention/src/main/kotlin/io/droidnest/android_mvi/buildlogic/MviFlavor.kt`
- Create: `build-logic/convention/src/main/kotlin/AndroidMviFlavorsConventionPlugin.kt`
- Modify: `build-logic/convention/build.gradle.kts` (register plugin)
- Modify: `gradle/libs.versions.toml` (`[plugins]` alias)
- Modify: `build-logic/convention/src/main/kotlin/AndroidFeatureImplConventionPlugin.kt` (apply flavors)
- Modify: `app/build.gradle.kts` (apply flavors)
- Create: `app/src/udf/res/values/strings.xml`
- Create: `$PROD/main/$PP/list/ProductsContentState.kt`, `$PROD/main/$PP/detail/ProductDetailUiState.kt`, `$HIST/main/$HP/HistoryUiState.kt`
- Rename + modify: `ProductsScreen.kt` → `ProductsContent.kt`, `ProductDetailScreen.kt` → `ProductDetailContent.kt`, `HistoryScreen.kt` → `HistoryContent.kt` (all stay in `src/main`)
- Move to `src/udf`: the three `*Contract.kt` and three `*ViewModel.kt`
- Create in `src/udf`: `ProductsScreen.kt`, `ProductDetailScreen.kt`, `HistoryScreen.kt`
- Move to `src/testUdf`: `ProductsViewModelTest.kt`, `ProductDetailViewModelTest.kt`, `HistoryViewModelTest.kt`

**Interfaces:**
- Produces (used by every later task):
  - `enum class MviFlavor(val flavorName: String, val isDefault: Boolean = false)` with `companion object { const val DIMENSION = "mvi" }`
  - `internal fun ProductsContent(content: ProductsContentState, snackbarHostState: SnackbarHostState, onRetryClick: () -> Unit, onRefresh: () -> Unit, onProductClick: (productId: Int) -> Unit, onHistoryClick: () -> Unit, modifier: Modifier = Modifier)`
  - `internal fun ProductDetailContent(uiState: ProductDetailUiState, onRetryClick: () -> Unit, onBackClick: () -> Unit, modifier: Modifier = Modifier)`
  - `internal fun HistoryContent(uiState: HistoryUiState, onRemoveClick: (productId: Int) -> Unit, onClearAllClick: () -> Unit, onProductClick: (productId: Int) -> Unit, onBackClick: () -> Unit, modifier: Modifier = Modifier)`
  - `sealed interface ProductsContentState` (`Loading`, `Empty`, `Success(products: ImmutableList<ProductUiModel>, isRefreshing: Boolean)`, `Error(message: UiText)`) in package `…products.presentation.list`
  - `sealed interface ProductDetailUiState` (`Loading`, `Success(product: ProductDetailUiModel)`, `Error(message: UiText, canRetry: Boolean)`) in `…products.presentation.detail`
  - `sealed interface HistoryUiState` (`Loading`, `Empty`, `Success(viewedProducts: ImmutableList<ViewedProductUiModel>)`) in `…history.presentation`
  - Each flavor must provide, in the same packages: `ProductsScreen(onNavigateToProductDetail: (Int) -> Unit, onNavigateToHistory: () -> Unit, modifier: Modifier = Modifier, viewModel: ProductsViewModel = hiltViewModel())`, `ProductDetailScreen(productId: Int, onNavigateBack: () -> Unit, modifier: Modifier = Modifier, viewModel: …)`, `HistoryScreen(onNavigateToProductDetail: (Int) -> Unit, onNavigateBack: () -> Unit, modifier: Modifier = Modifier, viewModel: HistoryViewModel = hiltViewModel())`.

This task is a behaviour-preserving move; the existing ViewModel tests are the safety net.

- [ ] **Step 1: Record the green baseline**

Run: `./gradlew testDebugUnitTest --console=plain -q`
Expected: exit 0.

- [ ] **Step 2: Create the flavor enum**

`build-logic/convention/src/main/kotlin/io/droidnest/android_mvi/buildlogic/MviFlavor.kt`:

```kotlin
package io.droidnest.android_mvi.buildlogic

/**
 * One product flavor per MVI style. A style joins the build by being listed here, so every
 * variant that exists has its source sets written.
 */
enum class MviFlavor(val flavorName: String, val isDefault: Boolean = false) {
    UDF("udf", isDefault = true),
    ;

    companion object {
        const val DIMENSION = "mvi"
    }
}
```

- [ ] **Step 3: Create the convention plugin**

`build-logic/convention/src/main/kotlin/AndroidMviFlavorsConventionPlugin.kt`:

```kotlin
import com.android.build.api.dsl.ApplicationExtension
import com.android.build.api.dsl.LibraryExtension
import io.droidnest.android_mvi.buildlogic.MviFlavor
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

/**
 * The `mvi` flavor dimension: one flavor per MVI style. Applied to the app and to every module
 * whose presentation code differs per style; flavorless modules are shared by all flavors.
 */
class AndroidMviFlavorsConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.withPlugin("com.android.application") {
            extensions.configure<ApplicationExtension> {
                flavorDimensions += MviFlavor.DIMENSION
                productFlavors {
                    MviFlavor.entries.forEach { flavor ->
                        create(flavor.flavorName) {
                            dimension = MviFlavor.DIMENSION
                            isDefault = flavor.isDefault
                            // Distinct ids let every style be installed side by side.
                            if (!flavor.isDefault) applicationIdSuffix = ".${flavor.flavorName}"
                        }
                    }
                }
            }
        }
        pluginManager.withPlugin("com.android.library") {
            extensions.configure<LibraryExtension> {
                flavorDimensions += MviFlavor.DIMENSION
                productFlavors {
                    MviFlavor.entries.forEach { flavor ->
                        create(flavor.flavorName) {
                            dimension = MviFlavor.DIMENSION
                            isDefault = flavor.isDefault
                        }
                    }
                }
            }
        }
    }
}
```

- [ ] **Step 4: Register the plugin and its catalog alias**

In `build-logic/convention/build.gradle.kts`, inside `gradlePlugin { plugins { … } }`, after `androidFeatureImpl`:

```kotlin
        register("androidMviFlavors") {
            id = "androidmvi.android.mvi.flavors"
            implementationClass = "AndroidMviFlavorsConventionPlugin"
        }
```

In `gradle/libs.versions.toml`, at the end of `[plugins]`:

```toml
androidmvi-android-mvi-flavors = { id = "androidmvi.android.mvi.flavors" }
```

- [ ] **Step 5: Apply it to the app and the feature impl modules**

In `app/build.gradle.kts` `plugins { }`, add after the hilt alias:

```kotlin
    alias(libs.plugins.androidmvi.android.mvi.flavors)
```

In `AndroidFeatureImplConventionPlugin.apply`, after `pluginManager.apply(libs.pluginId("kotlin-serialization"))`:

```kotlin
        pluginManager.apply(libs.pluginId("androidmvi-android-mvi-flavors"))
```

Create `app/src/udf/res/values/strings.xml`:

```xml
<resources>
    <string name="app_name">MVI · UDF</string>
</resources>
```

- [ ] **Step 6: Move the shared state types into their own files in `src/main`**

Create `$PROD/main/$PP/list/ProductsContentState.kt`:

```kotlin
package io.droidnest.android_mvi.feature.products.presentation.list

import androidx.compose.runtime.Immutable
import io.droidnest.android_mvi.core.presentation.text.UiText
import io.droidnest.android_mvi.feature.products.presentation.model.ProductUiModel
import kotlinx.collections.immutable.ImmutableList

/** What the list area shows. Shared by every MVI flavor; only how it is produced differs. */
@Immutable
sealed interface ProductsContentState {
    data object Loading : ProductsContentState
    data object Empty : ProductsContentState
    data class Success(val products: ImmutableList<ProductUiModel>, val isRefreshing: Boolean) : ProductsContentState
    data class Error(val message: UiText) : ProductsContentState
}
```

Create `$PROD/main/$PP/detail/ProductDetailUiState.kt`:

```kotlin
package io.droidnest.android_mvi.feature.products.presentation.detail

import androidx.compose.runtime.Immutable
import io.droidnest.android_mvi.core.presentation.text.UiText
import io.droidnest.android_mvi.feature.products.presentation.model.ProductDetailUiModel

/** Identical in every MVI flavor: the detail screen has no one-off messages. */
@Immutable
sealed interface ProductDetailUiState {
    data object Loading : ProductDetailUiState
    data class Success(val product: ProductDetailUiModel) : ProductDetailUiState
    data class Error(val message: UiText, val canRetry: Boolean) : ProductDetailUiState
}
```

Create `$HIST/main/$HP/HistoryUiState.kt`:

```kotlin
package io.droidnest.android_mvi.feature.history.presentation

import androidx.compose.runtime.Immutable
import io.droidnest.android_mvi.feature.history.presentation.model.ViewedProductUiModel
import kotlinx.collections.immutable.ImmutableList

/** Identical in every MVI flavor: the history screen has no one-off messages. */
@Immutable
sealed interface HistoryUiState {
    data object Loading : HistoryUiState
    data object Empty : HistoryUiState
    data class Success(val viewedProducts: ImmutableList<ViewedProductUiModel>) : HistoryUiState
}
```

- [ ] **Step 7: Move contracts and ViewModels to `src/udf`, leaving only style-specific types in the contracts**

```bash
for d in list detail; do mkdir -p $PROD/udf/$PP/$d; done
mkdir -p $HIST/udf/$HP
git mv $PROD/main/$PP/list/ProductsContract.kt $PROD/udf/$PP/list/ProductsContract.kt
git mv $PROD/main/$PP/list/ProductsViewModel.kt $PROD/udf/$PP/list/ProductsViewModel.kt
git mv $PROD/main/$PP/detail/ProductDetailContract.kt $PROD/udf/$PP/detail/ProductDetailContract.kt
git mv $PROD/main/$PP/detail/ProductDetailViewModel.kt $PROD/udf/$PP/detail/ProductDetailViewModel.kt
git mv $HIST/main/$HP/HistoryContract.kt $HIST/udf/$HP/HistoryContract.kt
git mv $HIST/main/$HP/HistoryViewModel.kt $HIST/udf/$HP/HistoryViewModel.kt
```

Replace the whole of `$PROD/udf/$PP/list/ProductsContract.kt` with:

```kotlin
package io.droidnest.android_mvi.feature.products.presentation.list

import androidx.compose.runtime.Immutable
import io.droidnest.android_mvi.core.presentation.text.UiText

@Immutable
data class ProductsUiState(
    val content: ProductsContentState = ProductsContentState.Loading,
    val userMessage: UiText? = null,
)

/** What the user did on the screen. Navigation is not an intent: the UI navigates directly. */
sealed interface ProductsUiIntent {
    data object RetryClicked : ProductsUiIntent
    data object RefreshPulled : ProductsUiIntent
    data object UserMessageShown : ProductsUiIntent
}
```

Replace the whole of `$PROD/udf/$PP/detail/ProductDetailContract.kt` with:

```kotlin
package io.droidnest.android_mvi.feature.products.presentation.detail

sealed interface ProductDetailUiIntent {
    data object RetryClicked : ProductDetailUiIntent
}
```

Replace the whole of `$HIST/udf/$HP/HistoryContract.kt` with:

```kotlin
package io.droidnest.android_mvi.feature.history.presentation

sealed interface HistoryUiIntent {
    data class RemoveClicked(val productId: Int) : HistoryUiIntent
    data object ClearAllClicked : HistoryUiIntent
}
```

The three ViewModels are unchanged.

- [ ] **Step 8: Turn the screen files into stateless `*Content` files with plain callbacks**

```bash
git mv $PROD/main/$PP/list/ProductsScreen.kt $PROD/main/$PP/list/ProductsContent.kt
git mv $PROD/main/$PP/detail/ProductDetailScreen.kt $PROD/main/$PP/detail/ProductDetailContent.kt
git mv $HIST/main/$HP/HistoryScreen.kt $HIST/main/$HP/HistoryContent.kt
```

In `ProductsContent.kt`:
1. Delete the whole `ProductsScreen` composable (the first `@Composable internal fun ProductsScreen(…) { … }` block).
2. Replace the `ProductsContent` parameter `onIntent: (ProductsUiIntent) -> Unit,` with:
   ```kotlin
       onRetryClick: () -> Unit,
       onRefresh: () -> Unit,
   ```
3. In its body: `onActionClick = { onIntent(ProductsUiIntent.RefreshPulled) }` → `onActionClick = onRefresh`; `onActionClick = { onIntent(ProductsUiIntent.RetryClicked) }` → `onActionClick = onRetryClick`; `onRefresh = { onIntent(ProductsUiIntent.RefreshPulled) }` → `onRefresh = onRefresh`.
4. In `ProductsContentPreview`: `onIntent = {},` → `onRetryClick = {},` and `onRefresh = {},`.
5. Remove the now-unused imports `androidx.compose.runtime.LaunchedEffect`, `androidx.compose.runtime.getValue`, `androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel`, `androidx.lifecycle.compose.collectAsStateWithLifecycle`.

In `ProductDetailContent.kt`:
1. Delete the whole `ProductDetailScreen` composable.
2. Replace `onIntent: (ProductDetailUiIntent) -> Unit,` with `onRetryClick: () -> Unit,`.
3. In the body: `onRetryClick = { onIntent(ProductDetailUiIntent.RetryClicked) },` → `onRetryClick = onRetryClick,`.
4. In `ProductDetailContentPreview`: `onIntent = {},` → `onRetryClick = {},`.
5. Remove imports `androidx.compose.runtime.getValue`, `androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel`, `androidx.lifecycle.compose.collectAsStateWithLifecycle`.

In `HistoryContent.kt`:
1. Delete the whole `HistoryScreen` composable.
2. Replace `onIntent: (HistoryUiIntent) -> Unit,` with:
   ```kotlin
       onRemoveClick: (productId: Int) -> Unit,
       onClearAllClick: () -> Unit,
   ```
3. In the body: `TextButton(onClick = { onIntent(HistoryUiIntent.ClearAllClicked) })` → `TextButton(onClick = onClearAllClick)`; `onRemoveClick = { onIntent(HistoryUiIntent.RemoveClicked(viewedProduct.productId)) },` → `onRemoveClick = { onRemoveClick(viewedProduct.productId) },`.
4. In `HistoryContentPreview`: `onIntent = {},` → `onRemoveClick = {},` and `onClearAllClick = {},`.
5. Remove imports `androidx.compose.runtime.getValue`, `androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel`, `androidx.lifecycle.compose.collectAsStateWithLifecycle`.

- [ ] **Step 9: Write the `udf` stateful screens**

`$PROD/udf/$PP/list/ProductsScreen.kt`:

```kotlin
package io.droidnest.android_mvi.feature.products.presentation.list

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.droidnest.android_mvi.core.presentation.text.asString

@Composable
internal fun ProductsScreen(
    onNavigateToProductDetail: (productId: Int) -> Unit,
    onNavigateToHistory: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ProductsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    uiState.userMessage?.let { userMessage ->
        val text = userMessage.asString()
        LaunchedEffect(userMessage) {
            snackbarHostState.showSnackbar(text)
            viewModel.onIntent(ProductsUiIntent.UserMessageShown)
        }
    }

    ProductsContent(
        content = uiState.content,
        snackbarHostState = snackbarHostState,
        onRetryClick = { viewModel.onIntent(ProductsUiIntent.RetryClicked) },
        onRefresh = { viewModel.onIntent(ProductsUiIntent.RefreshPulled) },
        onProductClick = onNavigateToProductDetail,
        onHistoryClick = onNavigateToHistory,
        modifier = modifier,
    )
}
```

`$PROD/udf/$PP/detail/ProductDetailScreen.kt`:

```kotlin
package io.droidnest.android_mvi.feature.products.presentation.detail

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
internal fun ProductDetailScreen(
    productId: Int,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ProductDetailViewModel = hiltViewModel<ProductDetailViewModel, ProductDetailViewModel.Factory>(
        creationCallback = { factory -> factory.create(productId) },
    ),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ProductDetailContent(
        uiState = uiState,
        onRetryClick = { viewModel.onIntent(ProductDetailUiIntent.RetryClicked) },
        onBackClick = onNavigateBack,
        modifier = modifier,
    )
}
```

`$HIST/udf/$HP/HistoryScreen.kt`:

```kotlin
package io.droidnest.android_mvi.feature.history.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
internal fun HistoryScreen(
    onNavigateToProductDetail: (productId: Int) -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HistoryViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    HistoryContent(
        uiState = uiState,
        onRemoveClick = { productId -> viewModel.onIntent(HistoryUiIntent.RemoveClicked(productId)) },
        onClearAllClick = { viewModel.onIntent(HistoryUiIntent.ClearAllClicked) },
        onProductClick = onNavigateToProductDetail,
        onBackClick = onNavigateBack,
        modifier = modifier,
    )
}
```

- [ ] **Step 10: Move the ViewModel tests to `src/testUdf`**

```bash
for d in list detail; do mkdir -p $PROD/testUdf/$PP/$d; done
mkdir -p $HIST/testUdf/$HP
git mv $PROD/test/$PP/list/ProductsViewModelTest.kt $PROD/testUdf/$PP/list/ProductsViewModelTest.kt
git mv $PROD/test/$PP/detail/ProductDetailViewModelTest.kt $PROD/testUdf/$PP/detail/ProductDetailViewModelTest.kt
git mv $HIST/test/$HP/HistoryViewModelTest.kt $HIST/testUdf/$HP/HistoryViewModelTest.kt
```

`FakeProductViewRecorder.kt` stays in `$PROD/test/$PP/detail/`: the shared `test` source set is visible to every `test<Flavor>` set.

- [ ] **Step 11: Build and run every test**

Run: `./gradlew assembleDebug testDebugUnitTest --console=plain -q`
Expected: exit 0. Then confirm the flavor exists and the moved tests ran:
Run: `ls feature/products/impl/build/test-results/`
Expected: `testUdfDebugUnitTest` is listed.

- [ ] **Step 12: Commit**

```bash
git add -A build-logic gradle/libs.versions.toml app feature
git commit -m "build: add an mvi flavor dimension with the current code as udf"
```

---

### Task 2: `reducer` flavor

**Files:**
- Modify: `build-logic/.../buildlogic/MviFlavor.kt` (add `REDUCER`)
- Create: `app/src/reducer/res/values/strings.xml`
- Create: `$PROD/reducer/$PP/list/{ProductsContract,ProductsReducer,ProductsViewModel,ProductsScreen}.kt`
- Create: `$PROD/reducer/$PP/detail/{ProductDetailContract,ProductDetailReducer,ProductDetailViewModel,ProductDetailScreen}.kt`
- Create: `$HIST/reducer/$HP/{HistoryContract,HistoryReducer,HistoryViewModel,HistoryScreen}.kt`
- Test: `$PROD/testReducer/$PP/list/{ProductsReducerTest,ProductsViewModelTest}.kt`, `$PROD/testReducer/$PP/detail/{ProductDetailReducerTest,ProductDetailViewModelTest}.kt`, `$HIST/testReducer/$HP/{HistoryReducerTest,HistoryViewModelTest}.kt`

**Interfaces:**
- Consumes: Task 1's shared states, `*Content` signatures, `MviFlavor`.
- Produces: `internal object ProductsReducer { fun reduce(state: ProductsUiState, mutation: ProductsMutation): ProductsUiState }`, `internal object ProductDetailReducer { fun reduce(state: ProductDetailUiState, mutation: ProductDetailMutation): ProductDetailUiState }`, `internal object HistoryReducer { fun reduce(state: HistoryUiState, mutation: HistoryMutation): HistoryUiState }`. The ViewModels keep the `udf` public API (`uiState: StateFlow<…>`, `onIntent(…)`), which is why the `udf` ViewModel tests run unchanged against them.

- [ ] **Step 1: Add the flavor**

In `MviFlavor.kt`, add after `UDF(…),`:

```kotlin
    REDUCER("reducer"),
```

Create `app/src/reducer/res/values/strings.xml`:

```xml
<resources>
    <string name="app_name">MVI · Reducer</string>
</resources>
```

- [ ] **Step 2: Write the failing reducer tests**

`$PROD/testReducer/$PP/list/ProductsReducerTest.kt`:

```kotlin
package io.droidnest.android_mvi.feature.products.presentation.list

import com.google.common.truth.Truth.assertThat
import io.droidnest.android_mvi.core.presentation.text.UiText
import io.droidnest.android_mvi.feature.products.presentation.model.ProductUiModel
import kotlinx.collections.immutable.persistentListOf
import org.junit.Test
import io.droidnest.android_mvi.core.presentation.R as CoreR

/** The reducer is a pure function: plain calls, no coroutines, no fakes. */
class ProductsReducerTest {

    private val products = persistentListOf(
        ProductUiModel(id = 1, title = "A", subtitle = "Essence", price = "$1", rating = "4.6", thumbnailUrl = "a"),
    )
    private val shown = ProductsUiState(content = ProductsContentState.Success(products, isRefreshing = false))
    private val networkMessage = UiText(CoreR.string.common_error_network)
    private val serverMessage = UiText(CoreR.string.common_error_server, listOf(503))

    @Test
    fun `given an error, when LoadStarted, then content is Loading`() {
        val state = ProductsUiState(content = ProductsContentState.Error(networkMessage))

        val result = ProductsReducer.reduce(state, ProductsMutation.LoadStarted)

        assertThat(result).isEqualTo(ProductsUiState(content = ProductsContentState.Loading))
    }

    @Test
    fun `given products shown, when RefreshStarted, then keeps them and shows the refreshing indicator`() {
        val result = ProductsReducer.reduce(shown, ProductsMutation.RefreshStarted)

        assertThat(result).isEqualTo(ProductsUiState(content = ProductsContentState.Success(products, isRefreshing = true)))
    }

    @Test
    fun `given no products shown, when RefreshStarted, then content is Loading`() {
        val result = ProductsReducer.reduce(ProductsUiState(content = ProductsContentState.Empty), ProductsMutation.RefreshStarted)

        assertThat(result.content).isEqualTo(ProductsContentState.Loading)
    }

    @Test
    fun `given a refresh in flight, when ProductsLoaded, then shows the products and stops refreshing`() {
        // Given
        val refreshing = ProductsUiState(content = ProductsContentState.Success(persistentListOf(), isRefreshing = true))

        // When
        val result = ProductsReducer.reduce(refreshing, ProductsMutation.ProductsLoaded(products))

        // Then
        assertThat(result).isEqualTo(shown)
    }

    @Test
    fun `when ProductsLoaded with no products, then content is Empty`() {
        val result = ProductsReducer.reduce(ProductsUiState(), ProductsMutation.ProductsLoaded(persistentListOf()))

        assertThat(result.content).isEqualTo(ProductsContentState.Empty)
    }

    @Test
    fun `given products shown, when LoadFailed, then keeps them, stops refreshing and sets the message`() {
        // Given
        val refreshing = ProductsUiState(content = ProductsContentState.Success(products, isRefreshing = true))

        // When
        val result = ProductsReducer.reduce(refreshing, ProductsMutation.LoadFailed(serverMessage))

        // Then
        assertThat(result).isEqualTo(shown.copy(userMessage = serverMessage))
    }

    @Test
    fun `given no products shown, when LoadFailed, then content is Error`() {
        val result = ProductsReducer.reduce(ProductsUiState(), ProductsMutation.LoadFailed(networkMessage))

        assertThat(result).isEqualTo(ProductsUiState(content = ProductsContentState.Error(networkMessage)))
    }

    @Test
    fun `given a user message, when LoadFailed again, then replaces the message`() {
        // Given
        val withMessage = shown.copy(userMessage = networkMessage)

        // When
        val result = ProductsReducer.reduce(withMessage, ProductsMutation.LoadFailed(serverMessage))

        // Then
        assertThat(result.userMessage).isEqualTo(serverMessage)
    }

    @Test
    fun `given a user message, when MessageShown, then clears it and keeps the content`() {
        val result = ProductsReducer.reduce(shown.copy(userMessage = networkMessage), ProductsMutation.MessageShown)

        assertThat(result).isEqualTo(shown)
    }
}
```

`$PROD/testReducer/$PP/detail/ProductDetailReducerTest.kt`:

```kotlin
package io.droidnest.android_mvi.feature.products.presentation.detail

import com.google.common.truth.Truth.assertThat
import io.droidnest.android_mvi.core.presentation.text.UiText
import io.droidnest.android_mvi.feature.products.presentation.model.ProductDetailUiModel
import kotlinx.collections.immutable.persistentListOf
import org.junit.Test
import io.droidnest.android_mvi.core.presentation.R as CoreR

class ProductDetailReducerTest {

    private val networkError = ProductDetailUiState.Error(UiText(CoreR.string.common_error_network), canRetry = true)

    // Built directly, not through the mapper: the reducer test must not depend on mapping.
    // `stock` reuses a core string only because the reducer never reads it.
    private val product = ProductDetailUiModel(
        id = 3,
        title = "Lamp",
        subtitle = "Essence",
        description = "A lamp",
        price = "$19.99",
        discount = null,
        rating = "4.6",
        stock = UiText(CoreR.string.common_retry),
        isInStock = true,
        imageUrls = persistentListOf("https://cdn.test/3/1.webp"),
    )

    @Test
    fun `given an error, when LoadStarted, then state is Loading`() {
        val result = ProductDetailReducer.reduce(networkError, ProductDetailMutation.LoadStarted)

        assertThat(result).isEqualTo(ProductDetailUiState.Loading)
    }

    @Test
    fun `when Loaded, then shows the product`() {
        val result = ProductDetailReducer.reduce(ProductDetailUiState.Loading, ProductDetailMutation.Loaded(product))

        assertThat(result).isEqualTo(ProductDetailUiState.Success(product))
    }

    @Test
    fun `when LoadFailed without retry, then state is an Error that cannot be retried`() {
        // Given
        val message = UiText(CoreR.string.common_error_not_found)

        // When
        val result = ProductDetailReducer.reduce(ProductDetailUiState.Loading, ProductDetailMutation.LoadFailed(message, canRetry = false))

        // Then
        assertThat(result).isEqualTo(ProductDetailUiState.Error(message, canRetry = false))
    }
}
```

`$HIST/testReducer/$HP/HistoryReducerTest.kt`:

```kotlin
package io.droidnest.android_mvi.feature.history.presentation

import com.google.common.truth.Truth.assertThat
import io.droidnest.android_mvi.feature.history.presentation.model.ViewedProductUiModel
import kotlinx.collections.immutable.persistentListOf
import org.junit.Test

class HistoryReducerTest {

    private val viewedProduct = ViewedProductUiModel(1, "Essence Mascara Lash Princess", "", "$9.99", "Sep 26, 2026, 3:40 PM")

    @Test
    fun `given Loading, when ViewedProductsChanged with products, then shows them`() {
        val result = HistoryReducer.reduce(HistoryUiState.Loading, HistoryMutation.ViewedProductsChanged(persistentListOf(viewedProduct)))

        assertThat(result).isEqualTo(HistoryUiState.Success(persistentListOf(viewedProduct)))
    }

    @Test
    fun `given products shown, when ViewedProductsChanged with none, then state is Empty`() {
        val shown = HistoryUiState.Success(persistentListOf(viewedProduct))

        val result = HistoryReducer.reduce(shown, HistoryMutation.ViewedProductsChanged(persistentListOf()))

        assertThat(result).isEqualTo(HistoryUiState.Empty)
    }
}
```

(`ViewedProductUiModel(productId, title, thumbnailUrl, price, viewedAt)`.)

- [ ] **Step 3: Copy the `udf` ViewModel tests unchanged into `testReducer`, then add the double-refresh test**

The reducer flavor keeps the `udf` ViewModel API; the same tests passing proves the refactor preserved behaviour.

```bash
for d in list detail; do mkdir -p $PROD/testReducer/$PP/$d; done
mkdir -p $HIST/testReducer/$HP
cp $PROD/testUdf/$PP/list/ProductsViewModelTest.kt $PROD/testReducer/$PP/list/
cp $PROD/testUdf/$PP/detail/ProductDetailViewModelTest.kt $PROD/testReducer/$PP/detail/
cp $HIST/testUdf/$HP/HistoryViewModelTest.kt $HIST/testReducer/$HP/
```

Append this test inside the class in `$PROD/testReducer/$PP/list/ProductsViewModelTest.kt`:

```kotlin
    @Test
    fun `given a refresh in flight, when RefreshPulled again, then ends with one not-refreshing Success`() {
        // Given
        productsRepository.productsResult = DomainResult.Success(listOf(aProduct(id = 1)))
        val sut = createSut()
        val gate = CompletableDeferred<Unit>().also { productsRepository.gate = it }
        sut.onIntent(ProductsUiIntent.RefreshPulled)

        // When
        sut.onIntent(ProductsUiIntent.RefreshPulled)
        gate.complete(Unit)

        // Then
        val content = sut.uiState.value.content as ProductsContentState.Success
        assertThat(content.isRefreshing).isFalse()
        assertThat(productsRepository.fetchProductsCount).isEqualTo(3)
    }
```

- [ ] **Step 4: Run the reducer tests to see them fail**

Run: `./gradlew :feature:products:impl:testReducerDebugUnitTest :feature:history:impl:testReducerDebugUnitTest --console=plain -q`
Expected: FAIL — compilation errors `Unresolved reference 'ProductsReducer'`, `'ProductsViewModel'`, `'HistoryReducer'` (the reducer source set is empty).

- [ ] **Step 5: Write the products list code**

`$PROD/reducer/$PP/list/ProductsContract.kt`:

```kotlin
package io.droidnest.android_mvi.feature.products.presentation.list

import androidx.compose.runtime.Immutable
import io.droidnest.android_mvi.core.presentation.text.UiText
import io.droidnest.android_mvi.feature.products.presentation.model.ProductUiModel
import kotlinx.collections.immutable.ImmutableList

@Immutable
data class ProductsUiState(
    val content: ProductsContentState = ProductsContentState.Loading,
    val userMessage: UiText? = null,
)

/** What the user did on the screen. Navigation is not an intent: the UI navigates directly. */
sealed interface ProductsUiIntent {
    data object RetryClicked : ProductsUiIntent
    data object RefreshPulled : ProductsUiIntent
    data object UserMessageShown : ProductsUiIntent
}

/** What happened, as input to [ProductsReducer]. Intents say what the user did; mutations say how state changes. */
internal sealed interface ProductsMutation {
    data object LoadStarted : ProductsMutation
    data object RefreshStarted : ProductsMutation
    data class ProductsLoaded(val products: ImmutableList<ProductUiModel>) : ProductsMutation
    data class LoadFailed(val message: UiText) : ProductsMutation
    data object MessageShown : ProductsMutation
}
```

`$PROD/reducer/$PP/list/ProductsReducer.kt`:

```kotlin
package io.droidnest.android_mvi.feature.products.presentation.list

/** Every state rule of the products screen, as one pure function: no coroutines, no I/O, no Android. */
internal object ProductsReducer {

    fun reduce(state: ProductsUiState, mutation: ProductsMutation): ProductsUiState = when (mutation) {
        ProductsMutation.LoadStarted -> state.copy(content = ProductsContentState.Loading)
        ProductsMutation.RefreshStarted -> when (val content = state.content) {
            is ProductsContentState.Success -> state.copy(content = content.copy(isRefreshing = true))
            else -> state.copy(content = ProductsContentState.Loading)
        }
        is ProductsMutation.ProductsLoaded -> state.copy(
            content = if (mutation.products.isEmpty()) {
                ProductsContentState.Empty
            } else {
                ProductsContentState.Success(mutation.products, isRefreshing = false)
            },
        )
        is ProductsMutation.LoadFailed -> when (val content = state.content) {
            // A failed refresh keeps the products on screen and reports the error as a message.
            is ProductsContentState.Success -> state.copy(
                content = content.copy(isRefreshing = false),
                userMessage = mutation.message,
            )
            else -> state.copy(content = ProductsContentState.Error(mutation.message))
        }
        ProductsMutation.MessageShown -> state.copy(userMessage = null)
    }
}
```

`$PROD/reducer/$PP/list/ProductsViewModel.kt`:

```kotlin
package io.droidnest.android_mvi.feature.products.presentation.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.droidnest.android_mvi.core.domain.DomainResult
import io.droidnest.android_mvi.core.presentation.format.MoneyTextFormatter
import io.droidnest.android_mvi.core.presentation.text.toUiText
import io.droidnest.android_mvi.feature.products.domain.repository.ProductsRepository
import io.droidnest.android_mvi.feature.products.presentation.mapper.toUiModel
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Turns intents into [ProductsMutation]s and does the async work between them; every state change
 * goes through [ProductsReducer], so this class holds no state rules of its own.
 */
@HiltViewModel
class ProductsViewModel @Inject constructor(
    private val productsRepository: ProductsRepository,
    private val moneyTextFormatter: MoneyTextFormatter,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProductsUiState())
    val uiState: StateFlow<ProductsUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    init {
        loadProducts()
    }

    fun onIntent(intent: ProductsUiIntent) {
        when (intent) {
            ProductsUiIntent.RetryClicked -> {
                dispatch(ProductsMutation.LoadStarted)
                loadProducts()
            }
            ProductsUiIntent.RefreshPulled -> {
                dispatch(ProductsMutation.RefreshStarted)
                loadProducts()
            }
            ProductsUiIntent.UserMessageShown -> dispatch(ProductsMutation.MessageShown)
        }
    }

    private fun loadProducts() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            val mutation = when (val result = productsRepository.fetchProducts()) {
                is DomainResult.Success -> ProductsMutation.ProductsLoaded(
                    result.data.map { it.toUiModel(moneyTextFormatter) }.toImmutableList(),
                )
                is DomainResult.Failure -> ProductsMutation.LoadFailed(result.error.toUiText())
            }
            dispatch(mutation)
        }
    }

    private fun dispatch(mutation: ProductsMutation) {
        _uiState.update { state -> ProductsReducer.reduce(state, mutation) }
    }
}
```

`$PROD/reducer/$PP/list/ProductsScreen.kt`: copy the `udf` screen, which fits this ViewModel's API exactly:

```bash
mkdir -p $PROD/reducer/$PP/list $PROD/reducer/$PP/detail $HIST/reducer/$HP
cp $PROD/udf/$PP/list/ProductsScreen.kt $PROD/reducer/$PP/list/ProductsScreen.kt
```

- [ ] **Step 6: Write the product detail code**

`$PROD/reducer/$PP/detail/ProductDetailContract.kt`:

```kotlin
package io.droidnest.android_mvi.feature.products.presentation.detail

import io.droidnest.android_mvi.core.presentation.text.UiText
import io.droidnest.android_mvi.feature.products.presentation.model.ProductDetailUiModel

sealed interface ProductDetailUiIntent {
    data object RetryClicked : ProductDetailUiIntent
}

/** What happened, as input to [ProductDetailReducer]. */
internal sealed interface ProductDetailMutation {
    data object LoadStarted : ProductDetailMutation
    data class Loaded(val product: ProductDetailUiModel) : ProductDetailMutation
    data class LoadFailed(val message: UiText, val canRetry: Boolean) : ProductDetailMutation
}
```

`$PROD/reducer/$PP/detail/ProductDetailReducer.kt`:

```kotlin
package io.droidnest.android_mvi.feature.products.presentation.detail

/** Pure state transitions of the detail screen. */
internal object ProductDetailReducer {

    // Every mutation replaces the whole state, so the previous state is never read; the parameter
    // stays so all reducers share one shape.
    @Suppress("UNUSED_PARAMETER")
    fun reduce(state: ProductDetailUiState, mutation: ProductDetailMutation): ProductDetailUiState = when (mutation) {
        ProductDetailMutation.LoadStarted -> ProductDetailUiState.Loading
        is ProductDetailMutation.Loaded -> ProductDetailUiState.Success(mutation.product)
        is ProductDetailMutation.LoadFailed -> ProductDetailUiState.Error(mutation.message, mutation.canRetry)
    }
}
```

`$PROD/reducer/$PP/detail/ProductDetailViewModel.kt`:

```kotlin
package io.droidnest.android_mvi.feature.products.presentation.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import io.droidnest.android_mvi.core.domain.DataError
import io.droidnest.android_mvi.core.domain.DomainResult
import io.droidnest.android_mvi.core.presentation.format.MoneyTextFormatter
import io.droidnest.android_mvi.core.presentation.text.toUiText
import io.droidnest.android_mvi.feature.history.api.ProductViewRecorder
import io.droidnest.android_mvi.feature.products.domain.model.ProductId
import io.droidnest.android_mvi.feature.products.domain.repository.ProductsRepository
import io.droidnest.android_mvi.feature.products.presentation.mapper.toDetailUiModel
import io.droidnest.android_mvi.feature.products.presentation.mapper.toProductView
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * State changes go through [ProductDetailReducer]; recording the view is a side effect, so it stays
 * here, after the `Loaded` mutation, and failed loads are never recorded.
 */
@HiltViewModel(assistedFactory = ProductDetailViewModel.Factory::class)
class ProductDetailViewModel @AssistedInject constructor(
    @Assisted private val productId: Int,
    private val productsRepository: ProductsRepository,
    private val productViewRecorder: ProductViewRecorder,
    private val moneyTextFormatter: MoneyTextFormatter,
) : ViewModel() {

    private val _uiState = MutableStateFlow<ProductDetailUiState>(ProductDetailUiState.Loading)
    val uiState: StateFlow<ProductDetailUiState> = _uiState.asStateFlow()

    init {
        loadProduct()
    }

    fun onIntent(intent: ProductDetailUiIntent) {
        when (intent) {
            ProductDetailUiIntent.RetryClicked -> {
                dispatch(ProductDetailMutation.LoadStarted)
                loadProduct()
            }
        }
    }

    private fun loadProduct() {
        viewModelScope.launch {
            when (val result = productsRepository.fetchProduct(ProductId(productId))) {
                is DomainResult.Success -> {
                    dispatch(ProductDetailMutation.Loaded(result.data.toDetailUiModel(moneyTextFormatter)))
                    productViewRecorder.recordView(result.data.toProductView())
                }
                is DomainResult.Failure -> dispatch(
                    ProductDetailMutation.LoadFailed(
                        message = result.error.toUiText(),
                        canRetry = result.error != DataError.NotFound,
                    ),
                )
            }
        }
    }

    private fun dispatch(mutation: ProductDetailMutation) {
        _uiState.update { state -> ProductDetailReducer.reduce(state, mutation) }
    }

    @AssistedFactory
    interface Factory {
        fun create(productId: Int): ProductDetailViewModel
    }
}
```

```bash
cp $PROD/udf/$PP/detail/ProductDetailScreen.kt $PROD/reducer/$PP/detail/ProductDetailScreen.kt
```

- [ ] **Step 7: Write the history code**

`$HIST/reducer/$HP/HistoryContract.kt`:

```kotlin
package io.droidnest.android_mvi.feature.history.presentation

import io.droidnest.android_mvi.feature.history.presentation.model.ViewedProductUiModel
import kotlinx.collections.immutable.ImmutableList

sealed interface HistoryUiIntent {
    data class RemoveClicked(val productId: Int) : HistoryUiIntent
    data object ClearAllClicked : HistoryUiIntent
}

/** What happened, as input to [HistoryReducer]. The database is the only source of change. */
internal sealed interface HistoryMutation {
    data class ViewedProductsChanged(val viewedProducts: ImmutableList<ViewedProductUiModel>) : HistoryMutation
}
```

`$HIST/reducer/$HP/HistoryReducer.kt`:

```kotlin
package io.droidnest.android_mvi.feature.history.presentation

/** Pure state transitions of the history screen. */
internal object HistoryReducer {

    // The database emits the full list each time, so the previous state is never read; the
    // parameter stays so all reducers share one shape.
    @Suppress("UNUSED_PARAMETER")
    fun reduce(state: HistoryUiState, mutation: HistoryMutation): HistoryUiState = when (mutation) {
        is HistoryMutation.ViewedProductsChanged ->
            if (mutation.viewedProducts.isEmpty()) HistoryUiState.Empty else HistoryUiState.Success(mutation.viewedProducts)
    }
}
```

`$HIST/reducer/$HP/HistoryViewModel.kt`:

```kotlin
package io.droidnest.android_mvi.feature.history.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.droidnest.android_mvi.core.presentation.format.DateTimeTextFormatter
import io.droidnest.android_mvi.core.presentation.format.MoneyTextFormatter
import io.droidnest.android_mvi.feature.history.domain.repository.HistoryRepository
import io.droidnest.android_mvi.feature.history.presentation.mapper.toUiModel
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.scan
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * The state is a fold of database emissions through [HistoryReducer]: `scan` is the reducer loop.
 * Removing or clearing only writes, and Room re-emits.
 */
@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val historyRepository: HistoryRepository,
    private val moneyTextFormatter: MoneyTextFormatter,
    private val dateTimeTextFormatter: DateTimeTextFormatter,
) : ViewModel() {

    val uiState: StateFlow<HistoryUiState> = historyRepository.observeViewedProducts()
        .map { viewedProducts ->
            HistoryMutation.ViewedProductsChanged(
                viewedProducts.map { it.toUiModel(moneyTextFormatter, dateTimeTextFormatter) }.toImmutableList(),
            )
        }
        .scan<HistoryMutation, HistoryUiState>(HistoryUiState.Loading) { state, mutation -> HistoryReducer.reduce(state, mutation) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = HistoryUiState.Loading,
        )

    fun onIntent(intent: HistoryUiIntent) {
        when (intent) {
            is HistoryUiIntent.RemoveClicked -> viewModelScope.launch { historyRepository.deleteViewedProduct(intent.productId) }
            HistoryUiIntent.ClearAllClicked -> viewModelScope.launch { historyRepository.deleteAll() }
        }
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
```

```bash
cp $HIST/udf/$HP/HistoryScreen.kt $HIST/reducer/$HP/HistoryScreen.kt
```

- [ ] **Step 8: Run the reducer flavor's tests**

Run: `./gradlew :feature:products:impl:testReducerDebugUnitTest :feature:history:impl:testReducerDebugUnitTest --console=plain -q`
Expected: exit 0.

- [ ] **Step 9: Build everything and run all tests**

Run: `./gradlew assembleDebug testDebugUnitTest --console=plain -q`
Expected: exit 0; `app/build/outputs/apk/reducer/debug/` contains an APK.

- [ ] **Step 10: Commit**

```bash
git add -A build-logic app feature
git commit -m "feat: add a reducer MVI flavor with pure reducers per screen"
```

---

### Task 3: `effect` flavor

**Files:**
- Modify: `MviFlavor.kt` (add `EFFECT`)
- Create: `app/src/effect/res/values/strings.xml`
- Create: `$PROD/effect/$PP/list/{ProductsContract,ProductsViewModel,ProductsScreen}.kt`
- Copy from `udf`: `$PROD/effect/$PP/detail/*`, `$HIST/effect/$HP/*`
- Test: `$PROD/testEffect/$PP/list/ProductsViewModelTest.kt`; copies of the `udf` detail and history tests

**Interfaces:**
- Consumes: Task 1's shared states and `ProductsContent`; `UiText.asString(resources: Resources)` from `core/presentation/text/UiText.kt`.
- Produces: `sealed interface ProductsUiEffect { data class ShowMessage(val message: UiText) }`; `ProductsViewModel.effects: Flow<ProductsUiEffect>`; `ProductsUiState(content)` has no `userMessage`; `ProductsUiIntent` has no `UserMessageShown`.

- [ ] **Step 1: Add the flavor**

In `MviFlavor.kt`, after `REDUCER("reducer"),`:

```kotlin
    EFFECT("effect"),
```

`app/src/effect/res/values/strings.xml`:

```xml
<resources>
    <string name="app_name">MVI · Effect</string>
</resources>
```

- [ ] **Step 2: Write the failing products test**

`$PROD/testEffect/$PP/list/ProductsViewModelTest.kt`:

```kotlin
package io.droidnest.android_mvi.feature.products.presentation.list

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import io.droidnest.android_mvi.core.domain.DataError
import io.droidnest.android_mvi.core.domain.DomainResult
import io.droidnest.android_mvi.core.domain.Money
import io.droidnest.android_mvi.core.presentation.format.MoneyTextFormatter
import io.droidnest.android_mvi.core.presentation.text.UiText
import io.droidnest.android_mvi.core.testing.MainDispatcherRule
import io.droidnest.android_mvi.feature.products.domain.aProduct
import io.droidnest.android_mvi.feature.products.domain.repository.FakeProductsRepository
import io.droidnest.android_mvi.feature.products.presentation.model.ProductUiModel
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test
import io.droidnest.android_mvi.core.presentation.R as CoreR

class ProductsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val productsRepository = FakeProductsRepository()
    private val moneyTextFormatter = MoneyTextFormatter { money -> "$${money.cents}c" }

    /** The ViewModel loads in `init`, so each test configures the fake before creating it. */
    private fun createSut() = ProductsViewModel(productsRepository = productsRepository, moneyTextFormatter = moneyTextFormatter)

    @Test
    fun `given request in flight, when created, then content is Loading`() {
        productsRepository.gate = CompletableDeferred()

        val sut = createSut()

        assertThat(sut.uiState.value).isEqualTo(ProductsUiState(content = ProductsContentState.Loading))
    }

    @Test
    fun `given products, when created, then shows them as ui models in api order`() {
        // Given
        productsRepository.productsResult = DomainResult.Success(
            listOf(aProduct(id = 2, title = "B", price = Money(250), thumbnailUrl = "b"), aProduct(id = 1, title = "A", price = Money(100), thumbnailUrl = "a")),
        )

        // When
        val sut = createSut()

        // Then
        val expected = ProductsContentState.Success(
            products = persistentListOf(
                ProductUiModel(id = 2, title = "B", subtitle = "Essence", price = "$250c", rating = "4.6", thumbnailUrl = "b"),
                ProductUiModel(id = 1, title = "A", subtitle = "Essence", price = "$100c", rating = "4.6", thumbnailUrl = "a"),
            ),
            isRefreshing = false,
        )
        assertThat(sut.uiState.value).isEqualTo(ProductsUiState(content = expected))
    }

    @Test
    fun `given no products, when created, then content is Empty`() {
        productsRepository.productsResult = DomainResult.Success(emptyList())

        val sut = createSut()

        assertThat(sut.uiState.value.content).isEqualTo(ProductsContentState.Empty)
    }

    @Test
    fun `given network failure, when created, then content is Error and no effect is sent`() = runTest {
        // Given
        productsRepository.productsResult = DomainResult.Failure(DataError.Network)

        // When
        val sut = createSut()

        // Then
        assertThat(sut.uiState.value.content).isEqualTo(ProductsContentState.Error(UiText(CoreR.string.common_error_network)))
        sut.effects.test { expectNoEvents() }
    }

    @Test
    fun `given error, when RetryClicked, then goes Loading then Success`() = runTest {
        // Given
        productsRepository.productsResult = DomainResult.Failure(DataError.Network)
        val sut = createSut()
        productsRepository.productsResult = DomainResult.Success(listOf(aProduct(id = 1)))
        val gate = CompletableDeferred<Unit>().also { productsRepository.gate = it }

        sut.uiState.test {
            assertThat(awaitItem().content).isInstanceOf(ProductsContentState.Error::class.java)

            // When
            sut.onIntent(ProductsUiIntent.RetryClicked)

            // Then
            assertThat(awaitItem().content).isEqualTo(ProductsContentState.Loading)
            gate.complete(Unit)
            assertThat(awaitItem().content).isInstanceOf(ProductsContentState.Success::class.java)
        }
    }

    @Test
    fun `given products shown, when RefreshPulled, then shows refreshing indicator while loading`() {
        // Given
        productsRepository.productsResult = DomainResult.Success(listOf(aProduct(id = 1)))
        val sut = createSut()
        productsRepository.gate = CompletableDeferred()

        // When
        sut.onIntent(ProductsUiIntent.RefreshPulled)

        // Then
        assertThat((sut.uiState.value.content as ProductsContentState.Success).isRefreshing).isTrue()
        assertThat(productsRepository.fetchProductsCount).isEqualTo(2)
    }

    @Test
    fun `given empty content, when RefreshPulled, then reloads from Loading`() {
        productsRepository.productsResult = DomainResult.Success(emptyList())
        val sut = createSut()
        productsRepository.gate = CompletableDeferred()

        sut.onIntent(ProductsUiIntent.RefreshPulled)

        assertThat(sut.uiState.value.content).isEqualTo(ProductsContentState.Loading)
    }

    @Test
    fun `given products shown, when refresh fails, then keeps products and sends a ShowMessage effect`() = runTest {
        // Given
        productsRepository.productsResult = DomainResult.Success(listOf(aProduct(id = 1)))
        val sut = createSut()
        val contentBeforeRefresh = sut.uiState.value.content
        productsRepository.productsResult = DomainResult.Failure(DataError.Server(503))

        // When: the effect is sent before anyone collects, like a screen that is stopped
        sut.onIntent(ProductsUiIntent.RefreshPulled)

        // Then: the buffered effect reaches the first collector, and state never holds the message
        sut.effects.test {
            assertThat(awaitItem()).isEqualTo(ProductsUiEffect.ShowMessage(UiText(CoreR.string.common_error_server, listOf(503))))
        }
        assertThat(sut.uiState.value).isEqualTo(ProductsUiState(content = contentBeforeRefresh))
    }

    @Test
    fun `given a message was delivered, when collected again, then it is not delivered twice`() = runTest {
        // Given
        productsRepository.productsResult = DomainResult.Success(listOf(aProduct(id = 1)))
        val sut = createSut()
        productsRepository.productsResult = DomainResult.Failure(DataError.Network)
        sut.onIntent(ProductsUiIntent.RefreshPulled)
        sut.effects.test { awaitItem() }

        // When / Then
        sut.effects.test { expectNoEvents() }
    }
}
```

Copy the unchanged detail and history tests (those screens have no one-off messages, so their `effect` code equals `udf`):

```bash
for d in list detail; do mkdir -p $PROD/testEffect/$PP/$d $PROD/effect/$PP/$d; done
mkdir -p $HIST/testEffect/$HP $HIST/effect/$HP
cp $PROD/testUdf/$PP/detail/ProductDetailViewModelTest.kt $PROD/testEffect/$PP/detail/
cp $HIST/testUdf/$HP/HistoryViewModelTest.kt $HIST/testEffect/$HP/
```

- [ ] **Step 3: Run to see it fail**

Run: `./gradlew :feature:products:impl:testEffectDebugUnitTest --console=plain -q`
Expected: FAIL — `Unresolved reference 'ProductsViewModel'` / `'ProductsUiEffect'`.

- [ ] **Step 4: Write the products list code**

`$PROD/effect/$PP/list/ProductsContract.kt`:

```kotlin
package io.droidnest.android_mvi.feature.products.presentation.list

import androidx.compose.runtime.Immutable
import io.droidnest.android_mvi.core.presentation.text.UiText

/** No message field: one-off messages are [ProductsUiEffect]s, never state. */
@Immutable
data class ProductsUiState(
    val content: ProductsContentState = ProductsContentState.Loading,
)

/** What the user did on the screen. Navigation is not an intent: the UI navigates directly. */
sealed interface ProductsUiIntent {
    data object RetryClicked : ProductsUiIntent
    data object RefreshPulled : ProductsUiIntent
}

/** One-off events for the screen, delivered once through a channel. */
sealed interface ProductsUiEffect {
    data class ShowMessage(val message: UiText) : ProductsUiEffect
}
```

`$PROD/effect/$PP/list/ProductsViewModel.kt`:

```kotlin
package io.droidnest.android_mvi.feature.products.presentation.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.droidnest.android_mvi.core.domain.DataError
import io.droidnest.android_mvi.core.domain.DomainResult
import io.droidnest.android_mvi.core.presentation.format.MoneyTextFormatter
import io.droidnest.android_mvi.core.presentation.text.toUiText
import io.droidnest.android_mvi.feature.products.domain.model.Product
import io.droidnest.android_mvi.feature.products.domain.repository.ProductsRepository
import io.droidnest.android_mvi.feature.products.presentation.mapper.toUiModel
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Classic MVI: state in a StateFlow, one-off messages in a buffered [Channel]. An effect sent while
 * the screen is stopped waits in the buffer and is delivered when the screen collects again; one
 * sent after the screen is gone for good is lost with the ViewModel. The state-held messages of the
 * other flavors do not have that gap, at the cost of a `UserMessageShown` round trip.
 */
@HiltViewModel
class ProductsViewModel @Inject constructor(
    private val productsRepository: ProductsRepository,
    private val moneyTextFormatter: MoneyTextFormatter,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProductsUiState())
    val uiState: StateFlow<ProductsUiState> = _uiState.asStateFlow()

    private val _effects = Channel<ProductsUiEffect>(Channel.BUFFERED)
    val effects: Flow<ProductsUiEffect> = _effects.receiveAsFlow()

    private var loadJob: Job? = null

    init {
        loadProducts()
    }

    fun onIntent(intent: ProductsUiIntent) {
        when (intent) {
            ProductsUiIntent.RetryClicked -> retry()
            ProductsUiIntent.RefreshPulled -> refresh()
        }
    }

    private fun retry() {
        _uiState.update { it.copy(content = ProductsContentState.Loading) }
        loadProducts()
    }

    private fun refresh() {
        val content = _uiState.value.content
        if (content !is ProductsContentState.Success) return retry()
        _uiState.update { it.copy(content = content.copy(isRefreshing = true)) }
        loadProducts()
    }

    private fun loadProducts() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            when (val result = productsRepository.fetchProducts()) {
                is DomainResult.Success -> onProductsLoaded(result.data)
                is DomainResult.Failure -> onProductsFailed(result.error)
            }
        }
    }

    private fun onProductsLoaded(products: List<Product>) {
        val content = if (products.isEmpty()) {
            ProductsContentState.Empty
        } else {
            ProductsContentState.Success(products.map { it.toUiModel(moneyTextFormatter) }.toImmutableList(), isRefreshing = false)
        }
        _uiState.update { it.copy(content = content) }
    }

    /** A failed refresh keeps the products on screen and reports the error as an effect. */
    private suspend fun onProductsFailed(error: DataError) {
        val message = error.toUiText()
        val content = _uiState.value.content
        if (content is ProductsContentState.Success) {
            _uiState.update { it.copy(content = content.copy(isRefreshing = false)) }
            _effects.send(ProductsUiEffect.ShowMessage(message))
        } else {
            _uiState.update { it.copy(content = ProductsContentState.Error(message)) }
        }
    }
}
```

`$PROD/effect/$PP/list/ProductsScreen.kt`:

```kotlin
package io.droidnest.android_mvi.feature.products.presentation.list

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import io.droidnest.android_mvi.core.presentation.text.asString

@Composable
internal fun ProductsScreen(
    onNavigateToProductDetail: (productId: Int) -> Unit,
    onNavigateToHistory: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ProductsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val resources = LocalResources.current
    val lifecycleOwner = LocalLifecycleOwner.current

    // Effects are collected only while started; one sent while stopped waits in the channel buffer.
    LaunchedEffect(viewModel, lifecycleOwner) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.effects.collect { effect ->
                when (effect) {
                    is ProductsUiEffect.ShowMessage -> snackbarHostState.showSnackbar(effect.message.asString(resources))
                }
            }
        }
    }

    ProductsContent(
        content = uiState.content,
        snackbarHostState = snackbarHostState,
        onRetryClick = { viewModel.onIntent(ProductsUiIntent.RetryClicked) },
        onRefresh = { viewModel.onIntent(ProductsUiIntent.RefreshPulled) },
        onProductClick = onNavigateToProductDetail,
        onHistoryClick = onNavigateToHistory,
        modifier = modifier,
    )
}
```

Copy detail and history main code from `udf` (no one-off messages on those screens):

```bash
cp $PROD/udf/$PP/detail/*.kt $PROD/effect/$PP/detail/
cp $HIST/udf/$HP/*.kt $HIST/effect/$HP/
```

- [ ] **Step 5: Run the effect flavor's tests**

Run: `./gradlew :feature:products:impl:testEffectDebugUnitTest :feature:history:impl:testEffectDebugUnitTest --console=plain -q`
Expected: exit 0.

- [ ] **Step 6: Build everything and run all tests**

Run: `./gradlew assembleDebug testDebugUnitTest --console=plain -q`
Expected: exit 0.

- [ ] **Step 7: Commit**

```bash
git add -A build-logic app feature
git commit -m "feat: add an effect MVI flavor that sends one-off messages through a channel"
```

---

### Task 4: `orbit` flavor

**Files:**
- Modify: `MviFlavor.kt` (add `ORBIT`), `gradle/libs.versions.toml`, `feature/products/impl/build.gradle.kts`, `feature/history/impl/build.gradle.kts`
- Create: `app/src/orbit/res/values/strings.xml`
- Create: `$PROD/orbit/$PP/list/{ProductsContract,ProductsViewModel,ProductsScreen}.kt`, `$PROD/orbit/$PP/detail/{ProductDetailContract,ProductDetailViewModel,ProductDetailScreen}.kt`, `$HIST/orbit/$HP/{HistoryContract,HistoryViewModel,HistoryScreen}.kt`
- Test: `$PROD/testOrbit/$PP/list/ProductsViewModelTest.kt`, `$PROD/testOrbit/$PP/detail/ProductDetailViewModelTest.kt`, `$HIST/testOrbit/$HP/HistoryViewModelTest.kt`

**Interfaces:**
- Consumes: Task 1's shared states and `*Content`; `UiText.asString(resources)`.
- Produces: `ProductsViewModel : OrbitContainerHost<ProductsUiState, ProductsUiState, ProductsSideEffect>`; `ProductDetailViewModel : OrbitContainerHost<ProductDetailUiState, ProductDetailUiState, Nothing>`; `HistoryViewModel : OrbitContainerHost<HistoryUiState, HistoryUiState, Nothing>`; each keeps `fun onIntent(intent: …)`.

Orbit 12.0.1 facts used below (verified against its sources): `org.orbitmvi.orbit.OrbitContainerHost<INTERNAL, EXTERNAL, SE>`; `org.orbitmvi.orbit.viewmodel.orbitContainer(initialState) { onCreate }` creates the container lazily and runs `onCreate` on first access; `intent { }` returns a `Job`; inside it `reduce { state.copy(…) }`, `postSideEffect(…)`, `repeatOnSubscription { }`. Compose: `org.orbitmvi.orbit.compose.collectAsState()` / `collectSideEffect { }`. Tests: `org.orbitmvi.orbit.test.testWithInternalState(testScope) { runOnCreate(); expectInternalState(…); awaitInternalState(); expectSideEffect(…); expectNoItems() }`; it checks the initial state automatically and, after the block, waits up to 1 s for every intent to finish — so a test whose `onCreate` collects an endless flow must `cancel()` the `Job` returned by `runOnCreate()`.

- [ ] **Step 1: Add the flavor and its dependencies**

In `MviFlavor.kt`, after `EFFECT("effect"),`:

```kotlin
    ORBIT("orbit"),
```

`app/src/orbit/res/values/strings.xml`:

```xml
<resources>
    <string name="app_name">MVI · Orbit</string>
</resources>
```

In `gradle/libs.versions.toml`, `[versions]` after `coil = "3.4.0"`:

```toml
orbit = "12.0.1"
```

`[libraries]` after the `coil-network-okhttp` line:

```toml
orbit-viewmodel = { group = "org.orbit-mvi", name = "orbit-viewmodel", version.ref = "orbit" }
orbit-compose = { group = "org.orbit-mvi", name = "orbit-compose", version.ref = "orbit" }
orbit-test = { group = "org.orbit-mvi", name = "orbit-test", version.ref = "orbit" }
```

Append to the `dependencies { }` block of both `feature/products/impl/build.gradle.kts` and `feature/history/impl/build.gradle.kts`:

```kotlin

    "orbitImplementation"(libs.orbit.viewmodel)
    "orbitImplementation"(libs.orbit.compose)
    "testOrbitImplementation"(libs.orbit.test)
```

- [ ] **Step 2: Write the failing products test**

`$PROD/testOrbit/$PP/list/ProductsViewModelTest.kt`:

```kotlin
package io.droidnest.android_mvi.feature.products.presentation.list

import com.google.common.truth.Truth.assertThat
import io.droidnest.android_mvi.core.domain.DataError
import io.droidnest.android_mvi.core.domain.DomainResult
import io.droidnest.android_mvi.core.domain.Money
import io.droidnest.android_mvi.core.presentation.format.MoneyTextFormatter
import io.droidnest.android_mvi.core.presentation.text.UiText
import io.droidnest.android_mvi.core.testing.MainDispatcherRule
import io.droidnest.android_mvi.feature.products.domain.aProduct
import io.droidnest.android_mvi.feature.products.domain.repository.FakeProductsRepository
import io.droidnest.android_mvi.feature.products.presentation.model.ProductUiModel
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test
import org.orbitmvi.orbit.test.testWithInternalState
import io.droidnest.android_mvi.core.presentation.R as CoreR

/**
 * Orbit's test DSL: `runOnCreate()` starts the first load, each `expectInternalState` consumes one
 * state emission, and the initial state is asserted automatically. Any intermediate state that a
 * test asserts is held open with the repository gate, so no emission is conflated away.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class ProductsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val productsRepository = FakeProductsRepository()

    private fun createSut() = ProductsViewModel(
        productsRepository = productsRepository,
        moneyTextFormatter = MoneyTextFormatter { money -> "$${money.cents}c" },
    )

    private val serverError503 = UiText(CoreR.string.common_error_server, listOf(503))

    @Test
    fun `given request in flight, when created, then content stays Loading until the response`() = runTest {
        // Given
        val gate = CompletableDeferred<Unit>().also { productsRepository.gate = it }
        productsRepository.productsResult = DomainResult.Success(listOf(aProduct(id = 1)))

        createSut().testWithInternalState(this) {
            // When
            runOnCreate()
            runCurrent()

            // Then
            expectNoItems()
            gate.complete(Unit)
            assertThat(awaitInternalState().content).isInstanceOf(ProductsContentState.Success::class.java)
        }
    }

    @Test
    fun `given products, when created, then shows them as ui models in api order`() = runTest {
        // Given
        productsRepository.productsResult = DomainResult.Success(
            listOf(aProduct(id = 2, title = "B", price = Money(250), thumbnailUrl = "b"), aProduct(id = 1, title = "A", price = Money(100), thumbnailUrl = "a")),
        )
        val expected = ProductsContentState.Success(
            products = persistentListOf(
                ProductUiModel(id = 2, title = "B", subtitle = "Essence", price = "$250c", rating = "4.6", thumbnailUrl = "b"),
                ProductUiModel(id = 1, title = "A", subtitle = "Essence", price = "$100c", rating = "4.6", thumbnailUrl = "a"),
            ),
            isRefreshing = false,
        )

        createSut().testWithInternalState(this) {
            // When
            runOnCreate()

            // Then
            expectInternalState(ProductsUiState(content = expected))
        }
    }

    @Test
    fun `given products, when created, then fetches once`() = runTest {
        productsRepository.productsResult = DomainResult.Success(listOf(aProduct(id = 1)))

        createSut().testWithInternalState(this) {
            runOnCreate()
            awaitInternalState()
        }

        assertThat(productsRepository.fetchProductsCount).isEqualTo(1)
    }

    @Test
    fun `given no products, when created, then content is Empty`() = runTest {
        productsRepository.productsResult = DomainResult.Success(emptyList())

        createSut().testWithInternalState(this) {
            runOnCreate()
            expectInternalState(ProductsUiState(content = ProductsContentState.Empty))
        }
    }

    @Test
    fun `given network failure, when created, then content is Error with network message`() = runTest {
        productsRepository.productsResult = DomainResult.Failure(DataError.Network)

        createSut().testWithInternalState(this) {
            runOnCreate()
            expectInternalState(ProductsUiState(content = ProductsContentState.Error(UiText(CoreR.string.common_error_network))))
        }
    }

    @Test
    fun `given error, when RetryClicked, then goes Loading then Success`() = runTest {
        // Given
        productsRepository.productsResult = DomainResult.Failure(DataError.Network)

        createSut().testWithInternalState(this) {
            runOnCreate()
            awaitInternalState()
            productsRepository.productsResult = DomainResult.Success(listOf(aProduct(id = 1)))
            val gate = CompletableDeferred<Unit>().also { productsRepository.gate = it }

            // When
            containerHost.onIntent(ProductsUiIntent.RetryClicked)

            // Then
            expectInternalState(ProductsUiState(content = ProductsContentState.Loading))
            gate.complete(Unit)
            assertThat(awaitInternalState().content).isInstanceOf(ProductsContentState.Success::class.java)
        }
    }

    @Test
    fun `given products shown, when RefreshPulled, then shows refreshing indicator while loading`() = runTest {
        // Given
        productsRepository.productsResult = DomainResult.Success(listOf(aProduct(id = 1)))

        createSut().testWithInternalState(this) {
            runOnCreate()
            val shown = awaitInternalState()
            val gate = CompletableDeferred<Unit>().also { productsRepository.gate = it }

            // When
            containerHost.onIntent(ProductsUiIntent.RefreshPulled)

            // Then
            expectInternalState { copy(content = (content as ProductsContentState.Success).copy(isRefreshing = true)) }
            gate.complete(Unit)
            expectInternalState(shown)
        }
    }

    @Test
    fun `given empty content, when RefreshPulled, then reloads from Loading`() = runTest {
        productsRepository.productsResult = DomainResult.Success(emptyList())

        createSut().testWithInternalState(this) {
            runOnCreate()
            awaitInternalState()
            val gate = CompletableDeferred<Unit>().also { productsRepository.gate = it }

            containerHost.onIntent(ProductsUiIntent.RefreshPulled)

            expectInternalState(ProductsUiState(content = ProductsContentState.Loading))
            gate.complete(Unit)
            expectInternalState(ProductsUiState(content = ProductsContentState.Empty))
        }
    }

    @Test
    fun `given products shown, when refresh fails, then keeps products and posts one ShowMessage side effect`() = runTest {
        // Given
        productsRepository.productsResult = DomainResult.Success(listOf(aProduct(id = 1)))

        createSut().testWithInternalState(this) {
            runOnCreate()
            val shown = awaitInternalState()
            productsRepository.productsResult = DomainResult.Failure(DataError.Server(503))
            val gate = CompletableDeferred<Unit>().also { productsRepository.gate = it }

            // When
            containerHost.onIntent(ProductsUiIntent.RefreshPulled)

            // Then
            expectInternalState { copy(content = (content as ProductsContentState.Success).copy(isRefreshing = true)) }
            gate.complete(Unit)
            expectInternalState(shown)
            expectSideEffect(ProductsSideEffect.ShowMessage(serverError503))
            expectNoItems()
        }
    }
}
```

- [ ] **Step 3: Write the failing detail and history tests**

`$PROD/testOrbit/$PP/detail/ProductDetailViewModelTest.kt`:

```kotlin
package io.droidnest.android_mvi.feature.products.presentation.detail

import com.google.common.truth.Truth.assertThat
import io.droidnest.android_mvi.core.domain.DataError
import io.droidnest.android_mvi.core.domain.DomainResult
import io.droidnest.android_mvi.core.domain.Money
import io.droidnest.android_mvi.core.presentation.format.MoneyTextFormatter
import io.droidnest.android_mvi.core.presentation.text.UiText
import io.droidnest.android_mvi.core.testing.MainDispatcherRule
import io.droidnest.android_mvi.feature.history.api.ProductView
import io.droidnest.android_mvi.feature.products.domain.aProduct
import io.droidnest.android_mvi.feature.products.domain.model.ProductId
import io.droidnest.android_mvi.feature.products.domain.repository.FakeProductsRepository
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test
import org.orbitmvi.orbit.test.testWithInternalState
import io.droidnest.android_mvi.core.presentation.R as CoreR

@OptIn(ExperimentalCoroutinesApi::class)
class ProductDetailViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val productsRepository = FakeProductsRepository()
    private val productViewRecorder = FakeProductViewRecorder()

    private fun createSut(productId: Int = 3) = ProductDetailViewModel(
        productId = productId,
        productsRepository = productsRepository,
        productViewRecorder = productViewRecorder,
        moneyTextFormatter = MoneyTextFormatter { money -> "$${money.cents}c" },
    )

    @Test
    fun `given request in flight, when created, then state stays Loading until the response`() = runTest {
        val gate = CompletableDeferred<Unit>().also { productsRepository.gate = it }

        createSut().testWithInternalState(this) {
            runOnCreate()
            runCurrent()

            expectNoItems()
            gate.complete(Unit)
            awaitInternalState()
        }
    }

    @Test
    fun `when created, then fetches the product of the route argument`() = runTest {
        createSut(productId = 42).testWithInternalState(this) {
            runOnCreate()
            awaitInternalState()
        }

        assertThat(productsRepository.fetchedProductIds).containsExactly(ProductId(42))
    }

    @Test
    fun `given product exists, when created, then shows it and records the view`() = runTest {
        // Given
        productsRepository.productResult = DomainResult.Success(aProduct(id = 3, title = "Lamp", price = Money(1_999), thumbnailUrl = "thumb"))

        createSut().testWithInternalState(this) {
            // When
            runOnCreate()

            // Then
            val state = awaitInternalState() as ProductDetailUiState.Success
            assertThat(state.product.title).isEqualTo("Lamp")
            assertThat(state.product.price).isEqualTo("$1999c")
        }
        assertThat(productViewRecorder.recordedProductViews).containsExactly(
            ProductView(productId = 3, title = "Lamp", thumbnailUrl = "thumb", price = Money(1_999)),
        )
    }

    @Test
    fun `given load fails, when created, then nothing is recorded`() = runTest {
        productsRepository.productResult = DomainResult.Failure(DataError.Network)

        createSut().testWithInternalState(this) {
            runOnCreate()
            awaitInternalState()
        }

        assertThat(productViewRecorder.recordedProductViews).isEmpty()
    }

    @Test
    fun `given product does not exist, when created, then shows not found without retry`() = runTest {
        productsRepository.productResult = DomainResult.Failure(DataError.NotFound)

        createSut().testWithInternalState(this) {
            runOnCreate()
            expectInternalState(ProductDetailUiState.Error(UiText(CoreR.string.common_error_not_found), canRetry = false))
        }
    }

    @Test
    fun `given network failure, when created, then shows network error with retry`() = runTest {
        productsRepository.productResult = DomainResult.Failure(DataError.Network)

        createSut().testWithInternalState(this) {
            runOnCreate()
            expectInternalState(ProductDetailUiState.Error(UiText(CoreR.string.common_error_network), canRetry = true))
        }
    }

    @Test
    fun `given error, when RetryClicked, then goes Loading then Success`() = runTest {
        // Given
        productsRepository.productResult = DomainResult.Failure(DataError.Server(500))

        createSut().testWithInternalState(this) {
            runOnCreate()
            awaitInternalState()
            productsRepository.productResult = DomainResult.Success(aProduct(id = 3))
            val gate = CompletableDeferred<Unit>().also { productsRepository.gate = it }

            // When
            containerHost.onIntent(ProductDetailUiIntent.RetryClicked)

            // Then
            expectInternalState(ProductDetailUiState.Loading)
            gate.complete(Unit)
            assertThat(awaitInternalState()).isInstanceOf(ProductDetailUiState.Success::class.java)
        }
    }
}
```

`$HIST/testOrbit/$HP/HistoryViewModelTest.kt`:

```kotlin
package io.droidnest.android_mvi.feature.history.presentation

import com.google.common.truth.Truth.assertThat
import io.droidnest.android_mvi.core.presentation.format.DateTimeTextFormatter
import io.droidnest.android_mvi.core.presentation.format.MoneyTextFormatter
import io.droidnest.android_mvi.core.testing.MainDispatcherRule
import io.droidnest.android_mvi.feature.history.domain.aViewedProduct
import io.droidnest.android_mvi.feature.history.domain.repository.FakeHistoryRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test
import org.orbitmvi.orbit.test.testWithInternalState

/**
 * `onCreate` collects the database forever, and Orbit's test waits for every intent to finish, so
 * each test cancels the job returned by `runOnCreate()` once it has checked what it needs.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class HistoryViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private fun createSut(historyRepository: FakeHistoryRepository) = HistoryViewModel(
        historyRepository = historyRepository,
        moneyTextFormatter = MoneyTextFormatter { money -> "$${money.cents}c" },
        dateTimeTextFormatter = DateTimeTextFormatter { millis -> "at $millis" },
    )

    private fun HistoryUiState.productIds(): List<Int> = (this as HistoryUiState.Success).viewedProducts.map { it.productId }

    @Test
    fun `given database has not emitted yet, when observed, then state stays Loading`() = runTest {
        createSut(FakeHistoryRepository(initial = null)).testWithInternalState(this) {
            val observation = runOnCreate()
            runCurrent()

            expectNoItems()
            observation.cancel()
        }
    }

    @Test
    fun `given no viewed products, when observed, then state is Empty`() = runTest {
        createSut(FakeHistoryRepository(initial = emptyList())).testWithInternalState(this) {
            val observation = runOnCreate()

            expectInternalState(HistoryUiState.Empty)
            observation.cancel()
        }
    }

    @Test
    fun `given viewed products, when observed, then shows them most recent first`() = runTest {
        // Given
        val viewed = listOf(aViewedProduct(productId = 1, viewedAtMillis = 10L), aViewedProduct(productId = 2, viewedAtMillis = 20L))

        createSut(FakeHistoryRepository(initial = viewed)).testWithInternalState(this) {
            // When
            val observation = runOnCreate()

            // Then
            assertThat(awaitInternalState().productIds()).containsExactly(2, 1).inOrder()
            observation.cancel()
        }
    }

    @Test
    fun `given viewed products, when RemoveClicked, then only that product disappears`() = runTest {
        createSut(FakeHistoryRepository(initial = listOf(aViewedProduct(productId = 1), aViewedProduct(productId = 2)))).testWithInternalState(this) {
            // Given
            val observation = runOnCreate()
            awaitInternalState()

            // When
            containerHost.onIntent(HistoryUiIntent.RemoveClicked(productId = 1))

            // Then
            assertThat(awaitInternalState().productIds()).containsExactly(2)
            observation.cancel()
        }
    }

    @Test
    fun `given viewed products, when ClearAllClicked, then state is Empty`() = runTest {
        createSut(FakeHistoryRepository(initial = listOf(aViewedProduct(productId = 1), aViewedProduct(productId = 2)))).testWithInternalState(this) {
            // Given
            val observation = runOnCreate()
            awaitInternalState()

            // When
            containerHost.onIntent(HistoryUiIntent.ClearAllClicked)

            // Then
            expectInternalState(HistoryUiState.Empty)
            observation.cancel()
        }
    }
}
```

- [ ] **Step 4: Run to see them fail**

Run: `./gradlew :feature:products:impl:testOrbitDebugUnitTest :feature:history:impl:testOrbitDebugUnitTest --console=plain -q`
Expected: FAIL — `Unresolved reference 'ProductsViewModel'`, `'ProductDetailViewModel'`, `'HistoryViewModel'`.

- [ ] **Step 5: Write the products list code**

`$PROD/orbit/$PP/list/ProductsContract.kt`:

```kotlin
package io.droidnest.android_mvi.feature.products.presentation.list

import androidx.compose.runtime.Immutable
import io.droidnest.android_mvi.core.presentation.text.UiText

/** No message field: one-off messages are Orbit side effects. */
@Immutable
data class ProductsUiState(
    val content: ProductsContentState = ProductsContentState.Loading,
)

/** What the user did on the screen. Navigation is not an intent: the UI navigates directly. */
sealed interface ProductsUiIntent {
    data object RetryClicked : ProductsUiIntent
    data object RefreshPulled : ProductsUiIntent
}

sealed interface ProductsSideEffect {
    data class ShowMessage(val message: UiText) : ProductsSideEffect
}
```

`$PROD/orbit/$PP/list/ProductsViewModel.kt`:

```kotlin
package io.droidnest.android_mvi.feature.products.presentation.list

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import io.droidnest.android_mvi.core.domain.DomainResult
import io.droidnest.android_mvi.core.presentation.format.MoneyTextFormatter
import io.droidnest.android_mvi.core.presentation.text.UiText
import io.droidnest.android_mvi.core.presentation.text.toUiText
import io.droidnest.android_mvi.feature.products.domain.model.Product
import io.droidnest.android_mvi.feature.products.domain.repository.ProductsRepository
import io.droidnest.android_mvi.feature.products.presentation.mapper.toUiModel
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.Job
import org.orbitmvi.orbit.OrbitContainerHost
import org.orbitmvi.orbit.syntax.Syntax
import org.orbitmvi.orbit.viewmodel.orbitContainer
import javax.inject.Inject

/**
 * Orbit owns the state and the side-effect channel: each intent is an `intent { }` block that
 * `reduce`s state and posts one-off messages with `postSideEffect`. The first load is the
 * container's `onCreate`, run the first time the screen reads the container.
 */
@HiltViewModel
class ProductsViewModel @Inject constructor(
    private val productsRepository: ProductsRepository,
    private val moneyTextFormatter: MoneyTextFormatter,
) : ViewModel(), OrbitContainerHost<ProductsUiState, ProductsUiState, ProductsSideEffect> {

    override val container = orbitContainer<ProductsUiState, ProductsSideEffect>(ProductsUiState()) { loadProducts() }

    private var loadJob: Job? = null

    fun onIntent(intent: ProductsUiIntent) {
        when (intent) {
            ProductsUiIntent.RetryClicked -> retry()
            ProductsUiIntent.RefreshPulled -> refresh()
        }
    }

    private fun retry() = relaunchLoad {
        reduce { state.copy(content = ProductsContentState.Loading) }
        loadProducts()
    }

    private fun refresh() = relaunchLoad {
        reduce {
            val content = state.content
            state.copy(content = if (content is ProductsContentState.Success) content.copy(isRefreshing = true) else ProductsContentState.Loading)
        }
        loadProducts()
    }

    /** A new load replaces the one in flight, so a slow earlier response cannot overwrite a newer one. */
    private fun relaunchLoad(block: suspend Syntax<ProductsUiState, ProductsSideEffect>.() -> Unit) {
        loadJob?.cancel()
        loadJob = intent(transformer = block)
    }

    private suspend fun Syntax<ProductsUiState, ProductsSideEffect>.loadProducts() {
        when (val result = productsRepository.fetchProducts()) {
            is DomainResult.Success -> reduce { state.copy(content = result.data.toContentState()) }
            is DomainResult.Failure -> onProductsFailed(result.error.toUiText())
        }
    }

    private fun List<Product>.toContentState(): ProductsContentState = if (isEmpty()) {
        ProductsContentState.Empty
    } else {
        ProductsContentState.Success(map { it.toUiModel(moneyTextFormatter) }.toImmutableList(), isRefreshing = false)
    }

    /** A failed refresh keeps the products on screen and reports the error as a side effect. */
    private suspend fun Syntax<ProductsUiState, ProductsSideEffect>.onProductsFailed(message: UiText) {
        val content = state.content
        if (content is ProductsContentState.Success) {
            reduce { state.copy(content = content.copy(isRefreshing = false)) }
            postSideEffect(ProductsSideEffect.ShowMessage(message))
        } else {
            reduce { state.copy(content = ProductsContentState.Error(message)) }
        }
    }
}
```

`$PROD/orbit/$PP/list/ProductsScreen.kt`:

```kotlin
package io.droidnest.android_mvi.feature.products.presentation.list

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import io.droidnest.android_mvi.core.presentation.text.asString
import org.orbitmvi.orbit.compose.collectAsState
import org.orbitmvi.orbit.compose.collectSideEffect

@Composable
internal fun ProductsScreen(
    onNavigateToProductDetail: (productId: Int) -> Unit,
    onNavigateToHistory: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ProductsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val resources = LocalResources.current

    // Orbit collects side effects only while the screen is started.
    viewModel.collectSideEffect { sideEffect ->
        when (sideEffect) {
            is ProductsSideEffect.ShowMessage -> snackbarHostState.showSnackbar(sideEffect.message.asString(resources))
        }
    }

    ProductsContent(
        content = uiState.content,
        snackbarHostState = snackbarHostState,
        onRetryClick = { viewModel.onIntent(ProductsUiIntent.RetryClicked) },
        onRefresh = { viewModel.onIntent(ProductsUiIntent.RefreshPulled) },
        onProductClick = onNavigateToProductDetail,
        onHistoryClick = onNavigateToHistory,
        modifier = modifier,
    )
}
```

- [ ] **Step 6: Write the product detail code**

`$PROD/orbit/$PP/detail/ProductDetailContract.kt`:

```kotlin
package io.droidnest.android_mvi.feature.products.presentation.detail

sealed interface ProductDetailUiIntent {
    data object RetryClicked : ProductDetailUiIntent
}
```

`$PROD/orbit/$PP/detail/ProductDetailViewModel.kt`:

```kotlin
package io.droidnest.android_mvi.feature.products.presentation.detail

import androidx.lifecycle.ViewModel
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import io.droidnest.android_mvi.core.domain.DataError
import io.droidnest.android_mvi.core.domain.DomainResult
import io.droidnest.android_mvi.core.presentation.format.MoneyTextFormatter
import io.droidnest.android_mvi.core.presentation.text.toUiText
import io.droidnest.android_mvi.feature.history.api.ProductViewRecorder
import io.droidnest.android_mvi.feature.products.domain.model.ProductId
import io.droidnest.android_mvi.feature.products.domain.repository.ProductsRepository
import io.droidnest.android_mvi.feature.products.presentation.mapper.toDetailUiModel
import io.droidnest.android_mvi.feature.products.presentation.mapper.toProductView
import org.orbitmvi.orbit.OrbitContainerHost
import org.orbitmvi.orbit.syntax.Syntax
import org.orbitmvi.orbit.viewmodel.orbitContainer

/** No one-off messages on this screen, so the side-effect type is `Nothing`. */
@HiltViewModel(assistedFactory = ProductDetailViewModel.Factory::class)
class ProductDetailViewModel @AssistedInject constructor(
    @Assisted private val productId: Int,
    private val productsRepository: ProductsRepository,
    private val productViewRecorder: ProductViewRecorder,
    private val moneyTextFormatter: MoneyTextFormatter,
) : ViewModel(), OrbitContainerHost<ProductDetailUiState, ProductDetailUiState, Nothing> {

    override val container = orbitContainer<ProductDetailUiState, Nothing>(ProductDetailUiState.Loading) { loadProduct() }

    fun onIntent(intent: ProductDetailUiIntent) {
        when (intent) {
            ProductDetailUiIntent.RetryClicked -> retry()
        }
    }

    private fun retry() {
        intent {
            reduce { ProductDetailUiState.Loading }
            loadProduct()
        }
    }

    private suspend fun Syntax<ProductDetailUiState, Nothing>.loadProduct() {
        when (val result = productsRepository.fetchProduct(ProductId(productId))) {
            is DomainResult.Success -> {
                reduce { ProductDetailUiState.Success(result.data.toDetailUiModel(moneyTextFormatter)) }
                productViewRecorder.recordView(result.data.toProductView())
            }
            is DomainResult.Failure -> reduce {
                ProductDetailUiState.Error(message = result.error.toUiText(), canRetry = result.error != DataError.NotFound)
            }
        }
    }

    @AssistedFactory
    interface Factory {
        fun create(productId: Int): ProductDetailViewModel
    }
}
```

`$PROD/orbit/$PP/detail/ProductDetailScreen.kt`:

```kotlin
package io.droidnest.android_mvi.feature.products.presentation.detail

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import org.orbitmvi.orbit.compose.collectAsState

@Composable
internal fun ProductDetailScreen(
    productId: Int,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ProductDetailViewModel = hiltViewModel<ProductDetailViewModel, ProductDetailViewModel.Factory>(
        creationCallback = { factory -> factory.create(productId) },
    ),
) {
    val uiState by viewModel.collectAsState()

    ProductDetailContent(
        uiState = uiState,
        onRetryClick = { viewModel.onIntent(ProductDetailUiIntent.RetryClicked) },
        onBackClick = onNavigateBack,
        modifier = modifier,
    )
}
```

- [ ] **Step 7: Write the history code**

`$HIST/orbit/$HP/HistoryContract.kt`:

```kotlin
package io.droidnest.android_mvi.feature.history.presentation

sealed interface HistoryUiIntent {
    data class RemoveClicked(val productId: Int) : HistoryUiIntent
    data object ClearAllClicked : HistoryUiIntent
}
```

`$HIST/orbit/$HP/HistoryViewModel.kt`:

```kotlin
package io.droidnest.android_mvi.feature.history.presentation

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import io.droidnest.android_mvi.core.presentation.format.DateTimeTextFormatter
import io.droidnest.android_mvi.core.presentation.format.MoneyTextFormatter
import io.droidnest.android_mvi.feature.history.domain.model.ViewedProduct
import io.droidnest.android_mvi.feature.history.domain.repository.HistoryRepository
import io.droidnest.android_mvi.feature.history.presentation.mapper.toUiModel
import kotlinx.collections.immutable.toImmutableList
import org.orbitmvi.orbit.OrbitContainerHost
import org.orbitmvi.orbit.syntax.Syntax
import org.orbitmvi.orbit.viewmodel.orbitContainer
import javax.inject.Inject

/**
 * The database is observed inside `repeatOnSubscription`, so it is collected only while the screen
 * collects state — Orbit's counterpart of `WhileSubscribed`. Removing or clearing only writes.
 */
@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val historyRepository: HistoryRepository,
    private val moneyTextFormatter: MoneyTextFormatter,
    private val dateTimeTextFormatter: DateTimeTextFormatter,
) : ViewModel(), OrbitContainerHost<HistoryUiState, HistoryUiState, Nothing> {

    override val container = orbitContainer<HistoryUiState, Nothing>(HistoryUiState.Loading) { observeViewedProducts() }

    fun onIntent(intent: HistoryUiIntent) {
        when (intent) {
            is HistoryUiIntent.RemoveClicked -> remove(intent.productId)
            HistoryUiIntent.ClearAllClicked -> clearAll()
        }
    }

    private fun remove(productId: Int) {
        intent { historyRepository.deleteViewedProduct(productId) }
    }

    private fun clearAll() {
        intent { historyRepository.deleteAll() }
    }

    private suspend fun Syntax<HistoryUiState, Nothing>.observeViewedProducts() = repeatOnSubscription {
        historyRepository.observeViewedProducts().collect { viewedProducts ->
            reduce { toUiState(viewedProducts) }
        }
    }

    private fun toUiState(viewedProducts: List<ViewedProduct>): HistoryUiState =
        if (viewedProducts.isEmpty()) {
            HistoryUiState.Empty
        } else {
            HistoryUiState.Success(viewedProducts.map { it.toUiModel(moneyTextFormatter, dateTimeTextFormatter) }.toImmutableList())
        }
}
```

`$HIST/orbit/$HP/HistoryScreen.kt`:

```kotlin
package io.droidnest.android_mvi.feature.history.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import org.orbitmvi.orbit.compose.collectAsState

@Composable
internal fun HistoryScreen(
    onNavigateToProductDetail: (productId: Int) -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HistoryViewModel = hiltViewModel(),
) {
    val uiState by viewModel.collectAsState()

    HistoryContent(
        uiState = uiState,
        onRemoveClick = { productId -> viewModel.onIntent(HistoryUiIntent.RemoveClicked(productId)) },
        onClearAllClick = { viewModel.onIntent(HistoryUiIntent.ClearAllClicked) },
        onProductClick = onNavigateToProductDetail,
        onBackClick = onNavigateBack,
        modifier = modifier,
    )
}
```

- [ ] **Step 8: Run the orbit flavor's tests**

Run: `./gradlew :feature:products:impl:testOrbitDebugUnitTest :feature:history:impl:testOrbitDebugUnitTest --console=plain -q`
Expected: exit 0.

- [ ] **Step 9: Build everything and run all tests**

Run: `./gradlew assembleDebug testDebugUnitTest --console=plain -q`
Expected: exit 0.

- [ ] **Step 10: Commit**

```bash
git add -A build-logic gradle/libs.versions.toml app feature
git commit -m "feat: add an orbit MVI flavor built on orbit-mvi 12"
```

---

### Task 5: `molecule` flavor

**Files:**
- Modify: `MviFlavor.kt` (add `MOLECULE`), `gradle/libs.versions.toml`, both `feature/*/impl/build.gradle.kts`, `AndroidFeatureImplConventionPlugin.kt` (unit-test option)
- Create: `app/src/molecule/res/values/strings.xml`
- Create: `$PROD/molecule/$PP/list/{ProductsPresenter,ProductsViewModel}.kt`, `$PROD/molecule/$PP/detail/{ProductDetailPresenter,ProductDetailViewModel}.kt`, `$HIST/molecule/$HP/{HistoryPresenter,HistoryViewModel}.kt`
- Copy from `udf`: the three contracts and three screens (same ViewModel API)
- Test: `$PROD/testMolecule/$PP/PresenterTestExtensions.kt`, `$PROD/testMolecule/$PP/list/ProductsPresenterTest.kt`, `$PROD/testMolecule/$PP/detail/ProductDetailPresenterTest.kt`, `$HIST/testMolecule/$HP/PresenterTestExtensions.kt`, `$HIST/testMolecule/$HP/HistoryPresenterTest.kt`

**Interfaces:**
- Consumes: Task 1's shared states; `udf` contracts (`ProductsUiState` with `userMessage`, `ProductsUiIntent` with `UserMessageShown`, `ProductDetailUiIntent`, `HistoryUiIntent`).
- Produces:
  - `@Composable internal fun productsPresenter(intents: Flow<ProductsUiIntent>, productsRepository: ProductsRepository, moneyTextFormatter: MoneyTextFormatter): ProductsUiState`
  - `@Composable internal fun productDetailPresenter(productId: Int, intents: Flow<ProductDetailUiIntent>, productsRepository: ProductsRepository, productViewRecorder: ProductViewRecorder, moneyTextFormatter: MoneyTextFormatter): ProductDetailUiState`
  - `@Composable internal fun historyPresenter(intents: Flow<HistoryUiIntent>, historyRepository: HistoryRepository, moneyTextFormatter: MoneyTextFormatter, dateTimeTextFormatter: DateTimeTextFormatter): HistoryUiState`
  - ViewModels with the `udf` API: `uiState: StateFlow<…>`, `fun onIntent(…)`.

Molecule 2.2.0 facts used below: `app.cash.molecule.launchMolecule(mode: RecompositionMode, body: @Composable () -> T): StateFlow<T>` (extension on `CoroutineScope`) and `app.cash.molecule.moleculeFlow(mode, body): Flow<T>`. `RecompositionMode.Immediate` needs no frame clock, so it runs in plain JVM unit tests. The presenter may emit once per state write when one step writes two states, so presenter tests skip to the state they assert with `awaitItemMatching`.

- [ ] **Step 1: Add the flavor, the dependency and the unit-test option**

In `MviFlavor.kt`, after `ORBIT("orbit"),`:

```kotlin
    MOLECULE("molecule"),
```

`app/src/molecule/res/values/strings.xml`:

```xml
<resources>
    <string name="app_name">MVI · Molecule</string>
</resources>
```

In `gradle/libs.versions.toml`, `[versions]` after `orbit = "12.0.1"`:

```toml
molecule = "2.2.0"
```

`[libraries]` after the `orbit-test` line:

```toml
molecule-runtime = { group = "app.cash.molecule", name = "molecule-runtime", version.ref = "molecule" }
```

Append to the `dependencies { }` block of both `feature/products/impl/build.gradle.kts` and `feature/history/impl/build.gradle.kts`:

```kotlin
    "moleculeImplementation"(libs.molecule.runtime)
```

In `AndroidFeatureImplConventionPlugin`, replace

```kotlin
        extensions.configure<LibraryExtension> {
            testFixtures.enable = true
        }
```

with

```kotlin
        extensions.configure<LibraryExtension> {
            testFixtures.enable = true
            // The Compose runtime traces through android.os.Trace; Molecule presenter tests run it on
            // the JVM, where the android.jar stubs would otherwise throw "Method … not mocked".
            testOptions.unitTests.isReturnDefaultValues = true
        }
```

- [ ] **Step 2: Write the test helper and the failing products presenter test**

`$PROD/testMolecule/$PP/PresenterTestExtensions.kt`:

```kotlin
package io.droidnest.android_mvi.feature.products.presentation

import app.cash.turbine.ReceiveTurbine

/** A presenter may emit between two state writes of one step; skip to the state under test. */
internal suspend fun <T> ReceiveTurbine<T>.awaitItemMatching(predicate: (T) -> Boolean): T {
    while (true) {
        val item = awaitItem()
        if (predicate(item)) return item
    }
}
```

`$PROD/testMolecule/$PP/list/ProductsPresenterTest.kt`:

```kotlin
package io.droidnest.android_mvi.feature.products.presentation.list

import app.cash.molecule.RecompositionMode
import app.cash.molecule.moleculeFlow
import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import io.droidnest.android_mvi.core.domain.DataError
import io.droidnest.android_mvi.core.domain.DomainResult
import io.droidnest.android_mvi.core.domain.Money
import io.droidnest.android_mvi.core.presentation.format.MoneyTextFormatter
import io.droidnest.android_mvi.core.presentation.text.UiText
import io.droidnest.android_mvi.feature.products.domain.aProduct
import io.droidnest.android_mvi.feature.products.domain.repository.FakeProductsRepository
import io.droidnest.android_mvi.feature.products.presentation.awaitItemMatching
import io.droidnest.android_mvi.feature.products.presentation.model.ProductUiModel
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.test.runTest
import org.junit.Test
import io.droidnest.android_mvi.core.presentation.R as CoreR

/** Tests the presenter directly, without a ViewModel: Molecule turns it into a Flow of states. */
class ProductsPresenterTest {

    private val productsRepository = FakeProductsRepository()
    private val moneyTextFormatter = MoneyTextFormatter { money -> "$${money.cents}c" }
    private val intents = Channel<ProductsUiIntent>(Channel.UNLIMITED)
    private val intentFlow = intents.receiveAsFlow()

    private fun presenterStates() = moleculeFlow(RecompositionMode.Immediate) {
        productsPresenter(intentFlow, productsRepository, moneyTextFormatter)
    }

    @Test
    fun `given request in flight, when started, then content is Loading`() = runTest {
        productsRepository.gate = CompletableDeferred()

        presenterStates().test {
            assertThat(awaitItem()).isEqualTo(ProductsUiState(content = ProductsContentState.Loading))
            cancelAndIgnoreRemainingItems()
        }
    }

    @Test
    fun `given products, when started, then shows them as ui models in api order`() = runTest {
        // Given
        productsRepository.productsResult = DomainResult.Success(
            listOf(aProduct(id = 2, title = "B", price = Money(250), thumbnailUrl = "b"), aProduct(id = 1, title = "A", price = Money(100), thumbnailUrl = "a")),
        )
        val expected = ProductsContentState.Success(
            products = persistentListOf(
                ProductUiModel(id = 2, title = "B", subtitle = "Essence", price = "$250c", rating = "4.6", thumbnailUrl = "b"),
                ProductUiModel(id = 1, title = "A", subtitle = "Essence", price = "$100c", rating = "4.6", thumbnailUrl = "a"),
            ),
            isRefreshing = false,
        )

        presenterStates().test {
            // When / Then
            assertThat(awaitItemMatching { it.content is ProductsContentState.Success }).isEqualTo(ProductsUiState(content = expected))
            cancelAndIgnoreRemainingItems()
        }
    }

    @Test
    fun `given no products, when started, then content is Empty`() = runTest {
        productsRepository.productsResult = DomainResult.Success(emptyList())

        presenterStates().test {
            awaitItemMatching { it.content == ProductsContentState.Empty }
            cancelAndIgnoreRemainingItems()
        }
    }

    @Test
    fun `given network failure, when started, then content is Error with network message`() = runTest {
        productsRepository.productsResult = DomainResult.Failure(DataError.Network)

        presenterStates().test {
            val state = awaitItemMatching { it.content is ProductsContentState.Error }
            assertThat(state.content).isEqualTo(ProductsContentState.Error(UiText(CoreR.string.common_error_network)))
            cancelAndIgnoreRemainingItems()
        }
    }

    @Test
    fun `given error, when RetryClicked, then goes Loading then Success`() = runTest {
        // Given
        productsRepository.productsResult = DomainResult.Failure(DataError.Network)

        presenterStates().test {
            awaitItemMatching { it.content is ProductsContentState.Error }
            productsRepository.productsResult = DomainResult.Success(listOf(aProduct(id = 1)))
            val gate = CompletableDeferred<Unit>().also { productsRepository.gate = it }

            // When
            intents.send(ProductsUiIntent.RetryClicked)

            // Then
            awaitItemMatching { it.content == ProductsContentState.Loading }
            gate.complete(Unit)
            awaitItemMatching { it.content is ProductsContentState.Success }
            cancelAndIgnoreRemainingItems()
        }
    }

    @Test
    fun `given products shown, when RefreshPulled, then shows refreshing indicator while loading`() = runTest {
        // Given
        productsRepository.productsResult = DomainResult.Success(listOf(aProduct(id = 1)))

        presenterStates().test {
            awaitItemMatching { it.content is ProductsContentState.Success }
            val gate = CompletableDeferred<Unit>().also { productsRepository.gate = it }

            // When
            intents.send(ProductsUiIntent.RefreshPulled)

            // Then
            awaitItemMatching { (it.content as? ProductsContentState.Success)?.isRefreshing == true }
            gate.complete(Unit)
            awaitItemMatching { (it.content as? ProductsContentState.Success)?.isRefreshing == false }
            cancelAndIgnoreRemainingItems()
        }
    }

    @Test
    fun `given empty content, when RefreshPulled, then reloads from Loading`() = runTest {
        productsRepository.productsResult = DomainResult.Success(emptyList())

        presenterStates().test {
            awaitItemMatching { it.content == ProductsContentState.Empty }
            productsRepository.gate = CompletableDeferred()

            intents.send(ProductsUiIntent.RefreshPulled)

            awaitItemMatching { it.content == ProductsContentState.Loading }
            cancelAndIgnoreRemainingItems()
        }
    }

    @Test
    fun `given products shown, when refresh fails, then keeps products and sets a user message`() = runTest {
        // Given
        productsRepository.productsResult = DomainResult.Success(listOf(aProduct(id = 1)))

        presenterStates().test {
            val shown = awaitItemMatching { it.content is ProductsContentState.Success }
            productsRepository.productsResult = DomainResult.Failure(DataError.Server(503))

            // When
            intents.send(ProductsUiIntent.RefreshPulled)

            // Then
            val state = awaitItemMatching { it.userMessage != null }
            assertThat(state).isEqualTo(ProductsUiState(content = shown.content, userMessage = UiText(CoreR.string.common_error_server, listOf(503))))
            cancelAndIgnoreRemainingItems()
        }
    }

    @Test
    fun `given a user message, when UserMessageShown, then clears it`() = runTest {
        // Given
        productsRepository.productsResult = DomainResult.Success(listOf(aProduct(id = 1)))

        presenterStates().test {
            awaitItemMatching { it.content is ProductsContentState.Success }
            productsRepository.productsResult = DomainResult.Failure(DataError.Network)
            intents.send(ProductsUiIntent.RefreshPulled)
            awaitItemMatching { it.userMessage != null }

            // When
            intents.send(ProductsUiIntent.UserMessageShown)

            // Then
            val state = awaitItemMatching { it.userMessage == null }
            assertThat(state.content).isInstanceOf(ProductsContentState.Success::class.java)
            cancelAndIgnoreRemainingItems()
        }
    }
}
```

- [ ] **Step 3: Write the failing detail and history presenter tests**

`$PROD/testMolecule/$PP/detail/ProductDetailPresenterTest.kt`:

```kotlin
package io.droidnest.android_mvi.feature.products.presentation.detail

import app.cash.molecule.RecompositionMode
import app.cash.molecule.moleculeFlow
import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import io.droidnest.android_mvi.core.domain.DataError
import io.droidnest.android_mvi.core.domain.DomainResult
import io.droidnest.android_mvi.core.domain.Money
import io.droidnest.android_mvi.core.presentation.format.MoneyTextFormatter
import io.droidnest.android_mvi.core.presentation.text.UiText
import io.droidnest.android_mvi.feature.history.api.ProductView
import io.droidnest.android_mvi.feature.products.domain.aProduct
import io.droidnest.android_mvi.feature.products.domain.model.ProductId
import io.droidnest.android_mvi.feature.products.domain.repository.FakeProductsRepository
import io.droidnest.android_mvi.feature.products.presentation.awaitItemMatching
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.test.runTest
import org.junit.Test
import io.droidnest.android_mvi.core.presentation.R as CoreR

class ProductDetailPresenterTest {

    private val productsRepository = FakeProductsRepository()
    private val productViewRecorder = FakeProductViewRecorder()
    private val intents = Channel<ProductDetailUiIntent>(Channel.UNLIMITED)
    private val intentFlow = intents.receiveAsFlow()

    private fun presenterStates(productId: Int = 3) = moleculeFlow(RecompositionMode.Immediate) {
        productDetailPresenter(
            productId = productId,
            intents = intentFlow,
            productsRepository = productsRepository,
            productViewRecorder = productViewRecorder,
            moneyTextFormatter = MoneyTextFormatter { money -> "$${money.cents}c" },
        )
    }

    @Test
    fun `given request in flight, when started, then state is Loading`() = runTest {
        productsRepository.gate = CompletableDeferred()

        presenterStates().test {
            assertThat(awaitItem()).isEqualTo(ProductDetailUiState.Loading)
            cancelAndIgnoreRemainingItems()
        }
    }

    @Test
    fun `when started, then fetches the product of the route argument`() = runTest {
        presenterStates(productId = 42).test {
            awaitItemMatching { it is ProductDetailUiState.Error }
            cancelAndIgnoreRemainingItems()
        }

        assertThat(productsRepository.fetchedProductIds).containsExactly(ProductId(42))
    }

    @Test
    fun `given product exists, when started, then shows it and records the view`() = runTest {
        // Given
        productsRepository.productResult = DomainResult.Success(aProduct(id = 3, title = "Lamp", price = Money(1_999), thumbnailUrl = "thumb"))

        presenterStates().test {
            // When / Then
            val state = awaitItemMatching { it is ProductDetailUiState.Success } as ProductDetailUiState.Success
            assertThat(state.product.title).isEqualTo("Lamp")
            assertThat(state.product.price).isEqualTo("$1999c")
            cancelAndIgnoreRemainingItems()
        }
        assertThat(productViewRecorder.recordedProductViews).containsExactly(
            ProductView(productId = 3, title = "Lamp", thumbnailUrl = "thumb", price = Money(1_999)),
        )
    }

    @Test
    fun `given load fails, when started, then nothing is recorded`() = runTest {
        productsRepository.productResult = DomainResult.Failure(DataError.Network)

        presenterStates().test {
            awaitItemMatching { it is ProductDetailUiState.Error }
            cancelAndIgnoreRemainingItems()
        }

        assertThat(productViewRecorder.recordedProductViews).isEmpty()
    }

    @Test
    fun `given product does not exist, when started, then shows not found without retry`() = runTest {
        productsRepository.productResult = DomainResult.Failure(DataError.NotFound)

        presenterStates().test {
            assertThat(awaitItemMatching { it is ProductDetailUiState.Error })
                .isEqualTo(ProductDetailUiState.Error(UiText(CoreR.string.common_error_not_found), canRetry = false))
            cancelAndIgnoreRemainingItems()
        }
    }

    @Test
    fun `given network failure, when started, then shows network error with retry`() = runTest {
        productsRepository.productResult = DomainResult.Failure(DataError.Network)

        presenterStates().test {
            assertThat(awaitItemMatching { it is ProductDetailUiState.Error })
                .isEqualTo(ProductDetailUiState.Error(UiText(CoreR.string.common_error_network), canRetry = true))
            cancelAndIgnoreRemainingItems()
        }
    }

    @Test
    fun `given error, when RetryClicked, then goes Loading then Success`() = runTest {
        // Given
        productsRepository.productResult = DomainResult.Failure(DataError.Server(500))

        presenterStates().test {
            awaitItemMatching { it is ProductDetailUiState.Error }
            productsRepository.productResult = DomainResult.Success(aProduct(id = 3))
            val gate = CompletableDeferred<Unit>().also { productsRepository.gate = it }

            // When
            intents.send(ProductDetailUiIntent.RetryClicked)

            // Then
            awaitItemMatching { it == ProductDetailUiState.Loading }
            gate.complete(Unit)
            awaitItemMatching { it is ProductDetailUiState.Success }
            cancelAndIgnoreRemainingItems()
        }
    }
}
```

`$HIST/testMolecule/$HP/PresenterTestExtensions.kt`:

```kotlin
package io.droidnest.android_mvi.feature.history.presentation

import app.cash.turbine.ReceiveTurbine

/** A presenter may emit between two state writes of one step; skip to the state under test. */
internal suspend fun <T> ReceiveTurbine<T>.awaitItemMatching(predicate: (T) -> Boolean): T {
    while (true) {
        val item = awaitItem()
        if (predicate(item)) return item
    }
}
```

`$HIST/testMolecule/$HP/HistoryPresenterTest.kt`:

```kotlin
package io.droidnest.android_mvi.feature.history.presentation

import app.cash.molecule.RecompositionMode
import app.cash.molecule.moleculeFlow
import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import io.droidnest.android_mvi.core.presentation.format.DateTimeTextFormatter
import io.droidnest.android_mvi.core.presentation.format.MoneyTextFormatter
import io.droidnest.android_mvi.feature.history.domain.aViewedProduct
import io.droidnest.android_mvi.feature.history.domain.repository.FakeHistoryRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.test.runTest
import org.junit.Test

class HistoryPresenterTest {

    private val intents = Channel<HistoryUiIntent>(Channel.UNLIMITED)
    private val intentFlow = intents.receiveAsFlow()

    private fun presenterStates(historyRepository: FakeHistoryRepository) = moleculeFlow(RecompositionMode.Immediate) {
        historyPresenter(
            intents = intentFlow,
            historyRepository = historyRepository,
            moneyTextFormatter = MoneyTextFormatter { money -> "$${money.cents}c" },
            dateTimeTextFormatter = DateTimeTextFormatter { millis -> "at $millis" },
        )
    }

    private fun HistoryUiState.productIds(): List<Int> = (this as HistoryUiState.Success).viewedProducts.map { it.productId }

    @Test
    fun `given database has not emitted yet, when started, then state is Loading`() = runTest {
        presenterStates(FakeHistoryRepository(initial = null)).test {
            assertThat(awaitItem()).isEqualTo(HistoryUiState.Loading)
            cancelAndIgnoreRemainingItems()
        }
    }

    @Test
    fun `given no viewed products, when started, then state is Empty`() = runTest {
        presenterStates(FakeHistoryRepository(initial = emptyList())).test {
            awaitItemMatching { it == HistoryUiState.Empty }
            cancelAndIgnoreRemainingItems()
        }
    }

    @Test
    fun `given viewed products, when started, then shows them most recent first`() = runTest {
        // Given
        val viewed = listOf(aViewedProduct(productId = 1, viewedAtMillis = 10L), aViewedProduct(productId = 2, viewedAtMillis = 20L))

        presenterStates(FakeHistoryRepository(initial = viewed)).test {
            // When / Then
            assertThat(awaitItemMatching { it is HistoryUiState.Success }.productIds()).containsExactly(2, 1).inOrder()
            cancelAndIgnoreRemainingItems()
        }
    }

    @Test
    fun `given viewed products, when RemoveClicked, then only that product disappears`() = runTest {
        presenterStates(FakeHistoryRepository(initial = listOf(aViewedProduct(productId = 1), aViewedProduct(productId = 2)))).test {
            // Given
            awaitItemMatching { it is HistoryUiState.Success }

            // When
            intents.send(HistoryUiIntent.RemoveClicked(productId = 1))

            // Then
            awaitItemMatching { it is HistoryUiState.Success && it.productIds() == listOf(2) }
            cancelAndIgnoreRemainingItems()
        }
    }

    @Test
    fun `given an intent sent before the presenter starts, when started, then it is processed`() = runTest {
        // Given: the tap is queued before the presenter's collector exists
        val historyRepository = FakeHistoryRepository(initial = listOf(aViewedProduct(productId = 1)))
        intents.send(HistoryUiIntent.ClearAllClicked)

        presenterStates(historyRepository).test {
            // When / Then: a dropped intent would leave the product listed
            awaitItemMatching { it == HistoryUiState.Empty }
            cancelAndIgnoreRemainingItems()
        }
        assertThat(historyRepository.storedViewedProducts).isEmpty()
    }

    @Test
    fun `given viewed products, when ClearAllClicked, then state is Empty`() = runTest {
        presenterStates(FakeHistoryRepository(initial = listOf(aViewedProduct(productId = 1), aViewedProduct(productId = 2)))).test {
            awaitItemMatching { it is HistoryUiState.Success }

            intents.send(HistoryUiIntent.ClearAllClicked)

            awaitItemMatching { it == HistoryUiState.Empty }
            cancelAndIgnoreRemainingItems()
        }
    }
}
```

- [ ] **Step 4: Copy the `udf` contracts and screens, then run the tests to see them fail**

The molecule ViewModels keep the `udf` API, so contracts and screens are identical:

```bash
for d in list detail; do mkdir -p $PROD/molecule/$PP/$d; done
mkdir -p $HIST/molecule/$HP
cp $PROD/udf/$PP/list/ProductsContract.kt $PROD/udf/$PP/list/ProductsScreen.kt $PROD/molecule/$PP/list/
cp $PROD/udf/$PP/detail/ProductDetailContract.kt $PROD/udf/$PP/detail/ProductDetailScreen.kt $PROD/molecule/$PP/detail/
cp $HIST/udf/$HP/HistoryContract.kt $HIST/udf/$HP/HistoryScreen.kt $HIST/molecule/$HP/
```

Run: `./gradlew :feature:products:impl:testMoleculeDebugUnitTest :feature:history:impl:testMoleculeDebugUnitTest --console=plain -q`
Expected: FAIL — `Unresolved reference 'productsPresenter'`, `'productDetailPresenter'`, `'historyPresenter'` (and the screens' `ProductsViewModel` etc.).

- [ ] **Step 5: Write the products list presenter and ViewModel**

`$PROD/molecule/$PP/list/ProductsPresenter.kt`:

```kotlin
package io.droidnest.android_mvi.feature.products.presentation.list

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import io.droidnest.android_mvi.core.domain.DomainResult
import io.droidnest.android_mvi.core.presentation.format.MoneyTextFormatter
import io.droidnest.android_mvi.core.presentation.text.UiText
import io.droidnest.android_mvi.core.presentation.text.toUiText
import io.droidnest.android_mvi.feature.products.domain.repository.ProductsRepository
import io.droidnest.android_mvi.feature.products.presentation.mapper.toUiModel
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.Flow

/**
 * The products screen as a composable function of its intents: state is local Compose state and
 * `LaunchedEffect` keys decide when loads start and cancel. Every recomposition returns the whole
 * [ProductsUiState]; Molecule turns those returns into a StateFlow.
 */
@Composable
internal fun productsPresenter(
    intents: Flow<ProductsUiIntent>,
    productsRepository: ProductsRepository,
    moneyTextFormatter: MoneyTextFormatter,
): ProductsUiState {
    var content by remember { mutableStateOf<ProductsContentState>(ProductsContentState.Loading) }
    var userMessage by remember { mutableStateOf<UiText?>(null) }
    // Bumping the key restarts the load effect, which cancels a load still in flight.
    var loadRequest by remember { mutableIntStateOf(0) }

    LaunchedEffect(intents) {
        intents.collect { intent ->
            when (intent) {
                ProductsUiIntent.RetryClicked -> {
                    content = ProductsContentState.Loading
                    loadRequest++
                }
                ProductsUiIntent.RefreshPulled -> {
                    content = (content as? ProductsContentState.Success)?.copy(isRefreshing = true) ?: ProductsContentState.Loading
                    loadRequest++
                }
                ProductsUiIntent.UserMessageShown -> userMessage = null
            }
        }
    }

    LaunchedEffect(loadRequest) {
        when (val result = productsRepository.fetchProducts()) {
            is DomainResult.Success -> content = if (result.data.isEmpty()) {
                ProductsContentState.Empty
            } else {
                ProductsContentState.Success(result.data.map { it.toUiModel(moneyTextFormatter) }.toImmutableList(), isRefreshing = false)
            }
            is DomainResult.Failure -> {
                val message = result.error.toUiText()
                val shown = content
                // A failed refresh keeps the products on screen and reports the error as a message.
                if (shown is ProductsContentState.Success) {
                    content = shown.copy(isRefreshing = false)
                    userMessage = message
                } else {
                    content = ProductsContentState.Error(message)
                }
            }
        }
    }

    return ProductsUiState(content = content, userMessage = userMessage)
}
```

`$PROD/molecule/$PP/list/ProductsViewModel.kt`:

```kotlin
package io.droidnest.android_mvi.feature.products.presentation.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.cash.molecule.RecompositionMode
import app.cash.molecule.launchMolecule
import dagger.hilt.android.lifecycle.HiltViewModel
import io.droidnest.android_mvi.core.presentation.format.MoneyTextFormatter
import io.droidnest.android_mvi.feature.products.domain.repository.ProductsRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import javax.inject.Inject

/** Hosts [productsPresenter]: Molecule runs it in [viewModelScope]; this class holds no state logic. */
@HiltViewModel
class ProductsViewModel @Inject constructor(
    productsRepository: ProductsRepository,
    moneyTextFormatter: MoneyTextFormatter,
) : ViewModel() {

    // Unlimited, so an intent sent before the presenter collects is queued, not dropped.
    private val intents = Channel<ProductsUiIntent>(Channel.UNLIMITED)

    // One Flow instance: the presenter keys its collector on it.
    private val intentFlow: Flow<ProductsUiIntent> = intents.receiveAsFlow()

    val uiState: StateFlow<ProductsUiState> = viewModelScope.launchMolecule(RecompositionMode.Immediate) {
        productsPresenter(intentFlow, productsRepository, moneyTextFormatter)
    }

    fun onIntent(intent: ProductsUiIntent) {
        intents.trySend(intent)
    }
}
```

- [ ] **Step 6: Write the product detail presenter and ViewModel**

`$PROD/molecule/$PP/detail/ProductDetailPresenter.kt`:

```kotlin
package io.droidnest.android_mvi.feature.products.presentation.detail

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import io.droidnest.android_mvi.core.domain.DataError
import io.droidnest.android_mvi.core.domain.DomainResult
import io.droidnest.android_mvi.core.presentation.format.MoneyTextFormatter
import io.droidnest.android_mvi.core.presentation.text.toUiText
import io.droidnest.android_mvi.feature.history.api.ProductViewRecorder
import io.droidnest.android_mvi.feature.products.domain.model.ProductId
import io.droidnest.android_mvi.feature.products.domain.repository.ProductsRepository
import io.droidnest.android_mvi.feature.products.presentation.mapper.toDetailUiModel
import io.droidnest.android_mvi.feature.products.presentation.mapper.toProductView
import kotlinx.coroutines.flow.Flow

/** A product counts as viewed once it has loaded, so failed loads are never recorded. */
@Composable
internal fun productDetailPresenter(
    productId: Int,
    intents: Flow<ProductDetailUiIntent>,
    productsRepository: ProductsRepository,
    productViewRecorder: ProductViewRecorder,
    moneyTextFormatter: MoneyTextFormatter,
): ProductDetailUiState {
    var uiState by remember { mutableStateOf<ProductDetailUiState>(ProductDetailUiState.Loading) }
    var loadRequest by remember { mutableIntStateOf(0) }

    LaunchedEffect(intents) {
        intents.collect { intent ->
            when (intent) {
                ProductDetailUiIntent.RetryClicked -> {
                    uiState = ProductDetailUiState.Loading
                    loadRequest++
                }
            }
        }
    }

    LaunchedEffect(loadRequest) {
        when (val result = productsRepository.fetchProduct(ProductId(productId))) {
            is DomainResult.Success -> {
                uiState = ProductDetailUiState.Success(result.data.toDetailUiModel(moneyTextFormatter))
                productViewRecorder.recordView(result.data.toProductView())
            }
            is DomainResult.Failure -> uiState = ProductDetailUiState.Error(
                message = result.error.toUiText(),
                canRetry = result.error != DataError.NotFound,
            )
        }
    }

    return uiState
}
```

`$PROD/molecule/$PP/detail/ProductDetailViewModel.kt`:

```kotlin
package io.droidnest.android_mvi.feature.products.presentation.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.cash.molecule.RecompositionMode
import app.cash.molecule.launchMolecule
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import io.droidnest.android_mvi.core.presentation.format.MoneyTextFormatter
import io.droidnest.android_mvi.feature.history.api.ProductViewRecorder
import io.droidnest.android_mvi.feature.products.domain.repository.ProductsRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow

/** Hosts [productDetailPresenter]; the route argument arrives through assisted injection. */
@HiltViewModel(assistedFactory = ProductDetailViewModel.Factory::class)
class ProductDetailViewModel @AssistedInject constructor(
    @Assisted productId: Int,
    productsRepository: ProductsRepository,
    productViewRecorder: ProductViewRecorder,
    moneyTextFormatter: MoneyTextFormatter,
) : ViewModel() {

    private val intents = Channel<ProductDetailUiIntent>(Channel.UNLIMITED)
    private val intentFlow: Flow<ProductDetailUiIntent> = intents.receiveAsFlow()

    val uiState: StateFlow<ProductDetailUiState> = viewModelScope.launchMolecule(RecompositionMode.Immediate) {
        productDetailPresenter(productId, intentFlow, productsRepository, productViewRecorder, moneyTextFormatter)
    }

    fun onIntent(intent: ProductDetailUiIntent) {
        intents.trySend(intent)
    }

    @AssistedFactory
    interface Factory {
        fun create(productId: Int): ProductDetailViewModel
    }
}
```

- [ ] **Step 7: Write the history presenter and ViewModel**

`$HIST/molecule/$HP/HistoryPresenter.kt`:

```kotlin
package io.droidnest.android_mvi.feature.history.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import io.droidnest.android_mvi.core.presentation.format.DateTimeTextFormatter
import io.droidnest.android_mvi.core.presentation.format.MoneyTextFormatter
import io.droidnest.android_mvi.feature.history.domain.repository.HistoryRepository
import io.droidnest.android_mvi.feature.history.presentation.mapper.toUiModel
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

/** The database, collected as Compose state; removing or clearing only writes, and Room re-emits. */
@Composable
internal fun historyPresenter(
    intents: Flow<HistoryUiIntent>,
    historyRepository: HistoryRepository,
    moneyTextFormatter: MoneyTextFormatter,
    dateTimeTextFormatter: DateTimeTextFormatter,
): HistoryUiState {
    val viewedProducts by remember(historyRepository) { historyRepository.observeViewedProducts() }.collectAsState(initial = null)

    LaunchedEffect(intents) {
        intents.collect { intent ->
            when (intent) {
                is HistoryUiIntent.RemoveClicked -> launch { historyRepository.deleteViewedProduct(intent.productId) }
                HistoryUiIntent.ClearAllClicked -> launch { historyRepository.deleteAll() }
            }
        }
    }

    return remember(viewedProducts) {
        val current = viewedProducts
        when {
            current == null -> HistoryUiState.Loading
            current.isEmpty() -> HistoryUiState.Empty
            else -> HistoryUiState.Success(current.map { it.toUiModel(moneyTextFormatter, dateTimeTextFormatter) }.toImmutableList())
        }
    }
}
```

`$HIST/molecule/$HP/HistoryViewModel.kt`:

```kotlin
package io.droidnest.android_mvi.feature.history.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.cash.molecule.RecompositionMode
import app.cash.molecule.launchMolecule
import dagger.hilt.android.lifecycle.HiltViewModel
import io.droidnest.android_mvi.core.presentation.format.DateTimeTextFormatter
import io.droidnest.android_mvi.core.presentation.format.MoneyTextFormatter
import io.droidnest.android_mvi.feature.history.domain.repository.HistoryRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import javax.inject.Inject

/**
 * Hosts [historyPresenter]. Unlike the `WhileSubscribed` of the other flavors, the presenter runs for
 * the ViewModel's whole life, so the database is observed even while the screen is in the back stack.
 */
@HiltViewModel
class HistoryViewModel @Inject constructor(
    historyRepository: HistoryRepository,
    moneyTextFormatter: MoneyTextFormatter,
    dateTimeTextFormatter: DateTimeTextFormatter,
) : ViewModel() {

    private val intents = Channel<HistoryUiIntent>(Channel.UNLIMITED)
    private val intentFlow: Flow<HistoryUiIntent> = intents.receiveAsFlow()

    val uiState: StateFlow<HistoryUiState> = viewModelScope.launchMolecule(RecompositionMode.Immediate) {
        historyPresenter(intentFlow, historyRepository, moneyTextFormatter, dateTimeTextFormatter)
    }

    fun onIntent(intent: HistoryUiIntent) {
        intents.trySend(intent)
    }
}
```

- [ ] **Step 8: Run the molecule flavor's tests**

Run: `./gradlew :feature:products:impl:testMoleculeDebugUnitTest :feature:history:impl:testMoleculeDebugUnitTest --console=plain -q`
Expected: exit 0.

- [ ] **Step 9: Build everything and run all tests**

Run: `./gradlew assembleDebug testDebugUnitTest --console=plain -q`
Expected: exit 0; `app/build/outputs/apk/` has `udf`, `reducer`, `effect`, `orbit`, `molecule` folders.

- [ ] **Step 10: Commit**

```bash
git add -A build-logic gradle/libs.versions.toml app feature
git commit -m "feat: add a molecule MVI flavor with composable presenters"
```

---

### Task 6: Documentation and device check

**Files:**
- Create: `README.md`
- Modify: `.claude/skills/android-engineering-rules/SKILL.md` (§7)

**Interfaces:**
- Consumes: the five flavors from Tasks 1–5.

- [ ] **Step 1: Write the README**

`README.md`:

````markdown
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
./gradlew testDebugUnitTest      # every flavor's tests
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
````

- [ ] **Step 2: Add the rulebook note**

In `.claude/skills/android-engineering-rules/SKILL.md`, directly under the `## 7. State management (UDF)` heading and its blank line, insert:

```markdown
> These rules describe the house style, the `udf` flavor. The `reducer`, `effect`, `orbit` and
> `molecule` flavors break them on purpose as teaching variants; that code lives only in their own
> `src/<flavor>` source sets. New feature work follows `udf`.

```

- [ ] **Step 3: Full verification**

Run: `./gradlew clean assembleDebug testDebugUnitTest --console=plain -q`
Expected: exit 0. Then count results:

```bash
find . -path '*/build/test-results/*' -name 'TEST-*.xml' | xargs grep -ho 'tests="[0-9]*" skipped="[0-9]*" failures="[0-9]*" errors="[0-9]*"' | awk -F'"' '{t+=$2;f+=$6;e+=$8} END{print "tests",t,"failures",f,"errors",e}'
```

Expected: `failures 0 errors 0`.

- [ ] **Step 4: Device check, every flavor**

Start an emulator, then:

```bash
for f in Udf Reducer Effect Orbit Molecule; do ./gradlew install${f}Debug --console=plain -q; done
adb shell pm list packages | grep io.droidnest.android_mvi
```

Expected: five packages (`io.droidnest.android_mvi`, `.reducer`, `.effect`, `.orbit`, `.molecule`). In each app, launched from its `MVI · …` icon:
1. The products list loads; open a product → detail shows; back.
2. Open History → the product is listed; remove it → it disappears; open two products, then Clear all → empty state.
3. Turn on airplane mode, pull to refresh on the list → the products stay and a snackbar shows the network message; turn airplane mode off.

- [ ] **Step 5: Commit**

```bash
git add README.md .claude/skills/android-engineering-rules/SKILL.md
git commit -m "docs: document the five MVI flavors and how to compare them"
```
