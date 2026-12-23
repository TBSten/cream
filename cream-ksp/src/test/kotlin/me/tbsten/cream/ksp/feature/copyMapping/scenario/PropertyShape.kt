package me.tbsten.cream.ksp.feature.copyMapping.scenario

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
    copyMapping(
        holder = mappingHolder(),
        source =
            dataClass(
                name = "Source",
                *props,
            ),
        target =
            dataClass(
                name = "Target",
                *props,
            ),
    )

internal fun propertyShapeScenarios(): Generator<SnapshotScenario> =
    Generator.snapshotScenarios(
        "zeroProps" labels
            copyMapping(
                holder = mappingHolder(),
                source = clazz("Source"),
                target = clazz("Target"),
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
            copyMapping(
                holder = mappingHolder(),
                source =
                    dataClass(
                        name = "Source",
                        Prop(
                            name = "data",
                            type = classNameOf("Data"),
                        ),
                    ),
                target =
                    dataClass(
                        name = "Target",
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
