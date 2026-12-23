package me.tbsten.cream.ksp.feature.parentOptional.scenario

import com.squareup.kotlinpoet.CHAR_SEQUENCE
import com.squareup.kotlinpoet.COMPARABLE
import com.squareup.kotlinpoet.KModifier.DATA
import com.squareup.kotlinpoet.KModifier.SEALED
import com.squareup.kotlinpoet.ParameterizedTypeName.Companion.parameterizedBy
import com.squareup.kotlinpoet.TypeSpec
import com.squareup.kotlinpoet.TypeVariableName
import me.tbsten.cream.ksp.testing.generator.Generator
import me.tbsten.cream.ksp.testing.poet.Prop
import me.tbsten.cream.ksp.testing.poet.SnapshotScenario
import me.tbsten.cream.ksp.testing.poet.classNameOf
import me.tbsten.cream.ksp.testing.poet.labels
import me.tbsten.cream.ksp.testing.poet.snapshotScenarios

private fun pinnedHierarchy(
    parentParam: TypeVariableName,
    childParam: TypeVariableName,
): TypeSpec =
    sealedInterfaceParent(
        name = "Source",
        typeVariables = listOf(parentParam),
        children =
            listOf(
                childClass(
                    name = "Filled",
                    parent = classNameOf("Source").parameterizedBy(childParam),
                    props =
                        listOf(
                            parentOptionalProp(
                                name = "item",
                                type = childParam,
                            ),
                        ),
                    typeVariables = listOf(childParam),
                ),
            ),
    )

private fun chainedHierarchy(): List<TypeSpec> {
    val e = TypeVariableName("E")
    val x = TypeVariableName("X")
    return listOf(
        sealedInterfaceParent(
            name = "Root",
            typeVariables = listOf(TypeVariableName("T")),
        ),
        sealedInterfaceParent(
            name = "Middle",
            typeVariables = listOf(e),
        ).toBuilder()
            .addSuperinterface(classNameOf("Root").parameterizedBy(e))
            .build(),
        childClass(
            name = "Leaf",
            parent = classNameOf("Middle").parameterizedBy(x),
            props =
                listOf(
                    parentOptionalProp(
                        name = "item",
                        type = x,
                    ),
                ),
            typeVariables = listOf(x),
        ),
    )
}

/**
 * `Root` / `Mid` are non-generic, but the leaf is generic and its annotated property does NOT
 * reference the leaf's type parameter. The `Root` accessor cannot see `Mid`'s pinning info
 * (`Root` is not a direct supertype of `Leaf`), so its `is` branch must star-project:
 * `is Leaf<*>` — a bare `is Leaf` would not compile ("one type argument expected").
 */
private fun genericLeafUnderIndirectAncestorHierarchy(): List<TypeSpec> {
    val t = TypeVariableName("T")
    return listOf(
        sealedInterfaceParent(name = "Root"),
        sealedInterfaceParent(name = "Mid")
            .toBuilder()
            .addSuperinterface(classNameOf("Root"))
            .build(),
        childClass(
            name = "Leaf",
            parent = classNameOf("Mid"),
            props =
                listOf(
                    parentOptionalProp("label"),
                    Prop(
                        name = "value",
                        type = t,
                    ),
                ),
            typeVariables = listOf(t),
        ),
    )
}

internal fun genericsScenarios(): Generator<SnapshotScenario> =
    Generator.snapshotScenarios(
        "directPinnedTypeParam" labels
            SnapshotScenario(
                pinnedHierarchy(
                    parentParam = TypeVariableName("T"),
                    childParam = TypeVariableName("E"),
                ),
            ),
        "boundedTypeParam" labels
            SnapshotScenario(
                pinnedHierarchy(
                    parentParam =
                        TypeVariableName(
                            name = "T",
                            COMPARABLE.parameterizedBy(TypeVariableName("T")),
                        ),
                    childParam =
                        TypeVariableName(
                            name = "E",
                            COMPARABLE.parameterizedBy(TypeVariableName("E")),
                        ),
                ),
            ),
        // A type parameter with TWO upper bounds cannot be declared inline on the generated
        // accessor — it needs a `where` clause on the extension *property* (valid Kotlin, but
        // easy to regress), so this pins the rendered `where T : Comparable<T>, T : CharSequence`.
        "multiBoundWhereClause" labels
            SnapshotScenario(
                pinnedHierarchy(
                    parentParam =
                        TypeVariableName(
                            name = "T",
                            COMPARABLE.parameterizedBy(TypeVariableName("T")),
                            CHAR_SEQUENCE,
                        ),
                    childParam =
                        TypeVariableName(
                            name = "E",
                            COMPARABLE.parameterizedBy(TypeVariableName("E")),
                            CHAR_SEQUENCE,
                        ),
                ),
            ),
        "chainedTypeParamRejected" labels SnapshotScenario(chainedHierarchy()),
        "genericLeafUnderIndirectAncestor" labels SnapshotScenario(genericLeafUnderIndirectAncestorHierarchy()),
    )
