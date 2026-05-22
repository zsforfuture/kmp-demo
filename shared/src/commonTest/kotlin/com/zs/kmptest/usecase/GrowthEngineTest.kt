package com.zs.kmptest.usecase

import com.zs.kmptest.model.enemy.BattleActionType
import com.zs.kmptest.model.training.TrainingType
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class GrowthEngineTest {
    private val engine = GrowthEngine()

    @Test
    fun testNextLevelXp() {
        assertEquals(118, engine.nextLevelXp(1))
        assertEquals(236, engine.nextLevelXp(2))
        assertEquals(590, engine.nextLevelXp(5))
    }

    @Test
    fun testAddXpDoesNotLevelUp() {
        val result = engine.addXp(currentLevel = 1, currentXp = 50, xpEarned = 10)
        assertEquals(1, result.newLevel)
        assertEquals(60, result.newXp)
        assertEquals(false, result.didLevelUp)
    }

    @Test
    fun testAddXpLevelsUp() {
        val result = engine.addXp(currentLevel = 1, currentXp = 110, xpEarned = 10)
        assertEquals(2, result.newLevel)
        assertEquals(2, result.newXp)
        assertEquals(true, result.didLevelUp)
    }

    @Test
    fun testXpForTraining() {
        val easy = engine.xpForTraining(score = 50, accuracy = 0.5, difficulty = 1)
        val hard = engine.xpForTraining(score = 90, accuracy = 0.9, difficulty = 3)
        assertTrue(hard > easy)
        assertTrue(easy >= 10)
        assertTrue(hard <= 40)
    }

    @Test
    fun testXpForPomodoro() {
        assertEquals(25, engine.xpForPomodoro())
    }

    @Test
    fun testXpForBattleAction() {
        assertEquals(30, engine.xpForBattleAction(BattleActionType.REPLACEMENT))
        assertEquals(20, engine.xpForBattleAction(BattleActionType.RESIST))
        assertEquals(25, engine.xpForBattleAction(BattleActionType.POMODORO))
        assertEquals(50, engine.xpForBattleAction(BattleActionType.STREAK))
    }

    @Test
    fun testAbilityDeltaForTraining() {
        val delta = engine.abilityDeltaForTraining(TrainingType.QUICK_CLASSIFY, difficulty = 3)
        assertTrue(delta["agility"]!! > 0)
        assertEquals(null, delta["memory"])

        val memDelta = engine.abilityDeltaForTraining(TrainingType.NUMBER_ECHO, difficulty = 2)
        assertTrue(memDelta["memory"]!! > 0)
    }
}
