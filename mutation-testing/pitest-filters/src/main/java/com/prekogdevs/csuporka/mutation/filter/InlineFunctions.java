package com.prekogdevs.csuporka.mutation.filter;

import kotlin.Metadata;
import kotlin.metadata.Attributes;
import kotlin.metadata.KmFunction;
import kotlin.metadata.jvm.JvmExtensionsKt;
import kotlin.metadata.jvm.JvmMetadataUtil;
import kotlin.metadata.jvm.KotlinClassMetadata;
import org.objectweb.asm.tree.AnnotationNode;
import org.objectweb.asm.tree.ClassNode;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/** Finds {@code inline} functions. Only the Kotlin metadata of a class tells which ones are. */
final class InlineFunctions {

    private InlineFunctions() {
    }

    /** Fails when the metadata can't be read: no result would quietly bring the mutants back. */
    static Set<Signature> of(ClassNode node) {
        return Annotations.find("Lkotlin/Metadata;", node.visibleAnnotations, node.invisibleAnnotations)
                .map(annotation -> functions(node, annotation))
                .orElse(List.of())
                .stream()
                .filter(Attributes::isInline)
                .map(JvmExtensionsKt::getSignature)
                .filter(Objects::nonNull)
                .map(signature -> new Signature(signature.getName(), signature.getDescriptor()))
                .collect(Collectors.toSet());
    }

    private static List<KmFunction> functions(ClassNode node, AnnotationNode annotation) {
        KotlinClassMetadata metadata;
        try {
            metadata = KotlinClassMetadata.readLenient(toMetadata(annotation));
        } catch (RuntimeException e) {
            throw new IllegalStateException("Can't read the Kotlin metadata of " + node.name, e);
        }
        if (metadata instanceof KotlinClassMetadata.Class type) return type.getKmClass().getFunctions();
        if (metadata instanceof KotlinClassMetadata.FileFacade file) return file.getKmPackage().getFunctions();
        if (metadata instanceof KotlinClassMetadata.MultiFileClassPart part) return part.getKmPackage().getFunctions();
        if (metadata instanceof KotlinClassMetadata.Unknown) {
            throw new IllegalStateException("Unknown kind of Kotlin metadata in " + node.name);
        }
        return List.of();
    }

    private static Metadata toMetadata(AnnotationNode annotation) {
        Map<String, Object> values = new HashMap<>();
        for (int i = 0; i < annotation.values.size(); i += 2) {
            values.put((String) annotation.values.get(i), annotation.values.get(i + 1));
        }
        List<?> version = (List<?>) values.getOrDefault("mv", List.of());
        return JvmMetadataUtil.Metadata(
                (Integer) values.get("k"),
                version.stream().mapToInt(part -> (Integer) part).toArray(),
                strings(values.get("d1")),
                strings(values.get("d2")),
                (String) values.get("xs"),
                (String) values.get("pn"),
                (Integer) values.get("xi")
        );
    }

    private static String[] strings(Object value) {
        return value == null ? null : ((List<?>) value).toArray(String[]::new);
    }
}
