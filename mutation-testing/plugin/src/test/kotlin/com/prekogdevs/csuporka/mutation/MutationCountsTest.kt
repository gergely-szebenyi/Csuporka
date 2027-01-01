package com.prekogdevs.csuporka.mutation

import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import org.gradle.api.GradleException

class MutationCountsTest {

    @Test
    fun `counts the statuses as PIT does`() {
        val statuses = listOf(
            "KILLED", "TIMED_OUT", "MEMORY_ERROR", "RUN_ERROR", "NON_VIABLE", "SURVIVED", "NO_COVERAGE", "NO_COVERAGE",
        )
        val xml = File.createTempFile("mutations", ".xml").apply {
            deleteOnExit()
            writeText(statuses.joinToString("", "<mutations>", "</mutations>") { "<mutation status='$it'/>" })
        }

        assertEquals(
            "mutation score 62.5%, test strength 83.3% (5 killed, 1 survived, 2 no coverage, 8 total)",
            readMutationCounts(xml).describe(),
        )
    }

    @Test
    fun `has no test strength when no test reaches a mutant`() {
        assertEquals(
            "mutation score 0.0%, test strength n/a (0 killed, 0 survived, 3 no coverage, 3 total)",
            MutationCounts(total = 3, detected = 0, noCoverage = 3).describe(),
        )
    }

    @Test
    fun `threads must be a positive whole number`() {
        assertEquals(2, parseThreads("2"))
        assertEquals(Runtime.getRuntime().availableProcessors(), parseThreads(null))
        listOf("0", "-1", "abc", "").forEach { assertFailsWith<GradleException> { parseThreads(it) } }
    }

    @Test
    fun `the minimum score is a number from 0 to 100`() {
        assertEquals(0.0, parseMinScore("0"))
        assertEquals(60.5, parseMinScore("60.5"))
        assertEquals(100.0, parseMinScore("100"))
        assertNull(parseMinScore(null))
        listOf("-0.1", "100.1", "NaN", "abc", "").forEach { assertFailsWith<GradleException> { parseMinScore(it) } }
    }
}
