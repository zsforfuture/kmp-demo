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