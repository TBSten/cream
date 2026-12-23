package me.tbsten.cream.ksp.feature.parentOptional.scenario

import com.squareup.kotlinpoet.AnnotationSpec
import com.squareup.kotlinpoet.FunSpec
import com.squareup.kotlinpoet.ParameterSpec
import com.squareup.kotlinpoet.PropertySpec
import com.squareup.kotlinpoet.STRING
import com.squareup.kotlinpoet.TypeSpec
import me.tbsten.cream.ksp.testing.generator.Generator
import me.tbsten.cream.ksp.testing.poet.SnapshotScenario
import me.tbsten.cream.ksp.testing.poet.classNameOf
import me.tbsten.cream.ksp.testing.poet.labels
import me.tbsten.cream.ksp.testing.poet.snapshotScenarios

private fun deprecated(
    message: String,
    level: DeprecationLevel? = null,
): AnnotationSpec =
    AnnotationSpec
        .builder(Deprecated::class)
        .addMember(
            format = "%S",
            message,
        ).apply {
            if (level != null) {
                addMember(
                    format = "level = %T.%L",
                    DeprecationLevel::class,
                    level.name,
                )
            }
        }.build()

/** A child whose `@ParentOptional` constructor `val` also carries [propertyDeprecation]. */
private fun childWithDeprecatedProp(
    name: String,
    propName: String,
    propertyDeprecation: AnnotationSpec? = null,
    classDeprecation: AnnotationSpec? = null,
): TypeSpec =
    TypeSpec
        .classBuilder(name)
        .addAnnotations(listOfNotNull(classDeprecation))
        .addSuperinterface(classNameOf("Source"))
        .primaryConstructor(
            FunSpec
                .constructorBuilder()
                .addParameter(
                    ParameterSpec
                        .builder(
                            name = propName,
                            type = STRING,
                        ).addAnnotations(
                            listOfNotNull(
                                parentOptional(),
                                propertyDeprecation,
                            ),
                        ).build(),
                ).build(),
        ).addProperty(
            PropertySpec
                .builder(
                    name = propName,
                    type = STRING,
                ).initializer(propName)
                .build(),
        ).build()

private fun deprecatedScenario(vararg children: TypeSpec): SnapshotScenario =
    SnapshotScenario(
        sealedInterfaceParent(
            name = "Source",
            children =
                children.asList() +
                    objectChild(
                        name = "Empty",
                        parent = classNameOf("Source"),
                    ),
        ),
    )

/**
 * `@Deprecated` on a merged child class / property is propagated onto the generated accessor
 * (issue #103 precedent for copy functions): callers reading the deprecated state through the
 * accessor keep seeing the deprecation, and a `DeprecationLevel.ERROR` source stays compilable
 * inside the equally-deprecated accessor.
 */
internal fun deprecatedScenarios(): Generator<SnapshotScenario> =
    Generator.snapshotScenarios(
        "deprecatedProperty" labels
            deprecatedScenario(
                childWithDeprecatedProp(
                    name = "Child",
                    propName = "old",
                    propertyDeprecation = deprecated("use new instead"),
                ),
            ),
        "deprecatedChildClass" labels
            deprecatedScenario(
                childWithDeprecatedProp(
                    name = "Legacy",
                    propName = "value",
                    classDeprecation = deprecated("legacy state"),
                ),
            ),
        "deprecatedLevelError" labels
            deprecatedScenario(
                childWithDeprecatedProp(
                    name = "Child",
                    propName = "old",
                    propertyDeprecation =
                        deprecated(
                            message = "gone",
                            level = DeprecationLevel.ERROR,
                        ),
                ),
            ),
        // Merged accessor: the first deprecation in branch order wins (Child1 is not deprecated,
        // Child2's property is — its message lands on the shared accessor).
        "mergedFirstDeprecationWins" labels
            deprecatedScenario(
                childWithDeprecatedProp(
                    name = "Child1",
                    propName = "message",
                ),
                childWithDeprecatedProp(
                    name = "Child2",
                    propName = "message",
                    propertyDeprecation = deprecated("second contributor deprecated"),
                ),
            ),
    )
