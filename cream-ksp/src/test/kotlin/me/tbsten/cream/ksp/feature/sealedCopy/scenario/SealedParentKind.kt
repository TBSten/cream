package me.tbsten.cream.ksp.feature.sealedCopy.scenario

import com.squareup.kotlinpoet.FunSpec
import com.squareup.kotlinpoet.KModifier.ABSTRACT
import com.squareup.kotlinpoet.KModifier.DATA
import com.squareup.kotlinpoet.KModifier.OVERRIDE
import com.squareup.kotlinpoet.KModifier.SEALED
import com.squareup.kotlinpoet.PropertySpec
import com.squareup.kotlinpoet.STRING
import com.squareup.kotlinpoet.TypeSpec
import me.tbsten.cream.ksp.testing.generator.Generator
import me.tbsten.cream.ksp.testing.poet.Prop
import me.tbsten.cream.ksp.testing.poet.SnapshotScenario
import me.tbsten.cream.ksp.testing.poet.classNameOf
import me.tbsten.cream.ksp.testing.poet.dataClass
import me.tbsten.cream.ksp.testing.poet.labels
import me.tbsten.cream.ksp.testing.poet.snapshotScenarios

internal fun sealedParentKindScenarios(): Generator<SnapshotScenario> =
    Generator.snapshotScenarios(
        "sealedInterfaceParent" labels
            sealedCopy(
                sealedInterfaceParent(
                    name = "Source",
                    abstractProps = listOf(Prop("name")),
                    children =
                        listOf(
                            childClass(
                                name = "Child",
                                parent = classNameOf("Source"),
                                overrides = listOf(Prop("name")),
                            ),
                        ),
                ),
            ),
        "sealedClassParent" labels sealedCopy(sealedClassParent()),
        "nonSealedParentRejected" labels
            sealedCopy(
                dataClass(
                    name = "Source",
                    Prop("name"),
                ),
            ),
    )
