package com.zs.kmptest.model.theme

enum class ThemeMode(val key: String, val label: String) {
    CALM_FOCUS("calm_focus", "平静专注"),
    BATTLE_MODE("battle_mode", "战斗觉醒"),
    GROWTH_DIARY("growth_diary", "成长日记"),
    QUICK_TRAINING("quick_training", "快速训练"),
    LOW_ENERGY_REPAIR("low_energy_repair", "低能量修复"),
    GROWTH_MEMORIAL("growth_memorial", "成长纪念"),
    FOCUS_STABLE("focus_stable", "专注稳定");

    companion object {
        fun fromKey(key: String): ThemeMode =
            entries.find { it.key == key } ?: CALM_FOCUS
    }
}