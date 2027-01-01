package com.prekogdevs.csuporka.mutation.filter;

import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodNode;
import org.pitest.mutationtest.build.InterceptorParameters;
import org.pitest.mutationtest.build.MutationInterceptor;
import org.pitest.mutationtest.build.MutationInterceptorFactory;
import org.pitest.plugin.Feature;

import java.util.Set;
import java.util.stream.Collectors;

/** Leaves out Compose UI code: composables and functions that build a {@code Modifier}. Only UI tests run them. */
public final class ComposeFilterFactory implements MutationInterceptorFactory {

    @Override
    public String description() {
        return "Leaves out Compose UI code";
    }

    @Override
    public Feature provides() {
        return Feature.named("compose_ui").withOnByDefault(true).withDescription(description());
    }

    @Override
    public MutationInterceptor createInterceptor(InterceptorParameters parameters) {
        return new UnreachableCodeFilter(parameters.source(), ComposeFilterFactory::uiFunctions);
    }

    static Set<Signature> uiFunctions(ClassNode node) {
        return node.methods.stream()
                .filter(method -> isComposable(method) || method.desc.endsWith(")Landroidx/compose/ui/Modifier;"))
                .map(method -> new Signature(method.name, method.desc))
                .collect(Collectors.toSet());
    }

    private static boolean isComposable(MethodNode method) {
        return Annotations.find(
                "Landroidx/compose/runtime/Composable;", method.visibleAnnotations, method.invisibleAnnotations
        ).isPresent();
    }
}
