package me.tbsten.cream.ksp.feature.combineTo.scenario

import com.squareup.kotlinpoet.CodeBlock
import com.squareup.kotlinpoet.INT
import com.squareup.kotlinpoet.MemberName
import me.tbsten.cream.ksp.testing.generator.Generator
import me.tbsten.cream.ksp.testing.poet.Prop
import me.tbsten.cream.ksp.testing.poet.SnapshotScenario
import me.tbsten.cream.ksp.testing.poet.classNameOf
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

private fun twoTargets(funName: CodeBlock): SnapshotScenario =
    SnapshotScenario(
        dataClass(
            name = "SourceA",
            Prop("name"),
        ).withCombineTo(
            classNameOf("TargetA"),
            classNameOf("TargetB"),
            funName = funName,
        ),
        dataClass(
            name = "SourceB",
            Prop(
                name = "extra",
                type = INT,
            ),
        ).withCombineTo(
            classNameOf("TargetA"),
            classNameOf("TargetB"),
            funName = funName,
        ),
        dataClass(
            name = "TargetA",
            Prop("name"),
            Prop(
                name = "extra",
                type = INT,
            ),
        ),
        dataClass(
            name = "TargetB",
            Prop("name"),
            Prop(
                name = "extra",
                type = INT,
            ),
        ),
    )

private fun singleTarget(funName: CodeBlock): SnapshotScenario =
    combinedInto(
        target =
            dataClass(
                name = "Target",
                Prop("name"),
                Prop(
                    name = "extra",
                    type = INT,
                ),
            ),
        dataClass(
            name = "SourceA",
            Prop("name"),
        ),
        dataClass(
            name = "SourceB",
            Prop(
                name = "extra",
                type = INT,
            ),
        ),
        funName = funName,
    )

internal fun funNameScenarios(): Generator<SnapshotScenario> =
    Generator.snapshotScenarios(
        "literalFunName" labels singleTarget(literal("toTargetState")),
        "tokenFunName" labels singleTarget(prefixedToken("to")),
        "tokenFunNameMultiTarget" labels twoTargets(prefixedToken("to")),
        "literalFunNameMultiTargetRejected" labels twoTargets(literal("toTarget")),
    )
