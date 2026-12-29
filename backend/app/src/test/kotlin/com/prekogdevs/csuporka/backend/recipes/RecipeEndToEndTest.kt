package com.prekogdevs.csuporka.backend.recipes

import com.prekogdevs.csuporka.backend.EndToEndTest
import com.prekogdevs.csuporka.backend.anonymousClient
import com.prekogdevs.csuporka.backend.common.security.AccessTokenIssuer
import com.prekogdevs.csuporka.backend.common.test.MutableClock
import com.prekogdevs.csuporka.backend.common.test.bearer
import com.prekogdevs.csuporka.backend.identity.test.IdentityFixtures
import com.prekogdevs.csuporka.backend.probe.expectProblem
import com.prekogdevs.csuporka.contract.error.ErrorCode
import com.prekogdevs.csuporka.contract.recipe.RecipePaths
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.web.server.LocalServerPort
import org.springframework.http.HttpMethod
import org.springframework.http.MediaType
import org.springframework.test.json.JsonCompareMode
import org.springframework.test.web.servlet.client.RestTestClient
import tools.jackson.databind.json.JsonMapper
import java.time.Duration
import java.time.Instant
import kotlin.uuid.Uuid

/** The recipe endpoints over real HTTP (`domain-recipe`, `domain-household`, `backend-recipes`). */
@EndToEndTest
class RecipeEndToEndTest {

    @LocalServerPort
    private var port: Int = 0

    @Autowired
    private lateinit var identity: IdentityFixtures

    @Autowired
    private lateinit var tokens: AccessTokenIssuer

    @Autowired
    private lateinit var clock: MutableClock

    @Autowired
    private lateinit var jsonMapper: JsonMapper

    private lateinit var client: RestTestClient

    /** A user with an empty personal household, new for every test. */
    private lateinit var token: String

    @BeforeEach
    fun setUp() {
        clock.set(Instant.parse("2026-12-29T10:00:00Z"))
        client = anonymousClient(port)
        token = tokenOf(identity.user().id)
    }

    @Test
    fun `a created recipe is answered with 201 and read back the same`() {
        val body = body(
            name = "Lencsefőzelék",
            description = "Innen: https://example.com/lencse",
            ingredients = """[{"quantity":"25","unit":"DECAGRAM","name":"Lencse"},""" +
                """{"quantity":"1-2","unit":"PIECE","name":"Vöröshagyma"},""" +
                """{"quantity":"1","unit":"PIECE","name":"Babérlevél"}]""",
            categories = """["VEGETABLE_STEW"]""",
        )

        val created = send(HttpMethod.POST, RecipePaths.RECIPES, body).expectStatus().isCreated.text()

        val id = idOf(created)
        val expected = recipeJson(id, body)
        jsonMapper.readTree(created).let { check(it == jsonMapper.readTree(expected)) { "Got $created" } }
        read(id).expectStatus().isOk.expectBody().json(expected, JsonCompareMode.STRICT)
    }

    @Test
    fun `a recipe with only a name is stored with empty fields`() {
        val id = create(name = "Bableves")

        read(id).expectStatus().isOk.expectBody()
            .json(recipeJson(id, body(name = "Bableves")), JsonCompareMode.STRICT)
    }

    @Test
    fun `the collection lists id, name and categories in Hungarian order`() {
        expectCollection("""{"recipes":[]}""")
        val beans = create(name = "Bableves")
        val apple = create(name = "Almás pite")
        val blueberry = create(name = "Áfonyás muffin", categories = """["PASTA"]""")

        expectCollection(
            """{"recipes":[{"id":"$blueberry","name":"Áfonyás muffin","categories":["PASTA"]},""" +
                """{"id":"$apple","name":"Almás pite","categories":[]},""" +
                """{"id":"$beans","name":"Bableves","categories":[]}]}""",
        )
    }

    @Test
    fun `an update replaces the whole recipe and sets the updated time`() {
        val id = create(
            name = "Lecsó",
            description = "Nyári",
            ingredients = """[{"quantity":"1","unit":"KILOGRAM","name":"Paprika"}]""",
            categories = """["MEAT"]""",
        )
        clock.advanceBy(Duration.ofMinutes(5))
        val body = body(name = "Rizses lecsó", categories = """["RICE"]""")
        val expected = recipeJson(id, body, updatedAt = "2026-12-29T10:05:00.000Z")

        send(HttpMethod.PUT, path(id), body)
            .expectStatus().isOk.expectBody().json(expected, JsonCompareMode.STRICT)
        read(id).expectStatus().isOk.expectBody().json(expected, JsonCompareMode.STRICT)
    }

