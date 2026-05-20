# KMP 网络请求与数据库脚手架实现计划

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 为 KMP 项目添加 Ktor 网络请求和 SQLDelight 数据库的统一封装层，作为后续业务开发的脚手架。

**Architecture:** 使用 expect/actual 模式处理平台差异（HTTP 引擎、SQL 驱动），在 commonMain 封装 KtorClient 和 AppDatabase，通过 ApiResult 统一错误处理，Repository 模式隔离数据源。

**Tech Stack:** Ktor 3.1.3, kotlinx.serialization 1.8.1, SQLDelight 2.0.2, kotlinx-coroutines 1.10.2

---

## File Structure

| Action | File | Responsibility |
|---|---|---|
| Modify | `gradle/libs.versions.toml` | 添加所有新版本、库、插件声明 |
| Modify | `build.gradle.kts` (root) | 添加 kotlinSerialization、sqlDelight 插件 |
| Modify | `shared/build.gradle.kts` | 添加插件、依赖、SQLDelight 配置 |
| Create | `shared/src/commonMain/kotlin/com/zs/kmptest/network/HttpClientFactory.kt` | expect 声明平台 HTTP 引擎 |
| Create | `shared/src/commonMain/kotlin/com/zs/kmptest/network/KtorClient.kt` | HttpClient 封装 + JSON 配置 |
| Create | `shared/src/commonMain/kotlin/com/zs/kmptest/network/ApiResult.kt` | 统一请求结果封装 |
| Create | `shared/src/commonMain/kotlin/com/zs/kmptest/model/ExampleDto.kt` | 示例 DTO |
| Create | `shared/src/androidMain/kotlin/com/zs/kmptest/network/HttpClientFactory.android.kt` | OkHttp 引擎 actual |
| Create | `shared/src/iosMain/kotlin/com/zs/kmptest/network/HttpClientFactory.ios.kt` | Darwin 引擎 actual |
| Create | `shared/src/commonMain/kotlin/com/zs/kmptest/database/DatabaseDriverFactory.kt` | expect 声明平台 SQL 驱动 |
| Create | `shared/src/commonMain/kotlin/com/zs/kmptest/database/AppDatabase.kt` | 数据库访问封装 |
| Create | `shared/src/commonMain/sqldelight/com/zs/kmptest/database/Example.sq` | SQL 表定义和查询 |
| Create | `shared/src/androidMain/kotlin/com/zs/kmptest/database/DatabaseDriverFactory.android.kt` | Android SQLite 驱动 actual |
| Create | `shared/src/iosMain/kotlin/com/zs/kmptest/database/DatabaseDriverFactory.ios.kt` | iOS Native SQLite 驱动 actual |
| Create | `shared/src/commonTest/kotlin/com/zs/kmptest/network/ApiResultTest.kt` | ApiResult 单元测试 |
| Create | `shared/src/commonTest/kotlin/com/zs/kmptest/database/ExampleDtoTest.kt` | DTO 序列化测试 |

---

### Task 1: 更新版本目录 (libs.versions.toml)

**Files:**
- Modify: `gradle/libs.versions.toml`

- [ ] **Step 1: 添加新版本、库和插件到 libs.versions.toml**

在 `[versions]` 中添加：

```toml
ktor = "3.1.3"
kotlinx-serialization = "1.8.1"
kotlinx-coroutines = "1.10.2"
sqlDelight = "2.0.2"
```

在 `[libraries]` 中添加：

