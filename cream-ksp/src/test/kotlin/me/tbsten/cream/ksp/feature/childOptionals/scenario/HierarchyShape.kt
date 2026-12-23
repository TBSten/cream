package me.tbsten.cream.ksp.feature.childOptionals.scenario

import com.squareup.kotlinpoet.INT
import me.tbsten.cream.ksp.testing.generator.Generator
import me.tbsten.cream.ksp.testing.poet.Prop
import me.tbsten.cream.ksp.testing.poet.SnapshotScenario
import me.tbsten.cream.ksp.testing.poet.classNameOf
import me.tbsten.cream.ksp.testing.poet.labels
import me.tbsten.cream.ksp.testing.poet.snapshotScenarios

internal fun hierarchyShapeScenarios(): Generator<SnapshotScenario> =
    Generator.snapshotScenarios(
        "leafPropertiesSweep" labels
            childOptionals(
                sealedInterfaceParent(
                    name = "Source",
                    children =
                        listOf(
                            childClass(
                                name = "Success",
                                parent = classNameOf("Source"),
                                props = listOf(Prop("data")),
                            ),
                            childClass(
                                name = "Failure",
                                parent = classNameOf("Source"),
                                props =
                                    listOf(
                                        Prop(
                                            name = "error",
                                            type = INT,
                                        ),
                                    ),
                            ),
                            objectChild(
                                name = "Loading",
                                parent = classNameOf("Source"),
                            ),
                        ),
                ),
            ),
        "transitiveNestedLeaves" labels
            childOptionals(
                sealedInterfaceParent(
                    name = "Root",
                    children =
                        listOf(
                            nestedSealed(
                                name = "Middle",
                                parent = classNameOf("Root"),
                                childClass(
                                    name = "Leaf",
                                    parent =
                                        classNameOf(
                                            "Root",
                                            "Middle",
                                        ),
                                    props = listOf(Prop("data")),
                                ),
                            ),
                            objectChild(
                                name = "Other",
                                parent = classNameOf("Root"),
                            ),
                        ),
                ),
            ),
        "mergedSameNameLeafProps" labels
            childOptionals(
                sealedInterfaceParent(
                    name = "Source",
                    children =
                        listOf(
                            childClass(
                                name = "Success",
                                parent = classNameOf("Source"),
                                props = listOf(Prop("value")),
                            ),
                            childClass(
                                name = "Failure",
                                parent = classNameOf("Source"),
                                props = listOf(Prop("value")),
                            ),
                        ),
                ),
            ),
    )
