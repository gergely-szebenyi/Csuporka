package com.prekogdevs.csuporka.backend.openapi

import assertk.assertThat
import assertk.assertions.containsExactlyInAnyOrder
import assertk.assertions.isEmpty
import org.junit.jupiter.api.Test
import tools.jackson.databind.json.JsonMapper

/** The schema rules find each kind of violation, so a green schema test means something. */
class SchemaRulesTest {

    private val mapper = JsonMapper.builder().build()

    @Test
    fun `a strict document has no violations`() {
        val document = mapper.readTree(
            """
            {"components":{"schemas":{
              "Problem":{"type":"object","properties":{"code":{"type":"string"}},"required":["code"]},
              "Item":{"type":"object","properties":{"note":{"type":["string","null"]}},"required":["note"]}}},
             "paths":{"/api/items":{"get":{"responses":{
              "200":{"content":{"application/json":{"schema":{"${'$'}ref":"#/components/schemas/Item"}}}},
              "500":{"x-error-codes":["INTERNAL_ERROR"],
                     "content":{"application/problem+json":{"schema":{"${'$'}ref":"#/components/schemas/Problem"}}}}}}}}}
            """,
        )

        assertThat(SchemaRules.violations(document)).isEmpty()
    }

    @Test
    fun `every kind of violation is reported`() {
        val document = mapper.readTree(
            """
            {"components":{"schemas":{
              "Loose":{"type":"object","properties":{"a":{},"b":{"type":"string"}},"required":["a"]},
              "Free":{"type":"object"},
              "Open":{"type":"object","properties":{"x":{"type":"string"}},"required":["x"],"additionalProperties":true},
              "Poly":{"oneOf":[{"${'$'}ref":"#/components/schemas/Free"}]}}},
             "paths":{"/api/items":{"post":{"responses":{
              "400":{"content":{"application/json":{"schema":{"type":"string"}}}}}}}}}
            """,
        )

        assertThat(SchemaRules.violations(document)).containsExactlyInAnyOrder(
            "components.schemas.Loose: properties not required: [b]",
            "components.schemas.Loose.a: no type",
            "components.schemas.Free: free-form object",
            "components.schemas.Open: allows arbitrary extra properties",
            "components.schemas.Poly: oneOf without a discriminator",
            "post /api/items: no success response",
            "post /api/items: no 500 response",
            "post /api/items 400: error response is not only application/problem+json",
            "post /api/items 400: error response names no error code",
        )
    }
}
