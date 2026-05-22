package com.zs.kmptest.model.focus

enum class PomodoroStatus(val key: String) {
    RUNNING("running"),
    PAUSED("paused"),
    COMPLETED("completed"),
    ABANDONED("abandoned");

    companion object {
        fun fromKey(key: String): PomodoroStatus =
            entries.find { it.key == key } ?: RUNNING
    }
}