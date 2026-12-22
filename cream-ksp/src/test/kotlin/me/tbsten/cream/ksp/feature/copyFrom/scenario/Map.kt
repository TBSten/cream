package me.tbsten.cream.ksp.feature.copyFrom.scenario

import com.squareup.kotlinpoet.AnnotationSpec
import me.tbsten.cream.CopyFrom
import me.tbsten.cream.CopyTo
import me.tbsten.cream.ksp.testing.generator.Generator
import me.tbsten.cream.ksp.testing.poet.Prop
import me.tbsten.cream.ksp.testing.poet.SnapshotScenario
import me.tbsten.cream.ksp.testing.poet.dataClass
import me.tbsten.cream.ksp.testing.poet.snapshotScenarios

private fun mapAnno(vararg sourcePropertyNames: String): AnnotationSpec =
    AnnotationSpec
        .builder(CopyFrom.Map::class)
        .apply {
            sourcePropertyNames.forEach {
                addMember(
                    "%S",
                    it,
                )
            }
        }.build()

internal fun mapScenarios(): Generator<SnapshotScenario> =
    Generator.snapshotScenarios(
        "propertyMapping" to
            copyFrom(
                target =
                    dataClass(
                        name = "Target",
                        Prop(
                            name = "targetName",
                            paramAnnotation = mapAnno("sourceName"),
                        ),
                        Prop("shared"),
                    ),
                source =
                    dataClass(
                        name = "Source",
                        Prop("sourceName"),
                        Prop("shared"),
                    ),
            ),
        "mapToNonexistentProperty" to
            copyFrom(
                target =
                    dataClass(
                        name = "Target",
                        Prop(
                            name = "targetName",
                            paramAnnotation = mapAnno("missingSource"),
                        ),
                        Prop("shared"),
                    ),
                source =
                    dataClass(
                        name = "Source",
                        Prop("sourceName"),
                        Prop("shared"),
                    ),
            ),
        "mapOverridesNameMatch" to
            copyFrom(
                target =
                    dataClass(
                        name = "Target",
                        Prop(
                            name = "alpha",
                            paramAnnotation = mapAnno("beta"),
                        ),
                    ),
                source =
                    dataClass(
                        name = "Source",
                        Prop("alpha"),
                        Prop("beta"),
                    ),
            ),
        // A .Map belonging to a DIFFERENT annotation must not remap this generation: the lookup
        // is scoped per GenerateSourceAnnotation, so the @CopyTo.Map on the source parameter
        // leaves targetName without an auto-copy default here.
        "copyToMapOnSourceDoesNotApply" to
            copyFrom(
                target =
                    dataClass(
                        name = "Target",
                        Prop("targetName"),
                        Prop("shared"),
                    ),
                source =
                    dataClass(
                        name = "Source",
                        Prop(
                            name = "sourceName",
                            paramAnnotation = copyToMapAnno("targetName"),
                        ),
                        Prop("shared"),
                    ),
            ),
    )

private fun copyToMapAnno(vararg targetPropertyNames: String): AnnotationSpec =
    AnnotationSpec
        .builder(CopyTo.Map::class)
        .apply {
            targetPropertyNames.forEach {
                addMember(
                    "%S",
                    it,
                )
            }
        }.build()
