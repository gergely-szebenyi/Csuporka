package com.prekogdevs.csuporka.mutation.filter;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.tree.ClassNode;
import org.pitest.bytecode.analysis.ClassTree;
import org.pitest.classinfo.ClassByteArraySource;
import org.pitest.mutationtest.build.InterceptorType;
import org.pitest.mutationtest.build.MutationInterceptor;
import org.pitest.mutationtest.engine.Location;
import org.pitest.mutationtest.engine.Mutater;
import org.pitest.mutationtest.engine.MutationDetails;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

/**
 * Drops the mutants of functions that no host test runs, and of everything declared inside them:
 * lambdas, local functions, and local or anonymous classes at any depth.
 */
final class UnreachableCodeFilter implements MutationInterceptor {

    private final ClassByteArraySource bytecode;
    private final Function<ClassNode, Set<Signature>> findUnreachable;
    private final Map<String, Set<Signature>> unreachable = new HashMap<>();

    private ClassNode current;

    /** @param findUnreachable finds the functions of a class that no host test runs. */
    UnreachableCodeFilter(ClassByteArraySource bytecode, Function<ClassNode, Set<Signature>> findUnreachable) {
        this.bytecode = bytecode;
        this.findUnreachable = findUnreachable;
    }

    @Override
    public InterceptorType type() {
        return InterceptorType.FILTER;
    }

    @Override
    public void begin(ClassTree tree) {
        current = tree.rawNode();
    }

    @Override
    public Collection<MutationDetails> intercept(Collection<MutationDetails> mutants, Mutater mutater) {
        return mutants.stream().filter(mutant -> isReachable(mutant.getId().getLocation())).toList();
    }

    @Override
    public void end() {
        current = null;
    }

    private boolean isReachable(Location location) {
        return !isUnreachable(current, new Signature(location.getMethodName(), location.getMethodDesc()));
    }

    private boolean isUnreachable(ClassNode owner, Signature method) {
        for (Signature function : unreachable.computeIfAbsent(owner.name, name -> findUnreachable.apply(owner))) {
            if (function.equals(method) || isDeclaredInside(function.name(), method.name())) return true;
        }
        return isInsideUnreachable(owner);
    }

    /**
     * Kotlin compiles a lambda or a local function of {@code outer} to a method named {@code outer$...}. In that
     * name, the '-' that a value class parameter adds to {@code outer} becomes '_'.
     */
    private static boolean isDeclaredInside(String outer, String method) {
        return method.startsWith(outer + "$") || method.startsWith(outer.replace('-', '_') + "$");
    }

    private boolean isInsideUnreachable(ClassNode local) {
        if (local.outerClass == null) return false;
        ClassNode outer = read(local.outerClass);
        if (outer == null) return false;
        if (local.outerMethod == null) return isInsideUnreachable(outer);
        return isUnreachable(outer, new Signature(local.outerMethod, local.outerMethodDesc));
    }

    private ClassNode read(String internalName) {
        return bytecode.getBytes(internalName.replace('/', '.')).map(bytes -> {
            ClassNode node = new ClassNode();
            new ClassReader(bytes).accept(node, ClassReader.SKIP_CODE);
            return node;
        }).orElse(null);
    }
}
