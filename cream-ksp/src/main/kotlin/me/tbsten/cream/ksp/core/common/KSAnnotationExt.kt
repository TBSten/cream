package me.tbsten.cream.ksp.core.common

import com.google.devtools.ksp.processing.KSPLogger
import com.google.devtools.ksp.symbol.KSAnnotated
import com.google.devtools.ksp.symbol.KSAnnotation
import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.KSDeclaration
import com.google.devtools.ksp.symbol.KSType
import me.tbsten.cream.KDoc
import me.tbsten.cream.ksp.util.ksp.getArgument
import kotlin.reflect.KClass

/**
 * Annotations on this symbol whose type resolves to [annotationClass]. Keeps every
 * occurrence, so `@Repeatable` annotations are all returned.
 */
internal fun KSAnnotated.annotationsOf(annotationClass: KClass<*>): Sequence<KSAnnotation> =
    annotations.filter {
        it.annotationType
            .resolve()
            .declaration.fullName == annotationClass.qualifiedName
    }

/**
 * Flatten a `List<KClass<*>>` annotation argument (e.g. `targets` / `sources`) across
 * all of these annotations into the referenced [KSType]s.
 */
internal fun Sequence<KSAnnotation>.classListArgument(name: String): Sequence<KSType> =
    flatMap { annotation ->
        annotation.arguments
            .filter { it.name?.asString() == name }
            .map { it.value }
            .filterIsInstance<List<KSType>>()
            .flatten()
    }

/**
 * Resolve a `List<KClass<*>>` annotation argument (e.g. `targets` / `sources`) to a list of
 * [KSClassDeclaration]s, reporting a clean positioned `COMPILATION_ERROR` and returning `null` when
 * any entry cannot be resolved to a class. On `null` the caller MUST skip the whole declaration
 * (e.g. `?: return@forEach`) so no partial file is emitted.
 *
 * Each diagnostic is anchored at [anchorDeclaration] (the annotated source/target) and its context
 * reads "Specified in @<annotation>.<argument> of <declaration>", matching the per-entry message
 * used by [resolveClassDeclarationOrReport].
 */
context(logger: KSPLogger)
internal fun Sequence<KSAnnotation>.resolveClassListOrReport(
    argumentName: String,
    annotationSimpleName: String,
    anchorDeclaration: KSDeclaration,
): List<KSClassDeclaration>? {
    val resolved =
        classListArgument(argumentName)
            .map { it.declaration }
            .map { declaration ->
                declaration.resolveClassDeclarationOrReport(
                    annotationName = annotationSimpleName,
                    logger = logger,
                    context = "Specified in @$annotationSimpleName.$argumentName of ${anchorDeclaration.fullName}",
                    ksNode = anchorDeclaration,
                )
            }.toList()
    return if (resolved.any { it == null }) null else resolved.filterNotNull()
}

/**
 * Extract the `properties` argument (a list of `@...Map(source =, target =)` instances)
 * into [PropertyMapping]s. Entries missing either end are skipped;
 * returns empty when the argument is absent.
 */
internal fun KSAnnotation.extractPropertyMappings(): List<PropertyMapping> {
    val properties =
        getArgument<List<*>>("properties")
            ?: return emptyList()
    return properties.mapNotNull { mapping ->
        val mapAnnotation = mapping as? KSAnnotation ?: return@mapNotNull null
        val sourceProperty = mapAnnotation.getArgument<String>("source")
        val targetProperty = mapAnnotation.getArgument<String>("target")
        if (sourceProperty != null && targetProperty != null) {
            PropertyMapping(
                sourceProperty = sourceProperty,
                targetProperty = targetProperty,
            )
        } else {
            null
        }
    }
}

/**
 * Extract the `excludes` argument (`@CopyMapping` / `@CombineMapping`): generated (target-side)
 * parameter names whose auto-copy default is dropped. Returns empty when the argument is absent.
 */
internal fun KSAnnotation.extractExcludes(): List<String> =
    getArgument<List<*>>("excludes")
        ?.filterIsInstance<String>()
        ?: emptyList()

/**
 * Extract `kdoc` argument (a [me.tbsten.cream.KDoc] annotation instance) into a
 * [KDocArgument]. Returns empty when the argument is absent or empty.
 */
internal fun KSAnnotation.extractKDoc(): KDocArgument {
    val kdocAnnotation =
        getArgument<KSAnnotation>("kdoc")
            ?: return KDocArgument(
                description = "",
                examples = emptyList(),
            )
    val description = kdocAnnotation.getArgument(KDoc::description) ?: ""
    val examples =
        kdocAnnotation
            .getArgument(KDoc::examples)
            ?.filterIsInstance<String>()
            ?: emptyList()
    return KDocArgument(
        description = description,
        examples = examples,
    )
}
