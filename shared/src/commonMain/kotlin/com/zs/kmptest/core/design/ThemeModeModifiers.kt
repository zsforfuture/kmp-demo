package com.zs.kmptest.core.design

import com.zs.kmptest.model.theme.ThemeMode

data class ThemeModeModifier(
    val saturationFactor: Float,
    val animationSpeedFactor: Float,
    val maxVisibleCards: Int,
    val isLowPressure: Boolean
)

fun getThemeModeModifier(mode: ThemeMode): ThemeModeModifier = when (mode) {
    ThemeMode.CALM_FOCUS -> ThemeModeModifier(1.0f, 1.0f, 6, false)
    ThemeMode.BATTLE_MODE -> ThemeModeModifier(1.2f, 1.3f, 5, false)
    ThemeMode.GROWTH_DIARY -> ThemeModeModifier(1.0f, 0.9f, 5, false)
    ThemeMode.QUICK_TRAINING -> ThemeModeModifier(1.1f, 1.1f, 4, false)
    ThemeMode.LOW_ENERGY_REPAIR -> ThemeModeModifier(0.6f, 0.5f, 3, true)
    ThemeMode.GROWTH_MEMORIAL -> ThemeModeModifier(1.1f, 1.0f, 5, false)
    ThemeMode.FOCUS_STABLE -> ThemeModeModifier(1.0f, 0.8f, 5, false)
}
