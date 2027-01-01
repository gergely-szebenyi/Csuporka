package com.prekogdevs.csuporka.mutation

import java.io.File
import java.util.Locale
import javax.xml.parsers.DocumentBuilderFactory
import org.w3c.dom.Element

/** The statuses PIT itself counts as detected, so the summary matches its HTML report. */
private val DETECTED_STATUSES = setOf("KILLED", "TIMED_OUT", "MEMORY_ERROR", "RUN_ERROR", "NON_VIABLE")

/** How many mutants a run made, how many the tests [detected], and how many no test reached. */
internal data class MutationCounts(val total: Int, val detected: Int, val noCoverage: Int) {
    private val covered: Int get() = total - noCoverage
    private val survived: Int get() = covered - detected

    /** The percent of all mutants the tests detected. */
    val score: Double get() = detected * 100.0 / total

    /** The percent of the mutants a test reached that the tests detected, `null` when none was reached. */
    val strength: Double? get() = if (covered == 0) null else detected * 100.0 / covered

    fun describe(): String =
        "mutation score ${formatPercent(score)}, test strength ${formatPercent(strength)} " +
            "($detected killed, $survived survived, $noCoverage no coverage, $total total)"
}

/** Counts the mutants in PIT's `mutations.xml` by their status. */
internal fun readMutationCounts(xml: File): MutationCounts {
    val mutations = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(xml)
        .getElementsByTagName("mutation")
    val statuses = (0 until mutations.length).map { (mutations.item(it) as Element).getAttribute("status") }
    return MutationCounts(
        total = statuses.size,
        detected = statuses.count { it in DETECTED_STATUSES },
        noCoverage = statuses.count { it == "NO_COVERAGE" },
    )
}

internal fun formatPercent(value: Double?): String =
    if (value == null) "n/a" else String.format(Locale.ROOT, "%.1f%%", value)
