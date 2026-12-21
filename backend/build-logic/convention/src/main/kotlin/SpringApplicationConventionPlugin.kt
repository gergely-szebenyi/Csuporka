import org.gradle.api.Plugin
import org.gradle.api.Project

/** The runnable application: a backend module with the Spring Boot plugin. Used by `:app` only. */
class SpringApplicationConventionPlugin : Plugin<Project> {

    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("csuporka.backend.spring.module")
            pluginManager.apply("org.springframework.boot")
        }
    }
}
