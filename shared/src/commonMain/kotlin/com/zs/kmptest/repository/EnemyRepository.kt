package com.zs.kmptest.repository

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import app.cash.sqldelight.coroutines.mapToOneOrNull
import com.zs.kmptest.database.AppDatabase
import com.zs.kmptest.model.enemy.BattleActionType
import com.zs.kmptest.model.enemy.BattleRecord
import com.zs.kmptest.model.enemy.EnemyStatus
import com.zs.kmptest.model.enemy.HabitEnemy
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json

class EnemyRepository(private val db: AppDatabase) {
    private val json = Json { ignoreUnknownKeys = true }

    fun getActiveEnemies(userId: String): Flow<List<HabitEnemy>> =
        db.habitEnemyQueries.selectActiveEnemies(userId)
            .asFlow().mapToList(Dispatchers.IO)
            .map { list -> list.map { it.toDomain() } }

    fun getEnemyById(id: String): Flow<HabitEnemy?> =
        db.habitEnemyQueries.selectEnemyById(id)
            .asFlow().mapToOneOrNull(Dispatchers.IO)
            .map { it?.toDomain() }

    fun saveEnemy(enemy: HabitEnemy) {
        db.habitEnemyQueries.insertEnemy(
            enemy.id, enemy.userId, enemy.name, enemy.habitType,
            enemy.description, enemy.triggerScene,
            json.encodeToString(kotlinx.serialization.serializer<List<String>>(), enemy.commonCauses),
            enemy.hp.toLong(), enemy.maxHp.toLong(), enemy.attackPower.toLong(),
            json.encodeToString(kotlinx.serialization.serializer<List<String>>(), enemy.weakness),
            json.encodeToString(kotlinx.serialization.serializer<List<String>>(), enemy.replacementActions),
            enemy.status.key, enemy.phase, enemy.sealedAt,
            enemy.createdAt, enemy.updatedAt
        )
    }

    fun updateEnemyHp(enemyId: String, hp: Int, status: EnemyStatus, sealedAt: Long?, updatedAt: Long) {
        db.habitEnemyQueries.updateEnemyHp(hp.toLong(), status.key, sealedAt, updatedAt, enemyId)
    }

    fun getBattleRecords(enemyId: String): Flow<List<BattleRecord>> =
        db.battleRecordQueries.selectBattleRecordsByEnemy(enemyId)
            .asFlow().mapToList(Dispatchers.IO)
            .map { list -> list.map { it.toBattleDomain() } }

    fun saveBattleRecord(record: BattleRecord) {
        db.battleRecordQueries.insertBattleRecord(
            record.id, record.userId, record.enemyId,
            record.actionType.key, record.damage.toLong(),
            record.triggerReason, record.xpEarned.toLong(),
            record.aiFeedback, record.createdAt
        )
    }

    private fun com.zs.kmptest.database.Habit_enemy.toDomain() = HabitEnemy(
        id = id, userId = user_id, name = name, habitType = habit_type,
        description = description, triggerScene = trigger_scene,
        commonCauses = runCatching { json.decodeFromString<List<String>>(common_causes) }.getOrDefault(emptyList()),
        hp = hp.toInt(), maxHp = max_hp.toInt(), attackPower = attack_power.toInt(),
        weakness = runCatching { json.decodeFromString<List<String>>(weakness) }.getOrDefault(emptyList()),
        replacementActions = runCatching { json.decodeFromString<List<String>>(replacement_actions) }.getOrDefault(emptyList()),
        status = EnemyStatus.fromKey(status), phase = phase, sealedAt = sealed_at,
        createdAt = created_at, updatedAt = updated_at
    )

    private fun com.zs.kmptest.database.Battle_record.toBattleDomain() = BattleRecord(
        id = id, userId = user_id, enemyId = enemy_id,
        actionType = BattleActionType.fromKey(action_type),
        damage = damage.toInt(), triggerReason = trigger_reason,
        xpEarned = xp_earned.toInt(), aiFeedback = ai_feedback,
        createdAt = created_at
    )
}
