package com.zs.kmptest.database

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import com.zs.kmptest.AppContextProvider

actual fun createDatabaseDriver(): SqlDriver =
    AndroidSqliteDriver(SharedDatabase.Schema, AppContextProvider.context, "shared.db")