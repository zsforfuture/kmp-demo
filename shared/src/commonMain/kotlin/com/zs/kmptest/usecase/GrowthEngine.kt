package com.zs.kmptest.usecase

import com.zs.kmptest.model.enemy.BattleActionType
import com.zs.kmptest.model.training.TrainingType
import kotlin.math.min
import kotlin.math.roundToInt

data class XpResult(
    val newLevel: Int,
    val newXp: Int,
    val didLevelUp: Boolean
)

class GrowthEngine {

    fun nextLevelXp(level: Int): Int = (100 * level * 1.18).roundToInt()

    fun addXp(currentLevel: Int, currentXp: Int, xpEarned: Int): XpResult {
        var level = currentLevel
        var xp = currentXp + xpEarned
        var didLevelUp = false
        while (xp >= nextLevelXp(level)) {
            xp -= nextLevelXp(level)
            level++
            didLevelUp = true
        }
        return XpResult(level, xp, didLevelUp)
    }

    fun xpForTraining(score: Int, accuracy: Double, difficulty: Int): Int {
        val base = 10 + (score * 0.3).roundToInt()
        val diffBonus = difficulty * 5
        val accBonus = (accuracy * 10).roundToInt()
        return min(base + diffBonus + accBonus, 40).coerceIn(10, 40)
    }

    fun xpForPomodoro(): Int = 25

    fun xpForBattleAction(action: BattleActionType): Int = when (action) {
        BattleActionType.REPLACEMENT -> 30
        BattleActionType.RESIST -> 20
        BattleActionType.POMODORO -> 25
        BattleActionType.STREAK -> 50
        BattleActionType.TRAINING -> 15
        else -> 0
    }

    fun abilityDeltaForTraining(type: TrainingType, difficulty: Int): Map<String, Int> {
        val delta = when (difficulty) {
            1 -> 1; 2 -> 2; else -> 3
        }
        return when (type) {
            TrainingType.QUICK_CLASSIFY -> mapOf("agility" to delta)
            TrainingType.NUMBER_ECHO -> mapOf("memory" to delta)
            TrainingType.DISTRACTION_FILTER -> mapOf("focus" to delta)
        }
    }
}
