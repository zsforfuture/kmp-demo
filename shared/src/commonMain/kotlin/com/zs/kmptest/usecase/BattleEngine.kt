package com.zs.kmptest.usecase

import com.zs.kmptest.model.enemy.BattleActionType
import com.zs.kmptest.model.enemy.EnemyStatus
import kotlin.math.min

data class DamageResult(
    val newHp: Int,
    val newStatus: EnemyStatus
)

data class RelapseResult(val hpRecovered: Int)

class BattleEngine {

    fun damageForAction(action: BattleActionType): Int = when (action) {
        BattleActionType.REPLACEMENT -> 15
        BattleActionType.RESIST -> 10
        BattleActionType.POMODORO -> 20
        BattleActionType.TRAINING -> 12
        BattleActionType.STREAK -> 25
        else -> 0
    }

    fun applyDamage(currentHp: Int, damage: Int, maxHp: Int): DamageResult {
        val newHp = (currentHp - damage).coerceAtLeast(0)
        val newStatus = if (newHp == 0) EnemyStatus.SEALED else EnemyStatus.ACTIVE
        return DamageResult(newHp, newStatus)
    }

    fun applyRelapse(maxHp: Int): RelapseResult {
        val recovered = (maxHp * 0.2).toInt().coerceAtLeast(1)
        return RelapseResult(hpRecovered = recovered)
    }

    fun sealedEnemyReturnHp(maxHp: Int): Int = (maxHp * 0.6).toInt()

    fun calculateMaxHp(frequency: Int): Int = min(100 + frequency * 20, 300)
}
