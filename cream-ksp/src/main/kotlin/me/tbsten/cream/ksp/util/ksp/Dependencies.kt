package me.tbsten.cream.ksp.util.ksp

import com.google.devtools.ksp.processing.Dependencies
import com.google.devtools.ksp.symbol.KSDeclaration

/**
 * Aggregating [Dependencies] on the file that declares this declaration.
 *
 * A declaration read from the classpath has no containing file; it then contributes no source
 * file, because there is nothing in this compilation whose change should re-run the processor.
 */
internal fun KSDeclaration.aggregatingDependencies(): Dependencies =
    Dependencies(
        aggregating = true,
        sources = *listOfNotNull(containingFile).toTypedArray(),
    )
