package com.prekogdevs.csuporka.backend

import assertk.assertThat
import assertk.assertions.contains
import assertk.assertions.isEmpty
import com.prekogdevs.csuporka.backend.common.test.PostgresTestConfig
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.context.annotation.Import
import org.springframework.jdbc.core.JdbcTemplate

/**
 * After the app has migrated an empty database, no table is in `public`, which Supabase's Data API
 * serves. Same configuration as the other E2E tests, so it shares their context and container.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(PostgresTestConfig::class)
class SchemaPlacementTest @Autowired constructor(
    private val jdbc: JdbcTemplate,
) {

    @Test
    fun `no table is in the public schema`() {
        assertThat(tablesIn("public")).isEmpty()
    }

    @Test
    fun `the migration history is in the flyway schema`() {
        assertThat(tablesIn("flyway")).contains("flyway_schema_history")
    }

    private fun tablesIn(schema: String): List<String> = jdbc.queryForList(
        "SELECT table_name FROM information_schema.tables WHERE table_schema = ?",
        String::class.java,
        schema,
    ).filterNotNull()
}
