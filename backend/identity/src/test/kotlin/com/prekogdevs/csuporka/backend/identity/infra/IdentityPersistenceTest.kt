package com.prekogdevs.csuporka.backend.identity.infra

import assertk.assertFailure
import assertk.assertThat
import assertk.assertions.containsExactlyInAnyOrder
import assertk.assertions.isEqualTo
import assertk.assertions.isInstanceOf
import assertk.assertions.isNotNull
import assertk.assertions.isNull
import com.prekogdevs.csuporka.backend.identity.IdentityTestApplication
import com.prekogdevs.csuporka.backend.identity.domain.Household
import com.prekogdevs.csuporka.backend.identity.domain.HouseholdRepository
import com.prekogdevs.csuporka.backend.identity.domain.ProviderUser
import com.prekogdevs.csuporka.backend.identity.domain.User
import com.prekogdevs.csuporka.backend.identity.domain.UserRepository
import com.prekogdevs.csuporka.contract.auth.AuthProvider
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.jdbc.core.JdbcTemplate
import java.time.Instant as JavaInstant
import kotlin.time.Instant
import kotlin.uuid.Uuid

/**
 * The users and households tables on a real Postgres with the real migration. Not transactional:
 * every write commits, so a constraint failure is seen exactly as the app sees it.
 */
