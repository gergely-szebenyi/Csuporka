package com.prekogdevs.csuporka.backend

import com.prekogdevs.csuporka.backend.common.security.AccessTokenIssuer
import com.prekogdevs.csuporka.backend.common.test.PostgresTestConfig
import com.prekogdevs.csuporka.backend.common.test.TestClockConfig
import com.prekogdevs.csuporka.backend.identity.test.IdentityFixtures
import com.prekogdevs.csuporka.backend.identity.test.IdentityFixturesConfig
import com.prekogdevs.csuporka.backend.identity.test.TestProviderTokens
import com.prekogdevs.csuporka.backend.identity.test.TestProviderTokensConfig
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.context.annotation.Import
import org.springframework.http.HttpHeaders
import org.springframework.test.web.servlet.client.RestTestClient
import kotlin.uuid.Uuid

/**
 * The whole app on a random port and a throwaway database, with no profile. Every `:app` test uses
 * exactly this configuration, so all of them share one cached context and one container.
 */
@Target(AnnotationTarget.CLASS)
@Retention(AnnotationRetention.RUNTIME)
@SpringBootTest(
    webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
    properties = [
        "csuporka.security.access-token-key=$TEST_ACCESS_TOKEN_KEY",
        "springdoc.api-docs.enabled=true",
        "csuporka.auth.google-client-ids=${TestProviderTokens.GOOGLE_CLIENT_ID},${TestProviderTokens.OTHER_GOOGLE_CLIENT_ID}",
        "csuporka.auth.apple-client-ids=${TestProviderTokens.APPLE_CLIENT_ID}",
    ],
)
@Import(
    PostgresTestConfig::class,
    TestClockConfig::class,
    IdentityFixturesConfig::class,
    TestProviderTokensConfig::class,
    FailingLookupConfig::class,
)
annotation class EndToEndTest

/** Base64 of "csuporka-test-access-token-key!!" (32 bytes). */
const val TEST_ACCESS_TOKEN_KEY = "Y3N1cG9ya2EtdGVzdC1hY2Nlc3MtdG9rZW4ta2V5ISE="

fun anonymousClient(port: Int): RestTestClient =
    RestTestClient.bindToServer().baseUrl("http://localhost:$port").build()

/** A client that sends a real access token for a new fixture user with every request. */
fun authenticatedClient(port: Int, identity: IdentityFixtures, tokens: AccessTokenIssuer): RestTestClient =
    RestTestClient.bindToServer()
        .baseUrl("http://localhost:$port")
        .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer ${tokens.issue(identity.user().id, Uuid.random())}")
        .build()
