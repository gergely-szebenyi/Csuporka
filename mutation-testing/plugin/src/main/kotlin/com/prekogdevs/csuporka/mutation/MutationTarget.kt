package com.prekogdevs.csuporka.mutation

/**
 * What PIT does in one build.
 *
 * @property kotlinTarget the Kotlin target whose classes are mutated.
 * @property testTask the test task whose classpath, tests and JVM arguments PIT uses.
 * @property sourceSets the source sets the report shows lines from.
 * @property classes the classes to mutate and the tests to run, as a PIT glob.
 * @property excludedClasses classes to leave alone, as PIT globs.
 * @property excludedTests tests that [testTask] skips too, as PIT globs.
 */
internal class MutationTarget(
    val kotlinTarget: String,
    val testTask: String,
    val sourceSets: List<String>,
    val classes: String,
    excludedClasses: List<String> = emptyList(),
    val excludedTests: List<String> = emptyList(),
) {
    val excludedClasses: List<String> = GENERATED_CLASSES + excludedClasses

    companion object {
        /** Made by the Kotlin compiler. */
        private val GENERATED_CLASSES = listOf("*\$WhenMappings", "*\$\$inlined\$*", "*\$\$serializer")

        val CONTRACT = MutationTarget(
            kotlinTarget = "jvm",
            testTask = "jvmTest",
            sourceSets = listOf("commonMain"),
            classes = "com.prekogdevs.csuporka.contract.*",
        )

        /** Leaves out the same code as `coverageReport` in `mobile/shared/build.gradle.kts`. */
        val MOBILE = MutationTarget(
            kotlinTarget = "android",
            testTask = "testAndroidHostTest",
            sourceSets = listOf("commonMain", "androidMain"),
            classes = "com.prekogdevs.csuporka.mobile.*",
            excludedClasses = listOf(
                "*ComposableSingletons*",
                "*ScreenKt", "*ScreenKt$*", "*SheetKt", "*SheetKt$*", "*NavigationKt", "*NavigationKt$*",
                "*PreviewsKt", "*PreviewsKt$*",
                "com.prekogdevs.csuporka.mobile.designsystem.*",
                "*_androidKt", "*_androidKt$*", "*.Android*", "*ModuleKt", "*ModuleKt$*", "*.BuildEnvironmentKt",
                "com.prekogdevs.csuporka.mobile.resources.*",
            ),
            excludedTests = listOf("*UiTest", "*ResourceTest"),
        )
    }
}
