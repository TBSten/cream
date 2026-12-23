package me.tbsten.cream.ksp.feature.childOptionals.scenario

import com.squareup.kotlinpoet.CodeBlock
import com.squareup.kotlinpoet.TypeSpec
import me.tbsten.cream.KDoc
import me.tbsten.cream.ksp.testing.generator.Generator
import me.tbsten.cream.ksp.testing.poet.Prop
import me.tbsten.cream.ksp.testing.poet.SnapshotScenario
import me.tbsten.cream.ksp.testing.poet.classNameOf
import me.tbsten.cream.ksp.testing.poet.labels
import me.tbsten.cream.ksp.testing.poet.snapshotScenarios

private fun kdocValue(
    description: String,
    vararg examples: String,
): CodeBlock =
    CodeBlock
        .builder()
        .add(
            format = "%T(%L = %S",
            KDoc::class,
            KDoc::description.name,
            description,
        ).apply {
            if (examples.isNotEmpty()) {
                add(
                    format = ", %L = [",
                    KDoc::examples.name,
                )
                examples.forEachIndexed { index, example ->
                    add(
                        format = if (index == 0) "%S" else ", %S",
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
                    props = listOf(Prop("name")),
                ),
                objectChild(
                    name = "Empty",
                    parent = classNameOf("Source"),
                ),
            ),
    )

internal fun kdocScenarios(): Generator<SnapshotScenario> =
    Generator.snapshotScenarios(
        "description" labels
            childOptionals(
                sealedParent = singleChildParent(),
                kdoc = kdocValue("Custom description for the swept accessors."),
            ),
        "descriptionAndExamples" labels
            childOptionals(
                sealedParent = singleChildParent(),
                kdoc =
                    kdocValue(
                        description = "Read the leaf value without a cast.",
                        "# Recommended\n\nval name = state.name",
                    ),
            ),
    )
