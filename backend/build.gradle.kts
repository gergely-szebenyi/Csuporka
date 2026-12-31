plugins {
    alias(libs.plugins.kotlinJvm) apply false
    alias(libs.plugins.kotlinSpring) apply false
    alias(libs.plugins.kotlinJpa) apply false
    alias(libs.plugins.springBoot) apply false
    alias(libs.plugins.kover) apply false
    id("csuporka.backend.coverage")
}

allprojects {
    group = "com.prekogdevs"
    version = "0.0.1-SNAPSHOT"
}
