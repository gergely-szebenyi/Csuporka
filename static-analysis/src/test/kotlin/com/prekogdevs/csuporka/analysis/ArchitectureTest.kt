package com.prekogdevs.csuporka.analysis

import com.lemonappdev.konsist.api.Konsist
import com.lemonappdev.konsist.api.declaration.KoFileDeclaration
import com.lemonappdev.konsist.api.verify.assertFalse
import java.io.File
import kotlin.test.Test

/** The rules of the `AGENTS.md` files that show in a file's imports. */
class ArchitectureTest {
    @Test
    fun `backend domain code knows neither Spring nor the database`() {
        files("backend", "/src/main/")
            .filter { it.isInPackage("domain") }
            .assertNoImportOf("org.springframework.", "jakarta.persistence.")
    }

    @Test
    fun `mobile domain code knows neither the network, dependency injection nor the UI`() {
        files("mobile", "/src/commonMain/")
            .filter { it.isInPackage("domain") }
            .assertNoImportOf(
                "io.ktor.",
                "org.koin.",
                "androidx.",
                "org.jetbrains.compose.",
                except = COMPOSE_RESOURCES,
            )
    }

    @Test
    fun `tests use hand-written fakes instead of a mocking library`() {
        listOf("backend", "contract", "mobile", "mutation-testing")
            .flatMap { files(it, "/src/") }
            .assertNoImportOf("org.mockito.", "io.mockk.")
    }

    /** The Kotlin files of [build] below [sourceSet]. Fails when there are none: then a path here is out of date. */
    private fun files(build: String, sourceSet: String): List<KoFileDeclaration> =
        Konsist
            .scopeFromExternalDirectory(File(repository, build).path)
            .files
            .filter { sourceSet in it.path && "/build/" !in it.path }
            .also { check(it.isNotEmpty()) { "No Kotlin files in $build below $sourceSet" } }

    private fun KoFileDeclaration.isInPackage(segment: String): Boolean =
        packagee?.name.orEmpty().split('.').contains(segment)

    private fun List<KoFileDeclaration>.assertNoImportOf(vararg prefixes: String, except: String? = null) {
        check(isNotEmpty()) { "No files to check" }
        assertFalse { file ->
            file.imports.any { import ->
                // Konsist names `io.mockk.*` just `io.mockk`.
                val name = "${import.name}."
                prefixes.any { name.startsWith(it) } && (except == null || !name.startsWith(except))
            }
        }
    }

    private companion object {
        val repository: String = System.getProperty("csuporka.repository")

        /** The Hungarian labels of the categories and units are string resources, reached from the domain enums. */
        const val COMPOSE_RESOURCES = "org.jetbrains.compose.resources."
    }
}
