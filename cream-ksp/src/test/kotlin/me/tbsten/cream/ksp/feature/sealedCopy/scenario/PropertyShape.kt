package me.tbsten.cream.ksp.feature.sealedCopy.scenario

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

private fun matchedPropsScenario(vararg props: Prop): SnapshotScenario =
    sealedCopy(
        sealedInterfaceParent(
            name = "Source",
            abstractProps = props.toList(),
            children =
                listOf(
                    childClass(
                        name = "Child",
                        parent = classNameOf("Source"),
                        overrides = props.toList(),
                    ),
                ),
        ),
    )

internal fun propertyShapeScenarios(): Generator<SnapshotScenario> =
    Generator.snapshotScenarios(
        "stringProp" to matchedPropsScenario(Prop("name")),
        "mixedPrimitives" to
            matchedPropsScenario(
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
            matchedPropsScenario(
                Prop(
                    name = "name",
                    type = STRING.copy(nullable = true),
                ),
            ),
        "collectionProp" to
            matchedPropsScenario(
                Prop(
                    name = "tags",
                    type = LIST.parameterizedBy(STRING),
                ),
            ),
        "customTypeProp" to
            sealedCopy(
                sealedParent =
                    sealedInterfaceParent(
                        name = "Source",
                        abstractProps =
                            listOf(
                                Prop(
                                    name = "data",
                                    type = classNameOf("Data"),
                                ),
                            ),
                        children =
                            listOf(
                                childClass(
                                    name = "Child",
                                    parent = classNameOf("Source"),
                                    overrides =
                                        listOf(
                                            Prop(
                                                name = "data",
                                                type = classNameOf("Data"),
                                            ),
                                        ),
                                ),
                            ),
                    ),
                dataClass(
                    name = "Data",
                    Prop("value"),
                ),
            ),
    )
