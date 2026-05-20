# KMP 网络请求与数据库脚手架设计

## 目标

为 KMP 项目添加 Ktor（网络请求）和 SQLDelight（数据库）的统一封装层，作为后续业务开发的基础脚手架。

## 技术选型

| 功能 | 库 | 版本 |
|---|---|---|
| HTTP 客户端 | Ktor | 3.1.3 |
| JSON 序列化 | kotlinx.serialization | 1.8.1 |
| 数据库 | SQLDelight | 2.0.2 |
| 协程 | kotlinx-coroutines | 1.10.2 |
| Android Ktor 引擎 | ktor-client-okhttp | 跟随 Ktor |
| iOS Ktor 引擎 | ktor-client-darwin | 跟随 Ktor |
| Android SQL 驱动 | AndroidSqliteDriver | 跟随 SQLDelight |
| iOS SQL 驱动 | NativeSqliteDriver | 跟随 SQLDelight |

## 架构设计

### 网络层

```
shared/src/
  commonMain/kotlin/com/zs/kmptest/network/
    HttpClientFactory.kt    # expect fun createHttpClient(): HttpClient
    KtorClient.kt           # 封装 HttpClient 单例 + JSON 配置
    ApiResult.kt            # sealed class ApiResult<out T> (Success / Error)
  commonMain/kotlin/com/zs/kmptest/model/
    ExampleDto.kt           # 示例 @Serializable DTO
  androidMain/kotlin/com/zs/kmptest/network/
    HttpClientFactory.android.kt  # actual — OkHttp 引擎
  iosMain/kotlin/com/zs/kmptest/network/
    HttpClientFactory.ios.kt      # actual — Darwin 引擎
```

**HttpClientFactory**：
- `commonMain` 声明 `expect fun createHttpClient(): HttpClient`
- `androidMain` 使用 `OkHttp` 引擎创建
- `iosMain` 使用 `Darwin` 引擎创建

**KtorClient**：
- 持有 `HttpClient` 单例
- 配置 JSON（ignoreUnknownKeys = true）、超时、日志
- 提供 `get`/`post` 等便利方法返回 `ApiResult<T>`

**ApiResult**：
- `Success(data: T)` — 请求成功
- `Error(message: String, code: Int?)` — 请求失败（网络错误或 HTTP 错误码）
- 避免业务代码到处 try-catch

### 数据库层

```
shared/src/
  commonMain/sqldelight/com/zs/kmptest/database/
    Example.sq              # SQL 表定义 + 查询语句
  commonMain/kotlin/com/zs/kmptest/database/
    DatabaseDriverFactory.kt  # expect fun createDatabaseDriver(): SqlDriver
    AppDatabase.kt            # 数据库访问封装
  androidMain/kotlin/com/zs/kmptest/database/
    DatabaseDriverFactory.android.kt  # actual — AndroidSqliteDriver
  iosMain/kotlin/com/zs/kmptest/database/
    DatabaseDriverFactory.ios.kt      # actual — NativeSqliteDriver
```

**DatabaseDriverFactory**：
- `commonMain` 声明 `expect fun createDatabaseDriver(): SqlDriver`
- `androidMain` 使用 `AndroidSqliteDriver`（需要 Context）
- `iosMain` 使用 `NativeSqliteDriver`

**AppDatabase**：
- 持有 SQLDelight 生成的 `SharedDatabase` 实例
- 封装常用查询方法为挂起函数
- 示例表 `example`（id, name, description）

### expect/actual 策略

仅两个 expect/actual 点：
1. `HttpClientFactory` — 平台 HTTP 引擎差异
2. `DatabaseDriverFactory` — 平台 SQL 驱动差异 + Android 需要 Context

## 构建配置变更

### libs.versions.toml

新增版本、库和插件声明。

### build.gradle.kts (root)

添加 `kotlinSerialization`、`sqlDelight` 插件别名 apply false。

### shared/build.gradle.kts

- 应用 `kotlinSerialization`、`sqlDelight` 插件
- `commonMain.dependencies`: ktor-core, ktor-content-negotiation, ktor-serialization-json, kotlinx-serialization-json, kotlinx-coroutines-core, sqldelight-runtime, sqldelight-coroutines-extensions
- `androidMain.dependencies`: ktor-client-okhttp, sqldelight-android-driver
- `iosMain.dependencies`: ktor-client-darwin, sqldelight-native-driver
- `commonTest.dependencies`: kotlinx-coroutines-test
- SQLDelight 配置块：数据库名 `SharedDatabase`，包名 `com.zs.kmptest.database`

### androidApp/build.gradle.kts

无变更。Android Context 通过 `Application` 子类或 `ComponentActivity` 传入 `DatabaseDriverFactory`。
