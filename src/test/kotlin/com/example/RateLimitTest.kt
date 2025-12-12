package com.example

import io.github.resilience4j.ratelimiter.RateLimiterRegistry
import org.http4k.core.Method.GET
import org.http4k.core.Request
import org.http4k.core.Status
import org.http4k.core.then
import org.http4k.filter.ResilienceFilters.RateLimit
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class RateLimitTest {

    @Test
    fun `rate limit is enforced`() {
        val testRateLimiter = RateLimiterRegistry.of(rateLimiterConfig).rateLimiter("myRateLimiter")
        val limitedApp = RateLimit(testRateLimiter).then(app)

        val request = Request(GET, "/ping").header("X-Forwarded-For", "127.0.0.1")

        repeat(100) {
            val response = limitedApp(request)

            assertEquals(Status.OK, response.status)
        }

        val strawThatBrokeTheCamelsBack = limitedApp(request)

        assertEquals(Status.TOO_MANY_REQUESTS, strawThatBrokeTheCamelsBack.status)
    }
}
