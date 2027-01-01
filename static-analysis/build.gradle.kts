plugins {
    alias(libs.plugins.kotlinJvm)
}

// Checks the Kotlin code of every sibling build. It reads their files only, so it needs none of them
// to compile, and none of them knows about it.
val repository: File = rootDir.parentFile
val builds = listOf("backend", "contract", "mobile", "mutation-testing", "static-analysis")

val detekt = configurations.create("detekt")

dependencies {
    detekt(libs.detekt.cli)

    testImplementation(libs.kotlin.test)
    testImplementation(libs.konsist)
}

kotlin {
    compilerOptions {
        allWarningsAsErrors = true
    }
}

tasks.register<JavaExec>("detekt") {
    group = "verification"
    description = "Looks for likely bugs and overly complex code."
    val report = layout.buildDirectory.file("reports/detekt/index.html").get().asFile
    classpath = detekt
    mainClass = "dev.detekt.cli.Main"
    workingDir = repository
    args("--input", builds.joinToString(File.pathSeparator))
    args("--excludes", "**/build/**")
    args("--config", file("config/detekt.yml").path, "--build-upon-default-config")
    // Findings that were accepted when detekt came in. Only new ones are reported.
    args("--baseline", file("config/detekt-baseline.xml").path)
    if (providers.gradleProperty("detekt.updateBaseline").isPresent) args("--create-baseline")
    args("--base-path", repository.path)
    args("--report", "html:${report.path}")
    args("--parallel")
}

tasks.test {
    useJUnitPlatform()
    // The tests read these files themselves, so Gradle has to know about them to run again.
    builds.filter { it != "static-analysis" }.forEach { build ->
        val sources = fileTree(repository.resolve(build)) {
            include("**/*.kt")
            exclude("**/build/**")
        }
        inputs.files(sources)
            .withPropertyName("sources-$build")
            .withPathSensitivity(PathSensitivity.RELATIVE)
    }
    systemProperty("csuporka.repository", repository.path)
}

tasks.register("staticAnalysis") {
    group = "verification"
    description = "Runs detekt and the architecture tests."
    dependsOn("detekt", "test")
}
