package me.tbsten.cream.ksp.core.common

import io.kotest.core.spec.style.FreeSpec
import io.kotest.matchers.shouldBe
import me.tbsten.cream.ksp.options.ClassDeclarationInfo
import me.tbsten.cream.ksp.options.CopyFunNamingStrategy
import me.tbsten.cream.ksp.options.CreamOptions
import me.tbsten.cream.ksp.options.EscapeDot

private fun classInfo(
    packageName: String,
    underPackageName: String,
): ClassDeclarationInfo =
    object : ClassDeclarationInfo {
        override val packageName = packageName
        override val underPackageName = underPackageName
        override val simpleName = underPackageName.substringAfterLast(".")
        override val fullName = if (packageName.isEmpty()) underPackageName else "$packageName.$underPackageName"
    }

private fun options(
    strategy: CopyFunNamingStrategy,
    escapeDot: EscapeDot,
): CreamOptions =
    CreamOptions(
        copyFunNamePrefix = "copyTo",
        copyFunNamingStrategy = strategy,
        escapeDot = escapeDot,
        notCopyToObject = false,
        defaultVisibility = CreamOptions.default.defaultVisibility,
        autoValueClassMapping = CreamOptions.default.autoValueClassMapping,
    )

private fun name(
    source: ClassDeclarationInfo,
    target: ClassDeclarationInfo,
    options: CreamOptions,
): String =
    copyFunctionName(
        source = source,
        target = target,
        options = options,
    ).toString()

// Source/target pairs exercising both a flat (package-only) target and nested (dotted) targets.
private val source =
    classInfo(
        packageName = "me.tbsten.example.source",
        underPackageName = "Source",
    )
private val target =
    classInfo(
        packageName = "me.tbsten.example.target",
        underPackageName = "Target",
    )
private val state =
    classInfo(
        packageName = "me.tbsten.example",
        underPackageName = "State",
    )
private val stateSuccess =
    classInfo(
        packageName = "me.tbsten.example",
        underPackageName = "State.Success",
    )
private val stateSuccessMoreLoading =
    classInfo(
        packageName = "me.tbsten.example",
        underPackageName = "State.Success.MoreLoading",
    )

internal class CopyFunctionNameTest :
    FreeSpec({
        "under-package, lower-camel-case" {
            val o =
                options(
                    strategy = CopyFunNamingStrategy.`under-package`,
                    escapeDot = EscapeDot.`lower-camel-case`,
                )
            name(
                source = source,
                target = target,
                options = o,
            ) shouldBe "copyToTarget"
            name(
                source = state,
                target = stateSuccess,
                options = o,
            ) shouldBe "copyToStateSuccess"
        }

        "diff, lower-camel-case" {
            val o =
                options(
                    strategy = CopyFunNamingStrategy.`diff`,
                    escapeDot = EscapeDot.`lower-camel-case`,
                )
            name(
                source = source,
                target = target,
                options = o,
            ) shouldBe "copyToTargetTarget"
            name(
                source = state,
                target = stateSuccess,
                options = o,
            ) shouldBe "copyToSuccess"
        }

        "simple-name, lower-camel-case" {
            val o =
                options(
                    strategy = CopyFunNamingStrategy.`simple-name`,
                    escapeDot = EscapeDot.`lower-camel-case`,
                )
            name(
                source = source,
                target = target,
                options = o,
            ) shouldBe "copyToTarget"
            name(
                source = state,
                target = stateSuccess,
                options = o,
            ) shouldBe "copyToSuccess"
        }

        "full-name, lower-camel-case" {
            val o =
                options(
                    strategy = CopyFunNamingStrategy.`full-name`,
                    escapeDot = EscapeDot.`lower-camel-case`,
                )
            name(
                source = source,
                target = target,
                options = o,
            ) shouldBe "copyToMeTbstenExampleTargetTarget"
            name(
                source = state,
                target = stateSuccess,
                options = o,
            ) shouldBe "copyToMeTbstenExampleStateSuccess"
        }

        "inner-name, lower-camel-case" {
            val o =
                options(
                    strategy = CopyFunNamingStrategy.`inner-name`,
                    escapeDot = EscapeDot.`lower-camel-case`,
                )
            name(
                source = source,
                target = target,
                options = o,
            ) shouldBe "copyToTarget"
            name(
                source = state,
                target = stateSuccess,
                options = o,
            ) shouldBe "copyToSuccess"
            name(
                source = state,
                target = stateSuccessMoreLoading,
                options = o,
            ) shouldBe "copyToSuccessMoreLoading"
        }

        "under-package, replace-to-underscore" {
            val o =
                options(
                    strategy = CopyFunNamingStrategy.`under-package`,
                    escapeDot = EscapeDot.`replace-to-underscore`,
                )
            name(
                source = source,
                target = target,
                options = o,
            ) shouldBe "copyTo_Target"
            name(
                source = state,
                target = stateSuccess,
                options = o,
            ) shouldBe "copyTo_State_Success"
        }

        "diff, replace-to-underscore" {
            val o =
                options(
                    strategy = CopyFunNamingStrategy.`diff`,
                    escapeDot = EscapeDot.`replace-to-underscore`,
                )
            name(
                source = source,
                target = target,
                options = o,
            ) shouldBe "copyTo_target_Target"
            name(
                source = state,
                target = stateSuccess,
                options = o,
            ) shouldBe "copyTo_Success"
        }

        "simple-name, replace-to-underscore" {
            val o =
                options(
                    strategy = CopyFunNamingStrategy.`simple-name`,
                    escapeDot = EscapeDot.`replace-to-underscore`,
                )
            name(
                source = source,
                target = target,
                options = o,
            ) shouldBe "copyTo_Target"
            name(
                source = state,
                target = stateSuccess,
                options = o,
            ) shouldBe "copyTo_Success"
        }

        "full-name, replace-to-underscore" {
            val o =
                options(
                    strategy = CopyFunNamingStrategy.`full-name`,
                    escapeDot = EscapeDot.`replace-to-underscore`,
                )
            name(
                source = source,
                target = target,
                options = o,
            ) shouldBe "copyTo_me_tbsten_example_target_Target"
            name(
                source = state,
                target = stateSuccess,
                options = o,
            ) shouldBe "copyTo_me_tbsten_example_State_Success"
        }

        "inner-name, replace-to-underscore" {
            val o =
                options(
                    strategy = CopyFunNamingStrategy.`inner-name`,
                    escapeDot = EscapeDot.`replace-to-underscore`,
                )
            name(
                source = source,
                target = target,
                options = o,
            ) shouldBe "copyTo_Target"
            name(
                source = state,
                target = stateSuccess,
                options = o,
            ) shouldBe "copyTo_Success"
            name(
                source = state,
                target = stateSuccessMoreLoading,
                options = o,
            ) shouldBe "copyTo_Success_MoreLoading"
        }
    })
