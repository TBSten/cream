package me.tbsten.cream.ksp.options

import me.tbsten.cream.CopyVisibility
import me.tbsten.cream.ksp.core.error.InvalidCreamOptionException
import me.tbsten.cream.ksp.util.lines
import kotlin.reflect.KProperty1

internal data class CreamOptions(
    val copyFunNamePrefix: String,
    val copyFunNamingStrategy: CopyFunNamingStrategy,
    val escapeDot: EscapeDot,
    val notCopyToObject: Boolean,
    val defaultVisibility: CopyVisibility,
    val autoValueClassMapping: Boolean,
) {
    companion object {
        val default: CreamOptions =
            CreamOptions(
                copyFunNamePrefix = "copyTo",
                copyFunNamingStrategy = CopyFunNamingStrategy.default,
                escapeDot = EscapeDot.default,
                notCopyToObject = false,
                defaultVisibility = CopyVisibility.INHERIT,
                autoValueClassMapping = false,
            )

        val properties: List<KProperty1<CreamOptions, *>> =
            listOf(
                CreamOptions::copyFunNamePrefix,
                CreamOptions::copyFunNamingStrategy,
                CreamOptions::escapeDot,
                CreamOptions::notCopyToObject,
                CreamOptions::defaultVisibility,
                CreamOptions::autoValueClassMapping,
            )
    }
}

internal fun Map<String, String>.toCreamOptions(): CreamOptions =
    CreamOptions(
        copyFunNamePrefix = this["cream.copyFunNamePrefix"] ?: CreamOptions.default.copyFunNamePrefix,
        copyFunNamingStrategy = parseCopyFunNamingStrategy(this["cream.copyFunNamingStrategy"]),
        escapeDot = parseEscapeDot(this["cream.escapeDot"]),
        notCopyToObject = this["cream.notCopyToObject"]?.lowercase() == "true",
        defaultVisibility = parseDefaultVisibility(this["cream.defaultVisibility"]),
        // Default false (issue #21): the automatic value class mapping is opt-in, so only an
        // explicit "true" enables it, mirroring notCopyToObject's lenient boolean parsing (no
        // invalid-value error).
        autoValueClassMapping = this["cream.autoValueClassMapping"]?.lowercase() == "true",
    )

private fun parseCopyFunNamingStrategy(rawValue: String?): CopyFunNamingStrategy {
    if (rawValue == null) return CreamOptions.default.copyFunNamingStrategy
    return try {
        CopyFunNamingStrategy.valueOf(rawValue)
    } catch (e: IllegalArgumentException) {
        throw InvalidCreamOptionException(
            message =
                lines(
                    "Invalid ksp.arg[\"cream.copyFunNamingStrategy\"] = $rawValue.",
                    "It must be on of ${CopyFunNamingStrategy.entries.joinToString(", ")}",
                ),
            solution =
                lines(
                    "Set one of the following for ksp.arg: \n",
                    "",
                    *CopyFunNamingStrategy.entries
                        .map { "  - \"${it.name}\"" }
                        .toTypedArray(),
                    "",
                ),
            cause = e,
        )
    }
}

private fun parseEscapeDot(rawValue: String?): EscapeDot {
    if (rawValue == null) return CreamOptions.default.escapeDot
    return try {
        EscapeDot.valueOf(rawValue)
    } catch (e: IllegalArgumentException) {
        throw InvalidCreamOptionException(
            message = "Invalid ksp.arg[\"cream.escapeDot\"] = $rawValue",
            solution =
                lines(
                    "Set one of the following for ksp.arg:",
                    "",
                    *EscapeDot.entries
                        .map { "  - $it" }
                        .toTypedArray(),
                    "",
                ),
            cause = e,
        )
    }
}

private fun parseDefaultVisibility(rawValue: String?): CopyVisibility {
    if (rawValue == null) return CreamOptions.default.defaultVisibility
    return try {
        // Accept the CopyVisibility enum names case-insensitively, so both
        // "INTERNAL" (the serialized form) and "internal" are valid.
        CopyVisibility.valueOf(rawValue.uppercase())
    } catch (e: IllegalArgumentException) {
        throw InvalidCreamOptionException(
            message =
                lines(
                    "Invalid ksp.arg[\"cream.defaultVisibility\"] = $rawValue.",
                    "It must be one of ${CopyVisibility.entries.joinToString(", ") { it.name }}",
                ),
            solution =
                lines(
                    "Set one of the following for ksp.arg:",
                    "",
                    *CopyVisibility.entries
                        .map { "  - \"${it.name}\"" }
                        .toTypedArray(),
                    "",
                ),
            cause = e,
        )
    }
}
