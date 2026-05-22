package com.zs.kmptest.model.enemy

enum class EnemyStatus(val key: String) {
    ACTIVE("active"),
    SEALED("sealed"),
    LURKING("lurking");

    companion object {
        fun fromKey(key: String): EnemyStatus =
            entries.find { it.key == key } ?: ACTIVE
    }
}