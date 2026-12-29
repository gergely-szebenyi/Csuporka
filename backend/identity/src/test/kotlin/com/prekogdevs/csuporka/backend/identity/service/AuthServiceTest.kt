package com.prekogdevs.csuporka.backend.identity.service

import assertk.assertFailure
import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isInstanceOf
import assertk.assertions.isNotEqualTo
import assertk.assertions.isNull
import assertk.assertions.prop
import com.nimbusds.jwt.SignedJWT
import com.prekogdevs.csuporka.backend.common.error.RejectedTokenException
import com.prekogdevs.csuporka.backend.common.test.MutableClock
import com.prekogdevs.csuporka.backend.identity.IdentityTestApplication
import com.prekogdevs.csuporka.backend.identity.domain.HouseholdRepository
import com.prekogdevs.csuporka.backend.identity.domain.UserRepository
import com.prekogdevs.csuporka.backend.identity.test.TestProviderTokens
import com.prekogdevs.csuporka.backend.identity.test.TestProviderTokens.Companion.NONCE
import com.prekogdevs.csuporka.contract.auth.AuthProvider
import com.prekogdevs.csuporka.contract.error.ErrorCode
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.jdbc.core.JdbcTemplate
import java.time.Duration
import java.time.Instant
import java.util.UUID
import kotlin.uuid.Uuid

