import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.jetbrains.kotlin.gradle.dsl.KotlinJvmProjectExtension

/** Kotlin on the JVM with the backend's toolchain and compiler strictness. */
class KotlinJvmConventionPlugin : Plugin<Project> {

    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("org.jetbrains.kotlin.jvm")

            extensions.configure<KotlinJvmProjectExtension> {
                jvmToolchain(libs.version("backendJava").toInt())
                compilerOptions {
                    allWarningsAsErrors.set(true)
                    freeCompilerArgs.add("-Xjsr305=strict")
                }
            }
        }
    }
}
