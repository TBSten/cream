package me.tbsten.cream.ksp.testing.kotlincodelikestring

import kotlin.reflect.KClass
import kotlin.reflect.full.memberProperties
import kotlin.reflect.full.primaryConstructor
import kotlin.reflect.jvm.isAccessible

/** [functionName] の呼び出しを、[items] を 1 行に 1 つずつ並べて書く。[items] が空なら空のコレクションを作る関数の呼び出しにする。 */
internal fun formatCall(
    functionName: String,
    items: List<String>,
    indent: String,
): String {
    if (items.isEmpty()) return "${emptyFunctionFor(functionName)}()"

    return formatMultiLineCall(
        callee = functionName,
        arguments = items,
        indent = indent,
    )
}

private fun emptyFunctionFor(functionName: String): String =
    when (functionName) {
        "listOf" -> "emptyList"
        "setOf" -> "emptySet"
        "mapOf" -> "emptyMap"
        "arrayOf" -> "emptyArray"
        else -> functionName
    }

internal fun formatPair(
    value: Pair<*, *>,
    indent: String,
    serializeNested: (Any?) -> String,
): String {
    val first = serializeNested(value.first)
    val second = serializeNested(value.second)
    val singleLine = "$first to $second"
    if ('\n' in singleLine) {
        return formatMultiLineCall(
            callee = "Pair",
            arguments =
                listOf(
                    first,
                    second,
                ),
            indent = indent,
        )
    }
    return singleLine
}

/** data class / value class の [value] を、primary constructor の呼び出しとして書く。 */
internal fun formatConstructorCall(
    value: Any,
    indent: String,
    className: (Any) -> String,
    serializeNested: (Any?) -> String,
): String {
    val arguments =
        constructorArguments(
            value = value,
            serializeNested = serializeNested,
        )
    if (arguments.isEmpty()) return "${className(value)}()"

    return formatMultiLineCall(
        callee = className(value),
        arguments = arguments,
        indent = indent,
    )
}

private fun constructorArguments(
    value: Any,
    serializeNested: (Any?) -> String,
): List<String> {
    val properties = value::class.memberProperties.associateBy { it.name }
    return value::class
        .primaryConstructor
        ?.parameters
        .orEmpty()
        .mapNotNull { parameter ->
            val name = parameter.name ?: return@mapNotNull null
            val property = properties[name] ?: return@mapNotNull null
            property.isAccessible = true
            "${name.escapeKotlinIdentifier()} = ${serializeNested(property.getter.call(value))}"
        }
}

internal fun formatThrowable(
    value: Throwable,
    className: (Any) -> String,
    serializeNested: (Any?) -> String,
): String {
    val message = value.message ?: return "${className(value)}()"
    return "${className(value)}(${serializeNested(message)})"
}

internal fun formatKClass(
    value: KClass<*>,
    className: (KClass<*>) -> String,
): String = "${className(value)}::class"

private fun formatMultiLineCall(
    callee: String,
    arguments: List<String>,
    indent: String,
): String =
    arguments.joinToString(
        separator = "\n",
        prefix = "$callee(\n",
        postfix = "\n)",
    ) { argument -> "${argument.withPrefixEachLines(indent)}," }
