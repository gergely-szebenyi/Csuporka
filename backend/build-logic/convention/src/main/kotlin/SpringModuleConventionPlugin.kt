import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies

/**
 * A backend module: Spring Boot BOM, Kotlin support for Spring, the shared `:common` module, and the
 * test setup (Spring Boot test starter, AssertK, and `:common`'s test fixtures).
 */
class SpringModuleConventionPlugin : Plugin<Project> {

    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("csuporka.backend.kotlin.jvm")
            pluginManager.apply("org.jetbrains.kotlin.plugin.spring")
            pluginManager.apply("java-library")

            val springBootBom = dependencies.platform(libs.library("spring-boot-dependencies"))

            dependencies {
                "implementation"(springBootBom)

                "implementation"(libs.library("kotlin-reflect"))
                "implementation"(libs.library("jackson-module-kotlin"))
                "implementation"(libs.library("spring-boot-starter"))

                "testImplementation"(springBootBom)
                "testImplementation"(libs.library("spring-boot-starter-test"))
                "testImplementation"(libs.library("assertk"))
                "testRuntimeOnly"(libs.library("junit-platform-launcher"))

                if (path != ":common") {
                    "implementation"(project(":common"))
                    "testImplementation"(testFixtures(project(":common")))
                }
            }

            pluginManager.withPlugin("java-test-fixtures") {
                dependencies {
                    "testFixturesApi"(springBootBom)
                    "testFixturesImplementation"(libs.library("spring-boot-starter-test"))
                }
            }
        }
    }
}
