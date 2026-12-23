package me.tbsten.cream.ksp.feature.copyTo.scenario

import com.squareup.kotlinpoet.CodeBlock
import me.tbsten.cream.KDoc
import me.tbsten.cream.ksp.testing.generator.Generator
import me.tbsten.cream.ksp.testing.poet.Prop
import me.tbsten.cream.ksp.testing.poet.SnapshotScenario
import me.tbsten.cream.ksp.testing.poet.dataClass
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

internal fun kdocScenarios(): Generator<SnapshotScenario> =
    Generator.snapshotScenarios(
        "description" labels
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
                kdoc = kdocValue("Custom description for the copy function."),
            ),
        "descriptionAndExamples" labels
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
                kdoc =
                    kdocValue(
                        description = "Use this only when migrating.",
                        "# Recommended\n\nval target = source.copyToTarget()",
                    ),
            ),
        "examplesOnly" labels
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
                kdoc =
                    kdocValue(
                        description = "",
                        "val target = source.copyToTarget()",
                    ),
            ),
        "multipleExamples" labels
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
                kdoc =
                    kdocValue(
                        description = "Two ways to call it.",
                        "# Direct\n\nval a = source.copyToTarget()",
                        "# Reuse\n\nval b = source.copyToTarget()",
                    ),
            ),
        "multilineDescription" labels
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
                kdoc =
                    kdocValue(
                        "First line of the description.\nSecond line, same paragraph.\n\nA second paragraph after a blank line.",
                    ),
            ),
    )