```toml
# Ktor
ktor-core = { module = "io.ktor:ktor-client-core", version.ref = "ktor" }
ktor-content-negotiation = { module = "io.ktor:ktor-client-content-negotiation", version.ref = "ktor" }
ktor-serialization-json = { module = "io.ktor:ktor-serialization-kotlinx-json", version.ref = "ktor" }
ktor-client-okhttp = { module = "io.ktor:ktor-client-okhttp", version.ref = "ktor" }
ktor-client-darwin = { module = "io.ktor:ktor-client-darwin", version.ref = "ktor" }
ktor-client-logging = { module = "io.ktor:ktor-client-logging", version.ref = "ktor" }

# kotlinx.serialization
kotlinx-serialization-json = { module = "org.jetbrains.kotlinx:kotlinx-serialization-json", version.ref = "kotlinx-serialization" }

# kotlinx.coroutines
kotlinx-coroutines-core = { module = "org.jetbrains.kotlinx:kotlinx-coroutines-core", version.ref = "kotlinx-coroutines" }
kotlinx-coroutines-test = { module = "org.jetbrains.kotlinx:kotlinx-coroutines-test", version.ref = "kotlinx-coroutines" }

# SQLDelight
sqldelight-runtime = { module = "app.cash.sqldelight:runtime", version.ref = "sqlDelight" }
sqldelight-coroutines-extensions = { module = "app.cash.sqldelight:coroutines-extensions", version.ref = "sqlDelight" }
sqldelight-android-driver = { module = "app.cash.sqldelight:android-driver", version.ref = "sqlDelight" }
sqldelight-native-driver = { module = "app.cash.sqldelight:native-driver", version.ref = "sqlDelight" }
```

在 `[plugins]` 中添加：

```toml
kotlinSerialization = { id = "org.jetbrains.kotlin.plugin.serialization", version.ref = "kotlin" }
sqlDelight = { id = "app.cash.sqldelight", version.ref = "sqlDelight" }
```

- [ ] **Step 2: 验证 TOML 格式正确**

Run: `./gradlew help --quiet`
Expected: BUILD SUCCESSFUL（无解析错误即可，可能因为插件未配置而有警告，不影响）

- [ ] **Step 3: Commit**

```bash
git add gradle/libs.versions.toml
git commit -m "chore: add Ktor, kotlinx.serialization, SQLDelight to version catalog"
```

---

### Task 2: 配置根构建文件

**Files:**
- Modify: `build.gradle.kts` (root)

- [ ] **Step 1: 添加新插件别名到根 build.gradle.kts**

在 `plugins` 块中添加两行：

```kotlin
plugins {
    // this is necessary to avoid the plugins to be loaded multiple times
    // in each subproject's classloader
    alias(libs.plugins.androidApplication) apply false
    alias(libs.plugins.androidMultiplatformLibrary) apply false
    alias(libs.plugins.composeMultiplatform) apply false
    alias(libs.plugins.composeCompiler) apply false
    alias(libs.plugins.kotlinMultiplatform) apply false
    alias(libs.plugins.kotlinSerialization) apply false
    alias(libs.plugins.sqlDelight) apply false
}
```

- [ ] **Step 2: 验证构建配置**

Run: `./gradlew help --quiet`
Expected: BUILD SUCCESSFUL

- [ ] **Step 3: Commit**

```bash
git add build.gradle.kts
git commit -m "chore: register serialization and SQLDelight plugins in root build file"
```

---

### Task 3: 配置 shared 模块构建文件

**Files:**
- Modify: `shared/build.gradle.kts`

- [ ] **Step 1: 更新 shared/build.gradle.kts — 添加插件和依赖**

将整个文件替换为：

```kotlin
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidMultiplatformLibrary)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.kotlinSerialization)
    alias(libs.plugins.sqlDelight)
}

kotlin {
    listOf(
        iosArm64(),
        iosSimulatorArm64()
    ).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "Shared"
            isStatic = true
        }
    }

    androidLibrary {
       namespace = "com.zs.kmptest.shared"
       compileSdk = libs.versions.android.compileSdk.get().toInt()
       minSdk = libs.versions.android.minSdk.get().toInt()

       compilerOptions {
           jvmTarget = JvmTarget.JVM_11
       }
       androidResources {
           enable = true
       }
       withHostTest {
           isIncludeAndroidResources = true
       }
    }

    sourceSets {
        androidMain.dependencies {
            implementation(libs.compose.uiToolingPreview)
            implementation(libs.ktor.client.okhttp)
            implementation(libs.sqldelight.android.driver)
        }
        iosMain.dependencies {
            implementation(libs.ktor.client.darwin)
            implementation(libs.sqldelight.native.driver)
        }
        commonMain.dependencies {
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
            implementation(libs.compose.ui)
            implementation(libs.compose.components.resources)
            implementation(libs.compose.uiToolingPreview)
            implementation(libs.androidx.lifecycle.viewmodelCompose)
            implementation(libs.androidx.lifecycle.runtimeCompose)

            // Ktor
            implementation(libs.ktor.core)
            implementation(libs.ktor.content.negotiation)
            implementation(libs.ktor.serialization.json)
            implementation(libs.ktor.client.logging)

            // Serialization
            implementation(libs.kotlinx.serialization.json)

            // Coroutines
            implementation(libs.kotlinx.coroutines.core)

            // SQLDelight
            implementation(libs.sqldelight.runtime)
            implementation(libs.sqldelight.coroutines.extensions)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.kotlinx.coroutines.test)
        }
    }
}

sqldelight {
    databases {
        create("SharedDatabase") {
            packageName = "com.zs.kmptest.database"
        }
    }
}

dependencies {
    androidRuntimeClasspath(libs.compose.uiTooling)
}
```

