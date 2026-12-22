package me.tbsten.cream.ksp.feature.parentOptional.scenario

import com.squareup.kotlinpoet.INT
import me.tbsten.cream.ksp.testing.generator.Generator
import me.tbsten.cream.ksp.testing.poet.SnapshotScenario
import me.tbsten.cream.ksp.testing.poet.classNameOf
import me.tbsten.cream.ksp.testing.poet.snapshotScenarios

internal fun propertyNameScenarios(): Generator<SnapshotScenario> =
    Generator.snapshotScenarios(
        "renamedAccessor" to
            SnapshotScenario(
                sealedInterfaceParent(
                    name = "Source",
                    children =
                        listOf(
                            childClass(
                                name = "Success",
                                parent = classNameOf("Source"),
                                props =
                                    listOf(
                                        parentOptionalProp(
                                            name = "data",
                                            propertyName = "dataOrNull",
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
        "renameAvoidsMerge" to
            SnapshotScenario(
                sealedInterfaceParent(
                    name = "Source",
                    children =
                        listOf(
                            childClass(
                                name = "Success",
                                parent = classNameOf("Source"),
                                props = listOf(parentOptionalProp("message")),
                            ),
                            childClass(
                                name = "Failure",
                                parent = classNameOf("Source"),
                                props =
                                    listOf(
                                        parentOptionalProp(
                                            name = "message",
                                            propertyName = "failureMessage",
                                        ),
                                    ),
                            ),
                        ),
                ),
            ),
        // The DefaultAccessorPropertyName token resolves to the annotated property's own name, so
        // a suffix derives a name per property instead of spelling each one out.
        "derivedFromDefaultToken" to
            SnapshotScenario(
                sealedInterfaceParent(
                    name = "Source",
                    children =
                        listOf(
                            childClass(
                                name = "Success",
                                parent = classNameOf("Source"),
                                props =
                                    listOf(
                                        parentOptionalProp(
                                            name = "data",
                                            propertyNameCode = defaultAccessorPropertyNamePlus("OrNull"),
                                        ),
                                        parentOptionalProp(
                                            name = "count",
                                            type = INT,
                                            propertyNameCode = defaultAccessorPropertyNamePlus("OrNull"),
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
    )
