package com.prekogdevs.csuporka.backend.probe

import com.prekogdevs.csuporka.backend.common.test.PostgresTestConfig
import com.prekogdevs.csuporka.contract.error.ErrorCode
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.server.LocalServerPort
import org.springframework.context.annotation.Import
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.client.RestTestClient

/** Paths and methods no endpoint has get 404 `ROUTE_NOT_FOUND` (`api-errors`, "Unknown routes"). */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(PostgresTestConfig::class)
class RouteEndToEndTest {

    @LocalServerPort
    private var port: Int = 0

    private lateinit var client: RestTestClient

    @BeforeEach
    fun setUp() {
        client = RestTestClient.bindToServer().baseUrl("http://localhost:$port").build()
    }

    @Test
    fun `an undefined path under the API is ROUTE_NOT_FOUND`() {
        client.get().uri("/api/nothing-here")
            .exchange()
            .expectProblem(ErrorCode.ROUTE_NOT_FOUND)
    }

    @Test
    fun `an undefined path outside the API is ROUTE_NOT_FOUND`() {
        client.get().uri("/foo")
            .exchange()
            .expectProblem(ErrorCode.ROUTE_NOT_FOUND)
    }

    @Test
    fun `an unsupported method is ROUTE_NOT_FOUND`() {
        client.delete().uri("/api/probe/echo")
            .exchange()
            .expectProblem(ErrorCode.ROUTE_NOT_FOUND)
    }

    @Test
    fun `an undefined path for a browser is ROUTE_NOT_FOUND, not an HTML page`() {
        client.get().uri("/foo")
            .accept(MediaType.TEXT_HTML)
            .exchange()
            .expectProblem(ErrorCode.ROUTE_NOT_FOUND)
    }

    @Test
    fun `the error path itself is ROUTE_NOT_FOUND, not Spring Boot's error page`() {
        client.get().uri("/error")
            .accept(MediaType.TEXT_HTML)
            .exchange()
            .expectProblem(ErrorCode.ROUTE_NOT_FOUND)
    }
}
