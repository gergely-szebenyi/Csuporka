package com.prekogdevs.csuporka.mutation.filter;

import org.pitest.mutationtest.build.InterceptorParameters;
import org.pitest.mutationtest.build.MutationInterceptor;
import org.pitest.mutationtest.build.MutationInterceptorFactory;
import org.pitest.plugin.Feature;

/** Leaves out the bodies of Kotlin's {@code inline} functions. Their callers run a copy of their own. */
public final class InlineFilterFactory implements MutationInterceptorFactory {

    @Override
    public String description() {
        return "Leaves out the bodies of inline functions";
    }

    @Override
    public Feature provides() {
        return Feature.named("kotlin_inline").withOnByDefault(true).withDescription(description());
    }

    @Override
    public MutationInterceptor createInterceptor(InterceptorParameters parameters) {
        return new UnreachableCodeFilter(parameters.source(), InlineFunctions::of);
    }
}
