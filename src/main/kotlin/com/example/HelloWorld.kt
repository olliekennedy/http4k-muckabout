package com.example

import io.github.resilience4j.ratelimiter.RateLimiter
import io.github.resilience4j.ratelimiter.RateLimiterConfig
import io.github.resilience4j.ratelimiter.RateLimiterRegistry
import org.http4k.core.Body
import org.http4k.core.HttpHandler
import org.http4k.core.Method.GET
import org.http4k.core.Method.POST
import org.http4k.core.Response
import org.http4k.core.Status.Companion.CREATED
import org.http4k.core.Status.Companion.OK
import org.http4k.core.then
import org.http4k.filter.CorsPolicy.Companion.UnsafeGlobalPermissive
import org.http4k.filter.DebuggingFilters.PrintRequest
import org.http4k.filter.ResilienceFilters.RateLimit
import org.http4k.filter.ServerFilters
import org.http4k.format.Jackson
import org.http4k.format.Jackson.auto
import org.http4k.lens.Query
import org.http4k.lens.string
import org.http4k.routing.bind
import org.http4k.routing.routes
import org.http4k.server.SunHttp
import org.http4k.server.asServer
import java.time.Duration

val json = Jackson

val rateLimiterConfig: RateLimiterConfig = RateLimiterConfig.custom()
    .limitForPeriod(100)
    .limitRefreshPeriod(Duration.ofSeconds(5))
    .timeoutDuration(Duration.ofSeconds(1))
    .build()

val rateLimiter: RateLimiter = RateLimiterRegistry.of(rateLimiterConfig).rateLimiter("myRateLimiter")

val rsvpRequestLens = Body.auto<RsvpRequest>().toLens()

val guestList = listOf(
    "Mickey Mouse",
    "Minnie Mouse",
    "Daffy Duck",
)

data class RsvpRequest(val name: String, val foodChoice: String)

val app: HttpHandler = routes(
    "/ping" bind GET to {
        Response(OK).body("pong")
    },
    "/pong" bind GET to {
        Response(OK).body("ping")
    },
    "/rsvp" bind POST to {
        val rsvpRequest = rsvpRequestLens(it)

        Response(CREATED).body(rsvpRequest.name + ": " + rsvpRequest.foodChoice.uppercase())
    },
    "/invited" bind GET to {
        val name = Query.string().required("name")(it)

        Response(OK).body((name in guestList).toString())
    },
)

fun main() {
    val printingApp: HttpHandler = wrappedApp()

    val server = printingApp.asServer(SunHttp(9000)).start()

    println("Server started on " + server.port())
}

fun wrappedApp() = PrintRequest()
    .then(RateLimit(rateLimiter))
    .then(ServerFilters.Cors(policy = UnsafeGlobalPermissive))
    .then(app)
