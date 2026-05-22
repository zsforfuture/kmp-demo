package com.zs.kmptest.model.ai

enum class SummaryType(val key: String) {
    DAILY("daily"),
    MONTHLY("monthly"),
    YEARLY("yearly");

    companion object {
        fun fromKey(key: String): SummaryType =
            entries.find { it.key == key } ?: DAILY
    }
}