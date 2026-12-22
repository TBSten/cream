@file:OptIn(ExperimentalUnsignedTypes::class)

package me.tbsten.cream.ksp.testing.kotlincodelikestring

import java.math.BigDecimal
import java.math.BigInteger
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import kotlin.reflect.KClass
import kotlin.time.Duration

/**
 * デフォルトでサポートする値を文字列化する。
 * 標準ライブラリのよく使用する型・任意の data, value class をサポートしている。
 * 要素やプロパティなどの入れ子の値は [serializeNested] で文字列にする。
 *
 * @see me.tbsten.cream.ksp.testing.kotlincodelikestring.buildKotlinCodeLikeString
 */
internal fun transformBuiltIns(
    value: Any?,
    indent: String,
    className: (Any) -> String,
    transform: Transform,
    serializeNested: (Any?) -> String,
): String? =
    when (value) {
        null -> "null"
        is Unit -> "Unit"
        is Boolean -> value.toString()
        is Char -> "'${escapeChar(value)}'"
        is String -> "\"${escapeString(value)}\""
        is Int -> formatInt(value)
        is Long -> formatLong(value)
        is Short -> formatShort(value)
        is Byte -> formatByte(value)
        is Float -> formatFloat(value)
        is Double -> formatDouble(value)
        is BigDecimal -> "BigDecimal(${serializeNested(value.toString())})"
        is BigInteger -> "BigInteger(${serializeNested(value.toString())})"
        is UInt -> "${serializeNested(value)}u"
        is ULong -> "${serializeNested(value.toLong())}uL"
        is UShort -> "${serializeNested(value.toShort())}.toUShort()"
        is UByte -> "${serializeNested(value.toByte())}.toUByte()"
        is Number -> value.toString()
        is Enum<*> -> "${className(value)}.${value.name.escapeKotlinIdentifier()}"
        is LocalDateTime -> "LocalDateTime.parse(${serializeNested(value.toString())})"
        is LocalDate -> "LocalDate.parse(${serializeNested(value.toString())})"
        is LocalTime -> "LocalTime.parse(${serializeNested(value.toString())})"
        is Duration -> "Duration.parseIsoString(${serializeNested(value.toIsoString())})"
        is Throwable ->
            formatThrowable(
                value = value,
                className = className,
                serializeNested = serializeNested,
            )

        is Pair<*, *> ->
            formatPair(
                value = value,
                indent = indent,
                serializeNested = serializeNested,
            )

        is Triple<*, *, *> ->
            formatCall(
                functionName = "Triple",
                items = value.toList().map(serializeNested),
                indent = indent,
            )

        is Map<*, *> ->
            formatCall(
                functionName = "mapOf",
                items = value.map { (key, entryValue) -> "${serializeNested(key)} to ${serializeNested(entryValue)}" },
                indent = indent,
            )

        is Set<*> ->
            formatCall(
                functionName = "setOf",
                items = value.map(serializeNested),
                indent = indent,
            )

        is List<*> ->
            formatCall(
                functionName = "listOf",
                items = value.map(serializeNested),
                indent = indent,
            )

        is Array<*> ->
            formatCall(
                functionName = "arrayOf",
                items = value.map(serializeNested),
                indent = indent,
            )

        is IntArray ->
            formatCall(
                functionName = "intArrayOf",
                items = value.map(serializeNested),
                indent = indent,
            )

        is LongArray ->
            formatCall(
                functionName = "longArrayOf",
                items = value.map(serializeNested),
                indent = indent,
            )

        is ShortArray ->
            formatCall(
                functionName = "shortArrayOf",
                items = value.map(serializeNested),
                indent = indent,
            )

        is ByteArray ->
            formatCall(
                functionName = "byteArrayOf",
                items = value.map(serializeNested),
                indent = indent,
            )

        is FloatArray ->
            formatCall(
                functionName = "floatArrayOf",
                items = value.map(serializeNested),
                indent = indent,
            )

        is DoubleArray ->
            formatCall(
                functionName = "doubleArrayOf",
                items = value.map(serializeNested),
                indent = indent,
            )

        is CharArray ->
            formatCall(
                functionName = "charArrayOf",
                items = value.map(serializeNested),
                indent = indent,
            )

        is UIntArray ->
            formatCall(
                functionName = "uIntArrayOf",
                items = value.map { "${serializeNested(it)}u" },
                indent = indent,
            )

        is ULongArray ->
            formatCall(
                functionName = "uLongArrayOf",
                items = value.map { "${serializeNested(it.toLong())}uL" },
                indent = indent,
            )

        is UShortArray ->
            formatCall(
                functionName = "uShortArrayOf",
                items = value.map { "${serializeNested(it.toShort())}.toUShort()" },
                indent = indent,
            )

        is UByteArray ->
            formatCall(
                functionName = "uByteArrayOf",
                items = value.map { "${serializeNested(it.toByte())}.toUByte()" },
                indent = indent,
            )

        is KClass<*> ->
            formatKClass(
                value = value,
                className = className,
            )

        else -> {
            val kClass = value::class

            when {
                kClass.objectInstance != null -> className(value)
                kClass.isData || kClass.isValue ->
                    formatConstructorCall(
                        value = value,
                        indent = indent,
                        className = className,
                        serializeNested = serializeNested,
                    )

                else -> transform(value)
            }
        }
    }
