package com.zs.kmptest.model.enemy

enum class BattleActionType(val key: String) {
    REPLACEMENT("replacement"),
    RESIST("resist"),
    POMODORO("pomodoro"),
    TRAINING("training"),
    STREAK("streak"),
    RELAPSE("relapse"),
    IGNORE("ignore");

    companion object {
        fun fromKey(key: String): BattleActionType =
            entries.find { it.key == key } ?: RESIST
    }
}