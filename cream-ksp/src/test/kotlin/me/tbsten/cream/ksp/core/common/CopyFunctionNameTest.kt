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

private fun namingOptions(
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
        "under-package と lower-camel-case のとき、パッケージより下のクラス名をすべてキャメルケースでつなぐ" {
            val options =
                namingOptions(
                    strategy = CopyFunNamingStrategy.`under-package`,
                    escapeDot = EscapeDot.`lower-camel-case`,
                )
            name(
                source = source,
                target = target,
                options = options,
            ) shouldBe "copyToTarget"
            name(
                source = state,
                target = stateSuccess,
                options = options,
            ) shouldBe "copyToStateSuccess"
        }

        "diff と lower-camel-case のとき、コピー元の名前と異なる部分だけをキャメルケースでつなぐ" {
            val options =
                namingOptions(
                    strategy = CopyFunNamingStrategy.`diff`,
                    escapeDot = EscapeDot.`lower-camel-case`,
                )
            name(
                source = source,
                target = target,
                options = options,
            ) shouldBe "copyToTargetTarget"
            name(
                source = state,
                target = stateSuccess,
                options = options,
            ) shouldBe "copyToSuccess"
        }

        "simple-name と lower-camel-case のとき、入れ子の外側を除いたコピー先のクラス名だけを使う" {
            val options =
                namingOptions(
                    strategy = CopyFunNamingStrategy.`simple-name`,
                    escapeDot = EscapeDot.`lower-camel-case`,
                )
            name(
                source = source,
                target = target,
                options = options,
            ) shouldBe "copyToTarget"
            name(
                source = state,
                target = stateSuccess,
                options = options,
            ) shouldBe "copyToSuccess"
        }

        "full-name と lower-camel-case のとき、パッケージ名を含む完全修飾名をキャメルケースでつなぐ" {
            val options =
                namingOptions(
                    strategy = CopyFunNamingStrategy.`full-name`,
                    escapeDot = EscapeDot.`lower-camel-case`,
                )
            name(
                source = source,
                target = target,
                options = options,
            ) shouldBe "copyToMeTbstenExampleTargetTarget"
            name(
                source = state,
                target = stateSuccess,
                options = options,
            ) shouldBe "copyToMeTbstenExampleStateSuccess"
        }

        "inner-name と lower-camel-case のとき、最も外側のクラス名を除いた残りをキャメルケースでつなぐ" {
            val options =
                namingOptions(
                    strategy = CopyFunNamingStrategy.`inner-name`,
                    escapeDot = EscapeDot.`lower-camel-case`,
                )
            name(
                source = source,
                target = target,
                options = options,
            ) shouldBe "copyToTarget"
            name(
                source = state,
                target = stateSuccess,
                options = options,
            ) shouldBe "copyToSuccess"
            name(
                source = state,
                target = stateSuccessMoreLoading,
                options = options,
            ) shouldBe "copyToSuccessMoreLoading"
        }

        "under-package と replace-to-underscore のとき、パッケージより下のクラス名をすべてアンダースコアでつなぐ" {
            val options =
                namingOptions(
                    strategy = CopyFunNamingStrategy.`under-package`,
                    escapeDot = EscapeDot.`replace-to-underscore`,
                )
            name(
                source = source,
                target = target,
                options = options,
            ) shouldBe "copyTo_Target"
            name(
                source = state,
                target = stateSuccess,
                options = options,
            ) shouldBe "copyTo_State_Success"
        }

        "diff と replace-to-underscore のとき、コピー元の名前と異なる部分だけをアンダースコアでつなぐ" {
            val options =
                namingOptions(
                    strategy = CopyFunNamingStrategy.`diff`,
                    escapeDot = EscapeDot.`replace-to-underscore`,
                )
            name(
                source = source,
                target = target,
                options = options,
            ) shouldBe "copyTo_target_Target"
            name(
                source = state,
                target = stateSuccess,
                options = options,
            ) shouldBe "copyTo_Success"
        }

        "simple-name と replace-to-underscore のとき、入れ子の外側を除いたコピー先のクラス名だけを使う" {
            val options =
                namingOptions(
                    strategy = CopyFunNamingStrategy.`simple-name`,
                    escapeDot = EscapeDot.`replace-to-underscore`,
                )
            name(
                source = source,
                target = target,
                options = options,
            ) shouldBe "copyTo_Target"
            name(
                source = state,
                target = stateSuccess,
                options = options,
            ) shouldBe "copyTo_Success"
        }

        "full-name と replace-to-underscore のとき、パッケージ名を含む完全修飾名をアンダースコアでつなぐ" {
            val options =
                namingOptions(
                    strategy = CopyFunNamingStrategy.`full-name`,
                    escapeDot = EscapeDot.`replace-to-underscore`,
                )
            name(
                source = source,
                target = target,
                options = options,
            ) shouldBe "copyTo_me_tbsten_example_target_Target"
            name(
                source = state,
                target = stateSuccess,
                options = options,
            ) shouldBe "copyTo_me_tbsten_example_State_Success"
        }

        "inner-name と replace-to-underscore のとき、最も外側のクラス名を除いた残りをアンダースコアでつなぐ" {
            val options =
                namingOptions(
                    strategy = CopyFunNamingStrategy.`inner-name`,
                    escapeDot = EscapeDot.`replace-to-underscore`,
                )
            name(
                source = source,
                target = target,
                options = options,
            ) shouldBe "copyTo_Target"
            name(
                source = state,
                target = stateSuccess,
                options = options,
            ) shouldBe "copyTo_Success"
            name(
                source = state,
                target = stateSuccessMoreLoading,
                options = options,
            ) shouldBe "copyTo_Success_MoreLoading"
        }
    })
