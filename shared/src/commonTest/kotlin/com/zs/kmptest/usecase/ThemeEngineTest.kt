package com.zs.kmptest.usecase

import com.zs.kmptest.model.theme.*
import kotlin.test.Test
import kotlin.test.assertEquals

class ThemeEngineTest {
    private val engine = ThemeEngine()

    @Test
    fun testDefaultMode() {
        assertEquals(ThemeMode.CALM_FOCUS, engine.computeThemeMode(
            completedPomodorosThisWeek = 0, activeBattles = false,
            dailySummaryCompleted = false, tasksSkippedRecent = 0,
            recentLevelUp = false, recentEnemySealed = false
        ))
    }

    @Test
    fun testBattleMode() {
        assertEquals(ThemeMode.BATTLE_MODE, engine.computeThemeMode(
            completedPomodorosThisWeek = 0, activeBattles = true,
            dailySummaryCompleted = false, tasksSkippedRecent = 0,
            recentLevelUp = false, recentEnemySealed = false
        ))
    }

    @Test
    fun testLowEnergyRepair() {
        assertEquals(ThemeMode.LOW_ENERGY_REPAIR, engine.computeThemeMode(
            completedPomodorosThisWeek = 0, activeBattles = false,
            dailySummaryCompleted = false, tasksSkippedRecent = 3,
            recentLevelUp = false, recentEnemySealed = false
        ))
    }

    @Test
    fun testFocusStable() {
        assertEquals(ThemeMode.FOCUS_STABLE, engine.computeThemeMode(
            completedPomodorosThisWeek = 4, activeBattles = false,
            dailySummaryCompleted = false, tasksSkippedRecent = 0,
            recentLevelUp = false, recentEnemySealed = false
        ))
    }

    @Test
    fun testGrowthMemorial() {
        assertEquals(ThemeMode.GROWTH_MEMORIAL, engine.computeThemeMode(
            completedPomodorosThisWeek = 0, activeBattles = false,
            dailySummaryCompleted = false, tasksSkippedRecent = 0,
            recentLevelUp = true, recentEnemySealed = false
        ))
    }

    @Test
    fun testGrowthDiary() {
        assertEquals(ThemeMode.GROWTH_DIARY, engine.computeThemeMode(
            completedPomodorosThisWeek = 0, activeBattles = false,
            dailySummaryCompleted = true, tasksSkippedRecent = 0,
            recentLevelUp = false, recentEnemySealed = false
        ))
    }
}
