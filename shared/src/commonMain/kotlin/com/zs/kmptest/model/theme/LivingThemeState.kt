package com.zs.kmptest.model.theme

data class LivingThemeState(
    val id: String,
    val userId: String,
    val baseSpace: String = "garden",
    val growthStage: Int = 1,
    val energyState: EnergyState = EnergyState.MEDIUM,
    val focusRhythm: FocusRhythm = FocusRhythm.INACTIVE,
    val battleMood: BattleMood = BattleMood.NONE,
    val reflectionDepth: Int = 0,
    val activeStyle: ThemeStyle = ThemeStyle.WARM_ORGANIC,
    val activeThemeMode: ThemeMode = ThemeMode.CALM_FOCUS,
    val animationIntensity: Int = 2,
    val updatedAt: Long = 0L
)