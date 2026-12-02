package me.tbsten.cream.ksp.util.ksp

import com.google.devtools.ksp.symbol.KSDeclaration
import com.google.devtools.ksp.symbol.KSType
import com.google.devtools.ksp.symbol.KSTypeArgument
import com.google.devtools.ksp.symbol.KSTypeParameter
import com.google.devtools.ksp.symbol.Variance

internal fun KSType.asString(
    omitPackages: List<String> = listOf("kotlin"),
    typeParameterToString: (KSTypeParameter) -> String = { it.simpleName.asString() },
): String =
    buildString {
        append(
            when (val declaration = this@asString.declaration) {
                is KSTypeParameter -> typeParameterToString(declaration)
                else -> declaration.nameWithoutOmittedPackage(omitPackages = omitPackages)
            },
        )

        // type parameters
        if (arguments.isNotEmpty()) {
            append("<")
            append(
                arguments.joinToString(", ") { typeArg ->
                    typeArg.asString(
                        omitPackages = omitPackages,
                        typeParameterToString = typeParameterToString,
                    )
                },
            )
            append(">")
        }

        if (isMarkedNullable) append("?")
    }

/**
 * Qualified name of this declaration with the package dropped when it is one of [omitPackages].
 * A local declaration has no qualified name, so its simple name is used instead.
 */
private fun KSDeclaration.nameWithoutOmittedPackage(omitPackages: List<String>): String {
    val packageName = packageName.asString()
    val qualifiedName = (qualifiedName ?: simpleName).asString()
    return if (packageName in omitPackages) {
        qualifiedName.removePrefix("$packageName.")
    } else {
        qualifiedName
    }
}

private fun KSTypeArgument.asString(
    omitPackages: List<String>,
    typeParameterToString: (KSTypeParameter) -> String,
): String {
    val prefix =
        when (variance) {
            Variance.STAR -> return "*"
            Variance.INVARIANT -> ""
            Variance.COVARIANT,
            Variance.CONTRAVARIANT,
            -> "${variance.label} "
        }
    // Only a star projection lacks a type, and it already returned above.
    val argumentType = type ?: return "*"
    val renderedType =
        argumentType.resolve().asString(
            omitPackages = omitPackages,
            typeParameterToString = typeParameterToString,
        )
    return "$prefix$renderedType"
}
