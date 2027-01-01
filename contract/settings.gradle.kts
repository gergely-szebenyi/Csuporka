rootProject.name = "contract"

pluginManagement {
    repositories {
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositories {
        mavenCentral()
    }
    versionCatalogs {
        create("libs") {
            from(files("../gradle/libs.versions.toml"))
        }
    }
}

// PIT is part of the build only when `mutationReport` is asked for by its full name.
if (startParameter.taskNames.any { it.substringAfterLast(':') == "mutationReport" }) {
    includeBuild("../mutation-testing")
}
