package me.tbsten.cream.ksp.feature.copyTo.scenario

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
            copyTo(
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
        "internalSourceClass" labels
            copyTo(
                source =
                    clazz(
                        name = "Source",
                        Prop("name"),
                        modifiers =
                            listOf(
                                INTERNAL,
                                DATA,
                            ),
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
            ),
        "visibilityOverridePublic" labels
            copyTo(
                source =
                    dataClass(
                        name = "Source",
                        Prop("name"),
                    ),
                target =
                    dataClass(
                        name = "Target",
                        Prop("name"),
                    ),
                visibility = CopyVisibility.PUBLIC,
            ),
        "visibilityOverrideInternal" labels
            copyTo(
                source =
                    dataClass(
                        name = "Source",
                        Prop("name"),
                    ),
                target =
                    dataClass(
                        name = "Target",
                        Prop("name"),
                    ),
                visibility = CopyVisibility.INTERNAL,
            ),
    )
