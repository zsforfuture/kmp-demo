package com.zs.kmptest.network

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ApiResultTest {

    @Test
    fun successHoldsData() {
        val result = ApiResult.Success("hello")
        assertTrue(result is ApiResult.Success)
        assertEquals("hello", result.data)
    }

    @Test
    fun errorHoldsMessageAndCode() {
        val result = ApiResult.Error("Not Found", 404)
        assertTrue(result is ApiResult.Error)
        assertEquals("Not Found", result.message)
        assertEquals(404, result.code)
    }

    @Test
    fun errorWithNullCode() {
        val result = ApiResult.Error("Network error", null)
        assertTrue(result is ApiResult.Error)
        assertEquals("Network error", result.message)
        assertEquals(null, result.code)
    }

    @Test
    fun getOrNullReturnsDataOnSuccess() {
        val result = ApiResult.Success(42)
        assertEquals(42, result.getOrNull())
    }

    @Test
    fun getOrNullReturnsNullOnError() {
        val result = ApiResult.Error("fail", 500)
        assertEquals(null, result.getOrNull())
    }
}