- [ ] **Step 2: 验证 Gradle sync**

Run: `./gradlew :shared:dependencies --configuration commonMainCompileClasspath 2>&1 | head -50`
Expected: 能看到 ktor、kotlinx-serialization、sqldelight 依赖被解析

- [ ] **Step 3: Commit**

```bash
git add shared/build.gradle.kts
git commit -m "chore: configure Ktor, serialization, SQLDelight in shared module"
```

---

### Task 4: 创建网络层 — ApiResult 封装

**Files:**
- Create: `shared/src/commonMain/kotlin/com/zs/kmptest/network/ApiResult.kt`
- Create: `shared/src/commonTest/kotlin/com/zs/kmptest/network/ApiResultTest.kt`

- [ ] **Step 1: 编写 ApiResult 测试**

创建 `shared/src/commonTest/kotlin/com/zs/kmptest/network/ApiResultTest.kt`：

```kotlin
package com.zs.kmptest.network

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ApiResultTest {

    @Test
    fun successHoldsData() {
        val result = ApiResult.Success("hello")
        assertTrue(result is ApiResult.Success)
        assertEquals("hello", result.data)
    }

    @Test
    fun errorHoldsMessageAndCode() {
        val result = ApiResult.Error("Not Found", 404)
        assertTrue(result is ApiResult.Error)
        assertEquals("Not Found", result.message)
        assertEquals(404, result.code)
    }

    @Test
    fun errorWithNullCode() {
        val result = ApiResult.Error("Network error", null)
        assertTrue(result is ApiResult.Error)
        assertEquals("Network error", result.message)
        assertEquals(null, result.code)
    }

    @Test
    fun getOrNullReturnsDataOnSuccess() {
        val result = ApiResult.Success(42)
        assertEquals(42, result.getOrNull())
    }

    @Test
    fun getOrNullReturnsNullOnError() {
        val result = ApiResult.Error("fail", 500)
        assertEquals(null, result.getOrNull())
    }
}
```

- [ ] **Step 2: 运行测试确认失败**

Run: `./gradlew :shared:testAndroidHostTest --tests "com.zs.kmptest.network.ApiResultTest" 2>&1 | tail -20`
Expected: FAIL — ApiResult 类不存在

- [ ] **Step 3: 编写 ApiResult 实现**

创建 `shared/src/commonMain/kotlin/com/zs/kmptest/network/ApiResult.kt`：

```kotlin
package com.zs.kmptest.network

sealed class ApiResult<out T> {
    data class Success<T>(val data: T) : ApiResult<T>()
    data class Error(val message: String, val code: Int? = null) : ApiResult<Nothing>()

    fun getOrNull(): T? = when (this) {
        is Success -> data
        is Error -> null
    }
}
```

- [ ] **Step 4: 运行测试确认通过**

Run: `./gradlew :shared:testAndroidHostTest --tests "com.zs.kmptest.network.ApiResultTest"`
Expected: All tests PASS

- [ ] **Step 5: Commit**

