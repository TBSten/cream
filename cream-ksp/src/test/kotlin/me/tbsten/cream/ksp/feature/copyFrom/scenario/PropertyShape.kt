package me.tbsten.cream.ksp.feature.copyFrom.scenario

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

private fun samePropsScenario(vararg props: Prop): SnapshotScenario =
    copyFrom(
        target =
            dataClass(
                name = "Target",
                *props,
            ),
        source =
            dataClass(
                name = "Source",
                *props,
            ),
    )

internal fun propertyShapeScenarios(): Generator<SnapshotScenario> =
    Generator.snapshotScenarios(
        "zeroProps" labels
            copyFrom(
                target = clazz("Target"),
                source = clazz("Source"),
            ),
        "stringProp" labels samePropsScenario(Prop("name")),
        "mixedPrimitives" labels
            samePropsScenario(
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
        "nullableProp" labels
            samePropsScenario(
                Prop(
                    name = "name",
                    type = STRING.copy(nullable = true),
                ),
            ),
        "collectionProp" labels
            samePropsScenario(
                Prop(
                    name = "tags",
                    type = LIST.parameterizedBy(STRING),
                ),
            ),
        "customTypeProp" labels
            copyFrom(
                target =
                    dataClass(
                        name = "Target",
                        Prop(
                            name = "data",
                            type = classNameOf("Data"),
                        ),
                    ),
                source =
                    dataClass(
                        name = "Source",
                        Prop(
                            name = "data",
                            type = classNameOf("Data"),
                        ),
                    ),
            ).plusDeclarations(
                dataClass(
                    name = "Data",
                    Prop("value"),
                ),
            ),
    )
