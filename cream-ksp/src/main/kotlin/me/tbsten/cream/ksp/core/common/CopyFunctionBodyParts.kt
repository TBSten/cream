package me.tbsten.cream.ksp.core.common

import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.KSFunctionDeclaration
import com.google.devtools.ksp.symbol.KSType
import com.google.devtools.ksp.symbol.KSTypeParameter
import me.tbsten.cream.CopyVisibility
import me.tbsten.cream.ksp.core.error.UnknownCreamException
import me.tbsten.cream.ksp.core.error.reportToGithub
import me.tbsten.cream.ksp.options.CreamOptions
import me.tbsten.cream.ksp.util.escapeKotlinIdentifier
import me.tbsten.cream.ksp.util.isCountMoreThan
import me.tbsten.cream.ksp.util.ksp.asString
import me.tbsten.cream.ksp.util.ksp.nameTextOrThrow
import me.tbsten.cream.ksp.util.lines

/**
 * Appends the start of a generated copy/combine function, up to the `(` that opens its parameter
 * list: the `@Deprecated` line propagated from [sources] when there is one, then e.g.
 * `public fun <T> com.example.Source<T>.copyToTarget(`.
 */
context(options: CreamOptions)
internal fun Appendable.appendFunctionStart(
    primarySource: KSClassDeclaration,
    sources: List<KSClassDeclaration>,
    targetClass: KSClassDeclaration,
    typeParameters: CopyFunctionTypeParameters,
    visibility: CopyVisibility,
    funName: String,
    omitPackages: List<String>,
) {
    val deprecatedLine = deprecatedAnnotationLine(sources)
    if (deprecatedLine != null) appendLine(deprecatedLine)

    append("${visibility.toModifierString(targetClass)} fun ")
    appendTypeParameterList(
        typeParameters = typeParameters,
        omitPackages = omitPackages,
    )
    append(" ")
    appendSourceClassWithTypeArgs(
        sourceClass = primarySource,
        targetClass = targetClass,
        typeParameters = typeParameters,
    )
    append(".$funName(")
    appendLine()
}

/**
 * Appends the rest of a generated copy/combine function after its parameters: the return type,
 * the `where` clause, and the call of [constructor] with every parameter passed by name.
 */
internal fun Appendable.appendFunctionEnd(
    primarySource: KSClassDeclaration,
    targetClass: KSClassDeclaration,
    constructor: KSFunctionDeclaration,
    typeParameters: CopyFunctionTypeParameters,
    omitPackages: List<String>,
) {
    append(") : ")
    appendTargetClassWithTypeArgs(
        sourceClass = primarySource,
        targetClass = targetClass,
        typeParameters = typeParameters,
    )
    appendWhereClause(
        typeParameters = typeParameters,
        omitPackages = omitPackages,
    )
    appendConstructorCallBody(
        targetClass = targetClass,
        constructor = constructor,
    )
}

/**
 * Appends the generic type parameter list `<T : Bound, ...>` for a generated copy/combine function,
 * based on [typeParameters]. Each parameter is rendered with its single inline bound when present
 * (but not `kotlin.Any?`). Emits nothing when [typeParameters] is empty.
 */
private fun Appendable.appendTypeParameterList(
    typeParameters: CopyFunctionTypeParameters,
    omitPackages: List<String>,
) {
    if (typeParameters.isEmpty()) return
    append("<")
    append(
        typeParameters.entries.joinToString(", ") { (name, typeParam) ->
            buildString {
                append(name)
                val bound =
                    typeParam
                        .bounds
                        .singleOrNull()
                        ?.resolve()
                        ?.asString(omitPackages)
                if (bound != null && bound != "kotlin.Any?") {
                    append(" : ")
                    append(bound)
                }
            }
        },
    )
    append(">")
}

/**
 * Appends the source class name with its type arguments resolved through [typeParameters],
 * e.g. `com.example.Source<T1, T2>`. If [sourceClass] has no type parameters, only the
 * class name is appended. Throws [UnknownCreamException] if a type parameter cannot be resolved.
 */
private fun Appendable.appendSourceClassWithTypeArgs(
    sourceClass: KSClassDeclaration,
    targetClass: KSClassDeclaration,
    typeParameters: CopyFunctionTypeParameters,
) {
    append(sourceClass.fullName)
    if (sourceClass.typeParameters.isEmpty()) return
    append("<")
    append(
        sourceClass.typeParameters
            .joinToString(", ") { typeParam ->
                typeParameters.getNameFromSourceClassTypeParameters(typeParam)
                    ?: throw typeParameterNotFoundException(
                        typeParameter = typeParam,
                        searchedClass = sourceClass,
                        sourceClass = sourceClass,
                        targetClass = targetClass,
                    )
            },
    )
    append(">")
}

