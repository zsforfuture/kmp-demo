package com.zs.kmptest.repository

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToOneOrNull
import com.zs.kmptest.database.AppDatabase
import com.zs.kmptest.model.theme.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ThemeRepository(private val db: AppDatabase) {

    fun getThemeState(userId: String): Flow<LivingThemeState?> =
        db.themeStateQueries.selectThemeState(userId)
            .asFlow().mapToOneOrNull(Dispatchers.IO)
            .map { it?.toDomain() }

    fun saveThemeState(state: LivingThemeState) {
        db.themeStateQueries.insertThemeState(
            state.id, state.userId, state.baseSpace,
            state.growthStage.toLong(), state.energyState.key,
            state.focusRhythm.key, state.battleMood.key,
            state.reflectionDepth.toLong(), state.activeStyle.key,
            state.activeThemeMode.key, state.animationIntensity.toLong(),
            state.updatedAt
        )
    }

    private fun com.zs.kmptest.database.Living_theme_state.toDomain() = LivingThemeState(
        id = id, userId = user_id, baseSpace = base_space,
        growthStage = growth_stage.toInt(),
        energyState = EnergyState.fromKey(energy_state),
        focusRhythm = FocusRhythm.fromKey(focus_rhythm),
        battleMood = BattleMood.fromKey(battle_mood),
        reflectionDepth = reflection_depth.toInt(),
        activeStyle = ThemeStyle.fromKey(active_style),
        activeThemeMode = ThemeMode.fromKey(active_theme_mode),
        animationIntensity = animation_intensity.toInt(),
        updatedAt = updated_at
    )
}
