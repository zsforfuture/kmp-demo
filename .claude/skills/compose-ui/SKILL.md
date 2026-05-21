---
name: compose-ui
description: Build Compose Multiplatform UI for this KMP project. Use this skill whenever creating screens, components, pages, or any Compose UI code, even if the user just says "add a page" or "create a screen" or "build a component". Also triggers when the user mentions navigation, theming, state management, loading/error states, or UI patterns in the context of this KMP project. Covers page architecture with ViewModel, Material3 theming, resource usage, and ApiResult-driven loading/error/empty state handling. All code must be KMP-compatible and run on both Android and iOS.
---

# Compose UI for KMP Project

This skill guides creating Compose Multiplatform UI that follows this project's architecture and conventions. **All UI and logic code must run on both Android and iOS** — it lives in `shared/src/commonMain/` only.

## Project Context

- Package: `com.zs.kmptest`
- UI Framework: Compose Multiplatform 1.11.0 with Material3
- State: `remember`/`mutableStateOf` for local state, `ViewModel` for screen-level state
- Network: `KtorClient` returns `ApiResult<T>` (Success / Error)
- Database: `AppDatabase` returns `Flow<List<T>>`
- Resources: `Res` class from `kmptest.shared.generated.resources`
- iOS framework: `Shared` (static), consumed via `ComposeUIViewController`

## KMP Compatibility Rules

These rules are non-negotiable — violating any of them breaks iOS builds:

### Allowed imports (commonMain)

```kotlin
// Compose UI — all cross-platform
import androidx.compose.foundation.*
import androidx.compose.material3.*           // Material3 components
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.animation.*

// Lifecycle — KMP-compatible
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

// Kotlin multiplatform libraries
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlinx.serialization.*

// Project-specific
import com.zs.kmptest.network.*    // KtorClient, ApiResult
import com.zs.kmptest.database.*   // AppDatabase
import com.zs.kmptest.model.*      // DTOs

// Compose Resources
import org.jetbrains.compose.resources.*
import kmptest.shared.generated.resources.*
```

### Forbidden imports (platform-specific)

```kotlin
// ❌ Material Icons — NOT available on KMP (only material-icons-core works, not -extended)
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*

// ❌ Android SDK — obviously not available on iOS
import android.widget.*
import android.view.*
import android.content.*
import android.os.*

// ❌ Android-specific Compose
import androidx.compose.ui.platform.LocalContext   // No Context on iOS
import androidx.compose.ui.platform.LocalView      // No View on iOS
```

### Icon alternatives

Material Icons Extended does not support KMP. Use these alternatives for icons:

1. **Compose Resources** (recommended) — add SVG/XML icons to `shared/src/commonMain/composeResources/drawable/`:
   ```kotlin
   Icon(
       painter = painterResource(Res.drawable.ic_email),
       contentDescription = "Email"
   )
   ```

2. **Text-based** — use emoji or Unicode symbols when an icon file isn't available:
   ```kotlin
   Text("📧")  // lightweight fallback
   ```

3. **Custom `@Composable` Icon** — draw with Canvas for simple shapes:
   ```kotlin
   @Composable
   fun CloseIcon(modifier: Modifier = Modifier) {
       Canvas(modifier.size(24.dp)) {
           drawLine(Color.Black, Offset(4f, 4f), Offset(size.width - 4, size.height - 4))
           drawLine(Color.Black, Offset(size.width - 4, 4f), Offset(4f, size.height - 4))
       }
   }
   ```

## Page Architecture

A "page" is a screen-level composable backed by a ViewModel. Follow this pattern:

### ViewModel

```kotlin
package com.zs.kmptest.ui.example

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zs.kmptest.network.ApiResult
import com.zs.kmptest.network.KtorClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ExampleViewModel : ViewModel() {
    private val ktorClient = KtorClient()

    private val _uiState = MutableStateFlow<ExampleUiState>(ExampleUiState.Loading)
    val uiState: StateFlow<ExampleUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    fun loadData() {
        viewModelScope.launch {
            _uiState.value = ExampleUiState.Loading
            when (val result = ktorClient.get<ExampleDto>("https://api.example.com/data")) {
                is ApiResult.Success -> _uiState.value = ExampleUiState.Success(result.data)
                is ApiResult.Error -> _uiState.value = ExampleUiState.Error(result.message)
            }
        }
    }
}

sealed class ExampleUiState {
    data object Loading : ExampleUiState()
    data class Success(val data: ExampleDto) : ExampleUiState()
    data class Error(val message: String) : ExampleUiState()
}
```

Key decisions:
- **UiState is a sealed class** — exhaustive `when`, no null checks
- **ViewModel owns the state** — survives recomposition and configuration changes
- **`init {}` loads data** — no `LaunchedEffect` for initial data fetch
- **`loadData()` is public** — allows retry on error

