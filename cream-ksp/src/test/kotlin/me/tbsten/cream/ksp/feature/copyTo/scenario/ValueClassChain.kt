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

/** Value classes that wrap another value class. */
internal fun valueClassChainScenarios(): Generator<SnapshotScenario> =
    Generator.snapshotScenarios(
        // String -> UserId(rawId: RawId(value: String)): id gets `= UserId(RawId(this.id))`.
        "chainedWrap" labels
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
                            type = classNameOf("UserId"),
                        ),
                        Prop("name"),
                    ),
            ).plusDeclarations(
                valueClass("RawId"),
                valueClass(
                    name = "UserId",
                    underlyingType = classNameOf("RawId"),
                    underlyingName = "rawId",
                ),
            ),
        // UserId(rawId: RawId(value: String)) -> String: id gets `= this.id.rawId.value`.
        "chainedUnwrap" labels
            copyTo(
                source =
                    dataClass(
                        name = "Source",
                        Prop(
                            name = "id",
                            type = classNameOf("UserId"),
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
                valueClass("RawId"),
                valueClass(
                    name = "UserId",
                    underlyingType = classNameOf("RawId"),
                    underlyingName = "rawId",
                ),
            ),
        // String? -> UserId?: the chain wraps inside the safe call, `= this.id?.let { UserId(RawId(it)) }`.
        "chainedWrapFromNullableSourceIntoNullableTarget" labels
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
                            type = classNameOf("UserId").copy(nullable = true),
                        ),
                        Prop("name"),
                    ),
            ).plusDeclarations(
                valueClass("RawId"),
                valueClass(
                    name = "UserId",
                    underlyingType = classNameOf("RawId"),
                    underlyingName = "rawId",
                ),
            ),
    )
