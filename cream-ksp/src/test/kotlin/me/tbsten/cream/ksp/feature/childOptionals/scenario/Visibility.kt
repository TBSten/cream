package me.tbsten.cream.ksp.feature.childOptionals.scenario

import com.squareup.kotlinpoet.KModifier.DATA
import com.squareup.kotlinpoet.KModifier.INTERNAL
import me.tbsten.cream.CopyVisibility
import me.tbsten.cream.ksp.testing.generator.Generator
import me.tbsten.cream.ksp.testing.poet.Prop
import me.tbsten.cream.ksp.testing.poet.SnapshotScenario
import me.tbsten.cream.ksp.testing.poet.classNameOf
import me.tbsten.cream.ksp.testing.poet.labels
import me.tbsten.cream.ksp.testing.poet.snapshotScenarios

internal fun visibilityScenarios(): Generator<SnapshotScenario> =
    Generator.snapshotScenarios(
        "internalChildClass" labels
            childOptionals(
                sealedParent =
                    sealedInterfaceParent(
                        name = "Source",
                        children =
                            listOf(
                                childClass(
                                    name = "Open",
                                    parent = classNameOf("Source"),
                                    props = listOf(Prop("name")),
                                ),
                            ),
                    ),
                childClass(
                    name = "Hidden",
                    parent = classNameOf("Source"),
                    props = listOf(Prop("value")),
                    modifiers =
                        listOf(
                            INTERNAL,
                            DATA,
                        ),
                ),
            ),
        "visibilityOverrideInternal" labels
            childOptionals(
                sealedParent =
                    sealedInterfaceParent(
                        name = "Source",
                        children =
                            listOf(
                                childClass(
                                    name = "Child",
                                    parent = classNameOf("Source"),
                                    props = listOf(Prop("name")),
                                ),
                                objectChild(
                                    name = "Empty",
                                    parent = classNameOf("Source"),
                                ),
                            ),
                    ),
                visibility = CopyVisibility.INTERNAL,
            ),
    )