/**
 * Appends the target class name with its type arguments resolved through [typeParameters],
 * e.g. `com.example.Target<T1, T2>`. If [targetClass] has no type parameters, only the
 * class name is appended. Throws [UnknownCreamException] if a type parameter cannot be resolved.
 */
private fun Appendable.appendTargetClassWithTypeArgs(
    sourceClass: KSClassDeclaration,
    targetClass: KSClassDeclaration,
    typeParameters: CopyFunctionTypeParameters,
) {
    append(targetClass.fullName)
    if (targetClass.typeParameters.isEmpty()) return
    append("<")
    append(
        targetClass.typeParameters
            .joinToString(", ") { typeParam ->
                typeParameters.getNameFromTargetConstructorTypeParameters(typeParam)
                    ?: throw typeParameterNotFoundException(
                        typeParameter = typeParam,
                        searchedClass = targetClass,
                        sourceClass = sourceClass,
                        targetClass = targetClass,
                    )
            },
    )
    append(">")
}

/**
 * Creates the renderer for the constructor parameter types of [targetClass], writing each type
 * parameter under the name the generated function declares for it in [typeParameters].
 * The renderer throws [UnknownCreamException] if a type parameter cannot be resolved.
 */
internal fun constructorParameterTypeRenderer(
    sourceClass: KSClassDeclaration,
    targetClass: KSClassDeclaration,
    typeParameters: CopyFunctionTypeParameters,
    omitPackages: List<String>,
): (KSType) -> String =
    { type ->
        type.asString(
            omitPackages = omitPackages,
            typeParameterToString = { typeParameter ->
                typeParameters.getNameFromTargetConstructorTypeParameters(typeParameter)
                    ?: typeParameters.getNameFromSourceClassTypeParameters(typeParameter)
                    ?: throw typeParameterNotFoundException(
                        typeParameter = typeParameter,
                        searchedClass = sourceClass,
                        sourceClass = sourceClass,
                        targetClass = targetClass,
                    )
            },
        )
    }

private fun typeParameterNotFoundException(
    typeParameter: KSTypeParameter,
    searchedClass: KSClassDeclaration,
    sourceClass: KSClassDeclaration,
    targetClass: KSClassDeclaration,
): UnknownCreamException {
    val typeParameterName = typeParameter.name.asString()
    val searchedNames = searchedClass.typeParameters.joinToString(", ") { it.simpleName.asString() }
    return UnknownCreamException(
        message =
            lines(
                "Can not find type parameter $typeParameterName in ${sourceClass.fullName}'s type parameters.",
                "  find type parameter: $typeParameterName",
                "  ${searchedClass.fullName}'s type parameters: $searchedNames",
            ),
        solution =
            reportToGithub(
                "${targetClass.fullName} and related definitions",
                "${sourceClass.fullName} and related definitions",
            ),
    )
}

/**
 * Appends the ` where T : A, T : B` clause for type parameters that carry more than one upper
 * bound. Returns without output when no parameter needs it.
 */
private fun Appendable.appendWhereClause(
    typeParameters: CopyFunctionTypeParameters,
    omitPackages: List<String>,
) {
    val whereTypeParameters =
        typeParameters
            .filter { (_, typeParam) ->
                typeParam.bounds.isCountMoreThan(
                    count = 2,
                    include = true,
                )
            }
    if (whereTypeParameters.isEmpty()) return
    append(" where ")
    append(
        whereTypeParameters
            .flatMap { (name, typeParam) ->
                typeParam.bounds.map { bound -> "$name : ${bound.resolve().asString(omitPackages)}" }
            }.joinToString(", "),
    )
}

/**
 * Appends the `= TargetClass(\n    p1 = p1,\n    p2 = p2,\n)` constructor call body.
 */
private fun Appendable.appendConstructorCallBody(
    targetClass: KSClassDeclaration,
    constructor: KSFunctionDeclaration,
) {
    append(" = ${targetClass.fullName}(")
    appendLine()
    constructor.parameters.forEach { param ->
        val escaped = param.nameTextOrThrow().escapeKotlinIdentifier()
        appendLine("    $escaped = $escaped,")
    }
    appendLine(")")
    appendLine()
}
