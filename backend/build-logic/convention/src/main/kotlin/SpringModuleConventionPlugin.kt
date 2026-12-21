import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies

/** A backend module: Spring Boot BOM, Kotlin support for Spring, and the shared `:common` module. */
class SpringModuleConventionPlugin : Plugin<Project> {

    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("csuporka.backend.kotlin.jvm")
            pluginManager.apply("org.jetbrains.kotlin.plugin.spring")
            pluginManager.apply("java-library")

            dependencies {
                "implementation"(platform(libs.library("spring-boot-dependencies")))

                "implementation"(libs.library("kotlin-reflect"))
                "implementation"(libs.library("jackson-module-kotlin"))
                "implementation"(libs.library("spring-boot-starter"))

                if (path != ":common") {
                    "implementation"(project(":common"))
                }
            }
        }
    }
}
