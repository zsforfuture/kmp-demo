package com.zs.kmptest.core.util

import kotlin.random.Random

fun generateId(): String {
    val chars = "0123456789abcdef"
    return buildString {
        repeat(32) {
            append(chars[Random.nextInt(chars.length)])
        }
    }
}