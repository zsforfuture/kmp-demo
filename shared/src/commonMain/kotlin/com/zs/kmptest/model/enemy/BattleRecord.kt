package com.zs.kmptest.model.enemy

data class BattleRecord(
    val id: String,
    val userId: String,
    val enemyId: String,
    val actionType: BattleActionType,
    val damage: Int,
    val triggerReason: String = "",
    val xpEarned: Int = 0,
    val aiFeedback: String? = null,
    val createdAt: Long
)