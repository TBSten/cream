package me.tbsten.cream.ksp.options

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FreeSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import me.tbsten.cream.CopyVisibility
import me.tbsten.cream.ksp.core.error.InvalidCreamOptionException

/**
 * Pure parsing unit tests for [toCreamOptions] focused on the `cream.defaultVisibility` option
 * (issue #137). These don't run a KSP compilation; they pin the Map -> [CreamOptions] mapping
 * directly. The build-failure (diagnostic) surface for an invalid value is covered separately by
 * [me.tbsten.cream.ksp.OptionsDiagnosticTest].
 */
internal class CreamOptionsParsingTest :
    FreeSpec({
        "defaultVisibility の指定がないとき、INHERIT になる" {
            emptyMap<String, String>().toCreamOptions().defaultVisibility shouldBe CopyVisibility.INHERIT
            CreamOptions.default.defaultVisibility shouldBe CopyVisibility.INHERIT
        }

        "defaultVisibility に CopyVisibility の名前を渡したとき、その値になる" {
            mapOf("cream.defaultVisibility" to "INHERIT").toCreamOptions().defaultVisibility shouldBe
                CopyVisibility.INHERIT
            mapOf("cream.defaultVisibility" to "PUBLIC").toCreamOptions().defaultVisibility shouldBe
                CopyVisibility.PUBLIC
            mapOf("cream.defaultVisibility" to "INTERNAL").toCreamOptions().defaultVisibility shouldBe
                CopyVisibility.INTERNAL
        }

        "defaultVisibility の大文字と小文字が違うときも、同じ値として解釈される" {
            mapOf("cream.defaultVisibility" to "internal").toCreamOptions().defaultVisibility shouldBe
                CopyVisibility.INTERNAL
            mapOf("cream.defaultVisibility" to "Public").toCreamOptions().defaultVisibility shouldBe
                CopyVisibility.PUBLIC
        }

        "defaultVisibility が未知の値のとき、option 名と渡された値を示す InvalidCreamOptionException を投げる" {
            val error =
                shouldThrow<InvalidCreamOptionException> {
                    mapOf("cream.defaultVisibility" to "package-private").toCreamOptions()
                }
            error.message.orEmpty() shouldContain "cream.defaultVisibility"
            error.message.orEmpty() shouldContain "package-private"
        }

        "defaultVisibility を他の option と一緒に渡したとき、互いの値に影響しない" {
            val options =
                mapOf(
                    "cream.defaultVisibility" to "INTERNAL",
                    "cream.notCopyToObject" to "true",
                ).toCreamOptions()
            options.defaultVisibility shouldBe CopyVisibility.INTERNAL
            options.notCopyToObject shouldBe true
            // unrelated options keep their defaults
            options.copyFunNamePrefix shouldBe CreamOptions.default.copyFunNamePrefix
        }

        "autoValueClassMapping の指定がないとき、false になる" {
            emptyMap<String, String>().toCreamOptions().autoValueClassMapping shouldBe false
            CreamOptions.default.autoValueClassMapping shouldBe false
        }

        "autoValueClassMapping は true (大文字小文字は問わない) を渡したときだけ有効になる" {
            mapOf("cream.autoValueClassMapping" to "true").toCreamOptions().autoValueClassMapping shouldBe true
            mapOf("cream.autoValueClassMapping" to "TRUE").toCreamOptions().autoValueClassMapping shouldBe true
            mapOf("cream.autoValueClassMapping" to "false").toCreamOptions().autoValueClassMapping shouldBe false
            // lenient boolean parsing, mirroring notCopyToObject: any non-"true" value keeps it off
            mapOf("cream.autoValueClassMapping" to "yes").toCreamOptions().autoValueClassMapping shouldBe false
        }
    })
