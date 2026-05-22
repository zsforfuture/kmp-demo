package com.zs.kmptest.model.theme

enum class FocusRhythm(val key: String) {
    STABLE("stable"),
    UNSTABLE("unstable"),
    INACTIVE("inactive");

    companion object {
        fun fromKey(key: String): FocusRhythm =
            entries.find { it.key == key } ?: INACTIVE
    }
}