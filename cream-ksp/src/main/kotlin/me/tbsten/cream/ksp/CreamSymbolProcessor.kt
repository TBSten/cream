package me.tbsten.cream.ksp

import com.google.devtools.ksp.processing.CodeGenerator
import com.google.devtools.ksp.processing.KSPLogger
import com.google.devtools.ksp.processing.Resolver
import com.google.devtools.ksp.processing.SymbolProcessor
import com.google.devtools.ksp.symbol.KSAnnotated
import me.tbsten.cream.ksp.core.error.InvalidCreamOptionException
import me.tbsten.cream.ksp.feature.childOptionals.processChildOptionals
import me.tbsten.cream.ksp.feature.combineFrom.processCombineFrom
import me.tbsten.cream.ksp.feature.combineMapping.processCombineMapping
import me.tbsten.cream.ksp.feature.combineTo.processCombineTo
import me.tbsten.cream.ksp.feature.copyFrom.processCopyFrom
import me.tbsten.cream.ksp.feature.copyMapping.processCopyMapping
import me.tbsten.cream.ksp.feature.copyTo.processCopyTo
import me.tbsten.cream.ksp.feature.copyToChildren.processCopyToChildren
import me.tbsten.cream.ksp.feature.parentOptional.processParentOptional
import me.tbsten.cream.ksp.feature.sealedCopy.processSealedCopy
import me.tbsten.cream.ksp.options.CreamOptions
import me.tbsten.cream.ksp.options.toCreamOptions

internal class CreamSymbolProcessor(
    private val rawOptions: Map<String, String>,
    private val codeGenerator: CodeGenerator,
    private val logger: KSPLogger,
) : SymbolProcessor {
    // Parsed lazily so an invalid KSP option value surfaces as a clean COMPILATION_ERROR from
    // process() (where the logger is used), rather than as a constructor crash that KSP reports as
    // an INTERNAL_ERROR.
    private val options: CreamOptions by lazy { rawOptions.toCreamOptions() }

    override fun process(resolver: Resolver): List<KSAnnotated> {
        // Without valid options no feature can generate, so this round is skipped (no partial files).
        val options = optionsOrReport() ?: return emptyList()

        // The per-round infrastructure every feature shares. `with(ctx)` exposes it as the context
        // parameter each `processXxx` declares (`context(ctx: ProcessContext)`).
        val processContext =
            ProcessContext(
                resolver = resolver,
                options = options,
                codeGenerator = codeGenerator,
                logger = logger,
            )

        return with(processContext) { processAllFeatures() }
    }

    /**
     * The parsed options, or `null` after reporting an invalid value. An invalid value is a
     * build-script mistake with no source location, so it is reported without a KSNode.
     */
    private fun optionsOrReport(): CreamOptions? =
        try {
            options
        } catch (e: InvalidCreamOptionException) {
            logger.error(e.message.orEmpty())
            null
        }
}

context(processContext: ProcessContext)
private fun processAllFeatures(): List<KSAnnotated> =
    buildList {
        addAll(processCopyFrom())
        addAll(processCopyTo())
        addAll(processCopyToChildren())
        addAll(processSealedCopy())
        addAll(processCombineTo())
        addAll(processCombineFrom())
        addAll(processCopyMapping())
        addAll(processCombineMapping())
        addAll(processParentOptional())
        addAll(processChildOptionals())
    }
