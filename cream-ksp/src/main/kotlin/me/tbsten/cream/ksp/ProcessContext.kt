package me.tbsten.cream.ksp

import com.google.devtools.ksp.processing.CodeGenerator
import com.google.devtools.ksp.processing.KSPLogger
import com.google.devtools.ksp.processing.Resolver
import me.tbsten.cream.ksp.options.CreamOptions

/**
 * Per-round processing infrastructure shared by every feature entry point.
 *
 * Bundles the cross-cutting dependencies so a feature takes a single `context(ctx: ProcessContext)`
 * instead of threading each of them.
 *
 * [logger] is **non-null**: the KSP environment always provides one, so generators need no fallback
 * for a missing logger.
 *
 * This is leaf infrastructure: it must not depend on `feature` or `core`. The generation layer takes
 * the narrower capabilities it needs (e.g. `logger`) directly rather than the whole context.
 */
internal class ProcessContext(
    val resolver: Resolver,
    val options: CreamOptions,
    val codeGenerator: CodeGenerator,
    val logger: KSPLogger,
)
