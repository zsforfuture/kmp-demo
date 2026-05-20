# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

Kotlin Multiplatform (KMP) project targeting Android and iOS, using Compose Multiplatform for shared UI. Root project name: `KMPTest`. Package: `com.zs.kmptest`.

## Build Commands

```bash
# Build Android debug APK
./gradlew :androidApp:assembleDebug

# Build Android release APK
./gradlew :androidApp:assembleRelease

# Run Android tests (host-side, includes Android resources)
./gradlew :shared:testAndroidHostTest

# Run iOS simulator tests (arm64 simulator only)
./gradlew :shared:iosSimulatorArm64Test

# Run a single test class
./gradlew :shared:testAndroidHostTest --tests "com.zs.kmptest.GreetingUtilTest"

# Clean build
./gradlew clean
```

iOS app must be built and run from Xcode — open the `iosApp/` directory in Xcode.

## Architecture

### Module Structure

```
androidApp/    → Android shell app (ComponentActivity entry point)
shared/        → All shared Kotlin code (UI + logic)
iosApp/        → iOS shell app (SwiftUI entry point)
```

The `shared` module contains all business logic and UI. Platform shells are thin wrappers that host the shared Compose UI.

### Shared Module Source Sets

| Source Set | Purpose |
|---|---|
| `commonMain` | Shared Compose UI, business logic, platform interfaces |
| `androidMain` | Android-specific `expect/actual` implementations |
| `iosMain` | iOS-specific `expect/actual` implementations + `MainViewController` factory |
| `commonTest` | Shared unit tests |
| `androidHostTest` | Android host-side tests (with Android resources) |
| `iosTest` | iOS-specific tests |

### expect/actual Pattern

Platform-specific code uses the `expect/actual` mechanism:
- `getPlatform()`: Platform info — `AndroidPlatform` reads `Build.VERSION.SDK_INT`, `IOSPlatform` reads `UIDevice`
- `createHttpClient()`: HTTP engine — Android uses `OkHttp`, iOS uses `Darwin`
- `createDatabaseDriver()`: SQL driver — Android uses `AndroidSqliteDriver` (via `AppContextProvider.context`), iOS uses `NativeSqliteDriver`

When adding new platform-specific APIs, define the `expect` declaration in `commonMain` and provide `actual` implementations in both `androidMain` and `iosMain`.

### Network Layer (Ktor)

```text
commonMain/network/
  HttpClientFactory.kt   # expect fun createHttpClient()
  KtorClient.kt          # 封装 HttpClient + JSON + Logging + ApiResult
  ApiResult.kt           # sealed class (Success / Error)
commonMain/model/
  ExampleDto.kt          # 示例 @Serializable DTO
androidMain/network/     # OkHttp 引擎 actual
iosMain/network/         # Darwin 引擎 actual
```

- `KtorClient` 提供 `get<T>(url)` 和 `post<T, B>(url, body)` 方法，返回 `ApiResult<T>`
- JSON 配置：`ignoreUnknownKeys = true`, `isLenient = true`
- Android 的 `AppContextProvider.context` 在 `KmpApp` (Application) 中初始化

### Database Layer (SQLDelight)

```text
commonMain/sqldelight/   # Example.sq — SQL 表定义和查询
commonMain/database/
  DatabaseDriverFactory.kt  # expect fun createDatabaseDriver()
  AppDatabase.kt            # 封装查询方法，返回 Flow<List<T>>
androidMain/database/       # AndroidSqliteDriver actual
iosMain/database/           # NativeSqliteDriver actual
```

- 数据库名：`SharedDatabase`，包名 `com.zs.kmptest.database`
- `AppDatabase` 封装 CRUD 操作，查询返回 `Flow<List<Example>>`
- SQLDelight 生成类型安全的 Kotlin 代码，schema 文件在 `commonMain/sqldelight/com/zs/kmptest/database/`

### iOS Integration Flow

`MainViewController.kt` in `iosMain` creates a `ComposeUIViewController` wrapping the shared `App()` composable. Swift side imports the `Shared` framework and calls `MainViewControllerKt.MainViewController()` from a `UIViewControllerRepresentable` wrapper in `ContentView.swift`.

The iOS framework is configured as **static** (`isStatic = true`) with base name `Shared`.

## KMP Cross-Platform Conventions

### UI Layer
- All shared UI lives in `commonMain` using Compose Multiplatform with Material3
- Use `MaterialTheme` and `material3` components for consistent theming across platforms
- Resources (images, strings) go through Compose Multiplatform's resource system (`Res` class in `generated.resources`)
- Do not create platform-specific UI — keep UI in `commonMain` Compose

### Platform-Specific Code
- Only use `expect/actual` for capabilities that have no cross-platform API (e.g., device info, platform APIs)
- Keep `androidMain` and `iosMain` minimal — prefer shared implementations
- Platform source set files follow the naming convention `ClassName.platform.kt` (e.g., `Platform.android.kt`)

### Dependencies
- All shared dependencies go in `commonMain.dependencies` block in `shared/build.gradle.kts`
- Platform-specific dependencies go in the corresponding source set's `dependencies` block
- Android-only dependencies (like `uiToolingPreview`) belong in `androidMain.dependencies`
- Version catalog is at `gradle/libs.versions.toml` — always add versions there first, then reference via `libs.*`

### State Management
- Use Compose `remember` / `mutableStateOf` for local UI state
- Use `Lifecycle ViewModel` (already in `commonMain` dependencies) for screen-level state that survives recomposition
- Lifecycle-runtime-compose is available for collecting Flow state in Compose

### Testing
- Pure logic tests go in `commonTest` using `kotlin-test`
- Android-specific tests go in `androidHostTest` (has access to Android resources)
- iOS-specific tests go in `iosTest`
- Prefer testing in `commonTest` when logic is platform-independent

## Key Versions

| Component | Version |
|---|---|
| Kotlin | 2.3.21 |
| Compose Multiplatform | 1.11.0 |
| Android Gradle Plugin | 9.0.1 |
| Ktor | 3.1.3 |
| kotlinx.serialization | 1.8.1 |
| SQLDelight | 2.0.2 |
| kotlinx-coroutines | 1.10.2 |
| Android compileSdk / targetSdk | 36 |
| Android minSdk | 24 |
| JVM target | 11 |
| Gradle | 9.1.0 |

## Gradle Configuration

- Configuration cache and build cache are enabled (`gradle.properties`)
- Typesafe project accessors enabled (`settings.gradle.kts`) — use `projects.shared` not `project(":shared")`
- Android non-transitive R classes enabled
- Repository filtering: Google repo is filtered to `androidx`, `com.android`, `com.google` groups only
