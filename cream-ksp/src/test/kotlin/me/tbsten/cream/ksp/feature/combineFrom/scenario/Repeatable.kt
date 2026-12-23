package me.tbsten.cream.ksp.feature.combineFrom.scenario

import com.squareup.kotlinpoet.CodeBlock
import com.squareup.kotlinpoet.INT
import me.tbsten.cream.ksp.testing.generator.Generator
import me.tbsten.cream.ksp.testing.poet.Prop
import me.tbsten.cream.ksp.testing.poet.SnapshotScenario
import me.tbsten.cream.ksp.testing.poet.classNameOf
import me.tbsten.cream.ksp.testing.poet.dataClass
import me.tbsten.cream.ksp.testing.poet.labels
import me.tbsten.cream.ksp.testing.poet.snapshotScenarios

internal fun repeatableScenarios(): Generator<SnapshotScenario> {
    val sourceA =
        dataClass(
            name = "SourceA",
            Prop("propertyA"),
        )
    val sourceB =
        dataClass(
            name = "SourceB",
            Prop(
                name = "propertyB",
                type = INT,
            ),
        )
    val sourceC =
        dataClass(
            name = "SourceC",
            Prop("propertyC"),
        )
    val sourceD =
        dataClass(
            name = "SourceD",
            Prop(
                name = "propertyD",
                type = INT,
            ),
        )
    return Generator.snapshotScenarios(
        "stackedAnnotations" labels
            SnapshotScenario(
                dataClass(
                    name = "Target",
                    Prop("propertyA"),
                    Prop(
                        name = "propertyB",
                        type = INT,
                    ),
                ).withCombineFrom(classNameOf("SourceA"))
                    .withCombineFrom(classNameOf("SourceB")),
                sourceA,
                sourceB,
            ),
        "stackedAnnotationsSameFunName" labels
            SnapshotScenario(
                dataClass(
                    name = "Target",
                    Prop("propertyA"),
                    Prop(
                        name = "propertyB",
                        type = INT,
                    ),
                ).withCombineFrom(
                    classNameOf("SourceA"),
                    funName =
                        CodeBlock.of(
                            format = "%S",
                            "toTarget",
                        ),
                ).withCombineFrom(
                    classNameOf("SourceB"),
                    funName =
                        CodeBlock.of(
                            format = "%S",
                            "toTarget",
                        ),
                ),
                sourceA,
                sourceB,
            ),
        // Each stacked occurrence combines a DISTINCT pair of sources under its own funName, so the
        // two generated functions are independent combines (not just single-source overloads).
        "stackedAnnotationsDistinctFunNames" labels
            SnapshotScenario(
                dataClass(
                    name = "Target",
                    Prop("propertyA"),
                    Prop(
                        name = "propertyB",
                        type = INT,
                    ),
                    Prop("propertyC"),
                    Prop(
                        name = "propertyD",
                        type = INT,
                    ),
                ).withCombineFrom(
                    classNameOf("SourceA"),
                    classNameOf("SourceB"),
                    funName =
                        CodeBlock.of(
                            format = "%S",
                            "toFoo",
                        ),
                ).withCombineFrom(
                    classNameOf("SourceC"),
                    classNameOf("SourceD"),
                    funName =
                        CodeBlock.of(
                            format = "%S",
                            "toBar",
                        ),
                ),
                sourceA,
                sourceB,
                sourceC,
                sourceD,
            ),
        "duplicateOccurrenceRejected" labels
            SnapshotScenario(
                dataClass(
                    name = "Target",
                    Prop("propertyA"),
                    Prop(
                        name = "propertyB",
                        type = INT,
                    ),
                ).withCombineFrom(classNameOf("SourceA"))
                    .withCombineFrom(classNameOf("SourceA")),
                sourceA,
            ),
        "duplicateSourceWithinOccurrence" labels
            SnapshotScenario(
                dataClass(
                    name = "Target",
                    Prop("propertyA"),
                    Prop(
                        name = "propertyB",
                        type = INT,
                    ),
                ).withCombineFrom(
                    classNameOf("SourceA"),
                    classNameOf("SourceA"),
                ),
                sourceA,
            ),
    )
}
