package me.tbsten.cream.ksp.feature.copyMapping.scenario

import com.squareup.kotlinpoet.CodeBlock
import com.squareup.kotlinpoet.MemberName
import me.tbsten.cream.ksp.testing.generator.Generator
import me.tbsten.cream.ksp.testing.poet.Prop
import me.tbsten.cream.ksp.testing.poet.SnapshotScenario
import me.tbsten.cream.ksp.testing.poet.dataClass
import me.tbsten.cream.ksp.testing.poet.labels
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
            copyMapping(
                holder = mappingHolder(),
                source = source,
                target = target,
                funName = literal("toTargetModel"),
            ),
        "tokenFunName" labels
            copyMapping(
                holder = mappingHolder(),
                source = source,
                target = target,
                funName = prefixedToken("to"),
            ),
        "tokenFunNameReversible" labels
            copyMapping(
                holder = mappingHolder(),
                source = source,
                target = target,
                canReverse = true,
                funName = prefixedToken("to"),
            ),
        "literalFunNameReversibleRejected" labels
            copyMapping(
                holder = mappingHolder(),
                source = source,
                target = target,
                canReverse = true,
                funName = literal("toModel"),
            ),
    )
}
