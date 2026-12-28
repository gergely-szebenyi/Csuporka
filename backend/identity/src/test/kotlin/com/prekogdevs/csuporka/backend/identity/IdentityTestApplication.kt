package com.prekogdevs.csuporka.backend.identity

import com.prekogdevs.csuporka.backend.common.test.PostgresTestConfig
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.context.annotation.Import

/** Starts only this module (and `:common`) on the shared test Postgres, with the real migrations. */
@SpringBootApplication
@Import(PostgresTestConfig::class)
class IdentityTestApplication
