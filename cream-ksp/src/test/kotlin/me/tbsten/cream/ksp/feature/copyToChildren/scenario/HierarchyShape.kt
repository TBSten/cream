package me.tbsten.cream.ksp.feature.copyToChildren.scenario

import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.INT
import com.squareup.kotlinpoet.KModifier.SEALED
import com.squareup.kotlinpoet.TypeSpec
import me.tbsten.cream.ksp.testing.generator.Generator
import me.tbsten.cream.ksp.testing.poet.Prop
import me.tbsten.cream.ksp.testing.poet.SnapshotScenario
import me.tbsten.cream.ksp.testing.poet.classNameOf
import me.tbsten.cream.ksp.testing.poet.snapshotScenarios

private fun nestedBranch(
    name: String,
    parent: ClassName,
    vararg leaves: TypeSpec,
): TypeSpec =
    TypeSpec
        .interfaceBuilder(name)
        .addModifiers(SEALED)
        .addSuperinterface(parent)
        .apply { leaves.forEach { addType(it) } }
        .build()

private fun enumLeaf(): TypeSpec =
    TypeSpec
        .enumBuilder("Child")
        .addSuperinterface(classNameOf("Source"))
        .addEnumConstant("A")
        .addEnumConstant("B")
        .build()

internal fun hierarchyShapeScenarios(): Generator<SnapshotScenario> =
    Generator.snapshotScenarios(
        "dataClassChildren" to
            copyToChildren(
                sealedInterfaceParent(
                    name = "Source",
                    children =
                        listOf(
                            childClass(
                                name = "Loading",
                                parent = classNameOf("Source"),
                                extras = listOf(Prop("a")),
                            ),
                            childClass(
                                name = "Success",
                                parent = classNameOf("Source"),
                                extras =
                                    listOf(
                                        Prop("a"),
                                        Prop(
                                            name = "b",
                                            type = INT,
                                        ),
                                    ),
                            ),
                        ),
                ),
            ),
        "sharedPropsDirectChildren" to
            copyToChildren(
                sealedInterfaceParent(
                    name = "Source",
                    abstractProps = listOf(Prop("value")),
                    children =
                        listOf(
                            childClass(
                                name = "Loading",
                                parent = classNameOf("Source"),
                                overrides = listOf(Prop("value")),
                            ),
                            childClass(
                                name = "Success",
                                parent = classNameOf("Source"),
                                overrides = listOf(Prop("value")),
                                extras =
                                    listOf(
                                        Prop(
                                            name = "count",
                                            type = INT,
                                        ),
                                    ),
                            ),
                        ),
                ),
            ),
        "transitiveSharedProps" to
            copyToChildren(
                sealedInterfaceParent(
                    name = "Source",
                    abstractProps = listOf(Prop("id")),
                    children =
                        listOf(
                            nestedBranch(
                                name = "Branch",
                                parent = classNameOf("Source"),
                                childClass(
                                    name = "Done",
                                    parent =
                                        classNameOf(
                                            "Source",
                                            "Branch",
                                        ),
                                    overrides = listOf(Prop("id")),
                                    extras = listOf(Prop("note")),
                                ),
                            ),
                        ),
                ),
            ),
        "objectChild" to
            copyToChildren(
                sealedInterfaceParent(
                    name = "Source",
                    children =
                        listOf(
                            objectChild(
                                name = "Only",
                                parent = classNameOf("Source"),
                            ),
                        ),
                ),
            ),
        "nestedSealedChildren" to
            copyToChildren(
                sealedInterfaceParent(
                    name = "Source",
                    children =
                        listOf(
                            nestedBranch(
                                name = "Branch",
                                parent = classNameOf("Source"),
                                childClass(
                                    name = "Done",
                                    parent =
                                        classNameOf(
                                            "Source",
                                            "Branch",
                                        ),
                                    extras = listOf(Prop("x")),
                                ),
                                childClass(
                                    name = "Pending",
                                    parent =
                                        classNameOf(
                                            "Source",
                                            "Branch",
                                        ),
                                    extras =
                                        listOf(
                                            Prop(
                                                name = "y",
                                                type = INT,
                                            ),
                                        ),
                                ),
                            ),
                        ),
                ),
            ),
        "mixedChildren" to
            copyToChildren(
                sealedInterfaceParent(
                    name = "Source",
                    children =
                        listOf(
                            childClass(
                                name = "DataChild",
                                parent = classNameOf("Source"),
                                extras = listOf(Prop("a")),
                            ),
                            objectChild(
                                name = "ObjectChild",
                                parent = classNameOf("Source"),
                            ),
                            nestedBranch(
                                name = "Branch",
                                parent = classNameOf("Source"),
                                childClass(
                                    name = "Leaf",
                                    parent =
                                        classNameOf(
                                            "Source",
                                            "Branch",
                                        ),
                                    extras =
                                        listOf(
                                            Prop(
                                                name = "b",
                                                type = INT,
                                            ),
                                        ),
                                ),
                            ),
                        ),
                ),
            ),
        "enumChildRejected" to
            copyToChildren(
                sealedParent = sealedInterfaceParent("Source"),
                enumLeaf(),
            ),
        "noChildren" to copyToChildren(sealedInterfaceParent("Source")),
    )
