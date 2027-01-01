package com.prekogdevs.csuporka.mutation

import org.gradle.api.GradleException
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.api.tasks.testing.Test
import org.gradle.kotlin.dsl.getByType
import org.gradle.kotlin.dsl.named
import org.gradle.kotlin.dsl.register
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

class ContractMutationPlugin : MutationPlugin(MutationTarget.CONTRACT)

class MobileMutationPlugin : MutationPlugin(MutationTarget.MOBILE)

/** Registers `mutationReport`, which runs PIT on the module's JVM tests. Nothing else depends on it. */
abstract class MutationPlugin internal constructor(private val mutation: MutationTarget) : Plugin<Project> {

    override fun apply(target: Project): Unit = with(target) {
        val kotlin = extensions.getByType<KotlinMultiplatformExtension>()
        val libs = extensions.getByType<VersionCatalogsExtension>().named("libs")
        val threadCount = parseThreads(providers.gradleProperty("mutation.threads").orNull)
        val minimum = parseMinScore(providers.gradleProperty("mutation.minScore").orNull)

        tasks.register<MutationReportTask>("mutationReport") {
            group = "verification"
            description = "Changes the code in small ways and reports which changes no test notices."
            doNotTrackState("Every run tests all mutants.")

            // Values, not providers: PIT needs the compiled classes, not a finished test run.
            val test = tasks.named<Test>(mutation.testTask).get()
            testRuntimeClasspath.from(test.classpath)
            testClassesDirs.from(test.testClassesDirs)
            jvmArgs.set(provider { test.allJvmArgs })
            javaLauncher.set(test.javaLauncher)
            mutatedClassesDirs.from(
                kotlin.targets.named(mutation.kotlinTarget).map { it.compilations.getByName("main").output.classesDirs },
            )
            sourceDirs.from(mutation.sourceSets.map { layout.projectDirectory.dir("src/$it/kotlin") })
            pitestClasspath.from(
                configurations.detachedConfiguration(
                    dependencies.create(libs.findLibrary("pitest-commandLine").get().get()),
                    dependencies.create(FILTERS),
                ),
            )
            classes.set(mutation.classes)
            excludedClasses.set(mutation.excludedClasses)
            excludedTests.set(mutation.excludedTests)
            threads.set(threadCount)
            minimum?.let { minScore.set(it) }
            reportDir.set(layout.buildDirectory.dir("reports/pitest"))
        }
    }

    private companion object {
        /** The `pitest-filters` module of this build. */
        const val FILTERS = "com.prekogdevs.csuporka.mutation:pitest-filters"
    }
}

/** The value of `mutation.threads`: a positive whole number, every processor when it is left out. */
internal fun parseThreads(raw: String?): Int {
    if (raw == null) return Runtime.getRuntime().availableProcessors()
    return raw.trim().toIntOrNull()?.takeIf { it > 0 }
        ?: throw GradleException("mutation.threads must be a positive whole number, got '$raw'.")
}

/** The value of `mutation.minScore`: a number from 0 to 100, no minimum when it is left out. */
internal fun parseMinScore(raw: String?): Double? {
    if (raw == null) return null
    return raw.trim().toDoubleOrNull()?.takeIf { it in 0.0..100.0 }
        ?: throw GradleException("mutation.minScore must be a number from 0 to 100, got '$raw'.")
}
