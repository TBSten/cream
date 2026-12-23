package me.tbsten.cream.ksp.feature.combineMapping.scenario

import com.squareup.kotlinpoet.COMPARABLE
import com.squareup.kotlinpoet.ParameterizedTypeName.Companion.parameterizedBy
import com.squareup.kotlinpoet.TypeVariableName
import me.tbsten.cream.ksp.testing.generator.Generator
import me.tbsten.cream.ksp.testing.poet.Prop
import me.tbsten.cream.ksp.testing.poet.SnapshotScenario
import me.tbsten.cream.ksp.testing.poet.dataClass
import me.tbsten.cream.ksp.testing.poet.labels
import me.tbsten.cream.ksp.testing.poet.snapshotScenarios

private val taggedPartnerSource =
    dataClass(
        name = "SourceB",
        Prop("tag"),
    )

internal fun genericsScenarios(): Generator<SnapshotScenario> {
    val t = TypeVariableName("T")
    val boundedT =
        TypeVariableName(
            name = "T",
            COMPARABLE.parameterizedBy(TypeVariableName("T")),
        )
    return Generator.snapshotScenarios(
        "targetOnlyTypeParam" labels
            combineMapping(
                holder = mappingHolder(),
                sources =
                    listOf(
                        dataClass(
                            name = "SourceA",
                            Prop("name"),
                        ),
                        taggedPartnerSource,
                    ),
                target =
                    dataClass(
                        name = "Target",
                        Prop("name"),
                        Prop("tag"),
                        Prop(
                            name = "item",
                            type = t,
                        ),
                        typeVariables = listOf(t),
                    ),
            ),
        "sourceOnlyTypeParam" labels
            combineMapping(
                holder = mappingHolder(),
                sources =
                    listOf(
                        dataClass(
                            name = "SourceA",
                            Prop(
                                name = "item",
                                type = t,
                            ),
                            typeVariables = listOf(t),
                        ),
                        taggedPartnerSource,
                    ),
                target =
                    dataClass(
                        name = "Target",
                        Prop("tag"),
                    ),
            ),
        "sharedTypeParam" labels
            combineMapping(
                holder = mappingHolder(),
                sources =
                    listOf(
                        dataClass(
                            name = "SourceA",
                            Prop(
                                name = "item",
                                type = t,
                            ),
                            typeVariables = listOf(t),
                        ),
                        taggedPartnerSource,
                    ),
                target =
                    dataClass(
                        name = "Target",
                        Prop(
                            name = "item",
                            type = t,
                        ),
                        Prop("tag"),
                        typeVariables = listOf(t),
                    ),
            ),
        "boundedTypeParam" labels
            combineMapping(
                holder = mappingHolder(),
                sources =
                    listOf(
                        dataClass(
                            name = "SourceA",
                            Prop(
                                name = "item",
                                type = boundedT,
                            ),
                            typeVariables = listOf(boundedT),
                        ),
                        taggedPartnerSource,
                    ),
                target =
                    dataClass(
                        name = "Target",
                        Prop(
                            name = "item",
                            type = boundedT,
                        ),
                        Prop("tag"),
                        typeVariables = listOf(boundedT),
                    ),
            ),
    )
}
