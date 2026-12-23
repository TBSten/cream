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
import me.tbsten.cream.ksp.testing.poet.labels
import me.tbsten.cream.ksp.testing.poet.snapshotScenarios

private fun samePropsScenario(vararg props: Prop): SnapshotScenario =
    sealedCopy(
        sealedInterfaceParent(
            name = "Source",
            abstractProps = props.asList(),
            children =
                listOf(
                    childClass(
                        name = "Child",
                        parent = classNameOf("Source"),
                        overrides = props.asList(),
                    ),
                ),
        ),
    )

internal fun propertyShapeScenarios(): Generator<SnapshotScenario> =
    Generator.snapshotScenarios(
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
