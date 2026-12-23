package me.tbsten.cream.ksp.testing.kotlincodelikestring

internal fun formatInt(value: Int): String =
    when (value) {
        Int.MAX_VALUE -> "Int.MAX_VALUE"
        Int.MIN_VALUE -> "Int.MIN_VALUE"
        else -> value.toString()
    }

internal fun formatLong(value: Long): String =
    when (value) {
        Long.MAX_VALUE -> "Long.MAX_VALUE"
        Long.MIN_VALUE -> "Long.MIN_VALUE"
        else -> "${value}L"
    }

internal fun formatShort(value: Short): String =
    when (value) {
        Short.MAX_VALUE -> "Short.MAX_VALUE"
        Short.MIN_VALUE -> "Short.MIN_VALUE"
        else -> value.toString()
    }

internal fun formatByte(value: Byte): String =
    when (value) {
        Byte.MAX_VALUE -> "Byte.MAX_VALUE"
        Byte.MIN_VALUE -> "Byte.MIN_VALUE"
        else -> value.toString()
    }

internal fun formatFloat(value: Float): String =
    when {
        value.isNaN() -> "Float.NaN"
        value == Float.POSITIVE_INFINITY -> "Float.POSITIVE_INFINITY"
        value == Float.NEGATIVE_INFINITY -> "Float.NEGATIVE_INFINITY"
        value == Float.MAX_VALUE -> "Float.MAX_VALUE"
        value == Float.MIN_VALUE -> "Float.MIN_VALUE"
        else -> "${value}f"
    }

internal fun formatDouble(value: Double): String =
    when {
        value.isNaN() -> "Double.NaN"
        value == Double.POSITIVE_INFINITY -> "Double.POSITIVE_INFINITY"
        value == Double.NEGATIVE_INFINITY -> "Double.NEGATIVE_INFINITY"
        value == Double.MAX_VALUE -> "Double.MAX_VALUE"
        value == Double.MIN_VALUE -> "Double.MIN_VALUE"
        else -> value.toString()
    }