```bash
git add shared/src/commonMain/kotlin/com/zs/kmptest/network/ApiResult.kt shared/src/commonTest/kotlin/com/zs/kmptest/network/ApiResultTest.kt
git commit -m "feat: add ApiResult sealed class for unified network error handling"
```

---

### Task 5: 创建网络层 — HttpClientFactory expect/actual

**Files:**
- Create: `shared/src/commonMain/kotlin/com/zs/kmptest/network/HttpClientFactory.kt`
- Create: `shared/src/androidMain/kotlin/com/zs/kmptest/network/HttpClientFactory.android.kt`
- Create: `shared/src/iosMain/kotlin/com/zs/kmptest/network/HttpClientFactory.ios.kt`

- [ ] **Step 1: 创建 expect 声明**

创建 `shared/src/commonMain/kotlin/com/zs/kmptest/network/HttpClientFactory.kt`：

```kotlin
package com.zs.kmptest.network

import io.ktor.client.HttpClient

expect fun createHttpClient(): HttpClient
```

- [ ] **Step 2: 创建 Android actual 实现**

创建 `shared/src/androidMain/kotlin/com/zs/kmptest/network/HttpClientFactory.android.kt`：

```kotlin
package com.zs.kmptest.network

import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp

actual fun createHttpClient(): HttpClient = HttpClient(OkHttp)
```

- [ ] **Step 3: 创建 iOS actual 实现**

创建 `shared/src/iosMain/kotlin/com/zs/kmptest/network/HttpClientFactory.ios.kt`：

```kotlin
package com.zs.kmptest.network

import io.ktor.client.HttpClient
import io.ktor.client.engine.darwin.Darwin

actual fun createHttpClient(): HttpClient = HttpClient(Darwin)
```

- [ ] **Step 4: 验证编译**

Run: `./gradlew :shared:compileKotlinAndroid`
Expected: BUILD SUCCESSFUL

- [ ] **Step 5: Commit**

```bash
git add shared/src/commonMain/kotlin/com/zs/kmptest/network/HttpClientFactory.kt shared/src/androidMain/kotlin/com/zs/kmptest/network/HttpClientFactory.android.kt shared/src/iosMain/kotlin/com/zs/kmptest/network/HttpClientFactory.ios.kt
git commit -m "feat: add HttpClientFactory expect/actual with OkHttp and Darwin engines"
```

---

### Task 6: 创建网络层 — KtorClient 封装

**Files:**
- Create: `shared/src/commonMain/kotlin/com/zs/kmptest/network/KtorClient.kt`

- [ ] **Step 1: 编写 KtorClient 封装**

创建 `shared/src/commonMain/kotlin/com/zs/kmptest/network/KtorClient.kt`：

```kotlin
package com.zs.kmptest.network

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

class KtorClient {
    val httpClient = createHttpClient().config {
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
                isLenient = true
            })
        }
        install(Logging) {
            level = LogLevel.INFO
        }
        defaultRequest {
            contentType(ContentType.Application.Json)
        }
    }

    suspend inline fun <reified T> get(url: String): ApiResult<T> {
        return try {
            val response: T = httpClient.get(url).body()
            ApiResult.Success(response)
        } catch (e: Exception) {
            ApiResult.Error(e.message ?: "Unknown error")
        }
    }

    suspend inline fun <reified T, reified B> post(url: String, body: B): ApiResult<T> {
        return try {
            val response: T = httpClient.post(url) {
                setBody(body)
            }.body()
            ApiResult.Success(response)
        } catch (e: Exception) {
            ApiResult.Error(e.message ?: "Unknown error")
        }
    }
}
```

- [ ] **Step 2: 验证编译**

Run: `./gradlew :shared:compileKotlinAndroid`
Expected: BUILD SUCCESSFUL

- [ ] **Step 3: Commit**

```bash
git add shared/src/commonMain/kotlin/com/zs/kmptest/network/KtorClient.kt
git commit -m "feat: add KtorClient with JSON config, logging, and ApiResult wrappers"
```

---

### Task 7: 创建示例 DTO

**Files:**
- Create: `shared/src/commonMain/kotlin/com/zs/kmptest/model/ExampleDto.kt`
- Create: `shared/src/commonTest/kotlin/com/zs/kmptest/model/ExampleDtoTest.kt`

