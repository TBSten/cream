package me.tbsten.cream.ksp.feature.copyToChildren.scenario

import com.squareup.kotlinpoet.CodeBlock
import com.squareup.kotlinpoet.TypeSpec
import me.tbsten.cream.KDoc
import me.tbsten.cream.ksp.testing.generator.Generator
import me.tbsten.cream.ksp.testing.poet.Prop
import me.tbsten.cream.ksp.testing.poet.SnapshotScenario
import me.tbsten.cream.ksp.testing.poet.classNameOf
import me.tbsten.cream.ksp.testing.poet.snapshotScenarios

private fun kdocValue(
    description: String,
    vararg examples: String,
): CodeBlock =
    CodeBlock
        .builder()
        .add(
            "%T(%L = %S",
            KDoc::class,
            KDoc::description.name,
            description,
        ).apply {
            if (examples.isNotEmpty()) {
                add(
                    ", %L = [",
                    KDoc::examples.name,
                )
                examples.forEachIndexed { index, example ->
                    add(
                        if (index == 0) "%S" else ", %S",
                        example,
                    )
                }
                add("]")
            }
        }.add(")")
        .build()

private fun singleChildParent(): TypeSpec =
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

internal fun kdocScenarios(): Generator<SnapshotScenario> =
    Generator.snapshotScenarios(
        "description" to
            copyToChildren(
                sealedParent = singleChildParent(),
                kdoc = kdocValue("Custom description for the per-child copy function."),
            ),
        "descriptionAndExamples" to
            copyToChildren(
                sealedParent = singleChildParent(),
                kdoc =
                    kdocValue(
                        description = "Use this only when migrating.",
                        "# Recommended\n\nval target = source.copyToSourceChild(name = name)",
                    ),
            ),
    )