/** Sign-in, refresh and logout on the real database; every call commits as in the app. */
@SpringBootTest(classes = [IdentityTestApplication::class], webEnvironment = SpringBootTest.WebEnvironment.NONE)
class AuthServiceTest @Autowired constructor(
    private val auth: AuthService,
    private val cleanup: ExpiredSessionCleanup,
    private val users: UserRepository,
    private val households: HouseholdRepository,
    private val provider: TestProviderTokens,
    private val clock: MutableClock,
    private val jdbc: JdbcTemplate,
) {

    @BeforeEach
    fun setUp() {
        jdbc.execute("TRUNCATE identity.users, identity.households CASCADE")
        clock.set(Instant.parse("2026-12-29T10:00:00Z"))
    }

    @Test
    fun `the first sign-in creates a user, a personal household and a session`() {
        val tokens = signIn()

        val user = checkNotNull(users.findByProviderIdentity(AuthProvider.GOOGLE, "google-user"))
        assertThat(households.findById(user.householdId)?.name).isNull()
        assertThat(userOf(tokens)).isEqualTo(user.id)
        assertCounts(users = 1, households = 1, sessions = 1, refreshTokens = 1)
    }

    @Test
    fun `a returning user gets one more session`() {
        val first = signIn()
        val second = signIn()

        assertThat(userOf(second)).isEqualTo(userOf(first))
        assertThat(sessionOf(second)).isNotEqualTo(sessionOf(first))
        assertCounts(users = 1, households = 1, sessions = 2, refreshTokens = 2)
    }

    @Test
    fun `the same person at Google and Apple has two accounts`() {
        val google = auth.signIn(AuthProvider.GOOGLE, provider.google(subject = "same"), NONCE, appleName = null)
        val apple = auth.signIn(AuthProvider.APPLE, provider.apple(subject = "same"), NONCE, appleName = null)

        assertThat(userOf(apple)).isNotEqualTo(userOf(google))
        assertCounts(users = 2, households = 2, sessions = 2, refreshTokens = 2)
    }

    @Test
    fun `the first sign-in stores the name and email`() {
        google()
        apple(appleName = "Teszt Elek", email = "abc123@privaterelay.appleid.com")

        assertProfile(AuthProvider.GOOGLE, TestProviderTokens.NAME, TestProviderTokens.EMAIL)
        assertProfile(AuthProvider.APPLE, "Teszt Elek", "abc123@privaterelay.appleid.com")
    }

    @Test
    fun `a sign-in without a name and email succeeds`() {
        google(name = null, email = null)
        apple(appleName = null, email = null)

        assertProfile(AuthProvider.GOOGLE, null, null)
        assertProfile(AuthProvider.APPLE, null, null)
    }

    @Test
    fun `an account without a name and email gets them at the next sign-in`() {
        google(name = null, email = null)
        google()

        assertProfile(AuthProvider.GOOGLE, TestProviderTokens.NAME, TestProviderTokens.EMAIL)
        assertCounts(users = 1, households = 1, sessions = 2, refreshTokens = 2)
    }

    @Test
    fun `values that arrive replace the stored ones, missing and blank ones do not`() {
        google()
        google(name = "Teszt Elek Jr.", email = null)
        assertProfile(AuthProvider.GOOGLE, "Teszt Elek Jr.", TestProviderTokens.EMAIL)
        google(name = "  ", email = "uj@example.com")
        assertProfile(AuthProvider.GOOGLE, "Teszt Elek Jr.", "uj@example.com")
    }

    @Test
    fun `the name Apple gave once is kept`() {
        apple(appleName = "Teszt Elek")
        apple(appleName = null)
        apple(appleName = "   ")

        assertProfile(AuthProvider.APPLE, "Teszt Elek", TestProviderTokens.EMAIL)
    }

    @Test
    fun `a name sent with a Google sign-in is ignored`() {
        google(appleName = "Valaki Más")
        assertProfile(AuthProvider.GOOGLE, TestProviderTokens.NAME, TestProviderTokens.EMAIL)

        google(name = null, appleName = "Valaki Más")
        assertProfile(AuthProvider.GOOGLE, TestProviderTokens.NAME, TestProviderTokens.EMAIL)
    }

    @Test
    fun `unusual names are cleaned and never stop a sign-in`() {
        mapOf(
            "a".repeat(150) to "a".repeat(100),
            "a".repeat(99) + "🍲" to "a".repeat(99),
            "🍲".repeat(60) to "🍲".repeat(50),
            "Teszt\u0000 Elek" to "Teszt Elek",
            "Elek\uD83C" to "Elek?",
        ).forEach { (sent, stored) ->
            apple(appleName = sent)
            assertProfile(AuthProvider.APPLE, stored, TestProviderTokens.EMAIL)
        }
    }

    @Test
    fun `a rejected provider token creates nothing`() {
        assertRejected(ErrorCode.INVALID_PROVIDER_TOKEN) {
            auth.signIn(AuthProvider.GOOGLE, provider.google(audience = "other"), NONCE, appleName = null)
        }

        assertCounts(users = 0, households = 0, sessions = 0, refreshTokens = 0)
    }

    @Test
    fun `only the hash of the refresh token is stored`() {
        val token = signIn().refreshToken

        assertThat(token.length).isEqualTo(43)
        val row = jdbc.queryForMap("SELECT * FROM identity.refresh_tokens")
        assertThat(row["token_hash"]).isEqualTo(TestProviderTokens.sha256Hex(token))
        assertThat(row.values.count { it.toString().contains(token) }).isEqualTo(0)
    }

    @Test
    fun `a refresh gives a new pair for the same user and session`() {
        val first = signIn()
        val second = auth.refresh(first.refreshToken)

        assertThat(second.refreshToken).isNotEqualTo(first.refreshToken)
        assertThat(userOf(second)).isEqualTo(userOf(first))
        assertThat(sessionOf(second)).isEqualTo(sessionOf(first))
    }

    @Test
    fun `refreshes on day 29 and day 58 both succeed`() {
        val first = signIn()
        clock.advanceBy(Duration.ofDays(29))
        val second = auth.refresh(first.refreshToken)
        clock.advanceBy(Duration.ofDays(29))

        assertThat(sessionOf(auth.refresh(second.refreshToken))).isEqualTo(sessionOf(first))
    }

    @Test
    fun `a refresh token works until just before 30 days have passed`() {
        val first = signIn()
        val second = signIn()
        clock.advanceBy(Duration.ofDays(30).minusMillis(1))
        auth.refresh(first.refreshToken)
        clock.advanceBy(Duration.ofMillis(1))

        assertRefreshRejected(second.refreshToken)
    }

    @Test
    fun `an unused refresh token is rejected on day 31`() {
        val tokens = signIn()
        clock.advanceBy(Duration.ofDays(31))

        assertRefreshRejected(tokens.refreshToken)
    }

    @Test
    fun `an unknown refresh token is rejected`() {
        signIn()

        assertRefreshRejected("unknown")
        assertCounts(users = 1, households = 1, sessions = 1, refreshTokens = 1)
    }

    @Test
    fun `reusing a rotated token ends its session and leaves nothing of it`() {
        val tablet = signIn()
        val phone = signIn()
        val rotated = auth.refresh(phone.refreshToken)

        assertRefreshRejected(phone.refreshToken)

        assertThat(countOf("sessions WHERE id = '${sessionOf(phone)}'")).isEqualTo(0)
        assertThat(countOf("refresh_tokens WHERE session_id = '${sessionOf(phone)}'")).isEqualTo(0)
        assertRefreshRejected(rotated.refreshToken)
        auth.refresh(tablet.refreshToken)
    }

    @Test
    fun `a token rotated 20 days ago is still recognized`() {
        val first = signIn()
        val second = auth.refresh(first.refreshToken)
        clock.advanceBy(Duration.ofDays(20))
        val third = auth.refresh(second.refreshToken)

        assertRefreshRejected(first.refreshToken)

        assertRefreshRejected(third.refreshToken)
    }

    @Test
    fun `a token rotated longer ago than its own lifetime still ends the session`() {
        val first = signIn()
        val second = auth.refresh(first.refreshToken)
        clock.advanceBy(Duration.ofDays(29))
        val third = auth.refresh(second.refreshToken)
        clock.advanceBy(Duration.ofDays(5))

        assertRefreshRejected(first.refreshToken)

        assertRefreshRejected(third.refreshToken)
    }

    @Test
    fun `logout ends only its own session and leaves nothing of it`() {
        val tablet = signIn()
        val phone = signIn()
        val latest = auth.refresh(auth.refresh(phone.refreshToken).refreshToken)

        auth.logout(userOf(latest), sessionOf(latest))

        assertThat(countOf("refresh_tokens WHERE session_id = '${sessionOf(phone)}'")).isEqualTo(0)
        assertCounts(users = 1, households = 1, sessions = 1, refreshTokens = 1)
        assertRefreshRejected(latest.refreshToken)
        auth.refresh(tablet.refreshToken)
    }

    @Test
    fun `a repeated logout changes nothing`() {
        val tokens = signIn()
        val other = signIn()

        repeat(2) { auth.logout(userOf(tokens), sessionOf(tokens)) }

        auth.refresh(other.refreshToken)
    }

    @Test
    fun `a logout never ends another user's session`() {
        val tokens = signIn()

        auth.logout(Uuid.random(), sessionOf(tokens))

        auth.refresh(tokens.refreshToken)
    }

    @Test
    fun `deleting a user deletes their sessions and refresh tokens`() {
        auth.refresh(signIn().refreshToken)
        signIn()

        jdbc.update("DELETE FROM identity.users")

        assertCounts(users = 0, households = 1, sessions = 0, refreshTokens = 0)
    }

    @Test
    fun `the cleanup deletes only expired sessions`() {
        auth.refresh(signIn().refreshToken)
        clock.advanceBy(Duration.ofDays(2))
        val kept = signIn()
        clock.advanceBy(Duration.ofDays(29))

        cleanup.deleteExpiredSessions()

        assertCounts(users = 1, households = 1, sessions = 1, refreshTokens = 1)
        auth.refresh(kept.refreshToken)
    }

    @Test
    fun `the database allows one current token per session, and only hashes`() {
        val session = UUID.fromString(sessionOf(signIn()).toString())
        val insert = "INSERT INTO identity.refresh_tokens (token_hash, session_id, created_at, rotated_at) VALUES (?, ?, now(), "

        assertFailure { jdbc.update(insert + "NULL)", "a".repeat(64), session) }
            .isInstanceOf<DataIntegrityViolationException>()
        assertFailure { jdbc.update(insert + "now())", "a".repeat(43), session) }
            .isInstanceOf<DataIntegrityViolationException>()
    }

    private fun signIn(): TokenPair = auth.signIn(AuthProvider.GOOGLE, provider.google(), NONCE, appleName = null)

    private fun google(
        name: String? = TestProviderTokens.NAME,
        email: String? = TestProviderTokens.EMAIL,
        appleName: String? = null,
    ) = auth.signIn(AuthProvider.GOOGLE, provider.google(name = name, email = email), NONCE, appleName)

    private fun apple(appleName: String?, email: String? = TestProviderTokens.EMAIL) =
        auth.signIn(AuthProvider.APPLE, provider.apple(email = email), NONCE, appleName)

    private fun assertProfile(provider: AuthProvider, name: String?, email: String?) {
        val user = checkNotNull(users.findByProviderIdentity(provider, "${provider.name.lowercase()}-user"))
        assertThat(user.name to user.email).isEqualTo(name to email)
    }

    private fun assertRefreshRejected(refreshToken: String) =
        assertRejected(ErrorCode.INVALID_REFRESH_TOKEN) { auth.refresh(refreshToken) }

    private fun assertRejected(code: ErrorCode, call: () -> Unit) {
        assertFailure { call() }.isInstanceOf<RejectedTokenException>().prop(RejectedTokenException::code).isEqualTo(code)
    }

    private fun assertCounts(users: Int, households: Int, sessions: Int, refreshTokens: Int) {
        assertThat(listOf("users", "households", "sessions", "refresh_tokens").map(::countOf))
            .isEqualTo(listOf(users, households, sessions, refreshTokens))
    }

    private fun countOf(tableAndCondition: String): Int =
        jdbc.queryForObject("SELECT count(*) FROM identity.$tableAndCondition", Int::class.java)!!

    private fun userOf(tokens: TokenPair): Uuid = claim(tokens, "sub")

    private fun sessionOf(tokens: TokenPair): Uuid = claim(tokens, "sid")

    private fun claim(tokens: TokenPair, name: String): Uuid =
        Uuid.parse(SignedJWT.parse(tokens.accessToken).jwtClaimsSet.getStringClaim(name))
}