    @Test
    fun `a deleted recipe is answered with 204 and is gone`() {
        val id = create(name = "Lecsó")

        send(HttpMethod.DELETE, path(id)).expectStatus().isNoContent.expectBody().isEmpty

        read(id).expectProblem(ErrorCode.NOT_FOUND)
        send(HttpMethod.PUT, path(id), body()).expectProblem(ErrorCode.NOT_FOUND)
        send(HttpMethod.DELETE, path(id)).expectProblem(ErrorCode.NOT_FOUND)
        expectCollection("""{"recipes":[]}""")
    }

    @Test
    fun `every endpoint needs a token`() {
        val path = path(Uuid.random().toString())

        client.get().uri(RecipePaths.RECIPES).exchange().expectProblem(ErrorCode.UNAUTHENTICATED)
        client.post().uri(RecipePaths.RECIPES).contentType(MediaType.APPLICATION_JSON).body(body())
            .exchange().expectProblem(ErrorCode.UNAUTHENTICATED)
        client.get().uri(path).exchange().expectProblem(ErrorCode.UNAUTHENTICATED)
        client.put().uri(path).contentType(MediaType.APPLICATION_JSON).body(body())
            .exchange().expectProblem(ErrorCode.UNAUTHENTICATED)
        client.delete().uri(path).exchange().expectProblem(ErrorCode.UNAUTHENTICATED)
    }

    @Test
    fun `a missing recipe and a malformed ID are NOT_FOUND`() {
        listOf(Uuid.random().toString(), "123").forEach { id ->
            read(id).expectProblem(ErrorCode.NOT_FOUND)
            send(HttpMethod.PUT, path(id), body()).expectProblem(ErrorCode.NOT_FOUND)
            send(HttpMethod.DELETE, path(id)).expectProblem(ErrorCode.NOT_FOUND)
        }
    }

    @Test
    fun `another household's recipe is NOT_FOUND and stays unchanged`() {
        val id = create(name = "Lecsó")
        val stranger = tokenOf(identity.user().id)

        read(id, stranger).expectProblem(ErrorCode.NOT_FOUND)
        send(HttpMethod.PUT, path(id), body(name = "Átírva"), stranger).expectProblem(ErrorCode.NOT_FOUND)
        send(HttpMethod.DELETE, path(id), token = stranger).expectProblem(ErrorCode.NOT_FOUND)
        expectCollection("""{"recipes":[]}""", stranger)

        read(id).expectStatus().isOk.expectBody()
            .json(recipeJson(id, body(name = "Lecsó")), JsonCompareMode.STRICT)
    }

    @Test
    fun `members of one household share its recipes with equal rights`() {
        val household = identity.household(name = "Közös")
        val anna = tokenOf(identity.userIn(household).id)
        val bela = tokenOf(identity.userIn(household).id)
        val id = create(name = "Lecsó", token = anna)

        read(id, bela).expectStatus().isOk
        send(HttpMethod.PUT, path(id), body(name = "Béla lecsója"), bela).expectStatus().isOk
        expectCollection("""{"recipes":[{"id":"$id","name":"Béla lecsója","categories":[]}]}""", anna)
        send(HttpMethod.DELETE, path(id), token = bela).expectStatus().isNoContent
        read(id, anna).expectProblem(ErrorCode.NOT_FOUND)
    }

    @Test
    fun `a household and an ID in the body are ignored`() {
        val otherHousehold = identity.household()
        val member = tokenOf(identity.userIn(otherHousehold).id)
        val sentId = Uuid.random().toString()
        val body = body().dropLast(1) + ""","id":"$sentId","householdId":"${otherHousehold.id}"}"""

        val id = idOf(send(HttpMethod.POST, RecipePaths.RECIPES, body).expectStatus().isCreated.text())
        send(HttpMethod.PUT, path(id), body).expectStatus().isOk

        check(id != sentId)
        read(sentId).expectProblem(ErrorCode.NOT_FOUND)
        read(id).expectStatus().isOk
        expectCollection("""{"recipes":[]}""", member)
    }

