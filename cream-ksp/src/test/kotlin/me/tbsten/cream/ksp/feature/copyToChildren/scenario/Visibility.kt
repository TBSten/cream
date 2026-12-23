package me.tbsten.cream.ksp.feature.copyToChildren.scenario

import com.squareup.kotlinpoet.KModifier.DATA
import com.squareup.kotlinpoet.KModifier.INTERNAL
import com.squareup.kotlinpoet.TypeSpec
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
            copyToChildren(
                sealedParent = sealedInterfaceParent("Source"),
                childClass(
                    name = "Child",
                    parent = classNameOf("Source"),
                    extras = listOf(Prop("name")),
                    modifiers =
                        listOf(
                            INTERNAL,
                            DATA,
                        ),
                ),
            ),
        "visibilityOverridePublic" labels
            copyToChildren(
                sealedParent = singleChildParent(),
                visibility = CopyVisibility.PUBLIC,
            ),
        "visibilityOverrideInternal" labels
            copyToChildren(
                sealedParent = singleChildParent(),
                visibility = CopyVisibility.INTERNAL,
            ),
    )
