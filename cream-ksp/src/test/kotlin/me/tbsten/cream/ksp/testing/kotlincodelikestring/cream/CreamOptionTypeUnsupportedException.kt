package me.tbsten.cream.ksp.testing.kotlincodelikestring.cream

/** Thrown when a CreamOptions property holds an [optionValue] whose KSP argument form is not defined. */
internal class CreamOptionTypeUnsupportedException(
    val optionValue: Any?,
) : IllegalStateException(
        "A CreamOptions property has the value `$optionValue` (${optionValue?.let { it::class.qualifiedName }}). " +
            "The snapshot cannot show it as a KSP argument because only String, Boolean and Enum are supported. " +
            "Add the type to toKspConfigString.",
    )
