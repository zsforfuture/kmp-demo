package com.zs.kmptest.usecase

import com.zs.kmptest.model.enemy.BattleActionType
import com.zs.kmptest.model.enemy.EnemyStatus
import kotlin.test.Test
import kotlin.test.assertEquals

class BattleEngineTest {
    private val engine = BattleEngine()

    @Test
    fun testDamageForAction() {
        assertEquals(15, engine.damageForAction(BattleActionType.REPLACEMENT))
        assertEquals(10, engine.damageForAction(BattleActionType.RESIST))
        assertEquals(20, engine.damageForAction(BattleActionType.POMODORO))
        assertEquals(12, engine.damageForAction(BattleActionType.TRAINING))
        assertEquals(25, engine.damageForAction(BattleActionType.STREAK))
    }

    @Test
    fun testEnemyRecoveryOnRelapse() {
        val result = engine.applyRelapse(maxHp = 100)
        assertEquals(20, result.hpRecovered)
    }

    @Test
    fun testEnemySealedWhenHpZero() {
        val result = engine.applyDamage(currentHp = 10, damage = 15, maxHp = 100)
        assertEquals(0, result.newHp)
        assertEquals(EnemyStatus.SEALED, result.newStatus)
    }

    @Test
    fun testEnemyNotSealedWhenHpRemains() {
        val result = engine.applyDamage(currentHp = 50, damage = 15, maxHp = 100)
        assertEquals(35, result.newHp)
        assertEquals(EnemyStatus.ACTIVE, result.newStatus)
    }

    @Test
    fun testSealedEnemyReturnHp() {
        assertEquals(60, engine.sealedEnemyReturnHp(100))
        assertEquals(180, engine.sealedEnemyReturnHp(300))
    }

    @Test
    fun testCalculateMaxHp() {
        assertEquals(100, engine.calculateMaxHp(frequency = 0))
        assertEquals(200, engine.calculateMaxHp(frequency = 5))
        assertEquals(300, engine.calculateMaxHp(frequency = 20))
    }
}
