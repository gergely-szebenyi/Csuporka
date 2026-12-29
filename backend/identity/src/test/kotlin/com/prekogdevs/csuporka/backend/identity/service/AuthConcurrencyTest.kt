package com.prekogdevs.csuporka.backend.identity.service

import assertk.assertFailure
import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isInstanceOf
import com.nimbusds.jwt.SignedJWT
import com.prekogdevs.csuporka.backend.common.error.RejectedTokenException
import com.prekogdevs.csuporka.backend.identity.IdentityTestApplication
import com.prekogdevs.csuporka.backend.identity.domain.UserRepository
import com.prekogdevs.csuporka.backend.identity.test.IdentityFixtures
import com.prekogdevs.csuporka.backend.identity.test.TestProviderTokens
import com.prekogdevs.csuporka.backend.identity.test.TestProviderTokens.Companion.NONCE
import com.prekogdevs.csuporka.contract.auth.AuthProvider
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.transaction.support.TransactionTemplate
import java.util.UUID
import java.util.concurrent.Callable
import java.util.concurrent.ExecutionException
import java.util.concurrent.Executors
import java.util.concurrent.Future
import java.util.concurrent.TimeUnit
import kotlin.uuid.Uuid

/**
 * Requests that really overlap: the test holds the row they all need in an open transaction, and lets
 * go only after Postgres reports that every one of them is waiting.
 */
