package me.tbsten.cream.ksp.feature.combineTo.scenario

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
import me.tbsten.cream.ksp.testing.poet.clazz
import me.tbsten.cream.ksp.testing.poet.dataClass
import me.tbsten.cream.ksp.testing.poet.labels
import me.tbsten.cream.ksp.testing.poet.plusDeclarations
import me.tbsten.cream.ksp.testing.poet.snapshotScenarios

private fun singlePropScenario(prop: Prop): SnapshotScenario =
    combinedInto(
        target =
            dataClass(
                name = "Target",
                prop,
                Prop(
                    name = "extra",
                    type = INT,
                ),
            ),
        dataClass(
            name = "SourceA",
            prop,
        ),
        dataClass(
            name = "SourceB",
            Prop(
                name = "extra",
                type = INT,
            ),
        ),
    )

internal fun propertyShapeScenarios(): Generator<SnapshotScenario> =
    Generator.snapshotScenarios(
        "zeroProps" labels
            combinedInto(
                target = clazz("Target"),
                clazz("SourceA"),
                clazz("SourceB"),
            ),
        "stringProp" labels singlePropScenario(Prop("name")),
        "mixedPrimitives" labels
            combinedInto(
                target =
                    dataClass(
                        name = "Target",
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
                dataClass(
                    name = "SourceA",
                    Prop("name"),
                    Prop(
                        name = "age",
                        type = INT,
                    ),
                ),
                dataClass(
                    name = "SourceB",
                    Prop(
                        name = "active",
                        type = BOOLEAN,
                    ),
                    Prop(
                        name = "score",
                        type = DOUBLE,
                    ),
                ),
            ),
        "nullableProp" labels
            singlePropScenario(
                Prop(
                    name = "name",
                    type = STRING.copy(nullable = true),
                ),
            ),
        "collectionProp" labels
            singlePropScenario(
                Prop(
                    name = "tags",
                    type = LIST.parameterizedBy(STRING),
                ),
            ),
        "customTypeProp" labels
            combinedInto(
                target =
                    dataClass(
                        name = "Target",
                        Prop(
                            name = "data",
                            type = classNameOf("Data"),
                        ),
                        Prop(
                            name = "extra",
                            type = INT,
                        ),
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
                        name = "extra",
                        type = INT,
                    ),
                ),
            ).plusDeclarations(
                dataClass(
                    name = "Data",
                    Prop("value"),
                ),
            ),
    )
