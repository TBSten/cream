package me.tbsten.cream.ksp.feature.parentOptional.scenario

import com.squareup.kotlinpoet.INT
import me.tbsten.cream.ksp.testing.generator.Generator
import me.tbsten.cream.ksp.testing.poet.Prop
import me.tbsten.cream.ksp.testing.poet.SnapshotScenario
import me.tbsten.cream.ksp.testing.poet.classNameOf
import me.tbsten.cream.ksp.testing.poet.labels
import me.tbsten.cream.ksp.testing.poet.snapshotScenarios

internal fun hierarchyShapeScenarios(): Generator<SnapshotScenario> =
    Generator.snapshotScenarios(
        "siblingsWithoutAnnotation" labels
            SnapshotScenario(
                sealedInterfaceParent(
                    name = "Source",
                    children =
                        listOf(
                            childClass(
                                name = "Success",
                                parent = classNameOf("Source"),
                                props = listOf(parentOptionalProp("data")),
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
        "intermediateSealedAncestors" labels
            SnapshotScenario(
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
                                    props = listOf(parentOptionalProp("data")),
                                ),
                            ),
                            objectChild(
                                name = "Other",
                                parent = classNameOf("Root"),
                            ),
                        ),
                ),
            ),
        "multipleAccessorsOnOneParent" labels
            SnapshotScenario(
                sealedInterfaceParent(
                    name = "Source",
                    children =
                        listOf(
                            childClass(
                                name = "First",
                                parent = classNameOf("Source"),
                                props = listOf(parentOptionalProp("id")),
                            ),
                            childClass(
                                name = "Second",
                                parent = classNameOf("Source"),
                                props =
                                    listOf(
                                        parentOptionalProp(
                                            name = "count",
                                            type = INT,
                                        ),
                                    ),
                            ),
                        ),
                ),
            ),
    )
