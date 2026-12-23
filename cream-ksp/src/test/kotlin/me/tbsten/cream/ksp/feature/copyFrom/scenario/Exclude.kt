package me.tbsten.cream.ksp.feature.copyFrom.scenario

import com.squareup.kotlinpoet.AnnotationSpec
import com.squareup.kotlinpoet.FunSpec
import com.squareup.kotlinpoet.INT
import com.squareup.kotlinpoet.KModifier.DATA
import com.squareup.kotlinpoet.ParameterSpec
import com.squareup.kotlinpoet.PropertySpec
import com.squareup.kotlinpoet.STRING
import com.squareup.kotlinpoet.TypeSpec
import me.tbsten.cream.CopyFrom
import me.tbsten.cream.ksp.testing.generator.Generator
import me.tbsten.cream.ksp.testing.poet.Prop
import me.tbsten.cream.ksp.testing.poet.SnapshotScenario
import me.tbsten.cream.ksp.testing.poet.classNameOf
import me.tbsten.cream.ksp.testing.poet.dataClass
import me.tbsten.cream.ksp.testing.poet.labels
import me.tbsten.cream.ksp.testing.poet.snapshotScenarios

/** 同じプロパティに `@CopyFrom.Map` と `@CopyFrom.Exclude` の両方が付いた `Target`。 */
private fun mapAndExcludeOwner(): TypeSpec =
    TypeSpec
        .classBuilder("Target")
        .addModifiers(DATA)
        .primaryConstructor(
            FunSpec
                .constructorBuilder()
                .addParameter(
                    ParameterSpec
                        .builder(
                            name = "targetName",
                            type = STRING,
                        ).addAnnotation(mapAnno("sourceName"))
                        .addAnnotation(EXCLUDE)
                        .build(),
                ).addParameter(
                    name = "shared",
                    type = STRING,
                ).build(),
        ).addProperty(
            PropertySpec
                .builder(
                    name = "targetName",
                    type = STRING,
                ).initializer("targetName")
                .build(),
        ).addProperty(
            PropertySpec
                .builder(
                    name = "shared",
                    type = STRING,
                ).initializer("shared")
                .build(),
        ).build()

internal fun excludeScenarios(): Generator<SnapshotScenario> =
    Generator.snapshotScenarios(
        "excludedProperty" labels
            copyFrom(
                target =
                    dataClass(
                        name = "Target",
                        Prop("name"),
                        Prop(
                            name = "count",
                            type = INT,
                            paramAnnotation = EXCLUDE,
                        ),
                    ),
                source =
                    dataClass(
                        name = "Source",
                        Prop("name"),
                        Prop(
                            name = "count",
                            type = INT,
                        ),
                    ),
            ),
        "excludeNoEffect" labels
            copyFrom(
                target =
                    dataClass(
                        name = "Target",
                        Prop("name"),
                        Prop(
                            name = "targetOnly",
                            type = INT,
                            paramAnnotation = EXCLUDE,
                        ),
                    ),
                source =
                    dataClass(
                        name = "Source",
                        Prop("name"),
                    ),
            ),
        "mapAndExclude" labels
            copyFrom(
                target = mapAndExcludeOwner(),
                source =
                    dataClass(
                        name = "Source",
                        Prop("sourceName"),
                        Prop("shared"),
                    ),
            ),
    )