- [ ] **Step 1: 编写 DTO 序列化测试**

创建 `shared/src/commonTest/kotlin/com/zs/kmptest/model/ExampleDtoTest.kt`：

```kotlin
package com.zs.kmptest.model

import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals

class ExampleDtoTest {

    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun deserializeExampleResponse() {
        val input = """{"id":1,"name":"Test","description":"A test item"}"""
        val dto = json.decodeFromString<ExampleDto>(input)
        assertEquals(1L, dto.id)
        assertEquals("Test", dto.name)
        assertEquals("A test item", dto.description)
    }

    @Test
    fun serializeExampleResponse() {
        val dto = ExampleDto(id = 2L, name = "Hello", description = "World")
        val output = json.encodeToString(ExampleDto.serializer(), dto)
        assertEquals("""{"id":2,"name":"Hello","description":"World"}""", output)
    }

    @Test
    fun deserializeExampleResponseList() {
        val input = """[{"id":1,"name":"A","description":"Desc A"},{"id":2,"name":"B","description":"Desc B"}]"""
        val list = json.decodeFromString<List<ExampleDto>>(input)
        assertEquals(2, list.size)
        assertEquals("A", list[0].name)
        assertEquals("B", list[1].name)
    }
}
```

- [ ] **Step 2: 运行测试确认失败**

Run: `./gradlew :shared:testAndroidHostTest --tests "com.zs.kmptest.model.ExampleDtoTest" 2>&1 | tail -20`
Expected: FAIL — ExampleDto 类不存在

- [ ] **Step 3: 编写 ExampleDto**

创建 `shared/src/commonMain/kotlin/com/zs/kmptest/model/ExampleDto.kt`：

```kotlin
package com.zs.kmptest.model

import kotlinx.serialization.Serializable

@Serializable
data class ExampleDto(
    val id: Long,
    val name: String,
    val description: String
)
```

- [ ] **Step 4: 运行测试确认通过**

Run: `./gradlew :shared:testAndroidHostTest --tests "com.zs.kmptest.model.ExampleDtoTest"`
Expected: All tests PASS

- [ ] **Step 5: Commit**

```bash
git add shared/src/commonMain/kotlin/com/zs/kmptest/model/ExampleDto.kt shared/src/commonTest/kotlin/com/zs/kmptest/model/ExampleDtoTest.kt
git commit -m "feat: add ExampleDto with serialization tests"
```

---

### Task 8: 创建数据库层 — SQLDelight Schema 和 expect/actual

**Files:**
- Create: `shared/src/commonMain/sqldelight/com/zs/kmptest/database/Example.sq`
- Create: `shared/src/commonMain/kotlin/com/zs/kmptest/database/DatabaseDriverFactory.kt`
- Create: `shared/src/androidMain/kotlin/com/zs/kmptest/database/DatabaseDriverFactory.android.kt`
- Create: `shared/src/iosMain/kotlin/com/zs/kmptest/database/DatabaseDriverFactory.ios.kt`

- [ ] **Step 1: 创建 SQLDelight schema**

创建目录 `shared/src/commonMain/sqldelight/com/zs/kmptest/database/`，然后创建 `Example.sq`：

```sql
CREATE TABLE example (
    id INTEGER NOT NULL PRIMARY KEY,
    name TEXT NOT NULL,
    description TEXT NOT NULL
);

selectAll:
SELECT * FROM example;

selectById:
SELECT * FROM example WHERE id = ?;

insert:
INSERT OR REPLACE INTO example(id, name, description) VALUES (?, ?, ?);

deleteById:
DELETE FROM example WHERE id = ?;

deleteAll:
DELETE FROM example;
```

- [ ] **Step 2: 创建 expect 声明**

创建 `shared/src/commonMain/kotlin/com/zs/kmptest/database/DatabaseDriverFactory.kt`：

```kotlin
package com.zs.kmptest.database

import app.cash.sqldelight.db.SqlDriver

expect fun createDatabaseDriver(): SqlDriver
```

