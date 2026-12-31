import kotlinx.kover.gradle.plugin.dsl.KoverProjectExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.tasks.Exec
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.register

/**
 * `./gradlew coverageReport`: runs every module's tests and writes one merged coverage report.
 * `./gradlew coverageDiff`: the same for only the lines that differ from `origin/main`, committed or not.
 * Applied to the root project. Kover slows the tests down, so a build has it only when one of the
 * tasks is asked for by its full name; in any other build this plugin does nothing.
 */
class CoverageConventionPlugin : Plugin<Project> {

    override fun apply(target: Project) {
        with(target) {
            val requested = gradle.startParameter.taskNames.any { it.substringAfterLast(':') in setOf(REPORT, DIFF) }
            if (!requested) return

            pluginManager.apply(KOVER)
            subprojects.forEach { module ->
                module.pluginManager.apply(KOVER)
                // Test fixtures are test code.
                module.extensions.configure<KoverProjectExtension> {
                    currentProject.sources.excludedSourceSets.add("testFixtures")
                }
                dependencies { "kover"(module) }
            }

            extensions.configure<KoverProjectExtension> {
                reports.filters.excludes {
                    // Wiring without logic.
                    annotatedBy(
                        "org.springframework.context.annotation.Configuration",
                        "org.springframework.boot.context.properties.ConfigurationProperties",
                        "org.springframework.boot.autoconfigure.SpringBootApplication",
                    )
                    classes("*ApplicationKt")
                }
            }

            tasks.register(REPORT) {
                group = "verification"
                description = "Runs the tests of every module and writes a merged coverage report."
                dependsOn("koverHtmlReport", "koverLog")
            }

            // Git names the changed files from the repository root, so diff-cover runs there.
            val repository = rootDir.parentFile
            tasks.register<Exec>(DIFF) {
                group = "verification"
                description = "Shows which lines changed since origin/main no test runs. Needs uv."
                dependsOn("koverXmlReport")
                workingDir = repository
                commandLine(
                    "uvx", "--exclude-newer", libs.version("diffCoverExcludeNewer"),
                    "diff-cover==${libs.version("diffCover")}",
                    layout.buildDirectory.file("reports/kover/report.xml").get().asFile.path,
                    "--compare-branch=origin/main", "--include-untracked", "--src-roots",
                )
                args(subprojects.map { it.file("src/main/kotlin").relativeTo(repository).path })
            }
        }
    }

    private companion object {
        const val REPORT = "coverageReport"
        const val DIFF = "coverageDiff"
        const val KOVER = "org.jetbrains.kotlinx.kover"
    }
}
