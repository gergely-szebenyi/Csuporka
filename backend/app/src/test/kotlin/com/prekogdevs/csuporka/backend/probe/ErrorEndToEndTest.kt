package com.prekogdevs.csuporka.backend.probe

import com.prekogdevs.csuporka.backend.EndToEndTest
import com.prekogdevs.csuporka.backend.authenticatedClient
import com.prekogdevs.csuporka.backend.common.security.AccessTokenIssuer
import com.prekogdevs.csuporka.backend.identity.test.IdentityFixtures
import org.springframework.beans.factory.annotation.Autowired
import assertk.assertThat
import assertk.assertions.contains
import assertk.assertions.doesNotContain
import com.prekogdevs.csuporka.contract.error.ErrorCode
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.springframework.boot.test.system.CapturedOutput
import org.springframework.boot.test.system.OutputCaptureExtension
import org.springframework.boot.test.web.server.LocalServerPort
import org.springframework.http.MediaType
import org.springframework.test.json.JsonCompareMode
import org.springframework.test.web.servlet.client.RestTestClient

/** The error responses of `api-errors` and `backend-errors` over real HTTP. */
@EndToEndTest
@ExtendWith(OutputCaptureExtension::class)
class ErrorEndToEndTest {

    @LocalServerPort
    private var port: Int = 0

    @Autowired
    private lateinit var identity: IdentityFixtures

    @Autowired
    private lateinit var tokens: AccessTokenIssuer

    private lateinit var client: RestTestClient

    @BeforeEach
    fun setUp() {
        client = authenticatedClient(port, identity, tokens)
    }

    @Test
    fun `a broken field rule is VALIDATION_FAILED with the validator's field errors`() {
        client.post().uri("/api/probe/recipes")
            .contentType(MediaType.APPLICATION_JSON)
            .body("""{"name":" ","description":"","ingredients":[],"categories":["MEAT","MEAT"]}""")
            .exchange()
            .expectProblem(
                ErrorCode.VALIDATION_FAILED,
                """[{"field":"name","code":"REQUIRED","min":null,"max":null},""" +
                    """{"field":"categories[1]","code":"DUPLICATE","min":null,"max":null}]""",
            )
    }

    @Test
    fun `a valid contract request passes`() {
        client.post().uri("/api/probe/recipes")
            .contentType(MediaType.APPLICATION_JSON)
            .body("""{"name":"Lecsó","description":"","ingredients":[],"categories":["VEGETABLE_STEW"]}""")
            .exchange()
            .expectStatus().isNoContent
    }

    @Test
    fun `an uppercase UUID in the path is read`() {
        client.get().uri("/api/probe/items/3F2504E0-4F89-11D3-9A0C-0305E82C3301")
            .exchange()
            .expectStatus().isOk
            .expectBody()
            .json("""{"id":"3f2504e0-4f89-11d3-9a0c-0305e82c3301"}""", JsonCompareMode.STRICT)
    }

    @Test
    fun `a malformed UUID in the path is NOT_FOUND`() {
        client.get().uri("/api/probe/items/123")
            .exchange()
            .expectProblem(ErrorCode.NOT_FOUND)
    }

    @Test
    fun `a readable date query parameter is read`() {
        client.get().uri("/api/probe/days?from=2026-12-18")
            .exchange()
            .expectStatus().isOk
            .expectBody()
            .json("""{"from":"2026-12-18"}""", JsonCompareMode.STRICT)
    }

    @Test
    fun `an unreadable date query parameter is MALFORMED_REQUEST`() {
        client.get().uri("/api/probe/days?from=2026-13-01")
            .exchange()
            .expectProblem(ErrorCode.MALFORMED_REQUEST)
    }

    @Test
    fun `a missing query parameter is MALFORMED_REQUEST`() {
        client.get().uri("/api/probe/days")
            .exchange()
            .expectProblem(ErrorCode.MALFORMED_REQUEST)
    }

    @Test
    fun `a body sent as plain text is UNSUPPORTED_MEDIA_TYPE`() {
        client.post().uri("/api/probe/echo")
            .contentType(MediaType.TEXT_PLAIN)
            .body("hello")
            .exchange()
            .expectProblem(ErrorCode.UNSUPPORTED_MEDIA_TYPE)
    }

    @Test
    fun `a missing item is NOT_FOUND`() {
        client.get().uri("/api/probe/missing")
            .exchange()
            .expectProblem(ErrorCode.NOT_FOUND)
    }

    @Test
    fun `a conflict without a specific code is CONFLICT`() {
        client.get().uri("/api/probe/conflict")
            .exchange()
            .expectProblem(ErrorCode.CONFLICT)
    }

    @Test
    fun `a specific conflict code is sent as is, also when the request accepts only JSON`() {
        client.get().uri("/api/probe/day-planned")
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectProblem(ErrorCode.DAY_ALREADY_PLANNED)
    }

    @Test
    fun `an error for a request that accepts only HTML is still a problem`() {
        client.get().uri("/api/probe/missing")
            .accept(MediaType.TEXT_HTML)
            .exchange()
            .expectProblem(ErrorCode.NOT_FOUND)
    }

    @Test
    fun `an unexpected failure is INTERNAL_ERROR without details and is logged with its stack trace`(
        output: CapturedOutput,
    ) {
        val result = client.get().uri("/api/probe/failure")
            .exchange()
            .expectStatus().isEqualTo(500)
            .expectHeader().contentType(MediaType.APPLICATION_PROBLEM_JSON)
            .expectBody(String::class.java)
            .returnResult()
            .responseBody!!

        assertThat(result).doesNotContain("SELECT")
        assertThat(result).doesNotContain("IllegalStateException")
        client.get().uri("/api/probe/failure").exchange().expectProblem(ErrorCode.INTERNAL_ERROR)

        assertThat(output.all).contains("ERROR")
        assertThat(output.all).contains("Unexpected failure")
        assertThat(output.all).contains("java.lang.IllegalStateException: ${ProbeController.FAILURE_MESSAGE}")
        assertThat(output.all).contains("at com.prekogdevs.csuporka.backend.probe.ProbeController.failure")
    }

    @Test
    fun `a client error writes no log line`(output: CapturedOutput) {
        client.get().uri("/api/probe/missing").exchange().expectStatus().isNotFound
        val before = output.all.length

        client.post().uri("/api/probe/echo")
            .contentType(MediaType.APPLICATION_JSON)
            .body("""{"id":""")
            .exchange()
            .expectProblem(ErrorCode.MALFORMED_REQUEST)
        client.get().uri("/api/probe/missing").exchange().expectProblem(ErrorCode.NOT_FOUND)

        assertThat(output.all.substring(before)).doesNotContain("WARN")
        assertThat(output.all.substring(before)).doesNotContain("ERROR")
    }
}
