package me.tbsten.cream.ksp.feature.combineMapping.scenario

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
    val target =
        dataClass(
            name = "Target",
            Prop("shared"),
            Prop(
                name = "aProp",
                type = INT,
            ),
            Prop(
                name = "bProp",
                type = INT,
            ),
        )
    return Generator.snapshotScenarios(
        "multipleAnnotations" labels
            SnapshotScenario(
                listOf(
                    mappingHolder()
                        .withCombineMapping(
                            sources =
                                listOf(
                                    classNameOf("LibA"),
                                    classNameOf("LibB"),
                                ),
                            target = classNameOf("Target"),
                        ).withCombineMapping(
                            sources =
                                listOf(
                                    classNameOf("LibB"),
                                    classNameOf("LibC"),
                                ),
                            target = classNameOf("Target"),
                        ),
                    libA,
                    libB,
                    libC,
                    target,
                ),
            ),
    )
}
