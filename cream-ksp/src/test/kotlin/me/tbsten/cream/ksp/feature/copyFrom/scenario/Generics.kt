package me.tbsten.cream.ksp.feature.copyFrom.scenario

import com.squareup.kotlinpoet.COMPARABLE
import com.squareup.kotlinpoet.ParameterizedTypeName.Companion.parameterizedBy
import com.squareup.kotlinpoet.TypeVariableName
import me.tbsten.cream.ksp.testing.generator.Generator
import me.tbsten.cream.ksp.testing.poet.Prop
import me.tbsten.cream.ksp.testing.poet.SnapshotScenario
import me.tbsten.cream.ksp.testing.poet.dataClass
import me.tbsten.cream.ksp.testing.poet.labels
import me.tbsten.cream.ksp.testing.poet.snapshotScenarios

internal fun genericsScenarios(): Generator<SnapshotScenario> {
    val t = TypeVariableName("T")
    val boundedT =
        TypeVariableName(
            name = "T",
            COMPARABLE.parameterizedBy(TypeVariableName("T")),
        )
    return Generator.snapshotScenarios(
        "targetOnlyTypeParam" labels
            copyFrom(
                target =
                    dataClass(
                        name = "Target",
                        Prop("name"),
                        Prop(
                            name = "item",
                            type = t,
                        ),
                        typeVariables = listOf(t),
                    ),
                source =
                    dataClass(
                        name = "Source",
                        Prop("name"),
                    ),
            ),
        "sourceOnlyTypeParam" labels
            copyFrom(
                target =
                    dataClass(
                        name = "Target",
                        Prop("name"),
                    ),
                source =
                    dataClass(
                        name = "Source",
                        Prop(
                            name = "item",
                            type = t,
                        ),
                        typeVariables = listOf(t),
                    ),
            ),
        "sharedTypeParam" labels
            copyFrom(
                target =
                    dataClass(
                        name = "Target",
                        Prop(
                            name = "item",
                            type = t,
                        ),
                        typeVariables = listOf(t),
                    ),
                source =
                    dataClass(
                        name = "Source",
                        Prop(
                            name = "item",
                            type = t,
                        ),
                        typeVariables = listOf(t),
                    ),
            ),
        "boundedTypeParam" labels
            copyFrom(
                target =
                    dataClass(
                        name = "Target",
                        Prop(
                            name = "item",
                            type = boundedT,
                        ),
                        typeVariables = listOf(boundedT),
                    ),
                source =
                    dataClass(
                        name = "Source",
                        Prop(
                            name = "item",
                            type = boundedT,
                        ),
                        typeVariables = listOf(boundedT),
                    ),
            ),
    )
}
