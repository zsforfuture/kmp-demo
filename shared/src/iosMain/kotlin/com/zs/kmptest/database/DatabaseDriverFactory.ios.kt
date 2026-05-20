package com.zs.kmptest.database

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.native.NativeSqliteDriver

actual fun createDatabaseDriver(): SqlDriver =
    NativeSqliteDriver(SharedDatabase.Schema, "shared.db")