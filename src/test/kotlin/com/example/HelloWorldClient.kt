package com.example

import org.http4k.client.JavaHttpClient
import org.http4k.core.HttpHandler
import org.http4k.core.Method
import org.http4k.core.Request
import org.http4k.core.Response
import org.http4k.core.then
import org.http4k.filter.DebuggingFilters.PrintResponse

fun main() {
    val client: HttpHandler = JavaHttpClient()

    val printingClient: HttpHandler = PrintResponse().then(client)

    val response: Response = printingClient(Request(Method.POST, "http://localhost:9000/rsvp").body("""{
        "name": "Mickey Mouse",
        "foodChoice": "salmon"
    }""".trimMargin()))

    println(response.bodyString())
}
