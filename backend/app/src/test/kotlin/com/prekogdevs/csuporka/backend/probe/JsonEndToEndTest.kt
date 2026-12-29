package com.prekogdevs.csuporka.backend.probe

import com.prekogdevs.csuporka.backend.EndToEndTest
import com.prekogdevs.csuporka.backend.authenticatedClient
import com.prekogdevs.csuporka.backend.common.security.AccessTokenIssuer
import com.prekogdevs.csuporka.backend.identity.test.IdentityFixtures
import org.springframework.beans.factory.annotation.Autowired
import com.prekogdevs.csuporka.contract.error.ErrorCode
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.boot.test.web.server.LocalServerPort
import org.springframework.http.MediaType
import org.springframework.test.json.JsonCompareMode
import org.springframework.test.web.servlet.client.RestTestClient

/**
 * The backend's JSON settings over real HTTP: the `api-conventions` formats, and 400
 * `MALFORMED_REQUEST` for every body `api-errors` calls malformed.
 */
@EndToEndTest
class JsonEndToEndTest {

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
    fun `echo writes every contract format exactly`() {
        echo(validBody())
            .expectStatus().isOk
            .expectBody()
            .json(validBody(), JsonCompareMode.STRICT)
    }

    @Test
    fun `an uppercase UUID is read and written back in lowercase`() {
        echo(validBody(id = "\"3F2504E0-4F89-11D3-9A0C-0305E82C3301\""))
            .expectStatus().isOk
            .expectBody()
            .jsonPath("$.id").isEqualTo("3f2504e0-4f89-11d3-9a0c-0305e82c3301")
    }

    @Test
    fun `an unknown field is ignored`() {
        echo(validBody().replaceFirst("{", """{"color":"red","""))
            .expectStatus().isOk
            .expectBody()
            .json(validBody(), JsonCompareMode.STRICT)
    }

    @Test
    fun `an unknown field is ignored in a contract type too`() {
        client.post().uri("/api/probe/recipes")
            .contentType(MediaType.APPLICATION_JSON)
            .body("""{"name":"Lecsó","description":"","ingredients":[],"categories":[],"color":"red"}""")
            .exchange()
            .expectStatus().isNoContent
    }

    @Test
    fun `a missing field is malformed`() {
        expectMalformed(validBody().replace(""""count":3,""", ""))
    }

    @Test
    fun `a missing nullable field is malformed`() {
        expectMalformed(validBody().replace(""""note":null,""", ""))
    }

    @Test
    fun `null in a non-nullable field is malformed`() {
        expectMalformed(validBody(category = "null"))
    }

    @Test
    fun `null in a list of non-nullable items is malformed`() {
        expectMalformed(validBody(tags = """["a",null]"""))
    }

    @Test
    fun `text for a number is malformed`() {
        expectMalformed(validBody(count = "\"3\""))
    }

    @Test
    fun `a fraction for a whole number is malformed`() {
        expectMalformed(validBody(count = "3.5"))
    }

    @Test
    fun `a number for text is malformed`() {
        expectMalformed(validBody(note = "3"))
    }

    @Test
    fun `text for a boolean is malformed`() {
        expectMalformed(validBody(isShared = "\"true\""))
    }

    @Test
    fun `a malformed UUID is malformed`() {
        expectMalformed(validBody(id = "\"not-a-uuid\""))
    }

    @Test
    fun `a timestamp without milliseconds is malformed`() {
        expectMalformed(validBody(createdAt = "\"2026-12-18T09:15:30Z\""))
    }

    @Test
    fun `a date in another form is malformed`() {
        expectMalformed(validBody(day = "\"18-12-2026\""))
    }

    @Test
    fun `a time of day with seconds is malformed`() {
        expectMalformed(validBody(time = "\"10:00:00\""))
    }

    @Test
    fun `a unit key in another letter case is malformed`() {
        expectMalformed(validBody(unit = "\"decagram\""))
    }

    @Test
    fun `an unknown category is malformed`() {
        expectMalformed(validBody(category = "\"SOUP\""))
    }

    @Test
    fun `a body that is not JSON is malformed`() {
        expectMalformed("""{"id":""")
    }

    private fun echo(body: String) =
        client.post().uri("/api/probe/echo")
            .contentType(MediaType.APPLICATION_JSON)
            .body(body)
            .exchange()

    private fun expectMalformed(body: String) {
        echo(body).expectProblem(ErrorCode.MALFORMED_REQUEST)
    }

    private fun validBody(
        id: String = "\"3f2504e0-4f89-11d3-9a0c-0305e82c3301\"",
        createdAt: String = "\"2026-12-18T09:15:30.000Z\"",
        day: String = "\"2026-12-18\"",
        time: String = "\"10:00\"",
        category: String = "\"VEGETABLE_STEW\"",
        unit: String = "\"DECAGRAM\"",
        isShared: String = "true",
        note: String = "null",
        count: String = "3",
        tags: String = """["a","b"]""",
    ): String =
        """{"id":$id,"createdAt":$createdAt,"day":$day,"time":$time,"category":$category,""" +
            """"unit":$unit,"isShared":$isShared,"note":$note,"count":$count,"tags":$tags}"""
}
