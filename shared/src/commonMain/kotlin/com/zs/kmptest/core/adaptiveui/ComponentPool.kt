package com.zs.kmptest.core.adaptiveui

object ComponentPool {
    const val LEVEL_HEADER = "LevelHeader"
    const val TODAY_QUEST = "TodayQuest"
    const val ACTIVE_ENEMY = "ActiveEnemy"
    const val POMODORO_FOCUS = "PomodoroFocus"
    const val RECOMMENDED_TRAINING = "RecommendedTraining"
    const val AI_INSIGHT = "AiInsight"
    const val GROWTH_RADAR = "GrowthRadar"
    const val STREAK_CALENDAR = "StreakCalendar"
    const val RISK_REMINDER = "RiskReminder"

    val HOME_ALL = listOf(
        LEVEL_HEADER, TODAY_QUEST, ACTIVE_ENEMY, POMODORO_FOCUS,
        RECOMMENDED_TRAINING, AI_INSIGHT, GROWTH_RADAR, STREAK_CALENDAR, RISK_REMINDER
    )

    const val TRAINING_RECOMMENDED = "RecommendedTraining"
    const val WEAKNESS_FOCUS = "WeaknessFocus"
    const val QUICK_START = "QuickStartTraining"
    const val TRAINING_PRINCIPLE = "TrainingPrinciple"
    const val DIFFICULTY_ADJUST = "DifficultyAdjust"
    const val RECENT_RESULT = "RecentTrainingResult"

    val TRAINING_ALL = listOf(
        TRAINING_RECOMMENDED, WEAKNESS_FOCUS, QUICK_START,
        TRAINING_PRINCIPLE, DIFFICULTY_ADJUST, RECENT_RESULT
    )

    const val ENEMY_ACTIVE = "ActiveEnemy"
    const val ENEMY_RISK_TIMELINE = "EnemyRiskTimeline"
    const val REPLACEMENT_ACTION = "ReplacementAction"
    const val BATTLE_CHALLENGE = "BattleChallenge"
    const val VICTORY_PROGRESS = "VictoryProgress"
    const val RELAPSE_REFLECTION = "RelapseReflection"

    val BATTLE_ALL = listOf(
        ENEMY_ACTIVE, ENEMY_RISK_TIMELINE, REPLACEMENT_ACTION,
        BATTLE_CHALLENGE, VICTORY_PROGRESS, RELAPSE_REFLECTION
    )

    const val SUGGESTED_TASK = "SuggestedFocusTask"
    const val DURATION_RECOMMENDATION = "DurationRecommendation"
    const val ENVIRONMENT_CHECKLIST = "FocusEnvironmentChecklist"
    const val BREAK_SUGGESTION = "BreakSuggestion"
    const val ENEMY_DAMAGE_PREVIEW = "LinkedEnemyDamagePreview"
    const val FOCUS_HISTORY_INSIGHT = "FocusHistoryInsight"

    val FOCUS_ALL = listOf(
        SUGGESTED_TASK, DURATION_RECOMMENDATION, ENVIRONMENT_CHECKLIST,
        BREAK_SUGGESTION, ENEMY_DAMAGE_PREVIEW, FOCUS_HISTORY_INSIGHT
    )

    const val DAILY_INSIGHT = "DailyInsight"
    const val MONTHLY_PATTERN = "MonthlyPattern"
    const val ABILITY_CHANGE = "AbilityChange"
    const val ENEMY_BATTLE_SUMMARY = "EnemyBattleSummary"
    const val NEXT_STAGE_PLAN = "NextStagePlan"
    const val PERSONALITY_MESSAGE = "PersonalityMessage"

    val SUMMARY_ALL = listOf(
        DAILY_INSIGHT, MONTHLY_PATTERN, ABILITY_CHANGE,
        ENEMY_BATTLE_SUMMARY, NEXT_STAGE_PLAN, PERSONALITY_MESSAGE
    )

    fun allForPage(page: String): List<String> = when (page) {
        "home" -> HOME_ALL
        "growth_training" -> TRAINING_ALL
        "growth_battle" -> BATTLE_ALL
        "growth_focus" -> FOCUS_ALL
        "summary" -> SUMMARY_ALL
        else -> HOME_ALL
    }
}
