package com.zs.kmptest.model.theme

enum class EnergyState(val key: String) {
    HIGH("high"),
    MEDIUM("medium"),
    LOW("low"),
    CRITICAL("critical");

    companion object {
        fun fromKey(key: String): EnergyState =
            entries.find { it.key == key } ?: MEDIUM
    }
}