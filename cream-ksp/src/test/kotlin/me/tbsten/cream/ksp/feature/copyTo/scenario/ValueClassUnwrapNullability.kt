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

/** Every nullability cell (source / target / underlying) of the unwrap direction. */
internal fun valueClassUnwrapNullabilityScenarios(): Generator<SnapshotScenario> =
    Generator.snapshotScenarios(
        // DomainId -> String?: the non-null unwrap upcasts into the nullable parameter.
        "unwrapIntoNullableTarget" labels
            copyTo(
                source =
                    dataClass(
                        name = "Source",
                        Prop(
                            name = "id",
                            type = DOMAIN_ID,
                        ),
                        Prop("name"),
                    ),
                target =
                    dataClass(
                        name = "Target",
                        Prop(
                            name = "id",
                            type = NULLABLE_STRING,
                        ),
                        Prop("name"),
                    ),
            ).plusDeclarations(valueClass("DomainId")),
        // DomainId? -> String?: id gets `= this.id?.value`.
        "unwrapFromNullableSourceIntoNullableTarget" labels
            copyTo(
                source =
                    dataClass(
                        name = "Source",
                        Prop(
                            name = "id",
                            type = NULLABLE_DOMAIN_ID,
                        ),
                        Prop("name"),
                    ),
                target =
                    dataClass(
                        name = "Target",
                        Prop(
                            name = "id",
                            type = NULLABLE_STRING,
                        ),
                        Prop("name"),
                    ),
            ).plusDeclarations(valueClass("DomainId")),
        // DomainId? -> String (non-null): `this.id?.value` is nullable, id stays required + warning.
        "unwrapFromNullableSourceIntoNonNullTarget" labels
            copyTo(
                source =
                    dataClass(
                        name = "Source",
                        Prop(
                            name = "id",
                            type = NULLABLE_DOMAIN_ID,
                        ),
                        Prop("name"),
                    ),
                target =
                    dataClass(
                        name = "Target",
                        Prop("id"),
                        Prop("name"),
                    ),
            ).plusDeclarations(valueClass("DomainId")),
        // DomainId(value: String?) -> String?: unwrapping yields the nullable underlying, `= this.id.value`.
        "unwrapNullableUnderlyingIntoNullableTarget" labels
            copyTo(
                source =
                    dataClass(
                        name = "Source",
                        Prop(
                            name = "id",
                            type = DOMAIN_ID,
                        ),
                        Prop("name"),
                    ),
                target =
                    dataClass(
                        name = "Target",
                        Prop(
                            name = "id",
                            type = NULLABLE_STRING,
                        ),
                        Prop("name"),
                    ),
            ).plusDeclarations(
                valueClass(
                    name = "DomainId",
                    underlyingType = NULLABLE_STRING,
                ),
            ),
        // DomainId(value: String?) -> String (non-null): the unwrapped value is nullable, id stays
        // required + warning.
        "unwrapNullableUnderlyingIntoNonNullTarget" labels
            copyTo(
                source =
                    dataClass(
                        name = "Source",
                        Prop(
                            name = "id",
                            type = DOMAIN_ID,
                        ),
                        Prop("name"),
                    ),
                target =
                    dataClass(
                        name = "Target",
                        Prop("id"),
                        Prop("name"),
                    ),
            ).plusDeclarations(
                valueClass(
                    name = "DomainId",
                    underlyingType = NULLABLE_STRING,
                ),
            ),
    )
