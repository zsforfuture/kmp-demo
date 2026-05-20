package com.zs.kmptest.model

import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals

class ExampleDtoTest {

    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun deserializeExampleResponse() {
        val input = """{"id":1,"name":"Test","description":"A test item"}"""
        val dto = json.decodeFromString<ExampleDto>(input)
        assertEquals(1L, dto.id)
        assertEquals("Test", dto.name)
        assertEquals("A test item", dto.description)
    }

    @Test
    fun serializeExampleResponse() {
        val dto = ExampleDto(id = 2L, name = "Hello", description = "World")
        val output = json.encodeToString(ExampleDto.serializer(), dto)
        assertEquals("""{"id":2,"name":"Hello","description":"World"}""", output)
    }

    @Test
    fun deserializeExampleResponseList() {
        val input = """[{"id":1,"name":"A","description":"Desc A"},{"id":2,"name":"B","description":"Desc B"}]"""
        val list = json.decodeFromString<List<ExampleDto>>(input)
        assertEquals(2, list.size)
        assertEquals("A", list[0].name)
        assertEquals("B", list[1].name)
    }
}