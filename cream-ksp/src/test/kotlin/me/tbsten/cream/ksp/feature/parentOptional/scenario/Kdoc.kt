package me.tbsten.cream.ksp.feature.parentOptional.scenario

import com.squareup.kotlinpoet.CodeBlock
import me.tbsten.cream.KDoc
import me.tbsten.cream.ksp.testing.generator.Generator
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

private fun singleChildScenario(kdoc: CodeBlock): SnapshotScenario =
    SnapshotScenario(
        sealedInterfaceParent(
            name = "Source",
            children =
                listOf(
                    childClass(
                        name = "Child",
                        parent = classNameOf("Source"),
                        props =
                            listOf(
                                parentOptionalProp(
                                    name = "data",
                                    kdoc = kdoc,
                                ),
                            ),
                    ),
                    objectChild(
                        name = "Empty",
                        parent = classNameOf("Source"),
                    ),
                ),
        ),
    )

internal fun kdocScenarios(): Generator<SnapshotScenario> =
    Generator.snapshotScenarios(
        "description" labels singleChildScenario(kdocValue("Custom description for the accessor.")),
        "descriptionAndExamples" labels
            singleChildScenario(
                kdocValue(
                    description = "Read the payload without a cast.",
                    "# Recommended\n\nval payload = state.data",
                ),
            ),
        "mergedKdocUsesFirstEntry" labels
            SnapshotScenario(
                sealedInterfaceParent(
                    name = "Source",
                    children =
                        listOf(
                            childClass(
                                name = "Success",
                                parent = classNameOf("Source"),
                                props =
                                    listOf(
                                        parentOptionalProp(
                                            name = "message",
                                            kdoc = kdocValue("First contributor's doc."),
                                        ),
                                    ),
                            ),
                            childClass(
                                name = "Failure",
                                parent = classNameOf("Source"),
                                props =
                                    listOf(
                                        parentOptionalProp(
                                            name = "message",
                                            kdoc = kdocValue("Second contributor's doc."),
                                        ),
                                    ),
                            ),
                        ),
                ),
            ),
    )
