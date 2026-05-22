package com.zs.kmptest.usecase

import com.zs.kmptest.model.theme.ThemeMode

class ThemeEngine {

    fun computeThemeMode(
        completedPomodorosThisWeek: Int,
        activeBattles: Boolean,
        dailySummaryCompleted: Boolean,
        tasksSkippedRecent: Int,
        recentLevelUp: Boolean,
        recentEnemySealed: Boolean
    ): ThemeMode {
        if (tasksSkippedRecent >= 3) return ThemeMode.LOW_ENERGY_REPAIR
        if (recentLevelUp || recentEnemySealed) return ThemeMode.GROWTH_MEMORIAL
        if (activeBattles) return ThemeMode.BATTLE_MODE
        if (completedPomodorosThisWeek >= 3) return ThemeMode.FOCUS_STABLE
        if (dailySummaryCompleted) return ThemeMode.GROWTH_DIARY
        return ThemeMode.CALM_FOCUS
    }
}
