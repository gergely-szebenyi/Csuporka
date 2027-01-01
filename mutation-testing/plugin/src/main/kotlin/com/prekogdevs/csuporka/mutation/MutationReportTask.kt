package com.prekogdevs.csuporka.mutation

import javax.inject.Inject
import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.provider.ListProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.Classpath
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.Internal
import org.gradle.api.tasks.Nested
import org.gradle.api.tasks.Optional
import org.gradle.api.tasks.TaskAction
import org.gradle.jvm.toolchain.JavaLauncher
import org.gradle.process.ExecOperations

/** Runs PIT's command line tool, prints the scores and checks the optional [minScore]. */
abstract class MutationReportTask : DefaultTask() {

    @get:Inject
    abstract val execOperations: ExecOperations

    @get:Classpath
    abstract val pitestClasspath: ConfigurableFileCollection

    @get:Classpath
    abstract val testRuntimeClasspath: ConfigurableFileCollection

    @get:Classpath
    abstract val testClassesDirs: ConfigurableFileCollection

    @get:Classpath
    abstract val mutatedClassesDirs: ConfigurableFileCollection

    @get:Internal
    abstract val sourceDirs: ConfigurableFileCollection

    @get:Input
    abstract val jvmArgs: ListProperty<String>

    @get:Nested
    abstract val javaLauncher: Property<JavaLauncher>

    @get:Input
    abstract val classes: Property<String>

    @get:Input
    abstract val excludedClasses: ListProperty<String>

    @get:Input
    abstract val excludedTests: ListProperty<String>

    @get:Input
    abstract val threads: Property<Int>

    @get:Input
    @get:Optional
    abstract val minScore: Property<Double>

    @get:Internal
    abstract val reportDir: DirectoryProperty

    @TaskAction
    fun run() {
        val report = reportDir.get().asFile
        report.deleteRecursively()
        val java = javaLauncher.get().executablePath.asFile.path

        execOperations.javaexec {
            executable = java
            classpath = pitestClasspath
            mainClass.set("org.pitest.mutationtest.commandline.MutationCoverageReport")
            args(pitArguments(java))
        }

        val counts = report.resolve("mutations.xml").takeIf { it.isFile }?.let(::readMutationCounts)
        if (counts == null || counts.total == 0) throw GradleException("PIT found nothing to change.")
        logger.lifecycle("Mutation testing: ${counts.describe()}")
        logger.lifecycle("HTML: ${report.resolve("index.html")}")

        val minimum = minScore.orNull ?: return
        if (counts.score < minimum) {
            throw GradleException("Mutation score ${formatPercent(counts.score)} is below mutation.minScore=$minimum")
        }
    }

    private fun pitArguments(java: String): List<String> = buildList {
        // The tests may load the main classes from a jar; PIT changes the class directories, so they go first.
        val classPathFile = temporaryDir.resolve("classpath.txt")
        classPathFile.writeText(
            (mutatedClassesDirs.files + testClassesDirs.files + testRuntimeClasspath.files)
                .filter { it.exists() }.joinToString("\n") { it.path },
        )
        add("--reportDir=${reportDir.get().asFile.path}")
        add("--targetClasses=${classes.get()}")
        add("--targetTests=${classes.get()}")
        if (excludedTests.get().isNotEmpty()) add("--excludedTestClasses=${excludedTests.get().joinToString(",")}")
        add("--sourceDirs=${sourceDirs.files.filter { it.isDirectory }.joinToString(",") { it.path }}")
        add("--mutableCodePaths=${mutatedClassesDirs.files.joinToString(",") { it.path }}")
        add("--classPathFile=${classPathFile.path}")
        add("--includeLaunchClasspath=false")
        add("--useClasspathJar=true")
        add("--mutators=DEFAULTS")
        add("--excludedClasses=${excludedClasses.get().joinToString(",")}")
        // Made by the Kotlin compiler for data classes, and its null checks.
        add("--excludedMethods=equals,hashCode,toString,copy,copy\$default,component*")
        add("--avoidCallsTo=kotlin.jvm.internal,kotlin.ResultKt")
        add("--threads=${threads.get()}")
        add("--failWhenNoMutations=false")
        add("--outputFormats=HTML,XML")
        add("--timestampedReports=false")
        add("--inputEncoding=UTF-8")
        add("--outputEncoding=UTF-8")
        add("--jvmPath=$java")
        if (jvmArgs.get().isNotEmpty()) add("--jvmArgs=${jvmArgs.get().joinToString(",")}")
    }
}
