package com.zs.kmptest.model.user

enum class GoalType(val key: String, val label: String) {
    FOCUS("focus", "专注力"),
    MEMORY("memory", "记忆力"),
    AGILITY("agility", "思维敏捷"),
    SELF_CONTROL("self_control", "自控力"),
    HABITS("habits", "习惯改善");

    companion object {
        fun fromKey(key: String): GoalType =
            entries.find { it.key == key } ?: FOCUS
    }
}