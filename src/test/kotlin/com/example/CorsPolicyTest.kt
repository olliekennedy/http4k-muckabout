package com.example

import org.http4k.core.Method.GET
import org.http4k.core.Request
import org.http4k.core.Status
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class CorsPolicyTest {

    @Test
    fun `CORS headers are present`() {
        val request = Request(GET, "/ping").header("Origin", "http://example.com")
        val response = wrappedApp()(request)

        assertEquals(Status.OK, response.status)
        assertEquals("*", response.header("Access-Control-Allow-Origin"))
    }
}
