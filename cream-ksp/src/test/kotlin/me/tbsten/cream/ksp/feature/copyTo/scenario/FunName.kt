package me.tbsten.cream.ksp.feature.copyTo.scenario

import com.squareup.kotlinpoet.CodeBlock
import com.squareup.kotlinpoet.FunSpec
import com.squareup.kotlinpoet.KModifier.DATA
import com.squareup.kotlinpoet.KModifier.OVERRIDE
import com.squareup.kotlinpoet.KModifier.SEALED
import com.squareup.kotlinpoet.MemberName
import com.squareup.kotlinpoet.PropertySpec
import com.squareup.kotlinpoet.STRING
import com.squareup.kotlinpoet.TypeSpec
import me.tbsten.cream.ksp.testing.generator.Generator
import me.tbsten.cream.ksp.testing.poet.Prop
import me.tbsten.cream.ksp.testing.poet.SnapshotScenario
import me.tbsten.cream.ksp.testing.poet.classNameOf
import me.tbsten.cream.ksp.testing.poet.containing
import me.tbsten.cream.ksp.testing.poet.dataClass
import me.tbsten.cream.ksp.testing.poet.labels
import me.tbsten.cream.ksp.testing.poet.sealedInterface
import me.tbsten.cream.ksp.testing.poet.snapshotScenarios

private val copyTargetSimpleName =
    MemberName(
        packageName = "me.tbsten.cream",
        simpleName = "CopyTargetSimpleName",
    )

private fun literal(name: String): CodeBlock =
    CodeBlock.of(
        format = "%S",
        name,
    )

private fun prefixedToken(prefix: String): CodeBlock =
    CodeBlock.of(
        format = "%S + %M",
        prefix,
        copyTargetSimpleName,
    )

private fun sealedTarget(): TypeSpec =
    sealedInterface(
        name = "Target",
        "name",
    ).containing(
        sealedTargetLeaf(
            name = "Done",
            parent = classNameOf("Target"),
        ),
        sealedTargetLeaf(
            name = "Loading",
            parent = classNameOf("Target"),
        ),
    )

internal fun funNameScenarios(): Generator<SnapshotScenario> {
    val source =
        dataClass(
            name = "Source",
            Prop("name"),
        )
    val target =
        dataClass(
            name = "Target",
            Prop("name"),
        )
    return Generator.snapshotScenarios(
        "literalFunName" labels
            copyTo(
                source = source,
                target = target,
                funName = literal("toState"),
            ),
        "tokenFunName" labels
            copyTo(
                source = source,
                target = target,
                funName = prefixedToken("to"),
            ),
        "literalFunNameSealedRejected" labels
            copyTo(
                source = source,
                target = sealedTarget(),
                funName = literal("toState"),
            ),
    )
}
