package me.tbsten.cream.ksp

import com.google.devtools.ksp.processing.SymbolProcessor
import com.google.devtools.ksp.processing.SymbolProcessorEnvironment
import com.google.devtools.ksp.processing.SymbolProcessorProvider

/**
 * Entry point KSP uses to run cream. KSP finds it through `META-INF/services`, so it is never
 * referenced from user code: adding the `cream-ksp` artifact to a KSP configuration is enough.
 *
 * ## Example
 *
 * ```kt
 * dependencies {
 *     implementation("me.tbsten.cream:cream-runtime:<version>")
 *     ksp("me.tbsten.cream:cream-ksp:<version>")
 * }
 * ```
 */
public class CreamSymbolProcessorProvider : SymbolProcessorProvider {
    override fun create(environment: SymbolProcessorEnvironment): SymbolProcessor =
        CreamSymbolProcessor(
            rawOptions = environment.options,
            codeGenerator = environment.codeGenerator,
            logger = environment.logger,
        )
}
