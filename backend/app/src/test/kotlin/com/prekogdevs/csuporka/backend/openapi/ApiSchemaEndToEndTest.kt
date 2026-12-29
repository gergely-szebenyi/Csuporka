package com.prekogdevs.csuporka.backend.openapi

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.containsExactlyInAnyOrder
import assertk.assertions.doesNotContain
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isTrue
import assertk.assertions.startsWith
import com.prekogdevs.csuporka.backend.EndToEndTest
import com.prekogdevs.csuporka.backend.anonymousClient
import com.prekogdevs.csuporka.contract.recipe.Category
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.boot.test.web.server.LocalServerPort
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping
import tools.jackson.databind.JsonNode
import tools.jackson.databind.json.JsonMapper

/**
 * The OpenAPI schema at `/v3/api-docs` covers exactly the API and follows the strict rules of
 * `backend/AGENTS.md` §4 (`backend/backend-api-schema`).
 */
@EndToEndTest
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class ApiSchemaEndToEndTest {

    @LocalServerPort
    private var port: Int = 0

    @Autowired
    @Qualifier("requestMappingHandlerMapping")
    private lateinit var handlerMapping: RequestMappingHandlerMapping

    private lateinit var schema: JsonNode

    @BeforeAll
    fun readSchema() {
        val body = anonymousClient(port).get().uri("/v3/api-docs")
            .exchange()
            .expectStatus().isOk
            .returnResult(String::class.java).responseBody
        schema = JsonMapper.builder().build().readTree(checkNotNull(body))
    }

    @Test
    fun `the schema is OpenAPI 3_1 and needs no token`() {
        assertThat(schema["openapi"].asString()).startsWith("3.1")
    }

    @Test
    fun `the schema lists the same path and method pairs as the running API`() {
        val mapped = handlerMapping.handlerMethods.keys.flatMap { info ->
            val apiPaths = info.patternValues.filter { it.startsWith("/api/") }
            val methods = info.methodsCondition.methods
            check(apiPaths.isEmpty() || methods.isNotEmpty()) { "Every API endpoint names its HTTP method: $info" }
            apiPaths.flatMap { path -> methods.map { "${it.name} $path" } }
        }
        assertThat(documentedEndpoints()).containsExactlyInAnyOrder(*mapped.toTypedArray())
    }

    @Test
    fun `endpoints outside the API are not listed`() {
        val paths = schema["paths"].propertyNames()
        assertThat(paths.filterNot { it.startsWith("/api/") }).isEmpty()
        assertThat(paths).doesNotContain("/actuator/health")
        assertThat(paths).doesNotContain("/v3/api-docs")
    }

    @Test
    fun `the whole document follows the strict rules`() {
        assertThat(SchemaRules.violations(schema)).isEmpty()
    }

    @Test
    fun `contract value types are strings with their wire formats`() {
        val body = component("ProbeBody")["properties"]
        assertThat(body["id"].typeAndFormat()).isEqualTo("string/uuid")
        assertThat(body["createdAt"].typeAndFormat()).isEqualTo("string/date-time")
        assertThat(body["day"].typeAndFormat()).isEqualTo("string/date")
        assertThat(body["time"]["type"].asString()).isEqualTo("string")
        assertThat(body["time"]["pattern"].asString()).isEqualTo("^([01][0-9]|2[0-3]):[0-5][0-9]$")
        assertThat(body["count"].typeAndFormat()).isEqualTo("integer/int32")
    }

    @Test
    fun `path variables and query parameters use the wire formats too`() {
        val item = operation("get", "/api/probe/items/{id}")["parameters"][0]["schema"]
        val days = operation("get", "/api/probe/days")["parameters"][0]["schema"]
        assertThat(item.typeAndFormat()).isEqualTo("string/uuid")
        assertThat(days.typeAndFormat()).isEqualTo("string/date")
    }

    @Test
    fun `a fixed-list value is an enum of exactly the contract's keys`() {
        val category = component("ProbeBody")["properties"]["category"]
        assertThat(category["type"].asString()).isEqualTo("string")
        assertThat(category["enum"].values().map { it.asString() })
            .containsExactly(*Category.entries.map { it.name }.toTypedArray())
    }

    @Test
    fun `a nullable field is required and allows null`() {
        val body = component("ProbeBody")
        assertThat(body.requiredNames().contains("note")).isTrue()
        assertThat(body["properties"]["note"]["type"].values().map { it.asString() })
            .containsExactlyInAnyOrder("string", "null")
    }

    @Test
    fun `a non-null field is required and does not allow null`() {
        val body = component("ProbeBody")
        assertThat(body.requiredNames().contains("id")).isTrue()
        assertThat(body["properties"]["id"]["type"].isArray).isFalse()
    }

    @Test
    fun `a protected endpoint without input documents 401 and 500 only`() {
        val responses = operation("get", "/api/probe/me")["responses"]
        assertThat(responses.propertyNames().toList()).containsExactlyInAnyOrder("200", "401", "500")
        assertThat(responses.codes("401")).containsExactly("UNAUTHENTICATED")
        assertThat(responses.codes("500")).containsExactly("INTERNAL_ERROR")
    }

    @Test
    fun `an endpoint with a body documents 400 and 415`() {
        val responses = operation("post", "/api/probe/echo")["responses"]
        assertThat(responses.codes("400")).containsExactly("MALFORMED_REQUEST")
        assertThat(responses.codes("415")).containsExactly("UNSUPPORTED_MEDIA_TYPE")
    }

    @Test
    fun `declared codes join the shared ones under their status`() {
        val recipes = operation("post", "/api/probe/recipes")["responses"]
        assertThat(recipes.codes("400")).containsExactly("MALFORMED_REQUEST", "VALIDATION_FAILED")
        assertThat(recipes.codes("415")).containsExactly("UNSUPPORTED_MEDIA_TYPE")
        assertThat(operation("get", "/api/probe/missing")["responses"].codes("404")).containsExactly("NOT_FOUND")
    }

    @Test
    fun `codes sharing a status share one response`() {
        val responses = operation("get", "/api/probe/day-planned")["responses"]
        assertThat(responses.codes("409")).containsExactly("CONFLICT", "DAY_ALREADY_PLANNED")
        assertThat(responses["409"]["description"].asString()).isEqualTo("Error codes: CONFLICT, DAY_ALREADY_PLANNED")
    }

    @Test
    fun `the recipe endpoints document their success statuses and declared codes`() {
        val recipes = "/api/recipes"
        val recipe = "/api/recipes/{recipeId}"
        assertThat(operation("get", recipes)["responses"].propertyNames().toList())
            .containsExactlyInAnyOrder("200", "401", "500")
        assertThat(operation("post", recipes)["responses"].propertyNames().toList())
            .containsExactlyInAnyOrder("201", "400", "401", "415", "500")
        assertThat(operation("delete", recipe)["responses"].propertyNames().toList())
            .containsExactlyInAnyOrder("204", "400", "401", "404", "500")
        val update = operation("put", recipe)["responses"]
        assertThat(update.codes("400")).containsExactly("MALFORMED_REQUEST", "VALIDATION_FAILED")
        assertThat(update.codes("404")).containsExactly("NOT_FOUND")
    }

    @Test
    fun `the auth endpoints document their success statuses and declared codes`() {
        val signIn = operation("post", "/api/auth/sign-in")["responses"]
        assertThat(signIn.propertyNames().toList()).containsExactlyInAnyOrder("200", "400", "401", "415", "500")
        assertThat(signIn.codes("401")).containsExactly("INVALID_PROVIDER_TOKEN")
        assertThat(signIn.codes("400")).containsExactly("MALFORMED_REQUEST", "VALIDATION_FAILED")
        val refresh = operation("post", "/api/auth/refresh")["responses"]
        assertThat(refresh.propertyNames().toList()).containsExactlyInAnyOrder("200", "400", "401", "415", "500")
        assertThat(refresh.codes("401")).containsExactly("INVALID_REFRESH_TOKEN")
        val logout = operation("post", "/api/auth/logout")["responses"]
        assertThat(logout.propertyNames().toList()).containsExactlyInAnyOrder("204", "401", "500")
        assertThat(logout.codes("401")).containsExactly("UNAUTHENTICATED")
    }

    @Test
    fun `the profile endpoint documents its statuses and nullable fields`() {
        assertThat(operation("get", "/api/profile")["responses"].propertyNames().toList())
            .containsExactlyInAnyOrder("200", "401", "500")
        assertThat(component("ProfileDto").requiredNames()).containsExactlyInAnyOrder("name", "email", "provider")
    }

    private fun documentedEndpoints(): List<String> = schema["paths"].properties().flatMap { (path, item) ->
        item.propertyNames().filter { it in HTTP_METHODS }.map { "${it.uppercase()} $path" }
    }

    private fun component(name: String): JsonNode = schema["components"]["schemas"][name]

    private fun operation(method: String, path: String): JsonNode = schema["paths"][path][method]

    private fun JsonNode.typeAndFormat(): String = "${this["type"].asString()}/${this["format"].asString()}"

    private fun JsonNode.requiredNames(): List<String> = this["required"].values().map { it.asString() }

    private fun JsonNode.codes(status: String): List<String> =
        this[status][SchemaRules.CODES_EXTENSION].values().map { it.asString() }

    private companion object {
        val HTTP_METHODS = setOf("get", "put", "post", "delete", "options", "head", "patch", "trace")
    }
}
