package me.tbsten.cream.ksp.feature.copyMapping.scenario

import com.squareup.kotlinpoet.INT
import me.tbsten.cream.ksp.testing.generator.Generator
import me.tbsten.cream.ksp.testing.poet.Prop
import me.tbsten.cream.ksp.testing.poet.SnapshotScenario
import me.tbsten.cream.ksp.testing.poet.classNameOf
import me.tbsten.cream.ksp.testing.poet.classWithNested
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
        "sourceNestedInOuter" labels
            SnapshotScenario(
                mappingHolder().withCopyMapping(
                    source =
                        classNameOf(
                            "Outer",
                            "Source",
                        ),
                    target = classNameOf("Target"),
                ),
                classWithNested(
                    name = "Outer",
                    source,
                ),
                target,
            ),
        "targetNestedInOuter" labels
            SnapshotScenario(
                mappingHolder().withCopyMapping(
                    source = classNameOf("Source"),
                    target =
                        classNameOf(
                            "Outer",
                            "Target",
                        ),
                ),
                source,
                classWithNested(
                    name = "Outer",
                    target,
                ),
            ),
        "bothNestedInSameOuter" labels
            SnapshotScenario(
                mappingHolder().withCopyMapping(
                    source =
                        classNameOf(
                            "Outer",
                            "Source",
                        ),
                    target =
                        classNameOf(
                            "Outer",
                            "Target",
                        ),
                ),
                classWithNested(
                    name = "Outer",
                    source,
                    target,
                ),
            ),
    )
}
