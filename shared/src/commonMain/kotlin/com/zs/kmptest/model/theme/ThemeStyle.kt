package com.zs.kmptest.model.theme

enum class ThemeStyle(val key: String, val label: String) {
    WARM_ORGANIC("warm_organic", "温暖自然"),
    DARK_CYBER("dark_cyber", "暗黑赛博"),
    SOFT_PLAYFUL("soft_playful", "柔和趣味"),
    MINIMAL_CLEAN("minimal_clean", "简约清爽");

    companion object {
        fun fromKey(key: String): ThemeStyle =
            entries.find { it.key == key } ?: WARM_ORGANIC
    }
}