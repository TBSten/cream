package me.tbsten.cream.ksp.feature.copyMapping.scenario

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
        "internalTargetClass" labels
            copyMapping(
                holder = mappingHolder(),
                source =
                    dataClass(
                        name = "Source",
                        Prop("name"),
                    ),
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
            ),
        "propertyVisibilities" labels
            copyMapping(
                holder = mappingHolder(),
                source =
                    dataClass(
                        name = "Source",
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
                target =
                    dataClass(
                        name = "Target",
                        Prop("publicProp"),
                        Prop("extra"),
                    ),
            ),
        "visibilityOverridePublic" labels
            copyMapping(
                holder = mappingHolder(),
                source =
                    dataClass(
                        name = "Source",
                        Prop("name"),
                    ),
                target =
                    dataClass(
                        name = "Target",
                        Prop("name"),
                        Prop(
                            name = "extra",
                            type = INT,
                        ),
                    ),
                visibility = CopyVisibility.PUBLIC,
            ),
        "visibilityOverrideInternal" labels
            copyMapping(
                holder = mappingHolder(),
                source =
                    dataClass(
                        name = "Source",
                        Prop("name"),
                    ),
                target =
                    dataClass(
                        name = "Target",
                        Prop("name"),
                        Prop(
                            name = "extra",
                            type = INT,
                        ),
                    ),
                visibility = CopyVisibility.INTERNAL,
            ),
        // canReverse + visibility: the same modifier must land on BOTH the forward and reverse functions.
        "visibilityOverrideReversed" labels
            copyMapping(
                holder = mappingHolder(),
                source =
                    dataClass(
                        name = "Source",
                        Prop("shared"),
                        Prop(
                            name = "sourceOnly",
                            type = INT,
                        ),
                    ),
                target =
                    dataClass(
                        name = "Target",
                        Prop("shared"),
                        Prop(
                            name = "targetOnly",
                            type = BOOLEAN,
                        ),
                    ),
                canReverse = true,
                visibility = CopyVisibility.INTERNAL,
            ),
    )
