package me.tbsten.cream.ksp.feature.copyToChildren.scenario

import com.squareup.kotlinpoet.TypeSpec
import me.tbsten.cream.ksp.testing.generator.Generator
import me.tbsten.cream.ksp.testing.poet.Prop
import me.tbsten.cream.ksp.testing.poet.SnapshotScenario
import me.tbsten.cream.ksp.testing.poet.classNameOf
import me.tbsten.cream.ksp.testing.poet.snapshotScenarios

private fun dataAndObjectParent(): TypeSpec =
    sealedInterfaceParent(
        name = "Source",
        children =
            listOf(
                childClass(
                    name = "DataChild",
                    parent = classNameOf("Source"),
                    extras = listOf(Prop("a")),
                ),
                objectChild(
                    name = "ObjectChild",
                    parent = classNameOf("Source"),
                ),
            ),
    )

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
        "objectChildKept" to copyToChildren(dataAndObjectParent()),
        "objectChildSuppressed" to
            copyToChildren(
                sealedParent = dataAndObjectParent(),
                notCopyToObject = true,
            ),
        "allObjectsSuppressedEmptyFile" to
            copyToChildren(
                sealedParent = allObjectsParent(),
                notCopyToObject = true,
            ),
    )
