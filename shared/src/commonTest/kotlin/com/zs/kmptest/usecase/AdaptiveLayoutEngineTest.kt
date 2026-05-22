package com.zs.kmptest.usecase

import com.zs.kmptest.model.ai.CompanionPersonality
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class AdaptiveLayoutEngineTest {
    private val engine = AdaptiveLayoutEngine()

    @Test
    fun testDefaultHomeLayout() {
        val result = engine.computeLayout(
            page = "home",
            personality = CompanionPersonality.GENTLE,
            hasActiveEnemy = false,
            frequentPomodoroUser = false,
            recentSkips = 0
        )
        assertTrue(result.componentOrder.contains("LevelHeader"))
        assertTrue(result.componentOrder.size <= 9)
    }

    @Test
    fun testBattleUserSeesEnemyFirst() {
        val result = engine.computeLayout(
            page = "home",
            personality = CompanionPersonality.HOT_BLOODED,
            hasActiveEnemy = true,
            frequentPomodoroUser = false,
            recentSkips = 0
        )
        assertEquals("ActiveEnemy", result.componentOrder.first())
    }

    @Test
    fun testLowEnergyUserSeesMinimalCards() {
        val result = engine.computeLayout(
            page = "home",
            personality = CompanionPersonality.GENTLE,
            hasActiveEnemy = false,
            frequentPomodoroUser = false,
            recentSkips = 3
        )
        assertTrue(result.componentOrder.size <= 3)
    }
}
