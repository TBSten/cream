package me.tbsten.cream.ksp.feature.sealedCopy.scenario

import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.CodeBlock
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

internal fun repeatableScenarios(): Generator<SnapshotScenario> =
    Generator.snapshotScenarios(
        "stackedVariants" labels
            SnapshotScenario(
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
                ).withSealedCopy(
                    nonCopyableStrategy = NonCopyableStrategy.RETURN_AS_IS,
                    funName =
                        CodeBlock.of(
                            format = "%S",
                            "withUpdated",
                        ),
                ).withSealedCopy(
                    nonCopyableStrategy = NonCopyableStrategy.RETURN_NULL,
                    funName =
                        CodeBlock.of(
                            format = "%S",
                            "withUpdatedOrNull",
                        ),
                ),
            ),
        "duplicateFunNameRejected" labels
            SnapshotScenario(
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
                        ),
                ).withSealedCopy(
                    funName =
                        CodeBlock.of(
                            format = "%S",
                            "snapshot",
                        ),
                ).withSealedCopy(
                    funName =
                        CodeBlock.of(
                            format = "%S",
                            "snapshot",
                        ),
                ),
            ),
    )
