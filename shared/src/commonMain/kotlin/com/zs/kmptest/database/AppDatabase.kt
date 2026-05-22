package com.zs.kmptest.database

class AppDatabase {
    private val driver = createDatabaseDriver()
    val database = SharedDatabase(driver)

    val userProfileQueries = database.user_profileQueries
    val abilityStatsQueries = database.ability_statsQueries
    val habitEnemyQueries = database.habit_enemyQueries
    val trainingSessionQueries = database.training_sessionQueries
    val pomodoroSessionQueries = database.pomodoro_sessionQueries
    val battleRecordQueries = database.battle_recordQueries
    val aiConfigQueries = database.ai_configQueries
    val companionProfileQueries = database.ai_companion_profileQueries
    val aiSummaryQueries = database.ai_summaryQueries
    val adaptiveUiStateQueries = database.adaptive_ui_stateQueries
    val interactionEventQueries = database.page_interaction_eventQueries
    val themeStateQueries = database.living_theme_stateQueries
    val achievementQueries = database.achievementQueries
    val reminderQueries = database.habit_reminderQueries
    val memoryArtifactQueries = database.growth_memory_artifactQueries
}