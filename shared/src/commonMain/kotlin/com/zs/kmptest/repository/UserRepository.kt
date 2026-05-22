package com.zs.kmptest.repository

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToOneOrNull
import com.zs.kmptest.core.util.generateId
import com.zs.kmptest.database.AppDatabase
import com.zs.kmptest.model.user.AbilityStats
import com.zs.kmptest.model.user.GoalType
import com.zs.kmptest.model.user.GrowthSpaceType
import com.zs.kmptest.model.user.UserProfile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json

class UserRepository(private val db: AppDatabase) {
    private val json = Json { ignoreUnknownKeys = true }

    fun getUserProfile(userId: String): Flow<UserProfile?> =
        db.userProfileQueries.selectUserProfile(userId)
            .asFlow().mapToOneOrNull(Dispatchers.IO)
            .map { it?.toDomain() }

    fun getFirstUserProfile(): Flow<UserProfile?> =
        db.userProfileQueries.selectFirstUserProfile()
            .asFlow().mapToOneOrNull(Dispatchers.IO)
            .map { it?.toDomain() }

    fun saveUserProfile(profile: UserProfile) {
        db.userProfileQueries.insertUserProfile(
            profile.id, profile.nickname, profile.createdAt,
            profile.level.toLong(), profile.xp.toLong(), profile.growthPoints.toLong(),
            profile.focusCoins.toLong(), profile.battleEnergy.toLong(),
            if (profile.onboardingCompleted) 1L else 0L,
            json.encodeToString(kotlinx.serialization.serializer<List<String>>(),
                profile.selectedGoals.map { it.key }),
            profile.selectedSpace.key
        )
    }

    fun getAbilityStats(userId: String): Flow<AbilityStats?> =
        db.abilityStatsQueries.selectAbilityStatsByUserId(userId)
            .asFlow().mapToOneOrNull(Dispatchers.IO)
            .map { it?.toAbilityDomain() }

    fun saveAbilityStats(stats: AbilityStats) {
        db.abilityStatsQueries.insertAbilityStats(
            stats.id, stats.userId, stats.agility.toLong(),
            stats.memory.toLong(), stats.focus.toLong(), stats.selfControl.toLong(),
            stats.reflection.toLong(), stats.updatedAt
        )
    }

    fun createDefaultUser(nickname: String): UserProfile {
        val id = generateId()
        val now = kotlinx.datetime.Clock.System.now().toEpochMilliseconds()
        val profile = UserProfile(id = id, nickname = nickname, createdAt = now)
        saveUserProfile(profile)
        val stats = AbilityStats(id = generateId(), userId = id, updatedAt = now)
        saveAbilityStats(stats)
        return profile
    }

    private fun com.zs.kmptest.database.User_profile.toDomain() = UserProfile(
        id = id, nickname = nickname, createdAt = created_at,
        level = level.toInt(), xp = xp.toInt(), growthPoints = growth_points.toInt(),
        focusCoins = focus_coins.toInt(), battleEnergy = battle_energy.toInt(),
        onboardingCompleted = onboarding_completed == 1L,
        selectedGoals = runCatching {
            json.decodeFromString<List<String>>(selected_goals).map { GoalType.fromKey(it) }
        }.getOrDefault(emptyList()),
        selectedSpace = GrowthSpaceType.fromKey(selected_space)
    )

    private fun com.zs.kmptest.database.Ability_stats.toAbilityDomain() = AbilityStats(
        id = id, userId = user_id, agility = agility.toInt(),
        memory = memory.toInt(), focus = focus.toInt(),
        selfControl = self_control.toInt(), reflection = reflection.toInt(),
        updatedAt = updated_at
    )
}