    @Test
    fun `broken field rules are answered with the validator's exact errors, on create and update`() {
        val id = create(name = "Lecsó")
        val line = """{"quantity":"1","unit":"PINCH","name":"Só"}"""
        val invalid = mapOf(
            body(name = "") to error("name", "REQUIRED"),
            body(name = "a".repeat(101)) to error("name", "TOO_LONG", max = 100),
            body(description = "a".repeat(5001)) to error("description", "TOO_LONG", max = 5000),
            body(ingredients = List(51) { line }.joinToString(",", "[", "]")) to error("ingredients", "TOO_MANY", max = 50),
            body(ingredients = """[$line,{"quantity":" ","unit":"PINCH","name":""}]""") to
                error("ingredients[1].quantity", "REQUIRED") + "," + error("ingredients[1].name", "REQUIRED"),
            body(categories = """["MEAT","MEAT"]""") to error("categories[1]", "DUPLICATE"),
        )

        invalid.forEach { (body, errors) ->
            send(HttpMethod.POST, RecipePaths.RECIPES, body).expectProblem(ErrorCode.VALIDATION_FAILED, "[$errors]")
            send(HttpMethod.PUT, path(id), body).expectProblem(ErrorCode.VALIDATION_FAILED, "[$errors]")
        }

        expectCollection("""{"recipes":[{"id":"$id","name":"Lecsó","categories":[]}]}""")
    }

    @Test
    fun `an invalid body for a missing recipe is a validation error, not NOT_FOUND`() {
        send(HttpMethod.PUT, path(Uuid.random().toString()), body(name = ""))
            .expectProblem(ErrorCode.VALIDATION_FAILED, "[${error("name", "REQUIRED")}]")
    }

    @Test
    fun `an unreadable recipe is MALFORMED_REQUEST and nothing is stored`() {
        listOf(
            body(categories = """["SOUP"]"""),
            body(ingredients = """[{"quantity":"1","unit":"gerezd","name":"Fokhagyma"}]"""),
            body(ingredients = """[{"quantity":"1","name":"Só"}]"""),
            """{"description":"","ingredients":[],"categories":[]}""",
        ).forEach { body ->
            send(HttpMethod.POST, RecipePaths.RECIPES, body).expectProblem(ErrorCode.MALFORMED_REQUEST)
        }

        expectCollection("""{"recipes":[]}""")
    }

    @Test
    fun `categories come back in the order of the fixed list everywhere`() {
        val sent = body(name = "Tészta", categories = """["PASTA","MEAT"]""")
        val expected = """["MEAT","PASTA"]"""

        val created = send(HttpMethod.POST, RecipePaths.RECIPES, sent).expectStatus().isCreated.text()
        val id = idOf(created)

        check(jsonMapper.readTree(created)["categories"] == jsonMapper.readTree(expected)) { "Got $created" }
        read(id).expectBody()
            .json(recipeJson(id, body(name = "Tészta", categories = expected)), JsonCompareMode.STRICT)
        expectCollection("""{"recipes":[{"id":"$id","name":"Tészta","categories":$expected}]}""")
    }

    private fun tokenOf(userId: Uuid) = tokens.issue(userId, Uuid.random())

    private fun send(
        method: HttpMethod,
        path: String,
        body: String? = null,
        token: String = this.token,
    ): RestTestClient.ResponseSpec {
        val request = client.method(method).uri(path).bearer(token)
        if (body != null) request.contentType(MediaType.APPLICATION_JSON).body(body)
        return request.exchange()
    }

    private fun create(
        name: String,
        description: String = "",
        ingredients: String = "[]",
        categories: String = "[]",
        token: String = this.token,
    ): String = idOf(
        send(HttpMethod.POST, RecipePaths.RECIPES, body(name, description, ingredients, categories), token)
            .expectStatus().isCreated.text(),
    )

    private fun read(id: String, token: String = this.token) = send(HttpMethod.GET, path(id), token = token)

    private fun expectCollection(json: String, token: String = this.token) {
        send(HttpMethod.GET, RecipePaths.RECIPES, token = token)
            .expectStatus().isOk.expectBody().json(json, JsonCompareMode.STRICT)
    }

    private fun path(id: String) = "${RecipePaths.RECIPES}/$id"

    private fun RestTestClient.ResponseSpec.text(): String =
        checkNotNull(expectBody(String::class.java).returnResult().responseBody)

    private fun idOf(json: String): String = jsonMapper.readTree(json)["id"].asString()

    private fun body(
        name: String = "Lecsó",
        description: String = "",
        ingredients: String = "[]",
        categories: String = "[]",
    ) = """{"name":"$name","description":"$description","ingredients":$ingredients,"categories":$categories}"""

    /** The response for a recipe created at the start of the test with [body]. */
    private fun recipeJson(id: String, body: String, updatedAt: String = "2026-12-29T10:00:00.000Z") =
        body.dropLast(1) + ""","id":"$id","createdAt":"2026-12-29T10:00:00.000Z","updatedAt":"$updatedAt"}"""

    private fun error(field: String, code: String, max: Int? = null) =
        """{"field":"$field","code":"$code","min":null,"max":$max}"""
}
