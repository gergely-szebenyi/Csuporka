import org.jetbrains.kotlin.gradle.dsl.JvmTarget

buildscript {
    if (gradle.startParameter.taskNames.any { it.substringAfterLast(':') == "mutationReport" }) {
        dependencies {
            classpath("com.prekogdevs.csuporka.mutation:plugin")
        }
    }
}

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.kotlinSerialization)
}

group = "com.prekogdevs.csuporka"

kotlin {
    explicitApi()

    jvm {
        compilerOptions {
            jvmTarget = JvmTarget.JVM_11
        }
    }
    iosArm64()
    iosSimulatorArm64()

    compilerOptions {
        allWarningsAsErrors = true
    }

    sourceSets {
        commonMain.dependencies {
            api(libs.kotlinx.serialization.json)
            api(libs.kotlinx.datetime)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
    }
}

// `./gradlew mutationReport`: changes the code in small ways and reports which changes no test notices.
// The plugin is in `../mutation-testing`, which is part of the build only when the task is asked for.
if (gradle.startParameter.taskNames.any { it.substringAfterLast(':') == "mutationReport" }) {
    apply(plugin = "csuporka.mutation.contract")
}
