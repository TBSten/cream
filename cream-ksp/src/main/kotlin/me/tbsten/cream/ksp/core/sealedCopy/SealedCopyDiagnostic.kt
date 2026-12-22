package me.tbsten.cream.ksp.core.sealedCopy

import com.google.devtools.ksp.processing.KSPLogger
import com.google.devtools.ksp.symbol.ClassKind
import com.google.devtools.ksp.symbol.KSClassDeclaration
import me.tbsten.cream.ksp.core.common.reportCreamError
import me.tbsten.cream.ksp.core.common.underPackageName
import me.tbsten.cream.ksp.core.error.InvalidCreamUsageException

/** Report the [nonCopyableLeaves] of [sealedClass], which its `NonCopyableStrategy.ERROR` does not allow. */
context(logger: KSPLogger)
internal fun reportNonCopyableLeaves(
    sealedClass: KSClassDeclaration,
    nonCopyableLeaves: List<SealedCopyLeaf.NonCopyable>,
    funName: String,
) {
    logger.reportCreamError(
        exception =
            nonCopyableErrorException(
                sealedClass = sealedClass,
                nonCopyableLeaves = nonCopyableLeaves,
                funName = funName,
            ),
        ksNode = sealedClass,
    )
}

private fun nonCopyableErrorException(
    sealedClass: KSClassDeclaration,
    nonCopyableLeaves: List<SealedCopyLeaf.NonCopyable>,
    funName: String,
): InvalidCreamUsageException {
    val (objectLeaves, classLeaves) = nonCopyableLeaves.partition { it.declaration.classKind == ClassKind.OBJECT }
    val sealedName = sealedClass.underPackageName
    return InvalidCreamUsageException(
        message =
            nonCopyableMessage(
                sealedName = sealedName,
                objectLeaves = objectLeaves,
                classLeaves = classLeaves,
                nonCopyableLeaves = nonCopyableLeaves,
                funName = funName,
            ),
        solution =
            nonCopyableSolution(
                sealedName = sealedName,
                hasClassLeaves = classLeaves.isNotEmpty(),
            ),
    )
}

private fun nonCopyableMessage(
    sealedName: String,
    objectLeaves: List<SealedCopyLeaf.NonCopyable>,
    classLeaves: List<SealedCopyLeaf.NonCopyable>,
    nonCopyableLeaves: List<SealedCopyLeaf.NonCopyable>,
    funName: String,
): String =
    buildString {
        append("Cannot generate $funName() for sealed type '$sealedName' because ")
        if (objectLeaves.isNotEmpty() && classLeaves.isEmpty()) {
            append(
                "it contains object subtype(s): " +
                    objectLeaves.joinToString { it.declaration.underPackageName },
            )
            append(". Objects are singletons and have no .copy() to delegate to.")
        } else if (objectLeaves.isEmpty() && classLeaves.isNotEmpty()) {
            append(
                "the following subclass(es) have no compatible 'copy(...)' function: " +
                    classLeaves.joinToString { it.declaration.underPackageName },
            )
        } else {
            append(
                "the following subtype(s) cannot be copied: " +
                    nonCopyableLeaves.joinToString { it.declaration.underPackageName },
            )
        }
    }

private fun nonCopyableSolution(
    sealedName: String,
    hasClassLeaves: Boolean,
): String =
    buildString {
        appendLine("Choose one of the following strategies on @SealedCopy:")
        appendLine("  • @SealedCopy(nonCopyableStrategy = RETURN_AS_IS)")
        appendLine("    → emits 'is X -> this' for non-copyable branches")
        appendLine("  • @SealedCopy(nonCopyableStrategy = RETURN_NULL)")
        appendLine("    → widens the return type to '$sealedName?' and emits 'is X -> null'")
        if (hasClassLeaves) {
            appendLine()
            appendLine("For non-data class subtypes you can also:")
            appendLine("  • Make the subtype a 'data class'")
            appendLine("  • Add a 'copy(...)' member function that accepts the abstract properties")
            appendLine("  • Or annotate that copy-shaped function with @SealedCopy.Via")
        }
    }