- [ ] **Step 3: 创建 Android actual 实现**

创建 `shared/src/androidMain/kotlin/com/zs/kmptest/database/DatabaseDriverFactory.android.kt`：

```kotlin
package com.zs.kmptest.database

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.android.AndroidSqliteDriver

actual fun createDatabaseDriver(): SqlDriver =
    AndroidSqliteDriver(SharedDatabase.Schema, appContext, "shared.db")
```

注意：Android 需要 Context，这里引用 `appContext`，将在 Task 9 中通过 Platform 对象提供。

- [ ] **Step 4: 创建 iOS actual 实现**

创建 `shared/src/iosMain/kotlin/com/zs/kmptest/database/DatabaseDriverFactory.ios.kt`：

```kotlin
package com.zs.kmptest.database

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.native.NativeSqliteDriver

actual fun createDatabaseDriver(): SqlDriver =
    NativeSqliteDriver(SharedDatabase.Schema, "shared.db")
```

- [ ] **Step 5: 触发 SQLDelight 代码生成并验证**

Run: `./gradlew :shared:generateCommonMainSharedDatabaseInterface`
Expected: BUILD SUCCESSFUL，SQLDelight 生成了 `SharedDatabase` 类

- [ ] **Step 6: Commit**

```bash
git add shared/src/commonMain/sqldelight/ shared/src/commonMain/kotlin/com/zs/kmptest/database/DatabaseDriverFactory.kt shared/src/androidMain/kotlin/com/zs/kmptest/database/DatabaseDriverFactory.android.kt shared/src/iosMain/kotlin/com/zs/kmptest/database/DatabaseDriverFactory.ios.kt
git commit -m "feat: add SQLDelight schema, DatabaseDriverFactory expect/actual"
```

---

### Task 9: 提供 Android Context 供数据库使用

**Files:**
- Modify: `shared/src/commonMain/kotlin/com/zs/kmptest/Platform.kt`
- Modify: `shared/src/androidMain/kotlin/com/zs/kmptest/Platform.android.kt`
- Modify: `shared/src/iosMain/kotlin/com/zs/kmptest/Platform.ios.kt`
- Create: `androidApp/src/main/kotlin/com/zs/kmptest/AppContext.kt`
- Modify: `androidApp/src/main/AndroidManifest.xml`

Android 的 `AndroidSqliteDriver` 需要 Context。通过在 shared 模块添加 `expect` 的 `appContext` 属性，Android 侧在 Application 初始化时赋值。

- [ ] **Step 1: 在 Platform.kt 中添加 expect appContext**

修改 `shared/src/commonMain/kotlin/com/zs/kmptest/Platform.kt`：

```kotlin
package com.zs.kmptest

import android.content.Context

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform

expect val appContext: Context
```

等一下 — `Context` 是 Android 类型，不能在 commonMain 中直接引用。改用另一种方式：通过 `expect fun initAppContext(context: Any)` 在 commonMain 声明，Android 侧传入 Context 并存入伴生对象。

最终方案：在 `shared/src/commonMain/kotlin/com/zs/kmptest/Platform.kt` 保持不变，改为在 `DatabaseDriverFactory.android.kt` 中直接接收 Context 参数。

修改 `shared/src/commonMain/kotlin/com/zs/kmptest/database/DatabaseDriverFactory.kt`：

```kotlin
package com.zs.kmptest.database

import app.cash.sqldelight.db.SqlDriver

expect fun createDatabaseDriver(): SqlDriver
```

保持 expect 不变。Android 侧通过内部持有 Context 引用来实现。创建一个 `AppContextProvider` 来持有 Android Context。

- [ ] **Step 2: 创建 AppContextProvider**

创建 `shared/src/androidMain/kotlin/com/zs/kmptest/AppContextProvider.kt`：

```kotlin
package com.zs.kmptest

import android.content.Context

object AppContextProvider {
    lateinit var context: Context
}
```

- [ ] **Step 3: 更新 Android DatabaseDriverFactory 使用 AppContextProvider**

修改 `shared/src/androidMain/kotlin/com/zs/kmptest/database/DatabaseDriverFactory.android.kt`：

