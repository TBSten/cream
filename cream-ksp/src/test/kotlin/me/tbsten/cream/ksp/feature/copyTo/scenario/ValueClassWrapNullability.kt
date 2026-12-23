package me.tbsten.cream.ksp.feature.copyTo.scenario

import com.squareup.kotlinpoet.ANY
import com.squareup.kotlinpoet.AnnotationSpec
import com.squareup.kotlinpoet.INT
import com.squareup.kotlinpoet.KModifier
import com.squareup.kotlinpoet.STRING
import com.squareup.kotlinpoet.TypeAliasSpec
import me.tbsten.cream.CopyTo
import me.tbsten.cream.ksp.testing.generator.Generator
import me.tbsten.cream.ksp.testing.generator.clazz.GeneratedPackage
import me.tbsten.cream.ksp.testing.poet.Prop
import me.tbsten.cream.ksp.testing.poet.SnapshotScenario
import me.tbsten.cream.ksp.testing.poet.classNameOf
import me.tbsten.cream.ksp.testing.poet.dataClass
import me.tbsten.cream.ksp.testing.poet.inputFileSpec
import me.tbsten.cream.ksp.testing.poet.labels
import me.tbsten.cream.ksp.testing.poet.plusDeclarations
import me.tbsten.cream.ksp.testing.poet.snapshotScenarios
import me.tbsten.cream.ksp.testing.poet.valueClass

private val NULLABLE_STRING = STRING.copy(nullable = true)

/** Every nullability cell (source / target / underlying) of the wrap direction. */
internal fun valueClassWrapNullabilityScenarios(): Generator<SnapshotScenario> =
    Generator.snapshotScenarios(
        // String -> DomainId?: the non-null wrap upcasts into the nullable parameter.
        "wrapIntoNullableTarget" labels
            copyTo(
                source =
                    dataClass(
                        name = "Source",
                        Prop("id"),
                        Prop("name"),
                    ),
                target =
                    dataClass(
                        name = "Target",
                        Prop(
                            name = "id",
                            type = NULLABLE_DOMAIN_ID,
                        ),
                        Prop("name"),
                    ),
            ).plusDeclarations(valueClass("DomainId")),
        // String? -> DomainId?: id gets `= this.id?.let { DomainId(it) }`.
        "wrapFromNullableSourceIntoNullableTarget" labels
            copyTo(
                source =
                    dataClass(
                        name = "Source",
                        Prop(
                            name = "id",
                            type = NULLABLE_STRING,
                        ),
                        Prop("name"),
                    ),
                target =
                    dataClass(
                        name = "Target",
                        Prop(
                            name = "id",
                            type = NULLABLE_DOMAIN_ID,
                        ),
                        Prop("name"),
                    ),
            ).plusDeclarations(valueClass("DomainId")),
        // String? -> DomainId (non-null): unsound (null cannot wrap), id stays required + warning.
        "wrapFromNullableSourceIntoNonNullTarget" labels
            copyTo(
                source =
                    dataClass(
                        name = "Source",
                        Prop(
                            name = "id",
                            type = NULLABLE_STRING,
                        ),
                        Prop("name"),
                    ),
                target =
                    dataClass(
                        name = "Target",
                        Prop(
                            name = "id",
                            type = DOMAIN_ID,
                        ),
                        Prop("name"),
                    ),
            ).plusDeclarations(valueClass("DomainId")),
        // DomainId(value: String?): a nullable source feeds the nullable underlying directly,
        // `= DomainId(this.id)` even into a non-null parameter.
        "wrapNullableUnderlyingFromNullableSource" labels
            copyTo(
                source =
                    dataClass(
                        name = "Source",
                        Prop(
                            name = "id",
                            type = NULLABLE_STRING,
                        ),
                        Prop("name"),
                    ),
                target =
                    dataClass(
                        name = "Target",
                        Prop(
                            name = "id",
                            type = DOMAIN_ID,
                        ),
                        Prop("name"),
                    ),
            ).plusDeclarations(
                valueClass(
                    name = "DomainId",
                    underlyingType = NULLABLE_STRING,
                ),
            ),
    )
