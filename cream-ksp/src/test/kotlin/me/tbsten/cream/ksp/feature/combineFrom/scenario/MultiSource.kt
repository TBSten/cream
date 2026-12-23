package me.tbsten.cream.ksp.feature.combineFrom.scenario

import com.squareup.kotlinpoet.AnnotationSpec
import com.squareup.kotlinpoet.BOOLEAN
import com.squareup.kotlinpoet.DOUBLE
import com.squareup.kotlinpoet.INT
import com.squareup.kotlinpoet.TypeVariableName
import me.tbsten.cream.CombineFrom
import me.tbsten.cream.ksp.testing.generator.Generator
import me.tbsten.cream.ksp.testing.poet.Prop
import me.tbsten.cream.ksp.testing.poet.SnapshotScenario
import me.tbsten.cream.ksp.testing.poet.dataClass
import me.tbsten.cream.ksp.testing.poet.labels
import me.tbsten.cream.ksp.testing.poet.snapshotScenarios

internal fun multiSourceScenarios(): Generator<SnapshotScenario> {
    val t = TypeVariableName("T")
    val u = TypeVariableName("U")
    return Generator.snapshotScenarios(
        "noSourcesRejected" labels
            SnapshotScenario(
                dataClass(
                    name = "Target",
                    Prop("name"),
                    Prop(
                        name = "extra",
                        type = INT,
                    ),
                ).withCombineFrom(),
            ),
        "singleSource" labels
            combineFrom(
                target =
                    dataClass(
                        name = "Target",
                        Prop("name"),
                        Prop(
                            name = "extra",
                            type = INT,
                        ),
                    ),
                dataClass(
                    name = "SourceA",
                    Prop("name"),
                    Prop(
                        name = "extra",
                        type = INT,
                    ),
                ),
            ),
        "twoSources" labels
            combineFrom(
                target =
                    dataClass(
                        name = "Target",
                        Prop("propertyA"),
                        Prop(
                            name = "propertyB",
                            type = INT,
                        ),
                        Prop(
                            name = "propertyC",
                            type = BOOLEAN,
                        ),
                    ),
                dataClass(
                    name = "SourceA",
                    Prop("propertyA"),
                ),
                dataClass(
                    name = "SourceB",
                    Prop(
                        name = "propertyB",
                        type = INT,
                    ),
                ),
            ),
        "threeSources" labels
            combineFrom(
                target =
                    dataClass(
                        name = "Target",
                        Prop("propertyA"),
                        Prop(
                            name = "propertyB",
                            type = INT,
                        ),
                        Prop(
                            name = "propertyC",
                            type = BOOLEAN,
                        ),
                        Prop(
                            name = "propertyD",
                            type = DOUBLE,
                        ),
                    ),
                dataClass(
                    name = "SourceA",
                    Prop("propertyA"),
                ),
                dataClass(
                    name = "SourceB",
                    Prop(
                        name = "propertyB",
                        type = INT,
                    ),
                ),
                dataClass(
                    name = "SourceC",
                    Prop(
                        name = "propertyC",
                        type = BOOLEAN,
                    ),
                ),
            ),
        "overlappingProperty" labels
            combineFrom(
                target =
                    dataClass(
                        name = "Target",
                        Prop("shared"),
                        Prop(
                            name = "uniqueA",
                            type = INT,
                        ),
                        Prop(
                            name = "uniqueB",
                            type = BOOLEAN,
                        ),
                    ),
                dataClass(
                    name = "SourceA",
                    Prop("shared"),
                    Prop(
                        name = "uniqueA",
                        type = INT,
                    ),
                ),
                dataClass(
                    name = "SourceB",
                    Prop("shared"),
                    Prop(
                        name = "uniqueB",
                        type = BOOLEAN,
                    ),
                ),
            ),
        "excludeOverlappingProperty" labels
            combineFrom(
                target =
                    dataClass(
                        name = "Target",
                        Prop(
                            name = "shared",
                            paramAnnotation = EXCLUDE,
                        ),
                        Prop(
                            name = "uniqueA",
                            type = INT,
                        ),
                        Prop(
                            name = "uniqueB",
                            type = BOOLEAN,
                        ),
                    ),
                dataClass(
                    name = "SourceA",
                    Prop("shared"),
                    Prop(
                        name = "uniqueA",
                        type = INT,
                    ),
                ),
                dataClass(
                    name = "SourceB",
                    Prop("shared"),
                    Prop(
                        name = "uniqueB",
                        type = BOOLEAN,
                    ),
                ),
            ),
        "mapAcrossSources" labels
            combineFrom(
                target =
                    dataClass(
                        name = "Target",
                        Prop("fromA"),
                        Prop(
                            name = "renamed",
                            paramAnnotation = mapAnno("originalB"),
                        ),
                        Prop(
                            name = "extra",
                            type = INT,
                        ),
                    ),
                dataClass(
                    name = "SourceA",
                    Prop("fromA"),
                ),
                dataClass(
                    name = "SourceB",
                    Prop("originalB"),
                    Prop(
                        name = "extra",
                        type = INT,
                    ),
                ),
            ),
        "multiSourceGenerics" labels
            combineFrom(
                target =
                    dataClass(
                        name = "Target",
                        Prop(
                            name = "a",
                            type = t,
                        ),
                        Prop(
                            name = "b",
                            type = u,
                        ),
                        typeVariables =
                            listOf(
                                t,
                                u,
                            ),
                    ),
                dataClass(
                    name = "SourceA",
                    Prop(
                        name = "a",
                        type = t,
                    ),
                    typeVariables = listOf(t),
                ),
                dataClass(
                    name = "SourceB",
                    Prop(
                        name = "b",
                        type = u,
                    ),
                    typeVariables = listOf(u),
                ),
            ),
    )
}
