package com.prekogdevs.csuporka.backend.common.test

import org.springframework.boot.test.context.TestConfiguration
import org.springframework.boot.testcontainers.service.connection.ServiceConnection
import org.springframework.context.annotation.Bean
import org.testcontainers.postgresql.PostgreSQLContainer

/**
 * A throwaway PostgreSQL 17 for tests that need a database. `@ServiceConnection` points the
 * datasource at the container, so no `DB_*` setting is ever used in tests. Import it with
 * `@Import(PostgresTestConfig::class)`; test classes that share one configuration share one
 * cached context and one container.
 */
@TestConfiguration(proxyBeanMethods = false)
class PostgresTestConfig {

    // Debian-based image (glibc + ICU), so Hungarian collation behaves as on Supabase.
    @Bean
    @ServiceConnection
    fun postgresContainer(): PostgreSQLContainer = PostgreSQLContainer("postgres:17")
}