@SpringBootTest(classes = [IdentityTestApplication::class], webEnvironment = SpringBootTest.WebEnvironment.NONE)
class AuthConcurrencyTest @Autowired constructor(
    private val auth: AuthService,
    private val provider: TestProviderTokens,
    private val users: UserRepository,
    private val identity: IdentityFixtures,
    private val transactions: TransactionTemplate,
    private val jdbc: JdbcTemplate,
) {

    private val threads = Executors.newCachedThreadPool()

    @BeforeEach
    fun cleanTables() {
        jdbc.execute("TRUNCATE identity.users, identity.households CASCADE")
    }

    @AfterEach
    fun stopThreads() {
        threads.shutdownNow()
    }

    @Test
    fun `of ten refreshes with one token one succeeds and the session ends`() {
        val tokens = signIn()

        val refreshes = whileSessionIsLocked(tokens) {
            List(10) { start { auth.refresh(tokens.refreshToken) } }.also { awaitWaiting(10) }
        }.map(::resultOf)

        val succeeded = refreshes.mapNotNull { it.getOrNull() }
        assertThat(succeeded.size).isEqualTo(1)
        refreshes.filter { it.isFailure }.forEach(::assertRejected)
        assertRejected(runCatching { auth.refresh(succeeded.single().refreshToken) })
        assertThat(countOf("sessions")).isEqualTo(0)
    }

    @Test
    fun `a logout that waits for a refresh also ends the new token`() {
        val tokens = signIn()

        val refresh = whileSessionIsLocked(tokens) {
            val refresh = start { auth.refresh(tokens.refreshToken) }.also { awaitWaiting(1) }
            refresh to start { logout(tokens) }.also { awaitWaiting(2) }
        }.let { (refresh, logout) ->
            resultOf(logout).getOrThrow()
            resultOf(refresh)
        }

        val newToken = refresh.getOrThrow().refreshToken
        assertRejected(runCatching { auth.refresh(newToken) })
        assertThat(countOf("sessions")).isEqualTo(0)
        assertThat(countOf("refresh_tokens")).isEqualTo(0)
    }

    @Test
    fun `a refresh that waits for a logout is rejected`() {
        val tokens = signIn()

        val (logout, refresh) = whileSessionIsLocked(tokens) {
            val logout = start { logout(tokens) }.also { awaitWaiting(1) }
            logout to start { auth.refresh(tokens.refreshToken) }.also { awaitWaiting(2) }
        }

        resultOf(logout).getOrThrow()
        assertRejected(resultOf(refresh))
        assertThat(countOf("sessions")).isEqualTo(0)
        assertThat(countOf("refresh_tokens")).isEqualTo(0)
    }

    @Test
    fun `two first sign-ins at once create one account with two sessions`() {
        val signIns = transactions.execute { transaction ->
            // The same identity, not committed yet: both sign-ins find no user and wait to insert theirs.
            val household = UUID.randomUUID()
            jdbc.update("INSERT INTO identity.households (id, created_at) VALUES (?, now())", household)
            jdbc.update(
                "INSERT INTO identity.users (id, provider, provider_user_id, household_id, created_at) " +
                    "VALUES (?, 'GOOGLE', 'google-user', ?, now())",
                UUID.randomUUID(),
                household,
            )
            transaction.setRollbackOnly()
            List(2) { start { signIn() } }.also { awaitWaiting(2) }
        }.map { resultOf(it).getOrThrow() }

        assertThat(signIns.map { claim(it, "sub") }.toSet().size).isEqualTo(1)
        assertThat(signIns.map { claim(it, "sid") }.toSet().size).isEqualTo(2)
        assertThat(listOf("users", "households", "sessions").map(::countOf)).isEqualTo(listOf(1, 1, 2))
    }

    @Test
    fun `a sign-in that waits for a household change does not undo it`() {
        signIn()
        val user = storedUser()
        val joined = identity.household(name = "Közös")

        val signIn = transactions.execute {
            identity.move(user, joined)
            start { signIn(name = "Új Név") }.also { awaitWaiting(1) }
        }

        assertThat(resultOf(signIn).isSuccess).isEqualTo(true)
        assertThat(storedUser()).isEqualTo(user.copy(householdId = joined.id, name = "Új Név"))
    }

    @Test
    fun `a household change that began before a sign-in keeps the new name`() {
        signIn()
        val user = storedUser()
        val joined = identity.household(name = "Közös")

        transactions.executeWithoutResult {
            // Read inside the transaction, so Hibernate now holds the old name.
            checkNotNull(users.findById(user.id))
            assertThat(resultOf(start { signIn(name = "Új Név") }).isSuccess).isEqualTo(true)
            identity.move(user, joined)
        }

        assertThat(storedUser()).isEqualTo(user.copy(householdId = joined.id, name = "Új Név"))
    }

    private fun storedUser() = checkNotNull(users.findByProviderIdentity(AuthProvider.GOOGLE, "google-user"))

    private fun signIn(name: String = TestProviderTokens.NAME): TokenPair =
        auth.signIn(AuthProvider.GOOGLE, provider.google(name = name), NONCE, appleName = null)

    private fun logout(tokens: TokenPair) =
        auth.logout(Uuid.parse(claim(tokens, "sub")), Uuid.parse(claim(tokens, "sid")))

    private fun <T : Any> whileSessionIsLocked(tokens: TokenPair, startRequests: () -> T): T =
        transactions.execute {
            jdbc.queryForList(
                "SELECT id FROM identity.sessions WHERE id = ? FOR UPDATE",
                UUID.fromString(claim(tokens, "sid")),
            )
            startRequests()
        }

    private fun <T> start(request: () -> T): Future<T> = threads.submit(Callable { request() })

    /** Returns once [count] database sessions wait for a lock. */
    private fun awaitWaiting(count: Int) {
        val deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(TIMEOUT_SECONDS)
        while (waitingSessions() < count) {
            check(System.nanoTime() < deadline) { "Only ${waitingSessions()} of $count requests wait for the lock" }
            Thread.sleep(20)
        }
    }

    private fun waitingSessions(): Int = jdbc.queryForObject(
        "SELECT count(*) FROM pg_stat_activity WHERE datname = current_database() AND wait_event_type = 'Lock'",
        Int::class.java,
    )!!

    private fun <T> resultOf(request: Future<T>): Result<T> = try {
        Result.success(request.get(TIMEOUT_SECONDS, TimeUnit.SECONDS))
    } catch (e: ExecutionException) {
        Result.failure(e.cause ?: e)
    }

    private fun assertRejected(result: Result<TokenPair>) {
        val failure = result.exceptionOrNull() ?: AssertionError("The refresh succeeded")
        assertFailure { throw failure }.isInstanceOf<RejectedTokenException>()
    }

    private fun claim(tokens: TokenPair, name: String): String =
        SignedJWT.parse(tokens.accessToken).jwtClaimsSet.getStringClaim(name)

    private fun countOf(table: String): Int =
        jdbc.queryForObject("SELECT count(*) FROM identity.$table", Int::class.java)!!

    private companion object {
        const val TIMEOUT_SECONDS = 10L
    }
}