### Screen Composable

```kotlin
@Composable
fun ExampleScreen(
    viewModel: ExampleViewModel = viewModel { ExampleViewModel() }
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    MaterialTheme {
        when (val state = uiState) {
            is ExampleUiState.Loading -> LoadingContent()
            is ExampleUiState.Success -> ExampleContent(state.data)
            is ExampleUiState.Error -> ErrorContent(
                message = state.message,
                onRetry = { viewModel.loadData() }
            )
        }
    }
}
```

Note: use `collectAsStateWithLifecycle()` (from `androidx.lifecycle.compose`) not `collectAsState()` — it respects lifecycle on Android and works identically on iOS.

### File Organization

```
shared/src/commonMain/kotlin/com/zs/kmptest/ui/
  example/
    ExampleScreen.kt       # Screen composable + UiState
    ExampleViewModel.kt    # ViewModel (separate when >50 lines)
```

Keep the screen and ViewModel in the same directory. Split into separate files when the ViewModel grows beyond 50 lines or has complex logic.

## Loading / Error / Empty States

Reusable building blocks — use them consistently across all screens:

```kotlin
@Composable
fun LoadingContent(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator()
    }
}

@Composable
fun ErrorContent(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.error
            )
            Spacer(Modifier.height(16.dp))
            Button(onClick = onRetry) { Text("Retry") }
        }
    }
}

@Composable
fun EmptyContent(
    message: String = "No data available",
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
```

When the screen data is a list, check for empty and show `EmptyContent()`:

```kotlin
is ExampleUiState.Success -> {
    if (state.data.items.isEmpty()) {
        EmptyContent()
    } else {
        // list content
    }
}
```

## Theming

All screens wrap content in `MaterialTheme`. Use `MaterialTheme.colorScheme` and `MaterialTheme.typography` — never hardcode colors or text styles.

Common color tokens:
- `primary` / `onPrimary` — primary actions, buttons
- `primaryContainer` / `onPrimaryContainer` — filled backgrounds
- `surface` / `onSurface` — card and background surfaces
- `outline` — dividers, borders
- `error` / `onError` — error states

Common typography tokens:
- `headlineLarge` / `headlineMedium` — page titles
- `titleLarge` / `titleMedium` — section headers, card titles
- `bodyLarge` / `bodyMedium` — body text
- `labelSmall` — captions, badges

Dark mode is supported automatically through MaterialTheme — do not create separate dark/light composables.

## Resource Usage

Images and strings go through Compose Multiplatform's resource system:

```kotlin
// Images — put files in shared/src/commonMain/composeResources/drawable/
Image(painterResource(Res.drawable.my_icon), contentDescription = "Description")

// Icons — same resource system, used with Icon composable
Icon(painterResource(Res.drawable.ic_email), contentDescription = "Email")

// Strings — put files in shared/src/commonMain/composeResources/values/strings.xml
Text(stringResource(Res.strings.my_string))
```

Resource references use the `Res` class from `kmptest.shared.generated.resources`. After adding new resource files, rebuild to regenerate the `Res` class.

## Component Conventions

### Modifier First

Always put `Modifier` as the first parameter with a default value of `Modifier`:

```kotlin
@Composable
fun MyCard(
    modifier: Modifier = Modifier,
    title: String,
    onClick: () -> Unit
) { ... }
```

### Preview

Add `@Preview` to standalone composables for Android Studio preview:

```kotlin
@Composable
@Preview
fun MyCardPreview() {
    MaterialTheme {
        MyCard(title = "Sample", onClick = {})
    }
}
```

### State Hoisting

Hoist state to the caller when the component needs to notify about changes:

```kotlin
// ✅ Good — state hoisted
@Composable
fun SearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit
) { ... }

// ❌ Bad — state trapped inside
@Composable
fun SearchBar(onSearch: (String) -> Unit) {
    var query by remember { mutableStateOf("") } // don't do this for screen-level state
    ...
}
```

Use `remember`/`mutableStateOf` only for purely local UI state (expand/collapse, animation progress, scroll position). For anything the parent needs, hoist it.

## Integrating with Database

`AppDatabase` returns `Flow<List<T>>`. Collect it in ViewModel and expose as UiState:

```kotlin
class ExampleListViewModel(private val database: AppDatabase = AppDatabase()) : ViewModel() {
    private val _uiState = MutableStateFlow<ExampleListUiState>(ExampleListUiState.Loading)
    val uiState: StateFlow<ExampleListUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            database.getAllExamples().collect { list ->
                _uiState.value = if (list.isEmpty()) {
                    ExampleListUiState.Empty
                } else {
                    ExampleListUiState.Success(list)
                }
            }
        }
    }

    fun addItem(name: String, description: String) {
        viewModelScope.launch(Dispatchers.IO) {
            database.insertExample(id = 0, name = name, description = description)
        }
    }
}
```

