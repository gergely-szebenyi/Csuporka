package com.prekogdevs.csuporka.mutation.filter;

import org.objectweb.asm.tree.AnnotationNode;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;

/** Finds annotations in bytecode, whether or not they are kept at runtime. */
final class Annotations {

    private Annotations() {
    }

    static Optional<AnnotationNode> find(String descriptor, List<AnnotationNode> visible, List<AnnotationNode> invisible) {
        return Stream.of(visible, invisible)
                .filter(Objects::nonNull)
                .flatMap(List::stream)
                .filter(annotation -> annotation.desc.equals(descriptor))
                .findFirst();
    }
}
