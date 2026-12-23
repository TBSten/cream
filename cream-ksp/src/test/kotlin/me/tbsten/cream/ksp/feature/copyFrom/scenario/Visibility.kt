package me.tbsten.cream.ksp.feature.copyFrom.scenario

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
            copyFrom(
                target =
                    dataClass(
                        name = "Target",
                        Prop("publicProp"),
                        Prop("extra"),
                    ),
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
            ),
        "internalTargetClass" labels
            copyFrom(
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
                source =
                    dataClass(
                        name = "Source",
                        Prop("name"),
                    ),
            ),
        "visibilityOverridePublic" labels
            copyFrom(
                target =
                    dataClass(
                        name = "Target",
                        Prop("name"),
                    ),
                source =
                    dataClass(
                        name = "Source",
                        Prop("name"),
                    ),
                visibility = CopyVisibility.PUBLIC,
            ),
        "visibilityOverrideInternal" labels
            copyFrom(
                target =
                    dataClass(
                        name = "Target",
                        Prop("name"),
                    ),
                source =
                    dataClass(
                        name = "Source",
                        Prop("name"),
                    ),
                visibility = CopyVisibility.INTERNAL,
            ),
    )
