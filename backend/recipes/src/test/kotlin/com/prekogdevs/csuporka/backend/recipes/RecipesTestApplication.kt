package com.prekogdevs.csuporka.backend.recipes

import com.prekogdevs.csuporka.backend.common.test.PostgresTestConfig
import com.prekogdevs.csuporka.backend.common.test.TestClockConfig
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.context.annotation.Import

/** Starts only this module on the shared test Postgres, with the real migrations. */
@SpringBootApplication
@Import(PostgresTestConfig::class, TestClockConfig::class)
class RecipesTestApplication