The Flow automatically emits updates when data changes, so no manual refresh is needed.

## iOS UI Adaptation

iOS has notch / Dynamic Island and home indicator that require special safe area handling. The project uses edge-to-edge layout with manual safe area management.

### SwiftUI Side — ContentView.swift

The `ComposeView` must use `.ignoresSafeArea()` so the app fills the entire screen:

```swift
struct ContentView: View {
    var body: some View {
        ComposeView()
            .ignoresSafeArea()
    }
}
```

Do NOT use `.ignoresSafeArea(.keyboard)` — it respects the safe area and prevents edge-to-edge rendering. Always use plain `.ignoresSafeArea()`.

### Compose Side — Safe Area Handling

Since SwiftUI passes the full screen to Compose, safe area padding must be handled in Compose:

```kotlin
val density = LocalDensity.current
val safeTop = with(density) { WindowInsets.safeDrawing.getTop(this).toDp() }

Scaffold(
    contentWindowInsets = WindowInsets(0, 0, 0, 0),
    bottomBar = {
        NavigationBar {
            // NavigationBar internally handles bottom safe area (home indicator)
        }
    }
) { innerPadding ->
    Box(
        modifier = Modifier
            .padding(top = safeTop)    // Avoid notch / Dynamic Island
            .padding(innerPadding)     // Scaffold's padding (includes NavigationBar height)
            .fillMaxSize()
    ) {
        // Screen content
    }
}
```

Key rules:
- **`contentWindowInsets = WindowInsets(0, 0, 0, 0)`** — disable Scaffold's automatic safe area padding. Without this, Scaffold adds both top AND bottom safe area, causing the bottom bar to be too tall (double-padded with the NavigationBar's own bottom handling)
- **Top safe area** — manually add `safeTop` padding to content to avoid notch / Dynamic Island
- **Bottom safe area** — let `NavigationBar` handle it internally; do NOT add extra bottom safe area padding
- **`WindowInsetsSides` is NOT available** in Compose Multiplatform — use `WindowInsets.safeDrawing.getTop()/getBottom()` with `LocalDensity` to compute insets manually

### Xcode Project — Linker Flags

SQLDelight and Ktor require system libraries on iOS. Add to Xcode project Build Settings > Other Linker Flags (both Debug and Release):

```
$(inherited)
-lsqlite3
-lc++
```

- `-lsqlite3` — required by SQLDelight's `NativeSqliteDriver`
- `-lc++` — required by Ktor's Darwin engine (C++ dependency)

Without these, iOS build fails with `Undefined symbol: _sqlite3_*` and `Could not find framework 'UIUtilities'`.

### Common iOS Layout Issues

| Problem | Cause | Fix |
|---|---|---|
| Content behind notch | Missing top safe area | Add `Modifier.padding(top = safeTop)` |
| Bottom bar too tall | Double bottom safe area (Scaffold + NavigationBar) | Use `contentWindowInsets = WindowInsets(0,0,0,0)` |
| Home indicator overlap | No bottom safe area | Let NavigationBar handle it, don't override |
| Linker errors | Missing system libs | Add `-lsqlite3 -lc++` to Xcode linker flags |

## expect/actual for Platform Features

When you need a platform-specific capability (e.g., device info, haptic feedback, file system access), use the `expect/actual` pattern — never put platform code directly in commonMain:

1. Declare in `commonMain`:
   ```kotlin
   expect fun getPlatformName(): String
   ```

2. Implement in `androidMain`:
   ```kotlin
   actual fun getPlatformName(): String = "Android ${Build.VERSION.SDK_INT}"
   ```

3. Implement in `iosMain`:
   ```kotlin
   actual fun getPlatformName(): String = UIDevice.currentDevice.systemName()
   ```

For UI needs, always try a cross-platform solution first. Only reach for expect/actual when there is genuinely no shared API.

## Anti-Patterns

- **Do not create platform-specific UI** — all Compose code stays in `commonMain`
- **Do not use `Icons.Default.*` / `Icons.Filled.*`** — Material Icons Extended is not KMP-compatible. Use resource icons instead
- **Do not use Android-specific imports** like `android.widget`, `android.view`, `LocalContext` in shared code
- **Do not use `collectAsState()`** — use `collectAsStateWithLifecycle()` which is lifecycle-aware and KMP-compatible
- **Do not hardcode colors or dimensions** — use MaterialTheme tokens and `.dp` units
- **Do not create multiple MaterialTheme wrappers** — one per screen, wrapping all content
- **Do not ignore ApiResult error states** — always handle Loading/Success/Error in UI
- **Do not use `LaunchedEffect(key)` with changing keys** for data loading — use `init {}` in ViewModel instead
- **Do not reference `AppContextProvider.context` in commonMain** — it's Android-only, keep it in `androidMain`