```kotlin
package com.zs.kmptest.database

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import com.zs.kmptest.AppContextProvider

actual fun createDatabaseDriver(): SqlDriver =
    AndroidSqliteDriver(SharedDatabase.Schema, AppContextProvider.context, "shared.db")
```

- [ ] **Step 4: 创建 Android Application 类初始化 Context**

创建 `androidApp/src/main/kotlin/com/zs/kmptest/App.kt`：

```kotlin
package com.zs.kmptest

import android.app.Application

class App : Application() {
    override fun onCreate() {
        super.onCreate()
        AppContextProvider.context = applicationContext
    }
}
```

- [ ] **Step 5: 在 AndroidManifest.xml 中注册 Application 类**

修改 `androidApp/src/main/AndroidManifest.xml`，在 `<application>` 标签添加 `android:name`：

```xml
<application
    android:name="com.zs.kmptest.App"
    android:allowBackup="true"
    ...
```

- [ ] **Step 6: 验证 Android 编译**

Run: `./gradlew :androidApp:assembleDebug`
Expected: BUILD SUCCESSFUL

- [ ] **Step 7: Commit**

```bash
git add shared/src/androidMain/kotlin/com/zs/kmptest/AppContextProvider.kt shared/src/androidMain/kotlin/com/zs/kmptest/database/DatabaseDriverFactory.android.kt androidApp/src/main/kotlin/com/zs/kmptest/App.kt androidApp/src/main/AndroidManifest.xml
git commit -m "feat: add AppContextProvider for Android database driver initialization"
```

---

### Task 10: 创建数据库层 — AppDatabase 封装

**Files:**
- Create: `shared/src/commonMain/kotlin/com/zs/kmptest/database/AppDatabase.kt`

- [ ] **Step 1: 编写 AppDatabase 封装**

创建 `shared/src/commonMain/kotlin/com/zs/kmptest/database/AppDatabase.kt`：

```kotlin
package com.zs.kmptest.database

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.Flow

class AppDatabase {
    private val driver = createDatabaseDriver()
    private val database = SharedDatabase(driver)

    val exampleQueries = database.exampleQueries

    fun getAllExamples(): Flow<List<Example>> =
        exampleQueries.selectAll().asFlow().mapToList(Dispatchers.IO)

    fun insertExample(id: Long, name: String, description: String) {
        exampleQueries.insert(id, name, description)
    }

    fun deleteExampleById(id: Long) {
        exampleQueries.deleteById(id)
    }

    fun deleteAllExamples() {
        exampleQueries.deleteAll()
    }
}
```

- [ ] **Step 2: 验证编译**

Run: `./gradlew :shared:compileKotlinAndroid`
Expected: BUILD SUCCESSFUL

- [ ] **Step 3: Commit**

```bash
git add shared/src/commonMain/kotlin/com/zs/kmptest/database/AppDatabase.kt
git commit -m "feat: add AppDatabase wrapper with Flow-based query methods"
```

---

### Task 11: 全量构建验证

**Files:** 无变更

- [ ] **Step 1: 运行 Android 全量构建**

Run: `./gradlew :androidApp:assembleDebug`
Expected: BUILD SUCCESSFUL

- [ ] **Step 2: 运行所有 Android 测试**

Run: `./gradlew :shared:testAndroidHostTest`
Expected: All tests PASS

- [ ] **Step 3: 验证 SQLDelight 代码生成**

Run: `./gradlew :shared:generateCommonMainSharedDatabaseInterface`
Expected: BUILD SUCCESSFUL

- [ ] **Step 4: 更新 CLAUDE.md 添加新依赖信息**

在 CLAUDE.md 的"Key Versions"表格中追加：

```markdown
| Ktor | 3.1.3 |
| kotlinx.serialization | 1.8.1 |
| SQLDelight | 2.0.2 |
| kotlinx-coroutines | 1.10.2 |
```

在 CLAUDE.md 架构部分追加网络和数据库相关说明。

- [ ] **Step 5: Commit**

```bash
git add CLAUDE.md
git commit -m "docs: update CLAUDE.md with networking and database info"
```
