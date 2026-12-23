package me.tbsten.cream.ksp.util.ksp

import com.google.devtools.ksp.symbol.KSDeclaration
import com.google.devtools.ksp.symbol.KSType
import com.google.devtools.ksp.symbol.KSTypeArgument
import com.google.devtools.ksp.symbol.KSTypeParameter
import com.google.devtools.ksp.symbol.Variance

/**
 * Renders this type as Kotlin source text, keeping every type parameter under its own name.
 * Declarations in one of [omitPackages] are written without their package.
 */
internal fun KSType.asString(omitPackages: List<String>): String =
    asString(
        omitPackages = omitPackages,
        typeParameterToString = { it.simpleName.asString() },
    )

/**
 * Renders this type as Kotlin source text, writing each type parameter as [typeParameterToString]
 * returns it. Declarations in one of [omitPackages] are written without their package.
 */
internal fun KSType.asString(
    omitPackages: List<String>,
    typeParameterToString: (KSTypeParameter) -> String,
): String =
    buildString {
        append(
            when (val declaration = declaration) {
                is KSTypeParameter -> typeParameterToString(declaration)
                else -> declaration.nameWithout(omitPackages)
            },
        )

        if (arguments.isNotEmpty()) {
            append("<")
            append(
                arguments.withIndex().joinToString(", ") { (index, typeArgument) ->
                    when (typeArgument.variance) {
                        Variance.STAR -> "*"

                        Variance.INVARIANT ->
                            typeArgument.typeText(
                                omitPackages = omitPackages,
                                typeParameterToString = typeParameterToString,
                            )

                        Variance.COVARIANT,
                        Variance.CONTRAVARIANT,
                        -> {
                            // Repeating the declared variance (e.g. `List<out Any>`) is a compiler warning
                            // in the generated file, so write the projection only when it adds something.
                            if (typeArgument.variance != declaration.typeParameters.getOrNull(index)?.variance) {
                                append(typeArgument.variance.label)
                                append(" ")
                            }
                            typeArgument.typeText(
                                omitPackages = omitPackages,
                                typeParameterToString = typeParameterToString,
                            )
                        }
                    }
                },
            )
            append(">")
        }

        if (isMarkedNullable) append("?")
    }

/** The type passed as this type argument, without its variance. */
private fun KSTypeArgument.typeText(
    omitPackages: List<String>,
    typeParameterToString: (KSTypeParameter) -> String,
): String =
    typeOrThrow().resolve().asString(
        omitPackages = omitPackages,
        typeParameterToString = typeParameterToString,
    )

/** The qualified name, without the package when it is one of [omitPackages]. */
private fun KSDeclaration.nameWithout(omitPackages: List<String>): String {
    val packageText = packageName.asString()
    return if (packageText in omitPackages) {
        qualifiedNameTextOrThrow().removePrefix("$packageText.")
    } else {
        qualifiedNameTextOrThrow()
    }
}
