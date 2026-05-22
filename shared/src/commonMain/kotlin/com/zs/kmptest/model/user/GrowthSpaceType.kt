package com.zs.kmptest.model.user

enum class GrowthSpaceType(val key: String, val label: String) {
    GARDEN("garden", "心灵花园"),
    STUDY("study", "专注书房"),
    CAMP("camp", "战斗营地"),
    STAR_STATION("star_station", "星图航站"),
    MOUNTAIN_HUT("mountain_hut", "山间小屋"),
    FUTURE_LAB("future_lab", "未来实验室");

    companion object {
        fun fromKey(key: String): GrowthSpaceType =
            entries.find { it.key == key } ?: GARDEN
    }
}