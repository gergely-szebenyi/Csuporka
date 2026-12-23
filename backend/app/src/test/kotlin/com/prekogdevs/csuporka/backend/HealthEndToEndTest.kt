package com.prekogdevs.csuporka.backend

import com.prekogdevs.csuporka.backend.common.test.PostgresTestConfig
import org.junit.jupiter.api.Test
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.server.LocalServerPort
import org.springframework.context.annotation.Import
import org.springframework.test.json.JsonCompareMode
import org.springframework.test.web.servlet.client.RestTestClient

/**
 * The whole app on a throwaway database (Flyway runs at startup), with no profile, so it starts
 * from the same base configuration as staging and prod.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(PostgresTestConfig::class)
class HealthEndToEndTest {

    @LocalServerPort
    private var port: Int = 0

    @Test
    fun `health answers 200 with only status UP, without a token`() {
        val client = RestTestClient.bindToServer().baseUrl("http://localhost:$port").build()

        client.get().uri("/actuator/health")
            .exchange()
            .expectStatus().isOk
            .expectBody()
            .json("""{"status":"UP"}""", JsonCompareMode.STRICT)
    }
}
