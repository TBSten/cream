package me.tbsten.cream.ksp.feature.copyMapping.scenario

import com.squareup.kotlinpoet.INT
import me.tbsten.cream.ksp.testing.generator.Generator
import me.tbsten.cream.ksp.testing.poet.Prop
import me.tbsten.cream.ksp.testing.poet.SnapshotScenario
import me.tbsten.cream.ksp.testing.poet.classNameOf
import me.tbsten.cream.ksp.testing.poet.dataClass
import me.tbsten.cream.ksp.testing.poet.labels
import me.tbsten.cream.ksp.testing.poet.snapshotScenarios

internal fun repeatableScenarios(): Generator<SnapshotScenario> {
    val libA =
        dataClass(
            name = "LibA",
            Prop("shared"),
            Prop(
                name = "aProp",
                type = INT,
            ),
        )
    val libB =
        dataClass(
            name = "LibB",
            Prop("shared"),
            Prop(
                name = "bProp",
                type = INT,
            ),
        )
    val libC =
        dataClass(
            name = "LibC",
            Prop("shared"),
            Prop(
                name = "cProp",
                type = INT,
            ),
        )
    return Generator.snapshotScenarios(
        "multipleAnnotations" labels
            SnapshotScenario(
                mappingHolder()
                    .withCopyMapping(
                        source = classNameOf("LibA"),
                        target = classNameOf("LibB"),
                    ).withCopyMapping(
                        source = classNameOf("LibB"),
                        target = classNameOf("LibC"),
                    ),
                libA,
                libB,
                libC,
            ),
    )
}
