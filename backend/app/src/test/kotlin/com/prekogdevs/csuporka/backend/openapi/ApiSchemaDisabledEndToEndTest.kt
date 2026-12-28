package com.prekogdevs.csuporka.backend.openapi

import com.prekogdevs.csuporka.backend.EndToEndTest
import com.prekogdevs.csuporka.backend.anonymousClient
import com.prekogdevs.csuporka.backend.probe.expectProblem
import com.prekogdevs.csuporka.contract.error.ErrorCode
import org.junit.jupiter.api.Test
import org.springframework.boot.test.web.server.LocalServerPort
import org.springframework.test.context.TestPropertySource

/**
 * With the schema switched off, as on every server, its path is an undefined route. This class
 * needs its own context, because springdoc decides at startup.
 */
@EndToEndTest
@TestPropertySource(properties = ["springdoc.api-docs.enabled=false"])
class ApiSchemaDisabledEndToEndTest {

    @LocalServerPort
    private var port: Int = 0

    @Test
    fun `the schema path is ROUTE_NOT_FOUND when the schema is off`() {
        anonymousClient(port).get().uri("/v3/api-docs")
            .exchange()
            .expectProblem(ErrorCode.ROUTE_NOT_FOUND)
    }
}
