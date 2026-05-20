package com.zs.kmptest.model

import kotlinx.serialization.Serializable

@Serializable
data class ExampleDto(
    val id: Long,
    val name: String,
    val description: String
)