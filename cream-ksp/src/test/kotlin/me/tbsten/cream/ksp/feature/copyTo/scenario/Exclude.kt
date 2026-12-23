package me.tbsten.cream.ksp.feature.copyTo.scenario

import com.squareup.kotlinpoet.AnnotationSpec
import com.squareup.kotlinpoet.FunSpec
import com.squareup.kotlinpoet.INT
import com.squareup.kotlinpoet.KModifier.DATA
import com.squareup.kotlinpoet.ParameterSpec
import com.squareup.kotlinpoet.PropertySpec
import com.squareup.kotlinpoet.STRING
import com.squareup.kotlinpoet.TypeSpec
import com.squareup.kotlinpoet.TypeVariableName
import me.tbsten.cream.CopyTo
import me.tbsten.cream.ksp.testing.generator.Generator
import me.tbsten.cream.ksp.testing.poet.Prop
import me.tbsten.cream.ksp.testing.poet.SnapshotScenario
import me.tbsten.cream.ksp.testing.poet.classNameOf
import me.tbsten.cream.ksp.testing.poet.dataClass
import me.tbsten.cream.ksp.testing.poet.labels
import me.tbsten.cream.ksp.testing.poet.snapshotScenarios

/** 同じプロパティに `@CopyTo.Map` と `@CopyTo.Exclude` の両方が付いた `Source`。 */
private fun mapAndExcludeOwner(): TypeSpec =
    TypeSpec
        .classBuilder("Source")
        .addModifiers(DATA)
        .primaryConstructor(
            FunSpec
                .constructorBuilder()
                .addParameter(
                    ParameterSpec
                        .builder(
                            name = "sourceName",
                            type = STRING,
                        ).addAnnotation(mapAnno("targetName"))
                        .addAnnotation(EXCLUDE)
                        .build(),
                ).addParameter(
                    name = "shared",
                    type = STRING,
                ).build(),
        ).addProperty(
            PropertySpec
                .builder(
                    name = "sourceName",
                    type = STRING,
                ).initializer("sourceName")
                .build(),
        ).addProperty(
            PropertySpec
                .builder(
                    name = "shared",
                    type = STRING,
                ).initializer("shared")
                .build(),
        ).build()

internal fun excludeScenarios(): Generator<SnapshotScenario> {
    val t = TypeVariableName("T")
    return Generator.snapshotScenarios(
        "excludedProperty" labels
            copyTo(
                source =
                    dataClass(
                        name = "Source",
                        Prop("name"),
                        Prop(
                            name = "count",
                            type = INT,
                            paramAnnotation = EXCLUDE,
                        ),
                    ),
                target =
                    dataClass(
                        name = "Target",
                        Prop("name"),
                        Prop(
                            name = "count",
                            type = INT,
                        ),
                    ),
            ),
        "excludeNoEffect" labels
            copyTo(
                source =
                    dataClass(
                        name = "Source",
                        Prop("name"),
                        Prop(
                            name = "sourceOnly",
                            type = INT,
                            paramAnnotation = EXCLUDE,
                        ),
                    ),
                target =
                    dataClass(
                        name = "Target",
                        Prop("name"),
                    ),
            ),
        "genericExclude" labels
            copyTo(
                source =
                    dataClass(
                        name = "Source",
                        Prop("name"),
                        Prop(
                            name = "item",
                            type = t,
                            paramAnnotation = EXCLUDE,
                        ),
                        typeVariables = listOf(t),
                    ),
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
            ),
        "nullableExclude" labels
            copyTo(
                source =
                    dataClass(
                        name = "Source",
                        Prop(
                            name = "note",
                            type = STRING.copy(nullable = true),
                            paramAnnotation = EXCLUDE,
                        ),
                    ),
                target =
                    dataClass(
                        name = "Target",
                        Prop(
                            name = "note",
                            type = STRING.copy(nullable = true),
                        ),
                    ),
            ),
        "allParamsExcluded" labels
            copyTo(
                source =
                    dataClass(
                        name = "Source",
                        Prop(
                            name = "name",
                            paramAnnotation = EXCLUDE,
                        ),
                        Prop(
                            name = "count",
                            type = INT,
                            paramAnnotation = EXCLUDE,
                        ),
                    ),
                target =
                    dataClass(
                        name = "Target",
                        Prop("name"),
                        Prop(
                            name = "count",
                            type = INT,
                        ),
                    ),
            ),
        "mapAndExclude" labels
            copyTo(
                source = mapAndExcludeOwner(),
                target =
                    dataClass(
                        name = "Target",
                        Prop("targetName"),
                        Prop("shared"),
                    ),
            ),
    )
}
