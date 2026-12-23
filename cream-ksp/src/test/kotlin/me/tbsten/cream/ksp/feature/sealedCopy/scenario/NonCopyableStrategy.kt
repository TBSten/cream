package me.tbsten.cream.ksp.feature.sealedCopy.scenario

import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.KModifier.OVERRIDE
import com.squareup.kotlinpoet.PropertySpec
import com.squareup.kotlinpoet.STRING
import com.squareup.kotlinpoet.TypeSpec
import me.tbsten.cream.NonCopyableStrategy
import me.tbsten.cream.ksp.testing.generator.Generator
import me.tbsten.cream.ksp.testing.poet.Prop
import me.tbsten.cream.ksp.testing.poet.SnapshotScenario
import me.tbsten.cream.ksp.testing.poet.classNameOf
import me.tbsten.cream.ksp.testing.poet.labels
import me.tbsten.cream.ksp.testing.poet.snapshotScenarios

private fun objectHierarchy(): TypeSpec =
    sealedInterfaceParent(
        name = "Source",
        abstractProps = listOf(Prop("name")),
        children =
            listOf(
                childClass(
                    name = "Loading",
                    parent = classNameOf("Source"),
                    overrides = listOf(Prop("name")),
                ),
                overridingObject(
                    name = "Empty",
                    parent = classNameOf("Source"),
                ),
            ),
    )

private fun nonDataClassHierarchy(): TypeSpec =
    sealedInterfaceParent(
        name = "Source",
        abstractProps = listOf(Prop("name")),
        children =
            listOf(
                childClass(
                    name = "Loading",
                    parent = classNameOf("Source"),
                    overrides = listOf(Prop("name")),
                ),
                childClass(
                    name = "Frozen",
                    parent = classNameOf("Source"),
                    overrides = listOf(Prop("name")),
                    modifiers = emptyList(),
                ),
            ),
    )

private fun mixedNonCopyableHierarchy(): TypeSpec =
    sealedInterfaceParent(
        name = "Source",
        abstractProps = listOf(Prop("name")),
        children =
            listOf(
                childClass(
                    name = "Loading",
                    parent = classNameOf("Source"),
                    overrides = listOf(Prop("name")),
                ),
                overridingObject(
                    name = "Empty",
                    parent = classNameOf("Source"),
                ),
                childClass(
                    name = "Frozen",
                    parent = classNameOf("Source"),
                    overrides = listOf(Prop("name")),
                    modifiers = emptyList(),
                ),
            ),
    )

internal fun nonCopyableStrategyScenarios(): Generator<SnapshotScenario> =
    Generator.snapshotScenarios(
        "errorRejectsObject" labels sealedCopy(objectHierarchy()),
        "returnAsIsObject" labels
            sealedCopy(
                sealedParent = objectHierarchy(),
                nonCopyableStrategy = NonCopyableStrategy.RETURN_AS_IS,
            ),
        "returnNullObject" labels
            sealedCopy(
                sealedParent = objectHierarchy(),
                nonCopyableStrategy = NonCopyableStrategy.RETURN_NULL,
            ),
        "nonDataClassRejected" labels sealedCopy(nonDataClassHierarchy()),
        "mixedNonCopyableRejected" labels sealedCopy(mixedNonCopyableHierarchy()),
    )
