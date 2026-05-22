package com.zs.kmptest.model.ai

enum class CompanionPersonality(val key: String, val label: String) {
    GENTLE("gentle", "温柔陪伴型"),
    STRICT("strict", "严格教练型"),
    HOT_BLOODED("hot_blooded", "热血战友型"),
    ANALYTICAL("analytical", "冷静分析型"),
    HUMOROUS("humorous", "幽默朋友型");

    companion object {
        fun fromKey(key: String): CompanionPersonality =
            entries.find { it.key == key } ?: GENTLE
    }
}