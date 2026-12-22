package me.tbsten.cream.ksp.feature.combineMapping.scenario

import com.squareup.kotlinpoet.BOOLEAN
import com.squareup.kotlinpoet.DOUBLE
import com.squareup.kotlinpoet.INT
import com.squareup.kotlinpoet.LIST
import com.squareup.kotlinpoet.ParameterizedTypeName.Companion.parameterizedBy
import com.squareup.kotlinpoet.STRING
import me.tbsten.cream.ksp.testing.generator.Generator
import me.tbsten.cream.ksp.testing.poet.Prop
import me.tbsten.cream.ksp.testing.poet.SnapshotScenario
import me.tbsten.cream.ksp.testing.poet.classNameOf
import me.tbsten.cream.ksp.testing.poet.dataClass
import me.tbsten.cream.ksp.testing.poet.snapshotScenarios

private fun shapeScenario(vararg props: Prop): SnapshotScenario =
    combineMapping(
        holder = mappingHolder(),
        sources =
            listOf(
                dataClass(
                    name = "SourceA",
                    *props,
                ),
                dataClass(
                    name = "SourceB",
                    Prop(
                        name = "partner",
                        type = INT,
                    ),
                ),
            ),
        target =
            dataClass(
                name = "Target",
                *props,
                Prop(
                    name = "partner",
                    type = INT,
                ),
            ),
    )

internal fun propertyShapeScenarios(): Generator<SnapshotScenario> =
    Generator.snapshotScenarios(
        "stringProp" to shapeScenario(Prop("name")),
        "mixedPrimitives" to
            shapeScenario(
                Prop("name"),
                Prop(
                    name = "age",
                    type = INT,
                ),
                Prop(
                    name = "active",
                    type = BOOLEAN,
                ),
                Prop(
                    name = "score",
                    type = DOUBLE,
                ),
            ),
        "nullableProp" to
            shapeScenario(
                Prop(
                    name = "name",
                    type = STRING.copy(nullable = true),
                ),
            ),
        "collectionProp" to
            shapeScenario(
                Prop(
                    name = "tags",
                    type = LIST.parameterizedBy(STRING),
                ),
            ),
        "customTypeProp" to
            SnapshotScenario(
                listOf(
                    mappingHolder().withCombineMapping(
                        sources =
                            listOf(
                                classNameOf("SourceA"),
                                classNameOf("SourceB"),
                            ),
                        target = classNameOf("Target"),
                    ),
                    dataClass(
                        name = "SourceA",
                        Prop(
                            name = "data",
                            type = classNameOf("Data"),
                        ),
                    ),
                    dataClass(
                        name = "SourceB",
                        Prop(
                            name = "partner",
                            type = INT,
                        ),
                    ),
                    dataClass(
                        name = "Target",
                        Prop(
                            name = "data",
                            type = classNameOf("Data"),
                        ),
                        Prop(
                            name = "partner",
                            type = INT,
                        ),
                    ),
                    dataClass(
                        name = "Data",
                        Prop("value"),
                    ),
                ),
            ),
    )
