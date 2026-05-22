package com.zs.kmptest.model.theme

enum class BattleMood(val key: String) {
    ACTIVE("active"),
    CALM("calm"),
    NONE("none");

    companion object {
        fun fromKey(key: String): BattleMood =
            entries.find { it.key == key } ?: NONE
    }
}