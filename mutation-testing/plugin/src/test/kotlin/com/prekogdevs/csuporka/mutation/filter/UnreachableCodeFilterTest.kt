package com.prekogdevs.csuporka.mutation.filter

import org.objectweb.asm.ClassReader
import org.objectweb.asm.tree.AnnotationNode
import org.objectweb.asm.tree.ClassNode
import org.objectweb.asm.tree.InvokeDynamicInsnNode
import org.objectweb.asm.tree.LdcInsnNode
import org.objectweb.asm.tree.MethodNode
import org.pitest.bytecode.analysis.ClassTree
import org.pitest.classinfo.ClassByteArraySource
import org.pitest.classinfo.ClassName
import org.pitest.mutationtest.engine.Location
import org.pitest.mutationtest.engine.MutationDetails
import org.pitest.mutationtest.engine.MutationIdentifier
import java.io.File
import java.util.Optional
import java.util.function.Function
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

/** Runs the filters on the compiled code of the `fixture` package. */
class UnreachableCodeFilterTest {

    private val bytecode = ClassByteArraySource { name ->
        Optional.ofNullable(javaClass.classLoader.getResourceAsStream(name.replace('.', '/') + ".class")?.readBytes())
    }

    @Test
    fun composeFilter_keepsOnlyCodeOutsideComposablesAndModifiers() {
        val kept = keptMarks("ComposeFixtureKt", "Plain") { ComposeFilterFactory.uiFunctions(it) }

        assertEquals(
            setOf(
                "overload of composable",
                "longer name",
                "takes a modifier",
                "suspend lambda in plain function",
                "lambda in plain function",
            ),
            kept,
        )
    }

    @Test
    fun inlineFilter_keepsOnlyCodeOutsideInlineFunctions() {
        val kept = keptMarks("InlineFixtureKt", "Tools") { InlineFunctions.of(it) }

        assertEquals(setOf("overload of inline", "plain member"), kept)
    }

    @Test
    fun fixtures_haveEveryMarkWithoutAFilter() {
        assertEquals(14, keptMarks("ComposeFixtureKt", "Plain") { emptySet() }.size)
        assertEquals(7, keptMarks("InlineFixtureKt", "Tools") { emptySet() }.size)
    }

    @Test
    fun filter_keepsALocalClassWhoseOuterClassIsMissing() {
        val node = ClassNode().apply {
            name = "a/Gone\$1"
            outerClass = "a/Gone"
            outerMethod = "load"
            outerMethodDesc = "()V"
        }

        assertTrue(isKept(node, MethodNode(0, "run", "()V", null, null)) { emptySet() })
    }

    @Test
    fun inlineFunctions_areEmptyWithoutKotlinMetadata() {
        assertEquals(emptySet(), InlineFunctions.of(ClassNode().apply { name = "a/Java" }))
    }

    @Test
    fun inlineFunctions_failWithTheClassNameOnUnreadableMetadata() {
        val metadata = AnnotationNode("Lkotlin/Metadata;").apply { values = listOf("k", 99, "mv", listOf(2, 3, 0)) }
        val node = ClassNode().apply {
            name = "a/Broken"
            visibleAnnotations = listOf(metadata)
        }

        val error = assertFailsWith<IllegalStateException> { InlineFunctions.of(node) }

        assertContains(error.message.orEmpty(), "a/Broken")
    }

    @Test
    fun factories_areOnByDefaultUnderTheirOwnNames() {
        val features = listOf(ComposeFilterFactory(), InlineFilterFactory()).map { it.provides() }

        assertTrue(features.all { it.isOnByDefault })
        assertEquals(2, features.map { it.name() }.toSet().size)
    }

    /** The marks left in the fixture [classes] and the classes declared inside them, up to their first parameter. */
    private fun keptMarks(vararg classes: String, unreachable: (ClassNode) -> Set<Signature>): Set<String> {
        val folder = File(javaClass.getResource("fixture/ComposeFixtureKt.class")!!.toURI()).parentFile
        return folder.listFiles().orEmpty()
            .filter { file -> classes.any { file.name.startsWith("$it.") || file.name.startsWith("$it$") } }
            .map { file -> ClassNode().also { ClassReader(file.readBytes()).accept(it, 0) } }
            .flatMap { node -> node.methods.filter { isKept(node, it, unreachable) }.flatMap(::marks) }
            .toSet()
    }

    private fun marks(method: MethodNode): List<String> = method.instructions.flatMap { instruction ->
        when (instruction) {
            is LdcInsnNode -> listOf(instruction.cst)
            is InvokeDynamicInsnNode -> instruction.bsmArgs.toList()
            else -> emptyList()
        }
    }.filterIsInstance<String>().filter { it.startsWith("#") }.map { it.drop(1).substringBefore('\u0001').trim() }

    private fun isKept(node: ClassNode, method: MethodNode, unreachable: (ClassNode) -> Set<Signature>): Boolean {
        val location = Location.location(ClassName.fromString(node.name), method.name, method.desc)
        val mutant = MutationDetails(MutationIdentifier(location, 0, "mutator"), "File.kt", "description", 1, 0)
        val filter = UnreachableCodeFilter(bytecode, Function(unreachable))
        filter.begin(ClassTree(node))
        return filter.intercept(listOf(mutant), null).isNotEmpty().also { filter.end() }
    }
}
