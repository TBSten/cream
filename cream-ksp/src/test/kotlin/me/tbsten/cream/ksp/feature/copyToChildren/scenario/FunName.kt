package me.tbsten.cream.ksp.feature.copyToChildren.scenario

import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.CodeBlock
import com.squareup.kotlinpoet.KModifier.SEALED
import com.squareup.kotlinpoet.MemberName
import com.squareup.kotlinpoet.STRING
import com.squareup.kotlinpoet.TypeSpec
import me.tbsten.cream.ksp.testing.generator.Generator
import me.tbsten.cream.ksp.testing.poet.Prop
import me.tbsten.cream.ksp.testing.poet.SnapshotScenario
import me.tbsten.cream.ksp.testing.poet.classNameOf
import me.tbsten.cream.ksp.testing.poet.labels
import me.tbsten.cream.ksp.testing.poet.snapshotScenarios

private val copyTargetSimpleName =
    MemberName(
        packageName = "me.tbsten.cream",
        simpleName = "CopyTargetSimpleName",
    )
private val defaultCopyFunctionName =
    MemberName(
        packageName = "me.tbsten.cream",
        simpleName = "DefaultCopyFunctionName",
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

private fun suffixedDefault(suffix: String): CodeBlock =
    CodeBlock.of(
        format = "%M + %S",
        defaultCopyFunctionName,
        suffix,
    )

/** sealed parent with two concrete leaves — fans out to more than one per-leaf copy function. */
private fun twoLeafParent(): TypeSpec =
    sealedInterfaceParent(
        name = "Source",
        abstractProps = listOf(Prop("id")),
        children =
            listOf(
                childClass(
                    name = "Loading",
                    parent = classNameOf("Source"),
                    overrides = listOf(Prop("id")),
                ),
                childClass(
                    name = "Done",
                    parent = classNameOf("Source"),
                    overrides = listOf(Prop("id")),
                    extras =
                        listOf(
                            Prop(
                                name = "data",
                                type = STRING,
                            ),
                        ),
                ),
            ),
    )

/** sealed parent with exactly one concrete leaf — generates a single function, so a plain literal funName is fine. */
private fun singleLeafParent(): TypeSpec =
    sealedInterfaceParent(
        name = "Source",
        abstractProps = listOf(Prop("id")),
        children =
            listOf(
                childClass(
                    name = "Only",
                    parent = classNameOf("Source"),
                    overrides = listOf(Prop("id")),
                ),
            ),
    )

/**
 * sealed parent whose only direct child is itself sealed and has a single concrete leaf
 * (Source -> Source.Branch -> Source.Branch.Only). Only one function is generated, so a plain
 * literal funName does NOT collide — even though the direct child is sealed (the case the old
 * per-direct-child check wrongly rejected).
 */
private fun singleTransitiveLeafParent(): TypeSpec =
    sealedInterfaceParent(
        name = "Source",
        abstractProps = listOf(Prop("id")),
        children =
            listOf(
                nestedSealed(
                    name = "Branch",
                    parent = classNameOf("Source"),
                    childClass(
                        name = "Only",
                        parent =
                            classNameOf(
                                "Source",
                                "Branch",
                            ),
                        overrides = listOf(Prop("id")),
                    ),
                ),
            ),
    )

internal fun funNameScenarios(): Generator<SnapshotScenario> =
    Generator.snapshotScenarios(
        // A per-target token renames every leaf's function uniquely (intoLoading / intoDone).
        "tokenFunName" labels
            copyToChildren(
                sealedParent = twoLeafParent(),
                funName = prefixedToken("into"),
            ),
        // DefaultCopyFunctionName keeps cream's derived per-leaf name and only appends a suffix.
        "defaultSuffixFunName" labels
            copyToChildren(
                sealedParent = twoLeafParent(),
                funName = suffixedDefault("OrNull"),
            ),
        // A plain literal on a multi-leaf parent would collide across leaves and is rejected.
        "literalFunNameRejected" labels
            copyToChildren(
                sealedParent = twoLeafParent(),
                funName = literal("toState"),
            ),
        // A plain literal is allowed when only one function is generated (single direct leaf).
        "singleLeafLiteralFunName" labels
            copyToChildren(
                sealedParent = singleLeafParent(),
                funName = literal("toState"),
            ),
        // A plain literal is allowed when the transitive concrete-leaf set is a single function, even
        // though the direct child is sealed (one sealed child -> one concrete leaf).
        "singleTransitiveLeafLiteralFunName" labels
            copyToChildren(
                sealedParent = singleTransitiveLeafParent(),
                funName = literal("toState"),
            ),
        // notCopyToObject suppresses the object leaf, leaving a single generated function, so a plain
        // literal funName is fine even though two leaves exist.
        "notCopyToObjectSingleLeafLiteralFunName" labels
            copyToChildren(
                sealedParent = dataAndObjectParent(),
                funName = literal("toState"),
                notCopyToObject = true,
            ),
    )
