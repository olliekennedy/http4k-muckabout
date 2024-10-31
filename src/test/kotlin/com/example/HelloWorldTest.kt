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
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource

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

    @ParameterizedTest
    @ValueSource(strings = ["Mickey Mouse", "Minnie Mouse", "Daffy Duck"])
    fun `respond true for people who are on the list`(name: String) {
        assertThat(
            app(Request(GET, "/invited?name=${name.replace(" ", "+")}")),
            equalTo(Response(OK).body("true")),
        )
    }

    @ParameterizedTest
    @ValueSource(strings = ["Thor", "Loki", "Anakin Skywalker"])
    fun `respond false for a person who is on the list`(name: String) {
        assertThat(
            app(Request(GET, "/invited?name=${name.replace(" ", "+")}")),
            equalTo(Response(OK).body("false")),
        )
    }
}
