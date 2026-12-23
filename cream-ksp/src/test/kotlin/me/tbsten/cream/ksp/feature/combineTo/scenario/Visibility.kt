package me.tbsten.cream.ksp.feature.combineTo.scenario

import com.squareup.kotlinpoet.BOOLEAN
import com.squareup.kotlinpoet.INT
import com.squareup.kotlinpoet.KModifier.DATA
import com.squareup.kotlinpoet.KModifier.INTERNAL
import com.squareup.kotlinpoet.KModifier.PRIVATE
import me.tbsten.cream.CopyVisibility
import me.tbsten.cream.ksp.testing.generator.Generator
import me.tbsten.cream.ksp.testing.poet.Prop
import me.tbsten.cream.ksp.testing.poet.SnapshotScenario
import me.tbsten.cream.ksp.testing.poet.clazz
import me.tbsten.cream.ksp.testing.poet.dataClass
import me.tbsten.cream.ksp.testing.poet.labels
import me.tbsten.cream.ksp.testing.poet.snapshotScenarios

internal fun visibilityScenarios(): Generator<SnapshotScenario> =
    Generator.snapshotScenarios(
        "propertyVisibilities" labels
            combinedInto(
                target =
                    dataClass(
                        name = "Target",
                        Prop("publicProp"),
                        Prop(
                            name = "extra",
                            type = INT,
                        ),
                    ),
                dataClass(
                    name = "SourceA",
                    Prop("publicProp"),
                    Prop(
                        name = "internalProp",
                        type = INT,
                        visibility = INTERNAL,
                    ),
                    Prop(
                        name = "privateProp",
                        type = BOOLEAN,
                        visibility = PRIVATE,
                    ),
                ),
                dataClass(
                    name = "SourceB",
                    Prop(
                        name = "extra",
                        type = INT,
                    ),
                ),
            ),
        "internalTargetClass" labels
            combinedInto(
                target =
                    clazz(
                        name = "Target",
                        Prop("name"),
                        Prop(
                            name = "extra",
                            type = INT,
                        ),
                        modifiers =
                            listOf(
                                INTERNAL,
                                DATA,
                            ),
                    ),
                dataClass(
                    name = "SourceA",
                    Prop("name"),
                ),
                dataClass(
                    name = "SourceB",
                    Prop(
                        name = "extra",
                        type = INT,
                    ),
                ),
            ),
        "visibilityOverridePublic" labels
            combinedInto(
                target =
                    dataClass(
                        name = "Target",
                        Prop("name"),
                        Prop(
                            name = "extra",
                            type = INT,
                        ),
                    ),
                dataClass(
                    name = "SourceA",
                    Prop("name"),
                ),
                dataClass(
                    name = "SourceB",
                    Prop(
                        name = "extra",
                        type = INT,
                    ),
                ),
                visibility = CopyVisibility.PUBLIC,
            ),
        "visibilityOverrideInternal" labels
            combinedInto(
                target =
                    dataClass(
                        name = "Target",
                        Prop("name"),
                        Prop(
                            name = "extra",
                            type = INT,
                        ),
                    ),
                dataClass(
                    name = "SourceA",
                    Prop("name"),
                ),
                dataClass(
                    name = "SourceB",
                    Prop(
                        name = "extra",
                        type = INT,
                    ),
                ),
                visibility = CopyVisibility.INTERNAL,
            ),
    )
