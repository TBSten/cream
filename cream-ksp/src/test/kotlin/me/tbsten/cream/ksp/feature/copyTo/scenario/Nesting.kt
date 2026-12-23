package me.tbsten.cream.ksp.feature.copyTo.scenario

import com.squareup.kotlinpoet.INT
import me.tbsten.cream.ksp.testing.generator.Generator
import me.tbsten.cream.ksp.testing.poet.Prop
import me.tbsten.cream.ksp.testing.poet.SnapshotScenario
import me.tbsten.cream.ksp.testing.poet.classNameOf
import me.tbsten.cream.ksp.testing.poet.classWithNested
import me.tbsten.cream.ksp.testing.poet.containing
import me.tbsten.cream.ksp.testing.poet.dataClass
import me.tbsten.cream.ksp.testing.poet.labels
import me.tbsten.cream.ksp.testing.poet.snapshotScenarios

internal fun nestingScenarios(): Generator<SnapshotScenario> {
    val source =
        dataClass(
            name = "Source",
            Prop("name"),
        )
    val target =
        dataClass(
            name = "Target",
            Prop("name"),
            Prop(
                name = "extra",
                type = INT,
            ),
        )
    return Generator.snapshotScenarios(
        "targetNestedInSource" labels
            SnapshotScenario(
                source
                    .withCopyTo(
                        classNameOf(
                            "Source",
                            "Target",
                        ),
                    ).containing(target),
            ),
        "sourceNestedInTarget" labels SnapshotScenario(target.containing(source.withCopyTo(classNameOf("Target")))),
        "bothNestedInOuter" labels
            SnapshotScenario(
                classWithNested(
                    name = "Outer",
                    source.withCopyTo(
                        classNameOf(
                            "Outer",
                            "Target",
                        ),
                    ),
                    target,
                ),
            ),
        "targetNestedTwoLevelsInSource" labels
            SnapshotScenario(
                source
                    .withCopyTo(
                        classNameOf(
                            "Source",
                            "Middle",
                            "Target",
                        ),
                    ).containing(
                        classWithNested(
                            name = "Middle",
                            target,
                        ),
                    ),
            ),
        "targetNestedTwoLevelsInNestedSource" labels
            SnapshotScenario(
                classWithNested(
                    name = "Parent",
                    source
                        .withCopyTo(
                            classNameOf(
                                "Parent",
                                "Source",
                                "Middle",
                                "Target",
                            ),
                        ).containing(
                            classWithNested(
                                name = "Middle",
                                target,
                            ),
                        ),
                ),
            ),
    )
}
