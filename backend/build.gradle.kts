plugins {
    alias(libs.plugins.kotlinJvm) apply false
    alias(libs.plugins.kotlinSpring) apply false
    alias(libs.plugins.kotlinJpa) apply false
    alias(libs.plugins.springBoot) apply false
}

allprojects {
    group = "com.prekogdevs"
    version = "0.0.1-SNAPSHOT"
}
