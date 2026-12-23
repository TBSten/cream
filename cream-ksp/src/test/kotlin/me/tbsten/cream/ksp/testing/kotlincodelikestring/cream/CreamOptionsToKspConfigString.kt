package me.tbsten.cream.ksp.testing.kotlincodelikestring.cream

import me.tbsten.cream.ksp.options.CreamOptions
import me.tbsten.cream.ksp.testing.kotlincodelikestring.buildKotlinCodeLikeString
import me.tbsten.cream.ksp.testing.kotlincodelikestring.withPrefixEachLines
import kotlin.reflect.KProperty1

internal fun CreamOptions.toKspConfigString() =
    """
    ksp {
${
        CreamOptions.properties
            .joinToString(
                separator = "\n",
                transform = this::toKspArgStatement,
            )
            .withPrefixEachLines("    ".repeat(2))
    }
    }
    """.trimIndent()

private fun CreamOptions.toKspArgStatement(property: KProperty1<CreamOptions, *>): String {
    val value = property.get(this)
    val defaultMark = if (value == property.get(CreamOptions.default)) " /* default */" else ""
    return "arg(${buildKotlinCodeLikeString(property.name)}, ${kspArgLiteral(value)}$defaultMark)"
}

private fun kspArgLiteral(optionValue: Any?): String =
    when (optionValue) {
        is String -> buildKotlinCodeLikeString(optionValue)
        is Boolean -> "\"${buildKotlinCodeLikeString(optionValue)}\""
        is Enum<*> -> buildKotlinCodeLikeString(optionValue.name)
        else -> throw CreamOptionTypeUnsupportedException(optionValue = optionValue)
    }