@SpringBootTest(classes = [IdentityTestApplication::class], webEnvironment = SpringBootTest.WebEnvironment.NONE)
class IdentityPersistenceTest @Autowired constructor(
    private val households: HouseholdRepository,
    private val users: UserRepository,
    private val jdbc: JdbcTemplate,
) {

    private val createdAt = Instant.parse("2026-12-28T10:00:00.123456Z")

    @BeforeEach
    fun cleanTables() {
        jdbc.execute("TRUNCATE identity.users, identity.households CASCADE")
    }

    @Test
    fun `a personal household is stored without a name`() {
        val household = households.save(household(name = null))

        assertThat(households.findById(household.id)).isEqualTo(household)
        assertThat(households.findById(household.id)?.name).isNull()
    }

    @Test
    fun `household names of 1 and 50 characters are stored unchanged`() {
        val short = households.save(household(name = "A"))
        val long = households.save(household(name = "Ő".repeat(50)))

        assertThat(households.findById(short.id)?.name).isEqualTo("A")
        assertThat(households.findById(long.id)?.name).isEqualTo("Ő".repeat(50))
    }

    @Test
    fun `an empty household name is rejected by the database`() {
        assertFailure { insertHousehold(name = "") }.isInstanceOf<DataIntegrityViolationException>()
    }

    @Test
    fun `a household name of 51 characters is rejected by the database`() {
        assertFailure { insertHousehold(name = "a".repeat(51)) }.isInstanceOf<DataIntegrityViolationException>()
    }

    @Test
    fun `saving a stored household again updates its name`() {
        val household = households.save(household(name = "Otthon"))

        households.save(household.copy(name = "Nyaraló"))

        assertThat(households.findById(household.id)?.name).isEqualTo("Nyaraló")
        assertThat(countRows("identity.households")).isEqualTo(1)
    }

    @Test
    fun `a household ID cannot be used twice`() {
        val household = households.save(household(name = null))

        assertFailure {
            jdbc.update(
                "INSERT INTO identity.households (id, name, created_at) VALUES (?, NULL, now())",
                java.util.UUID.fromString(household.id.toString()),
            )
        }.isInstanceOf<DataIntegrityViolationException>()
    }

    @Test
    fun `the creation time is kept to the microsecond`() {
        val household = households.save(household(name = null).copy(createdAt = Instant.parse("2026-12-28T10:00:00.123456789Z")))

        assertThat(household.createdAt).isEqualTo(Instant.parse("2026-12-28T10:00:00.123456Z"))
        assertThat(households.findById(household.id)?.createdAt).isEqualTo(household.createdAt)
    }

    @Test
    fun `a user is found by ID and by provider identity`() {
        val household = households.save(household(name = null))
        val user = users.save(user(AuthProvider.APPLE, "abc", household))

        assertThat(users.findById(user.id)).isEqualTo(user)
        assertThat(users.findByProviderIdentity(AuthProvider.APPLE, "abc")).isEqualTo(user)
        assertThat(users.findByProviderIdentity(AuthProvider.GOOGLE, "abc")).isNull()
    }

    @Test
    fun `the same provider identity cannot be stored twice`() {
        val first = users.save(user(AuthProvider.GOOGLE, "1234", households.save(household(name = null))))
        val otherHousehold = households.save(household(name = null))

        assertFailure { users.save(user(AuthProvider.GOOGLE, "1234", otherHousehold)) }
            .isInstanceOf<DataIntegrityViolationException>()

        assertThat(countRows("identity.users")).isEqualTo(1)
        assertThat(users.findByProviderIdentity(AuthProvider.GOOGLE, "1234")).isEqualTo(first)
    }

    @Test
    fun `the same provider user ID is a different account at another provider`() {
        val google = users.save(user(AuthProvider.GOOGLE, "1234", households.save(household(name = null))))
        val apple = users.save(user(AuthProvider.APPLE, "1234", households.save(household(name = null))))

        assertThat(users.findByProviderIdentity(AuthProvider.GOOGLE, "1234")).isEqualTo(google)
        assertThat(users.findByProviderIdentity(AuthProvider.APPLE, "1234")).isEqualTo(apple)
    }

    @Test
    fun `saving a stored user again moves them to another household`() {
        val user = users.save(user(AuthProvider.GOOGLE, "1234", households.save(household(name = null))))
        val shared = households.save(household(name = "Közös"))

        users.save(user.copy(householdId = shared.id))

        assertThat(users.findById(user.id)?.householdId).isEqualTo(shared.id)
        assertThat(countRows("identity.users")).isEqualTo(1)
    }

    @Test
    fun `a name and an email address are stored, and null leaves the stored value`() {
        val household = households.save(household(name = null))
        val user = users.save(user(AuthProvider.GOOGLE, "1", household).copy(name = "Teszt Elek", email = "a@example.com"))
        assertThat(users.findById(user.id)).isEqualTo(user)

        users.updateProfile(user.id, name = "Új Név", email = null)
        assertThat(users.findById(user.id)).isEqualTo(user.copy(name = "Új Név"))

        users.updateProfile(user.id, name = null, email = "b@example.com")
        assertThat(users.findById(user.id)).isEqualTo(user.copy(name = "Új Név", email = "b@example.com"))
    }

    @Test
    fun `the longest cleaned names fit into the table, longer ones do not`() {
        val household = households.save(household(name = null))

        users.save(user(AuthProvider.GOOGLE, "1", household).copy(name = "Ő".repeat(100)))
        users.save(user(AuthProvider.GOOGLE, "2", household).copy(name = "🍲".repeat(50)))

        listOf("", "a".repeat(101)).forEach { name ->
            assertFailure { users.save(user(AuthProvider.GOOGLE, "3", household).copy(name = name)) }
                .isInstanceOf<DataIntegrityViolationException>()
        }
    }

    @Test
    fun `a printed user shows neither name nor email`() {
        val user = user(AuthProvider.GOOGLE, "1", household(name = null)).copy(name = "Teszt Elek", email = "a@example.com")

        assertThat(user.toString()).isEqualTo("User(id=${user.id})")
        assertThat(ProviderUser("1", "Teszt Elek", "a@example.com").toString()).isEqualTo("ProviderUser(id=1)")
    }

    @Test
    fun `a user with a household that does not exist is rejected`() {
        val missing = household(name = null)

        assertFailure { users.save(user(AuthProvider.GOOGLE, "1234", missing)) }
            .isInstanceOf<DataIntegrityViolationException>()
        assertThat(users.findByProviderIdentity(AuthProvider.GOOGLE, "1234")).isNull()
    }

    @Test
    fun `a household that still has a member cannot be deleted`() {
        val household = households.save(household(name = null))
        users.save(user(AuthProvider.GOOGLE, "1234", household))

        assertFailure {
            jdbc.update("DELETE FROM identity.households WHERE id = ?", java.util.UUID.fromString(household.id.toString()))
        }.isInstanceOf<DataIntegrityViolationException>()
        assertThat(households.findById(household.id)).isNotNull()
    }

    @Test
    fun `a provider other than Google or Apple is rejected by the database`() {
        val household = households.save(household(name = null))

        assertFailure {
            jdbc.update(
                "INSERT INTO identity.users (id, provider, provider_user_id, household_id, created_at) VALUES (?, 'FACEBOOK', '1', ?, now())",
                java.util.UUID.randomUUID(),
                java.util.UUID.fromString(household.id.toString()),
            )
        }.isInstanceOf<DataIntegrityViolationException>()
    }

    @Test
    fun `the users table stores no personal data beyond name and email`() {
        val columns = jdbc.queryForList(
            "SELECT column_name FROM information_schema.columns WHERE table_schema = 'identity' AND table_name = 'users'",
            String::class.java,
        )

        assertThat(columns)
            .containsExactlyInAnyOrder("id", "provider", "provider_user_id", "household_id", "created_at", "name", "email")
    }

    private fun household(name: String?) = Household(id = Uuid.random(), name = name, createdAt = createdAt)

    private fun user(provider: AuthProvider, providerUserId: String, household: Household) = User(
        id = Uuid.random(),
        provider = provider,
        providerUserId = providerUserId,
        householdId = household.id,
        createdAt = createdAt,
        name = null,
        email = null,
    )

    private fun insertHousehold(name: String) {
        jdbc.update(
            "INSERT INTO identity.households (id, name, created_at) VALUES (?, ?, ?)",
            java.util.UUID.randomUUID(),
            name,
            java.sql.Timestamp.from(JavaInstant.parse("2026-12-28T10:00:00Z")),
        )
    }

    private fun countRows(table: String): Int = jdbc.queryForObject("SELECT count(*) FROM $table", Int::class.java)!!
}
