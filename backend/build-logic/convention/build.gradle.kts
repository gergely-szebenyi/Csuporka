plugins {
    `kotlin-dsl`
}

dependencies {
    compileOnly(libs.kotlin.gradle.plugin)
    compileOnly(libs.kotlin.allopen)
    compileOnly(libs.kotlin.noarg)
    compileOnly(libs.spring.boot.gradle.plugin)
    compileOnly(libs.kover.gradle.plugin)
}

kotlin {
    jvmToolchain(libs.versions.backendJava.get().toInt())
}

gradlePlugin {
    plugins {
        register("kotlinJvm") {
            id = "csuporka.backend.kotlin.jvm"
            implementationClass = "KotlinJvmConventionPlugin"
        }
        register("springModule") {
            id = "csuporka.backend.spring.module"
            implementationClass = "SpringModuleConventionPlugin"
        }
        register("springJpa") {
            id = "csuporka.backend.spring.jpa"
            implementationClass = "SpringJpaConventionPlugin"
        }
        register("springApplication") {
            id = "csuporka.backend.spring.application"
            implementationClass = "SpringApplicationConventionPlugin"
        }
        register("coverage") {
            id = "csuporka.backend.coverage"
            implementationClass = "CoverageConventionPlugin"
        }
    }
}
