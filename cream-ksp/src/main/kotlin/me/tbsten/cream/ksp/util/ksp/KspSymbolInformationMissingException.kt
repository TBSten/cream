package me.tbsten.cream.ksp.util.ksp

import com.google.devtools.ksp.symbol.KSNode

/**
 * Thrown when KSP returns [symbol] without [missingInformation], although it always provides it for
 * a symbol that comes from valid Kotlin source.
 */
internal class KspSymbolInformationMissingException(
    val symbol: KSNode,
    val missingInformation: String,
) : IllegalStateException(
        "KSP returned the symbol `$symbol` (${symbol.location}) without its $missingInformation. " +
            "The processor cannot generate code for it. " +
            "This is not caused by your code, so please report it to the developers of the processor.",
    )
