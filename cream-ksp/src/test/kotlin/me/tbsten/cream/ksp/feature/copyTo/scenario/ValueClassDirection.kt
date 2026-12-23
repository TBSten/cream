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

/** Which direction converts: the plain wrap / unwrap, pairs that never convert, and the pair where both directions apply. */
internal fun valueClassDirectionScenarios(): Generator<SnapshotScenario> =
    Generator.snapshotScenarios(
        // String -> DomainId(value: String): id gets `= DomainId(this.id)`.
        "wrapIntoValueClass" labels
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
                            type = DOMAIN_ID,
                        ),
                        Prop("name"),
                    ),
            ).plusDeclarations(valueClass("DomainId")),
        // DomainId(value: String) -> String: id gets `= this.id.value`.
        "unwrapFromValueClass" labels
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
            ).plusDeclarations(valueClass("DomainId")),
        // Source `id: Int` vs DomainId(value: String): underlying type mismatch, id stays required.
        "underlyingTypeMismatch" labels
            copyTo(
                source =
                    dataClass(
                        name = "Source",
                        Prop(
                            name = "id",
                            type = INT,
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
        // typealias DomainIdAlias = DomainId as the parameter type: the wrap constructor call
        // renders the RESOLVED class (`DomainId(this.id)`), not the alias.
        "typealiasTarget" labels
            SnapshotScenario(
                listOf(
                    inputFileSpec(
                        packageName = GeneratedPackage,
                        dataClass(
                            name = "Source",
                            Prop("id"),
                            Prop("name"),
                        ).withCopyTo(classNameOf("Target")),
                        dataClass(
                            name = "Target",
                            Prop(
                                name = "id",
                                type = classNameOf("DomainIdAlias"),
                            ),
                            Prop("name"),
                        ),
                        valueClass("DomainId"),
                    ).toBuilder()
                        .addTypeAlias(
                            TypeAliasSpec
                                .builder(
                                    name = "DomainIdAlias",
                                    type = DOMAIN_ID,
                                ).build(),
                        ).build(),
                ),
            ),
        // Holder(wrapper: Wrapper) -> Wrapper(raw: Any): BOTH directions apply (unwrap extracts
        // the exact Wrapper, wrap would box the Holder into Any) — unwrap wins deterministically,
        // `= this.item.wrapper`.
        "unwrapWinsOverWrap" labels
            copyTo(
                source =
                    dataClass(
                        name = "Source",
                        Prop(
                            name = "item",
                            type = classNameOf("Holder"),
                        ),
                        Prop("name"),
                    ),
                target =
                    dataClass(
                        name = "Target",
                        Prop(
                            name = "item",
                            type = classNameOf("Wrapper"),
                        ),
                        Prop("name"),
                    ),
            ).plusDeclarations(
                valueClass(
                    name = "Wrapper",
                    underlyingType = ANY,
                    underlyingName = "raw",
                ),
                valueClass(
                    name = "Holder",
                    underlyingType = classNameOf("Wrapper"),
                    underlyingName = "wrapper",
                ),
            ),
        // Two DIFFERENT value classes over the same underlying: unwrap + re-wrap is never mixed,
        // id stays required.
        "differentValueClassesMismatch" labels
            copyTo(
                source =
                    dataClass(
                        name = "Source",
                        Prop(
                            name = "id",
                            type = classNameOf("SourceId"),
                        ),
                        Prop("name"),
                    ),
                target =
                    dataClass(
                        name = "Target",
                        Prop(
                            name = "id",
                            type = classNameOf("TargetId"),
                        ),
                        Prop("name"),
                    ),
            ).plusDeclarations(
                valueClass("SourceId"),
                valueClass("TargetId"),
            ),
    )
