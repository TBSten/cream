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

/** Visibility of the value class constructor and of its underlying property. */
internal fun valueClassVisibilityScenarios(): Generator<SnapshotScenario> =
    Generator.snapshotScenarios(
        // A private value class constructor cannot be called from generated code: id stays
        // required + warning.
        "privateConstructorSkipsWrap" labels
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
            ).plusDeclarations(
                valueClass(
                    name = "DomainId",
                    constructorVisibility = KModifier.PRIVATE,
                ),
            ),
        // An internal constructor in the SAME compilation is callable: id wraps normally.
        "internalConstructorWraps" labels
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
            ).plusDeclarations(
                valueClass(
                    name = "DomainId",
                    constructorVisibility = KModifier.INTERNAL,
                ),
            ),
        // A private underlying property cannot be read from generated code: id stays required + warning.
        "privateUnderlyingSkipsUnwrap" labels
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
                    propertyVisibility = KModifier.PRIVATE,
                ),
            ),
    )
