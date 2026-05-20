package com.zs.kmptest

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform