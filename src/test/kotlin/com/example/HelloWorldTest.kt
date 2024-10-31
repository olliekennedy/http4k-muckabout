package com.example

import com.natpryce.hamkrest.assertion.assertThat
import com.natpryce.hamkrest.equalTo
import org.http4k.core.Method.GET
import org.http4k.core.Method.POST
import org.http4k.core.Request
import org.http4k.core.Response
import org.http4k.core.Status.Companion.CREATED
import org.http4k.core.Status.Companion.OK
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class HelloWorldTest {

    @Test
    fun `Ping test`() {
        assertEquals(Response(OK).body("pong"), app(Request(GET, "/ping")))
    }

    @Test
    fun `Pong test`() {
        assertThat(app(Request(GET, "/pong")), equalTo(Response(OK).body("ping")))
    }

    @Test
    fun `receive an rsvp and spit back the formatted name and food choice`() {
        val rsvpBody = """{
                "name": "Mickey Mouse",
                "foodChoice": "beef"
            }""".trimIndent()

        assertThat(
            app(Request(POST, "/rsvp").body(rsvpBody)),
            equalTo(Response(CREATED).body("Mickey Mouse: BEEF")),
        )
    }

    @Test
    fun `respond true for a person who is on the list`() {
        assertThat(
            app(Request(GET, "/invited?name=Mickey+Mouse")),
            equalTo(Response(OK).body("true")),
        )
    }

    @Test
    fun `respond false for a person who is on the list`() {
        assertThat(
            app(Request(GET, "/invited?name=Donald+Duck")),
            equalTo(Response(OK).body("false")),
        )
    }
}
