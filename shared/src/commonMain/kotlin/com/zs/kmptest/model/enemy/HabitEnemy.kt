package com.zs.kmptest.model.enemy

data class HabitEnemy(
    val id: String,
    val userId: String,
    val name: String,
    val habitType: String,
    val description: String,
    val triggerScene: String = "",
    val commonCauses: List<String> = emptyList(),
    val hp: Int,
    val maxHp: Int,
    val attackPower: Int = 10,
    val weakness: List<String> = emptyList(),
    val replacementActions: List<String> = emptyList(),
    val status: EnemyStatus = EnemyStatus.ACTIVE,
    val phase: String = "",
    val sealedAt: Long? = null,
    val createdAt: Long,
    val updatedAt: Long
)