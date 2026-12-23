package me.tbsten.cream.ksp.feature.combineMapping.scenario

import com.squareup.kotlinpoet.CodeBlock
import com.squareup.kotlinpoet.INT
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

private val sources =
    listOf(
        dataClass(
            name = "SourceA",
            Prop("name"),
        ),
        partnerSource,
    )

private val target =
    dataClass(
        name = "Target",
        Prop("name"),
        Prop(
            name = "extra",
            type = INT,
        ),
    )

internal fun funNameScenarios(): Generator<SnapshotScenario> =
    Generator.snapshotScenarios(
        "literalFunName" labels
            combineMapping(
                holder = mappingHolder(),
                sources = sources,
                target = target,
                funName = literal("toCombinedModel"),
            ),
        "tokenFunName" labels
            combineMapping(
                holder = mappingHolder(),
                sources = sources,
                target = target,
                funName = prefixedToken("to"),
            ),
    )
