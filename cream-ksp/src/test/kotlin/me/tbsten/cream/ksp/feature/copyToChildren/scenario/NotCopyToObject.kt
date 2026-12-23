package me.tbsten.cream.ksp.feature.copyToChildren.scenario

import com.squareup.kotlinpoet.TypeSpec
import me.tbsten.cream.ksp.testing.generator.Generator
import me.tbsten.cream.ksp.testing.poet.Prop
import me.tbsten.cream.ksp.testing.poet.SnapshotScenario
import me.tbsten.cream.ksp.testing.poet.classNameOf
import me.tbsten.cream.ksp.testing.poet.labels
import me.tbsten.cream.ksp.testing.poet.snapshotScenarios

private fun allObjectsParent(): TypeSpec =
    sealedInterfaceParent(
        name = "Source",
        children =
            listOf(
                objectChild(
                    name = "First",
                    parent = classNameOf("Source"),
                ),
                objectChild(
                    name = "Second",
                    parent = classNameOf("Source"),
                ),
            ),
    )

internal fun notCopyToObjectScenarios(): Generator<SnapshotScenario> =
    Generator.snapshotScenarios(
        "objectChildKept" labels copyToChildren(dataAndObjectParent()),
        "objectChildSuppressed" labels
            copyToChildren(
                sealedParent = dataAndObjectParent(),
                notCopyToObject = true,
            ),
        "allObjectsSuppressedEmptyFile" labels
            copyToChildren(
                sealedParent = allObjectsParent(),
                notCopyToObject = true,
            ),
    )
