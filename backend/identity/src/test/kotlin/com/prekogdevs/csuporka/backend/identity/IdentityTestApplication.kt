package com.prekogdevs.csuporka.backend.identity

import com.prekogdevs.csuporka.backend.common.security.AccessTokenConfig
import com.prekogdevs.csuporka.backend.common.security.AccessTokenIssuer
import com.prekogdevs.csuporka.backend.common.test.PostgresTestConfig
import com.prekogdevs.csuporka.backend.common.test.TestClockConfig
import com.prekogdevs.csuporka.backend.identity.test.IdentityFixturesConfig
import com.prekogdevs.csuporka.backend.identity.test.TestProviderTokensConfig
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.context.annotation.Import

/**
 * Starts only this module, with the parts of `:common` it uses, on the shared test Postgres with the
 * real migrations.
 */
@SpringBootApplication
@Import(
    PostgresTestConfig::class,
    TestClockConfig::class,
    IdentityFixturesConfig::class,
    TestProviderTokensConfig::class,
    AccessTokenConfig::class,
    AccessTokenIssuer::class,
)
class IdentityTestApplication
