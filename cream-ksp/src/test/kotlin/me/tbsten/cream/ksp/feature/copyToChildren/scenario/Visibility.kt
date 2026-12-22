package me.tbsten.cream.ksp.feature.copyToChildren.scenario

import com.squareup.kotlinpoet.KModifier.DATA
import com.squareup.kotlinpoet.KModifier.INTERNAL
import com.squareup.kotlinpoet.TypeSpec
import me.tbsten.cream.CopyVisibility
import me.tbsten.cream.ksp.testing.generator.Generator
import me.tbsten.cream.ksp.testing.poet.Prop
import me.tbsten.cream.ksp.testing.poet.SnapshotScenario
import me.tbsten.cream.ksp.testing.poet.classNameOf
import me.tbsten.cream.ksp.testing.poet.snapshotScenarios

private fun publicChildParent(): TypeSpec =
    sealedInterfaceParent(
        name = "Source",
        children =
            listOf(
                childClass(
                    name = "Child",
                    parent = classNameOf("Source"),
                    extras = listOf(Prop("name")),
                ),
            ),
    )

internal fun visibilityScenarios(): Generator<SnapshotScenario> =
    Generator.snapshotScenarios(
        "internalChildClass" to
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
        "visibilityOverridePublic" to
            copyToChildren(
                sealedParent = publicChildParent(),
                visibility = CopyVisibility.PUBLIC,
            ),
        "visibilityOverrideInternal" to
            copyToChildren(
                sealedParent = publicChildParent(),
                visibility = CopyVisibility.INTERNAL,
            ),
    )
