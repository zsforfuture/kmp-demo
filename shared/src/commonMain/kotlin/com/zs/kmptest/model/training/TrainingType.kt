package com.zs.kmptest.model.training

enum class TrainingType(val key: String, val label: String, val targetAbility: String) {
    QUICK_CLASSIFY("quick_classify", "快速分类", "agility"),
    NUMBER_ECHO("number_echo", "数字回声", "memory"),
    DISTRACTION_FILTER("distraction_filter", "干扰过滤", "focus");

    companion object {
        fun fromKey(key: String): TrainingType =
            entries.find { it.key == key } ?: QUICK_CLASSIFY
    }
}